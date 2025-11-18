package com.notasprivadas.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class to verify that SQLite database schema is correctly created.
 * 
 * This test verifies that Hibernate's ddl-auto: update properly creates
 * all required tables (users, user_roles, notes, login_attempts).
 */
@SpringBootTest
class DatabaseSchemaTest {

    @Autowired
    private DataSource dataSource;

    /**
     * Test that verifies all required tables are created by Hibernate.
     * 
     * Expected tables:
     * - users: stores user accounts
     * - user_roles: stores user roles (many-to-many relationship)
     * - notes: stores user notes
     * - login_attempts: stores failed login attempts for lockout mechanism
     */
    @Test
    void testAllTablesAreCreated() throws Exception {
        List<String> tableNames = new ArrayList<>();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            // Get all tables
            try (ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    tableNames.add(tableName);
                    System.out.println("Found table: " + tableName);
                }
            }
        }
        
        // Verify all required tables exist
        assertThat(tableNames).contains("users");
        assertThat(tableNames).contains("user_roles");
        assertThat(tableNames).contains("notes");
        assertThat(tableNames).contains("login_attempts");
        
        System.out.println("\n✓ All required tables created successfully:");
        System.out.println("  - users");
        System.out.println("  - user_roles");
        System.out.println("  - notes");
        System.out.println("  - login_attempts");
    }

    /**
     * Test that verifies the users table has the correct columns.
     */
    @Test
    void testUsersTableSchema() throws Exception {
        List<String> columnNames = new ArrayList<>();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            // Get columns for users table
            try (ResultSet columns = metaData.getColumns(null, null, "users", "%")) {
                while (columns.next()) {
                    String columnName = columns.getString("COLUMN_NAME");
                    columnNames.add(columnName);
                    System.out.println("users." + columnName);
                }
            }
        }
        
        // Verify required columns exist
        assertThat(columnNames).contains("id");
        assertThat(columnNames).contains("email");
        assertThat(columnNames).contains("password");
        assertThat(columnNames).contains("created_at");
        assertThat(columnNames).contains("updated_at");
        
        System.out.println("✓ Users table schema is correct");
    }

    /**
     * Test that verifies the notes table has the correct columns.
     */
    @Test
    void testNotesTableSchema() throws Exception {
        List<String> columnNames = new ArrayList<>();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            // Get columns for notes table
            try (ResultSet columns = metaData.getColumns(null, null, "notes", "%")) {
                while (columns.next()) {
                    String columnName = columns.getString("COLUMN_NAME");
                    columnNames.add(columnName);
                    System.out.println("notes." + columnName);
                }
            }
        }
        
        // Verify required columns exist
        assertThat(columnNames).contains("id");
        assertThat(columnNames).contains("title");
        assertThat(columnNames).contains("content");
        assertThat(columnNames).contains("user_id");
        assertThat(columnNames).contains("created_at");
        assertThat(columnNames).contains("updated_at");
        
        System.out.println("✓ Notes table schema is correct");
    }

    /**
     * Test that verifies the login_attempts table has the correct columns.
     */
    @Test
    void testLoginAttemptsTableSchema() throws Exception {
        List<String> columnNames = new ArrayList<>();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            // Get columns for login_attempts table
            try (ResultSet columns = metaData.getColumns(null, null, "login_attempts", "%")) {
                while (columns.next()) {
                    String columnName = columns.getString("COLUMN_NAME");
                    columnNames.add(columnName);
                    System.out.println("login_attempts." + columnName);
                }
            }
        }
        
        // Verify required columns exist
        assertThat(columnNames).contains("id");
        assertThat(columnNames).contains("email");
        assertThat(columnNames).contains("attempt_count");
        assertThat(columnNames).contains("last_attempt_time");
        assertThat(columnNames).contains("locked_until");
        
        System.out.println("✓ Login attempts table schema is correct");
    }
}
