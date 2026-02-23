package com.hrs.common.event.notification;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@Getter
@NoArgsConstructor
public class NotificationRequestEvent extends BaseEvent {

    private String notificationId;
    private String customerId;
    private String recipientEmail;
    private String recipientPhone;
    private String templateCode;
    private String channel;
    private Map<String, String> templateVariables;
    private String priority;

    public NotificationRequestEvent(String notificationId,
            String customerId,
            String recipientEmail,
            String recipientPhone,
            String templateCode,
            String channel,
            Map<String, String> templateVariables,
            String priority) {
        super(EventTypes.NOTIFICATION_REQUESTED, "notification-service");
        this.notificationId = notificationId;
        this.customerId = customerId;
        this.recipientEmail = recipientEmail;
        this.recipientPhone = recipientPhone;
        this.templateCode = templateCode;
        this.channel = channel;
        this.templateVariables = templateVariables;
        this.priority = priority;
    }
}