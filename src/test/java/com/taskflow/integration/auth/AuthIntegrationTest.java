package com.taskflow.integration.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.taskflow.integration.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AuthIntegrationTest extends PostgresIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void registersUserAndReturnsCreatedUser() {
        String email = "user-" + UUID.randomUUID() + "@example.com";
        Map<String, Object> request = Map.of(
                "name", "Integration User",
                "email", email,
                "password", "password123"
        );

        ResponseEntity<JsonNode> response = restTemplate.postForEntity(url("/auth/register"), request, JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().path("id").asText()).isNotBlank();
        assertThat(response.getBody().path("name").asText()).isEqualTo("Integration User");
        assertThat(response.getBody().path("email").asText()).isEqualTo(email);
        assertThat(response.getBody().path("created_at").asText()).isNotBlank();
    }

    @Test
    void logsInSeedUserAndReturnsJwtToken() {
        Map<String, Object> request = Map.of(
                "email", "test@example.com",
                "password", "password123"
        );

        ResponseEntity<JsonNode> response = restTemplate.postForEntity(url("/auth/login"), request, JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().path("access_token").asText()).isNotBlank();
        assertThat(response.getBody().path("expires_at").asText()).isNotBlank();
        assertThat(response.getBody().path("user").path("email").asText()).isEqualTo("test@example.com");
    }

    @Test
    void rejectsInvalidCredentials() {
        Map<String, Object> request = Map.of(
                "email", "test@example.com",
                "password", "wrong-password"
        );

        ResponseEntity<JsonNode> response = restTemplate.postForEntity(url("/auth/login"), request, JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().path("error").asText()).isEqualTo("invalid credentials");
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
