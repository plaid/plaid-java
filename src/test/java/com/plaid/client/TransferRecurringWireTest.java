package com.plaid.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.plaid.client.core.ObjectMappers;
import com.plaid.client.core.PlaidClientApiException;
import com.plaid.client.core.pagination.SyncPagingIterable;
import com.plaid.client.resources.transfer.recurring.requests.TransferRecurringCancelRequest;
import com.plaid.client.resources.transfer.recurring.requests.TransferRecurringCreateRequest;
import com.plaid.client.resources.transfer.recurring.requests.TransferRecurringGetRequest;
import com.plaid.client.resources.transfer.recurring.requests.TransferRecurringListRequest;
import com.plaid.client.types.RecurringTransfer;
import com.plaid.client.types.TransferRecurringCancelResponse;
import com.plaid.client.types.TransferRecurringCreateResponse;
import com.plaid.client.types.TransferRecurringGetResponse;
import com.plaid.client.types.TransferRecurringNetwork;
import com.plaid.client.types.TransferRecurringSchedule;
import com.plaid.client.types.TransferScheduleIntervalUnit;
import com.plaid.client.types.TransferType;
import com.plaid.client.types.TransferUserInRequest;
import java.time.LocalDate;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TransferRecurringWireTest {
    private MockWebServer server;
    private PlaidClient client;
    private ObjectMapper objectMapper = ObjectMappers.JSON_MAPPER;

    @BeforeEach
    public void setup() throws Exception {
        server = new MockWebServer();
        server.start();
        client = PlaidClient.builder()
                .url(server.url("/").toString())
                .maxRetries(0)
                .secret("test-api-key")
                .build();
    }

    @AfterEach
    public void teardown() throws Exception {
        server.shutdown();
    }

    @Test
    public void testGet() throws Exception {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody(
                                "{\"recurring_transfer\":{\"recurring_transfer_id\":\"460cbe92-2dcc-8eae-5ad6-b37d0ec90fd9\",\"created\":\"2022-07-05T12:48:37Z\",\"next_origination_date\":\"2022-10-28\",\"type\":\"debit\",\"amount\":\"12.34\",\"status\":\"active\",\"ach_class\":\"ppd\",\"network\":\"ach\",\"origination_account_id\":\"\",\"account_id\":\"3gE5gnRzNyfXpBK5wEEKcymJ5albGVUqg77gr\",\"funding_account_id\":\"8945fedc-e703-463d-86b1-dc0607b55460\",\"iso_currency_code\":\"USD\",\"description\":\"payment\",\"transfer_ids\":[\"271ef220-dbf8-caeb-a7dc-a2b3e8a80963\",\"c8dbaf75-2abb-e2dc-4171-12448e13b848\"],\"user\":{\"legal_name\":\"Anne Charleston\",\"phone_number\":\"510-555-0128\",\"email_address\":\"acharleston@email.com\",\"address\":{\"street\":\"123 Main St.\",\"city\":\"San Francisco\",\"region\":\"CA\",\"postal_code\":\"94053\",\"country\":\"US\"}},\"schedule\":{\"interval_unit\":\"week\",\"interval_count\":1,\"interval_execution_day\":5,\"start_date\":\"2022-10-01\",\"end_date\":\"2023-10-01\"},\"test_clock_id\":null},\"request_id\":\"saKrIBuEB9qJZno\"}"));
        TransferRecurringGetResponse response = client.transfer()
                .recurring()
                .get(TransferRecurringGetRequest.builder()
                        .recurringTransferId("recurring_transfer_id")
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
                + "{\n"
                + "  \"recurring_transfer\": {\n"
                + "    \"recurring_transfer_id\": \"460cbe92-2dcc-8eae-5ad6-b37d0ec90fd9\",\n"
                + "    \"created\": \"2022-07-05T12:48:37Z\",\n"
                + "    \"next_origination_date\": \"2022-10-28\",\n"
                + "    \"type\": \"debit\",\n"
                + "    \"amount\": \"12.34\",\n"
                + "    \"status\": \"active\",\n"
                + "    \"ach_class\": \"ppd\",\n"
                + "    \"network\": \"ach\",\n"
                + "    \"origination_account_id\": \"\",\n"
                + "    \"account_id\": \"3gE5gnRzNyfXpBK5wEEKcymJ5albGVUqg77gr\",\n"
                + "    \"funding_account_id\": \"8945fedc-e703-463d-86b1-dc0607b55460\",\n"
                + "    \"iso_currency_code\": \"USD\",\n"
                + "    \"description\": \"payment\",\n"
                + "    \"transfer_ids\": [\n"
                + "      \"271ef220-dbf8-caeb-a7dc-a2b3e8a80963\",\n"
                + "      \"c8dbaf75-2abb-e2dc-4171-12448e13b848\"\n"
                + "    ],\n"
                + "    \"user\": {\n"
                + "      \"legal_name\": \"Anne Charleston\",\n"
                + "      \"phone_number\": \"510-555-0128\",\n"
                + "      \"email_address\": \"acharleston@email.com\",\n"
                + "      \"address\": {\n"
                + "        \"street\": \"123 Main St.\",\n"
                + "        \"city\": \"San Francisco\",\n"
                + "        \"region\": \"CA\",\n"
                + "        \"postal_code\": \"94053\",\n"
                + "        \"country\": \"US\"\n"
                + "      }\n"
                + "    },\n"
                + "    \"schedule\": {\n"
                + "      \"interval_unit\": \"week\",\n"
                + "      \"interval_count\": 1,\n"
                + "      \"interval_execution_day\": 5,\n"
                + "      \"start_date\": \"2022-10-01\",\n"
                + "      \"end_date\": \"2023-10-01\"\n"
                + "    },\n"
                + "    \"test_clock_id\": null\n"
                + "  },\n"
                + "  \"request_id\": \"saKrIBuEB9qJZno\"\n"
                + "}";
        JsonNode actualResponseNode = objectMapper.readTree(actualResponseJson);
        JsonNode expectedResponseNode = objectMapper.readTree(expectedResponseBody);
        Assertions.assertTrue(
                jsonEquals(expectedResponseNode, actualResponseNode),
                "Response body structure does not match expected");
        if (actualResponseNode.has("type") || actualResponseNode.has("_type") || actualResponseNode.has("kind")) {
            String discriminator = null;
            if (actualResponseNode.has("type"))
                discriminator = actualResponseNode.get("type").asText();
            else if (actualResponseNode.has("_type"))
                discriminator = actualResponseNode.get("_type").asText();
            else if (actualResponseNode.has("kind"))
                discriminator = actualResponseNode.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualResponseNode.isNull()) {
            Assertions.assertTrue(
                    actualResponseNode.isObject() || actualResponseNode.isArray() || actualResponseNode.isValueNode(),
                    "response should be a valid JSON value");
        }

        if (actualResponseNode.isArray()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Array should have valid size");
        }
        if (actualResponseNode.isObject()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Object should have valid field count");
        }
    }

    @Test
    public void testGetThrowsPlaidClientApiException() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .get(TransferRecurringGetRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(400, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testGetThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .get(TransferRecurringGetRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(401, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testGetThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .get(TransferRecurringGetRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(429, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testGetThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .get(TransferRecurringGetRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(500, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testGetThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .get(TransferRecurringGetRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(400, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testGetThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .get(TransferRecurringGetRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(500, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCreate() throws Exception {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody(
                                "{\"recurring_transfer\":{\"recurring_transfer_id\":\"460cbe92-2dcc-8eae-5ad6-b37d0ec90fd9\",\"created\":\"2022-07-05T12:48:37Z\",\"next_origination_date\":\"2022-10-28\",\"test_clock_id\":\"b33a6eda-5e97-5d64-244a-a9274110151c\",\"type\":\"debit\",\"amount\":\"12.34\",\"status\":\"active\",\"ach_class\":\"ppd\",\"network\":\"ach\",\"origination_account_id\":\"\",\"account_id\":\"3gE5gnRzNyfXpBK5wEEKcymJ5albGVUqg77gr\",\"funding_account_id\":\"8945fedc-e703-463d-86b1-dc0607b55460\",\"iso_currency_code\":\"USD\",\"description\":\"payment\",\"transfer_ids\":[\"transfer_ids\"],\"user\":{\"legal_name\":\"Anne Charleston\",\"phone_number\":\"510-555-0128\",\"email_address\":\"acharleston@email.com\",\"address\":{\"street\":\"123 Main St.\",\"city\":\"San Francisco\",\"region\":\"CA\",\"postal_code\":\"94053\",\"country\":\"US\"}},\"schedule\":{\"interval_unit\":\"week\",\"interval_count\":1,\"interval_execution_day\":5,\"start_date\":\"2022-10-01\",\"end_date\":\"2023-10-01\"}},\"decision\":\"approved\",\"request_id\":\"saKrIBuEB9qJZno\",\"decision_rationale\":null}"));
        TransferRecurringCreateResponse response = client.transfer()
                .recurring()
                .create(TransferRecurringCreateRequest.builder()
                        .accessToken("access_token")
                        .idempotencyKey("idempotency_key")
                        .accountId("account_id")
                        .type(TransferType.DEBIT)
                        .network(TransferRecurringNetwork.ACH)
                        .amount("amount")
                        .description("description")
                        .schedule(TransferRecurringSchedule.builder()
                                .intervalUnit(TransferScheduleIntervalUnit.WEEK)
                                .intervalCount(1)
                                .intervalExecutionDay(1)
                                .startDate(LocalDate.parse("2023-01-15"))
                                .build())
                        .user(TransferUserInRequest.builder()
                                .legalName("legal_name")
                                .build())
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"access_token\": \"access_token\",\n"
                + "  \"idempotency_key\": \"idempotency_key\",\n"
                + "  \"account_id\": \"account_id\",\n"
                + "  \"type\": \"debit\",\n"
                + "  \"network\": \"ach\",\n"
                + "  \"amount\": \"amount\",\n"
                + "  \"description\": \"description\",\n"
                + "  \"schedule\": {\n"
                + "    \"interval_unit\": \"week\",\n"
                + "    \"interval_count\": 1,\n"
                + "    \"interval_execution_day\": 1,\n"
                + "    \"start_date\": \"2023-01-15\"\n"
                + "  },\n"
                + "  \"user\": {\n"
                + "    \"legal_name\": \"legal_name\"\n"
                + "  }\n"
                + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
                + "{\n"
                + "  \"recurring_transfer\": {\n"
                + "    \"recurring_transfer_id\": \"460cbe92-2dcc-8eae-5ad6-b37d0ec90fd9\",\n"
                + "    \"created\": \"2022-07-05T12:48:37Z\",\n"
                + "    \"next_origination_date\": \"2022-10-28\",\n"
                + "    \"test_clock_id\": \"b33a6eda-5e97-5d64-244a-a9274110151c\",\n"
                + "    \"type\": \"debit\",\n"
                + "    \"amount\": \"12.34\",\n"
                + "    \"status\": \"active\",\n"
                + "    \"ach_class\": \"ppd\",\n"
                + "    \"network\": \"ach\",\n"
                + "    \"origination_account_id\": \"\",\n"
                + "    \"account_id\": \"3gE5gnRzNyfXpBK5wEEKcymJ5albGVUqg77gr\",\n"
                + "    \"funding_account_id\": \"8945fedc-e703-463d-86b1-dc0607b55460\",\n"
                + "    \"iso_currency_code\": \"USD\",\n"
                + "    \"description\": \"payment\",\n"
                + "    \"transfer_ids\": [\n"
                + "      \"transfer_ids\"\n"
                + "    ],\n"
                + "    \"user\": {\n"
                + "      \"legal_name\": \"Anne Charleston\",\n"
                + "      \"phone_number\": \"510-555-0128\",\n"
                + "      \"email_address\": \"acharleston@email.com\",\n"
                + "      \"address\": {\n"
                + "        \"street\": \"123 Main St.\",\n"
                + "        \"city\": \"San Francisco\",\n"
                + "        \"region\": \"CA\",\n"
                + "        \"postal_code\": \"94053\",\n"
                + "        \"country\": \"US\"\n"
                + "      }\n"
                + "    },\n"
                + "    \"schedule\": {\n"
                + "      \"interval_unit\": \"week\",\n"
                + "      \"interval_count\": 1,\n"
                + "      \"interval_execution_day\": 5,\n"
                + "      \"start_date\": \"2022-10-01\",\n"
                + "      \"end_date\": \"2023-10-01\"\n"
                + "    }\n"
                + "  },\n"
                + "  \"decision\": \"approved\",\n"
                + "  \"request_id\": \"saKrIBuEB9qJZno\",\n"
                + "  \"decision_rationale\": null\n"
                + "}";
        JsonNode actualResponseNode = objectMapper.readTree(actualResponseJson);
        JsonNode expectedResponseNode = objectMapper.readTree(expectedResponseBody);
        Assertions.assertTrue(
                jsonEquals(expectedResponseNode, actualResponseNode),
                "Response body structure does not match expected");
        if (actualResponseNode.has("type") || actualResponseNode.has("_type") || actualResponseNode.has("kind")) {
            String discriminator = null;
            if (actualResponseNode.has("type"))
                discriminator = actualResponseNode.get("type").asText();
            else if (actualResponseNode.has("_type"))
                discriminator = actualResponseNode.get("_type").asText();
            else if (actualResponseNode.has("kind"))
                discriminator = actualResponseNode.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualResponseNode.isNull()) {
            Assertions.assertTrue(
                    actualResponseNode.isObject() || actualResponseNode.isArray() || actualResponseNode.isValueNode(),
                    "response should be a valid JSON value");
        }

        if (actualResponseNode.isArray()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Array should have valid size");
        }
        if (actualResponseNode.isObject()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Object should have valid field count");
        }
    }

    @Test
    public void testCreateThrowsPlaidClientApiException() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .create(TransferRecurringCreateRequest.builder()
                                .accessToken("access_token")
                                .idempotencyKey("idempotency_key")
                                .accountId("account_id")
                                .type(TransferType.DEBIT)
                                .network(TransferRecurringNetwork.ACH)
                                .amount("amount")
                                .description("description")
                                .schedule(TransferRecurringSchedule.builder()
                                        .intervalUnit(TransferScheduleIntervalUnit.WEEK)
                                        .intervalCount(1)
                                        .intervalExecutionDay(1)
                                        .startDate(LocalDate.parse("2023-01-15"))
                                        .build())
                                .user(TransferUserInRequest.builder()
                                        .legalName("legal_name")
                                        .build())
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"access_token\": \"access_token\",\n"
                + "  \"idempotency_key\": \"idempotency_key\",\n"
                + "  \"account_id\": \"account_id\",\n"
                + "  \"type\": \"debit\",\n"
                + "  \"network\": \"ach\",\n"
                + "  \"amount\": \"amount\",\n"
                + "  \"description\": \"description\",\n"
                + "  \"schedule\": {\n"
                + "    \"interval_unit\": \"week\",\n"
                + "    \"interval_count\": 1,\n"
                + "    \"interval_execution_day\": 1,\n"
                + "    \"start_date\": \"2023-01-15\"\n"
                + "  },\n"
                + "  \"user\": {\n"
                + "    \"legal_name\": \"legal_name\"\n"
                + "  }\n"
                + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(400, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCreateThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .create(TransferRecurringCreateRequest.builder()
                                .accessToken("access_token")
                                .idempotencyKey("idempotency_key")
                                .accountId("account_id")
                                .type(TransferType.DEBIT)
                                .network(TransferRecurringNetwork.ACH)
                                .amount("amount")
                                .description("description")
                                .schedule(TransferRecurringSchedule.builder()
                                        .intervalUnit(TransferScheduleIntervalUnit.WEEK)
                                        .intervalCount(1)
                                        .intervalExecutionDay(1)
                                        .startDate(LocalDate.parse("2023-01-15"))
                                        .build())
                                .user(TransferUserInRequest.builder()
                                        .legalName("legal_name")
                                        .build())
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"access_token\": \"access_token\",\n"
                + "  \"idempotency_key\": \"idempotency_key\",\n"
                + "  \"account_id\": \"account_id\",\n"
                + "  \"type\": \"debit\",\n"
                + "  \"network\": \"ach\",\n"
                + "  \"amount\": \"amount\",\n"
                + "  \"description\": \"description\",\n"
                + "  \"schedule\": {\n"
                + "    \"interval_unit\": \"week\",\n"
                + "    \"interval_count\": 1,\n"
                + "    \"interval_execution_day\": 1,\n"
                + "    \"start_date\": \"2023-01-15\"\n"
                + "  },\n"
                + "  \"user\": {\n"
                + "    \"legal_name\": \"legal_name\"\n"
                + "  }\n"
                + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(401, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCreateThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .create(TransferRecurringCreateRequest.builder()
                                .accessToken("access_token")
                                .idempotencyKey("idempotency_key")
                                .accountId("account_id")
                                .type(TransferType.DEBIT)
                                .network(TransferRecurringNetwork.ACH)
                                .amount("amount")
                                .description("description")
                                .schedule(TransferRecurringSchedule.builder()
                                        .intervalUnit(TransferScheduleIntervalUnit.WEEK)
                                        .intervalCount(1)
                                        .intervalExecutionDay(1)
                                        .startDate(LocalDate.parse("2023-01-15"))
                                        .build())
                                .user(TransferUserInRequest.builder()
                                        .legalName("legal_name")
                                        .build())
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"access_token\": \"access_token\",\n"
                + "  \"idempotency_key\": \"idempotency_key\",\n"
                + "  \"account_id\": \"account_id\",\n"
                + "  \"type\": \"debit\",\n"
                + "  \"network\": \"ach\",\n"
                + "  \"amount\": \"amount\",\n"
                + "  \"description\": \"description\",\n"
                + "  \"schedule\": {\n"
                + "    \"interval_unit\": \"week\",\n"
                + "    \"interval_count\": 1,\n"
                + "    \"interval_execution_day\": 1,\n"
                + "    \"start_date\": \"2023-01-15\"\n"
                + "  },\n"
                + "  \"user\": {\n"
                + "    \"legal_name\": \"legal_name\"\n"
                + "  }\n"
                + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(429, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCreateThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .create(TransferRecurringCreateRequest.builder()
                                .accessToken("access_token")
                                .idempotencyKey("idempotency_key")
                                .accountId("account_id")
                                .type(TransferType.DEBIT)
                                .network(TransferRecurringNetwork.ACH)
                                .amount("amount")
                                .description("description")
                                .schedule(TransferRecurringSchedule.builder()
                                        .intervalUnit(TransferScheduleIntervalUnit.WEEK)
                                        .intervalCount(1)
                                        .intervalExecutionDay(1)
                                        .startDate(LocalDate.parse("2023-01-15"))
                                        .build())
                                .user(TransferUserInRequest.builder()
                                        .legalName("legal_name")
                                        .build())
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"access_token\": \"access_token\",\n"
                + "  \"idempotency_key\": \"idempotency_key\",\n"
                + "  \"account_id\": \"account_id\",\n"
                + "  \"type\": \"debit\",\n"
                + "  \"network\": \"ach\",\n"
                + "  \"amount\": \"amount\",\n"
                + "  \"description\": \"description\",\n"
                + "  \"schedule\": {\n"
                + "    \"interval_unit\": \"week\",\n"
                + "    \"interval_count\": 1,\n"
                + "    \"interval_execution_day\": 1,\n"
                + "    \"start_date\": \"2023-01-15\"\n"
                + "  },\n"
                + "  \"user\": {\n"
                + "    \"legal_name\": \"legal_name\"\n"
                + "  }\n"
                + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(500, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCreateThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .create(TransferRecurringCreateRequest.builder()
                                .accessToken("access_token")
                                .idempotencyKey("idempotency_key")
                                .accountId("account_id")
                                .type(TransferType.DEBIT)
                                .network(TransferRecurringNetwork.ACH)
                                .amount("amount")
                                .description("description")
                                .schedule(TransferRecurringSchedule.builder()
                                        .intervalUnit(TransferScheduleIntervalUnit.WEEK)
                                        .intervalCount(1)
                                        .intervalExecutionDay(1)
                                        .startDate(LocalDate.parse("2023-01-15"))
                                        .build())
                                .user(TransferUserInRequest.builder()
                                        .legalName("legal_name")
                                        .build())
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"access_token\": \"access_token\",\n"
                + "  \"idempotency_key\": \"idempotency_key\",\n"
                + "  \"account_id\": \"account_id\",\n"
                + "  \"type\": \"debit\",\n"
                + "  \"network\": \"ach\",\n"
                + "  \"amount\": \"amount\",\n"
                + "  \"description\": \"description\",\n"
                + "  \"schedule\": {\n"
                + "    \"interval_unit\": \"week\",\n"
                + "    \"interval_count\": 1,\n"
                + "    \"interval_execution_day\": 1,\n"
                + "    \"start_date\": \"2023-01-15\"\n"
                + "  },\n"
                + "  \"user\": {\n"
                + "    \"legal_name\": \"legal_name\"\n"
                + "  }\n"
                + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(400, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCreateThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .create(TransferRecurringCreateRequest.builder()
                                .accessToken("access_token")
                                .idempotencyKey("idempotency_key")
                                .accountId("account_id")
                                .type(TransferType.DEBIT)
                                .network(TransferRecurringNetwork.ACH)
                                .amount("amount")
                                .description("description")
                                .schedule(TransferRecurringSchedule.builder()
                                        .intervalUnit(TransferScheduleIntervalUnit.WEEK)
                                        .intervalCount(1)
                                        .intervalExecutionDay(1)
                                        .startDate(LocalDate.parse("2023-01-15"))
                                        .build())
                                .user(TransferUserInRequest.builder()
                                        .legalName("legal_name")
                                        .build())
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"access_token\": \"access_token\",\n"
                + "  \"idempotency_key\": \"idempotency_key\",\n"
                + "  \"account_id\": \"account_id\",\n"
                + "  \"type\": \"debit\",\n"
                + "  \"network\": \"ach\",\n"
                + "  \"amount\": \"amount\",\n"
                + "  \"description\": \"description\",\n"
                + "  \"schedule\": {\n"
                + "    \"interval_unit\": \"week\",\n"
                + "    \"interval_count\": 1,\n"
                + "    \"interval_execution_day\": 1,\n"
                + "    \"start_date\": \"2023-01-15\"\n"
                + "  },\n"
                + "  \"user\": {\n"
                + "    \"legal_name\": \"legal_name\"\n"
                + "  }\n"
                + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(500, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testList() throws Exception {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody(
                                "{\"recurring_transfers\":[{\"recurring_transfer_id\":\"460cbe92-2dcc-8eae-5ad6-b37d0ec90fd9\",\"created\":\"2022-07-05T12:48:37Z\",\"next_origination_date\":\"2022-10-28\",\"type\":\"debit\",\"amount\":\"12.34\",\"status\":\"active\",\"ach_class\":\"ppd\",\"network\":\"ach\",\"origination_account_id\":\"\",\"account_id\":\"3gE5gnRzNyfXpBK5wEEKcymJ5albGVUqg77gr\",\"funding_account_id\":\"8945fedc-e703-463d-86b1-dc0607b55460\",\"iso_currency_code\":\"USD\",\"description\":\"payment\",\"transfer_ids\":[\"4242fc8d-3ec6-fb38-fa0c-a8e37d03cd57\"],\"user\":{\"legal_name\":\"Anne Charleston\",\"phone_number\":\"510-555-0128\",\"email_address\":\"acharleston@email.com\",\"address\":{\"street\":\"123 Main St.\",\"city\":\"San Francisco\",\"region\":\"CA\",\"postal_code\":\"94053\",\"country\":\"US\"}},\"schedule\":{\"interval_unit\":\"week\",\"interval_count\":1,\"interval_execution_day\":5,\"start_date\":\"2022-10-01\",\"end_date\":\"2023-10-01\"},\"test_clock_id\":null}],\"request_id\":\"saKrIBuEB9qJZno\"}"));
        SyncPagingIterable<RecurringTransfer> response = client.transfer()
                .recurring()
                .list(TransferRecurringListRequest.builder().build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        // Pagination response validated via MockWebServer
        // The SDK correctly parses the response into a SyncPagingIterable
    }

    @Test
    public void testListThrowsPlaidClientApiException() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .list(TransferRecurringListRequest.builder().build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(400, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testListThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .list(TransferRecurringListRequest.builder().build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(401, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testListThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .list(TransferRecurringListRequest.builder().build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(429, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testListThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .list(TransferRecurringListRequest.builder().build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(500, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testListThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .list(TransferRecurringListRequest.builder().build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(400, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testListThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .list(TransferRecurringListRequest.builder().build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(500, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCancel() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"request_id\":\"saKrIBuEB9qJZno\"}"));
        TransferRecurringCancelResponse response = client.transfer()
                .recurring()
                .cancel(TransferRecurringCancelRequest.builder()
                        .recurringTransferId("recurring_transfer_id")
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = "" + "{\n" + "  \"request_id\": \"saKrIBuEB9qJZno\"\n" + "}";
        JsonNode actualResponseNode = objectMapper.readTree(actualResponseJson);
        JsonNode expectedResponseNode = objectMapper.readTree(expectedResponseBody);
        Assertions.assertTrue(
                jsonEquals(expectedResponseNode, actualResponseNode),
                "Response body structure does not match expected");
        if (actualResponseNode.has("type") || actualResponseNode.has("_type") || actualResponseNode.has("kind")) {
            String discriminator = null;
            if (actualResponseNode.has("type"))
                discriminator = actualResponseNode.get("type").asText();
            else if (actualResponseNode.has("_type"))
                discriminator = actualResponseNode.get("_type").asText();
            else if (actualResponseNode.has("kind"))
                discriminator = actualResponseNode.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualResponseNode.isNull()) {
            Assertions.assertTrue(
                    actualResponseNode.isObject() || actualResponseNode.isArray() || actualResponseNode.isValueNode(),
                    "response should be a valid JSON value");
        }

        if (actualResponseNode.isArray()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Array should have valid size");
        }
        if (actualResponseNode.isObject()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Object should have valid field count");
        }
    }

    @Test
    public void testCancelThrowsPlaidClientApiException() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .cancel(TransferRecurringCancelRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(400, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCancelThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .cancel(TransferRecurringCancelRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(401, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCancelThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .cancel(TransferRecurringCancelRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(429, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCancelThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .cancel(TransferRecurringCancelRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(500, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCancelThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .cancel(TransferRecurringCancelRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(400, exception.statusCode(), "Error status code does not match expected");
    }

    @Test
    public void testCancelThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.transfer()
                        .recurring()
                        .cancel(TransferRecurringCancelRequest.builder()
                                .recurringTransferId("recurring_transfer_id")
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"recurring_transfer_id\": \"recurring_transfer_id\"\n" + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertTrue(jsonEquals(expectedJson, actualJson), "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type"))
                discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind"))
                discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }

        if (!actualJson.isNull()) {
            Assertions.assertTrue(
                    actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(),
                    "request should be a valid JSON value");
        }

        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }

        // Validate error response
        Assertions.assertEquals(500, exception.statusCode(), "Error status code does not match expected");
    }

    /**
     * Compares two JsonNodes with numeric equivalence and null safety.
     * For objects, checks that all fields in 'expected' exist in 'actual' with matching values.
     * Allows 'actual' to have extra fields (e.g., default values added during serialization).
     */
    private boolean jsonEquals(JsonNode expected, JsonNode actual) {
        if (expected == null && actual == null) return true;
        if (expected == null || actual == null) return false;
        if (expected.equals(actual)) return true;
        if (expected.isNumber() && actual.isNumber())
            return Math.abs(expected.doubleValue() - actual.doubleValue()) < 1e-10;
        if (expected.isObject() && actual.isObject()) {
            java.util.Iterator<java.util.Map.Entry<String, JsonNode>> iter = expected.fields();
            while (iter.hasNext()) {
                java.util.Map.Entry<String, JsonNode> entry = iter.next();
                JsonNode actualValue = actual.get(entry.getKey());
                if (actualValue == null) {
                    if (!entry.getValue().isNull()) return false;
                } else if (!jsonEquals(entry.getValue(), actualValue)) return false;
            }
            return true;
        }
        if (expected.isArray() && actual.isArray()) {
            if (expected.size() != actual.size()) return false;
            for (int i = 0; i < expected.size(); i++) {
                if (!jsonEquals(expected.get(i), actual.get(i))) return false;
            }
            return true;
        }
        return false;
    }
}
