package com.example.aidemo.controller;


import com.example.aidemo.entity.AiChatContent;
import com.example.aidemo.model.ChatRequest;
import com.example.aidemo.service.AiChatContentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Slf4j
@RestController
public class AiDemoController {


    private final ChatClient chatClient;

    @Autowired
    private AiChatContentService aiChatContentService;

    @GetMapping("/list")
    public List<AiChatContent> getAllContent() {
        return aiChatContentService.getAllContent();
    }



    // 构造注入
    public AiDemoController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    // 调用 DeepSeek 对话
    @GetMapping("/deepseek/chat")
    public Mono<String> chat(@RequestParam String message) {
        log.info("message:{}", message);
        // 正确：使用响应式非阻塞 call，不要用 stream()
        return Mono.fromCallable(() ->
                chatClient.prompt()
                        .user(message)
                        .call()
                        .content()
        ).subscribeOn(Schedulers.boundedElastic());
    }



    /**
     * POST 请求调用 DeepSeek
     * @param request 包含用户消息的请求体
     * @return 完整回答 Mono<String>
     */
    @PostMapping("/deepseek/chat")
    public Mono<String> chat(@RequestBody ChatRequest request) {
        log.info("POST 对话请求：{}", request.getMessage());

        // WebFlux 安全写法：不阻塞、不报错、返回完整结果
        return Mono.fromCallable(() -> {
            return chatClient.prompt()
                    .user(request.getMessage())
                    .call()
                    .content();
        }).subscribeOn(Schedulers.boundedElastic());
    }

}
