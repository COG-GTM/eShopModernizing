package com.eshop.catalog.domain.repository;

import com.eshop.catalog.domain.model.CatalogItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CatalogItemRepository extends JpaRepository<CatalogItem, Integer> {

    @Override
    @EntityGraph(attributePaths = {"catalogBrand", "catalogType"})
    Page<CatalogItem> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"catalogBrand", "catalogType"})
    Optional<CatalogItem> findWithBrandAndTypeById(Integer id);
}
