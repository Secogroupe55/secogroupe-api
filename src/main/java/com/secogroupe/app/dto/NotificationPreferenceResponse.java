package com.secogroupe.app.dto;

/**
 * Préférence de réception d'un utilisateur pour un type de notification, exposée au client.
 */
public record NotificationPreferenceResponse(
        String eventType,
        String label,
        boolean inApp,
        boolean email,
        boolean push
) {}
