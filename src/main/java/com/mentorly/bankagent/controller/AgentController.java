package com.mentorly.bankagent.controller;

import com.mentorly.bankagent.dto.AgentReply;
import com.mentorly.bankagent.dto.ChatRequest;
import com.mentorly.bankagent.dto.DecisionRequest;
import com.mentorly.bankagent.security.CurrentCustomer;
import com.mentorly.bankagent.service.AgentService;
import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/chat")
    public AgentReply chat(@CurrentCustomer String customerId,
            @Valid @RequestBody ChatRequest request) {
        return agentService.chat(customerId, request.message());
    }

    @PreAuthorize("hasRole('transfer')")
    @PostMapping("/decision")
    public AgentReply decide(@CurrentCustomer String customerId,
            @Valid @RequestBody DecisionRequest request) {
        return agentService.decide(customerId, request.approved());
    }
}
