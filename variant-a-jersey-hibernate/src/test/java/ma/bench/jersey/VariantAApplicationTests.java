package ma.bench.jersey;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class VariantAApplicationTests {
    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldExposeJerseyEndpoints() {
        ResponseEntity<Map> catResp = restTemplate.postForEntity("/categories",
                Map.of("code", "CAT-J1", "name", "JerseyCat"), Map.class);
        assertEquals(200, catResp.getStatusCode().value());

        ResponseEntity<Map> itemResp = restTemplate.postForEntity("/items",
                Map.of("sku", "SKU-J1", "name", "JerseyItem", "price", 15.5, "stock", 5, "categoryId", 1), Map.class);
        assertEquals(200, itemResp.getStatusCode().value());

        ResponseEntity<String> listResp = restTemplate.getForEntity("/categories/1/items", String.class);
        assertTrue(listResp.getBody().contains("SKU-J1"));
    }
}
