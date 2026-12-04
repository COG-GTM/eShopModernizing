package com.eshop.catalog.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Java equivalent of ICatalogConfiguration. Values are bound from the same keys the .NET app reads
 * (AppSettings__*, Azure__*) in application.yml, so one environment file can drive both stacks.
 */
@ConfigurationProperties(prefix = "eshop")
public record CatalogSettings(
        boolean useMockData,
        boolean useCustomizationData,
        boolean useAzureStorage,
        boolean useAzureManagedIdentity,
        boolean useAzureActiveDirectory,
        String storageConnectionString,
        String storageAccountName,
        String storageContainer,
        AzureAd azureAd) {

    public CatalogSettings {
        storageContainer = (storageContainer == null || storageContainer.isBlank()) ? "pics" : storageContainer;
        azureAd = azureAd == null ? new AzureAd(null, null, null, null, null) : azureAd;
    }

    public record AzureAd(String instance, String tenantId, String clientId, String clientSecret, String postLogoutRedirectUri) {
    }
}
