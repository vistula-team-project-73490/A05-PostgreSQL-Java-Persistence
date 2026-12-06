package pl.vistula.shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import pl.vistula.shop.repository.OrderRepository;
import pl.vistula.shop.repository.ProductRepository;
import pl.vistula.shop.service.Dtos.OrderDto;
import pl.vistula.shop.service.Dtos.OrderLineRequest;
import pl.vistula.shop.service.Dtos.PlaceOrderRequest;
import pl.vistula.shop.service.NotFoundException;
import pl.vistula.shop.service.OrderService;
import pl.vistula.shop.service.OutOfStockException;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderServiceTest extends IntegrationTest {

    @Autowired OrderService service;
    @Autowired ProductRepository products;
    @Autowired OrderRepository orders;

    @Test
    void placeOrderStoresItemsTotalAndDecrementsStock() {
        int stock3 = products.findById(3L).orElseThrow().getStock();
        int stock4 = products.findById(4L).orElseThrow().getStock();

        OrderDto order = service.placeOrder(new PlaceOrderRequest(2L,
                List.of(new OrderLineRequest(4L, 1), new OrderLineRequest(3L, 2))));

        assertThat(order.id()).isNotNull();
        assertThat(order.items()).hasSize(2);
        BigDecimal expected = order.items().stream()
                .map(i -> i.unitPrice().multiply(BigDecimal.valueOf(i.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(order.total()).isEqualByComparingTo(expected);
        assertThat(products.findById(3L).orElseThrow().getStock()).isEqualTo(stock3 - 2);
        assertThat(products.findById(4L).orElseThrow().getStock()).isEqualTo(stock4 - 1);
        assertThat(service.getOrder(order.id()).items()).hasSize(2);
    }

    @Test
    void outOfStockRollsBackTheWholeTransaction() {
        int stock5 = products.findById(5L).orElseThrow().getStock();
        long ordersBefore = orders.count();

        // product 5 is decremented first, then product 6 fails -> everything must be undone
        assertThatThrownBy(() -> service.placeOrder(new PlaceOrderRequest(1L,
                List.of(new OrderLineRequest(5L, 1), new OrderLineRequest(6L, 1_000_000)))))
                .isInstanceOf(OutOfStockException.class);

        assertThat(products.findById(5L).orElseThrow().getStock()).isEqualTo(stock5);
        assertThat(orders.count()).isEqualTo(ordersBefore);
    }

    @Test
    void unknownCustomerOrProductIsRejected() {
        assertThatThrownBy(() -> service.placeOrder(new PlaceOrderRequest(9999L,
                List.of(new OrderLineRequest(1L, 1))))).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.placeOrder(new PlaceOrderRequest(1L,
                List.of(new OrderLineRequest(9999L, 1))))).isInstanceOf(NotFoundException.class);
    }
}
