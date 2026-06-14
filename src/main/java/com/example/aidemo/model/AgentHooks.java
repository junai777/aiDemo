package com.example.aidemo.model;

import org.springframework.ai.chat.messages.AssistantMessage;
import java.util.Map;

public interface AgentHooks {
    default void beforeIteration(AgentContext context, int iteration) {}
    default void afterToolCall(AgentContext context, String toolName, Map<String, Object> arguments, ToolResult result) {}
    default void afterIteration(AgentContext context, int iteration, AssistantMessage response) {}
    default void onTerminate(AgentContext context, String finalAnswer) {}
}
