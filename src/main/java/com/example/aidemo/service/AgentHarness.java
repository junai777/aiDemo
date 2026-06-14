package com.example.aidemo.service;

import com.example.aidemo.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AgentHarness {
    private final ChatClient chatClient;
    private final ToolRegistry toolRegistry;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 构造注入
    public AgentHarness(ChatClient.Builder chatClientBuilder, ToolRegistry toolRegistry) {
        this.chatClient = chatClientBuilder.build();
        this.toolRegistry = toolRegistry;
    }

    /**
     * 执行 agent 循环
     * @param context 上下文（包含系统提示、消息历史等）
     * @param hooks   可选钩子
     * @return 最终答案文本
     */
    public String run(AgentContext context, AgentHooks hooks) {
        while (context.getCurrentIteration() < context.getMaxIterations() && !context.isTerminated()) {
            if (hooks != null) hooks.beforeIteration(context, context.getCurrentIteration());

            // 1. 调用模型，传入所有已注册工具的 ToolCallback 适配器
            List<ToolCallback> toolCallbacks = toolRegistry.getAll().values().stream()
                    .map(tool -> new ToolCallbackAdapter(tool, objectMapper))
                    .collect(Collectors.toList());

            ChatResponse response = chatClient
                    .prompt()
                    .system(context.getSystemPrompt())
                    .messages(context.getMessages())
                    .toolCallbacks(toolCallbacks)
                    .call()
                    .chatResponse();

            AssistantMessage assistantMsg = response.getResult().getOutput();
            context.addMessage(assistantMsg);

            // 2. 检查是否有工具调用请求
            List<AssistantMessage.ToolCall> toolCalls = assistantMsg.getToolCalls();
            if (toolCalls == null || toolCalls.isEmpty()) {
                log.info("Agent finished, final answer: {}", assistantMsg.getText());
                if (hooks != null) hooks.onTerminate(context, assistantMsg.getText());
                return assistantMsg.getText();
            }

            // 3. 执行所有工具调用
            for (AssistantMessage.ToolCall toolCall : toolCalls) {
                String toolName = toolCall.name();
                log.info("Executing tool: {}", toolName);
                try {
                    Map<String, Object> arguments = objectMapper.readValue(toolCall.arguments(), Map.class);
                    Tool tool = toolRegistry.get(toolName);
                    ToolResult result = tool.execute(arguments);
                    context.addToolResult(result, toolName);
                    if (hooks != null) hooks.afterToolCall(context, toolName, arguments, result);
                } catch (Exception e) {
                    log.error("Tool execution failed", e);
                    context.addToolResult(ToolResult.failure(e.getMessage()), toolName);
                }
            }

            context.incrementIteration();
            if (hooks != null) hooks.afterIteration(context, context.getCurrentIteration() - 1, assistantMsg);
        }
        String msg = "Max iterations reached without final answer.";
        if (hooks != null) hooks.onTerminate(context, msg);
        return msg;
    }

    // 适配器：将自定义 Tool 转换为 Spring AI ToolCallback
    private record ToolCallbackAdapter(Tool tool, ObjectMapper mapper) implements ToolCallback {
        @Override
        public org.springframework.ai.tool.definition.ToolDefinition getToolDefinition() {
            return org.springframework.ai.tool.definition.ToolDefinition.builder()
                    .name(tool.getName())
                    .description(tool.getDescription())
                    .inputSchema("""
                            {
                                "type": "object",
                                "properties": {
                                    "command": {
                                        "type": "string",
                                        "description": "The command to execute"
                                    }
                                },
                                "required": ["command"]
                            }""") // 实际可从 tool 动态生成，为简化硬编码 schema
                    .build();
        }

        @Override
        public String call(String toolInput) {
            try {
                Map<String, Object> args = mapper.readValue(toolInput, Map.class);
                ToolResult result = tool.execute(args);
                return result.isSuccess() ? result.getOutput() : "Error: " + result.getError();
            } catch (Exception e) {
                return "Exception: " + e.getMessage();
            }
        }
    }
}
