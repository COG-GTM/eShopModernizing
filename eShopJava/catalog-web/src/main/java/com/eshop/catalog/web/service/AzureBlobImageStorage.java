package com.eshop.catalog.web.service;

import com.azure.core.util.BinaryData;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.azure.storage.blob.options.BlobParallelUploadOptions;
import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.web.config.CatalogSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;

/**
 * Port of ImageAzureStorage on the Azure Storage Blob SDK for Java. Uses the same blob layout
 * (container {@code pics}, {@code {id}/{file}}, {@code temp/...}). Images are streamed through the app at
 * {@code /pics/...} so the container does not need public access.
 */
@Service
@ConditionalOnProperty(name = "eshop.use-azure-storage", havingValue = "true")
public class AzureBlobImageStorage implements ImageService {

    private static final Logger log = LoggerFactory.getLogger(AzureBlobImageStorage.class);
    private static final String DEFAULT_IMAGE = "temp/default.png";

    private final BlobContainerClient container;

    public AzureBlobImageStorage(CatalogSettings settings) {
        this.container = serviceClient(settings).getBlobContainerClient(settings.storageContainer());
        initializeCatalogImages();
    }

    static BlobServiceClient serviceClient(CatalogSettings settings) {
        BlobServiceClientBuilder builder = new BlobServiceClientBuilder();
        if (StringUtils.hasText(settings.storageConnectionString())) {
            return builder.connectionString(settings.storageConnectionString()).buildClient();
        }
        if (settings.useAzureManagedIdentity() && StringUtils.hasText(settings.storageAccountName())) {
            return builder.endpoint("https://" + settings.storageAccountName() + ".blob.core.windows.net")
                    .credential(new DefaultAzureCredentialBuilder().build())
                    .buildClient();
        }
        throw new IllegalStateException("UseAzureStorage requires Azure:StorageConnectionString or Azure:StorageAccountName with managed identity");
    }

    @Override
    public TempImage uploadTempImage(MultipartFile file, Integer catalogItemId) throws IOException {
        String fileName = StringUtils.cleanPath(ImageService.fileName(String.valueOf(file.getOriginalFilename())));
        String folder = catalogItemId != null ? "temp/" + catalogItemId : "temp/" + UUID.randomUUID();
        String name = folder + "/" + fileName;
        try (InputStream in = file.getInputStream()) {
            upload(name, in.readAllBytes());
        }
        return new TempImage(name, baseUrl() + name);
    }

    @Override
    public String baseUrl() {
        return "/pics/";
    }

    @Override
    public void updateImage(CatalogItem item) {
        String temp = item.getTempImageName();
        if (!ImageService.isSafePath(temp)) {
            return;
        }
        BlobClient source = container.getBlobClient(temp);
        if (!source.exists()) {
            return;
        }
        String fileName = ImageService.fileName(temp);
        upload(item.getId() + "/" + fileName, source.downloadContent().toBytes());
        source.deleteIfExists();
        item.setPictureFileName(fileName);
        item.setTempImageName(null);
    }

    @Override
    public String urlDefaultImage() {
        return baseUrl() + DEFAULT_IMAGE;
    }

    @Override
    public String buildUrlImage(CatalogItem item) {
        if (!StringUtils.hasText(item.getPictureFileName())) {
            return urlDefaultImage();
        }
        return baseUrl() + item.getId() + "/" + item.getPictureFileName();
    }

    @Override
    public final void initializeCatalogImages() {
        try {
            container.createIfNotExists();
            BlobClient defaultImage = container.getBlobClient(DEFAULT_IMAGE);
            if (!defaultImage.exists()) {
                upload(DEFAULT_IMAGE, new ClassPathResource("static/Pics/dummy.png").getContentAsByteArray());
            }
        } catch (Exception e) {
            log.warn("Could not initialize blob container {}: {}", container.getBlobContainerName(), e.getMessage());
        }
    }

    @Override
    public Optional<ImageContent> readImage(String relativePath) {
        if (!ImageService.isSafePath(relativePath)) {
            return Optional.empty();
        }
        BlobClient blob = container.getBlobClient(relativePath);
        if (!blob.exists()) {
            return Optional.empty();
        }
        return Optional.of(new ImageContent(blob.downloadContent().toBytes(), ImageService.contentType(relativePath)));
    }

    private void upload(String name, byte[] bytes) {
        BlobParallelUploadOptions options = new BlobParallelUploadOptions(BinaryData.fromBytes(bytes))
                .setHeaders(new BlobHttpHeaders().setContentType(ImageService.contentType(name)));
        container.getBlobClient(name).uploadWithResponse(options, null, null);
    }
}
