package com.wenda.lighting.statemachine;

import java.util.Map;
import java.util.Set;

public enum OrderStatus {

    PENDING_ASSIGN,
    ASSIGNED,
    ACCEPTED,
    SERVING,
    PENDING_CONFIRM,
    PENDING_SETTLE,
    COMPLETED,
    EVALUATED,
    CANCELLED;

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            PENDING_ASSIGN, Set.of(ASSIGNED, ACCEPTED, CANCELLED),
            ASSIGNED, Set.of(ACCEPTED, PENDING_ASSIGN, CANCELLED),
            ACCEPTED, Set.of(SERVING, PENDING_ASSIGN, CANCELLED),
            SERVING, Set.of(PENDING_CONFIRM, CANCELLED),
            PENDING_CONFIRM, Set.of(PENDING_SETTLE, SERVING),
            PENDING_SETTLE, Set.of(COMPLETED),
            COMPLETED, Set.of(EVALUATED),
            EVALUATED, Set.of(),
            CANCELLED, Set.of()
    );

    public boolean canTransitTo(OrderStatus target) {
        return TRANSITIONS.get(this).contains(target);
    }

    public static OrderStatus of(String value) {
        return valueOf(value.toUpperCase());
    }
}
