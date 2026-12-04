package com.eshop.catalog.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
class ApiMockModeTests {

    @Autowired
    MockMvc mvc;

    @Test
    void readEndpoints() throws Exception {
        mvc.perform(get("/api/catalog/items").param("pageSize", "5").param("pageIndex", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageIndex").value(1))
                .andExpect(jsonPath("$.pageSize").value(5))
                .andExpect(jsonPath("$.count").value(12))
                .andExpect(jsonPath("$.data.length()").value(5));
        mvc.perform(get("/api/catalog/items/1")).andExpect(jsonPath("$.name").value(".NET Bot Black Hoodie"))
                .andExpect(jsonPath("$.catalogBrand.brand").value(".NET"));
        mvc.perform(get("/api/catalog/items/99")).andExpect(status().isNotFound());
        mvc.perform(get("/api/catalog/brands")).andExpect(jsonPath("$.length()").value(5));
        mvc.perform(get("/api/catalog/types")).andExpect(jsonPath("$[3].type").value("USB Memory Stick"));
    }

    @Test
    void crud() throws Exception {
        String body = """
                {"name":"Java Duke Mug","description":"Duke","price":9.99,"pictureFileName":"dummy.png",
                 "catalogTypeId":1,"catalogBrandId":5,"availableStock":10,"restockThreshold":1,"maxStockThreshold":20}""";
        mvc.perform(post("/api/catalog/items").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/catalog/items/13"))
                .andExpect(jsonPath("$.id").value(13));
        mvc.perform(post("/api/catalog/items").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"catalogTypeId\":1,\"catalogBrandId\":1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/catalog/items/13").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replaceFirst("\\{", "{\"id\":13,").replace("Java Duke Mug", "Renamed")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/catalog/items/13")).andExpect(jsonPath("$.name").value("Renamed"));
        mvc.perform(put("/api/catalog/items/13").contentType(MediaType.APPLICATION_JSON).content(body.replaceFirst("\\{", "{\"id\":14,")))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/catalog/items/77").contentType(MediaType.APPLICATION_JSON).content(body.replaceFirst("\\{", "{\"id\":77,")))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/catalog/items/13")).andExpect(status().isNoContent());
        mvc.perform(delete("/api/catalog/items/13")).andExpect(status().isNotFound());
    }

    @Test
    void health() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk()).andExpect(content().string("Healthy"));
        mvc.perform(get("/api/health")).andExpect(jsonPath("$.status").value("Healthy"));
        mvc.perform(get("/swagger/v1/swagger.json")).andExpect(status().isOk()).andExpect(jsonPath("$.paths['/api/catalog/items']").exists());
    }
}
