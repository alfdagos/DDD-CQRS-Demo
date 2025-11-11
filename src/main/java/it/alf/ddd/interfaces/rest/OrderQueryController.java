package it.alf.ddd.interfaces.rest;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.alf.ddd.application.cqrs.QueryBus;
import it.alf.ddd.application.query.GetOrderQuery;
import it.alf.ddd.domain.model.OrderId;
import it.alf.ddd.interfaces.dto.OrderDto;

/**
 * REST controller for query endpoints related to Orders.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderQueryController {
    private final QueryBus queryBus;

    public OrderQueryController(QueryBus queryBus) {
        this.queryBus = queryBus;
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrder(@PathVariable("id") UUID id) {
        GetOrderQuery q = new GetOrderQuery(OrderId.of(id));
    @SuppressWarnings("unchecked")
    java.util.Optional<OrderDto> result = (java.util.Optional<OrderDto>) queryBus.send(q);
    return result.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
