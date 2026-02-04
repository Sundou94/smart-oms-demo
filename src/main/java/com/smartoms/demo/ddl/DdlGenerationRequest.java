package com.smartoms.demo.ddl;

import java.util.List;

public class DdlGenerationRequest {

    private String schemaName;
    private List<String> targetDatabases;

    public String getSchemaName() {
        return schemaName;
    }

    public void setSchemaName(String schemaName) {
        this.schemaName = schemaName;
    }

    public List<String> getTargetDatabases() {
        return targetDatabases;
    }

    public void setTargetDatabases(List<String> targetDatabases) {
        this.targetDatabases = targetDatabases;
    }
}
