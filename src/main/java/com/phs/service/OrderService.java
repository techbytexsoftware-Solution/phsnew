package com.phs.service;


import com.phs.dto.OrderRequest;
import com.phs.dto.OrderResponse;
import com.phs.dto.SellerOrder;
import com.phs.dto.TransactionHistory;

import java.util.List;

public interface OrderService {
    List<SellerOrder> getSellerOrder(String sellerId);

    List<TransactionHistory> getTransactionHistory(String sellerId);

    OrderResponse placeOrder(OrderRequest orderRequest);
}