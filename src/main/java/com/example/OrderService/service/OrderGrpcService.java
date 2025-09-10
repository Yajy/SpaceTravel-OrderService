package com.example.OrderService.service;

import com.example.OrderService.client.FlightServiceClient;
import com.example.flight.v1.grpc.PaymentStatusResponse;
import com.example.flight.v1.grpc.UpdateFlightResponse;
import com.example.order.v1.grpc.*;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class OrderGrpcService extends OrderServiceGrpc.OrderServiceImplBase {

    private final OrderService orderService;
    private final FlightServiceClient flightServiceClient;

    @Override
    public void createOrder(CreateOrderRequest request,
                           StreamObserver<CreateOrderResponse> responseObserver) {
        try {
            log.info("Received create order request for flight: {} and passenger: {}",
                    request.getFlightId(), request.getPassengerId());

            CreateOrderResponse response = orderService.createOrder(request);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully processed create order request for flight: {}, success: {}",
                    request.getFlightId(), response.getSuccess());

        } catch (Exception e) {
            log.error("Error processing create order request: ", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void makePayment(MakePaymentRequest request,
                           StreamObserver<MakePaymentResponse> responseObserver) {
        try {
            log.info("Received payment request for flight: {} and passenger: {}",
                    request.getFlightId(), request.getPassengerId());

            MakePaymentResponse response = orderService.makePayment(request);

            try {
                PaymentStatusResponse paymentStatusResponse = flightServiceClient.updatePaymentStatus(
                        request.getOrderId(),
                        response.getSuccess()
                );
                log.info("Successfully updated payment status in FlightService for order: {}, success: {}",
                        request.getOrderId(), paymentStatusResponse.getSuccess());
            } catch (Exception e) {
                log.error("Failed to update payment status in FlightService for order: {}",
                        request.getOrderId(), e);
            }

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully processed payment request for flight: {}, success: {}",
                    request.getFlightId(), response.getSuccess());

        } catch (Exception e) {
            log.error("Error processing payment request: ", e);
            responseObserver.onError(e);
        }
    }
}
