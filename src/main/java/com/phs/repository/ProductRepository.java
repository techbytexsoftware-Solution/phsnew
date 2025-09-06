package com.phs.repository;

import com.phs.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findBySellerMobile(String mobile);

    boolean existsBySlug(String slug);

    Optional<Product> findBySlug(String slug);
}
