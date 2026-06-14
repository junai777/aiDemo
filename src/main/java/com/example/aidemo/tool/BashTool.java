package com.example.aidemo.tool;

import com.example.aidemo.model.Tool;
import com.example.aidemo.model.ToolResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Map;

@Slf4j
@Component
public class BashTool implements Tool {
    private final boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");

    @Override
    public String getName() {
        return "execute_command";
    }

    @Override
    public String getDescription() {
        return isWindows
                ? "Execute a Windows command (cmd) and return its output."
                : "Execute a bash command and return its output.";
    }

    @Override
    public ToolResult execute(Map<String, Object> arguments) {
        String command = (String) arguments.get("command");
        if (command == null || command.isBlank()) {
            return ToolResult.failure("Missing 'command' parameter");
        }
        try {
            ProcessBuilder pb = new ProcessBuilder(isWindows ? "cmd.exe" : "bash",
                    isWindows ? "/c" : "-c", command);
            pb.redirectErrorStream(false);
            Process process = pb.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) output.append(line).append("\n");
            }
            StringBuilder error = new StringBuilder();
            try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = errorReader.readLine()) != null) error.append(line).append("\n");
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                return ToolResult.failure("Exit code " + exitCode + "\nError: " + error);
            }
            return ToolResult.success(output.toString().isEmpty() ? "Command executed successfully (no output)" : output.toString());
        } catch (Exception e) {
            log.error("Command execution failed", e);
            return ToolResult.failure("Exception: " + e.getMessage());
        }
    }
}















//import org.springframework.ai.tool.ToolCallback;
//import org.springframework.ai.tool.definition.ToolDefinition;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import java.util.Map;

//public class BashTool implements ToolCallback {
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//    private final boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
//
//    @Override
//    public ToolDefinition getToolDefinition() {
//        String description = isWindows
//            ? "Execute a Windows command (cmd) and return its output. Use this when you need to run commands like 'dir', 'echo', 'ipconfig', etc."
//            : "Execute a bash command and return its output. Use this when you need to run shell commands.";
//        return ToolDefinition.builder()
//                .name("execute_command")
//                .description(description)
//                .inputSchema("""
//                        {
//                            "type": "object",
//                            "properties": {
//                                "command": {
//                                    "type": "string",
//                                    "description": "The command to execute (Windows cmd or bash)"
//                                }
//                            },
//                            "required": ["command"]
//                        }
//                        """)
//                .build();
//    }
//
//    @Override
//    public String call(String toolInput) {
//        try {
//            Map<String, String> args = objectMapper.readValue(toolInput, Map.class);
//            String command = args.get("command");
//            if (command == null) return "Error: missing 'command' parameter";
//
//            ProcessBuilder pb;
//            if (isWindows) {
//                pb = new ProcessBuilder("cmd.exe", "/c", command);
//            } else {
//                pb = new ProcessBuilder("bash", "-c", command);
//            }
//            pb.redirectErrorStream(false);
//            Process process = pb.start();
//
//            // 读取输出（合并错误流？为了简洁，分别读取）
//            StringBuilder output = new StringBuilder();
//            try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()))) {
//                String line;
//                while ((line = reader.readLine()) != null) output.append(line).append("\n");
//            }
//            StringBuilder error = new StringBuilder();
//            try (var errorReader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getErrorStream()))) {
//                String line;
//                while ((line = errorReader.readLine()) != null) error.append(line).append("\n");
//            }
//            int exitCode = process.waitFor();
//            if (exitCode != 0) {
//                return "Exit code " + exitCode + "\nError: " + error;
//            }
//            return output.length() > 0 ? output.toString() : "Command executed successfully (no output)";
//        } catch (Exception e) {
//            return "Exception: " + e.getMessage();
//        }
//    }
//}