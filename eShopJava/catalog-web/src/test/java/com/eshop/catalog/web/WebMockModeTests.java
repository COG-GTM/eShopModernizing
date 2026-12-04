package com.eshop.catalog.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** validate-features.ps1 configuration 1: UseMockData=true, local images, local (cookie) auth. */
@SpringBootTest(properties = "eshop.local-image-directory=target/test-pics")
@AutoConfigureMockMvc
@DirtiesContext
class WebMockModeTests {

    @Autowired
    MockMvc mvc;

    @Test
    void catalogIndexListsMockItemsWithPaging() throws Exception {
        mvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(".NET Bot Black Hoodie")))
                .andExpect(content().string(containsString("Showing 10 of 5 products - Page 1 - 1")))
                .andExpect(content().string(containsString("/pics/1/1.png")));
        mvc.perform(get("/Catalog/Index").param("pageSize", "2").param("pageIndex", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Page 2 - 3")));
    }

    @Test
    void detailsAndUnknownItem() throws Exception {
        mvc.perform(get("/Catalog/Details/2")).andExpect(status().isOk())
                .andExpect(content().string(containsString(".NET Black &amp; White Mug")));
        mvc.perform(get("/Catalog/Details/999")).andExpect(status().isNotFound());
    }

    @Test
    void createRequiresSignInAndLocalLoginAcceptsAnyNonEmptyCredentials() throws Exception {
        mvc.perform(get("/Catalog/Create")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/Account/Login"));
        mvc.perform(get("/Account/Login")).andExpect(status().isOk()).andExpect(content().string(containsString("Log in")));
        mvc.perform(formLogin("/Account/Login").user("demo").password("anything"))
                .andExpect(authenticated().withUsername("demo"))
                .andExpect(redirectedUrl("/Catalog"));
        mvc.perform(formLogin("/Account/Login").user("demo").password(""))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/Account/Login?error"));
    }

    @Test
    void catalogCrud() throws Exception {
        mvc.perform(get("/Catalog/Create").with(user("demo"))).andExpect(status().isOk())
                .andExpect(content().string(containsString("[ Create ]")));
        mvc.perform(post("/Catalog/Create").with(user("demo")).with(csrf())
                        .param("name", "Java Duke Mug").param("description", "Duke").param("price", "9.99")
                        .param("catalogBrandId", "5").param("catalogTypeId", "1").param("pictureFileName", "dummy.png")
                        .param("availableStock", "10").param("restockThreshold", "1").param("maxStockThreshold", "20"))
                .andExpect(redirectedUrl("/Catalog"));
        mvc.perform(get("/Catalog/Details/6")).andExpect(content().string(containsString("Java Duke Mug")));

        mvc.perform(post("/Catalog/Create").with(user("demo")).with(csrf()).param("name", "").param("price", "-1")
                        .param("catalogBrandId", "5").param("catalogTypeId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("The Name field is required.")));

        mvc.perform(get("/Catalog/Edit/6").with(user("demo"))).andExpect(status().isOk());
        mvc.perform(post("/Catalog/Edit/6").with(user("demo")).with(csrf())
                        .param("id", "6").param("name", "Java Duke Mug XL").param("price", "11.50")
                        .param("catalogBrandId", "5").param("catalogTypeId", "1").param("pictureFileName", "dummy.png")
                        .param("availableStock", "10").param("restockThreshold", "1").param("maxStockThreshold", "20"))
                .andExpect(redirectedUrl("/Catalog"));
        mvc.perform(get("/Catalog/Details/6")).andExpect(content().string(containsString("Java Duke Mug XL")))
                .andExpect(content().string(containsString("11.50")));

        mvc.perform(get("/Catalog/Delete/6").with(user("demo"))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Are you sure you want to delete this?")));
        mvc.perform(post("/Catalog/Delete/6").with(user("demo")).with(csrf())).andExpect(redirectedUrl("/Catalog"));
        mvc.perform(get("/Catalog")).andExpect(content().string(not(containsString("Java Duke Mug"))));
    }

    @Test
    void imageServing() throws Exception {
        mvc.perform(get("/pics/1/1.png")).andExpect(status().isOk()).andExpect(header().string("Content-Type", "image/png"));
        mvc.perform(get("/items/3/pic")).andExpect(status().isOk()).andExpect(header().string("Content-Type", "image/png"));
        mvc.perform(get("/items/999/pic")).andExpect(status().isNotFound());
        mvc.perform(get("/items/0/pic")).andExpect(status().isBadRequest());
        mvc.perform(get("/pics/default.png")).andExpect(status().isOk());
        mvc.perform(get("/Pics/dummy.png")).andExpect(status().isOk());
        mvc.perform(get("/images/brand.png")).andExpect(status().isOk());
        mvc.perform(get("/css/Site.css")).andExpect(status().isOk());
        mvc.perform(get("/api/imageupload/default")).andExpect(jsonPath("$.imageUrl").value("/pics/default.png"));

        byte[] png = getClass().getResourceAsStream("/catalog-pics/2.png").readAllBytes();
        mvc.perform(multipart("/api/imageupload/upload").file(new MockMultipartFile("file", "new.png", "image/png", png)).param("catalogItemId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl").value("/pics/temp/1/new.png"));
        mvc.perform(get("/pics/temp/1/new.png")).andExpect(status().isOk()).andExpect(content().bytes(png));
        mvc.perform(multipart("/api/imageupload/upload").file(new MockMultipartFile("file", "x.txt", "text/plain", "x".getBytes())))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/pics/..%2Fapplication.yml")).andExpect(status().is4xxClientError());
    }

    @Test
    void healthEndpoints() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("Healthy"));
        mvc.perform(get("/health/detailed")).andExpect(status().isOk())
                .andExpect(jsonPath("$.configuration.UseMockData").value(true))
                .andExpect(jsonPath("$.configuration.UseAzureStorage").value(false))
                .andExpect(jsonPath("$.checks.database").value("Healthy (mock data)"))
                .andExpect(jsonPath("$.checks.authentication").value("Local"));
    }

    @Test
    void brandsAndFilesApi() throws Exception {
        mvc.perform(get("/api/brands")).andExpect(jsonPath("$.length()").value(5)).andExpect(jsonPath("$[1].brand").value(".NET"));
        mvc.perform(get("/api/brands/4")).andExpect(jsonPath("$.brand").value("SQL Server"));
        mvc.perform(get("/api/brands/42")).andExpect(status().isNotFound());
        mvc.perform(get("/api/files")).andExpect(header().string("Content-Disposition", containsString("brands.json")))
                .andExpect(jsonPath("$[0].brand").value("Azure"));
    }
}
