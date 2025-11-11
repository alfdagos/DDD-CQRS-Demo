package it.alf.ddd.application.cqrs;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class CommandBusTest {

    static final class DummyCommand {
        final String payload;
        DummyCommand(String payload) { this.payload = payload; }
    }

    static final class DummyHandler implements CommandHandler<DummyCommand, String> {
        @Override
        public String handle(DummyCommand command) {
            return "handled:" + command.payload;
        }

        @Override
        public Class<?> commandType() {
            return DummyCommand.class;
        }
    }

    @Test
    void send_routesToHandler() {
        CommandBus bus = new CommandBus(List.of(new DummyHandler()));
        String result = bus.send(new DummyCommand("x"));
        assertEquals("handled:x", result);
    }

    @Test
    void send_withoutHandler_throws() {
        CommandBus bus = new CommandBus(List.of());
        assertThrows(IllegalStateException.class, () -> bus.send(new DummyCommand("x")));
    }
}
