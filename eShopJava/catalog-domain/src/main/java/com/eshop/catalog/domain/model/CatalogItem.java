package com.eshop.catalog.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Maps the existing {@code dbo.Catalog} table shared with the .NET applications.
 * Ids come from the {@code catalog_hilo} SQL Server sequence (INCREMENT BY 10) using Hibernate's
 * pooled-lo optimizer, which hands out the same blocks as the .NET CatalogItemHiLoGenerator.
 */
@Entity
@JsonIgnoreProperties(value = {"hibernateLazyInitializer", "handler"}, ignoreUnknown = true)
@Table(name = "Catalog")
public class CatalogItem {

    public static final String DEFAULT_PICTURE_NAME = "dummy.png";
    public static final String HILO_SEQUENCE = "catalog_hilo";
    public static final int HILO_INCREMENT = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = HILO_SEQUENCE)
    @SequenceGenerator(name = HILO_SEQUENCE, sequenceName = HILO_SEQUENCE, allocationSize = HILO_INCREMENT)
    @Column(name = "Id", nullable = false)
    private Integer id;

    @NotBlank(message = "The Name field is required.")
    @Size(max = 50, message = "The field Name must be a string with a maximum length of 50.")
    @Column(name = "Name", nullable = false, length = 50)
    private String name = "";

    @Column(name = "Description")
    private String description;

    @DecimalMin(value = "0", message = "The field Price must be between 0 and 1000000.")
    @DecimalMax(value = "1000000", message = "The field Price must be between 0 and 1000000.")
    @Digits(integer = 7, fraction = 2, message = "The field Price must be a positive number with maximum two decimals.")
    @Column(name = "Price", nullable = false, precision = 18, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "PictureFileName", nullable = false)
    private String pictureFileName = DEFAULT_PICTURE_NAME;

    @Transient
    private String pictureUri;

    @Transient
    private String tempImageName;

    @Column(name = "CatalogTypeId", nullable = false)
    private Integer catalogTypeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CatalogTypeId", insertable = false, updatable = false)
    private CatalogType catalogType;

    @Column(name = "CatalogBrandId", nullable = false)
    private Integer catalogBrandId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CatalogBrandId", insertable = false, updatable = false)
    private CatalogBrand catalogBrand;

    @Min(value = 0, message = "The field Stock must be between 0 and 10 million.")
    @Max(value = 10_000_000, message = "The field Stock must be between 0 and 10 million.")
    @Column(name = "AvailableStock", nullable = false)
    private int availableStock;

    @Min(value = 0, message = "The field Restock must be between 0 and 10 million.")
    @Max(value = 10_000_000, message = "The field Restock must be between 0 and 10 million.")
    @Column(name = "RestockThreshold", nullable = false)
    private int restockThreshold;

    @Min(value = 0, message = "The field Max stock must be between 0 and 10 million.")
    @Max(value = 10_000_000, message = "The field Max stock must be between 0 and 10 million.")
    @Column(name = "MaxStockThreshold", nullable = false)
    private int maxStockThreshold;

    @Column(name = "OnReorder", nullable = false)
    private boolean onReorder;

    public CatalogItem() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getPictureFileName() { return pictureFileName; }
    public void setPictureFileName(String pictureFileName) { this.pictureFileName = pictureFileName; }
    public String getPictureUri() { return pictureUri; }
    public void setPictureUri(String pictureUri) { this.pictureUri = pictureUri; }
    public String getTempImageName() { return tempImageName; }
    public void setTempImageName(String tempImageName) { this.tempImageName = tempImageName; }
    public Integer getCatalogTypeId() { return catalogTypeId; }
    public void setCatalogTypeId(Integer catalogTypeId) { this.catalogTypeId = catalogTypeId; }
    public CatalogType getCatalogType() { return catalogType; }
    public void setCatalogType(CatalogType catalogType) { this.catalogType = catalogType; }
    public Integer getCatalogBrandId() { return catalogBrandId; }
    public void setCatalogBrandId(Integer catalogBrandId) { this.catalogBrandId = catalogBrandId; }
    public CatalogBrand getCatalogBrand() { return catalogBrand; }
    public void setCatalogBrand(CatalogBrand catalogBrand) { this.catalogBrand = catalogBrand; }
    public int getAvailableStock() { return availableStock; }
    public void setAvailableStock(int availableStock) { this.availableStock = availableStock; }
    public int getRestockThreshold() { return restockThreshold; }
    public void setRestockThreshold(int restockThreshold) { this.restockThreshold = restockThreshold; }
    public int getMaxStockThreshold() { return maxStockThreshold; }
    public void setMaxStockThreshold(int maxStockThreshold) { this.maxStockThreshold = maxStockThreshold; }
    public boolean isOnReorder() { return onReorder; }
    public void setOnReorder(boolean onReorder) { this.onReorder = onReorder; }
}
