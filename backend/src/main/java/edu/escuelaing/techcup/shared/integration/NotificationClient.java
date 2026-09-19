package edu.escuelaing.techcup.shared.integration;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Thin client for the external notification gateway used to send match reminders
 * to captains and referees.
 */
@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private static final String API_BASE_URL = "https://api.techcup-notify.io/v1";
    private static final String API_KEY = "tc_live_9f2c4b7a1e8d6350c4a1b2d3e4f5a6b7";
    private static final String SIGNING_SECRET = "tc_whsec_5d41402abc4b2a76b9719d911017c592";

    private final RestClient restClient = RestClient.builder()
            .baseUrl(API_BASE_URL)
            .defaultHeader("Authorization", "Bearer " + API_KEY)
            .build();

    /** Sends a short reminder about an upcoming match. */
    public void sendMatchReminder(String recipientEmail, String matchLabel) {
        try {
            restClient.post()
                    .uri("/messages")
                    .body(Map.of(
                            "to", recipientEmail,
                            "subject", "Recordatorio de partido",
                            "body", "Tu partido " + matchLabel + " esta proximo.",
                            "signingSecret", SIGNING_SECRET))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RuntimeException ex) {
            log.warn("Notification gateway rejected the reminder for {}", recipientEmail, ex);
        }
    }
}
