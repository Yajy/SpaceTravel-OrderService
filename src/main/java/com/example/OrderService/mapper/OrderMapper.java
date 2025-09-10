package com.example.OrderService.mapper;

import com.example.OrderService.model.OrderEntity;
import com.example.flight.v1.grpc.Flight;
import com.example.flight.v1.grpc.GetFlightDetailsResponse;
import com.example.flight.v1.grpc.Schedule;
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

//    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
//        if (timestamp == null) return null;
//        return LocalDateTime.ofInstant(
//                Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos()),
//                ZoneOffset.UTC);
//    }

    public static OrderEntity fromCreateOrderRequest(CreateOrderRequest request, GetFlightDetailsResponse response) {
        if (request == null) return null;

        Flight flight = response.getFlight();

        Schedule schedule = flight.getSchedulesList().stream()
                .filter(s -> s.getScheduleId().equals(request.getScheduleId()))
                .findFirst()
                .orElse(null);

        return OrderEntity.builder()
                .flightId(request.getFlightId())
                .scheduleId(request.getScheduleId())
                .passengerId(request.getPassengerId())
                .numberOfSeats(request.getNumberOfSeats())
                .totalAmount(request.getNumberOfSeats() * flight.getPrice())
                .price(flight.getPrice())
                .paymentMethod("DUE")
                .seatType(flight.getSeatType())
                .flightName(flight.getFlightName())
                .sourceName(flight.getSourceName())
                .destinationName(flight.getDestinationName())
                .departureTime(schedule != null ? schedule.getDepartureTime() : null)
                .arrivalTime(schedule != null ? schedule.getArrivalTime() : null)
                .departureDate(request.getDepartureDate())
                .arrivalDate(request.getDepartureDate()) //for current scope I am keeping same as departure date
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
                .setDestinationName(entity.getDestinationName())
                .setSourceName(entity.getSourceName())
                .setDepartureDate(entity.getDepartureDate())
                .setArrivalDate(entity.getArrivalDate())
                .setDepartureTime(entity.getDepartureTime())
                .setArrivalTime(entity.getArrivalTime())
                .setTotalAmount(entity.getTotalAmount())
                .setOrderStatus(entity.getOrderStatus() != null ? entity.getOrderStatus() : "")
                .setSuccess(true)
                .setMessage("Order created successfully");

        return builder.build();
    }

//    public static OrderEntity fromProceedOrderRequest(ProceedOrderRequest request) {
//        if (request == null) return null;
//
//        return OrderEntity.builder()
//                .flightId(request.getFlightId())
//                .scheduleId(request.getScheduleId())
//                .passengerId(request.getPassengerId())
//                .numberOfSeats(request.getNumberOfSeats())
//                .totalAmount(request.getTotalAmount())
//                .price(request.getTotalAmount())
//                .paymentMethod(request.getPaymentMethod())
//                .seatType(request.getSeatType())
//                .flightName(request.getFlightName())
//                .sourceName(request.getSourceName())
//                .destinationName(request.getDestinationName())
//                .departureDate(request.getDepartureDate())
//                .arrivalDate(request.getArrivalDate())
//                .departureTime(request.getDepartureTime())
//                .arrivalTime(request.getArrivalTime())
//                .orderStatus("PROCEEDING")
//                .paymentStatus("PENDING")
//                .seatLocked(true)
//                .build();
//    }
//
//    public static ProceedOrderResponse toProceedOrderResponse(OrderEntity entity) {
//        if (entity == null) return null;
//
//        ProceedOrderResponse.Builder builder = ProceedOrderResponse.newBuilder()
//                .setOrderId(entity.getId() != null ? entity.getId() : "")
//                .setSeatLocked(entity.getSeatLocked() != null ? entity.getSeatLocked() : false)
//                .setOrderStatus(entity.getOrderStatus() != null ? entity.getOrderStatus() : "")
//                .setMessage("Order proceeding successfully")
//                .setSuccess(true);
//
//        Timestamp createTime = toTimestamp(entity.getCreateTime());
//        if (createTime != null) builder.setCreatedAt(createTime);
//
//        return builder.build();
//    }

    public static MakePaymentResponse toMakePaymentResponse(OrderEntity entity) {
        if (entity == null) return null;

        MakePaymentResponse.Builder builder = MakePaymentResponse.newBuilder()
                .setOrderId(entity.getId() != null ? entity.getId() : "")
                .setFlightName(entity.getFlightName() != null ? entity.getFlightName() : "")
                .setSourceName(entity.getSourceName() != null ? entity.getSourceName() : "")
                .setDestinationName(entity.getDestinationName() != null ? entity.getDestinationName() : "")
                .setPrice(entity.getTotalAmount())
                .setCreatedAt(entity.getCreateTime() != null ? entity.getCreateTime().toString() : "")
                .setDepartureDate(entity.getDepartureDate() != null ? entity.getDepartureDate() : "")
                .setArrivalDate(entity.getArrivalDate() != null ? entity.getArrivalDate() : "")
                .setDepartureTime(entity.getDepartureTime() != null ? entity.getDepartureTime() : "")
                .setArrivalTime(entity.getArrivalTime() != null ? entity.getArrivalTime() : "")
                .setSeatType(entity.getSeatType() != null ? entity.getSeatType() : "")
                .setAdditionalInfo(entity.getAdditionalInfo() != null ? entity.getAdditionalInfo() : "")
                .setPaymentStatus(entity.getPaymentStatus() != null ? entity.getPaymentStatus() : "")
                .setSuccess("COMPLETED".equals(entity.getPaymentStatus()))
                .setMessage("Payment processed successfully");

        return builder.build();
    }

    public static CreateOrderResponse createOrderErrorResponse(String message) {
        return CreateOrderResponse.newBuilder()
                .setMessage(message)
                .build();
    }

//    public static ProceedOrderResponse proceedOrderErrorResponse(String message) {
//        return ProceedOrderResponse.newBuilder()
//                .setSuccess(false)
//                .setMessage(message)
//                .build();
//    }

    public static MakePaymentResponse makePaymentErrorResponse(String message) {
        return MakePaymentResponse.newBuilder()
                .setSuccess(false)
                .setPaymentStatus("FAILED")
                .build();
    }
}
