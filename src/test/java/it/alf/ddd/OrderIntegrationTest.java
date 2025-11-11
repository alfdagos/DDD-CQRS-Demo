package it.alf.ddd;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import it.alf.ddd.interfaces.dto.OrderDto;
import it.alf.ddd.interfaces.rest.CreateOrderRequest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class OrderIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    public void createAndGetOrder() {
        CreateOrderRequest req = new CreateOrderRequest("Bob", 50.0);
        ResponseEntity<Void> created = restTemplate.postForEntity("/api/orders", req, Void.class);
        assertThat(created.getStatusCode().is2xxSuccessful()).isTrue();

        // Location header contains the created resource path
        String loc = created.getHeaders().getLocation().toString();
        ResponseEntity<OrderDto> getResp = restTemplate.getForEntity(loc, OrderDto.class);
        assertThat(getResp.getStatusCode().is2xxSuccessful()).isTrue();
        OrderDto dto = getResp.getBody();
        assertThat(dto).isNotNull();
        assertThat(dto.customerName()).isEqualTo("Bob");
        assertThat(dto.total()).isEqualTo(50.0);
    }
}
