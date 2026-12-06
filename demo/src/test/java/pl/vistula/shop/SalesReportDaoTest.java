package pl.vistula.shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import pl.vistula.shop.jdbc.SalesReportDao;
import pl.vistula.shop.jdbc.SalesReportDao.CategoryRevenue;
import pl.vistula.shop.jdbc.SalesReportDao.TopCustomer;
import pl.vistula.shop.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class SalesReportDaoTest extends IntegrationTest {

    @Autowired SalesReportDao dao;
    @Autowired OrderRepository orders;
    @Autowired JdbcTemplate jdbc;

    @Test
    void nativeReportMatchesJpqlAggregate() {
        List<CategoryRevenue> report = dao.revenueByCategory();
        BigDecimal sum = report.stream().map(CategoryRevenue::revenue).reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(report).hasSize(4);
        assertThat(sum).isEqualByComparingTo(orders.totalRevenue());
        assertThat(report.stream().mapToDouble(r -> r.sharePct().doubleValue()).sum()).isCloseTo(100.0, within(0.5));
        assertThat(report.get(0).revenue()).isGreaterThanOrEqualTo(report.get(1).revenue());
    }

    @Test
    void topCustomersAreRankedWithWindowFunctions() {
        List<TopCustomer> top = dao.topCustomers(5);
        assertThat(top).hasSize(5);
        assertThat(top.get(0).overallRank()).isEqualTo(1);
        assertThat(top.get(0).cityRank()).isEqualTo(1);
        for (int i = 1; i < top.size(); i++) {
            assertThat(top.get(i).spent()).isLessThanOrEqualTo(top.get(i - 1).spent());
        }
    }

    @Test
    void jdbcBatchInsertsAllRowsInOneTransaction() {
        Integer before = jdbc.queryForObject("SELECT count(*) FROM event_log", Integer.class);
        int inserted = dao.insertEventsBatch(List.of("a", "b", "c"));
        Integer after = jdbc.queryForObject("SELECT count(*) FROM event_log", Integer.class);
        assertThat(inserted).isEqualTo(3);
        assertThat(after - before).isEqualTo(3);
    }
}
