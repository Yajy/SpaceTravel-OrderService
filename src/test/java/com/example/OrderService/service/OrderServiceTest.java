package com.example.OrderService.service;

import com.example.OrderService.model.OrderEntity;
import com.example.OrderService.repository.OrderRepository;
import com.example.order.v1.grpc.MakePaymentRequest;
import com.example.order.v1.grpc.MakePaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private OrderEntity testOrder;
    private MakePaymentRequest testRequest;

    @BeforeEach
    void setUp() {
        testOrder = OrderEntity.builder()
                .orderId(UUID.randomUUID().toString())
                .passengerId("passenger123")
                .flightId("flight456")
                .seatType("ECONOMY_CLASS")
                .flightName("AI101")
                .sourceName("Delhi")
                .destinationName("Mumbai")
                .price(299.99)
                .departureDate("2024-01-15")
                .arrivalDate("2024-01-15")
                .departureTime("10:00")
                .arrivalTime("12:30")
                .paymentMethod("CREDIT_CARD")
                .paymentStatus("COMPLETED")
                .seatNo(45)
                .status(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testRequest = MakePaymentRequest.newBuilder()
                .setPassengerId("passenger123")
                .setFlightId("flight456")
                .setSeatType("ECONOMY_CLASS")
                .setFlightName("AI101")
                .setSourceName("Delhi")
                .setDestinationName("Mumbai")
                .setAmount(299.99)
                .setDepartureDate("2024-01-15")
                .setArrivalDate("2024-01-15")
                .setDepartureTime("10:00")
                .setArrivalTime("12:30")
                .setPaymentMethod("CREDIT_CARD")
                .build();
    }

    @Test
    void testProcessPayment_Success() {
        // Given
        when(orderRepository.findByFlightIdAndPaymentStatus("flight456", "COMPLETED"))
                .thenReturn(List.of());
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(testOrder);

        // When
        MakePaymentResponse response = orderService.processPayment(testRequest);

        // Then
        assertTrue(response.getSuccess());
        assertEquals("COMPLETED", response.getPaymentStatus());
        verify(orderRepository).save(any(OrderEntity.class));
    }

    @Test
    void testGetOrderDetails() {
        // Given
        String orderId = testOrder.getOrderId();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testOrder));

        // When
        Optional<OrderEntity> result = orderService.getOrderDetails(orderId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testOrder.getOrderId(), result.get().getOrderId());
    }

    @Test
    void testGetOrdersByPassengerId() {
        // Given
        when(orderRepository.findByPassengerId("passenger123"))
                .thenReturn(Arrays.asList(testOrder));

        // When
        List<OrderEntity> result = orderService.getOrdersByPassengerId("passenger123");

        // Then
        assertEquals(1, result.size());
        assertEquals(testOrder.getPassengerId(), result.get(0).getPassengerId());
    }

    @Test
    void testCancelOrder() {
        // Given
        String orderId = testOrder.getOrderId();
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(testOrder);

        // When
        OrderEntity result = orderService.cancelOrder(orderId);

        // Then
        assertEquals("CANCELLED", result.getPaymentStatus());
        assertEquals(0, result.getStatus());
        verify(orderRepository).save(any(OrderEntity.class));
    }
}
