package it.alf.ddd.application.query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

import it.alf.ddd.domain.model.Order;
import it.alf.ddd.domain.model.OrderId;
import it.alf.ddd.domain.repository.OrderRepository;
import it.alf.ddd.interfaces.dto.OrderDto;
import it.alf.ddd.interfaces.mapper.OrderMapper;

class GetOrderHandlerTest {
    private OrderRepository repository;
    private OrderMapper mapper;
    private GetOrderHandler handler;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(OrderRepository.class);
        mapper = Mockito.mock(OrderMapper.class);
        handler = new GetOrderHandler(repository, mapper);
    }

    @Test
    void handle_returnsDtoWhenFound() {
        UUID uuid = UUID.randomUUID();
        OrderId id = OrderId.of(uuid);
        Instant now = Instant.now();
        Order order = Order.reconstitute(id, "Z", 9.9, now);

        when(repository.findById(id)).thenReturn(Optional.of(order));
        OrderDto dto = new OrderDto(uuid, "Z", 9.9, now);
        when(mapper.toDto(order)).thenReturn(dto);

        var opt = handler.handle(new GetOrderQuery(id));
        assertTrue(opt.isPresent());
        assertEquals(dto, opt.get());
    }
}
