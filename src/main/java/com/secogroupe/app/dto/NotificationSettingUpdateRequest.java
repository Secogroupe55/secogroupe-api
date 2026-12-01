package com.secogroupe.app.dto;

import lombok.Data;

/**
 * Mise à jour de l'activation d'un type de notification.
 */
@Data
public class NotificationSettingUpdateRequest {

    private String eventType;
    private boolean enabled;
}
