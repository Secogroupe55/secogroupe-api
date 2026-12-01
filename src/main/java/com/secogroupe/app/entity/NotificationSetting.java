package com.secogroupe.app.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Interrupteur d'activation d'un type de notification (une ligne par {@link NotificationType}).
 * Lorsque {@code enabled = false}, l'action correspondante n'émet plus aucune notification
 * (ni historique persisté, ni push temps réel).
 */
@Entity
@Data
@Table(name = "notification_settings")
public class NotificationSetting {

    @Id
    @GeneratedValue
    private Long id;

    /** Code de l'événement, cf. {@link NotificationType#getCode()}. */
    @Column(unique = true, nullable = false)
    private String eventType;

    /** Libellé lisible (repris de l'enum, dupliqué pour affichage simple côté client). */
    private String label;

    @Column(nullable = false)
    private boolean enabled = true;

    private Instant updatedAt;

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
