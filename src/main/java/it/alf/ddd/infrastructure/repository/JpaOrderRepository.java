package it.alf.ddd.infrastructure.repository;

import java.util.Optional;

import org.springframework.stereotype.Component;

import it.alf.ddd.domain.model.Order;
import it.alf.ddd.domain.model.OrderId;
import it.alf.ddd.domain.repository.OrderRepository;
import it.alf.ddd.infrastructure.persistence.OrderEntity;
/**
 * Adapter implementing domain repository using Spring Data JPA.
 */
@Component
public class JpaOrderRepository implements OrderRepository {
    private final SpringDataOrderRepository springRepo;

    public JpaOrderRepository(SpringDataOrderRepository springRepo) {
        this.springRepo = springRepo;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = toEntity(order);
        OrderEntity persisted = springRepo.save(entity);
        return toDomain(persisted);
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return springRepo.findById(id.asUuid()).map(this::toDomain);
    }

    private OrderEntity toEntity(Order o) {
        return new OrderEntity(o.id().asUuid(), o.customerName(), o.total(), o.createdAt());
    }

    private Order toDomain(OrderEntity e) {
        return Order.reconstitute(it.alf.ddd.domain.model.OrderId.of(e.getId()), e.getCustomerName(), e.getTotal(), e.getCreatedAt());
    }
}
