package com.eshop.catalog.web.service;

import com.eshop.catalog.domain.model.CatalogBrand;
import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.domain.model.CatalogType;
import com.eshop.catalog.web.model.PaginatedItems;

import java.util.List;
import java.util.Optional;

/** Port of ICatalogService. */
public interface CatalogService {

    Optional<CatalogItem> findCatalogItem(int id);

    List<CatalogBrand> getCatalogBrands();

    List<CatalogType> getCatalogTypes();

    PaginatedItems<CatalogItem> getCatalogItemsPaginated(int pageSize, int pageIndex);

    void createCatalogItem(CatalogItem catalogItem);

    void updateCatalogItem(CatalogItem catalogItem);

    void removeCatalogItem(CatalogItem catalogItem);

    default boolean removeCatalogBrand(int id) {
        return false;
    }
}
