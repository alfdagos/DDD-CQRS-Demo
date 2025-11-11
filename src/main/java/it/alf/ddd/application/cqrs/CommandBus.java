package it.alf.ddd.application.cqrs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * Simple in-memory CommandBus that routes commands to their handlers.
 */
@Component
public class CommandBus {
    private final Map<Class<?>, CommandHandler<?, ?>> handlers = new HashMap<>();

    public CommandBus(List<CommandHandler<?, ?>> handlerList) {
        for (CommandHandler<?, ?> h : handlerList) {
            handlers.put(h.commandType(), h);
        }
    }

    @SuppressWarnings("unchecked")
    public <C, R> R send(C command) {
        CommandHandler<C, R> handler = (CommandHandler<C, R>) handlers.get(command.getClass());
        if (handler == null) {
            throw new IllegalStateException("No command handler for command type: " + command.getClass());
        }
        return handler.handle(command);
    }
}
