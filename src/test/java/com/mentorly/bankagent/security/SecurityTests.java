package com.mentorly.bankagent.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Date;

import com.mentorly.bankagent.dto.ChatRequest;
import com.mentorly.bankagent.dto.DecisionRequest;
import com.mentorly.bankagent.service.AccountService;
import com.mentorly.bankagent.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** Real HTTP requests with real signed tokens, through the whole filter chain. */
class SecurityTests extends IntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private AccountService accountService;

    private RestTestClient client;

    @BeforeEach
    void createClient() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void withoutATokenNobodyGetsIn() {
        client.post().uri("/api/chat").body(new ChatRequest("What is my balance?")).exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().valueMatches(HttpHeaders.WWW_AUTHENTICATE, "Bearer.*");
        assertThat(claude.requests).isEmpty();
    }

    @Test
    void theOldHeaderNoLongerOpensAnything() {
        client.post().uri("/api/chat").header("X-Customer", "luis")
                .body(new ChatRequest("What is my balance?")).exchange()
                .expectStatus().isUnauthorized();
        assertThat(claude.requests).isEmpty();
    }

    @Test
    void aFakeHeaderCannotChangeTheCustomerInTheToken() {
        claude.calls("getBalance", "{}").says("You have $1250.00");

        client.post().uri("/api/chat").header("X-Customer", "luis")
                .headers(headers -> headers.setBearerAuth(keycloak.token("ana", "customer")))
                .body(new ChatRequest("What is my balance?")).exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.text").isEqualTo("You have $1250.00");

        // the tool read Ana's account, not the one in the header
        assertThat(claude.requests.getLast()).contains("1250.00").doesNotContain("300.00");
    }

    @Test
    void aTokenSignedWithAnotherKeyIsRejected() {
        chat(keycloak.signWithAnotherKey(keycloak.claims("ana", "customer").build()))
                .expectStatus().isUnauthorized();
    }

    @Test
    void anExpiredTokenIsRejected() {
        Date fiveMinutesAgo = Date.from(Instant.now().minusSeconds(300));

        chat(keycloak.sign(keycloak.claims("ana", "customer").expirationTime(fiveMinutesAgo).build()))
                .expectStatus().isUnauthorized();
    }

    @Test
    void aTokenForAnotherApiIsRejected() {
        chat(keycloak.sign(keycloak.claims("ana", "customer").audience("another-api").build()))
                .expectStatus().isUnauthorized();
    }

    @Test
    void aTokenWithoutACustomerIdIsRejected() {
        chat(keycloak.sign(keycloak.claims("ana", "customer").claim("customer_id", null).build()))
                .expectStatus().isUnauthorized();
    }

    @Test
    void aUserWhoIsNotACustomerIsForbidden() {
        chat(keycloak.token("ana")).expectStatus().isForbidden();
    }

    @Test
    void onlyTheTransferRoleCanMoveMoney() {
        claude.calls("transferMoney", "{\"to\":\"ana\",\"amount\":50}").says("Done");
        chat(keycloak.token("luis", "customer")).expectStatus().isOk();

        approve(keycloak.token("luis", "customer")).expectStatus().isForbidden();
        assertThat(accountService.getBalance("luis")).isEqualByComparingTo("300");

        approve(keycloak.token("luis", "customer", "transfer")).expectStatus().isOk();
        assertThat(accountService.getBalance("luis")).isEqualByComparingTo("250");
    }

    private ResponseSpec chat(String token) {
        return client.post().uri("/api/chat").headers(headers -> headers.setBearerAuth(token))
                .body(new ChatRequest("What is my balance?")).exchange();
    }

    private ResponseSpec approve(String token) {
        return client.post().uri("/api/decision").headers(headers -> headers.setBearerAuth(token))
                .body(new DecisionRequest(true)).exchange();
    }
}
