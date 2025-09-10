package com.example.OrderService.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEntity {

    @Id
    @Column(name = "order_id", length = 36)
    private String id;

    @Column(name = "flight_id", nullable = false)
    private String flightId;

    @Column(name = "schedule_id")
    private String scheduleId;

    @Column(name = "passenger_id", nullable = false)
    private String passengerId;

    @Column(name = "number_of_seats", nullable = false)
    private Integer numberOfSeats;

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount;

    @Column(name = "price", nullable = false)
    private Double price;

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(name = "seat_type", nullable = false)
    private String seatType;

    @Column(name = "flight_name")
    private String flightName;

    @Column(name = "source_name", nullable = false, length = 100)
    private String sourceName;

    @Column(name = "destination_name", nullable = false, length = 100)
    private String destinationName;

    @Column(name = "departure_date")
    private String departureDate;

    @Column(name = "arrival_date")
    private String arrivalDate;

    @Column(name = "departure_time")
    private String departureTime;

    @Column(name = "arrival_time")
    private String arrivalTime;

    @Column(name = "order_status")
    private String orderStatus;

    @Column(name = "payment_status")
    private String paymentStatus;

    @Column(name = "reservation_id")
    private String reservationId;

    @Column(name = "seat_locked")
    private Boolean seatLocked;

    @Column(name = "seat_no")
    private Integer seatNo;

    @Column(name = "additional_info", length = 500)
    private String additionalInfo;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
