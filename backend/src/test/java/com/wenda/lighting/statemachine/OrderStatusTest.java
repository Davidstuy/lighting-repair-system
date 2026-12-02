package com.wenda.lighting.statemachine;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderStatusTest {

    @Test
    void happyPathTransitionsAreAllowed() {
        assertThat(OrderStatus.PENDING_ASSIGN.canTransitTo(OrderStatus.ASSIGNED)).isTrue();
        assertThat(OrderStatus.ASSIGNED.canTransitTo(OrderStatus.ACCEPTED)).isTrue();
        assertThat(OrderStatus.ACCEPTED.canTransitTo(OrderStatus.SERVING)).isTrue();
        assertThat(OrderStatus.SERVING.canTransitTo(OrderStatus.PENDING_CONFIRM)).isTrue();
        assertThat(OrderStatus.PENDING_CONFIRM.canTransitTo(OrderStatus.PENDING_SETTLE)).isTrue();
        assertThat(OrderStatus.PENDING_SETTLE.canTransitTo(OrderStatus.COMPLETED)).isTrue();
        assertThat(OrderStatus.COMPLETED.canTransitTo(OrderStatus.EVALUATED)).isTrue();
    }

    @Test
    void grabAllowsPendingAssignToAcceptedDirectly() {
        assertThat(OrderStatus.PENDING_ASSIGN.canTransitTo(OrderStatus.ACCEPTED)).isTrue();
    }

    @Test
    void rejectAndReworkAreAllowed() {
        assertThat(OrderStatus.ASSIGNED.canTransitTo(OrderStatus.PENDING_ASSIGN)).isTrue();
        assertThat(OrderStatus.ACCEPTED.canTransitTo(OrderStatus.PENDING_ASSIGN)).isTrue();
        assertThat(OrderStatus.PENDING_CONFIRM.canTransitTo(OrderStatus.SERVING)).isTrue();
    }

    @Test
    void illegalJumpsAreRejected() {
        assertThat(OrderStatus.PENDING_ASSIGN.canTransitTo(OrderStatus.COMPLETED)).isFalse();
        assertThat(OrderStatus.SERVING.canTransitTo(OrderStatus.EVALUATED)).isFalse();
        assertThat(OrderStatus.PENDING_SETTLE.canTransitTo(OrderStatus.SERVING)).isFalse();
        assertThat(OrderStatus.COMPLETED.canTransitTo(OrderStatus.CANCELLED)).isFalse();
    }

    @Test
    void terminalStatesHaveNoOutgoingEdge() {
        for (OrderStatus s : OrderStatus.values()) {
            assertThat(OrderStatus.EVALUATED.canTransitTo(s)).isFalse();
            assertThat(OrderStatus.CANCELLED.canTransitTo(s)).isFalse();
        }
    }

    @Test
    void cancelIsAllowedFromActiveStates() {
        assertThat(OrderStatus.PENDING_ASSIGN.canTransitTo(OrderStatus.CANCELLED)).isTrue();
        assertThat(OrderStatus.ASSIGNED.canTransitTo(OrderStatus.CANCELLED)).isTrue();
        assertThat(OrderStatus.ACCEPTED.canTransitTo(OrderStatus.CANCELLED)).isTrue();
        assertThat(OrderStatus.SERVING.canTransitTo(OrderStatus.CANCELLED)).isTrue();
    }

    @Test
    void ofIsCaseInsensitive() {
        assertThat(OrderStatus.of("serving")).isEqualTo(OrderStatus.SERVING);
        assertThat(OrderStatus.of("PENDING_ASSIGN")).isEqualTo(OrderStatus.PENDING_ASSIGN);
    }

    @Test
    void ofRejectsUnknownStatus() {
        assertThatThrownBy(() -> OrderStatus.of("NOT_A_STATUS"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
