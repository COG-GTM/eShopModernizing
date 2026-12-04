package com.eshop.catalog.web.controller;

import com.eshop.catalog.web.service.CatalogService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Port of FilesController: returns the brands as a downloadable JSON document. */
@RestController
@RequestMapping("/api/files")
public class FilesController {

    public record BrandDto(int id, String brand) {
    }

    private final CatalogService catalogService;

    public FilesController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public ResponseEntity<List<BrandDto>> get() {
        List<BrandDto> brands = catalogService.getCatalogBrands().stream()
                .map(b -> new BrandDto(b.getId(), b.getBrand()))
                .toList();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"brands.json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(brands);
    }
}
