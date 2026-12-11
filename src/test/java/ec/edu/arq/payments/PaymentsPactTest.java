package ec.edu.arq.payments;

import java.net.URI;
import java.util.Map;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "payments-api", pactVersion = PactSpecVersion.V3)
class PaymentsPactTest {
    @Pact(consumer = "orders-ui", provider = "payments-api")
    public RequestResponsePact authorize(PactDslWithProvider builder) {
        return builder
                .uponReceiving("una solicitud de autorización válida")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                        .stringValue("orderId", "order-42")
                        .integerType("amountInCents", 2599)
                        .stringValue("currency", "USD"))
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                        .stringType("authorizationId", "auth-001")
                        .stringValue("status", "APPROVED"))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "authorize")
    void readsApprovedAuthorization(MockServer server) throws Exception {
        var client = new PaymentsClient(URI.create(server.getUrl()));

        assertEquals(new PaymentsClient.Authorization("auth-001", "APPROVED"),
                client.authorize("order-42", 2599, "USD"));
    }
}
