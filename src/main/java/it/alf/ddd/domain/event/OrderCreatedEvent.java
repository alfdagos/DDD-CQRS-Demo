package it.alf.ddd.domain.event;

import it.alf.ddd.domain.model.OrderId;

import java.time.Instant;

/**
 * Domain event raised when an order is created.
 */
public record OrderCreatedEvent(OrderId orderId, String customerName, double total, Instant createdAt) {}
