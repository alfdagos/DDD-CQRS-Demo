package it.alf.ddd.domain;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import it.alf.ddd.domain.model.Order;
import it.alf.ddd.domain.model.OrderId;

class OrderTest {

    @Test
    void create_recordsEventAndPullClears() {
        OrderId id = OrderId.newId();
        Order o = Order.create(id, "C", 12.3);
        List<Object> events = o.pullDomainEvents();
        assertNotNull(events);
        assertTrue(events.size() >= 1);

        // after pull, events should be cleared
        List<Object> again = o.pullDomainEvents();
        assertEquals(0, again.size());
    }

    @Test
    void reconstitute_setsFields() {
        Instant t = Instant.now();
        OrderId id = OrderId.newId();
        Order o = Order.reconstitute(id, "D", 5.0, t);
        assertEquals(id, o.id());
        assertEquals("D", o.customerName());
        assertEquals(5.0, o.total());
        assertEquals(t, o.createdAt());
    }
}
