package com.phs.controller;

import com.phs.dto.OrderRequest;
import com.phs.dto.OrderResponse;
import com.phs.dto.SellerOrder;
import com.phs.dto.TransactionHistory;
import com.phs.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    //http://localhost:8080/api/v1/order/getSellerOrder/{sellerId}
    @GetMapping("/getSellerOrder/{sellerId}")
    public ResponseEntity<?> getSellerOrders(@PathVariable String sellerId) {
        List<SellerOrder> sellerOrders = orderService.getSellerOrder(sellerId);
        if (sellerOrders.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok().body(sellerOrders);
    }

    //http://localhost:8080/api/v1/order/getSellerTransaction/{sellerId}
    @GetMapping("/getSellerTransaction/{sellerId}")
    public ResponseEntity<?> getSellerTransaction(@PathVariable String sellerId) {
        List<TransactionHistory> transactionHistories = orderService.getTransactionHistory(sellerId);
        if (transactionHistories.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok().body(transactionHistories);
    }

    //http://localhost:8080/api/v1/order/placeOrder
    @PostMapping("/placeOrder")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest) {
        OrderResponse orderResponse = orderService.placeOrder(orderRequest);
        return new ResponseEntity<>(orderResponse, HttpStatus.CREATED);
    }
}
