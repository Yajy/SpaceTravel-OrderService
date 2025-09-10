package com.example.OrderService.client;

import com.example.flight.v1.grpc.*;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FlightServiceClient {

    @GrpcClient("flight")
    private FlightServiceGrpc.FlightServiceBlockingStub flightStub;

    public GetFlightDetailsResponse getFlightDetails(String flightId) {
        try {
            GetFlightDetailsRequest request = GetFlightDetailsRequest.newBuilder()
                    .setScheduleId(flightId)
                    .build();
            return flightStub.getFlightDetails(request);
        } catch (StatusRuntimeException e) {
            throw e;
        }
    }

    public UpdatePaymentStatusResponse updatePaymentStatus(String orderId, String paymentMethod) {

        log.info("paymentMethod: {}", paymentMethod);
        boolean paymentSuccess = "PAID".equalsIgnoreCase(paymentMethod.trim()) ||
                "COMPLETED".equalsIgnoreCase(paymentMethod.trim()) ||
                "SUCCESS".equalsIgnoreCase(paymentMethod.trim());
        log.info("paymentSuccess: {}", paymentSuccess);

        try {
            UpdatePaymentStatusRequest request = UpdatePaymentStatusRequest.newBuilder()
                    .setOrderId(orderId)
                    .setPaymentStatus(paymentSuccess)
                    .build();
            return flightStub.updatePaymentStatus(request);
        } catch (StatusRuntimeException e) {
            throw e;
        }
    }
}
