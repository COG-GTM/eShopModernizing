package com.eshop.catalog.domain.repository;

import com.eshop.catalog.domain.model.CatalogBrand;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CatalogBrandRepository extends JpaRepository<CatalogBrand, Integer> {
}
