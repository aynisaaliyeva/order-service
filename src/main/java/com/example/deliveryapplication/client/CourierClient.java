package com.example.deliveryapplication.client;

import com.example.deliveryapplication.dto.OrderResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "courier-service", url = "http://localhost:8082")
public interface CourierClient {

    @GetMapping("/api/couriers/available")
    CourierResponse getAvailableCourier();
}