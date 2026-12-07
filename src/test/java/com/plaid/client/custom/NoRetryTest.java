package com.plaid.client.custom;

import com.plaid.client.PlaidClient;
import com.plaid.client.core.Environment;
import com.plaid.client.core.PlaidClientApiException;
import com.plaid.client.resources.transfer.requests.TransferCreateRequest;
import java.util.stream.Stream;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Plaid's SDKs don't retry by default: a retried /transfer/create can move money twice. This test is
 * maintained by Plaid (listed in .fernignore) and fails if regeneration turns default retries back on.
 */
public class NoRetryTest {
    private MockWebServer server;

    @BeforeEach
    public void setup() throws Exception {
        server = new MockWebServer();
        server.start();
    }

    @AfterEach
    public void teardown() throws Exception {
        server.shutdown();
    }

    // 408 is left out: OkHttp itself resends a request once after a 408, as the previous SDK's
    // client also does, independent of the SDK's retry setting.
    static Stream<Integer> retryableStatuses() {
        return Stream.of(429, 500, 502, 503, 504);
    }

    @ParameterizedTest
    @MethodSource("retryableStatuses")
    public void defaultClientSendsOneRequest(int status) {
        for (int i = 0; i < 3; i++) {
            server.enqueue(new MockResponse()
                    .setResponseCode(status)
                    .setBody("{\"error_type\":\"API_ERROR\",\"error_code\":\"INTERNAL_SERVER_ERROR\",\"error_message\":\"m\",\"display_message\":null,\"request_id\":\"r\"}"));
        }
        PlaidClient client = PlaidClient.builder()
                .environment(Environment.custom(server.url("/").toString()))
                .clientId("client_id")
                .secret("secret")
                .build();
        PlaidClientApiException error = Assertions.assertThrows(
                PlaidClientApiException.class,
                () -> client.transfer()
                        .create(TransferCreateRequest.builder()
                                .accessToken("access_token")
                                .accountId("account_id")
                                .authorizationId("authorization_id")
                                .description("payment")
                                .build()));
        Assertions.assertEquals(status, error.statusCode());
        Assertions.assertEquals(1, server.getRequestCount());
    }
}
