package com.example.OrderService.repository;

import com.example.OrderService.model.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, String> {

    List<OrderEntity> findByPassengerId(String passengerId);

    List<OrderEntity> findByFlightId(String flightId);

    List<OrderEntity> findByOrderStatus(String orderStatus);

    Optional<OrderEntity> findByPassengerIdAndFlightId(String passengerId, String flightId);
    Optional<OrderEntity> findByPassengerIdAndScheduleId(String passengerId, String flightId);
}
