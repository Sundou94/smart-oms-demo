package com.smartoms.demo.ddl;

import java.time.Instant;

public class DdlSnapshotResponse {

    private final Long id;
    private final String schemaName;
    private final String dbType;
    private final String ddl;
    private final Instant createdAt;

    public DdlSnapshotResponse(Long id, String schemaName, String dbType, String ddl, Instant createdAt) {
        this.id = id;
        this.schemaName = schemaName;
        this.dbType = dbType;
        this.ddl = ddl;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getSchemaName() {
        return schemaName;
    }

    public String getDbType() {
        return dbType;
    }

    public String getDdl() {
        return ddl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
