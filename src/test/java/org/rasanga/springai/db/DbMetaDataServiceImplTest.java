package org.rasanga.springai.db;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DbMetaDataServiceImplTest {
    private DataSource mockDataSource;
    private ObjectMapper mockObjectMapper;
    private DbMetaDataServiceImpl service;


    @BeforeEach
    void setUp() {
        mockDataSource = mock(DataSource.class);
        mockObjectMapper = mock(ObjectMapper.class);
        service = new DbMetaDataServiceImpl(mockDataSource, mockObjectMapper);
    }

    @Test
    @DisplayName("extractMetadata returns metadata with table and columns")
    void extractMetadataReturnsTableAndColumns() throws SQLException {
        Connection mockConn = mock(Connection.class);
        DatabaseMetaData mockMeta = mock(DatabaseMetaData.class);
        ResultSet mockTables = mock(ResultSet.class);
        ResultSet mockColumns = mock(ResultSet.class);

        when(mockDataSource.getConnection()).thenReturn(mockConn);
        when(mockConn.getMetaData()).thenReturn(mockMeta);
        when(mockMeta.getTables(null, null, null, new String[]{"TABLE"})).thenReturn(mockTables);
        when(mockTables.next()).thenReturn(true, false);
        when(mockTables.getString("TABLE_NAME")).thenReturn("users");
        when(mockTables.getString("TABLE_CAT")).thenReturn("catalog");
        when(mockTables.getString("TABLE_SCHEM")).thenReturn("schema");
        when(mockTables.getString("TABLE_TYPE")).thenReturn("TABLE");
        when(mockTables.getString("REMARKS")).thenReturn("User table");

        when(mockMeta.getColumns("catalog", "schema", "users", null)).thenReturn(mockColumns);
        when(mockColumns.next()).thenReturn(true, false);
        when(mockColumns.getString("COLUMN_NAME")).thenReturn("id");
        when(mockColumns.getString("TYPE_NAME")).thenReturn("INTEGER");
        when(mockColumns.getString("REMARKS")).thenReturn("Primary key");

        DbMetaData meta = service.extractMetadata();

        assertNotNull(meta);
        assertEquals(1, meta.tables().size());
        assertEquals("users", meta.tables().get(0).name());
        assertEquals(1, meta.tables().get(0).columns().size());
        assertEquals("id", meta.tables().get(0).columns().get(0).name());
    }

    @Test
    @DisplayName("extractMetadata returns empty metadata for no tables")
    void extractMetadataReturnsEmptyForNoTables() throws SQLException {
        Connection mockConn = mock(Connection.class);
        DatabaseMetaData mockMeta = mock(DatabaseMetaData.class);
        ResultSet mockTables = mock(ResultSet.class);

        when(mockDataSource.getConnection()).thenReturn(mockConn);
        when(mockConn.getMetaData()).thenReturn(mockMeta);
        when(mockMeta.getTables(null, null, null, new String[]{"TABLE"})).thenReturn(mockTables);
        when(mockTables.next()).thenReturn(false);

        DbMetaData meta = service.extractMetadata();
        assertTrue(meta.tables().isEmpty());
    }

    @Test
    @DisplayName("extractMetadataJson returns valid JSON string")
    void extractMetadataJsonReturnsValidJson() throws SQLException, JsonProcessingException {
        DbMetaData mockMeta = new DbMetaData(new ArrayList<>());
        when(mockObjectMapper.writeValueAsString(mockMeta)).thenReturn("{\"tables\":[]}");
        DbMetaDataServiceImpl spyService = spy(service);
        doReturn(mockMeta).when(spyService).extractMetadata();

        String json = spyService.extractMetadataJson();

        assertEquals("{\"tables\":[]}", json);
    }

    @Test
    @DisplayName("extractMetadataJson returns toString on JSON error")
    void extractMetadataJsonReturnsToStringOnJsonError() throws SQLException, JsonProcessingException {
        DbMetaData mockMeta = new DbMetaData(new ArrayList<>());
        when(mockObjectMapper.writeValueAsString(mockMeta)).thenThrow(new JsonProcessingException("fail") {});
        DbMetaDataServiceImpl spyService = spy(service);
        doReturn(mockMeta).when(spyService).extractMetadata();

        String json = spyService.extractMetadataJson();

        assertEquals(mockMeta.toString(), json);
    }






    }
