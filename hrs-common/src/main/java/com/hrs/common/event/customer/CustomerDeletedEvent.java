package com.hrs.common.event.customer;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CustomerDeletedEvent extends BaseEvent {
    private String customerId;
    private String deletionReason;

    public CustomerDeletedEvent(String customerId, String deletionReason) {
        super(EventTypes.CUSTOMER_DELETED, "customer-service");
        this.customerId = customerId;
        this.deletionReason = deletionReason;
    }
}
