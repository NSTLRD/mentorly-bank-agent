package com.mentorly.bankagent.controller;

import java.math.BigDecimal;

import com.mentorly.bankagent.service.AccountService;
import com.mentorly.bankagent.support.IntegrationTest;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

class AccountControllerTests extends IntegrationTest {

    @Autowired
    private AccountService accountService;

    @Test
    void returnsTheBalanceAndTheNewestMovementFirst() {
        accountService.transfer("ana", "luis", new BigDecimal("100"));

        client.get().uri("/api/account").headers(bearer(keycloak.token("ana", "customer"))).exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.customerId").isEqualTo("ana")
                .jsonPath("$.balance").isEqualTo(1150.00)
                .jsonPath("$.movements[0].description").isEqualTo("Transfer to luis")
                .jsonPath("$.movements[0].amount").isEqualTo(-100.00);
    }

    @Test
    void answersNotFoundForAnUnknownCustomer() {
        client.get().uri("/api/account").headers(bearer(keycloak.token("nobody", "customer"))).exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.detail").isEqualTo("Account not found: nobody");
    }
}
