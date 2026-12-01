package com.secogroupe.app.entity;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notification_recipient", columnList = "recipientUsername"),
        @Index(name = "idx_notification_created_at", columnList = "createdAt")
})
public class Notification {

    @Id
    @GeneratedValue
    private Long id;

    // Type d'événement (ex: CONGE_CREATED, NEW_QUOTE, NEW_ATTENDANCE...)
    private String type;

    private String title;

    @Column(length = 1000)
    private String message;

    // Identifiant de l'entité concernée (congé, devis, pointage...)
    private Long entityId;

    // Destinataire ciblé. null = notification globale (visible par tous les utilisateurs)
    private String recipientUsername;

    // Usernames des utilisateurs ayant marqué la notification comme lue.
    // Permet un état lu/non-lu par utilisateur, y compris pour les notifications globales.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "notification_read_by", joinColumns = @JoinColumn(name = "notification_id"))
    @Column(name = "username")
    private Set<String> readBy = new HashSet<>();

    // Date de création
    @Column(updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
