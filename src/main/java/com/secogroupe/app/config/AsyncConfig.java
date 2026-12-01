package com.secogroupe.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Active l'exécution asynchrone ({@code @Async}). Utilisé notamment pour l'envoi
 * des emails de notification, afin de ne pas bloquer la requête métier sur l'appel
 * HTTP au fournisseur d'emails.
 */
@Configuration
@EnableAsync
public class AsyncConfig {
}
