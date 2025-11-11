package it.alf.ddd.application.command;

import org.springframework.stereotype.Service;

import it.alf.ddd.application.cqrs.CommandHandler;
import it.alf.ddd.domain.model.Order;
import it.alf.ddd.domain.model.OrderId;
import it.alf.ddd.domain.repository.OrderRepository;

/**
 * Command handler responsible for creating orders.
 */
@Service
public class CreateOrderHandler implements CommandHandler<CreateOrderCommand, OrderId> {
    private final OrderRepository repository;

    public CreateOrderHandler(OrderRepository repository) {
        this.repository = repository;
    }

    /**
     * Handle the CreateOrderCommand and persist the aggregate.
     * @return the generated OrderId
     */
    @Override
    public OrderId handle(CreateOrderCommand command) {
        OrderId id = OrderId.newId();
        Order order = Order.create(id, command.customerName(), command.total());
        repository.save(order);
        // domain events could be published here
        return id;
    }

    @Override
    public Class<?> commandType() {
        return CreateOrderCommand.class;
    }
}
