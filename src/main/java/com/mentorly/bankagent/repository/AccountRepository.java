package com.mentorly.bankagent.repository;

import com.mentorly.bankagent.entity.Account;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
