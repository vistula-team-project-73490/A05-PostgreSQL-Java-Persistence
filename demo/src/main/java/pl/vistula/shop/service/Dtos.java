package pl.vistula.shop.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import pl.vistula.shop.domain.CustomerOrder;
import pl.vistula.shop.domain.Product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Request/response records: the REST API never exposes JPA entities directly. */
public final class Dtos {

    private Dtos() { }

    public record OrderLineRequest(@NotNull Long productId, @Min(1) int quantity) { }

    public record PlaceOrderRequest(@NotNull Long customerId,
                                    @NotEmpty List<@Valid OrderLineRequest> items) { }

    public record PriceChangeRequest(@NotNull @DecimalMin("0.00") BigDecimal price,
                                     @NotNull Long version) { }

    public record ProductDto(Long id, String sku, String name, String category,
                             BigDecimal price, int stock, long version) {
        public static ProductDto of(Product p) {
            return new ProductDto(p.getId(), p.getSku(), p.getName(), p.getCategory(),
                    p.getPrice(), p.getStock(), p.getVersion());
        }
    }

    public record OrderLineDto(Long productId, String sku, String name, int quantity, BigDecimal unitPrice) { }

    public record OrderDto(Long id, Instant createdAt, String status, Long customerId, String customerName,
                           List<OrderLineDto> items, BigDecimal total) {
        public static OrderDto of(CustomerOrder o) {
            List<OrderLineDto> lines = o.getItems().stream()
                    .map(i -> new OrderLineDto(i.getProduct().getId(), i.getProduct().getSku(),
                            i.getProduct().getName(), i.getQuantity(), i.getUnitPrice()))
                    .toList();
            return new OrderDto(o.getId(), o.getCreatedAt(), o.getStatus().name(),
                    o.getCustomer().getId(), o.getCustomer().getName(), lines, o.getTotal());
        }
    }
}
