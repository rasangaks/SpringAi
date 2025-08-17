package org.rasanga.springai.service;

import reactor.core.publisher.Flux;

import java.util.List;

public interface AiService {
    String getLLMResponse(String message);
    Flux<String> getLLMResponse(String model, String message);
    public List<String> getAvailableModels();
}
