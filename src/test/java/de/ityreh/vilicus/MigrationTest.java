package de.ityreh.vilicus;

import liquibase.Contexts;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the Liquibase changelog against a throwaway PostgreSQL and asserts the
 * resulting schema and seed data. Requires Docker.
 */
@Testcontainers
class MigrationTest {

    private static final String CHANGELOG = "db/changelog/db.changelog-master.yaml";

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine")
            .withDatabaseName("vilicus")
            .withUsername("postgres")
            .withPassword("postgres");

    @BeforeAll
    static void migrate() throws Exception {
        try (Connection connection = connect()) {
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            Liquibase liquibase = new Liquibase(CHANGELOG, new ClassLoaderResourceAccessor(), database);
            liquibase.update(new Contexts());
        }
    }

    @Test
    void testMigrationsRunSuccessfully() throws Exception {
        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("select count(*) from databasechangelog")) {
            assertTrue(rs.next());
            assertTrue(rs.getInt(1) >= 2, "expected at least the baseline and seed changesets");
        }
    }

    @Test
    void testSchemaIntegrity() throws Exception {
        Set<String> tables = new HashSet<>();
        try (Connection connection = connect();
             ResultSet rs = connection.getMetaData()
                     .getTables(null, "public", "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME"));
            }
        }
        assertTrue(tables.containsAll(Set.of(
                        "finance_account", "finance_transaction", "finance_category",
                        "finance_category_rule",
                        "identity_household", "identity_member", "identity_session")),
                () -> "missing tables, found: " + tables);
    }

    @Test
    void testSeedData() throws Exception {
        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("select count(*) from finance_category")) {
            assertTrue(rs.next());
            assertEquals(15, rs.getInt(1), "expected 15 seeded categories");
        }
    }

    private static Connection connect() throws Exception {
        return DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
    }
}
