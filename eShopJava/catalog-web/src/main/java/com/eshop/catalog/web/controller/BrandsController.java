package com.eshop.catalog.web.controller;

import com.eshop.catalog.domain.model.CatalogBrand;
import com.eshop.catalog.web.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Port of BrandsController ({@code /api/brands}). */
@RestController
@RequestMapping("/api/brands")
public class BrandsController {

    private final CatalogService catalogService;

    public BrandsController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<CatalogBrand> get() {
        return catalogService.getCatalogBrands();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CatalogBrand> get(@PathVariable int id) {
        return catalogService.getCatalogBrands().stream()
                .filter(b -> b.getId() == id)
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        return catalogService.removeCatalogBrand(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
