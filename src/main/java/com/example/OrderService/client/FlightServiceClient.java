package com.example.OrderService.client;

import com.example.flight.v1.grpc.FlightServiceGrpc;
import com.example.flight.v1.grpc.PaymentStatusRequest;
import com.example.flight.v1.grpc.PaymentStatusResponse;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
public class FlightServiceClient {

    @GrpcClient("flight")
    private FlightServiceGrpc.FlightServiceBlockingStub flightStub;

    public PaymentStatusResponse updatePaymentStatus(String orderId, boolean paymentSuccess) {
        try {
            PaymentStatusRequest request = PaymentStatusRequest.newBuilder()
                    .setOrderId(orderId)
                    .setPaymentSuccess(paymentSuccess)
                    .build();
            return flightStub.updatePaymentStatus(request);
        } catch (StatusRuntimeException e) {
            throw e;
        }
    }
}
