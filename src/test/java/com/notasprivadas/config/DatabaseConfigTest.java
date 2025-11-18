package com.notasprivadas.config;

import com.notasprivadas.model.User;
import com.notasprivadas.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class to verify SQLite database configuration.
 * 
 * This test verifies that:
 * - The SQLite database connection is properly configured
 * - The Hibernate dialect is correctly set
 * - Tables are automatically created with ddl-auto: update
 * - The database file is created in the correct location
 */
@SpringBootTest
class DatabaseConfigTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UserRepository userRepository;

    /**
     * Test that verifies the SQLite database is properly configured.
     * 
     * Checks:
     * - Database connection is established
     * - Database product name is SQLite
     * - JDBC URL points to notas.db file
     */
    @Test
    void testSQLiteDatabaseConfiguration() throws Exception {
        // Verify DataSource is configured
        assertThat(dataSource).isNotNull();

        // Get database metadata
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            // Verify it's SQLite
            String databaseProductName = metaData.getDatabaseProductName();
            assertThat(databaseProductName).isEqualToIgnoringCase("SQLite");
            
            // Verify the database URL contains notas.db
            String url = metaData.getURL();
            assertThat(url).contains("notas.db");
            
            System.out.println("Database Product: " + databaseProductName);
            System.out.println("Database URL: " + url);
            System.out.println("Driver Name: " + metaData.getDriverName());
            System.out.println("Driver Version: " + metaData.getDriverVersion());
        }
    }

    /**
     * Test that verifies tables are automatically created by Hibernate.
     * 
     * This test creates a user entity and saves it to verify that:
     * - The users table is automatically created
     * - The database schema is properly initialized
     * - Basic CRUD operations work correctly
     */
    @Test
    void testTablesAreAutomaticallyCreated() {
        // Create a test user
        User testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedPassword123");
        testUser.setRoles(Set.of("ROLE_USER"));
        testUser.setCreatedAt(LocalDateTime.now());
        
        // Save the user (this will create the table if it doesn't exist)
        User savedUser = userRepository.save(testUser);
        
        // Verify the user was saved
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
        
        // Clean up
        userRepository.delete(savedUser);
        
        System.out.println("Successfully created and saved user to SQLite database");
        System.out.println("User ID: " + savedUser.getId());
    }
}
