package it.alf.ddd.application.query;

import java.util.Optional;

import org.springframework.stereotype.Service;

import it.alf.ddd.application.cqrs.QueryHandler;
import it.alf.ddd.domain.repository.OrderRepository;
import it.alf.ddd.interfaces.dto.OrderDto;
import it.alf.ddd.interfaces.mapper.OrderMapper;

/**
 * Query handler responsible for retrieving order state.
 */
@Service
public class GetOrderHandler implements QueryHandler<GetOrderQuery, Optional<OrderDto>> {
    private final OrderRepository repository;
    private final OrderMapper mapper;

    public GetOrderHandler(OrderRepository repository, OrderMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<OrderDto> handle(GetOrderQuery query) {
        return repository.findById(query.orderId()).map(mapper::toDto);
    }

    @Override
    public Class<?> queryType() {
        return GetOrderQuery.class;
    }
}
