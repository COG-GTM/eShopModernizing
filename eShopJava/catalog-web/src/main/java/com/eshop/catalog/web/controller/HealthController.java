package com.eshop.catalog.web.controller;

import com.eshop.catalog.web.config.CatalogSettings;
import com.eshop.catalog.web.service.ImageService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Port of HealthController. {@code /health/detailed} is what validate-features.ps1 polls; {@code /api/health} is what
 * migrate-traffic.sh polls through nginx.
 */
@RestController
public class HealthController {

    private final CatalogSettings settings;
    private final ObjectProvider<DataSource> dataSource;
    private final ImageService imageService;
    private final String version;

    public HealthController(CatalogSettings settings, ObjectProvider<DataSource> dataSource, ImageService imageService,
                            @Value("${eshop.version:Java 21 / Spring Boot 3}") String version) {
        this.settings = settings;
        this.dataSource = dataSource;
        this.imageService = imageService;
        this.version = version;
    }

    @GetMapping({"/api/health", "/health"})
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        boolean healthy = !"Unhealthy".equals(databaseStatus());
        body.put("status", healthy ? "Healthy" : "Unhealthy");
        body.put("timestamp", Instant.now().toString());
        body.put("version", version);
        body.put("platform", "java");
        return ResponseEntity.status(healthy ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    @GetMapping({"/api/health/detailed", "/health/detailed"})
    public ResponseEntity<Map<String, Object>> detailed() {
        Map<String, Object> checks = new LinkedHashMap<>();
        String database = databaseStatus();
        checks.put("database", database);
        checks.put("imageStorage", settings.useAzureStorage() ? azureStorageStatus() : "Healthy (local)");
        checks.put("authentication", settings.useAzureActiveDirectory() ? "AzureActiveDirectory" : "Local");

        Map<String, Object> configuration = new LinkedHashMap<>();
        configuration.put("UseMockData", settings.useMockData());
        configuration.put("UseCustomizationData", settings.useCustomizationData());
        configuration.put("UseAzureStorage", settings.useAzureStorage());
        configuration.put("UseAzureManagedIdentity", settings.useAzureManagedIdentity());
        configuration.put("UseAzureActiveDirectory", settings.useAzureActiveDirectory());

        boolean healthy = !checks.containsValue("Unhealthy");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", healthy ? "Healthy" : "Unhealthy");
        body.put("timestamp", Instant.now().toString());
        body.put("version", version);
        body.put("platform", "java");
        body.put("configuration", configuration);
        body.put("checks", checks);
        return ResponseEntity.status(healthy ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    private String databaseStatus() {
        DataSource ds = dataSource.getIfAvailable();
        if (ds == null) {
            return "Healthy (mock data)";
        }
        try (Connection connection = ds.getConnection()) {
            return connection.isValid(5) ? "Healthy" : "Unhealthy";
        } catch (Exception e) {
            return "Unhealthy";
        }
    }

    private String azureStorageStatus() {
        try {
            imageService.readImage("temp/default.png");
            return "Healthy";
        } catch (Exception e) {
            return "Unhealthy";
        }
    }
}
