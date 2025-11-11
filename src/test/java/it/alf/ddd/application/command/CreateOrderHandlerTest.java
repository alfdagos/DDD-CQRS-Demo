package it.alf.ddd.application.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

import it.alf.ddd.domain.model.Order;
import it.alf.ddd.domain.repository.OrderRepository;

class CreateOrderHandlerTest {
    private OrderRepository repository;
    private CreateOrderHandler handler;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(OrderRepository.class);
        handler = new CreateOrderHandler(repository);
    }

    @Test
    void handle_createsAndSavesOrder() {
        CreateOrderCommand cmd = new CreateOrderCommand("Alice", 123.45);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        when(repository.save(captor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        var id = handler.handle(cmd);
        assertNotNull(id);

        Order saved = captor.getValue();
        assertEquals("Alice", saved.customerName());
        assertEquals(123.45, saved.total());
    }
}
