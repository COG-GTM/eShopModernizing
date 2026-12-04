package com.eshop.catalog.api.service;

import com.eshop.catalog.domain.model.CatalogBrand;
import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.domain.model.CatalogType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/** Port of eShopCoreAPI CatalogServiceMock (12 in-memory items). */
@Service
@ConditionalOnProperty(name = "eshop.use-mock-data", havingValue = "true", matchIfMissing = true)
public class MockCatalogApiService implements CatalogApiService {

    private final List<CatalogBrand> brands = List.of(
            new CatalogBrand(1, "Azure"), new CatalogBrand(2, ".NET"), new CatalogBrand(3, "Visual Studio"),
            new CatalogBrand(4, "SQL Server"), new CatalogBrand(5, "Other"));

    private final List<CatalogType> types = List.of(
            new CatalogType(1, "Mug"), new CatalogType(2, "T-Shirt"), new CatalogType(3, "Sheet"),
            new CatalogType(4, "USB Memory Stick"));

    private final List<CatalogItem> items = new CopyOnWriteArrayList<>();

    public MockCatalogApiService() {
        add(1, 2, 2, ".NET Bot Black Hoodie", "19.5", "1.png");
        add(2, 1, 2, ".NET Black & White Mug", "8.50", "2.png");
        add(3, 2, 5, "Prism White T-Shirt", "12", "3.png");
        add(4, 2, 2, ".NET Foundation T-shirt", "12", "4.png");
        add(5, 3, 5, "Roslyn Red Sheet", "8.5", "5.png");
        add(6, 2, 2, ".NET Blue Hoodie", "12", "6.png");
        add(7, 2, 5, "Roslyn Red T-Shirt", "12", "7.png");
        add(8, 2, 5, "Kudu Purple Hoodie", "8.5", "8.png");
        add(9, 1, 5, "Cup<T> White Mug", "12", "9.png");
        add(10, 3, 2, ".NET Foundation Sheet", "12", "10.png");
        add(11, 3, 2, "Cup<T> Sheet", "8.5", "11.png");
        add(12, 2, 5, "Cup<T> TShirt", "12", "12.png");
    }

    private void add(int id, int typeId, int brandId, String name, String price, String picture) {
        CatalogItem item = new CatalogItem();
        item.setId(id);
        item.setCatalogTypeId(typeId);
        item.setCatalogBrandId(brandId);
        item.setName(name);
        item.setDescription(name);
        item.setPrice(new BigDecimal(price));
        item.setPictureFileName(picture);
        item.setAvailableStock(100);
        item.setMaxStockThreshold(200);
        items.add(item);
    }

    private CatalogItem withRelations(CatalogItem item) {
        item.setCatalogBrand(brands.stream().filter(b -> b.getId().equals(item.getCatalogBrandId())).findFirst().orElse(null));
        item.setCatalogType(types.stream().filter(t -> t.getId().equals(item.getCatalogTypeId())).findFirst().orElse(null));
        return item;
    }

    @Override
    public PaginatedItems<CatalogItem> getCatalogItemsPaginated(int pageSize, int pageIndex) {
        int size = Math.max(pageSize, 1);
        int index = Math.max(pageIndex, 0);
        List<CatalogItem> page = items.stream()
                .sorted(Comparator.comparing(CatalogItem::getName))
                .skip((long) size * index)
                .limit(size)
                .map(this::withRelations)
                .toList();
        return new PaginatedItems<>(index, size, items.size(), page);
    }

    @Override
    public Optional<CatalogItem> findCatalogItem(int id) {
        return items.stream().filter(i -> i.getId() == id).findFirst().map(this::withRelations);
    }

    @Override
    public List<CatalogBrand> getCatalogBrands() {
        return brands;
    }

    @Override
    public List<CatalogType> getCatalogTypes() {
        return types;
    }

    @Override
    public synchronized CatalogItem createCatalogItem(CatalogItem item) {
        item.setId(items.stream().mapToInt(CatalogItem::getId).max().orElse(0) + 1);
        items.add(item);
        return withRelations(item);
    }

    @Override
    public synchronized void updateCatalogItem(CatalogItem item) {
        items.replaceAll(existing -> existing.getId().equals(item.getId()) ? item : existing);
    }

    @Override
    public void removeCatalogItem(CatalogItem item) {
        items.removeIf(i -> i.getId().equals(item.getId()));
    }
}
