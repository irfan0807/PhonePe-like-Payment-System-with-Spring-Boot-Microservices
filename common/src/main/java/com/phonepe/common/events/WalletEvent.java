package com.phonepe.common.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletEvent {
    private String eventId;
    private String userId;
    private String transactionId;
    private Double amount;
    private WalletEventType eventType;
    private Double balanceBefore;
    private Double balanceAfter;
    private String description;
    private LocalDateTime timestamp;
    private String correlationId;

    public enum WalletEventType {
        AMOUNT_CREDITED,
        AMOUNT_DEBITED,
        AMOUNT_FROZEN,
        AMOUNT_UNFROZEN,
        BALANCE_UPDATED
    }
}