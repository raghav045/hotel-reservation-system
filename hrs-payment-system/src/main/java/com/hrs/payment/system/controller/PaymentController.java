package com.hrs.payment.system.controller;

import com.hrs.common.response.ApiResponse;
import com.hrs.payment.system.dto.RefundRequest;
import com.hrs.payment.system.dto.PaymentResponse;
import com.hrs.payment.system.dto.RefundResponse;
import com.hrs.payment.system.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(
            @PathVariable String transactionId) {

        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getPayment(transactionId)));
    }

    @GetMapping("/reservation/{reservationId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getByReservation(
            @PathVariable String reservationId) {

        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getPaymentByReservation(
                        reservationId)));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getCustomerPayments(
            @PathVariable String customerId) {

        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getCustomerPayments(customerId)));
    }

    @PostMapping("/refund")
    public ResponseEntity<ApiResponse<RefundResponse>> refund(
            @Valid @RequestBody RefundRequest request) {

        RefundResponse response = paymentService.processRefund(request);

        return ResponseEntity.ok(ApiResponse.success(
                "Refund processed successfully", response));
    }

    @GetMapping("/refunds/reservation/{reservationId}")
    public ResponseEntity<ApiResponse<List<RefundResponse>>> getRefunds(@PathVariable String reservationId) {

        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getRefundsByReservation(
                        reservationId)));
    }
}