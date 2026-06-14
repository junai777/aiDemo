package com.example.aidemo.model;

import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.ApplicationContext;
import jakarta.annotation.Resource;


@Component
public class ToolRegistry {
    private final Map<String, Tool> tools = new ConcurrentHashMap<>();

    @Resource
    private ApplicationContext applicationContext;

    public void register(Tool tool) {
        tools.put(tool.getName(), tool);
    }

    public Tool get(String name) {
        Tool tool = tools.get(name);
        if (tool == null) {
            throw new IllegalArgumentException("Unknown tool: " + name);
        }
        return tool;
    }

    public Map<String, Tool> getAll() {
        return Map.copyOf(tools);
    }

    @PostConstruct
    public void init() {
        // 自动扫描所有 Tool 类型的 Bean 并注册
        Map<String, Tool> toolBeans = applicationContext.getBeansOfType(Tool.class);
        for (Tool tool : toolBeans.values()) {
            register(tool);
            System.out.println("Registered tool: " + tool.getName());
        }
    }
}