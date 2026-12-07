
package com.stocksync;

import com.stocksync.entity.Product;
import com.stocksync.repository.CustomerOrderRepository;
import com.stocksync.repository.ProductRepository;
import com.stocksync.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class InventoryConcurrencyTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerOrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @Test
    void onlyOneOrderCanPurchaseTheLastUnit() throws Exception {

        String sku = "TEST-RACE-001";
        String order1 = "JUNIT-RACE-001";
        String order2 = "JUNIT-RACE-002";

        orderRepository.findByOrderReference(order1)
                .ifPresent(orderRepository::delete);
        orderRepository.findByOrderReference(order2)
                .ifPresent(orderRepository::delete);
        productRepository.findBySku(sku)
                .ifPresent(productRepository::delete);

        productRepository.save(new Product(sku, "Concurrency Test Product", 1));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            Callable<Boolean> task1 = () -> placeOrder(
                    order1, sku, ready, start
            );

            Callable<Boolean> task2 = () -> placeOrder(
                    order2, sku, ready, start
            );

            Future<Boolean> result1 = executor.submit(task1);
            Future<Boolean> result2 = executor.submit(task2);

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();

            boolean success1 = result1.get(10, TimeUnit.SECONDS);
            boolean success2 = result2.get(10, TimeUnit.SECONDS);

            assertNotEquals(success1, success2,
                    "Exactly one order must succeed");

            Product finalProduct = productRepository.findBySku(sku)
                    .orElseThrow();

            assertEquals(0, finalProduct.getAvailableQuantity());
            assertEquals(0, finalProduct.getQuantity());

        } finally {
            executor.shutdownNow();
            orderRepository.findByOrderReference(order1)
                    .ifPresent(orderRepository::delete);
            orderRepository.findByOrderReference(order2)
                    .ifPresent(orderRepository::delete);
            productRepository.findBySku(sku)
                    .ifPresent(productRepository::delete);
        }
    }

    private boolean placeOrder(
            String reference,
            String sku,
            CountDownLatch ready,
            CountDownLatch start) throws InterruptedException {

        ready.countDown();
        start.await();

        try {
            orderService.processOrder(reference, sku, 1);
            return true;
        } catch (IllegalStateException ex) {
            return false;
        }
    }
}
