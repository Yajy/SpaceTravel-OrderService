package com.example.OrderService.mapper;

import com.example.OrderService.model.OrderEntity;
import com.example.order.v1.grpc.*;
import com.google.protobuf.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class OrderMapper {

    private static Timestamp toTimestamp(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        Instant instant = dateTime.toInstant(ZoneOffset.UTC);
        return Timestamp.newBuilder()
                .setSeconds(instant.getEpochSecond())
                .setNanos(instant.getNano())
                .build();
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        if (timestamp == null) return null;
        return LocalDateTime.ofInstant(
                Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos()),
                ZoneOffset.UTC);
    }

    public static OrderEntity fromCreateOrderRequest(CreateOrderRequest request) {
        if (request == null) return null;

        return OrderEntity.builder()
                .flightId(request.getFlightId())
                .scheduleId(request.getScheduleId())
                .passengerId(request.getPassengerId())
                .numberOfSeats(request.getNumberOfSeats())
                .totalAmount(request.getTotalAmount())
                .price(request.getTotalAmount())
                .paymentMethod(request.getPaymentMethod())
                .seatType(request.getSeatType())
                .flightName(request.getFlightName())
                .sourceName(request.getSourceName())
                .destinationName(request.getDestinationName())
                .departureDate(request.getDepartureDate())
                .arrivalDate(request.getArrivalDate())
                .departureTime(request.getDepartureTime())
                .arrivalTime(request.getArrivalTime())
                .orderStatus("CREATED")
                .paymentStatus("PENDING")
                .seatLocked(false)
                .build();
    }

    public static CreateOrderResponse toCreateOrderResponse(OrderEntity entity) {
        if (entity == null) return null;

        CreateOrderResponse.Builder builder = CreateOrderResponse.newBuilder()
                .setOrderId(entity.getId() != null ? entity.getId() : "")
                .setFlightId(entity.getFlightId())
                .setScheduleId(entity.getScheduleId() != null ? entity.getScheduleId() : "")
                .setPassengerId(entity.getPassengerId())
                .setNumberOfSeats(entity.getNumberOfSeats())
                .setTotalAmount(entity.getTotalAmount())
                .setPaymentMethod(entity.getPaymentMethod() != null ? entity.getPaymentMethod() : "")
                .setOrderStatus(entity.getOrderStatus() != null ? entity.getOrderStatus() : "")
                .setPaymentStatus(entity.getPaymentStatus() != null ? entity.getPaymentStatus() : "")
                .setReservationId(entity.getReservationId() != null ? entity.getReservationId() : "")
                .setSuccess(true)
                .setMessage("Order created successfully");

        Timestamp createTime = toTimestamp(entity.getCreateTime());
        if (createTime != null) builder.setCreatedAt(createTime);

        return builder.build();
    }

    public static OrderEntity fromProceedOrderRequest(ProceedOrderRequest request) {
        if (request == null) return null;

        return OrderEntity.builder()
                .flightId(request.getFlightId())
                .scheduleId(request.getScheduleId())
                .passengerId(request.getPassengerId())
                .numberOfSeats(request.getNumberOfSeats())
                .totalAmount(request.getTotalAmount())
                .price(request.getTotalAmount())
                .paymentMethod(request.getPaymentMethod())
                .seatType(request.getSeatType())
                .flightName(request.getFlightName())
                .sourceName(request.getSourceName())
                .destinationName(request.getDestinationName())
                .departureDate(request.getDepartureDate())
                .arrivalDate(request.getArrivalDate())
                .departureTime(request.getDepartureTime())
                .arrivalTime(request.getArrivalTime())
                .orderStatus("PROCEEDING")
                .paymentStatus("PENDING")
                .seatLocked(true)
                .build();
    }

    public static ProceedOrderResponse toProceedOrderResponse(OrderEntity entity) {
        if (entity == null) return null;

        ProceedOrderResponse.Builder builder = ProceedOrderResponse.newBuilder()
                .setOrderId(entity.getId() != null ? entity.getId() : "")
                .setSeatLocked(entity.getSeatLocked() != null ? entity.getSeatLocked() : false)
                .setOrderStatus(entity.getOrderStatus() != null ? entity.getOrderStatus() : "")
                .setMessage("Order proceeding successfully")
                .setSuccess(true);

        Timestamp createTime = toTimestamp(entity.getCreateTime());
        if (createTime != null) builder.setCreatedAt(createTime);

        return builder.build();
    }

    public static MakePaymentResponse toMakePaymentResponse(OrderEntity entity) {
        if (entity == null) return null;

        MakePaymentResponse.Builder builder = MakePaymentResponse.newBuilder()
                .setOrderId(entity.getId() != null ? entity.getId() : "")
                .setFlightName(entity.getFlightName() != null ? entity.getFlightName() : "")
                .setSourceName(entity.getSourceName() != null ? entity.getSourceName() : "")
                .setDestinationName(entity.getDestinationName() != null ? entity.getDestinationName() : "")
                .setPrice(entity.getTotalAmount())
                .setSeatNo(entity.getSeatNo() != null ? entity.getSeatNo() : 0)
                .setCreatedAt(entity.getCreateTime() != null ? entity.getCreateTime().toString() : "")
                .setDepartureDate(entity.getDepartureDate() != null ? entity.getDepartureDate() : "")
                .setArrivalDate(entity.getArrivalDate() != null ? entity.getArrivalDate() : "")
                .setDepartureTime(entity.getDepartureTime() != null ? entity.getDepartureTime() : "")
                .setArrivalTime(entity.getArrivalTime() != null ? entity.getArrivalTime() : "")
                .setSeatType(entity.getSeatType() != null ? entity.getSeatType() : "")
                .setAdditionalInfo(entity.getAdditionalInfo() != null ? entity.getAdditionalInfo() : "")
                .setPaymentStatus(entity.getPaymentStatus() != null ? entity.getPaymentStatus() : "")
                .setSuccess("COMPLETED".equals(entity.getPaymentStatus()));

        Timestamp createTime = toTimestamp(entity.getCreateTime());
        if (createTime != null) builder.setCreateTime(createTime);

        Timestamp updateTime = toTimestamp(entity.getUpdateTime());
        if (updateTime != null) builder.setUpdateTime(updateTime);

        return builder.build();
    }

    public static CreateOrderResponse createOrderErrorResponse(String message) {
        return CreateOrderResponse.newBuilder()
                .setSuccess(false)
                .setMessage(message)
                .build();
    }

    public static ProceedOrderResponse proceedOrderErrorResponse(String message) {
        return ProceedOrderResponse.newBuilder()
                .setSuccess(false)
                .setMessage(message)
                .build();
    }

    public static MakePaymentResponse makePaymentErrorResponse(String message) {
        return MakePaymentResponse.newBuilder()
                .setSuccess(false)
                .setPaymentStatus("FAILED")
                .build();
    }
}
