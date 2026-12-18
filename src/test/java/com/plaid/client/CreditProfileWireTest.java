package com.plaid.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.plaid.client.core.ObjectMappers;
import com.plaid.client.core.PlaidClientApiException;
import com.plaid.client.resources.credit.profile.requests.CraCreditProfileReportGetRequest;
import com.plaid.client.types.ConsumerReportPermissiblePurpose;
import com.plaid.client.types.CraCreditProfileInquiryType;
import com.plaid.client.types.CraCreditProfileReportGetResponse;
import com.plaid.client.types.CraCreditProfileReportType;
import com.plaid.client.types.CraCreditProfileReportVersion;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CreditProfileWireTest {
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
    public void testGetReport() throws Exception {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody(
                                "{\"report\":{\"date_retrieved\":\"2024-01-15T10:30:00Z\",\"inquiry_type\":\"SOFT_INQUIRY\",\"client_report_id\":\"loan-app-12345\",\"lend_scores\":[{\"score\":null,\"reason_codes\":[\"reason_codes\"],\"variant\":\"variant\",\"error_reason\":null,\"error_code\":null}],\"cashflow_insights_attributes\":{\"key\":\"value\"},\"network_insights_attributes\":{\"key\":\"value\"},\"metadata\":null},\"request_id\":\"eYupqX1mZkEuQRx\",\"user_id\":\"usr_123456abcdef\",\"warnings\":[{\"warning_type\":\"warning_type\",\"warning_code\":\"IDENTITY_UNAVAILABLE\",\"cause\":{\"item_id\":\"item_id\"}}]}"));
        CraCreditProfileReportGetResponse response = client.credit()
                .profile()
                .getReport(CraCreditProfileReportGetRequest.builder()
                        .userId("user_id")
                        .consumerReportPermissiblePurpose(ConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .clientReportId("client_report_id")
                        .reportType(CraCreditProfileReportType.QUALIFY)
                        .inquiryType(CraCreditProfileInquiryType.SOFT_INQUIRY)
                        .version(CraCreditProfileReportVersion.V1)
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\",\n"
                + "  \"client_report_id\": \"client_report_id\",\n"
                + "  \"report_type\": \"QUALIFY\",\n"
                + "  \"inquiry_type\": \"SOFT_INQUIRY\",\n"
                + "  \"version\": \"v1\"\n"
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
                + "  \"report\": {\n"
                + "    \"date_retrieved\": \"2024-01-15T10:30:00Z\",\n"
                + "    \"inquiry_type\": \"SOFT_INQUIRY\",\n"
                + "    \"client_report_id\": \"loan-app-12345\",\n"
                + "    \"lend_scores\": [\n"
                + "      {\n"
                + "        \"score\": null,\n"
                + "        \"reason_codes\": [\n"
                + "          \"reason_codes\"\n"
                + "        ],\n"
                + "        \"variant\": \"variant\",\n"
                + "        \"error_reason\": null,\n"
                + "        \"error_code\": null\n"
                + "      }\n"
                + "    ],\n"
                + "    \"cashflow_insights_attributes\": {\n"
                + "      \"key\": \"value\"\n"
                + "    },\n"
                + "    \"network_insights_attributes\": {\n"
                + "      \"key\": \"value\"\n"
                + "    },\n"
                + "    \"metadata\": null\n"
                + "  },\n"
                + "  \"request_id\": \"eYupqX1mZkEuQRx\",\n"
                + "  \"user_id\": \"usr_123456abcdef\",\n"
                + "  \"warnings\": [\n"
                + "    {\n"
                + "      \"warning_type\": \"warning_type\",\n"
                + "      \"warning_code\": \"IDENTITY_UNAVAILABLE\",\n"
                + "      \"cause\": {\n"
                + "        \"item_id\": \"item_id\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testGetReportThrowsPlaidClientApiException() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.credit()
                .profile()
                .getReport(CraCreditProfileReportGetRequest.builder()
                        .userId("user_id")
                        .consumerReportPermissiblePurpose(ConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .clientReportId("client_report_id")
                        .reportType(CraCreditProfileReportType.QUALIFY)
                        .inquiryType(CraCreditProfileInquiryType.SOFT_INQUIRY)
                        .version(CraCreditProfileReportVersion.V1)
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\",\n"
                + "  \"client_report_id\": \"client_report_id\",\n"
                + "  \"report_type\": \"QUALIFY\",\n"
                + "  \"inquiry_type\": \"SOFT_INQUIRY\",\n"
                + "  \"version\": \"v1\"\n"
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
    public void testGetReportThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.credit()
                .profile()
                .getReport(CraCreditProfileReportGetRequest.builder()
                        .userId("user_id")
                        .consumerReportPermissiblePurpose(ConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .clientReportId("client_report_id")
                        .reportType(CraCreditProfileReportType.QUALIFY)
                        .inquiryType(CraCreditProfileInquiryType.SOFT_INQUIRY)
                        .version(CraCreditProfileReportVersion.V1)
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\",\n"
                + "  \"client_report_id\": \"client_report_id\",\n"
                + "  \"report_type\": \"QUALIFY\",\n"
                + "  \"inquiry_type\": \"SOFT_INQUIRY\",\n"
                + "  \"version\": \"v1\"\n"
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
    public void testGetReportThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.credit()
                .profile()
                .getReport(CraCreditProfileReportGetRequest.builder()
                        .userId("user_id")
                        .consumerReportPermissiblePurpose(ConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .clientReportId("client_report_id")
                        .reportType(CraCreditProfileReportType.QUALIFY)
                        .inquiryType(CraCreditProfileInquiryType.SOFT_INQUIRY)
                        .version(CraCreditProfileReportVersion.V1)
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\",\n"
                + "  \"client_report_id\": \"client_report_id\",\n"
                + "  \"report_type\": \"QUALIFY\",\n"
                + "  \"inquiry_type\": \"SOFT_INQUIRY\",\n"
                + "  \"version\": \"v1\"\n"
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
    public void testGetReportThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.credit()
                .profile()
                .getReport(CraCreditProfileReportGetRequest.builder()
                        .userId("user_id")
                        .consumerReportPermissiblePurpose(ConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .clientReportId("client_report_id")
                        .reportType(CraCreditProfileReportType.QUALIFY)
                        .inquiryType(CraCreditProfileInquiryType.SOFT_INQUIRY)
                        .version(CraCreditProfileReportVersion.V1)
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\",\n"
                + "  \"client_report_id\": \"client_report_id\",\n"
                + "  \"report_type\": \"QUALIFY\",\n"
                + "  \"inquiry_type\": \"SOFT_INQUIRY\",\n"
                + "  \"version\": \"v1\"\n"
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
    public void testGetReportThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.credit()
                .profile()
                .getReport(CraCreditProfileReportGetRequest.builder()
                        .userId("user_id")
                        .consumerReportPermissiblePurpose(ConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .clientReportId("client_report_id")
                        .reportType(CraCreditProfileReportType.QUALIFY)
                        .inquiryType(CraCreditProfileInquiryType.SOFT_INQUIRY)
                        .version(CraCreditProfileReportVersion.V1)
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\",\n"
                + "  \"client_report_id\": \"client_report_id\",\n"
                + "  \"report_type\": \"QUALIFY\",\n"
                + "  \"inquiry_type\": \"SOFT_INQUIRY\",\n"
                + "  \"version\": \"v1\"\n"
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
    public void testGetReportThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.credit()
                .profile()
                .getReport(CraCreditProfileReportGetRequest.builder()
                        .userId("user_id")
                        .consumerReportPermissiblePurpose(ConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .clientReportId("client_report_id")
                        .reportType(CraCreditProfileReportType.QUALIFY)
                        .inquiryType(CraCreditProfileInquiryType.SOFT_INQUIRY)
                        .version(CraCreditProfileReportVersion.V1)
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\",\n"
                + "  \"client_report_id\": \"client_report_id\",\n"
                + "  \"report_type\": \"QUALIFY\",\n"
                + "  \"inquiry_type\": \"SOFT_INQUIRY\",\n"
                + "  \"version\": \"v1\"\n"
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
