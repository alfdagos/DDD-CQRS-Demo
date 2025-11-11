package it.alf.ddd.interfaces.mapper;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import it.alf.ddd.domain.model.Order;
import it.alf.ddd.domain.model.OrderId;
import it.alf.ddd.interfaces.dto.OrderDto;

class OrderMapperTest {

    @Test
    void toDto_mapsFieldsCorrectly() {
        UUID uuid = UUID.fromString("11111111-2222-3333-4444-555555555555");
        Instant created = Instant.parse("2020-01-01T10:00:00Z");
        OrderId id = OrderId.of(uuid);
        Order order = Order.reconstitute(id, "Bob", 50.0, created);

        OrderMapper mapper = new OrderMapper();
        OrderDto dto = mapper.toDto(order);

        assertEquals(uuid, dto.id());
        assertEquals("Bob", dto.customerName());
        assertEquals(50.0, dto.total());
        assertEquals(created, dto.createdAt());
    }
}
