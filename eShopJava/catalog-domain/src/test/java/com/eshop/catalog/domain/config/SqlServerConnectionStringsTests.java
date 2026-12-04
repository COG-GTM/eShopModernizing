package com.eshop.catalog.domain.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SqlServerConnectionStringsTests {

    @Test
    void convertsDockerComposeAdoNetConnectionString() {
        var parsed = SqlServerConnectionStrings.parse(
                "Server=sql.data;Database=Microsoft.eShopOnContainers.Services.CatalogDb;User Id=sa;Password=Pass@word;TrustServerCertificate=true", false);
        assertThat(parsed.jdbcUrl()).isEqualTo(
                "jdbc:sqlserver://sql.data;databaseName=Microsoft.eShopOnContainers.Services.CatalogDb;encrypt=true;trustServerCertificate=true");
        assertThat(parsed.username()).isEqualTo("sa");
        assertThat(parsed.password()).isEqualTo("Pass@word");
        assertThat(parsed.database()).isEqualTo("Microsoft.eShopOnContainers.Services.CatalogDb");
    }

    @Test
    void convertsAzureSqlManagedIdentityConnectionString() {
        var parsed = SqlServerConnectionStrings.parse(
                "Server=tcp:myserver.database.windows.net,1433;Initial Catalog=CatalogDb;Encrypt=True;Connection Timeout=30", true);
        assertThat(parsed.jdbcUrl()).isEqualTo(
                "jdbc:sqlserver://myserver.database.windows.net:1433;databaseName=CatalogDb;encrypt=true;trustServerCertificate=false;loginTimeout=30;authentication=ActiveDirectoryDefault");
        assertThat(parsed.username()).isNull();
    }

    @Test
    void acceptsJdbcUrlsAndSwitchesDatabase() {
        var parsed = SqlServerConnectionStrings.parse("jdbc:sqlserver://localhost:1433;databaseName=CatalogDb;user=sa;password=x", false);
        assertThat(parsed.username()).isEqualTo("sa");
        assertThat(parsed.withDatabase("master").jdbcUrl()).isEqualTo("jdbc:sqlserver://localhost:1433;user=sa;password=x;databaseName=master");
    }
}
