package com.secogroupe.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.secogroupe.app.dto.NotificationSettingResponse;
import com.secogroupe.app.dto.NotificationSettingUpdateRequest;
import com.secogroupe.app.service.NotificationSettingsService;

import lombok.RequiredArgsConstructor;

/**
 * Administration des notifications : permet d'activer ou désactiver l'émission
 * des notifications action par action. Accessible à l'ADMIN et à tout rôle
 * disposant des permissions {@code READ/UPDATE_NOTIFICATION_SETTINGS}.
 */
@RestController
@RequestMapping("/api/v1/notification-settings")
@RequiredArgsConstructor
public class NotificationSettingsController {

    private final NotificationSettingsService service;

    @PreAuthorize("hasAuthority('READ_NOTIFICATION_SETTINGS')")
    @GetMapping
    public ResponseEntity<List<NotificationSettingResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PreAuthorize("hasAuthority('UPDATE_NOTIFICATION_SETTINGS')")
    @PutMapping
    public ResponseEntity<List<NotificationSettingResponse>> update(
            @RequestBody List<NotificationSettingUpdateRequest> updates) {
        return ResponseEntity.ok(service.update(updates));
    }
}
