package org.rasanga.springai.db;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record TableInfo(
        String name,
        String description,
        String catalog,
        String schema,
        List<ColumnInfo> columns
) {
}
