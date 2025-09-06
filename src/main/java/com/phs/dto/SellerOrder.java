package com.phs.dto;

import com.phs.model.Address;
import com.phs.model.enums.OrderStatus;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class SellerOrder {
    private String orderId;
    private OrderStatus orderStatus;
    private String buyerName;
    private LocalDate dateOfPurchase;
    private LocalTime timeOfPurchase;
    private BigDecimal totalPrice;
    private Address deliveryAddress;
    private List<OrderItemDto> orderItemList;
    private boolean isBySelfDelivery;
}
