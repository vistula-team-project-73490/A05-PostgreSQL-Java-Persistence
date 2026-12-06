package pl.vistula.shop.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.vistula.shop.domain.Product;
import pl.vistula.shop.repository.ProductRepository;
import pl.vistula.shop.service.Dtos.PriceChangeRequest;
import pl.vistula.shop.service.Dtos.ProductDto;

@Service
public class ProductService {

    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    @Transactional(readOnly = true)
    public Page<ProductDto> list(String category, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));
        Page<Product> result = (category == null)
                ? products.findAll(pageable)
                : products.findByCategory(category, pageable);
        return result.map(ProductDto::of);
    }

    @Transactional(readOnly = true)
    public ProductDto get(Long id) {
        return products.findById(id).map(ProductDto::of)
                .orElseThrow(() -> new NotFoundException("Product", id));
    }

    /**
     * Optimistic locking: the client sends the version it read. If somebody changed the
     * product in the meantime, the versions differ and the update is rejected (HTTP 409).
     */
    @Transactional
    public ProductDto changePrice(Long id, PriceChangeRequest request) {
        Product product = products.findById(id).orElseThrow(() -> new NotFoundException("Product", id));
        if (product.getVersion() != request.version()) {
            throw new ObjectOptimisticLockingFailureException(Product.class, id);
        }
        product.setPrice(request.price());   // no save() needed: dirty checking at commit
        products.flush();                    // run the UPDATE now so the new version is returned
        return ProductDto.of(product);
    }
}
