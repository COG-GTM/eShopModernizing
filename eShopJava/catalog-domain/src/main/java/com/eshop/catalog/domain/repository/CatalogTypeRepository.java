package com.eshop.catalog.domain.repository;

import com.eshop.catalog.domain.model.CatalogType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CatalogTypeRepository extends JpaRepository<CatalogType, Integer> {
}
