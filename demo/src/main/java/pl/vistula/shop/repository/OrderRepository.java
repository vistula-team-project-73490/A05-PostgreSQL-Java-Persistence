package pl.vistula.shop.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.vistula.shop.domain.CustomerOrder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    /** Naive: items and customer are LAZY -> touching them later fires extra queries (N+1). */
    List<CustomerOrder> findByCustomerId(Long customerId);

    /** Fix 1: JPQL JOIN FETCH loads orders, customer, items and products in ONE query. */
    @Query("""
           select distinct o from CustomerOrder o
             join fetch o.customer
             join fetch o.items i
             join fetch i.product
            where o.customer.id = :customerId
            order by o.id
           """)
    List<CustomerOrder> findWithItemsByCustomerId(@Param("customerId") Long customerId);

    /** Fix 2: an entity graph declares what to fetch eagerly for this one query. */
    @EntityGraph(attributePaths = {"customer", "items", "items.product"})
    @Query("select o from CustomerOrder o where o.id = :id")
    Optional<CustomerOrder> findDetailedById(@Param("id") Long id);

    /** JPQL aggregate - compared in tests with the native SQL report. */
    @Query("select sum(i.quantity * i.unitPrice) from OrderItem i")
    BigDecimal totalRevenue();
}
