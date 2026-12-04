package com.eshop.catalog.api.service;

import com.eshop.catalog.domain.model.CatalogBrand;
import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.domain.model.CatalogType;

import java.util.List;
import java.util.Optional;

/** Port of eShopCoreAPI ICatalogService. */
public interface CatalogApiService {

    PaginatedItems<CatalogItem> getCatalogItemsPaginated(int pageSize, int pageIndex);

    Optional<CatalogItem> findCatalogItem(int id);

    List<CatalogBrand> getCatalogBrands();

    List<CatalogType> getCatalogTypes();

    CatalogItem createCatalogItem(CatalogItem item);

    void updateCatalogItem(CatalogItem item);

    void removeCatalogItem(CatalogItem item);
}
