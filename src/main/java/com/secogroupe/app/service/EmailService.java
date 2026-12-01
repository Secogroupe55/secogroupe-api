package com.secogroupe.app.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmailService {

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.frontend-url}")
    private String appFrontendUrl;

    @Value("${app.mail.console-mode:false}")
    private boolean consoleModeEnabled;

    @Value("${resend.api-key}")
    private String resendApiKey;

    private final RestClient restClient = RestClient.create();

    private void send(String to, String subject, String html) {
        send(to, subject, html, null);
    }

    private void send(String to, String subject, String html, String replyTo) {
        Map<String, Object> body = new HashMap<>();
        body.put("from", fromAddress);
        body.put("to", List.of(to));
        body.put("subject", subject);
        body.put("html", html);
        if (replyTo != null) body.put("reply_to", replyTo);

        try {
            restClient.post()
                    .uri("https://api.resend.com/emails")
                    .header("Authorization", "Bearer " + resendApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            throw new RuntimeException("Échec de l'envoi de l'email : " + e.getMessage(), e);
        }
    }

    /**
     * Email générique de notification système (congé, devis, candidature, pointage…).
     * Exécuté de façon asynchrone : l'appel HTTP au fournisseur ne bloque pas la requête métier.
     */
    @Async
    public void sendNotificationEmail(String toEmail, String title, String message, String link) {
        if (consoleModeEnabled) {
            log.info("╔══════════════ NOTIFICATION EMAIL [mode console] ═════════════════╗");
            log.info("  À       : {}", toEmail);
            log.info("  Titre   : {}", title);
            log.info("  Message : {}", message);
            log.info("  Lien    : {}", link);
            log.info("╚══════════════════════════════════════════════════════════════════╝");
            return;
        }

        String html = """
                <!DOCTYPE html>
                <html lang="fr">
                <head><meta charset="UTF-8"></head>
                <body style="font-family:Arial,sans-serif;background:#f4f4f4;padding:20px;">
                  <div style="max-width:520px;margin:auto;background:#fff;border-radius:8px;
                              padding:32px;box-shadow:0 2px 8px rgba(0,0,0,0.1);">
                    <h2 style="color:#2c3e50;margin-top:0;">%s</h2>
                    <p style="color:#555;font-size:15px;">%s</p>
                    <div style="margin:28px 0;text-align:center;">
                      <a href="%s"
                         style="display:inline-block;background-color:#4a90e2;color:white;
                                text-decoration:none;padding:12px 28px;border-radius:6px;
                                font-size:15px;font-weight:bold;">
                        Ouvrir dans l'application
                      </a>
                    </div>
                    <hr style="border:none;border-top:1px solid #eee;margin:24px 0;">
                    <p style="color:#aaa;font-size:12px;">
                      Vous recevez cet email car vous êtes autorisé à recevoir ce type de notification.
                      Vous pouvez ajuster vos préférences dans Paramètres &gt; Notifications.
                    </p>
                  </div>
                </body>
                </html>
                """.formatted(title, message, link);

        try {
            send(toEmail, title + " — Secogroupe", html);
        } catch (Exception e) {
            log.error("Échec de l'envoi de l'email de notification à {}: {}", toEmail, e.getMessage());
        }
    }

    public void sendVerificationEmail(String toEmail, String username, String otpCode, String linkToken) {
        String verificationLink = baseUrl + "/api/v1/auth/verify-email?token=" + linkToken;

        if (consoleModeEnabled) {
            log.info("╔══════════════ EMAIL DE VÉRIFICATION [mode console] ══════════════╗");
            log.info("  À           : {}", toEmail);
            log.info("  Utilisateur : {}", username);
            log.info("  Code OTP    : {}", otpCode);
            log.info("  Lien        : {}", verificationLink);
            log.info("╚══════════════════════════════════════════════════════════════════╝");
            return;
        }

        String html = """
                <!DOCTYPE html>
                <html lang="fr">
                <head><meta charset="UTF-8"></head>
                <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;">
                  <div style="max-width: 520px; margin: auto; background: #ffffff; border-radius: 8px;
                              padding: 32px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);">
                    <h2 style="color: #2c3e50;">Bienvenue, %s !</h2>
                    <p style="color: #555;">Votre compte a été créé avec succès. Pour l'activer, vérifiez votre adresse email.</p>

                    <div style="margin: 28px 0; text-align: center;">
                      <p style="color: #555; font-size: 14px; margin-bottom: 8px;">Option 1 — Entrez ce code dans l'application :</p>
                      <div style="display: inline-block; background: #f0f4ff; border: 2px solid #4a90e2;
                                  border-radius: 8px; padding: 14px 32px; letter-spacing: 10px;
                                  font-size: 32px; font-weight: bold; color: #2c3e50;">%s</div>
                      <p style="color: #999; font-size: 12px; margin-top: 8px;">Ce code expire dans <strong>15 minutes</strong>.</p>
                    </div>

                    <div style="margin: 28px 0; text-align: center;">
                      <p style="color: #555; font-size: 14px; margin-bottom: 12px;">Option 2 — Cliquez directement sur ce lien :</p>
                      <a href="%s"
                         style="display: inline-block; background-color: #4a90e2; color: white;
                                text-decoration: none; padding: 12px 28px; border-radius: 6px;
                                font-size: 15px; font-weight: bold;">
                        Vérifier mon email
                      </a>
                    </div>

                    <hr style="border: none; border-top: 1px solid #eee; margin: 24px 0;">
                    <p style="color: #aaa; font-size: 12px;">
                      Si vous n'êtes pas à l'origine de cette inscription, ignorez cet email.<br>
                      Le lien et le code expirent dans 15 minutes.
                    </p>
                  </div>
                </body>
                </html>
                """.formatted(username, otpCode, verificationLink);

        send(toEmail, "Vérifiez votre adresse email — Secogroupe", html);
    }

    public void sendPasswordResetEmail(String toEmail, String username, String resetToken) {
        String resetLink = appFrontendUrl + "/reset-password?token=" + resetToken;

        if (consoleModeEnabled) {
            log.info("╔══════════════ RÉINITIALISATION MOT DE PASSE [mode console] ══════╗");
            log.info("  À           : {}", toEmail);
            log.info("  Utilisateur : {}", username);
            log.info("  Lien        : {}", resetLink);
            log.info("╚══════════════════════════════════════════════════════════════════╝");
            return;
        }

        String html = """
                <!DOCTYPE html>
                <html lang="fr">
                <head><meta charset="UTF-8"></head>
                <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;">
                  <div style="max-width: 520px; margin: auto; background: #ffffff; border-radius: 8px;
                              padding: 32px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);">
                    <h2 style="color: #2c3e50;">Réinitialisation de votre mot de passe</h2>
                    <p style="color: #555;">Bonjour %s,</p>
                    <p style="color: #555;">
                      Vous avez demandé la réinitialisation de votre mot de passe. Cliquez sur le bouton
                      ci-dessous pour en définir un nouveau.
                    </p>

                    <div style="margin: 28px 0; text-align: center;">
                      <a href="%s"
                         style="display: inline-block; background-color: #4a90e2; color: white;
                                text-decoration: none; padding: 12px 28px; border-radius: 6px;
                                font-size: 15px; font-weight: bold;">
                        Réinitialiser mon mot de passe
                      </a>
                      <p style="color: #999; font-size: 12px; margin-top: 12px;">Ce lien expire dans <strong>30 minutes</strong>.</p>
                    </div>

                    <p style="color: #555; font-size: 13px;">
                      Si le bouton ne fonctionne pas, copiez ce lien dans votre navigateur :<br>
                      <a href="%s" style="color: #4a90e2; word-break: break-all;">%s</a>
                    </p>

                    <hr style="border: none; border-top: 1px solid #eee; margin: 24px 0;">
                    <p style="color: #aaa; font-size: 12px;">
                      Si vous n'êtes pas à l'origine de cette demande, ignorez cet email.
                      Votre mot de passe restera inchangé.
                    </p>
                  </div>
                </body>
                </html>
                """.formatted(username, resetLink, resetLink, resetLink);

        send(toEmail, "Réinitialisation de votre mot de passe — Secogroupe", html);
    }

    public void sendQuoteNotification(com.secogroupe.app.dto.QuoteRequestDto dto) {
        if (consoleModeEnabled) {
            log.info("╔══════════════ NOUVELLE DEMANDE DE DEVIS [mode console] ══════════╗");
            log.info("  Nom         : {} {}", dto.getFirstName(), dto.getLastName());
            log.info("  Email       : {}", dto.getEmail());
            log.info("  Téléphone   : {}", dto.getDirectDialNumber());
            log.info("  Entreprise  : {}", dto.getBusinessName());
            log.info("  Service     : {}", dto.getServiceCategory());
            log.info("  Ville/État  : {}, {}", dto.getCity(), dto.getState());
            log.info("  Newsletter  : {}", dto.isNewsletterOptIn());
            log.info("╚══════════════════════════════════════════════════════════════════╝");
            return;
        }

        String newsletter = dto.isNewsletterOptIn()
                ? "<span style='color:#27ae60;font-weight:bold;'>✔ Oui</span>"
                : "<span style='color:#aaa;'>Non</span>";

        String html = """
                <!DOCTYPE html>
                <html lang="fr">
                <head><meta charset="UTF-8"></head>
                <body style="font-family:Arial,sans-serif;background:#f4f4f4;padding:20px;">
                  <div style="max-width:600px;margin:auto;background:#fff;border-radius:8px;
                              padding:32px;box-shadow:0 2px 8px rgba(0,0,0,0.1);">
                    <h2 style="color:#2c3e50;margin-top:0;">📋 Nouvelle demande de devis</h2>
                    <table style="width:100%%;border-collapse:collapse;">
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;width:40%%;">Service / Catégorie</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Entreprise / Propriété</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Contact</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s %s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Téléphone</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Email</td>
                        <td style="padding:10px 14px;">
                          <a href="mailto:%s" style="color:#4a90e2;">%s</a>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Ville / État</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s, %s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Newsletter</td>
                        <td style="padding:10px 14px;">%s</td>
                      </tr>
                    </table>
                    <div style="margin-top:24px;text-align:center;">
                      <a href="mailto:%s"
                         style="background:#4a90e2;color:#fff;padding:12px 28px;border-radius:6px;
                                text-decoration:none;font-weight:bold;display:inline-block;">
                        Répondre à %s
                      </a>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(
                dto.getServiceCategory(), dto.getBusinessName(),
                dto.getFirstName(), dto.getLastName(),
                dto.getDirectDialNumber() != null ? dto.getDirectDialNumber() : "—",
                dto.getEmail(), dto.getEmail(),
                dto.getCity() != null ? dto.getCity() : "—",
                dto.getState() != null ? dto.getState() : "—",
                newsletter,
                dto.getEmail(), dto.getFirstName());

        send(fromAddress, "Nouvelle demande de devis — " + dto.getFirstName() + " " + dto.getLastName(), html, dto.getEmail());
    }

    public void sendQuoteConfirmation(com.secogroupe.app.dto.QuoteRequestDto dto) {
        if (consoleModeEnabled) {
            log.info("[mode console] Accusé de réception envoyé à {}", dto.getEmail());
            return;
        }

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head><meta charset="UTF-8"></head>
                <body style="font-family:Arial,sans-serif;background:#f4f4f4;padding:20px;">
                  <div style="max-width:520px;margin:auto;background:#fff;border-radius:8px;
                              padding:32px;box-shadow:0 2px 8px rgba(0,0,0,0.1);">
                    <h2 style="color:#2c3e50;margin-top:0;">Thank you, %s!</h2>
                    <p style="color:#555;">
                      We have received your quote request for <strong>%s</strong>
                      and our team will get back to you shortly.
                    </p>
                    <div style="background:#f0f4ff;border-left:4px solid #4a90e2;
                                padding:14px 18px;border-radius:4px;margin:20px 0;">
                      <p style="margin:0;color:#555;font-size:14px;">
                        <strong>Service requested:</strong> %s<br>
                        <strong>Business / Property:</strong> %s
                      </p>
                    </div>
                    <p style="color:#555;">
                      If you have any urgent questions, feel free to reach us at
                      <a href="mailto:%s" style="color:#4a90e2;">%s</a>.
                    </p>
                    <hr style="border:none;border-top:1px solid #eee;margin:24px 0;">
                    <p style="color:#aaa;font-size:12px;">
                      You are receiving this email because you submitted a quote request on secogroupe.com.
                    </p>
                  </div>
                </body>
                </html>
                """.formatted(
                dto.getFirstName(),
                dto.getBusinessName(),
                dto.getServiceCategory(),
                dto.getBusinessName(),
                fromAddress, fromAddress);

        send(dto.getEmail(), "We received your quote request — Secogroupe", html);
    }

    public void sendVendorNotification(com.secogroupe.app.dto.PreferredVendorRequestDto dto) {
        if (consoleModeEnabled) {
            log.info("╔══════════ NOUVELLE CANDIDATURE FOURNISSEUR [mode console] ═══════╗");
            log.info("  Entreprise  : {}", dto.getBusinessName());
            log.info("  Services    : {}", String.join(", ", dto.getServiceTypes()));
            log.info("  États       : {}", String.join(", ", dto.getStates()));
            log.info("  Villes      : {}", dto.getCities());
            log.info("  Contact     : {}", dto.getContactName());
            log.info("  Email       : {}", dto.getContactEmail());
            log.info("  Téléphone   : {}", dto.getContactPhone());
            log.info("  Site web    : {}", dto.getWebsite());
            log.info("  Notes       : {}", dto.getAdditionalNotes());
            log.info("╚══════════════════════════════════════════════════════════════════╝");
            return;
        }

        String website = (dto.getWebsite() != null && !dto.getWebsite().isBlank())
                ? "<a href='" + dto.getWebsite() + "' style='color:#4a90e2;'>" + dto.getWebsite() + "</a>"
                : "—";

        String html = """
                <!DOCTYPE html>
                <html lang="fr">
                <head><meta charset="UTF-8"></head>
                <body style="font-family:Arial,sans-serif;background:#f4f4f4;padding:20px;">
                  <div style="max-width:600px;margin:auto;background:#fff;border-radius:8px;
                              padding:32px;box-shadow:0 2px 8px rgba(0,0,0,0.1);">
                    <h2 style="color:#2c3e50;margin-top:0;">🤝 Nouvelle candidature fournisseur</h2>
                    <table style="width:100%%;border-collapse:collapse;">
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;width:40%%;">Entreprise</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Types de service</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">États couverts</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Villes desservies</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Contact</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Email</td>
                        <td style="padding:10px 14px;">
                          <a href="mailto:%s" style="color:#4a90e2;">%s</a>
                        </td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Téléphone</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Site web</td>
                        <td style="padding:10px 14px;">%s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Notes</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                    </table>
                    <div style="margin-top:24px;text-align:center;">
                      <a href="mailto:%s"
                         style="background:#4a90e2;color:#fff;padding:12px 28px;border-radius:6px;
                                text-decoration:none;font-weight:bold;display:inline-block;">
                        Répondre à %s
                      </a>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(
                dto.getBusinessName(),
                String.join(", ", dto.getServiceTypes()),
                String.join(", ", dto.getStates()),
                dto.getCities(),
                dto.getContactName(),
                dto.getContactEmail(), dto.getContactEmail(),
                dto.getContactPhone() != null ? dto.getContactPhone() : "—",
                website,
                dto.getAdditionalNotes() != null ? dto.getAdditionalNotes() : "—",
                dto.getContactEmail(), dto.getContactName());

        send(fromAddress, "Nouvelle candidature fournisseur — " + dto.getBusinessName(), html, dto.getContactEmail());
    }

    public void sendVendorConfirmation(com.secogroupe.app.dto.PreferredVendorRequestDto dto) {
        if (consoleModeEnabled) {
            log.info("[mode console] Accusé de réception fournisseur envoyé à {}", dto.getContactEmail());
            return;
        }

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head><meta charset="UTF-8"></head>
                <body style="font-family:Arial,sans-serif;background:#f4f4f4;padding:20px;">
                  <div style="max-width:520px;margin:auto;background:#fff;border-radius:8px;
                              padding:32px;box-shadow:0 2px 8px rgba(0,0,0,0.1);">
                    <h2 style="color:#2c3e50;margin-top:0;">Thank you, %s!</h2>
                    <p style="color:#555;">
                      We have received the preferred vendor application for <strong>%s</strong>.
                      Our partnerships team will review it and get back to you shortly.
                    </p>
                    <div style="background:#f0f4ff;border-left:4px solid #4a90e2;
                                padding:14px 18px;border-radius:4px;margin:20px 0;">
                      <p style="margin:0;color:#555;font-size:14px;">
                        <strong>Services offered:</strong> %s<br>
                        <strong>States covered:</strong> %s
                      </p>
                    </div>
                    <p style="color:#555;">
                      If you have any urgent questions, feel free to reach us at
                      <a href="mailto:%s" style="color:#4a90e2;">%s</a>.
                    </p>
                    <hr style="border:none;border-top:1px solid #eee;margin:24px 0;">
                    <p style="color:#aaa;font-size:12px;">
                      You are receiving this email because you submitted a preferred vendor application on secogroupe.com.
                    </p>
                  </div>
                </body>
                </html>
                """.formatted(
                dto.getContactName(),
                dto.getBusinessName(),
                String.join(", ", dto.getServiceTypes()),
                String.join(", ", dto.getStates()),
                fromAddress, fromAddress);

        send(dto.getContactEmail(), "We received your vendor application — Secogroupe", html);
    }

    public void sendApplicationNotification(com.secogroupe.app.dto.ApplicationRequestDto dto) {
        if (consoleModeEnabled) {
            log.info("╔══════════════ NOUVELLE CANDIDATURE [mode console] ═══════════════╗");
            log.info("  Nom         : {} {}", dto.getFirstName(), dto.getLastName());
            log.info("  Sexe        : {}", dto.getSex());
            log.info("  Email       : {}", dto.getEmail());
            log.info("  Téléphone   : {}", dto.getPhone());
            log.info("  Poste       : {}", dto.getPosition());
            log.info("  Ville       : {}", dto.getCity());
            log.info("  Adresse     : {}", dto.getFullAddress());
            log.info("  Expérience  : {}", dto.getExperience());
            log.info("  Langue      : {}", dto.getLanguage());
            log.info("  Statut légal: {}", dto.getLegalStatus());
            log.info("╚══════════════════════════════════════════════════════════════════╝");
            return;
        }

        String html = """
                <!DOCTYPE html>
                <html lang="fr">
                <head><meta charset="UTF-8"></head>
                <body style="font-family:Arial,sans-serif;background:#f4f4f4;padding:20px;">
                  <div style="max-width:600px;margin:auto;background:#fff;border-radius:8px;
                              padding:32px;box-shadow:0 2px 8px rgba(0,0,0,0.1);">
                    <h2 style="color:#2c3e50;margin-top:0;">👤 Nouvelle candidature</h2>
                    <table style="width:100%%;border-collapse:collapse;">
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;width:40%%;">Poste visé</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Candidat</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s %s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Email</td>
                        <td style="padding:10px 14px;">
                          <a href="mailto:%s" style="color:#4a90e2;">%s</a>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Téléphone</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Sexe</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Ville</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Adresse complète</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Expérience</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr style="background:#f8f9fa;">
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Langue</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:10px 14px;font-weight:bold;color:#555;">Statut légal</td>
                        <td style="padding:10px 14px;color:#2c3e50;">%s</td>
                      </tr>
                    </table>
                    <div style="margin-top:24px;text-align:center;">
                      <a href="mailto:%s"
                         style="background:#4a90e2;color:#fff;padding:12px 28px;border-radius:6px;
                                text-decoration:none;font-weight:bold;display:inline-block;">
                        Répondre à %s
                      </a>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(
                dto.getPosition(),
                dto.getFirstName(), dto.getLastName(),
                dto.getEmail(), dto.getEmail(),
                dto.getPhone(),
                dto.getSex(),
                dto.getCity(),
                dto.getFullAddress(),
                dto.getExperience(),
                dto.getLanguage(),
                dto.getLegalStatus(),
                dto.getEmail(), dto.getFirstName());

        send(fromAddress, "Nouvelle candidature — " + dto.getFirstName() + " " + dto.getLastName(), html, dto.getEmail());
    }

    public void sendApplicationConfirmation(com.secogroupe.app.dto.ApplicationRequestDto dto) {
        if (consoleModeEnabled) {
            log.info("[mode console] Accusé de réception candidature envoyé à {}", dto.getEmail());
            return;
        }

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head><meta charset="UTF-8"></head>
                <body style="font-family:Arial,sans-serif;background:#f4f4f4;padding:20px;">
                  <div style="max-width:520px;margin:auto;background:#fff;border-radius:8px;
                              padding:32px;box-shadow:0 2px 8px rgba(0,0,0,0.1);">
                    <h2 style="color:#2c3e50;margin-top:0;">Thank you, %s!</h2>
                    <p style="color:#555;">
                      We have received your application for the position of <strong>%s</strong>
                      and our recruitment team will get back to you shortly.
                    </p>
                    <div style="background:#f0f4ff;border-left:4px solid #4a90e2;
                                padding:14px 18px;border-radius:4px;margin:20px 0;">
                      <p style="margin:0;color:#555;font-size:14px;">
                        <strong>Position applied for:</strong> %s
                      </p>
                    </div>
                    <p style="color:#555;">
                      If you have any urgent questions, feel free to reach us at
                      <a href="mailto:%s" style="color:#4a90e2;">%s</a>.
                    </p>
                    <hr style="border:none;border-top:1px solid #eee;margin:24px 0;">
                    <p style="color:#aaa;font-size:12px;">
                      You are receiving this email because you submitted a job application on secogroupe.com.
                    </p>
                  </div>
                </body>
                </html>
                """.formatted(
                dto.getFirstName(),
                dto.getPosition(),
                dto.getPosition(),
                fromAddress, fromAddress);

        send(dto.getEmail(), "We received your application — Secogroupe", html);
    }
}
