package com.eshop.catalog.web.controller;

import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.web.service.CatalogService;
import com.eshop.catalog.web.service.ImageService;
import com.eshop.catalog.web.service.ImageService.ImageContent;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.Duration;
import java.util.Optional;

/** Port of PicController ({@code /items/{id}/pic}) plus the {@code /pics/**} URLs produced by the image services. */
@RestController
public class PicController {

    private final CatalogService catalogService;
    private final ImageService imageService;

    public PicController(CatalogService catalogService, ImageService imageService) {
        this.catalogService = catalogService;
        this.imageService = imageService;
    }

    @GetMapping("/items/{catalogItemId}/pic")
    public ResponseEntity<byte[]> getImage(@PathVariable int catalogItemId) {
        if (catalogItemId <= 0) {
            return ResponseEntity.badRequest().build();
        }
        Optional<CatalogItem> item = catalogService.findCatalogItem(catalogItemId);
        if (item.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return respond(imageService.readImage(item.get())
                .or(() -> bundled(item.get().getPictureFileName())));
    }

    @GetMapping("/pics/**")
    public ResponseEntity<byte[]> getPicture(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String relative = path.replaceFirst("(?i)^/pics/", "");
        if (relative.equalsIgnoreCase("default.png") || relative.equalsIgnoreCase("temp/default.png")) {
            return respond(imageService.readImage(relative).or(() -> bundled("dummy.png")));
        }
        if (!ImageService.isSafePath(relative)) {
            return ResponseEntity.badRequest().build();
        }
        return respond(imageService.readImage(relative).or(() -> bundled(ImageService.fileName(relative))));
    }

    private static Optional<ImageContent> bundled(String fileName) {
        for (String candidate : new String[]{"catalog-pics/" + fileName, "static/Pics/" + fileName}) {
            ClassPathResource resource = new ClassPathResource(candidate);
            if (ImageService.isSafePath(fileName) && resource.exists()) {
                try {
                    return Optional.of(new ImageContent(resource.getContentAsByteArray(), ImageService.contentType(fileName)));
                } catch (IOException ignored) {
                    return Optional.empty();
                }
            }
        }
        return Optional.empty();
    }

    private static ResponseEntity<byte[]> respond(Optional<ImageContent> image) {
        return image.map(i -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(i.contentType()))
                        .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)))
                        .body(i.bytes()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
