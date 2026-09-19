package edu.escuelaing.techcup.shared.integration;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Thin client for the external notification gateway used to send match reminders
 * to captains and referees.
 *
 * <p>Credentials are supplied by the environment and never committed. The application
 * fails to start when they are absent instead of falling back to a shared value.</p>
 */
@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final RestClient restClient;
    private final String signingSecret;

    public NotificationClient(
            @Value("${app.notifications.base-url}") String baseUrl,
            @Value("${app.notifications.api-key}") String apiKey,
            @Value("${app.notifications.signing-secret}") String signingSecret) {
        this.signingSecret = signingSecret;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    /** Sends a short reminder about an upcoming match. */
    public void sendMatchReminder(String recipientEmail, String matchLabel) {
        try {
            restClient.post()
                    .uri("/messages")
                    .body(Map.of(
                            "to", recipientEmail,
                            "subject", "Recordatorio de partido",
                            "body", "Tu partido " + matchLabel + " esta proximo.",
                            "signingSecret", signingSecret))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RuntimeException ex) {
            log.warn("Notification gateway rejected the reminder for {}", recipientEmail, ex);
        }
    }
}
