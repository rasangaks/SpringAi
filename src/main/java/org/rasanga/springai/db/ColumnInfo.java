package org.rasanga.springai.db;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record ColumnInfo(
        String name,
        String dataType,
        String description
) {
}
