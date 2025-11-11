package it.alf.ddd.domain.repository;

import it.alf.ddd.domain.model.Order;
import it.alf.ddd.domain.model.OrderId;

import java.util.Optional;

/**
 * Port: repository for Order aggregate.
 */
public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(OrderId id);
}
