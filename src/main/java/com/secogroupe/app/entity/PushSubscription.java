package com.secogroupe.app.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Abonnement Web Push d'un appareil/navigateur pour un utilisateur.
 * Un utilisateur peut avoir plusieurs abonnements (un par appareil).
 *
 * Note : pas de contrainte d'unicité SQL sur {@code endpoint} (trop long pour un index
 * unique MySQL) — la déduplication se fait en code via {@code findByEndpoint}.
 */
@Entity
@Data
@Table(name = "push_subscriptions")
public class PushSubscription {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** URL d'endpoint fournie par le service de push du navigateur. */
    @Column(nullable = false, length = 1024)
    private String endpoint;

    /** Clé publique du client (base64url). */
    @Column(nullable = false)
    private String p256dh;

    /** Secret d'authentification du client (base64url). */
    @Column(nullable = false)
    private String auth;

    /** User-Agent du navigateur ayant créé l'abonnement (affichage / diagnostic). */
    @Column(length = 400)
    private String userAgent;

    @Column(updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
