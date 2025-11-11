package it.alf.ddd.interfaces.rest;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.alf.ddd.application.command.CreateOrderCommand;
import it.alf.ddd.application.cqrs.CommandBus;
import it.alf.ddd.domain.model.OrderId;

/**
 * REST controller for command endpoints related to Orders.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderCommandController {
    private final CommandBus commandBus;

    public OrderCommandController(CommandBus commandBus) {
        this.commandBus = commandBus;
    }

    @PostMapping
    public ResponseEntity<Void> createOrder(@RequestBody CreateOrderRequest request) {
        CreateOrderCommand cmd = new CreateOrderCommand(request.customerName(), request.total());
        OrderId id = commandBus.send(cmd);
        return ResponseEntity.created(URI.create("/api/orders/" + id.asUuid())).build();
    }
}
