package com.mentorly.bankagent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mentorly.bankagent.dto.AgentReply;
import com.mentorly.bankagent.dto.PendingCall;
import com.mentorly.bankagent.exception.NothingToApproveException;
import com.mentorly.bankagent.support.IntegrationTest;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

class AgentServiceTests extends IntegrationTest {

    private static final String SEND_100_TO_LUIS = "{\"to\":\"luis\",\"amount\":100}";

    @Autowired
    private AgentService agentService;

    @Autowired
    private AccountService accountService;

    @Test
    void answersWithRealDataAndNeverShowsTheCustomerIdToTheModel() {
        claude.calls("getBalance", "{}").says("You have $1250.00");

        AgentReply reply = agentService.chat("ana", "What is my balance?");

        assertThat(reply.text()).isEqualTo("You have $1250.00");
        assertThat(claude.requests).hasSize(2);
        assertThat(claude.requests.get(1)).contains("1250.00");
        assertThat(claude.requests).noneMatch(body -> body.contains("ana\"") || body.contains("customerId"));
    }

    @Test
    void transferWaitsForApprovalAndRunsOnce() {
        claude.calls("getBalance", "{}").calls("transferMoney", SEND_100_TO_LUIS).says("Done");

        AgentReply paused = agentService.chat("ana", "Send 100 to Luis if I can afford it");

        assertThat(paused.needsApproval()).containsExactly(new PendingCall("transferMoney", SEND_100_TO_LUIS));
        assertBalance("ana", "1250");

        assertThat(agentService.decide("ana", true).text()).isEqualTo("Done");
        assertBalance("ana", "1150");
        assertBalance("luis", "400");
        // the resumed request still carries the earlier balance lookup
        assertThat(claude.requests.getLast()).contains("getBalance", "transferMoney", "1150.00");

        assertThatThrownBy(() -> agentService.decide("ana", true)).isInstanceOf(NothingToApproveException.class);
        assertBalance("ana", "1150");
    }

    @Test
    void rejectedTransferNeverRuns() {
        claude.calls("transferMoney", SEND_100_TO_LUIS).says("Cancelled");

        agentService.chat("ana", "Send 100 to Luis");

        assertThat(agentService.decide("ana", false).text()).isEqualTo("Cancelled");
        assertThat(claude.requests.getLast()).contains("The customer rejected this operation.");
        assertBalance("ana", "1250");
    }

    @Test
    void anotherCustomerCannotApproveIt() {
        claude.calls("transferMoney", SEND_100_TO_LUIS);

        agentService.chat("ana", "Send 100 to Luis");

        assertThatThrownBy(() -> agentService.decide("luis", true)).isInstanceOf(NothingToApproveException.class);
        assertBalance("ana", "1250");
    }

    @Test
    void approvedTransferWithoutFundsTellsTheModelAndMovesNothing() {
        claude.calls("transferMoney", "{\"to\":\"luis\",\"amount\":9999}").says("Not enough money");

        agentService.chat("ana", "Send 9999 to Luis");

        assertThat(agentService.decide("ana", true).text()).isEqualTo("Not enough money");
        assertThat(claude.requests.getLast()).contains("Insufficient funds");
        assertBalance("ana", "1250");
        assertBalance("luis", "300");
    }

    private void assertBalance(String customerId, String expected) {
        assertThat(accountService.getBalance(customerId)).isEqualByComparingTo(expected);
    }
}
