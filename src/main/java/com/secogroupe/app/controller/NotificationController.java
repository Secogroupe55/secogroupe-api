package com.secogroupe.app.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.secogroupe.app.dto.NotificationResponse;
import com.secogroupe.app.dto.PageResponse;
import com.secogroupe.app.service.NotificationService;
import com.secogroupe.app.service.SseEmitterService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final SseEmitterService sseEmitterService;
    private final NotificationService notificationService;

    /**
     * Flux SSE authentifié. Angular doit utiliser event-source-polyfill
     * pour passer le header Authorization: Bearer <token>.
     *
     * Reconnexion automatique toutes les 3s si la connexion tombe (comportement natif EventSource).
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(Principal principal) {
        return sseEmitterService.subscribe(principal.getName());
    }

    /** Historique paginé des notifications de l'utilisateur courant. */
    @GetMapping
    public ResponseEntity<PageResponse<NotificationResponse>> getHistory(
            Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean unreadOnly) {
        return ResponseEntity.ok(
                notificationService.getHistory(principal.getName(), page, size, unreadOnly));
    }

    /** Nombre de notifications non lues (pour le badge). */
    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(Principal principal) {
        return ResponseEntity.ok(Map.of("count", notificationService.countUnread(principal.getName())));
    }

    /** Marque une notification comme lue. */
    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, Principal principal) {
        notificationService.markAsRead(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    /** Marque toutes les notifications visibles comme lues. */
    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(Principal principal) {
        notificationService.markAllAsRead(principal.getName());
        return ResponseEntity.noContent().build();
    }
}
