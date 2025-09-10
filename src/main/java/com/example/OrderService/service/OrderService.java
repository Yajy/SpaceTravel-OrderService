package com.example.OrderService.service;

import com.example.OrderService.model.OrderEntity;
import com.example.order.v1.grpc.*;

import java.util.List;
import java.util.Optional;

public interface OrderService {

    CreateOrderResponse createOrder(CreateOrderRequest request);

    MakePaymentResponse makePayment(MakePaymentRequest request);

    Optional<OrderEntity> getOrderDetails(String orderId);

    List<OrderEntity> getOrdersByPassengerId(String passengerId);

    OrderEntity cancelOrder(String orderId);
}
