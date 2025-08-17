package org.rasanga.springai.controller;

import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/openai")
@CrossOrigin(origins = "http://localhost:3000")
public class OpenAiController implements AiResponse {

    private final OpenAiChatModel openAiChatModel;

     public OpenAiController(OpenAiChatModel openAiChatModel) {
         this.openAiChatModel = openAiChatModel;
     }

    @GetMapping("/{message}")
    public ResponseEntity<String> getOpenAiResponse(@PathVariable String message) {
        return ResponseEntity.ok(getLLMResponse(message));
    }

    @Override
    public String getLLMResponse(String message) {
        return openAiChatModel.call(message);
    }
}
