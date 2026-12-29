package com.mentorly.bankagent.controller;

import java.math.BigDecimal;

import com.mentorly.bankagent.service.AccountService;
import com.mentorly.bankagent.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

class AccountControllerTests extends IntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AccountService accountService;

    private RestTestClient client;

    @BeforeEach
    void createClient() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void returnsTheBalanceAndTheNewestMovementFirst() {
        accountService.transfer("ana", "luis", new BigDecimal("100"));

        client.get().uri("/api/account").header("X-Customer", "ana").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.customerId").isEqualTo("ana")
                .jsonPath("$.balance").isEqualTo(1150.00)
                .jsonPath("$.movements[0].description").isEqualTo("Transfer to luis")
                .jsonPath("$.movements[0].amount").isEqualTo(-100.00);
    }

    @Test
    void answersNotFoundForAnUnknownCustomer() {
        client.get().uri("/api/account").header("X-Customer", "nobody").exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.detail").isEqualTo("Account not found: nobody");
    }
}
