package com.example.deliveryapplication.dto;

import lombok.Data;

@Data
public class OrderRequestDto {
    private String  pickupAddress;
    private String deliveryAddress;

}
