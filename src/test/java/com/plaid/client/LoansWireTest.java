package com.plaid.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.plaid.client.core.ObjectMappers;
import com.plaid.client.core.PlaidClientApiException;
import com.plaid.client.resources.loans.requests.CraLoansApplicationsRegisterRequest;
import com.plaid.client.resources.loans.requests.CraLoansRegisterRequest;
import com.plaid.client.resources.loans.requests.CraLoansUnregisterRequest;
import com.plaid.client.resources.loans.requests.CraLoansUpdateRequest;
import com.plaid.client.types.CraLoanApplication;
import com.plaid.client.types.CraLoanApplicationDecision;
import com.plaid.client.types.CraLoanClosedStatus;
import com.plaid.client.types.CraLoanOpenedStatus;
import com.plaid.client.types.CraLoanPaymentSchedule;
import com.plaid.client.types.CraLoanRegister;
import com.plaid.client.types.CraLoanStatus;
import com.plaid.client.types.CraLoanType;
import com.plaid.client.types.CraLoanUnregister;
import com.plaid.client.types.CraLoanUnregisterResponse;
import com.plaid.client.types.CraLoanUpdate;
import com.plaid.client.types.CraLoansApplicationsRegisterResponse;
import com.plaid.client.types.CraLoansRegisterResponse;
import com.plaid.client.types.CraLoansUpdateResponse;
import java.time.LocalDate;
import java.util.Arrays;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LoansWireTest {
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
    public void testRegisterApplications() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"request_id\":\"LhQf0THi8SH1yJm\"}"));
        CraLoansApplicationsRegisterResponse response = client.loans()
                .registerApplications(CraLoansApplicationsRegisterRequest.builder()
                        .applications(Arrays.asList(CraLoanApplication.builder()
                                .userToken("user_token")
                                .applicationId("application_id")
                                .type(CraLoanType.PERSONAL)
                                .decision(CraLoanApplicationDecision.APPROVED)
                                .build()))
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"applications\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    }\n"
                + "  ]\n"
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
        String expectedResponseBody = "" + "{\n" + "  \"request_id\": \"LhQf0THi8SH1yJm\"\n" + "}";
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
    public void testRegisterApplicationsThrowsPlaidClientApiException() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .registerApplications(CraLoansApplicationsRegisterRequest.builder()
                        .applications(Arrays.asList(
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build(),
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"applications\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterApplicationsThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .registerApplications(CraLoansApplicationsRegisterRequest.builder()
                        .applications(Arrays.asList(
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build(),
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"applications\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterApplicationsThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .registerApplications(CraLoansApplicationsRegisterRequest.builder()
                        .applications(Arrays.asList(
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build(),
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"applications\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterApplicationsThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .registerApplications(CraLoansApplicationsRegisterRequest.builder()
                        .applications(Arrays.asList(
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build(),
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"applications\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterApplicationsThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .registerApplications(CraLoansApplicationsRegisterRequest.builder()
                        .applications(Arrays.asList(
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build(),
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"applications\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterApplicationsThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .registerApplications(CraLoansApplicationsRegisterRequest.builder()
                        .applications(Arrays.asList(
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build(),
                                CraLoanApplication.builder()
                                        .userToken("user_token")
                                        .applicationId("application_id")
                                        .type(CraLoanType.PERSONAL)
                                        .decision(CraLoanApplicationDecision.APPROVED)
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"applications\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"application_id\": \"application_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"decision\": \"APPROVED\"\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegister() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"request_id\":\"LhQf0THi8SH1yJm\"}"));
        CraLoansRegisterResponse response = client.loans()
                .register(CraLoansRegisterRequest.builder()
                        .loans(Arrays.asList(CraLoanRegister.builder()
                                .userToken("user_token")
                                .loanId("loan_id")
                                .type(CraLoanType.PERSONAL)
                                .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                .openedDate(LocalDate.parse("2023-01-15"))
                                .openedWithStatus(CraLoanOpenedStatus.builder()
                                        .status(CraLoanStatus.APPROVED)
                                        .date(LocalDate.parse("2023-01-15"))
                                        .build())
                                .build()))
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
        String expectedResponseBody = "" + "{\n" + "  \"request_id\": \"LhQf0THi8SH1yJm\"\n" + "}";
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
    public void testRegisterThrowsPlaidClientApiException() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .register(CraLoansRegisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .register(CraLoansRegisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .register(CraLoansRegisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .register(CraLoansRegisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .register(CraLoansRegisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testRegisterThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .register(CraLoansRegisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanRegister.builder()
                                        .userToken("user_token")
                                        .loanId("loan_id")
                                        .type(CraLoanType.PERSONAL)
                                        .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                                        .openedDate(LocalDate.parse("2023-01-15"))
                                        .openedWithStatus(CraLoanOpenedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"user_token\": \"user_token\",\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"type\": \"PERSONAL\",\n"
                + "      \"payment_schedule\": \"DAILY\",\n"
                + "      \"opened_date\": \"2023-01-15\",\n"
                + "      \"opened_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testUpdate() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"request_id\":\"LhQf0THi8SH1yJm\"}"));
        CraLoansUpdateResponse response = client.loans()
                .update(CraLoansUpdateRequest.builder()
                        .loans(Arrays.asList(CraLoanUpdate.builder().build()))
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"loans\": [\n" + "    {}\n" + "  ]\n" + "}";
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
        String expectedResponseBody = "" + "{\n" + "  \"request_id\": \"LhQf0THi8SH1yJm\"\n" + "}";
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
    public void testUpdateThrowsPlaidClientApiException() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .update(CraLoansUpdateRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUpdate.builder().build(),
                                CraLoanUpdate.builder().build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"loans\": [\n" + "    {},\n" + "    {}\n" + "  ]\n" + "}";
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
    public void testUpdateThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .update(CraLoansUpdateRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUpdate.builder().build(),
                                CraLoanUpdate.builder().build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"loans\": [\n" + "    {},\n" + "    {}\n" + "  ]\n" + "}";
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
    public void testUpdateThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .update(CraLoansUpdateRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUpdate.builder().build(),
                                CraLoanUpdate.builder().build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"loans\": [\n" + "    {},\n" + "    {}\n" + "  ]\n" + "}";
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
    public void testUpdateThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .update(CraLoansUpdateRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUpdate.builder().build(),
                                CraLoanUpdate.builder().build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"loans\": [\n" + "    {},\n" + "    {}\n" + "  ]\n" + "}";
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
    public void testUpdateThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .update(CraLoansUpdateRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUpdate.builder().build(),
                                CraLoanUpdate.builder().build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"loans\": [\n" + "    {},\n" + "    {}\n" + "  ]\n" + "}";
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
    public void testUpdateThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .update(CraLoansUpdateRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUpdate.builder().build(),
                                CraLoanUpdate.builder().build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = "" + "{\n" + "  \"loans\": [\n" + "    {},\n" + "    {}\n" + "  ]\n" + "}";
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
    public void testUnregister() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"request_id\":\"LhQf0THi8SH1yJm\"}"));
        CraLoanUnregisterResponse response = client.loans()
                .unregister(CraLoansUnregisterRequest.builder()
                        .loans(Arrays.asList(CraLoanUnregister.builder()
                                .loanId("loan_id")
                                .closedWithStatus(CraLoanClosedStatus.builder()
                                        .status(CraLoanStatus.APPROVED)
                                        .date(LocalDate.parse("2023-01-15"))
                                        .build())
                                .build()))
                        .build());
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
        String expectedResponseBody = "" + "{\n" + "  \"request_id\": \"LhQf0THi8SH1yJm\"\n" + "}";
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
    public void testUnregisterThrowsPlaidClientApiException() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .unregister(CraLoansUnregisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testUnregisterThrowsPlaidClientApiException2() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .unregister(CraLoansUnregisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testUnregisterThrowsPlaidClientApiException3() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .unregister(CraLoansUnregisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testUnregisterThrowsPlaidClientApiException4() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .unregister(CraLoansUnregisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testUnregisterThrowsPlaidClientApiException5() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .unregister(CraLoansUnregisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
    public void testUnregisterThrowsPlaidClientApiException6() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("{}"));
        PlaidClientApiException exception = Assertions.assertThrows(PlaidClientApiException.class, () -> client.loans()
                .unregister(CraLoansUnregisterRequest.builder()
                        .loans(Arrays.asList(
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build(),
                                CraLoanUnregister.builder()
                                        .loanId("loan_id")
                                        .closedWithStatus(CraLoanClosedStatus.builder()
                                                .status(CraLoanStatus.APPROVED)
                                                .date(LocalDate.parse("2023-01-15"))
                                                .build())
                                        .build()))
                        .build()));
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
                + "{\n"
                + "  \"loans\": [\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    },\n"
                + "    {\n"
                + "      \"loan_id\": \"loan_id\",\n"
                + "      \"closed_with_status\": {\n"
                + "        \"status\": \"APPROVED\",\n"
                + "        \"date\": \"2023-01-15\"\n"
                + "      }\n"
                + "    }\n"
                + "  ]\n"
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
