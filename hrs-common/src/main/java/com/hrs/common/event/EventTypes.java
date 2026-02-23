package com.hrs.common.event;

public final class EventTypes {
    // Customer
    public static final String CUSTOMER_CREATED = "CUSTOMER_CREATED";
    public static final String CUSTOMER_UPDATED = "CUSTOMER_UPDATED";
    public static final String CUSTOMER_DELETED = "CUSTOMER_DELETED";

    // Hotel
    public static final String ROOM_RESERVED = "ROOM_RESERVED";
    public static final String ROOM_RELEASED = "ROOM_RELEASED";
    public static final String HOTEL_UPDATED = "HOTEL_UPDATED";

    // Reservation
    public static final String RESERVATION_CREATED = "RESERVATION_CREATED";
    public static final String RESERVATION_CONFIRMED = "RESERVATION_CONFIRMED";
    public static final String RESERVATION_CANCELLED = "RESERVATION_CANCELLED";
    public static final String RESERVATION_FAILED = "RESERVATION_FAILED";

    // Payment
    public static final String PAYMENT_REQUESTED = "PAYMENT_REQUESTED";
    public static final String PAYMENT_COMPLETED = "PAYMENT_COMPLETED";
    public static final String PAYMENT_FAILED = "PAYMENT_FAILED";
    public static final String PAYMENT_REFUNDED = "PAYMENT_REFUNDED";

    // Notification
    public static final String NOTIFICATION_REQUESTED = "NOTIFICATION_REQUESTED";
}
