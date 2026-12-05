package com.example.hms;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Project Name : Hospital Management System
 * Module       : Database Configuration
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Verifies that the Spring Boot application starts and that the
 * database configuration is present and usable. The production
 * properties are asserted from the main resource file, while the
 * running context uses the test-only in-memory H2 database.
 */

@SpringBootTest
class HospitalManagementSystemApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private DataSource dataSource;

    // The application context must start with the configured datasource
    @Test
    void contextLoads() {

        assertThat(applicationContext).isNotNull();
    }

    // The production configuration file must exist on the classpath source tree
    @Test
    void productionPropertiesFileExists() {

        assertThat(Files.exists(productionPropertiesPath())).isTrue();
    }

    // Production datasource settings must point at the local MySQL database
    @Test
    void productionDatasourceIsConfiguredForMySql() throws IOException {

        String properties = Files.readString(productionPropertiesPath());

        assertThat(properties)
                .contains("jdbc:mysql://localhost:3306/hms_jwt_db");
        assertThat(properties)
                .contains("com.mysql.cj.jdbc.Driver");
    }

    // JPA schema management settings must be configured for local development
    @Test
    void productionJpaConfigurationIsPresent() throws IOException {

        String properties = Files.readString(productionPropertiesPath());

        assertThat(properties)
                .contains("spring.jpa.hibernate.ddl-auto=update");
        assertThat(properties)
                .contains("spring.jpa.show-sql=true");
    }

    // The application identity and HTTP port must be configured
    @Test
    void applicationNameAndPortAreConfigured() throws IOException {

        String properties = Files.readString(productionPropertiesPath());

        assertThat(properties)
                .contains("spring.application.name=hospital-management-system");
        assertThat(properties).contains("server.port=8080");
    }

    // The configured datasource must hand out a usable connection
    @Test
    void datasourceProvidesWorkingConnection() throws SQLException {

        try (Connection connection = dataSource.getConnection()) {

            // A valid connection proves the datasource configuration is usable
            assertThat(connection.isValid(2)).isTrue();
        }
    }

    // Resolve the production file relative to the Maven project root
    private Path productionPropertiesPath() {

        return Path.of("src", "main", "resources", "application.properties");
    }
}
