package com.leobanksledger.dto.event;

import java.util.UUID;

public record OrderProcessedEvent(
        UUID orderId,
        UUID accountId,
        String status // "CONFIRMED" ou "REJECTED"
) {}
