package pl.vistula.shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.vistula.shop.domain.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByCategory(String category, Pageable pageable);

    /**
     * Atomic "check and decrement" in ONE statement: two concurrent orders can never
     * both take the last item. Returns the number of updated rows (0 = not enough stock).
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
           update Product p
              set p.stock = p.stock - :qty, p.version = p.version + 1
            where p.id = :id and p.stock >= :qty
           """)
    int decrementStock(@Param("id") Long id, @Param("qty") int qty);
}
