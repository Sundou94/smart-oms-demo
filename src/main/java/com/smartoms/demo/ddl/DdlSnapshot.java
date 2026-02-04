package com.smartoms.demo.ddl;

import java.time.Instant;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

@Entity
@Table(name = "ddl_snapshots")
public class DdlSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "schema_name", nullable = false)
    private String schemaName;

    @Column(name = "db_type", nullable = false)
    private String dbType;

    @Lob
    @Column(name = "ddl", nullable = false)
    private String ddl;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected DdlSnapshot() {
    }

    public DdlSnapshot(String schemaName, String dbType, String ddl, Instant createdAt) {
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
