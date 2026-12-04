package com.eshop.catalog.api.service;

import com.eshop.catalog.domain.model.CatalogBrand;
import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.domain.model.CatalogType;
import com.eshop.catalog.domain.repository.CatalogBrandRepository;
import com.eshop.catalog.domain.repository.CatalogItemRepository;
import com.eshop.catalog.domain.repository.CatalogTypeRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@ConditionalOnProperty(name = "eshop.use-mock-data", havingValue = "false")
@Transactional(readOnly = true)
public class JpaCatalogApiService implements CatalogApiService {

    private final CatalogItemRepository items;
    private final CatalogBrandRepository brands;
    private final CatalogTypeRepository types;

    public JpaCatalogApiService(CatalogItemRepository items, CatalogBrandRepository brands, CatalogTypeRepository types) {
        this.items = items;
        this.brands = brands;
        this.types = types;
    }

    @Override
    public PaginatedItems<CatalogItem> getCatalogItemsPaginated(int pageSize, int pageIndex) {
        int size = Math.max(pageSize, 1);
        int index = Math.max(pageIndex, 0);
        Page<CatalogItem> page = items.findAll(PageRequest.of(index, size, Sort.by("name")));
        return new PaginatedItems<>(index, size, page.getTotalElements(), page.getContent());
    }

    @Override
    public Optional<CatalogItem> findCatalogItem(int id) {
        return items.findWithBrandAndTypeById(id);
    }

    @Override
    public List<CatalogBrand> getCatalogBrands() {
        return brands.findAll();
    }

    @Override
    public List<CatalogType> getCatalogTypes() {
        return types.findAll();
    }

    @Override
    @Transactional
    public CatalogItem createCatalogItem(CatalogItem item) {
        item.setId(null);
        item.setCatalogBrand(null);
        item.setCatalogType(null);
        return items.save(item);
    }

    @Override
    @Transactional
    public void updateCatalogItem(CatalogItem item) {
        item.setCatalogBrand(null);
        item.setCatalogType(null);
        items.save(item);
    }

    @Override
    @Transactional
    public void removeCatalogItem(CatalogItem item) {
        items.deleteById(item.getId());
    }
}
