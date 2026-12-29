package com.mentorly.bankagent.service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.mentorly.bankagent.exception.NothingToApproveException;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

/** Replies waiting for a decision. They stay on the server: the browser never sends them back. */
@Component
class PendingApprovals {

    private final Map<String, ChatResponse> pending = new ConcurrentHashMap<>();

    void save(String customerId, ChatResponse response) {
        pending.put(customerId, response);
    }

    void discard(String customerId) {
        pending.remove(customerId);
    }

    // remove() is atomic, so a double click cannot run the same transfer twice
    ChatResponse take(String customerId) {
        return Optional.ofNullable(pending.remove(customerId))
                .orElseThrow(NothingToApproveException::new);
    }
}
