package com.eshop.catalog.web;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * validate-features.ps1 configuration 2: UseMockData=false + UseAzureStorage=true, against real SQL Server and
 * Azurite containers. Uses the same ADO.NET connection string format as docker-compose.override.yml.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class WebSqlServerAzureStorageIT {

    @Container
    static final MSSQLServerContainer<?> SQL = new MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest").acceptLicense();

    @Container
    @SuppressWarnings("resource")
    static final GenericContainer<?> AZURITE = new GenericContainer<>("mcr.microsoft.com/azure-storage/azurite:3.33.0")
            .withExposedPorts(10000)
            .withCommand("azurite-blob", "--blobHost", "0.0.0.0", "--skipApiVersionCheck", "--loose");

    // Well-known Azurite development account key (public, documented by Microsoft)
    static String azuriteConnectionString() {
        return "DefaultEndpointsProtocol=http;AccountName=devstoreaccount1;"
                + "AccountKey=Eby8vdM02xNOcqFlqUwJPLlmEtlCDXJ1OUzFT50uSRZ6IFsuFq2UVErCz4I6tq/K1SZFPTOtr/KBHBeksoGMGw==;"
                + "BlobEndpoint=http://" + AZURITE.getHost() + ":" + AZURITE.getMappedPort(10000) + "/devstoreaccount1;";
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("eshop.use-mock-data", () -> "false");
        registry.add("eshop.use-azure-storage", () -> "true");
        registry.add("eshop.connection-string", () -> "Server=tcp:" + SQL.getHost() + "," + SQL.getMappedPort(1433)
                + ";Database=Microsoft.eShopOnContainers.Services.CatalogDb;User Id=" + SQL.getUsername()
                + ";Password=" + SQL.getPassword() + ";TrustServerCertificate=true");
        registry.add("eshop.storage-connection-string", WebSqlServerAzureStorageIT::azuriteConnectionString);
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    @Order(1)
    void schemaAndSeedDataMatchTheDotNetModel() {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Catalog", Integer.class)).isEqualTo(12);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dbo.CatalogBrand", Integer.class)).isEqualTo(5);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dbo.CatalogType", Integer.class)).isEqualTo(4);
        assertThat(jdbc.queryForObject("SELECT CAST(increment AS INT) FROM sys.sequences WHERE name = 'catalog_hilo'", Integer.class)).isEqualTo(10);
    }

    @Test
    @Order(2)
    void healthReportsDatabaseAndStorage() throws Exception {
        mvc.perform(get("/health/detailed")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Healthy"))
                .andExpect(jsonPath("$.configuration.UseMockData").value(false))
                .andExpect(jsonPath("$.configuration.UseAzureStorage").value(true))
                .andExpect(jsonPath("$.checks.database").value("Healthy"))
                .andExpect(jsonPath("$.checks.imageStorage").value("Healthy"));
        mvc.perform(get("/api/health")).andExpect(jsonPath("$.status").value("Healthy"));
    }

    @Test
    @Order(3)
    void catalogCrudWithHiLoIdsAndBlobImages() throws Exception {
        mvc.perform(get("/Catalog")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Showing 10 of 12 products - Page 1 - 2")));

        byte[] png = getClass().getResourceAsStream("/catalog-pics/7.png").readAllBytes();
        String tempName = JsonPath.read(
                mvc.perform(multipart("/uploadimage").file(new MockMultipartFile("HelpSectionImages", "duke.png", "image/png", png)))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString(), "$.name");
        assertThat(tempName).startsWith("temp/").endsWith("/duke.png");

        mvc.perform(post("/Catalog/Create").with(user("demo")).with(csrf())
                        .param("name", "Java Duke Mug").param("description", "Duke").param("price", "9.99")
                        .param("catalogBrandId", "5").param("catalogTypeId", "1").param("pictureFileName", "dummy.png")
                        .param("tempImageName", tempName)
                        .param("availableStock", "10").param("restockThreshold", "1").param("maxStockThreshold", "20"))
                .andExpect(redirectedUrl("/Catalog"));
        mvc.perform(post("/Catalog/Create").with(user("demo")).with(csrf())
                        .param("name", "Java Duke Shirt").param("price", "19.99")
                        .param("catalogBrandId", "5").param("catalogTypeId", "2").param("pictureFileName", "dummy.png"))
                .andExpect(redirectedUrl("/Catalog"));

        // catalog_hilo was restarted at 21 by the seed; pooled-lo hands out 21, 22, ... like CatalogItemHiLoGenerator
        assertThat(jdbc.queryForObject("SELECT Id FROM dbo.Catalog WHERE Name = 'Java Duke Mug'", Integer.class)).isEqualTo(21);
        assertThat(jdbc.queryForObject("SELECT Id FROM dbo.Catalog WHERE Name = 'Java Duke Shirt'", Integer.class)).isEqualTo(22);
        assertThat(jdbc.queryForObject("SELECT PictureFileName FROM dbo.Catalog WHERE Id = 21", String.class)).isEqualTo("duke.png");

        mvc.perform(get("/Catalog/Details/21")).andExpect(content().string(containsString("/pics/21/duke.png")));
        mvc.perform(get("/pics/21/duke.png")).andExpect(status().isOk()).andExpect(content().bytes(png));
        mvc.perform(get("/items/21/pic")).andExpect(status().isOk()).andExpect(content().bytes(png));
        mvc.perform(get("/items/1/pic")).andExpect(status().isOk());

        mvc.perform(post("/Catalog/Edit/22").with(user("demo")).with(csrf())
                        .param("id", "22").param("name", "Java Duke Shirt v2").param("price", "21.00")
                        .param("catalogBrandId", "4").param("catalogTypeId", "2").param("pictureFileName", "dummy.png"))
                .andExpect(redirectedUrl("/Catalog"));
        assertThat(jdbc.queryForObject("SELECT Name FROM dbo.Catalog WHERE Id = 22", String.class)).isEqualTo("Java Duke Shirt v2");
        assertThat(jdbc.queryForObject("SELECT CatalogBrandId FROM dbo.Catalog WHERE Id = 22", Integer.class)).isEqualTo(4);

        mvc.perform(post("/Catalog/Delete/22").with(user("demo")).with(csrf())).andExpect(redirectedUrl("/Catalog"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Catalog WHERE Id = 22", Integer.class)).isZero();
        mvc.perform(get("/Catalog/Details/22")).andExpect(status().isNotFound());
    }

    @Test
    @Order(4)
    void rowsWrittenByTheDotNetAppAreReadable() throws Exception {
        // Simulates the .NET app reserving the next HiLo block and inserting a row in the shared database
        long hi = jdbc.queryForObject("SELECT NEXT VALUE FOR catalog_hilo", Long.class);
        jdbc.update("INSERT INTO dbo.Catalog (Id, Name, Description, Price, PictureFileName, TempImageName, CatalogTypeId, CatalogBrandId, "
                + "AvailableStock, RestockThreshold, MaxStockThreshold, OnReorder) VALUES (?, 'Written by .NET', NULL, 5, 'dummy.png', NULL, 3, 2, 1, 0, 0, 0)", hi);
        mvc.perform(get("/Catalog/Details/" + hi)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Written by .NET")));
        assertThat(hi).isGreaterThanOrEqualTo(31);
    }
}
