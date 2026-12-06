package pl.vistula.shop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.vistula.shop.domain.Customer;
import pl.vistula.shop.domain.CustomerOrder;
import pl.vistula.shop.domain.Product;
import pl.vistula.shop.repository.CustomerRepository;
import pl.vistula.shop.repository.OrderRepository;
import pl.vistula.shop.repository.ProductRepository;
import pl.vistula.shop.service.Dtos.OrderDto;
import pl.vistula.shop.service.Dtos.OrderLineRequest;
import pl.vistula.shop.service.Dtos.PlaceOrderRequest;

import java.util.Comparator;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final CustomerRepository customers;

    public OrderService(OrderRepository orders, ProductRepository products, CustomerRepository customers) {
        this.orders = orders;
        this.products = products;
        this.customers = customers;
    }

    /**
     * One database transaction: stock updates + order + items commit together.
     * Any RuntimeException (e.g. OutOfStockException) rolls EVERYTHING back.
     */
    @Transactional
    public OrderDto placeOrder(PlaceOrderRequest request) {
        if (!customers.existsById(request.customerId())) {
            throw new NotFoundException("Customer", request.customerId());
        }

        // lock rows in a consistent order (by id) to avoid deadlocks between concurrent orders
        List<OrderLineRequest> lines = request.items().stream()
                .sorted(Comparator.comparing(OrderLineRequest::productId))
                .toList();

        for (OrderLineRequest line : lines) {
            if (products.decrementStock(line.productId(), line.quantity()) != 1) {
                if (!products.existsById(line.productId())) {
                    throw new NotFoundException("Product", line.productId());
                }
                throw new OutOfStockException(line.productId(), line.quantity());
            }
        }

        // loaded after the bulk updates (they clear the persistence context)
        Customer customer = customers.getReferenceById(request.customerId());
        CustomerOrder order = new CustomerOrder(customer);
        for (OrderLineRequest line : lines) {
            Product product = products.getReferenceById(line.productId());
            order.addItem(product, line.quantity());
        }
        orders.save(order);            // cascade = ALL also inserts the order items
        return OrderDto.of(order);
    }

    @Transactional(readOnly = true)
    public OrderDto getOrder(Long id) {
        return orders.findDetailedById(id)
                .map(OrderDto::of)
                .orElseThrow(() -> new NotFoundException("Order", id));
    }

    @Transactional(readOnly = true)
    public List<OrderDto> ordersOfCustomer(Long customerId) {
        if (!customers.existsById(customerId)) {
            throw new NotFoundException("Customer", customerId);
        }
        return orders.findWithItemsByCustomerId(customerId).stream().map(OrderDto::of).toList();
    }
}
