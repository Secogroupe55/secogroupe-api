package com.secogroupe.app.entity;

import java.util.Optional;

/**
 * Liste canonique des actions de l'application susceptibles d'émettre une notification.
 * Sert de référentiel aux paramètres d'activation/désactivation ({@link NotificationSetting}).
 */
public enum NotificationType {

    CONGE_CREATED("Nouvelle demande de congé", "READ_EMPLOYEE"),
    CONGE_STATUS_CHANGED("Décision sur une demande de congé (approuvée / refusée)", null),
    NEW_ATTENDANCE("Pointage employé (entrée / sortie)", "READ_ATTENDANCE"),
    NEW_QUOTE("Nouvelle demande de devis", "READ_QUOTE"),
    NEW_APPLICATION("Nouvelle candidature", "READ_APPLICATION"),
    NEW_VENDOR("Nouvelle candidature fournisseur", "READ_VENDOR");

    private final String label;
    private final String requiredPermission;

    NotificationType(String label, String requiredPermission) {
        this.label = label;
        this.requiredPermission = requiredPermission;
    }

    /**
     * Permission ouvrant droit à recevoir ce type de notification (diffusion ciblée).
     * {@code null} pour les notifications adressées nominativement à un utilisateur
     * précis (ex. {@link #CONGE_STATUS_CHANGED}), qui ne passent pas par ce filtre.
     */
    public String getRequiredPermission() {
        return requiredPermission;
    }

    /** Code technique de l'événement (identique au {@code type} de {@link com.secogroupe.app.dto.SseEvent}). */
    public String getCode() {
        return name();
    }

    /** Libellé lisible affiché dans l'interface d'administration. */
    public String getLabel() {
        return label;
    }

    public static Optional<NotificationType> fromCode(String code) {
        for (NotificationType t : values()) {
            if (t.name().equals(code)) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }
}
