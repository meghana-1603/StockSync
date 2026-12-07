
package com.stocksync.repository;

import com.stocksync.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    Optional<CustomerOrder> findByOrderReference(String orderReference);

    boolean existsByOrderReference(String orderReference);
}
