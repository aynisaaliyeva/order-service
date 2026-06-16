package com.example.deliveryapplication.client;

import lombok.Data;

@Data
public class CourierResponse {
    private Long id;
    private String name;
    private String phone;
    private String status;
}