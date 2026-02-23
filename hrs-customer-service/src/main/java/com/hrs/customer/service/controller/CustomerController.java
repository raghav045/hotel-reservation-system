package com.hrs.customer.service.controller;

import com.hrs.common.response.ApiResponse;
import com.hrs.common.response.PagedResponse;
import com.hrs.customer.service.dto.request.CreateCustomerRequest;
import com.hrs.customer.service.dto.request.UpdateCustomerRequest;
import com.hrs.customer.service.dto.response.CustomerResponse;
import com.hrs.customer.service.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

        private final CustomerService customerService;

        @PostMapping("/register")
        public ResponseEntity<ApiResponse<CustomerResponse>> register(
                        @Valid @RequestBody CreateCustomerRequest request) {

                CustomerResponse response = customerService.registerCustomer(request);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(ApiResponse.success(
                                                "Customer registered successfully", response));
        }

        @GetMapping("/{customerId}")
        public ResponseEntity<ApiResponse<CustomerResponse>> getCustomer(
                        @PathVariable String customerId) {

                return ResponseEntity.ok(ApiResponse.success(
                                customerService.getCustomer(customerId)));
        }

        @GetMapping("/email/{email}")
        public ResponseEntity<ApiResponse<CustomerResponse>> getByEmail(
                        @PathVariable String email) {

                return ResponseEntity.ok(ApiResponse.success(
                                customerService.getCustomerByEmail(email)));
        }

        @PutMapping("/{customerId}")
        public ResponseEntity<ApiResponse<CustomerResponse>> update(
                        @PathVariable String customerId,
                        @Valid @RequestBody UpdateCustomerRequest request) {

                return ResponseEntity.ok(ApiResponse.success(
                                "Customer updated successfully",
                                customerService.updateCustomer(customerId, request)));
        }

        @DeleteMapping("/{customerId}")
        public ResponseEntity<ApiResponse<Void>> delete(
                        @PathVariable String customerId) {

                customerService.deleteCustomer(customerId);

                return ResponseEntity.ok(
                                ApiResponse.success("Customer deleted successfully"));
        }

        @GetMapping
        public ResponseEntity<ApiResponse<PagedResponse<CustomerResponse>>> getAllCustomers(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size) {

                return ResponseEntity.ok(ApiResponse.success(
                                customerService.getAllCustomers(
                                                PageRequest.of(page, size))));
        }
}