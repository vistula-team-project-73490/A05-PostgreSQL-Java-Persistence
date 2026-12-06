package pl.vistula.shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.vistula.shop.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Derived queries: Spring Data generates the JPQL from the method name
    Optional<Customer> findByEmail(String email);

    List<Customer> findByCityOrderByNameAsc(String city);
}
