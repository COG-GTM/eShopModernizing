package com.eshop.catalog.api.controller;

import com.eshop.catalog.api.service.CatalogApiService;
import com.eshop.catalog.api.service.PaginatedItems;
import com.eshop.catalog.domain.model.CatalogBrand;
import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.domain.model.CatalogType;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/** Port of eShopCoreAPI CatalogController ({@code /api/catalog}). */
@RestController
@RequestMapping("/api/catalog")
public class CatalogApiController {

    private final CatalogApiService catalogService;

    public CatalogApiController(CatalogApiService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/items")
    public PaginatedItems<CatalogItem> getCatalogItems(@RequestParam(defaultValue = "10") int pageSize,
                                                       @RequestParam(defaultValue = "0") int pageIndex) {
        return catalogService.getCatalogItemsPaginated(pageSize, pageIndex);
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<CatalogItem> getCatalogItem(@PathVariable int id) {
        return catalogService.findCatalogItem(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/brands")
    public List<CatalogBrand> getCatalogBrands() {
        return catalogService.getCatalogBrands();
    }

    @GetMapping("/types")
    public List<CatalogType> getCatalogTypes() {
        return catalogService.getCatalogTypes();
    }

    @PostMapping("/items")
    public ResponseEntity<CatalogItem> createCatalogItem(@Valid @RequestBody CatalogItem catalogItem) {
        CatalogItem created = catalogService.createCatalogItem(catalogItem);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<Void> updateCatalogItem(@PathVariable int id, @Valid @RequestBody CatalogItem catalogItem) {
        if (catalogItem.getId() == null || catalogItem.getId() != id) {
            return ResponseEntity.badRequest().build();
        }
        if (catalogService.findCatalogItem(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        catalogService.updateCatalogItem(catalogItem);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> deleteCatalogItem(@PathVariable int id) {
        return catalogService.findCatalogItem(id)
                .map(item -> {
                    catalogService.removeCatalogItem(item);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
