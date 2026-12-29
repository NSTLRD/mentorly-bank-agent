package com.mentorly.bankagent.support;

import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Starts the app against a fake Claude and a fake Keycloak, and gives Ana 1250 and Luis 300 before every test. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public abstract class IntegrationTest {

    protected static final FakeClaude claude = new FakeClaude();
    protected static final FakeKeycloak keycloak = new FakeKeycloak();

    /** Real HTTP, so every request goes through the security filters. */
    protected RestTestClient client;

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcClient jdbc;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.ai.anthropic.base-url", claude::url);
        registry.add("spring.ai.anthropic.api-key", () -> "test");
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", keycloak::issuer);
    }

    @BeforeEach
    void reset() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
        claude.reset();
        jdbc.sql("DELETE FROM AI_SESSION_EVENT").update();
        jdbc.sql("UPDATE account SET balance = 1250 WHERE customer_id = 'ana'").update();
        jdbc.sql("UPDATE account SET balance = 300 WHERE customer_id = 'luis'").update();
    }

    protected static Consumer<HttpHeaders> bearer(String token) {
        return headers -> headers.setBearerAuth(token);
    }
}
