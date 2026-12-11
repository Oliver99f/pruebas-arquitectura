package ec.edu.arq.payments;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

public class PaymentsClient {
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();
    private final URI baseUri;

    public PaymentsClient(URI baseUri) {
        this.baseUri = baseUri;
    }

    public Authorization authorize(String orderId, long amountInCents, String currency)
            throws IOException, InterruptedException {
        String body = json.writeValueAsString(Map.of(
                "orderId", orderId, "amountInCents", amountInCents, "currency", currency));
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve("/payments/authorize"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("El servicio de pagos respondió HTTP " + response.statusCode());
        }
        return json.readValue(response.body(), Authorization.class);
    }

    public record Authorization(String authorizationId, String status) {
    }
}
