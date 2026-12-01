package com.secogroupe.app.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.secogroupe.app.dto.PushSubscriptionRequest;
import com.secogroupe.app.service.WebPushService;

import lombok.RequiredArgsConstructor;

/**
 * Abonnement/désabonnement Web Push. La clé publique VAPID est exposée pour permettre
 * au navigateur de créer un abonnement via {@code pushManager.subscribe(...)}.
 */
@RestController
@RequestMapping("/api/v1/push")
@RequiredArgsConstructor
public class PushSubscriptionController {

    private final WebPushService webPushService;

    /** Clé publique VAPID (chaîne vide si le push n'est pas configuré côté serveur). */
    @GetMapping("/public-key")
    public ResponseEntity<Map<String, String>> publicKey() {
        return ResponseEntity.ok(Map.of("publicKey", webPushService.getPublicKey()));
    }

    @PostMapping("/subscription")
    public ResponseEntity<Void> subscribe(
            Principal principal,
            @RequestBody PushSubscriptionRequest request,
            @RequestHeader(value = "User-Agent", required = false) String userAgent) {
        webPushService.subscribe(principal.getName(), request, userAgent);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/subscription")
    public ResponseEntity<Void> unsubscribe(@RequestBody PushSubscriptionRequest request) {
        webPushService.unsubscribe(request.getEndpoint());
        return ResponseEntity.noContent().build();
    }
}
