package com.hrs.common.event.customer;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CustomerCreatedEvent extends BaseEvent {

    private String customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    public CustomerCreatedEvent(String customerId,
            String firstName,
            String lastName,
            String email,
            String phone) {
        super(EventTypes.CUSTOMER_CREATED, "customer-service");
        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
    }
}