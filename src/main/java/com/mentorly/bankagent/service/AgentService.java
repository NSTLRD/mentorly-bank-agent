package com.mentorly.bankagent.service;

import java.util.List;
import java.util.Map;

import com.mentorly.bankagent.dto.AgentReply;
import com.mentorly.bankagent.mapper.PendingCallMapper;
import com.mentorly.bankagent.tool.BankTools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallDecision;
import org.springframework.ai.model.tool.ToolCallDecisions;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.stereotype.Service;

@Service
public class AgentService {

    private final ChatClient chatClient;
    private final ToolCallingManager toolCallingManager;
    private final BankTools tools;
    private final PendingApprovals pendingApprovals;
    private final PendingCallMapper pendingCallMapper;

    public AgentService(ChatClient chatClient, ToolCallingManager toolCallingManager, BankTools tools,
            PendingApprovals pendingApprovals, PendingCallMapper pendingCallMapper) {
        this.chatClient = chatClient;
        this.toolCallingManager = toolCallingManager;
        this.tools = tools;
        this.pendingApprovals = pendingApprovals;
        this.pendingCallMapper = pendingCallMapper;
    }

    public AgentReply chat(String customerId, String message) {
        pendingApprovals.discard(customerId);
        return ask(customerId, prompt(customerId).user(message));
    }

    public AgentReply decide(String customerId, boolean approved) {
        ChatResponse paused = pendingApprovals.take(customerId);
        Message toolResult = resolveToolCalls(customerId, paused, approved);
        return ask(customerId, prompt(customerId).messages(toolResult));
    }

    private AgentReply ask(String customerId, ChatClientRequestSpec request) {
        ChatResponse response = request.call().chatResponse();
        AssistantMessage message = response.getResult().getOutput();

        if (ToolCallDecisions.awaitingDecision(response).isEmpty()) {
            return new AgentReply(message.getText(), List.of());
        }
        pendingApprovals.save(customerId, response);
        return new AgentReply(message.getText(), pendingCallMapper.toPendingCalls(message.getToolCalls()));
    }

    private Message resolveToolCalls(String customerId, ChatResponse paused, boolean approved) {
        ToolCallingChatOptions options = ToolCallingChatOptions.builder()
                .toolCallbacks(ToolCallbacks.from(tools))
                .toolContext(toolContext(customerId))
                .build();

        return toolCallingManager
                .executeToolCalls(new Prompt(List.of(), options), paused, decisions(paused, approved))
                .conversationHistory()
                .getLast();
    }

    private ToolCallDecisions decisions(ChatResponse paused, boolean approved) {
        return ToolCallDecisions.of(ToolCallDecisions.toolCallKeys(paused.getResult().getOutput()).stream()
                .map(key -> approved
                        ? ToolCallDecision.allow(key)
                        : ToolCallDecision.deny(key, "The customer rejected this operation."))
                .toArray(ToolCallDecision[]::new));
    }

    private ChatClientRequestSpec prompt(String customerId) {
        return chatClient.prompt()
                .advisors(SessionAdvisors.session(customerId))
                .toolContext(toolContext(customerId));
    }

    private Map<String, Object> toolContext(String customerId) {
        return Map.of(BankTools.CUSTOMER_ID, customerId);
    }
}
