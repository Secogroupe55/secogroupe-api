package com.secogroupe.app.mapper;

import org.springframework.stereotype.Component;

import com.secogroupe.app.dto.NotificationResponse;
import com.secogroupe.app.entity.Notification;

@Component
public class NotificationMapper {

    // Le flag "read" est calculé pour l'utilisateur qui consulte la notification.
    public NotificationResponse toResponse(Notification n, String username) {
        return new NotificationResponse(
                n.getId(),
                n.getType(),
                n.getTitle(),
                n.getMessage(),
                n.getEntityId(),
                n.getReadBy().contains(username),
                n.getCreatedAt() != null ? n.getCreatedAt().toString() : null);
    }
}
