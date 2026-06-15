package ru.itis.parnasit.parnas_orderservice.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.itis.parnasit.parnas_orderservice.dto.*;
import ru.itis.parnasit.parnas_orderservice.service.OrderService;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrdersRestController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        log.info("created order, response: {}", response);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(@Valid @RequestBody FilterAndSortRequest request)
    {
        List<OrderResponse> response = orderService.getFilteredAndSortedOrders(request);
        log.info("get filtered and sorted response: {}", response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable("id") UUID uuid) {
        OrderResponse response = orderService.getOrder(uuid);
        log.info("get response: {}", response);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable("id") UUID uuid,
            @Valid @RequestBody UpdateOrderStatusRequest request)
    {
        OrderResponse response = orderService.updateOrderStatus(uuid, request.status());
        log.info("updated order to status {}, response: {}", response.status(), response);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
