package com.secogroupe.app.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.secogroupe.app.dto.NotificationPreferenceResponse;
import com.secogroupe.app.dto.NotificationPreferenceUpdateRequest;
import com.secogroupe.app.service.NotificationPreferenceService;

import lombok.RequiredArgsConstructor;

/**
 * Préférences personnelles de réception des notifications (matrice type × canal).
 * Chaque utilisateur authentifié gère ses propres canaux — aucune permission
 * particulière requise au-delà de l'authentification.
 */
@RestController
@RequestMapping("/api/v1/notification-preferences")
@RequiredArgsConstructor
public class NotificationPreferencesController {

    private final NotificationPreferenceService service;

    @GetMapping
    public ResponseEntity<List<NotificationPreferenceResponse>> get(Principal principal) {
        return ResponseEntity.ok(service.getForUser(principal.getName()));
    }

    @PutMapping
    public ResponseEntity<List<NotificationPreferenceResponse>> update(
            Principal principal,
            @RequestBody List<NotificationPreferenceUpdateRequest> updates) {
        return ResponseEntity.ok(service.update(principal.getName(), updates));
    }
}
