
package com.stocksync.repository;

import com.stocksync.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    @Modifying
    @Query("""
        UPDATE Product p
        SET p.quantity = p.quantity - :requested,
            p.availableQuantity = p.availableQuantity - :requested
        WHERE p.sku = :sku
          AND p.availableQuantity >= :requested
        """)
    int deductStock(
        @Param("sku") String sku,
        @Param("requested") int requested
    );
}
