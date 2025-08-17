package org.rasanga.springai.controller;

import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/anthropic")
@CrossOrigin(origins = "http://localhost:3000")
public class AnthropicAiController implements AiResponse {

//    private final AnthropicChatModel anthropicChatModel;
    private final ChatClient chatClient;

    public AnthropicAiController(AnthropicChatModel anthropicChatModel) {
        this.chatClient = ChatClient.create(anthropicChatModel);
    }


    @GetMapping("/{message}")
    public ResponseEntity<String> getOpenAiResponse(@PathVariable String message) {
        return ResponseEntity.ok(getLLMResponse(message));
    }


    @Override
    public String getLLMResponse(String message) {
        return chatClient
                .prompt(message)
                .call()
                .content();
    }
}
