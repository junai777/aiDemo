package com.example.aidemo.service;

import com.example.aidemo.mapper.AiChatContentMapper;
import com.example.aidemo.model.AgentContext;


import com.example.aidemo.entity.AiChatContent;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Slf4j
@Service
public class AiChatContentService {


    @Resource
    private AiChatContentMapper aiChatContentMapper;



    public List<AiChatContent> getAllContent() {
        return aiChatContentMapper.findAll();
    }


    @Autowired
    private AgentHarness agentHarness;


    /**
     * 对外暴露的 agent 执行入口
     * @param userInput 用户输入
     * @return agent 最终回答
     */
    public String chatWithAgent(String userInput) {
        String systemPrompt = """
                你是一个助手，必须通过调用工具来完成任务。
                1. 当用户要求读取文件时，你必须调用 execute_command 工具，参数如 {"command": "cat 文件路径"}。
                2. 当用户要求修改代码时，请先生成修改方案，让用户确认后再执行。
                3. 避免一次性输出超过 2000 个 token 的回复。
                """;
        AgentContext context = new AgentContext(systemPrompt);
        context.addMessage(new UserMessage(userInput));
        // 可传入自定义钩子实现日志/指标收集
        return agentHarness.run(context, null);
    }



//    public String agentLoop(List<Message> messages) {
//        for (int i = 0; i < 10; i++) {
//            log.info("Iteration {}: messages={}", i, messages);
//            String systemPrompt = "你是一个助手，必须通过调用工具来完成任务。\n" +
//                    "    1. 当用户要求读取文件时，你必须调用 execute_command 工具，参数如 {\"command\": \"cat 文件路径\"}。\n" +
//                    "    2. 当用户要求修改代码时，请先生成修改方案，让用户确认后再执行。\n" +
//                    "    3. 避免一次性输出超过 2000 个 token 的回复。";
//
//
//            // 1. 调用模型，注册可用工具（假设已有 BashTool 实现）
//            ChatResponse response = chatClient
//                    .prompt(systemPrompt)
//                    .messages(messages)
//                    .system(systemPrompt)
//                    .toolCallbacks(new BashTool())  // 注册工具，需自行实现 ToolCallback 接口
//                    .call()
//                    .chatResponse();
//            log.info("response:{}", response);
//            // 2. 获取模型返回的助手消息并加入历史
//            AssistantMessage assistantMsg = response.getResult().getOutput();
//            messages.add(assistantMsg);
//
//            // 3. 检查是否有工具调用请求
//            List<ToolCall> toolCalls = assistantMsg.getToolCalls();
//            if (toolCalls == null || toolCalls.isEmpty()) {
//                log.info("No tool calls, final answer: {}", assistantMsg.getText());
//                // 没有工具调用，返回最终文本
//                return assistantMsg.getText();
//            }
//
//            // 4. 执行所有工具调用，收集结果
//            List<Message> toolResultMessages = new ArrayList<>();
//            for (ToolCall toolCall : toolCalls) {
//                log.info("Executing tool: {}, arguments: {}", toolCall.name(), toolCall.arguments());
//                // 解析工具参数（假设工具名为 "execute_bash"，参数为 JSON 格式 { "command": "ls -l" }）
//                String command = extractCommandFromToolCall(toolCall);
//                String output = executeBashCommand(command);
//                log.info("Tool result for {}: {}", toolCall.name(), output);
//                // 将工具执行结果封装为用户消息（也可使用 ToolResponseMessage，根据框架支持情况）
//                Message resultMsg = new UserMessage("Tool result for " + toolCall.name() + ": " + output);
//                toolResultMessages.add(resultMsg);
//            }
//
//            // 5. 将工具结果追加到消息历史，继续循环
//            messages.addAll(toolResultMessages);
//        }
//        return "Max iterations reached without final answer.";
//    }
//    // 辅助方法：从 ToolCall 的 arguments JSON 中提取 command 字段
//    private String extractCommandFromToolCall(ToolCall toolCall) {
//        // 简单实现：假设 arguments 格式为 {"command": "echo hello"}
//        // 可使用 Jackson 或 Gson 解析，这里仅作示意
//        String args = toolCall.arguments();
//        // 实际应使用 JSON 解析库
//        if (args.contains("\"command\"")) {
//            int start = args.indexOf(":") + 2;
//            int end = args.lastIndexOf("\"");
//            return args.substring(start, end);
//        }
//        return "";
//    }
//
//    // 辅助方法：执行 Bash 命令并返回输出
//    private String executeBashCommand(String command) {
//        try {
//            Process process = Runtime.getRuntime().exec(new String[]{"bash", "-c", command});
//            java.io.BufferedReader reader = new java.io.BufferedReader(
//                    new java.io.InputStreamReader(process.getInputStream()));
//            StringBuilder output = new StringBuilder();
//            String line;
//            while ((line = reader.readLine()) != null) {
//                output.append(line).append("\n");
//            }
//            int exitCode = process.waitFor();
//            if (exitCode != 0) {
//                // 读取错误流
//                java.io.BufferedReader errorReader = new java.io.BufferedReader(
//                        new java.io.InputStreamReader(process.getErrorStream()));
//                StringBuilder error = new StringBuilder();
//                while ((line = errorReader.readLine()) != null) {
//                    error.append(line).append("\n");
//                }
//                return "Error (exit " + exitCode + "): " + error;
//            }
//            return output.toString();
//        } catch (Exception e) {
//            return "Exception: " + e.getMessage();
//        }
//
//    }
}
