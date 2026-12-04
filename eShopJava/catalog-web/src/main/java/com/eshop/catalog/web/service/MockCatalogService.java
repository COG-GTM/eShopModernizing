package com.eshop.catalog.web.service;

import com.eshop.catalog.domain.model.CatalogBrand;
import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.domain.model.CatalogType;
import com.eshop.catalog.web.model.PaginatedItems;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/** Port of CatalogServiceMock: in-memory data, used when AppSettings:UseMockData is true (the default). */
@Service
@ConditionalOnProperty(name = "eshop.use-mock-data", havingValue = "true", matchIfMissing = true)
public class MockCatalogService implements CatalogService {

    private final List<CatalogBrand> catalogBrands = new CopyOnWriteArrayList<>(List.of(
            new CatalogBrand(1, "Azure"),
            new CatalogBrand(2, ".NET"),
            new CatalogBrand(3, "Visual Studio"),
            new CatalogBrand(4, "SQL Server"),
            new CatalogBrand(5, "Other")));

    private final List<CatalogType> catalogTypes = List.of(
            new CatalogType(1, "Mug"),
            new CatalogType(2, "T-Shirt"),
            new CatalogType(3, "Sheet"),
            new CatalogType(4, "USB Memory Stick"));

    private final List<CatalogItem> catalogItems = new CopyOnWriteArrayList<>();

    public MockCatalogService() {
        catalogItems.add(item(1, ".NET Bot Black Hoodie", "19.5", "1.png", 2, 2));
        catalogItems.add(item(2, ".NET Black & White Mug", "8.50", "2.png", 1, 2));
        catalogItems.add(item(3, "Prism White T-Shirt", "12", "3.png", 2, 5));
        catalogItems.add(item(4, ".NET Foundation T-shirt", "12", "4.png", 2, 2));
        catalogItems.add(item(5, "Roslyn Red Sheet", "8.5", "5.png", 3, 2));
    }

    private CatalogItem item(int id, String name, String price, String picture, int typeId, int brandId) {
        CatalogItem item = new CatalogItem();
        item.setId(id);
        item.setName(name);
        item.setDescription(name);
        item.setPrice(new BigDecimal(price));
        item.setPictureFileName(picture);
        item.setCatalogTypeId(typeId);
        item.setCatalogBrandId(brandId);
        item.setAvailableStock(100);
        return item;
    }

    private CatalogItem withRelations(CatalogItem item) {
        item.setCatalogBrand(catalogBrands.stream().filter(b -> b.getId().equals(item.getCatalogBrandId())).findFirst().orElse(null));
        item.setCatalogType(catalogTypes.stream().filter(t -> t.getId().equals(item.getCatalogTypeId())).findFirst().orElse(null));
        return item;
    }

    @Override
    public Optional<CatalogItem> findCatalogItem(int id) {
        return catalogItems.stream().filter(i -> i.getId() == id).findFirst().map(this::withRelations);
    }

    @Override
    public List<CatalogBrand> getCatalogBrands() {
        return List.copyOf(catalogBrands);
    }

    @Override
    public List<CatalogType> getCatalogTypes() {
        return catalogTypes;
    }

    @Override
    public PaginatedItems<CatalogItem> getCatalogItemsPaginated(int pageSize, int pageIndex) {
        int size = Math.max(pageSize, 1);
        int index = Math.max(pageIndex, 0);
        List<CatalogItem> page = catalogItems.stream()
                .sorted(Comparator.comparing(CatalogItem::getName))
                .skip((long) size * index)
                .limit(size)
                .map(this::withRelations)
                .toList();
        return PaginatedItems.of(index, size, catalogItems.size(), new ArrayList<>(page));
    }

    @Override
    public synchronized void createCatalogItem(CatalogItem catalogItem) {
        int maxId = catalogItems.stream().mapToInt(CatalogItem::getId).max().orElse(0);
        catalogItem.setId(maxId + 1);
        catalogItems.add(catalogItem);
    }

    @Override
    public synchronized void updateCatalogItem(CatalogItem catalogItem) {
        for (int i = 0; i < catalogItems.size(); i++) {
            if (catalogItems.get(i).getId().equals(catalogItem.getId())) {
                catalogItems.set(i, catalogItem);
                return;
            }
        }
    }

    @Override
    public void removeCatalogItem(CatalogItem catalogItem) {
        catalogItems.removeIf(i -> i.getId().equals(catalogItem.getId()));
    }

    @Override
    public boolean removeCatalogBrand(int id) {
        return catalogBrands.removeIf(b -> b.getId() == id);
    }
}
