package com.mentorly.bankagent.controller;

import com.mentorly.bankagent.dto.ChatRequest;
import com.mentorly.bankagent.dto.DecisionRequest;
import com.mentorly.bankagent.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

class AgentControllerTests extends IntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private RestTestClient client;

    @BeforeEach
    void createClient() {
        client = RestTestClient.bindToApplicationContext(context)
                .defaultHeader("X-Customer", "ana")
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
