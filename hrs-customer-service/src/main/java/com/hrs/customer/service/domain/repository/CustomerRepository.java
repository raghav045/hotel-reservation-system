package com.hrs.customer.service.domain.repository;

import com.hrs.customer.service.domain.entity.Customer;
import com.hrs.customer.service.domain.enums.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository
        extends JpaRepository<Customer, String> {

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByIdAndStatus(
            String id, CustomerStatus status);

    boolean existsByEmail(String email);
}