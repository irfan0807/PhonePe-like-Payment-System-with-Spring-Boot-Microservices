package com.phonepe.common.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {
    private String eventId;
    private String userId;
    private NotificationType type;
    private String title;
    private String message;
    private Map<String, Object> data;
    private NotificationChannel channel;
    private Integer priority;
    private LocalDateTime timestamp;
    private String correlationId;

    public enum NotificationType {
        PAYMENT_SUCCESS,
        PAYMENT_FAILED,
        MONEY_RECEIVED,
        MONEY_SENT,
        WALLET_CREDITED,
        WALLET_DEBITED,
        ACCOUNT_BLOCKED,
        SECURITY_ALERT,
        PROMOTIONAL
    }

    public enum NotificationChannel {
        PUSH,
        SMS,
        EMAIL,
        IN_APP
    }
}