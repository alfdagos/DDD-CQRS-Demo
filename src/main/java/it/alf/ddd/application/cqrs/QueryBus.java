package it.alf.ddd.application.cqrs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * Simple in-memory QueryBus that routes queries to their handlers.
 */
@Component
public class QueryBus {
    private final Map<Class<?>, QueryHandler<?, ?>> handlers = new HashMap<>();

    public QueryBus(List<QueryHandler<?, ?>> handlerList) {
        for (QueryHandler<?, ?> h : handlerList) {
            handlers.put(h.queryType(), h);
        }
    }

    @SuppressWarnings("unchecked")
    public <Q, R> R send(Q query) {
        QueryHandler<Q, R> handler = (QueryHandler<Q, R>) handlers.get(query.getClass());
        if (handler == null) {
            throw new IllegalStateException("No query handler for query type: " + query.getClass());
        }
        return handler.handle(query);
    }
}
