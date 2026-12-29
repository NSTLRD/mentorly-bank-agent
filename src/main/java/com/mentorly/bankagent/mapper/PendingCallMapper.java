package com.mentorly.bankagent.mapper;

import java.util.List;

import com.mentorly.bankagent.dto.PendingCall;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import org.springframework.ai.chat.messages.AssistantMessage.ToolCall;

@Mapper
public interface PendingCallMapper {

    @Mapping(target = "tool", source = "name")
    PendingCall toPendingCall(ToolCall call);

    List<PendingCall> toPendingCalls(List<ToolCall> calls);
}
