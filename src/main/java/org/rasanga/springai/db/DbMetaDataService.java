package org.rasanga.springai.db;

import java.sql.SQLException;

public interface DbMetaDataService {
    public DbMetaData extractMetadata() throws SQLException;
    public String extractMetadataJson() throws SQLException;
}
