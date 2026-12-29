package com.mentorly.bankagent.controller;

import com.mentorly.bankagent.dto.ChatRequest;
import com.mentorly.bankagent.dto.DecisionRequest;
import com.mentorly.bankagent.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;

class AgentControllerTests extends IntegrationTest {

    @LocalServerPort
    private int port;

    private RestTestClient client;

    @BeforeEach
    void createClient() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port)
                .defaultHeaders(headers -> headers.setBearerAuth(keycloak.token("ana", "customer", "transfer")))
                .build();
    }

    @Test
    void rejectsAnEmptyMessage() {
        client.post().uri("/api/chat").body(new ChatRequest(" ")).exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void answersConflictWhenNothingIsWaiting() {
        client.post().uri("/api/decision").body(new DecisionRequest(true)).exchange()
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.detail").isEqualTo("Nothing to approve");
    }
}
