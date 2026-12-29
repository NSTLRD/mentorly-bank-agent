package com.mentorly.bankagent.config;

import com.mentorly.bankagent.tool.BankTools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    ChatClient chatClient(ChatModel chatModel, SessionService sessions, BankTools tools) {
        return ChatClient.builder(chatModel)
                .defaultSystem("""
                        You are the assistant of Mentorly Bank.
                        Use the tools to answer with real account data. Never invent a number.
                        The app asks the customer to approve every transfer,
                        so call transferMoney directly instead of asking in the chat.
                        Keep answers short, in plain text without Markdown.
                        """)
                .defaultAdvisors(SessionAdvisors.builder(sessions).build())
                .defaultTools(tools)
                .build();
    }
}
