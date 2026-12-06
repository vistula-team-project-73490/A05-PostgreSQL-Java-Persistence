package pl.vistula.shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import pl.vistula.shop.domain.Product;
import pl.vistula.shop.repository.ProductRepository;
import pl.vistula.shop.service.Dtos.PriceChangeRequest;
import pl.vistula.shop.service.Dtos.ProductDto;
import pl.vistula.shop.service.ProductService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OptimisticLockingTest extends IntegrationTest {

    @Autowired ProductRepository products;
    @Autowired ProductService service;

    @Test
    void secondWriterWithStaleCopyIsRejected() {
        // two users load the same product (each findById runs in its own transaction)
        Product alice = products.findById(10L).orElseThrow();
        Product bob = products.findById(10L).orElseThrow();

        alice.setPrice(new BigDecimal("111.00"));
        products.save(alice);                               // UPDATE ... WHERE version = v -> ok, v+1

        bob.setPrice(new BigDecimal("222.00"));
        assertThatThrownBy(() -> products.save(bob))        // still has version v -> 0 rows -> conflict
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

        assertThat(products.findById(10L).orElseThrow().getPrice()).isEqualByComparingTo("111.00");
    }

    @Test
    void serviceRejectsStaleVersionFromClient() {
        ProductDto current = service.get(11L);
        ProductDto updated = service.changePrice(11L, new PriceChangeRequest(new BigDecimal("50.00"), current.version()));
        assertThat(updated.version()).isEqualTo(current.version() + 1);

        assertThatThrownBy(() -> service.changePrice(11L,
                new PriceChangeRequest(new BigDecimal("60.00"), current.version())))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }
}
