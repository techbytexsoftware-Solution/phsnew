package com.phs.dto;

import com.phs.model.enums.OrderStatus;
import com.phs.model.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
    private PaymentStatus orderStatus;
    private Map<String, Object> orderData;
    private String message;
}
