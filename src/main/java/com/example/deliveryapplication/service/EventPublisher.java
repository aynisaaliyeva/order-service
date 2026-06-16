package com.example.deliveryapplication.service;

import com.example.deliveryapplication.config.RabbitMQConfig;
import com.example.deliveryapplication.event.OrderAssignedEvent;
import com.example.deliveryapplication.event.OrderCreatedEvent;
import com.example.deliveryapplication.event.OrderDeliveredEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishOrderCreated(Long orderId, Long courierId, BigDecimal amount) {
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, courierId, amount);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_CREATED_KEY,
                event
        );
    }

    public void publishOrderAssigned(Long orderId, Long courierId) {
        OrderAssignedEvent event = new OrderAssignedEvent(orderId, courierId);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_ASSIGNED_KEY,
                event
        );
    }

    public void publishOrderDelivered(Long orderId, Long courierId) {
        OrderDeliveredEvent event = new OrderDeliveredEvent(orderId, courierId);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_DELIVERED_KEY,
                event
        );
    }
}