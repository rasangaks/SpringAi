package org.rasanga.springai.db;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record DbMetaData(List<TableInfo> tables) {
}
