package org.rasanga.springai.controller;

import io.swagger.v3.oas.annotations.Parameter;
import org.rasanga.springai.model.OllamaRequest;
import org.rasanga.springai.service.AiService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/ollama")
@CrossOrigin(origins = "http://localhost:3000")
public class OllamaAiController {

    private final AiService ollamaService;

    public OllamaAiController(AiService service) {
        this.ollamaService = service;
    }

    @GetMapping("/{message}")
    public ResponseEntity<String> getOpenAiResponse(@PathVariable String message) {
        return ResponseEntity.ok(this.ollamaService.getLLMResponse(message));
    }

    @PostMapping()
    public ResponseEntity<Flux<String>> getOpenAiResponse(@Parameter(description = "Client request with prompt and model", required = true)
                                                        @Valid @RequestBody OllamaRequest ollamaRequest) {
        return ResponseEntity.ok(this.ollamaService.getLLMResponse(ollamaRequest.model(), ollamaRequest.prompt()));
    }

    @GetMapping("/models")
    public ResponseEntity<List<String>> getAvailableModels() {
        return ResponseEntity.ok(this.ollamaService.getAvailableModels());
    }


}
