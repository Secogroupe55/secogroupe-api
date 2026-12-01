package com.secogroupe.app.service;

import java.nio.charset.StandardCharsets;
import java.security.Security;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpResponse;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.secogroupe.app.dto.PushSubscriptionRequest;
import com.secogroupe.app.entity.PushSubscription;
import com.secogroupe.app.entity.User;
import com.secogroupe.app.exception.ResourceNotFoundException;
import com.secogroupe.app.repository.PushSubscriptionRepository;
import com.secogroupe.app.repository.UserRepository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;

/**
 * Gère les abonnements Web Push (VAPID) et l'envoi des notifications push navigateur.
 * Si les clés VAPID ne sont pas configurées, le canal push est proprement désactivé :
 * l'application démarre normalement et les envois sont ignorés.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebPushService {

    @Value("${vapid.public-key}")
    private String publicKey;
    @Value("${vapid.private-key}")
    private String privateKey;
    @Value("${vapid.subject}")
    private String subject;

    private final PushSubscriptionRepository repository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    private PushService pushService;

    @PostConstruct
    void init() {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
        if (StringUtils.hasText(publicKey) && StringUtils.hasText(privateKey)) {
            try {
                this.pushService = new PushService(publicKey, privateKey, subject);
                log.info("Web Push activé (VAPID configuré).");
            } catch (Exception e) {
                log.error("Web Push désactivé — clés VAPID invalides : {}", e.getMessage());
            }
        } else {
            log.warn("Web Push désactivé — clés VAPID absentes (vapid.public-key / vapid.private-key).");
        }
    }

    /** Clé publique VAPID exposée au client pour l'abonnement (vide si push désactivé). */
    public String getPublicKey() {
        return publicKey != null ? publicKey : "";
    }

    public boolean isEnabled() {
        return pushService != null;
    }

    // ──────────────── Abonnements ────────────────

    @Transactional
    public void subscribe(String username, PushSubscriptionRequest req, String userAgent) {
        if (req == null || !StringUtils.hasText(req.getEndpoint()) || req.getKeys() == null) {
            throw new IllegalArgumentException("Abonnement push invalide");
        }
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));

        PushSubscription sub = repository.findByEndpoint(req.getEndpoint())
                .orElseGet(PushSubscription::new);
        sub.setUser(user);
        sub.setEndpoint(req.getEndpoint());
        sub.setP256dh(req.getKeys().getP256dh());
        sub.setAuth(req.getKeys().getAuth());
        sub.setUserAgent(userAgent);
        repository.save(sub);
    }

    @Transactional
    public void unsubscribe(String endpoint) {
        if (StringUtils.hasText(endpoint)) {
            repository.deleteByEndpoint(endpoint);
        }
    }

    // ──────────────── Envoi ────────────────

    /** Envoie une notification push à tous les appareils de l'utilisateur. Asynchrone. */
    @Async
    public void sendTo(User user, String title, String message, String url) {
        if (pushService == null) return;
        List<PushSubscription> subs = repository.findByUser(user);
        if (subs.isEmpty()) return;

        final String payload;
        try {
            payload = objectMapper.writeValueAsString(Map.of(
                    "title", title,
                    "body", message,
                    "url", url));
        } catch (Exception e) {
            log.error("Sérialisation du payload push impossible : {}", e.getMessage());
            return;
        }

        for (PushSubscription sub : subs) {
            try {
                Notification notification = new Notification(
                        sub.getEndpoint(), sub.getP256dh(), sub.getAuth(),
                        payload.getBytes(StandardCharsets.UTF_8));
                HttpResponse response = pushService.send(notification);
                int status = response.getStatusLine().getStatusCode();
                if (status == 404 || status == 410) {
                    // Abonnement expiré ou révoqué côté navigateur : on le supprime.
                    repository.delete(sub);
                } else if (status >= 400) {
                    log.warn("Push refusé (HTTP {}) pour l'abonnement {}", status, sub.getId());
                }
            } catch (Exception e) {
                log.warn("Échec de l'envoi push pour l'abonnement {} : {}", sub.getId(), e.getMessage());
            }
        }
    }
}
