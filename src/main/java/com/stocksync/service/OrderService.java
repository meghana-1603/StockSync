
package com.stocksync.service;

import com.stocksync.entity.CustomerOrder;
import com.stocksync.repository.CustomerOrderRepository;
import com.stocksync.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final ProductRepository productRepository;
    private final CustomerOrderRepository orderRepository;

    public OrderService(ProductRepository productRepository,
                        CustomerOrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public CustomerOrder processOrder(String orderReference,
                                      String sku,
                                      int requestedQuantity) {

        if (orderReference == null || orderReference.isBlank()) {
            throw new IllegalArgumentException("Order reference is required");
        }

        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }

        if (requestedQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        if (orderRepository.existsByOrderReference(orderReference)) {
            throw new IllegalArgumentException("Duplicate order reference");
        }

        int updatedRows = productRepository.deductStock(sku, requestedQuantity);

        if (updatedRows == 0) {
            throw new IllegalStateException(
                "Insufficient stock or product SKU not found: " + sku
            );
        }

        CustomerOrder order = new CustomerOrder(
            orderReference, sku, requestedQuantity, "CONFIRMED"
        );

        return orderRepository.save(order);
    }
}
