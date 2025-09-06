package com.phs.model;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class OrderItem {
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal price;
    private String sellerId;
}