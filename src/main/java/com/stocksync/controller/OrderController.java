
package com.stocksync.controller;

import com.stocksync.entity.CustomerOrder;
import com.stocksync.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    public record OrderRequest(
        @NotBlank String orderReference,
        @NotBlank String sku,
        @Positive int quantity
    ) {}

    @PostMapping
    public ResponseEntity<CustomerOrder> createOrder(
            @Valid @RequestBody OrderRequest request) {

        CustomerOrder order = orderService.processOrder(
            request.orderReference(),
            request.sku(),
            request.quantity()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
}

@RestControllerAdvice
class OrderExceptionHandler {

    record ErrorResponse(String error) {}

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex) {
        return ResponseEntity.badRequest()
            .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleConflict(Exception ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(new ErrorResponse(ex.getMessage()));
    }
}
