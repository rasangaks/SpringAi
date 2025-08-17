package org.rasanga.springai.service;

import org.rasanga.springai.tool.SqlRequest;
import org.rasanga.springai.tool.SqlTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OllamaService implements  AiService {

    private final OllamaApi ollamaApi;
    private final ChatClient chatClient;
    private final ToolCallback toolCallback;

    private static final Logger LOGGER = LoggerFactory.getLogger(
            OllamaService.class);




    public OllamaService(OllamaApi ollamaApi, OllamaChatModel ollamaChatModel, DBMetadataAdvisor dbMetadataAdvisor, SqlTool sqlTool) {
        this.toolCallback = FunctionToolCallback
                .builder("runSqlQuery", sqlTool)
                .description("Query database using SQL")
                .inputType(SqlRequest.class)
                .build();
        this.chatClient = ChatClient.builder(ollamaChatModel).defaultAdvisors(dbMetadataAdvisor).defaultToolCallbacks(this.toolCallback).build(); //ChatClient.create(ollamaChatModel);
        this.ollamaApi = ollamaApi;
    }

    @Override
    public String getLLMResponse(String message) {
        return chatClient
                .prompt(message)
                .call()
                .content();
    }

    @Override
    public Flux<String> getLLMResponse(String model, String message) {
        LOGGER.info("Using model: {}", model);
        LOGGER.info("Message: {}", message);
        return chatClient
                .prompt(new Prompt(message, OllamaOptions.builder().model(model).build()))
                .stream()
                .content();
    }

    @Override
    public List<String> getAvailableModels() {
        return ollamaApi.listModels()
                .models()
                .stream()
                .map(model -> model.name())
                .collect(Collectors.toList());
    }



}
