package com.example.deliveryapplication.dto;

import com.example.deliveryapplication.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder

public class OrderResponseDto {
    private Long id;
    private String pickupAddress;
    private String deliveryAddress;
    private Long courierId;
    private BigDecimal deliveryPrice;
    private OrderStatus status;
    private LocalDateTime createdAt;


}
