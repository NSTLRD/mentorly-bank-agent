package com.mentorly.bankagent.controller;

import com.mentorly.bankagent.dto.AccountResponse;
import com.mentorly.bankagent.service.AccountService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public AccountResponse getAccount(@RequestHeader(ApiHeaders.CUSTOMER) String customerId) {
        return accountService.getAccount(customerId);
    }
}
