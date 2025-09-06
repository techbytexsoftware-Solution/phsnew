package com.phs.model;

import com.phs.model.enums.OrderStatus;
import com.phs.model.enums.SettlementStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderNumber;
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Enumerated(EnumType.STRING)
    private SettlementStatus settlementStatus;
    private LocalTime timeOfPurchase;
    private LocalDate dateOfPurchase;
    private String paymentMethod;
    private String customerId;
    private boolean isBySelfDelivery;

    @OneToOne
    private Address deliveryAddress;

    @ElementCollection
    @CollectionTable(
            name = "order_items",
            joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderItem> items;
}
