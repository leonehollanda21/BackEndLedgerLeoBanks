package com.leobanksledger.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LedgerEvent {

    private UUID eventId;

    
    private String eventType;

    private OffsetDateTime occurredAt;

    
    private Object payload;

    // ── Factory Methods ─────────────────────────────────────────────────────

    public static LedgerEvent balanceUpdated(Object payload) {
        return LedgerEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("BALANCE_UPDATED")
                .occurredAt(OffsetDateTime.now())
                .payload(payload)
                .build();
    }

    public static LedgerEvent transactionRejected(Object payload) {
        return LedgerEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("TRANSACTION_REJECTED")
                .occurredAt(OffsetDateTime.now())
                .payload(payload)
                .build();
    }
}
