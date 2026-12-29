package com.mentorly.bankagent.controller;

import com.mentorly.bankagent.dto.AgentReply;
import com.mentorly.bankagent.dto.ChatRequest;
import com.mentorly.bankagent.dto.DecisionRequest;
import com.mentorly.bankagent.service.AgentService;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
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
    public AgentReply chat(@RequestHeader(ApiHeaders.CUSTOMER) String customerId,
            @Valid @RequestBody ChatRequest request) {
        return agentService.chat(customerId, request.message());
    }

    @PostMapping("/decision")
    public AgentReply decide(@RequestHeader(ApiHeaders.CUSTOMER) String customerId,
            @Valid @RequestBody DecisionRequest request) {
        return agentService.decide(customerId, request.approved());
    }
}
