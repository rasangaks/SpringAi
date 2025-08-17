package org.rasanga.springai.db;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Objects;

@Service
public class DbMetaDataServiceImpl implements DbMetaDataService {
    private final DataSource dataSource;
    private final ObjectMapper objectMapper;

    public DbMetaDataServiceImpl(DataSource dataSource, ObjectMapper objectMapper) {
        this.dataSource = dataSource;
        this.objectMapper = objectMapper;
    }

    @Override
    public DbMetaData extractMetadata() throws SQLException {
        var metaData = dataSource.getConnection().getMetaData();
        var tablesInfo = new ArrayList<TableInfo>();
        try (var tables = metaData.getTables(null, null, null, new String[]{"TABLE"})){
            while(tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                String tableCatalog = tables.getString("TABLE_CAT");
                String tableSchema = tables.getString("TABLE_SCHEM");
                String tableType = tables.getString("TABLE_TYPE");
                String remarks = tables.getString("REMARKS");

                var columnsInfo = new ArrayList<ColumnInfo>();
                try (var tableColumns = metaData.getColumns(tableCatalog, tableSchema, tableName, null)) {
                    while (tableColumns.next()) {
                        String columnName = tableColumns.getString("COLUMN_NAME");
                        String dataType = tableColumns.getString("TYPE_NAME");
                        String columnRemarks = tableColumns.getString("REMARKS");

                        columnsInfo.add(new ColumnInfo(columnName, dataType, columnRemarks));

                    }
                }
                tablesInfo.add(
                        new TableInfo(tableName, tableCatalog, tableSchema, tableType, columnsInfo)
                );

            }
        }


        return new DbMetaData(tablesInfo);
    }

    @Override
    public String extractMetadataJson() throws SQLException{
        var metadata = extractMetadata();
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException e) {
            return Objects.toString(metadata);
        }
    }
}
