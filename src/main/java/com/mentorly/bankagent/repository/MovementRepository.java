package com.mentorly.bankagent.repository;

import java.util.List;

import com.mentorly.bankagent.entity.Movement;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MovementRepository extends JpaRepository<Movement, Long> {

    List<Movement> findTop20ByCustomerIdOrderByIdDesc(String customerId);
}
