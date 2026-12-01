package com.secogroupe.app.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.secogroupe.app.dto.NotificationPreferenceResponse;
import com.secogroupe.app.dto.NotificationPreferenceUpdateRequest;
import com.secogroupe.app.entity.NotificationPreference;
import com.secogroupe.app.entity.NotificationType;
import com.secogroupe.app.entity.User;
import com.secogroupe.app.exception.ResourceNotFoundException;
import com.secogroupe.app.repository.NotificationPreferenceRepository;
import com.secogroupe.app.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Gère la matrice « type × canal » des préférences de réception, par utilisateur.
 * Les lignes manquantes sont créées à la volée avec les valeurs par défaut
 * ({@code inApp = email = true}, {@code push = false}).
 *
 * Consulté par {@link NotificationService} avant chaque émission pour savoir sur
 * quels canaux notifier un destinataire.
 */
@Service
@RequiredArgsConstructor
public class NotificationPreferenceService {

    private final NotificationPreferenceRepository repository;
    private final UserRepository userRepository;

    /** Préférences de l'utilisateur pour tous les types connus (dans l'ordre de l'enum). */
    @Transactional
    public List<NotificationPreferenceResponse> getForUser(String username) {
        User user = findUser(username);
        return Arrays.stream(NotificationType.values())
                .map(type -> toResponse(getOrCreate(user, type), type))
                .toList();
    }

    /** Applique les mises à jour reçues puis renvoie l'état complet. */
    @Transactional
    public List<NotificationPreferenceResponse> update(String username, List<NotificationPreferenceUpdateRequest> updates) {
        User user = findUser(username);
        Map<String, NotificationPreferenceUpdateRequest> byType = updates.stream()
                .filter(u -> u.getEventType() != null && NotificationType.fromCode(u.getEventType()).isPresent())
                .collect(Collectors.toMap(NotificationPreferenceUpdateRequest::getEventType, Function.identity(), (a, b) -> b));

        for (NotificationType type : NotificationType.values()) {
            NotificationPreferenceUpdateRequest u = byType.get(type.getCode());
            if (u == null) continue;
            NotificationPreference pref = getOrCreate(user, type);
            pref.setInApp(u.isInApp());
            pref.setEmail(u.isEmail());
            pref.setPush(u.isPush());
            repository.save(pref);
        }
        return getForUser(username);
    }

    /**
     * Préférences effectives d'un utilisateur pour un type donné, sous forme d'entité.
     * Exposé pour le service d'émission (étape 2). Crée la ligne par défaut si absente.
     */
    @Transactional
    public NotificationPreference resolve(User user, NotificationType type) {
        return getOrCreate(user, type);
    }

    // ──────────────── Helpers ────────────────

    private NotificationPreference getOrCreate(User user, NotificationType type) {
        return repository.findByUserAndEventType(user, type.getCode())
                .orElseGet(() -> {
                    NotificationPreference pref = new NotificationPreference();
                    pref.setUser(user);
                    pref.setEventType(type.getCode());
                    return repository.save(pref);
                });
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
    }

    private NotificationPreferenceResponse toResponse(NotificationPreference p, NotificationType type) {
        return new NotificationPreferenceResponse(
                type.getCode(), type.getLabel(), p.isInApp(), p.isEmail(), p.isPush());
    }
}
