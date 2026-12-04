package com.eshop.catalog.web.service;

import com.eshop.catalog.domain.model.CatalogBrand;
import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.domain.model.CatalogType;
import com.eshop.catalog.domain.repository.CatalogBrandRepository;
import com.eshop.catalog.domain.repository.CatalogItemRepository;
import com.eshop.catalog.domain.repository.CatalogTypeRepository;
import com.eshop.catalog.web.model.PaginatedItems;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Port of CatalogService (EF Core) on Spring Data JPA; ids come from the catalog_hilo sequence. */
@Service
@ConditionalOnProperty(name = "eshop.use-mock-data", havingValue = "false")
@Transactional(readOnly = true)
public class JpaCatalogService implements CatalogService {

    private final CatalogItemRepository items;
    private final CatalogBrandRepository brands;
    private final CatalogTypeRepository types;

    public JpaCatalogService(CatalogItemRepository items, CatalogBrandRepository brands, CatalogTypeRepository types) {
        this.items = items;
        this.brands = brands;
        this.types = types;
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
    public PaginatedItems<CatalogItem> getCatalogItemsPaginated(int pageSize, int pageIndex) {
        int size = Math.max(pageSize, 1);
        int index = Math.max(pageIndex, 0);
        Page<CatalogItem> page = items.findAll(PageRequest.of(index, size, Sort.by("name")));
        return PaginatedItems.of(index, size, page.getTotalElements(), page.getContent());
    }

    @Override
    @Transactional
    public void createCatalogItem(CatalogItem catalogItem) {
        catalogItem.setId(null);
        items.save(catalogItem);
    }

    @Override
    @Transactional
    public void updateCatalogItem(CatalogItem catalogItem) {
        items.save(catalogItem);
    }

    @Override
    @Transactional
    public void removeCatalogItem(CatalogItem catalogItem) {
        items.deleteById(catalogItem.getId());
    }

    @Override
    @Transactional
    public boolean removeCatalogBrand(int id) {
        if (!brands.existsById(id)) {
            return false;
        }
        brands.deleteById(id);
        return true;
    }
}
