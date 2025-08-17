package org.rasanga.springai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.rasanga.springai.db.DbMetaDataService;
import org.rasanga.springai.db.DbMetaDataServiceImpl;
import org.rasanga.springai.service.DBMetadataAdvisor;
import org.rasanga.springai.tool.SqlTool;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import javax.sql.DataSource;

@Configuration(proxyBeanMethods = false)
public class AppConfiguration {


    @Bean
    public DBMetadataAdvisor databaseMetadataAdvisor(
            DbMetaDataService dbMetaDataService) {
        return new DBMetadataAdvisor(dbMetaDataService);
    }


    @Bean
    public JdbcClient jdbcClient(DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }

    @Bean
    @Tool(name = "sqlQuery", description = "Query database using SQL")
    public SqlTool runSqlQuery(JdbcClient jdbcClient) {
        return new SqlTool(jdbcClient);
    }

}
