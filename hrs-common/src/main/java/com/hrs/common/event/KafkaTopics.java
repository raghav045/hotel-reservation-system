package com.hrs.common.event;

public final class KafkaTopics {
    public static final String CUSTOMER_EVENTS = "hrs.customer.events";
    public static final String HOTEL_EVENTS = "hrs.hotel.events";
    public static final String RESERVATION_EVENTS = "hrs.reservation.events";
    public static final String PAYMENT_EVENTS = "hrs.payment.events";
    public static final String NOTIFICATION_EVENTS = "hrs.notification.events";

    // DLQs to handle failed messages
    public static final String CUSTOMER_EVENTS_DLQ = "hrs.customer.events.dlq";
    public static final String HOTEL_EVENTS_DLQ = "hrs.hotel.events.dlq";
    public static final String RESERVATION_EVENTS_DLQ = "hrs.reservation.events.dlq";
    public static final String PAYMENT_EVENTS_DLQ = "hrs.payment.events.dlq";
    public static final String NOTIFICATION_EVENTS_DLQ = "hrs.notification.events.dlq";
}
