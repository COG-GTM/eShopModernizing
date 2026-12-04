package com.eshop.catalog.api.controller;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Instant;
import java.util.Map;

/** Port of eShopCoreAPI HealthController ({@code /api/health}) and the {@code MapHealthChecks("/health")} endpoint. */
@RestController
public class HealthApiController {

    private final ObjectProvider<DataSource> dataSource;

    public HealthApiController(ObjectProvider<DataSource> dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/api/health")
    public Map<String, Object> get() {
        return Map.of("status", "Healthy", "timestamp", Instant.now().toString(), "platform", "java");
    }

    @GetMapping(value = "/health", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> health() {
        DataSource ds = dataSource.getIfAvailable();
        if (ds == null) {
            return ResponseEntity.ok("Healthy");
        }
        try (Connection connection = ds.getConnection()) {
            if (connection.isValid(5)) {
                return ResponseEntity.ok("Healthy");
            }
        } catch (Exception ignored) {
            // reported as Unhealthy below
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Unhealthy");
    }
}
