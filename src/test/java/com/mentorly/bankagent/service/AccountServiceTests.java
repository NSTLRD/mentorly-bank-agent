package com.mentorly.bankagent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.mentorly.bankagent.dto.MovementResponse;
import com.mentorly.bankagent.exception.AccountNotFoundException;
import com.mentorly.bankagent.exception.InsufficientFundsException;
import com.mentorly.bankagent.exception.InvalidTransferException;
import com.mentorly.bankagent.support.IntegrationTest;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

class AccountServiceTests extends IntegrationTest {

    @Autowired
    private AccountService accountService;

    @Test
    void transferMovesTheMoneyAndRecordsIt() {
        BigDecimal newBalance = accountService.transfer("ana", "luis", new BigDecimal("100"));

        assertThat(newBalance).isEqualByComparingTo("1150");
        assertThat(accountService.getBalance("luis")).isEqualByComparingTo("400");
        assertThat(accountService.getMovements("ana").getFirst())
                .extracting(MovementResponse::description).isEqualTo("Transfer to luis");
    }

    @Test
    void transfersAtTheSameTimeLoseNoMoney() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        Callable<BigDecimal> transfer = () -> {
            start.await();
            return accountService.transfer("ana", "luis", new BigDecimal("100"));
        };

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<BigDecimal> first = executor.submit(transfer);
            Future<BigDecimal> second = executor.submit(transfer);
            start.countDown();
            first.get();
            second.get();
        }

        assertThat(accountService.getBalance("ana")).isEqualByComparingTo("1050");
        assertThat(accountService.getBalance("luis")).isEqualByComparingTo("500");
    }

    @Test
    void transferWithoutFundsMovesNothing() {
        assertThatThrownBy(() -> accountService.transfer("ana", "luis", new BigDecimal("9999")))
                .isInstanceOf(InsufficientFundsException.class);
        assertBalancesDidNotChange();
    }

    @Test
    void unknownRecipientMovesNothing() {
        assertThatThrownBy(() -> accountService.transfer("ana", "nobody", BigDecimal.TEN))
                .isInstanceOf(AccountNotFoundException.class);
        assertBalancesDidNotChange();
    }

    @Test
    void rejectsNegativeAmountsAndTransfersToYourself() {
        assertThatThrownBy(() -> accountService.transfer("ana", "luis", new BigDecimal("-1")))
                .isInstanceOf(InvalidTransferException.class);
        assertThatThrownBy(() -> accountService.transfer("ana", "ana", BigDecimal.TEN))
                .isInstanceOf(InvalidTransferException.class);
        assertBalancesDidNotChange();
    }

    private void assertBalancesDidNotChange() {
        assertThat(accountService.getBalance("ana")).isEqualByComparingTo("1250");
        assertThat(accountService.getBalance("luis")).isEqualByComparingTo("300");
    }
}
