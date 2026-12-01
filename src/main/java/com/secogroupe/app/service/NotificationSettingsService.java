package com.secogroupe.app.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.secogroupe.app.dto.NotificationSettingResponse;
import com.secogroupe.app.dto.NotificationSettingUpdateRequest;
import com.secogroupe.app.entity.NotificationSetting;
import com.secogroupe.app.entity.NotificationType;
import com.secogroupe.app.repository.NotificationSettingRepository;

import lombok.RequiredArgsConstructor;

/**
 * Gère l'activation/désactivation des notifications par type d'action.
 * Consulté par {@link NotificationService} avant chaque émission.
 */
@Service
@RequiredArgsConstructor
public class NotificationSettingsService {

    private final NotificationSettingRepository repository;

    /**
     * Indique si un type de notification est actif. Défaut : {@code true} (fail-open) —
     * un type sans ligne de configuration reste actif.
     */
    @Transactional(readOnly = true)
    public boolean isEnabled(String eventType) {
        return repository.findByEventType(eventType)
                .map(NotificationSetting::isEnabled)
                .orElse(true);
    }

    /** Liste tous les types connus, en créant les lignes manquantes (activées par défaut). */
    @Transactional
    public List<NotificationSettingResponse> getAll() {
        for (NotificationType type : NotificationType.values()) {
            repository.findByEventType(type.getCode())
                    .orElseGet(() -> repository.save(create(type, true)));
        }
        return repository.findAll(Sort.by("eventType")).stream()
                .map(this::toResponse)
                .toList();
    }

    /** Applique les mises à jour d'activation et renvoie l'état complet. */
    @Transactional
    public List<NotificationSettingResponse> update(List<NotificationSettingUpdateRequest> updates) {
        for (NotificationSettingUpdateRequest u : updates) {
            NotificationSetting setting = repository.findByEventType(u.getEventType())
                    .orElseGet(() -> {
                        NotificationSetting s = new NotificationSetting();
                        s.setEventType(u.getEventType());
                        NotificationType.fromCode(u.getEventType())
                                .ifPresent(t -> s.setLabel(t.getLabel()));
                        return s;
                    });
            setting.setEnabled(u.isEnabled());
            repository.save(setting);
        }
        return getAll();
    }

    private NotificationSetting create(NotificationType type, boolean enabled) {
        NotificationSetting s = new NotificationSetting();
        s.setEventType(type.getCode());
        s.setLabel(type.getLabel());
        s.setEnabled(enabled);
        return s;
    }

    private NotificationSettingResponse toResponse(NotificationSetting s) {
        return new NotificationSettingResponse(s.getEventType(), s.getLabel(), s.isEnabled());
    }
}
