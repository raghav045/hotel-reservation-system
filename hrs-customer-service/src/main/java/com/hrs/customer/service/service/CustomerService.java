package com.hrs.customer.service.service;

import com.hrs.common.exception.BusinessRuleException;
import com.hrs.common.exception.ResourceNotFoundException;
import com.hrs.common.response.PagedResponse;
import com.hrs.customer.service.domain.entity.Customer;
import com.hrs.customer.service.domain.enums.CustomerStatus;
import com.hrs.customer.service.domain.repository.CustomerRepository;
import com.hrs.customer.service.dto.request.CreateCustomerRequest;
import com.hrs.customer.service.dto.request.UpdateCustomerRequest;
import com.hrs.customer.service.dto.response.CustomerResponse;
import com.hrs.customer.service.mapper.CustomerMapper;
import com.hrs.customer.service.messaging.publisher.CustomerEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final CustomerEventPublisher eventPublisher;

    @Transactional
    public CustomerResponse registerCustomer(
            CreateCustomerRequest request) {

        log.info("Registering customer email={}", request.getEmail());

        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException(
                    "EMAIL_ALREADY_EXISTS",
                    "Customer with email " + request.getEmail()
                            + " already exists");
        }

        // Create customer
        Customer customer = customerMapper.toEntity(request);
        Customer saved = customerRepository.save(customer);

        // Publish event
        eventPublisher.publishCustomerCreated(saved);

        log.info("Customer registered id={}", saved.getId());
        return customerMapper.toResponse(saved);
    }

    public CustomerResponse getCustomer(String customerId) {
        return customerMapper.toResponse(findActiveCustomer(customerId));
    }

    public CustomerResponse getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer", email));
        return customerMapper.toResponse(customer);
    }

    @Transactional
    public CustomerResponse updateCustomer(
            String customerId,
            UpdateCustomerRequest request) {

        log.info("Updating customer id={}", customerId);

        Customer customer = findActiveCustomer(customerId);

        if (request.getFirstName() != null) {
            customer.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            customer.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            customer.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            customer.setAddress(request.getAddress());
        }
        if (request.getCity() != null) {
            customer.setCity(request.getCity());
        }
        if (request.getCountry() != null) {
            customer.setCountry(request.getCountry());
        }

        Customer updated = customerRepository.save(customer);
        eventPublisher.publishCustomerUpdated(updated);

        return customerMapper.toResponse(updated);
    }

    @Transactional
    public void deleteCustomer(String customerId) {
        log.info("Deleting customer id={}", customerId);

        Customer customer = findActiveCustomer(customerId);
        customer.setStatus(CustomerStatus.DELETED);
        customerRepository.save(customer);

        eventPublisher.publishCustomerDeleted(customerId);
        log.info("Customer deleted id={}", customerId);
    }

    public PagedResponse<CustomerResponse> getAllCustomers(
            Pageable pageable) {

        Page<CustomerResponse> page = customerRepository
                .findAll(pageable)
                .map(customerMapper::toResponse);

        return PagedResponse.of(page);
    }

    private Customer findActiveCustomer(String customerId) {
        return customerRepository
                .findByIdAndStatus(customerId, CustomerStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer", customerId));
    }
}