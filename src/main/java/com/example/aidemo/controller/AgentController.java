package com.example.aidemo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.aidemo.model.ChatRequest;
import com.example.aidemo.service.AiChatContentService;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/agent")
public class AgentController {

    @Autowired
    private AiChatContentService aiChatContentService;
    
    
    @PostMapping("/chat")
    public Mono<ResponseEntity<String>> chat(@RequestBody ChatRequest request) {
        return Mono.fromCallable(() -> aiChatContentService.chatWithAgent(request.getMessage()))
                .subscribeOn(Schedulers.boundedElastic())   // 在弹性线程池执行阻塞代码
                .map(ResponseEntity::ok);
    }
}
