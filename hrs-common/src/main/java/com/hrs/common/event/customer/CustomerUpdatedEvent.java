package com.hrs.common.event.customer;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class CustomerUpdatedEvent extends BaseEvent {
    private String customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String updatedField;

    public CustomerUpdatedEvent(String customerId,
            String firstName,
            String lastName,
            String email,
            String phone,
            String updatedField) {
        super(EventTypes.CUSTOMER_UPDATED, "customer-service");
        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.updatedField = updatedField;
    }
}
