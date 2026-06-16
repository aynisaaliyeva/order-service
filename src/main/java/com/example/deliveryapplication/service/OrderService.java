package com.example.deliveryapplication.service;

import com.example.deliveryapplication.client.CourierClient;
import com.example.deliveryapplication.client.CourierResponse;
import com.example.deliveryapplication.dto.OrderRequestDto;
import com.example.deliveryapplication.dto.OrderResponseDto;
import com.example.deliveryapplication.entity.Order;
import com.example.deliveryapplication.enums.OrderStatus;
import com.example.deliveryapplication.exception.OrderNotFoundException;
import com.example.deliveryapplication.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    private final CourierClient courierClient;

    public OrderResponseDto createOrder(OrderRequestDto request) {
        CourierResponse courier = courierClient.getAvailableCourier();

        Order order = Order.builder()
                .pickupAddress(request.getPickupAddress())
                .deliveryAddress(request.getDeliveryAddress())
                .status(OrderStatus.ASSIGNED)
                .courierId(courier.getId())
                .deliveryPrice(calculatePrice())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Order saved = orderRepository.save(order);

        eventPublisher.publishOrderCreated(saved.getId(), courier.getId(), saved.getDeliveryPrice());
        eventPublisher.publishOrderAssigned(saved.getId(), courier.getId());

        return mapToResponse(saved);
    }

    public OrderResponseDto getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return mapToResponse(order);
    }

    public OrderResponseDto updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        Order saved = orderRepository.save(order);

        if (newStatus == OrderStatus.DELIVERED) {
            eventPublisher.publishOrderDelivered(saved.getId(), saved.getCourierId());
        }

        return mapToResponse(saved);
    }

    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
        if (current == OrderStatus.DELIVERED) {
            throw new RuntimeException("Order already delivered!");
        }
        if (next == OrderStatus.DELIVERED && current != OrderStatus.PICKED_UP) {
            throw new RuntimeException("Order must be PICKED_UP before DELIVERED!");
        }
    }

    private BigDecimal calculatePrice() {
        return BigDecimal.valueOf(8.0);
    }

    private OrderResponseDto mapToResponse(Order order) {
        return OrderResponseDto.builder()
                .id(order.getId())
                .pickupAddress(order.getPickupAddress())
                .deliveryAddress(order.getDeliveryAddress())
                .courierId(order.getCourierId())
                .deliveryPrice(order.getDeliveryPrice())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
}