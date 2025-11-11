package it.alf.ddd.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import it.alf.ddd.domain.event.OrderCreatedEvent;

/**
 * Aggregate root representing an Order.
 */
public class Order {
    private final OrderId id;
    private final String customerName;
    private final double total;
    private final Instant createdAt;

    private final List<Object> domainEvents = new ArrayList<>();

    private Order(OrderId id, String customerName, double total, Instant createdAt) {
        this.id = id;
        this.customerName = customerName;
        this.total = total;
        this.createdAt = createdAt;
    }

    /**
     * Reconstitute an Order aggregate from persistence without raising domain events.
     * Package-private on purpose: only adapters should call this.
     */
    public static Order reconstitute(OrderId id, String customerName, double total, Instant createdAt) {
        return new Order(id, customerName, total, createdAt);
    }

    public static Order create(OrderId id, String customerName, double total) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(customerName);
        Order o = new Order(id, customerName, total, Instant.now());
        o.record(new OrderCreatedEvent(id, customerName, total, o.createdAt));
        return o;
    }

    private void record(Object event) {
        domainEvents.add(event);
    }

    public List<Object> pullDomainEvents() {
        List<Object> copy = List.copyOf(domainEvents);
        domainEvents.clear();
        return copy;
    }

    public OrderId id() {
        return id;
    }

    public String customerName() {
        return customerName;
    }

    public double total() {
        return total;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
