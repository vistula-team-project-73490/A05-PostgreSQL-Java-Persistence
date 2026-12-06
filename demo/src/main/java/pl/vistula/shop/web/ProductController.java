package pl.vistula.shop.web;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import pl.vistula.shop.service.Dtos.PriceChangeRequest;
import pl.vistula.shop.service.Dtos.ProductDto;
import pl.vistula.shop.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public Page<ProductDto> list(@RequestParam(required = false) String category,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size) {
        return service.list(category, page, size);
    }

    @GetMapping("/{id}")
    public ProductDto get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}/price")
    public ProductDto changePrice(@PathVariable Long id, @Valid @RequestBody PriceChangeRequest request) {
        return service.changePrice(id, request);
    }
}
