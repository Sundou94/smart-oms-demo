package com.smartoms.demo.ddl;

import java.io.StringWriter;
import java.sql.Connection;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.sql.DataSource;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.OfflineConnection;
import liquibase.database.jvm.JdbcConnection;
import liquibase.diff.DiffGeneratorFactory;
import liquibase.diff.DiffResult;
import liquibase.diff.output.DiffOutputControl;
import liquibase.diff.output.changelog.DiffToChangeLog;
import liquibase.exception.DatabaseException;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import liquibase.snapshot.DatabaseSnapshot;
import liquibase.snapshot.EmptyDatabaseSnapshot;
import liquibase.snapshot.SnapshotControl;
import liquibase.snapshot.SnapshotGeneratorFactory;
import liquibase.structure.core.Catalog;
import liquibase.structure.core.Schema;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SchemaDdlService {

    private final DataSource dataSource;
    private final DdlSnapshotRepository repository;

    public SchemaDdlService(DataSource dataSource, DdlSnapshotRepository repository) {
        this.dataSource = dataSource;
        this.repository = repository;
    }

    @Transactional
    public List<DdlSnapshotResponse> generateAndStore(DdlGenerationRequest request) {
        List<String> targets = resolveTargets(request.getTargetDatabases());
        String schemaName = request.getSchemaName();

        try (Connection connection = dataSource.getConnection()) {
            Database sourceDatabase = DatabaseFactory.getInstance()
                .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            SnapshotControl snapshotControl = new SnapshotControl(sourceDatabase);
            if (schemaName != null && !schemaName.isBlank()) {
                snapshotControl.setSchemas(new Schema(new Catalog(sourceDatabase.getDefaultCatalogName()), schemaName));
            }

            DatabaseSnapshot snapshot = SnapshotGeneratorFactory.getInstance()
                .createSnapshot(snapshotControl.getSchemas(), sourceDatabase, snapshotControl);
            DatabaseSnapshot emptySnapshot = new EmptyDatabaseSnapshot(sourceDatabase);
            DiffResult diffResult = DiffGeneratorFactory.getInstance()
                .compare(emptySnapshot, snapshot, snapshotControl);

            DiffToChangeLog diffToChangeLog = new DiffToChangeLog(diffResult, new DiffOutputControl());
            diffToChangeLog.setDiffResult(diffResult);

            List<DdlSnapshotResponse> responses = new ArrayList<>();
            for (String target : targets) {
                String ddl = generateSql(diffToChangeLog, target);
                DdlSnapshot saved = repository.save(new DdlSnapshot(
                    resolveSchemaName(schemaName, sourceDatabase),
                    target,
                    ddl,
                    Instant.now()
                ));
                responses.add(new DdlSnapshotResponse(saved.getId(), saved.getSchemaName(), saved.getDbType(),
                    saved.getDdl(), saved.getCreatedAt()));
            }
            return responses;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate DDL", ex);
        }
    }

    private String generateSql(DiffToChangeLog diffToChangeLog, String target) throws LiquibaseException {
        Database offlineDatabase = createOfflineDatabase(target);
        Liquibase liquibase = new Liquibase(diffToChangeLog.generateChangeLog(),
            new ClassLoaderResourceAccessor(), offlineDatabase);
        StringWriter writer = new StringWriter();
        liquibase.update(new Contexts(), new LabelExpression(), writer);
        return writer.toString();
    }

    private Database createOfflineDatabase(String target) throws DatabaseException {
        String url = "offline:" + target;
        return DatabaseFactory.getInstance().findCorrectDatabaseImplementation(
            new OfflineConnection(url, new ClassLoaderResourceAccessor()));
    }

    private List<String> resolveTargets(Collection<String> targets) {
        if (targets == null || targets.isEmpty()) {
            return List.of("oracle", "mysql", "mssql");
        }
        return targets.stream()
            .filter(target -> target != null && !target.isBlank())
            .map(target -> target.toLowerCase(Locale.ROOT))
            .collect(Collectors.toList());
    }

    private String resolveSchemaName(String schemaName, Database sourceDatabase) {
        if (schemaName != null && !schemaName.isBlank()) {
            return schemaName;
        }
        return sourceDatabase.getDefaultSchemaName();
    }
}
