package pl.vistula.shop.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.vistula.shop.service.Dtos.OrderDto;
import pl.vistula.shop.service.Dtos.PlaceOrderRequest;
import pl.vistula.shop.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto place(@Valid @RequestBody PlaceOrderRequest request) {
        return service.placeOrder(request);
    }

    @GetMapping("/orders/{id}")
    public OrderDto get(@PathVariable Long id) {
        return service.getOrder(id);
    }

    @GetMapping("/customers/{id}/orders")
    public List<OrderDto> ofCustomer(@PathVariable Long id) {
        return service.ordersOfCustomer(id);
    }
}
