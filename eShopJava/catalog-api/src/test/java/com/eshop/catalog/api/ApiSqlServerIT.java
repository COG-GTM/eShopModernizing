package com.eshop.catalog.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ApiSqlServerIT {

    @Container
    static final MSSQLServerContainer<?> SQL = new MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest").acceptLicense();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("eshop.use-mock-data", () -> "false");
        registry.add("eshop.connection-string", () -> "Server=tcp:" + SQL.getHost() + "," + SQL.getMappedPort(1433)
                + ";Database=CatalogDb;User Id=" + SQL.getUsername() + ";Password=" + SQL.getPassword() + ";TrustServerCertificate=true");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void crudAgainstSqlServer() throws Exception {
        mvc.perform(get("/health")).andExpect(content().string("Healthy"));
        mvc.perform(get("/api/catalog/items").param("pageSize", "10"))
                .andExpect(jsonPath("$.count").value(12))
                .andExpect(jsonPath("$.data[0].name").value(".NET Black & White Mug"))
                .andExpect(jsonPath("$.data[0].catalogType.type").value("Mug"));
        mvc.perform(get("/api/catalog/brands")).andExpect(jsonPath("$.length()").value(5));

        String body = """
                {"name":"Java Duke Mug","price":9.99,"pictureFileName":"dummy.png","catalogTypeId":1,"catalogBrandId":5,
                 "availableStock":10,"restockThreshold":1,"maxStockThreshold":20}""";
        mvc.perform(post("/api/catalog/items").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(21));
        mvc.perform(put("/api/catalog/items/21").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replaceFirst("\\{", "{\"id\":21,").replace("9.99", "12.50")))
                .andExpect(status().isNoContent());
        assertThat(jdbc.queryForObject("SELECT Price FROM dbo.Catalog WHERE Id = 21", BigDecimal.class)).isEqualByComparingTo("12.50");
        mvc.perform(get("/api/catalog/items/21")).andExpect(jsonPath("$.catalogBrand.brand").value("Other"));
        mvc.perform(delete("/api/catalog/items/21")).andExpect(status().isNoContent());
        mvc.perform(get("/api/catalog/items/21")).andExpect(status().isNotFound());
    }
}
