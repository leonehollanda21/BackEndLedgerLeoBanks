package com.leobanksledger.dto.event;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        UUID orderId,
        UUID accountId,
        String assetId,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal totalAmount,
        String orderType
) {}
