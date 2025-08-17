package org.rasanga.springai.service;

import org.rasanga.springai.db.DbMetaDataService;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;

import org.slf4j.Logger;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.Ordered;

import java.sql.SQLException;
import java.util.Map;


public class DBMetadataAdvisor implements BaseAdvisor {

    private static final String DEFAULT_SYSTEM_TEXT = """
      You are a MySql expert. Please help to generate a MySql query, then run the query to answer the question. The output should be in tabular format.
      
      ===Tables
      {table_schemas}
      """;

    private final DbMetaDataService dbMetaDateService;
    private final String tableSchemas;
    private static final Logger LOGGER = LoggerFactory.getLogger(
            DBMetadataAdvisor.class);

    public DBMetadataAdvisor(DbMetaDataService dbMetaDataService) {
        this.dbMetaDateService = dbMetaDataService;
        this.tableSchemas = getDatabaseMetadata();
        LOGGER.info("Loaded database metadata: {}", this.tableSchemas);
    }

    private String getDatabaseMetadata() {
        try {
            return dbMetaDateService.extractMetadataJson();
        } catch (SQLException e) {
            LOGGER.error("Failed to load database metadata", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        var systemText = new PromptTemplate(DEFAULT_SYSTEM_TEXT).render(
                Map.of("table_schemas", tableSchemas)
        );
        return chatClientRequest.mutate()
                .prompt(chatClientRequest.prompt().augmentSystemMessage(systemText))
                .build();
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        return chatClientResponse;
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
