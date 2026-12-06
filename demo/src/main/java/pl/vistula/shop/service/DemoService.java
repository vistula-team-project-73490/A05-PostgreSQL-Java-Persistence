package pl.vistula.shop.service;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.vistula.shop.domain.CustomerOrder;
import pl.vistula.shop.domain.EventLog;
import pl.vistula.shop.jdbc.SalesReportDao;
import pl.vistula.shop.repository.EventLogRepository;
import pl.vistula.shop.repository.OrderRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/** Measurements shown live in the presentation (N+1 problem, batch inserts). */
@Service
public class DemoService {

    public record QueryCount(String strategy, int orders, int itemsLoaded, long sqlStatements) { }

    public record BatchResult(int rows, long jdbcBatchMillis, long jpaSaveAllMillis) { }

    private final OrderRepository orders;
    private final EventLogRepository events;
    private final SalesReportDao dao;
    private final Statistics stats;

    public DemoService(OrderRepository orders, EventLogRepository events, SalesReportDao dao,
                       EntityManagerFactory emf) {
        this.orders = orders;
        this.events = events;
        this.dao = dao;
        this.stats = emf.unwrap(SessionFactory.class).getStatistics();
    }

    /** Lazy loading in a loop: 1 query for the orders + 1 per order for its items + products. */
    @Transactional(readOnly = true)
    public QueryCount naive(Long customerId) {
        stats.clear();
        List<CustomerOrder> list = orders.findByCustomerId(customerId);
        int items = 0;
        for (CustomerOrder o : list) {
            items += o.getItems().size();                         // triggers SELECT ... items
            o.getItems().forEach(i -> i.getProduct().getName());  // triggers SELECT ... product
        }
        return new QueryCount("lazy loading (N+1)", list.size(), items, stats.getPrepareStatementCount());
    }

    /** JOIN FETCH: everything in a single SQL statement. */
    @Transactional(readOnly = true)
    public QueryCount fetchJoin(Long customerId) {
        stats.clear();
        List<CustomerOrder> list = orders.findWithItemsByCustomerId(customerId);
        int items = 0;
        for (CustomerOrder o : list) {
            items += o.getItems().size();
            o.getItems().forEach(i -> i.getProduct().getName());
        }
        return new QueryCount("join fetch", list.size(), items, stats.getPrepareStatementCount());
    }

    /**
     * JDBC batch vs JPA saveAll. With IDENTITY ids Hibernate must run one INSERT per entity
     * to learn the generated id, so it cannot batch - plain JDBC can.
     */
    public BatchResult batchInsert(int rows) {
        List<String> messages = IntStream.range(0, rows).mapToObj(i -> "jdbc event " + i).toList();
        long t0 = System.nanoTime();
        dao.insertEventsBatch(messages);
        long jdbcMs = (System.nanoTime() - t0) / 1_000_000;

        List<EventLog> entities = new ArrayList<>(rows);
        for (int i = 0; i < rows; i++) entities.add(new EventLog("jpa event " + i));
        long t1 = System.nanoTime();
        events.saveAll(entities);          // saveAll is @Transactional: one transaction
        long jpaMs = (System.nanoTime() - t1) / 1_000_000;

        return new BatchResult(rows, jdbcMs, jpaMs);
    }
}
