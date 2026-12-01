package com.secogroupe.app.dto;

import lombok.Data;

/**
 * Mise à jour des canaux de réception d'un type de notification pour l'utilisateur courant.
 */
@Data
public class NotificationPreferenceUpdateRequest {

    private String eventType;
    private boolean inApp;
    private boolean email;
    private boolean push;
}
