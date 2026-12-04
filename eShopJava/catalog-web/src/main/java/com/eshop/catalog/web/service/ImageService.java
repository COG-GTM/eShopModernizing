package com.eshop.catalog.web.service;

import com.eshop.catalog.domain.model.CatalogItem;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

/** Port of IImageService. */
public interface ImageService {

    record TempImage(String name, String url) {
    }

    record ImageContent(byte[] bytes, String contentType) {
    }

    TempImage uploadTempImage(MultipartFile file, Integer catalogItemId) throws IOException;

    String baseUrl();

    /** Moves an uploaded temp image ({@link CatalogItem#getTempImageName()}) to the item's permanent location. */
    void updateImage(CatalogItem item) throws IOException;

    String urlDefaultImage();

    String buildUrlImage(CatalogItem item);

    void initializeCatalogImages();

    /** Reads {@code <base>/<relativePath>}, e.g. {@code 7/7.png} or {@code temp/<guid>/x.png}. */
    Optional<ImageContent> readImage(String relativePath);

    default Optional<ImageContent> readImage(CatalogItem item) {
        return readImage(item.getId() + "/" + item.getPictureFileName());
    }

    static String contentType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".bmp")) return "image/bmp";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".webp")) return "image/webp";
        return "application/octet-stream";
    }

    static String fileName(String path) {
        String normalized = path.replace('\\', '/');
        return normalized.substring(normalized.lastIndexOf('/') + 1);
    }

    static boolean isSafePath(String relativePath) {
        return relativePath != null && !relativePath.isBlank() && !relativePath.contains("..")
                && !relativePath.startsWith("/") && !relativePath.contains("\\") && !relativePath.contains(":");
    }
}
