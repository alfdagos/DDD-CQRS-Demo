package it.alf.ddd.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing the identity of an Order.
 */
public final class OrderId {
    private final UUID id;

    private OrderId(UUID id) {
        this.id = id;
    }

    public static OrderId newId() {
        return new OrderId(UUID.randomUUID());
    }

    public static OrderId of(UUID id) {
        Objects.requireNonNull(id);
        return new OrderId(id);
    }

    public UUID asUuid() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderId)) return false;
        OrderId orderId = (OrderId) o;
        return id.equals(orderId.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
