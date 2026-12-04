package com.eshop.catalog.web.controller;

import com.eshop.catalog.web.service.ImageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Port of ImageUploadController ({@code /api/imageupload/*}). Also serves {@code POST /uploadimage}, the endpoint the
 * unchanged {@code wwwroot/js/site.js} posts to from the Create/Edit forms.
 */
@RestController
public class ImageUploadController {

    private static final Set<String> ALLOWED = Set.of("image/png", "image/jpeg", "image/gif", "image/bmp", "image/webp");

    private final ImageService imageService;

    public ImageUploadController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping("/api/imageupload/upload")
    public ResponseEntity<?> upload(@RequestParam(value = "file", required = false) MultipartFile file,
                                    @RequestParam(value = "catalogItemId", required = false) Integer catalogItemId) throws IOException {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("No file uploaded");
        }
        if (!isImage(file)) {
            return ResponseEntity.badRequest().body("Only image files are allowed");
        }
        ImageService.TempImage image = imageService.uploadTempImage(file, catalogItemId);
        return ResponseEntity.ok(Map.of("imageUrl", image.url(), "name", image.name()));
    }

    @GetMapping("/api/imageupload/default")
    public Map<String, String> defaultImage() {
        return Map.of("imageUrl", imageService.urlDefaultImage());
    }

    @PostMapping("/uploadimage")
    public ResponseEntity<?> uploadFromEditor(@RequestParam(value = "HelpSectionImages", required = false) MultipartFile file,
                                              @RequestParam(value = "itemId", required = false) String itemId) throws IOException {
        if (file == null || file.isEmpty() || !isImage(file)) {
            return ResponseEntity.badRequest().body("Not a valid image");
        }
        Integer id = itemId != null && itemId.matches("\\d+") ? Integer.valueOf(itemId) : null;
        ImageService.TempImage image = imageService.uploadTempImage(file, id);
        return ResponseEntity.ok(Map.of("name", image.name(), "url", image.url()));
    }

    private static boolean isImage(MultipartFile file) {
        String type = file.getContentType();
        return type != null && ALLOWED.contains(type.toLowerCase());
    }
}
