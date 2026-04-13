package com.taskflow.integration.task;

import com.fasterxml.jackson.databind.JsonNode;
import com.taskflow.integration.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TaskIntegrationTest extends PostgresIntegrationTest {

    private static final String PROJECT_ID = "33333333-3333-3333-3333-333333333333";
    private static final String TEAMMATE_ID = "22222222-2222-2222-2222-222222222222";

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void listsSeedTasksUsingStatusAndAssigneeFilters() {
        String token = loginAsSeedUser();

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                url("/projects/" + PROJECT_ID + "/tasks?status=in_progress&assignee=" + TEAMMATE_ID),
                HttpMethod.GET,
                authorizedRequest(token),
                JsonNode.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().path("items")).hasSize(1);
        assertThat(response.getBody().path("items").get(0).path("status").asText()).isEqualTo("in_progress");
        assertThat(response.getBody().path("items").get(0).path("assignee").path("id").asText()).isEqualTo(TEAMMATE_ID);
    }

    @Test
    void createsUpdatesAndDeletesTaskThroughApi() {
        String token = loginAsSeedUser();

        Map<String, Object> createRequest = Map.of(
                "title", "Ship integration test task",
                "description", "Created from the integration test suite.",
                "priority", "high",
                "assignee_id", TEAMMATE_ID,
                "due_date", "2026-04-20"
        );

        ResponseEntity<JsonNode> createResponse = restTemplate.exchange(
                url("/projects/" + PROJECT_ID + "/tasks"),
                HttpMethod.POST,
                authorizedRequest(createRequest, token),
                JsonNode.class
        );

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResponse.getBody()).isNotNull();
        String createdTaskId = createResponse.getBody().path("id").asText();
        assertThat(createdTaskId).isNotBlank();
        assertThat(createResponse.getBody().path("status").asText()).isEqualTo("todo");
        assertThat(createResponse.getBody().path("priority").asText()).isEqualTo("high");
        assertThat(createResponse.getBody().path("assignee").path("id").asText()).isEqualTo(TEAMMATE_ID);

        Map<String, Object> updateRequest = new LinkedHashMap<>();
        updateRequest.put("status", "done");
        updateRequest.put("assignee_id", null);
        updateRequest.put("due_date", null);
        updateRequest.put("description", null);

        ResponseEntity<JsonNode> updateResponse = restTemplate.exchange(
                url("/tasks/" + createdTaskId),
                HttpMethod.PATCH,
                authorizedRequest(updateRequest, token),
                JsonNode.class
        );

        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updateResponse.getBody()).isNotNull();
        assertThat(updateResponse.getBody().path("status").asText()).isEqualTo("done");
        assertThat(updateResponse.getBody().path("assignee").isNull()).isTrue();
        assertThat(updateResponse.getBody().path("due_date").isNull()).isTrue();
        assertThat(updateResponse.getBody().path("description").isNull()).isTrue();

        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                url("/tasks/" + createdTaskId),
                HttpMethod.DELETE,
                authorizedRequest(token),
                Void.class
        );

        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    private String loginAsSeedUser() {
        Map<String, Object> request = Map.of(
                "email", "test@example.com",
                "password", "password123"
        );

        ResponseEntity<JsonNode> response = restTemplate.postForEntity(url("/auth/login"), request, JsonNode.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        return response.getBody().path("access_token").asText();
    }

    private HttpEntity<Void> authorizedRequest(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return new HttpEntity<>(headers);
    }

    private HttpEntity<Map<String, Object>> authorizedRequest(Map<String, Object> body, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
