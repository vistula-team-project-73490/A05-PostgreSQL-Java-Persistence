package pl.vistula.shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import pl.vistula.shop.repository.CustomerRepository;
import pl.vistula.shop.repository.OrderRepository;
import pl.vistula.shop.repository.ProductRepository;

import static org.assertj.core.api.Assertions.assertThat;

class SchemaAndMappingTest extends IntegrationTest {

    @Autowired JdbcTemplate jdbc;
    @Autowired CustomerRepository customers;
    @Autowired ProductRepository products;
    @Autowired OrderRepository orders;

    @Test
    void flywayAppliedAllMigrations() {
        // the context started, so ddl-auto=validate also confirmed that entities match the schema
        Integer applied = jdbc.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE success", Integer.class);
        assertThat(applied).isEqualTo(3);
    }

    @Test
    void seedDataIsLoaded() {
        assertThat(customers.count()).isEqualTo(30);
        assertThat(products.count()).isEqualTo(24);
        assertThat(orders.count()).isGreaterThanOrEqualTo(300);
    }

    @Test
    void derivedQueriesWork() {
        assertThat(customers.findByEmail("customer1@example.com")).isPresent();
        assertThat(customers.findByCityOrderByNameAsc("Warsaw")).isNotEmpty()
                .allSatisfy(c -> assertThat(c.getCity()).isEqualTo("Warsaw"));
    }

    @Test
    void databaseEnforcesCheckConstraint() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                jdbc.update("UPDATE products SET stock = -1 WHERE id = 1"))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
