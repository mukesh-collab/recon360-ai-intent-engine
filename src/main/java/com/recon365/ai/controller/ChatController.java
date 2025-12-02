package com.recon365.ai.controller;

import com.recon365.ai.dto.ChatRequest;
import com.recon365.ai.dto.ChatResponse;
import com.recon365.ai.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        String question = request.getQuestion();
        String userId = request.getUserId();
        ChatResponse response = chatService.handleQuestion(question, userId);
        return ResponseEntity.ok(response);
    }
}
