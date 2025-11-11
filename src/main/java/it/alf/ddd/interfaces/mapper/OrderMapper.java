package it.alf.ddd.interfaces.mapper;

import org.springframework.stereotype.Component;

import it.alf.ddd.domain.model.Order;
import it.alf.ddd.interfaces.dto.OrderDto;

/**
 * Simple mapper between domain Order and OrderDto.
 */
@Component
public class OrderMapper {
    public OrderDto toDto(Order order) {
        return new OrderDto(order.id().asUuid(), order.customerName(), order.total(), order.createdAt());
    }
}
