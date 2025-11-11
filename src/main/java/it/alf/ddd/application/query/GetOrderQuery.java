package it.alf.ddd.application.query;

import it.alf.ddd.domain.model.OrderId;

/**
 * Query object to fetch an order by id.
 */
public record GetOrderQuery(OrderId orderId) {}
