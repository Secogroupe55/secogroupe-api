package com.secogroupe.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

/**
 * Préférence de réception d'un utilisateur pour un type de notification, canal par canal
 * (in-app / email / push). Une ligne par couple (utilisateur, {@link NotificationType}).
 *
 * Consulté par le service d'émission : une notification n'est envoyée sur un canal donné
 * que si l'utilisateur destinataire l'a activé ici.
 */
@Entity
@Data
@Table(name = "notification_preferences", uniqueConstraints = @UniqueConstraint(
        name = "uk_notif_pref_user_event", columnNames = {"user_id", "event_type"}))
public class NotificationPreference {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Code de l'événement, cf. {@link NotificationType#getCode()}. */
    @Column(name = "event_type", nullable = false)
    private String eventType;

    /** Réception dans la cloche + temps réel (SSE). Activé par défaut. */
    @Column(nullable = false)
    private boolean inApp = true;

    /** Réception par email. Activé par défaut. */
    @Column(nullable = false)
    private boolean email = true;

    /** Réception en push navigateur (Web Push). Désactivé par défaut : nécessite l'accord du navigateur. */
    @Column(nullable = false)
    private boolean push = false;
}
