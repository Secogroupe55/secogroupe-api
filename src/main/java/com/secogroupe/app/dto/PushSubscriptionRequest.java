package com.secogroupe.app.dto;

import lombok.Data;

/**
 * Abonnement Web Push envoyé par le navigateur. Reprend exactement la forme de
 * {@code PushSubscription.toJSON()} côté client : { endpoint, keys: { p256dh, auth } }.
 */
@Data
public class PushSubscriptionRequest {

    private String endpoint;
    private Keys keys;

    @Data
    public static class Keys {
        private String p256dh;
        private String auth;
    }
}
