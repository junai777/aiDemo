package com.example.aidemo.model;

import java.util.Map;

/**
 * 工具执行接口，所有工具必须实现此接口
 */
public interface Tool {
    String getName();
    String getDescription();
    ToolResult execute(Map<String, Object> arguments);
}
