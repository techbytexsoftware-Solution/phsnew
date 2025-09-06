package com.phs.dto;

import com.phs.model.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    private String customerId;
    private long deliveryAddressId;
    private String paymentMethod;
    private List<OrderItem> items;
}