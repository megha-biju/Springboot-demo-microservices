package com.demo.microservices.order.service;

import java.util.UUID;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.demo.microservices.order.client.InventoryClient;
import com.demo.microservices.order.dto.OrderRequest;
import com.demo.microservices.order.event.OrderPlacedEvent;
import com.demo.microservices.order.model.Order;
import com.demo.microservices.order.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final KafkaTemplate<String,OrderPlacedEvent> kafkaTemplate;

    public void placeOrder(OrderRequest orderRequest) {
        boolean isInStock = inventoryClient.isInStock(orderRequest.skuCode(), orderRequest.quantity());
        if(isInStock) {
             Order order = Order.builder()
                        .orderNumber(UUID.randomUUID().toString())
                        .skuCode(orderRequest.skuCode())
                        .price(orderRequest.price())
                        .quantity(orderRequest.quantity())
                        .build();
         orderRepository.save(order);
         OrderPlacedEvent orderPlacedEvent = new OrderPlacedEvent(order.getOrderNumber(), orderRequest.userDetails().email());
         log.info("Sending OrderPlacedEvent to Kafka for order number: {}", order.getOrderNumber());
         kafkaTemplate.send("orders-placed", orderPlacedEvent);
         log.info("OrderPlacedEvent sent to Kafka for order number: {}", order.getOrderNumber());
        } else {
            throw new RuntimeException("Product is not in stock, please try again later.");
        }
      

    }

}
