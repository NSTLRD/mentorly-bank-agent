package com.mentorly.bankagent.service;

import java.math.BigDecimal;
import java.util.List;

import com.mentorly.bankagent.dto.AccountResponse;
import com.mentorly.bankagent.dto.MovementResponse;
import com.mentorly.bankagent.entity.Account;
import com.mentorly.bankagent.entity.Movement;
import com.mentorly.bankagent.exception.AccountNotFoundException;
import com.mentorly.bankagent.exception.InvalidTransferException;
import com.mentorly.bankagent.mapper.AccountMapper;
import com.mentorly.bankagent.mapper.MovementMapper;
import com.mentorly.bankagent.repository.AccountRepository;
import com.mentorly.bankagent.repository.MovementRepository;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accounts;
    private final MovementRepository movements;
    private final AccountMapper accountMapper;
    private final MovementMapper movementMapper;

    public AccountService(AccountRepository accounts, MovementRepository movements,
            AccountMapper accountMapper, MovementMapper movementMapper) {
        this.accounts = accounts;
        this.movements = movements;
        this.accountMapper = accountMapper;
        this.movementMapper = movementMapper;
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String customerId) {
        return accountMapper.toResponse(findAccount(customerId), latestMovements(customerId));
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(String customerId) {
        return findAccount(customerId).getBalance();
    }

    @Transactional(readOnly = true)
    public List<MovementResponse> getMovements(String customerId) {
        return movementMapper.toResponses(latestMovements(customerId));
    }

    // Another transfer changed the account first: roll back, and try again in a new transaction
    @Retryable(includes = ConcurrencyFailureException.class, delay = 50, jitter = 25)
    @Transactional
    public BigDecimal transfer(String from, String to, BigDecimal amount) {
        validateTransfer(from, to, amount);
        Account sender = findAccount(from);
        Account recipient = findAccount(to);

        sender.withdraw(amount);
        recipient.deposit(amount);
        recordTransfer(from, to, amount);

        return sender.getBalance();
    }

    private void validateTransfer(String from, String to, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new InvalidTransferException("The amount must be positive");
        }
        if (from.equals(to)) {
            throw new InvalidTransferException("You cannot transfer to yourself");
        }
    }

    private Account findAccount(String customerId) {
        return accounts.findById(customerId)
                .orElseThrow(() -> new AccountNotFoundException(customerId));
    }

    private List<Movement> latestMovements(String customerId) {
        return movements.findTop20ByCustomerIdOrderByIdDesc(customerId);
    }

    private void recordTransfer(String from, String to, BigDecimal amount) {
        movements.save(new Movement(from, "Transfer to " + to, amount.negate()));
        movements.save(new Movement(to, "Transfer from " + from, amount));
    }
}
