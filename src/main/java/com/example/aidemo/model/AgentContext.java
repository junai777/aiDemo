package com.example.aidemo.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.ai.chat.messages.Message;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class AgentContext {
    private List<Message> messages = new ArrayList<>();
    private int maxIterations = 10;
    private int currentIteration = 0;
    private String systemPrompt;
    private boolean terminated = false;

    public AgentContext(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    public void incrementIteration() {
        currentIteration++;
    }

    public void addMessage(Message message) {
        messages.add(message);
    }

    public void addToolResult(ToolResult result, String toolName) {
        // 将工具执行结果包装为 UserMessage 放入历史
        String content = "Tool " + toolName + " result: " + (result.isSuccess() ? result.getOutput() : "Error: " + result.getError());
        addMessage(new org.springframework.ai.chat.messages.UserMessage(content));
    }
}
