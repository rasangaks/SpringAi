package org.rasanga.springai.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.util.CollectionUtils;
import org.apache.commons.csv.CSVFormat;

import java.io.IOException;
import java.util.Map;
import java.util.function.Function;

public class SqlTool implements Function<SqlRequest, SqlResponse> {
    private final JdbcClient jdbcClient;
    private static final Logger LOGGER = LoggerFactory.getLogger(
            SqlTool.class);

    public SqlTool(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public SqlResponse apply(SqlRequest sqlRequest) {

        try {
            LOGGER.info("SQL query to run [{}]", sqlRequest.query());
            return new SqlResponse(runQuery(sqlRequest.query()), null);
        } catch (Exception e) {
            return new SqlResponse(null, e.getMessage());
        }
    }

    private String runQuery(String query) throws IOException {
        var rows = jdbcClient.sql(query)
                .query().listOfRows();
        if (CollectionUtils.isEmpty(rows)) {
            return "";
        }
        var fields = rows.getFirst().keySet().stream().sorted().toList();
        var printer = CSVFormat.DEFAULT.builder()
                .setHeader(fields.toArray(new String[0]))
                .setSkipHeaderRecord(false)
                .setRecordSeparator('\n')
                .build();
        var builder = new StringBuilder();
        for (Map<String, Object> row : rows) {
            printer.printRecord(builder,
                    fields.stream().map(row::get).toArray());
        }
        return builder.toString();
    }
}

