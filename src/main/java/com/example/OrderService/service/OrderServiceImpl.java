package com.example.OrderService.service;

import com.example.OrderService.client.FlightServiceClient;
import com.example.OrderService.mapper.OrderMapper;
import com.example.OrderService.model.OrderEntity;
import com.example.OrderService.repository.OrderRepository;
import com.example.flight.v1.grpc.GetFlightDetailsRequest;
import com.example.flight.v1.grpc.GetFlightDetailsResponse;
import com.example.flight.v1.grpc.UpdatePaymentStatusRequest;
import com.example.flight.v1.grpc.UpdatePaymentStatusResponse;
import com.example.order.v1.grpc.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final FlightServiceClient flightServiceClient;

    public OrderServiceImpl(OrderRepository orderRepository, FlightServiceClient flightServiceClient) {
        this.orderRepository = orderRepository;
        this.flightServiceClient = flightServiceClient;
    }

    @Override
    @Transactional
    public CreateOrderResponse createOrder(CreateOrderRequest request) {
        logger.info("Creating order for flight: {} and passenger: {}", request.getFlightId(), request.getPassengerId());

        try {
            //doing locking here!
            logger.info("Fetching flight details for flight ID: {}", request.getFlightId());
            GetFlightDetailsResponse flightDetails = flightServiceClient.getFlightDetails(request.getScheduleId());

            if (flightDetails.getFlight().getFlightId() != null) {
                logger.info("Successfully retrieved flight details for flight: {}", flightDetails.getFlight().getFlightName());

                OrderEntity order = OrderMapper.fromCreateOrderRequest(request, flightDetails);
                order.setCreateTime(LocalDateTime.now());
                order.setUpdateTime(LocalDateTime.now());

                OrderEntity savedOrder = orderRepository.save(order);
                logger.info("Order created successfully with ID: {}", savedOrder.getId());
                return OrderMapper.toCreateOrderResponse(savedOrder);
            } else {
                logger.warn("Flight details not found for flight ID: {}", request.getFlightId());
                return OrderMapper.createOrderErrorResponse("Flight not found");
            }

        } catch (Exception e) {
            logger.error("Error creating order for flight: {} and passenger: {}",
                request.getFlightId(), request.getPassengerId(), e);
            return OrderMapper.createOrderErrorResponse("Order creation failed: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public MakePaymentResponse makePayment(MakePaymentRequest request) {
        logger.info("Processing payment for Order_Id: {} and passenger: {}", request.getOrderId(), request.getPassengerId());

        try {
            Optional<OrderEntity> existingOrder = Optional.empty();
            if (!request.getOrderId().isEmpty()) {
                existingOrder = orderRepository.findById(request.getOrderId());
            } else {
                return OrderMapper.makePaymentErrorResponse("Order_Id cannot be empty");
            }

            OrderEntity order;

            if (existingOrder.isPresent()) {
                order = existingOrder.get();
                logger.info("Order is present");
                logger.info("payment method received: '{}'", request.getPaymentMethod());
                logger.info("payment method length: {}", request.getPaymentMethod().length());
                logger.info("payment method equals PAID: {}", "PAID".equalsIgnoreCase(request.getPaymentMethod()));

                if ("PAID".equalsIgnoreCase(request.getPaymentMethod().trim()) ||
                    "COMPLETED".equalsIgnoreCase(request.getPaymentMethod().trim()) ||
                    "SUCCESS".equalsIgnoreCase(request.getPaymentMethod().trim())) {

                    order.setPaymentMethod(request.getPaymentMethod());
                    order.setUpdateTime(LocalDateTime.now());
                    order.setPaymentStatus("COMPLETED");
                    order.setOrderStatus("CONFIRMED");
                    order.setAdditionalInfo("Payment completed successfully");
                    OrderEntity savedOrder = orderRepository.save(order);
                    logger.info("Payment successful for order: {}", savedOrder.getId());

                    UpdatePaymentStatusResponse paymentResponseForFlight = flightServiceClient.updatePaymentStatus(
                            savedOrder.getId(), savedOrder.getPaymentStatus()
                    );

                    if(!paymentResponseForFlight.getSuccess()) {
                        logger.error("Failed to update payment status in FlightService for order: {}. Message: {}",
                                savedOrder.getId(), paymentResponseForFlight.getMessage());
                        return OrderMapper.toMakePaymentResponse(savedOrder);
                    } else {
                        logger.info("Payment status updated in FlightService for order: {}", savedOrder.getId());
                        return MakePaymentResponse.newBuilder()
                                .setOrderId(savedOrder.getOrderStatus())
                                .setSuccess(false)
                                .setMessage(paymentResponseForFlight.getMessage())
                                .build();
                    }

                } else {
                    logger.warn("Payment method '{}' does not match expected values", request.getPaymentMethod());
                    order.setPaymentStatus("FAILED");
                    order.setOrderStatus("CANCELLED");
                    order.setAdditionalInfo("Payment failed");
                    OrderEntity savedOrder = orderRepository.save(order);
                    logger.info("Payment failed for order: {}", savedOrder.getId());
                    return OrderMapper.makePaymentErrorResponse("Payment processing failed");
                }
            } else {
                return OrderMapper.makePaymentErrorResponse("Order Does not Exists");
            }
        } catch(Exception e) {
            logger.error("Error processing payment for flight: {} and passenger: {}",
                    request.getFlightId(), request.getPassengerId(), e);
            return OrderMapper.makePaymentErrorResponse("Payment processing failed: " + e.getMessage());
        }
    }

    @Override
    public Optional<OrderEntity> getOrderDetails(String orderId) {
        logger.info("Fetching order details for ID: {}", orderId);
        return orderRepository.findById(orderId);
    }

    @Override
    public List<OrderEntity> getOrdersByPassengerId(String passengerId) {
        logger.info("Fetching orders for passenger: {}", passengerId);
        return orderRepository.findByPassengerId(passengerId);
    }


    @Override
    @Transactional
    public OrderEntity cancelOrder(String orderId) {
        logger.info("Cancelling order: {}", orderId);

        if (!orderRepository.existsById(orderId)) {
            throw new EntityNotFoundException("Order not found with id: " + orderId);
        }

        OrderEntity order = orderRepository.findById(orderId).get();
        order.setPaymentStatus("CANCELLED");
        order.setOrderStatus("CANCELLED");
        order.setUpdateTime(LocalDateTime.now());

        OrderEntity savedOrder = orderRepository.save(order);
        logger.info("Order cancelled successfully: {}", orderId);

        return savedOrder;
    }
}
