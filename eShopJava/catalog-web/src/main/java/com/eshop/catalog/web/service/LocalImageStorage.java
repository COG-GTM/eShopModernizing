package com.eshop.catalog.web.service;

import com.eshop.catalog.domain.model.CatalogItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

/**
 * Port of ImageMockStorage. URLs keep the .NET shape ({@code /pics/{id}/{file}}); files are served from a local
 * directory (uploads) and fall back to the bundled sample pictures and {@code dummy.png}.
 */
@Service
@ConditionalOnProperty(name = "eshop.use-azure-storage", havingValue = "false", matchIfMissing = true)
public class LocalImageStorage implements ImageService {

    private final Path root;

    public LocalImageStorage(@Value("${eshop.local-image-directory:${java.io.tmpdir}/eshop-pics}") Path root) {
        this.root = root;
    }

    @Override
    public TempImage uploadTempImage(MultipartFile file, Integer catalogItemId) throws IOException {
        String fileName = StringUtils.cleanPath(ImageService.fileName(String.valueOf(file.getOriginalFilename())));
        String folder = catalogItemId != null ? "temp/" + catalogItemId : "temp/" + UUID.randomUUID();
        Path target = root.resolve(folder).resolve(fileName);
        Files.createDirectories(target.getParent());
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        String name = folder + "/" + fileName;
        return new TempImage(name, baseUrl() + name);
    }

    @Override
    public String baseUrl() {
        return "/pics/";
    }

    @Override
    public void updateImage(CatalogItem item) throws IOException {
        String temp = item.getTempImageName();
        if (!ImageService.isSafePath(temp)) {
            return;
        }
        Path source = root.resolve(temp);
        if (!Files.exists(source)) {
            return;
        }
        String fileName = ImageService.fileName(temp);
        Path target = root.resolve(String.valueOf(item.getId())).resolve(fileName);
        Files.createDirectories(target.getParent());
        Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        item.setPictureFileName(fileName);
        item.setTempImageName(null);
    }

    @Override
    public String urlDefaultImage() {
        return "/pics/default.png";
    }

    @Override
    public String buildUrlImage(CatalogItem item) {
        if (!StringUtils.hasText(item.getPictureFileName())) {
            return urlDefaultImage();
        }
        return "/pics/" + item.getId() + "/" + item.getPictureFileName();
    }

    @Override
    public void initializeCatalogImages() {
    }

    @Override
    public Optional<ImageContent> readImage(String relativePath) {
        if (!ImageService.isSafePath(relativePath)) {
            return Optional.empty();
        }
        String fileName = ImageService.fileName(relativePath);
        try {
            Path uploaded = root.resolve(relativePath).normalize();
            if (uploaded.startsWith(root.normalize()) && Files.isRegularFile(uploaded)) {
                return Optional.of(new ImageContent(Files.readAllBytes(uploaded), ImageService.contentType(fileName)));
            }
            for (String candidate : new String[]{"catalog-pics/" + fileName, "static/Pics/" + fileName}) {
                ClassPathResource resource = new ClassPathResource(candidate);
                if (resource.exists()) {
                    try (InputStream in = resource.getInputStream()) {
                        return Optional.of(new ImageContent(in.readAllBytes(), ImageService.contentType(fileName)));
                    }
                }
            }
        } catch (IOException e) {
            return Optional.empty();
        }
        return Optional.empty();
    }
}
