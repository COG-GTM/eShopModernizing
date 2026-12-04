package com.eshop.catalog.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** UseAzureActiveDirectory=true: protected pages start an OpenID Connect sign-in with Microsoft Entra ID. */
@SpringBootTest(properties = {
        "eshop.use-azure-active-directory=true",
        "eshop.azure-ad.tenant-id=contoso.onmicrosoft.com",
        "eshop.azure-ad.client-id=00000000-0000-0000-0000-000000000001",
        "eshop.azure-ad.client-secret=test-secret"})
@AutoConfigureMockMvc
class WebAzureActiveDirectoryTests {

    @Autowired
    MockMvc mvc;

    @Test
    void protectedPageRedirectsToEntraId() throws Exception {
        mvc.perform(get("/Catalog")).andExpect(status().isOk());
        mvc.perform(get("/Catalog/Create")).andExpect(redirectedUrl("http://localhost/oauth2/authorization/azure"));
        mvc.perform(get("/oauth2/authorization/azure"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location",
                        startsWith("https://login.microsoftonline.com/contoso.onmicrosoft.com/oauth2/v2.0/authorize?response_type=code&client_id=00000000-0000-0000-0000-000000000001&scope=openid%20profile%20email")));
        mvc.perform(get("/health/detailed")).andExpect(jsonPath("$.checks.authentication").value("AzureActiveDirectory"));
    }
}
