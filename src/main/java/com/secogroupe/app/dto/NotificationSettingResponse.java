package com.secogroupe.app.dto;

/**
 * État d'activation d'un type de notification, exposé à l'administration.
 */
public record NotificationSettingResponse(
        String eventType,
        String label,
        boolean enabled
) {}
