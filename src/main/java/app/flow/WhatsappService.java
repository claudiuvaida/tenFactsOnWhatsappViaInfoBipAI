package app.flow;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class WhatsappService {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final String apiKey;
    private final String baseUrl;
    private final String senderNumber;

    private static final String MESSAGES_ENDPOINT = "/whatsapp/1/message/image";
    // *** USE THE NAME OF YOUR APPROVED TEMPLATE HERE ***
    private static final String TEMPLATE_NAME = "daily_funny_fact_new";

    public WhatsappService(String apiKey, String baseUrl, String senderNumber) {
        // Ensure HTTPS protocol is present and normalize the URL
        if (baseUrl != null && !baseUrl.startsWith("https://")) {
            baseUrl = "https://" + baseUrl.replaceAll("^https?://", "");
        }
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.senderNumber = senderNumber;
    }

    public void sendImageMessage(String hostedImageUrl, String recipientId) throws IOException {
        if (this.apiKey == null || this.baseUrl == null || this.senderNumber == null) {
            System.err.println("❌ Infobip configuration is incomplete. Message not sent.");
            return;
        }

        // --- FINAL, MINIFIED, ROBUST JSON PAYLOAD ---
        // We use the components structure for reliability, which is accepted for media.
        String jsonFilePath = "src/main/json/infoBipSendImage.json";

// The method you are in (sendMessage) already declares 'throws IOException',
// so you can use Files.readString() directly.
        String json = Files.readString(Paths.get(jsonFilePath));
        String messageBody = String.format(json,
                this.senderNumber, recipientId, hostedImageUrl);
        // ----------------------------------------------

        String fullUrl = this.baseUrl + MESSAGES_ENDPOINT;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .header("Authorization", "App " + this.apiKey)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(messageBody))
                .build();

        System.out.println("\n--- WHATSAPP ACTION (Final Attempt) ---");
        System.out.println("-> Template: " + TEMPLATE_NAME);

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("✅ Infobip API Status Code: " + response.statusCode());
            if (response.statusCode() == 200 || response.statusCode() == 202) {
                System.out.println("🎉 Message request sent successfully to Infobip.");
            } else {
                System.err.println("❌ Infobip Error Details (Body): " + response.body());
            }

        } catch (IOException | InterruptedException e) {
            System.err.println("❌ ERROR: Failed to send message via Infobip API.");
            System.err.println("Details: " + e.getMessage());
        }
    }
}
