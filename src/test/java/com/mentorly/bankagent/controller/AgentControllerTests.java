package com.mentorly.bankagent.controller;

import com.mentorly.bankagent.dto.ChatRequest;
import com.mentorly.bankagent.dto.DecisionRequest;
import com.mentorly.bankagent.support.IntegrationTest;
import org.junit.jupiter.api.Test;

class AgentControllerTests extends IntegrationTest {

    private static final String ANA = keycloak.token("ana", "customer", "transfer");

    @Test
    void rejectsAnEmptyMessage() {
        client.post().uri("/api/chat").headers(bearer(ANA)).body(new ChatRequest(" ")).exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void answersConflictWhenNothingIsWaiting() {
        client.post().uri("/api/decision").headers(bearer(ANA)).body(new DecisionRequest(true)).exchange()
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.detail").isEqualTo("Nothing to approve");
    }
}
