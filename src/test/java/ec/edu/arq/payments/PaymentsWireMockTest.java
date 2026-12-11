package ec.edu.arq.payments;

import java.io.IOException;
import java.net.URI;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentsWireMockTest {
    @RegisterExtension
    static final WireMockExtension PAYMENTS = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void surfacesUnavailablePaymentService() {
        String path = "/payments/authorize";
        String body = """
                {"orderId":"order-42","amountInCents":2599,"currency":"USD"}
                """;
        PAYMENTS.stubFor(post(urlEqualTo(path))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(body))
                .willReturn(aResponse().withStatus(503)));
        var client = new PaymentsClient(URI.create(PAYMENTS.baseUrl()));

        var error = assertThrows(IOException.class, () -> client.authorize("order-42", 2599, "USD"));

        assertEquals("El servicio de pagos respondió HTTP 503", error.getMessage());
        PAYMENTS.verify(1, postRequestedFor(urlEqualTo(path)).withRequestBody(equalToJson(body)));
    }
}
