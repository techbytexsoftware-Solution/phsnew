package com.phs.dto;

import com.phs.model.enums.OrderStatus;
import com.phs.model.enums.SettlementStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistory {
    private String orderId;
    private String productName;
    private BigDecimal price;
    private OrderStatus orderStatus;
    private SettlementStatus settlementStatus;
    private String customerName;
    private LocalDate dateOfPurchase;
}
