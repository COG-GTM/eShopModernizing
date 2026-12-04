package com.eshop.catalog.domain.config;

import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * SQL Server wiring, only active when {@code eshop.use-mock-data=false}. In mock mode no DataSource exists,
 * so JPA/Hibernate auto-configuration backs off and the apps run purely in memory (like the .NET mock services).
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "eshop.use-mock-data", havingValue = "false")
public class CatalogDataSourceConfiguration {

    private static final Logger log = LoggerFactory.getLogger(CatalogDataSourceConfiguration.class);

    @Bean
    public DataSource dataSource(@Value("${eshop.connection-string:}") String connectionString,
                                 @Value("${eshop.use-azure-managed-identity:false}") boolean useManagedIdentity,
                                 @Value("${eshop.database.create-if-missing:true}") boolean createIfMissing) {
        SqlServerConnectionStrings.Parsed parsed = SqlServerConnectionStrings.parse(connectionString, useManagedIdentity);
        if (createIfMissing && parsed.database() != null) {
            createDatabaseIfMissing(parsed);
        }
        HikariDataSource ds = new HikariDataSource();
        ds.setPoolName("catalog-db");
        ds.setJdbcUrl(parsed.jdbcUrl());
        ds.setUsername(parsed.username());
        ds.setPassword(parsed.password());
        ds.setInitializationFailTimeout(-1);
        return ds;
    }

    @Bean
    @ConditionalOnProperty(name = "eshop.database.initialize", havingValue = "true", matchIfMissing = true)
    public DataSourceInitializer catalogSchemaInitializer(DataSource dataSource) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource("db/catalog-schema-sqlserver.sql"));
        populator.setSeparator("GO");
        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);
        initializer.setDatabasePopulator(populator);
        return initializer;
    }

    private static void createDatabaseIfMissing(SqlServerConnectionStrings.Parsed parsed) {
        SqlServerConnectionStrings.Parsed master = parsed.withDatabase("master");
        Properties props = new Properties();
        if (parsed.username() != null) {
            props.put("user", parsed.username());
        }
        if (parsed.password() != null) {
            props.put("password", parsed.password());
        }
        SQLException last = null;
        for (int attempt = 1; attempt <= 30; attempt++) {
            try (Connection connection = DriverManager.getConnection(master.jdbcUrl(), props)) {
                try (PreparedStatement exists = connection.prepareStatement("SELECT 1 FROM sys.databases WHERE name = ?")) {
                    exists.setString(1, parsed.database());
                    try (ResultSet rs = exists.executeQuery()) {
                        if (rs.next()) {
                            return;
                        }
                    }
                }
                try (Statement create = connection.createStatement()) {
                    create.execute("CREATE DATABASE [" + parsed.database().replace("]", "]]") + "]");
                    log.info("Created catalog database {}", parsed.database());
                }
                return;
            } catch (SQLException e) {
                last = e;
                log.warn("Waiting for SQL Server ({}/30): {}", attempt, e.getMessage());
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        log.warn("Could not verify/create database {}; continuing with existing database", parsed.database(), last);
    }
}
