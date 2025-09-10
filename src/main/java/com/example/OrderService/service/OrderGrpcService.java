package com.example.OrderService.service;

import com.example.OrderService.client.FlightServiceClient;
import com.example.flight.v1.grpc.UpdatePaymentStatusResponse;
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
                    request.getFlightId(), response.getMessage());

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

            boolean paymentStatusFromBff = "PAID".equalsIgnoreCase(request.getPaymentMethod().trim()) ||
                    "COMPLETED".equalsIgnoreCase(request.getPaymentMethod().trim()) ||
                    "SUCCESS".equalsIgnoreCase(request.getPaymentMethod().trim());


            try {
                UpdatePaymentStatusResponse paymentStatusResponse = flightServiceClient.updatePaymentStatus(
                        request.getOrderId(), request.getPaymentMethod()
                );

                if(paymentStatusResponse.getSuccess()) {
                    MakePaymentResponse response = orderService.makePayment(request);
                    log.info("Seat Lock Found for OrderId {}, Status: {}",
                            response.getOrderId(), response.getPaymentStatus());

                    responseObserver.onNext(response);
                    responseObserver.onCompleted();

                    log.info("Successfully processed payment request for flight: {}, success: {}",
                            request.getFlightId(), response.getSuccess());
                }
                log.info("Response from FlightService {} for order: {}, success: {}",
                        paymentStatusResponse.getMessage(), request.getOrderId(), paymentStatusResponse.getSuccess());
                responseObserver.onNext(MakePaymentResponse.newBuilder()
                        .setOrderId(request.getOrderId())
                        .setSuccess(paymentStatusResponse.getSuccess())
                        .setPaymentStatus(paymentStatusResponse.getMessage())
                        .build());
                responseObserver.onCompleted();

            } catch (Exception e) {
                log.error("Failed to update payment status in FlightService for order: {}",
                        request.getOrderId(), e);
            }
        } catch (Exception e) {
            log.error("Error processing payment request: ", e);
            responseObserver.onError(e);
        }
    }
}
