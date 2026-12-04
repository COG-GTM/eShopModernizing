package com.eshop.catalog.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "CatalogBrand")
public class CatalogBrand {

    @Id
    @Column(name = "Id", nullable = false)
    private Integer id;

    @Column(name = "Brand", nullable = false, length = 100)
    private String brand = "";

    public CatalogBrand() {
    }

    public CatalogBrand(Integer id, String brand) {
        this.id = id;
        this.brand = brand;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }
}
