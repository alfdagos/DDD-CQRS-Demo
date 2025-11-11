package it.alf.ddd.application.cqrs;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class QueryBusTest {

    static final class DummyQuery {
        final int n;
        DummyQuery(int n) { this.n = n; }
    }

    static final class DummyHandler implements QueryHandler<DummyQuery, Integer> {
        @Override
        public Integer handle(DummyQuery query) {
            return query.n * 2;
        }

        @Override
        public Class<?> queryType() {
            return DummyQuery.class;
        }
    }

    @Test
    void send_routesToHandler() {
        QueryBus bus = new QueryBus(List.of(new DummyHandler()));
        Integer r = bus.send(new DummyQuery(3));
        assertEquals(6, r);
    }

    @Test
    void send_withoutHandler_throws() {
        QueryBus bus = new QueryBus(List.of());
        assertThrows(IllegalStateException.class, () -> bus.send(new DummyQuery(1)));
    }
}
