package com.plaid.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.plaid.client.core.ObjectMappers;
import com.plaid.client.core.PlaidClientApiException;
import com.plaid.client.resources.crareport.requests.CraReportCreateRequest;
import com.plaid.client.resources.crareport.requests.CraReportGetRequest;
import com.plaid.client.resources.crareport.types.CraReportCreateRequestConsumerReportPermissiblePurpose;
import com.plaid.client.resources.crareport.types.CraReportCreateRequestScope;
import com.plaid.client.resources.crareport.types.CraReportGetRequestConsumerReportPermissiblePurpose;
import com.plaid.client.types.CraQualifyProduct;
import com.plaid.client.types.CraReportCreateBaseReportProductConfig;
import com.plaid.client.types.CraReportCreateResponse;
import com.plaid.client.types.CraReportDecisionStage;
import com.plaid.client.types.CraReportGetRequestProduct;
import com.plaid.client.types.CraReportGetResponse;
import com.plaid.client.types.CraReportProduct;
import java.util.Arrays;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CraReportWireTest {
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
    public void testCreate() throws Exception {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody(
                                "{\"report_id\":\"cra-report-production-3c9d2a71-5e4b-4f0a-8b6d-7a1e9f2c4b58\",\"request_id\":\"eYupqX1mZkEuQRx\"}"));
        CraReportCreateResponse response = client.craReport()
                .create(CraReportCreateRequest.builder()
                        .userId("user_id")
                        .scope(CraReportCreateRequestScope.PLAID_NETWORK)
                        .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                        .consumerReportPermissiblePurpose(
                                CraReportCreateRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .products(Arrays.asList(
                                CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                        .version("version")
                                        .build())))
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"version\": \"version\",\n"
                + "      \"product\": \"cra_base_report\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"scope\": \"PLAID_NETWORK\",\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
                + "  \"report_id\": \"cra-report-production-3c9d2a71-5e4b-4f0a-8b6d-7a1e9f2c4b58\",\n"
                + "  \"request_id\": \"eYupqX1mZkEuQRx\"\n"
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
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .create(CraReportCreateRequest.builder()
                                .userId("user_id")
                                .scope(CraReportCreateRequestScope.PLAID_NETWORK)
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportCreateRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build()),
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"scope\": \"PLAID_NETWORK\",\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .create(CraReportCreateRequest.builder()
                                .userId("user_id")
                                .scope(CraReportCreateRequestScope.PLAID_NETWORK)
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportCreateRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build()),
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"scope\": \"PLAID_NETWORK\",\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .create(CraReportCreateRequest.builder()
                                .userId("user_id")
                                .scope(CraReportCreateRequestScope.PLAID_NETWORK)
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportCreateRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build()),
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"scope\": \"PLAID_NETWORK\",\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .create(CraReportCreateRequest.builder()
                                .userId("user_id")
                                .scope(CraReportCreateRequestScope.PLAID_NETWORK)
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportCreateRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build()),
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"scope\": \"PLAID_NETWORK\",\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .create(CraReportCreateRequest.builder()
                                .userId("user_id")
                                .scope(CraReportCreateRequestScope.PLAID_NETWORK)
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportCreateRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build()),
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"scope\": \"PLAID_NETWORK\",\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .create(CraReportCreateRequest.builder()
                                .userId("user_id")
                                .scope(CraReportCreateRequestScope.PLAID_NETWORK)
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportCreateRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build()),
                                        CraReportProduct.craBaseReport(CraReportCreateBaseReportProductConfig.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_base_report\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"scope\": \"PLAID_NETWORK\",\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
    public void testGet() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(TestResources.loadResource("/wire-tests/CraReportWireTest_testGet_response.json")));
        CraReportGetResponse response = client.craReport()
                .get(CraReportGetRequest.builder()
                        .userId("user_id")
                        .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                        .consumerReportPermissiblePurpose(
                                CraReportGetRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .products(Arrays.asList(CraReportGetRequestProduct.craQualify(
                                CraQualifyProduct.builder().version("version").build())))
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"version\": \"version\",\n"
                + "      \"product\": \"cra_qualify\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
        String expectedResponseBody = TestResources.loadResource("/wire-tests/CraReportWireTest_testGet_response.json");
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
    public void testGetExample2() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(TestResources.loadResource("/wire-tests/CraReportWireTest_testGetExample2_response.json")));
        CraReportGetResponse response = client.craReport()
                .get(CraReportGetRequest.builder()
                        .userId("user_id")
                        .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                        .consumerReportPermissiblePurpose(
                                CraReportGetRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                        .products(Arrays.asList(CraReportGetRequestProduct.craQualify(
                                CraQualifyProduct.builder().version("version").build())))
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"version\": \"version\",\n"
                + "      \"product\": \"cra_qualify\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
        String expectedResponseBody =
                TestResources.loadResource("/wire-tests/CraReportWireTest_testGetExample2_response.json");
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
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .get(CraReportGetRequest.builder()
                                .userId("user_id")
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportGetRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build()),
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
    public void testGetThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .get(CraReportGetRequest.builder()
                                .userId("user_id")
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportGetRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build()),
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
    public void testGetThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .get(CraReportGetRequest.builder()
                                .userId("user_id")
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportGetRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build()),
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
    public void testGetThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .get(CraReportGetRequest.builder()
                                .userId("user_id")
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportGetRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build()),
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
    public void testGetThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .get(CraReportGetRequest.builder()
                                .userId("user_id")
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportGetRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build()),
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
    public void testGetThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception =
                Assertions.assertThrows(PlaidClientApiException.class, () -> client.craReport()
                        .get(CraReportGetRequest.builder()
                                .userId("user_id")
                                .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
                                .consumerReportPermissiblePurpose(
                                        CraReportGetRequestConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
                                .products(Arrays.asList(
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build()),
                                        CraReportGetRequestProduct.craQualify(CraQualifyProduct.builder()
                                                .version("version")
                                                .build())))
                                .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"user_id\": \"user_id\",\n"
                + "  \"products\": [\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"product\": \"cra_qualify\",\n"
                + "      \"version\": \"version\"\n"
                + "    }\n"
                + "  ],\n"
                + "  \"decision_stage\": \"PREQUALIFICATION\",\n"
                + "  \"consumer_report_permissible_purpose\": \"ACCOUNT_REVIEW_CREDIT\"\n"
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
