package com.secogroupe.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.secogroupe.app.dto.NotificationResponse;
import com.secogroupe.app.dto.PageResponse;
import com.secogroupe.app.dto.SseEvent;
import com.secogroupe.app.entity.Notification;
import com.secogroupe.app.entity.NotificationPreference;
import com.secogroupe.app.entity.NotificationType;
import com.secogroupe.app.entity.User;
import com.secogroupe.app.exception.ResourceNotFoundException;
import com.secogroupe.app.mapper.NotificationMapper;
import com.secogroupe.app.repository.NotificationRepository;
import com.secogroupe.app.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Point d'entrée unique pour l'émission de notifications : persiste la notification
 * (historique + état lu/non-lu) puis la pousse en temps réel via SSE.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;
    private final NotificationMapper mapper;
    private final SseEmitterService sseEmitterService;
    private final NotificationSettingsService settingsService;
    private final UserRepository userRepository;
    private final NotificationPreferenceService preferenceService;
    private final EmailService emailService;
    private final WebPushService webPushService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    // ──────────────── Émission ────────────────

    /**
     * Diffuse une notification à tous les utilisateurs habilités à la recevoir
     * (permission liée au type), en respectant les préférences de canal de chacun.
     */
    @Transactional
    public void dispatch(SseEvent event) {
        if (!settingsService.isEnabled(event.type())) return;
        NotificationType type = NotificationType.fromCode(event.type()).orElse(null);
        if (type == null || type.getRequiredPermission() == null) return;
        for (User user : userRepository.findByPermission(type.getRequiredPermission())) {
            deliver(user, event, type);
        }
    }

    /** Notification adressée nominativement à un utilisateur précis. */
    @Transactional
    public void notifyUser(String username, SseEvent event) {
        if (!settingsService.isEnabled(event.type())) return;
        NotificationType type = NotificationType.fromCode(event.type()).orElse(null);
        if (type == null) return;
        userRepository.findByUsername(username).ifPresent(user -> deliver(user, event, type));
    }

    /** Applique, pour un destinataire, les canaux qu'il a activés pour ce type. */
    private void deliver(User user, SseEvent event, NotificationType type) {
        NotificationPreference pref = preferenceService.resolve(user, type);

        if (pref.isInApp()) {
            persist(event, user.getUsername());
            sseEmitterService.send(user.getUsername(), event);
        }
        String link = linkFor(type);
        if (pref.isEmail() && user.getEmail() != null && !user.getEmail().isBlank()) {
            emailService.sendNotificationEmail(user.getEmail(), event.title(), event.message(), link);
        }
        if (pref.isPush()) {
            webPushService.sendTo(user, event.title(), event.message(), link);
        }
    }

    /** Lien profond vers l'écran concerné, pour les emails et le push. */
    private String linkFor(NotificationType type) {
        String route = switch (type) {
            case CONGE_CREATED, CONGE_STATUS_CHANGED -> "/dashboard/conges";
            case NEW_QUOTE -> "/dashboard/quotes";
            case NEW_APPLICATION -> "/dashboard/applications";
            case NEW_VENDOR -> "/dashboard/preferred-vendors";
            case NEW_ATTENDANCE -> "/dashboard/attendance-records";
        };
        return (frontendUrl != null ? frontendUrl : "") + route;
    }

    private void persist(SseEvent event, String recipientUsername) {
        Notification n = new Notification();
        n.setType(event.type());
        n.setTitle(event.title());
        n.setMessage(event.message());
        n.setEntityId(event.entityId());
        n.setRecipientUsername(recipientUsername);
        repository.save(n);
    }

    // ──────────────── Consultation ────────────────

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getHistory(String username, int page, int size, boolean unreadOnly) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Notification> result = unreadOnly
                ? repository.findVisibleUnread(username, pageable)
                : repository.findVisible(username, pageable);

        return new PageResponse<>(
                result.getContent().stream().map(n -> mapper.toResponse(n, username)).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page,
                size);
    }

    @Transactional(readOnly = true)
    public long countUnread(String username) {
        return repository.countUnread(username);
    }

    // ──────────────── État lu/non-lu ────────────────

    @Transactional
    public void markAsRead(Long id, String username) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification introuvable"));
        // Une notification ciblée ne peut être marquée lue que par son destinataire.
        if (n.getRecipientUsername() != null && !n.getRecipientUsername().equals(username)) {
            throw new ResourceNotFoundException("Notification introuvable");
        }
        n.getReadBy().add(username);
        repository.save(n);
    }

    @Transactional
    public void markAllAsRead(String username) {
        List<Notification> unread = repository.findAllVisibleUnread(username);
        unread.forEach(n -> n.getReadBy().add(username));
        repository.saveAll(unread);
    }
}
