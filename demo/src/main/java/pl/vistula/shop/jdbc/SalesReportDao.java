package pl.vistula.shop.jdbc;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Plain JDBC: no ORM, full control over SQL. Good for reports that use
 * PostgreSQL features (CTEs, window functions) and for bulk writes.
 * Connections come from the HikariCP pool behind the DataSource.
 */
@Repository
public class SalesReportDao {

    public record CategoryRevenue(String category, BigDecimal revenue, BigDecimal sharePct) { }

    public record TopCustomer(long id, String name, String city, BigDecimal spent,
                              int overallRank, int cityRank) { }

    private static final String REVENUE_BY_CATEGORY = """
            WITH line AS (
                SELECT p.category, i.quantity * i.unit_price AS amount
                FROM order_items i
                JOIN products p ON p.id = i.product_id
            )
            SELECT category,
                   SUM(amount) AS revenue,
                   ROUND(100 * SUM(amount) / SUM(SUM(amount)) OVER (), 1) AS share_pct
            FROM line
            GROUP BY category
            ORDER BY revenue DESC
            """;

    private static final String TOP_CUSTOMERS = """
            SELECT c.id, c.name, c.city, SUM(o.total) AS spent,
                   RANK() OVER (ORDER BY SUM(o.total) DESC)                      AS overall_rank,
                   RANK() OVER (PARTITION BY c.city ORDER BY SUM(o.total) DESC)  AS city_rank
            FROM customers c
            JOIN orders o ON o.customer_id = c.id
            WHERE o.status <> 'CANCELLED'
            GROUP BY c.id, c.name, c.city
            ORDER BY spent DESC, c.id
            LIMIT ?
            """;

    private final DataSource dataSource;

    public SalesReportDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<CategoryRevenue> revenueByCategory() {
        // try-with-resources closes ResultSet, Statement and Connection (returns it to the pool)
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(REVENUE_BY_CATEGORY);
             ResultSet rs = ps.executeQuery()) {
            List<CategoryRevenue> result = new ArrayList<>();
            while (rs.next()) {
                result.add(new CategoryRevenue(rs.getString("category"),
                        rs.getBigDecimal("revenue"), rs.getBigDecimal("share_pct")));
            }
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Revenue report failed", e);
        }
    }

    public List<TopCustomer> topCustomers(int limit) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(TOP_CUSTOMERS)) {
            ps.setInt(1, limit);                       // bound parameter: no SQL injection
            try (ResultSet rs = ps.executeQuery()) {
                List<TopCustomer> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new TopCustomer(rs.getLong("id"), rs.getString("name"),
                            rs.getString("city"), rs.getBigDecimal("spent"),
                            rs.getInt("overall_rank"), rs.getInt("city_rank")));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Top customers report failed", e);
        }
    }

    /** JDBC batch insert inside one manual transaction. Returns the number of inserted rows. */
    public int insertEventsBatch(List<String> messages) {
        String sql = "INSERT INTO event_log (message) VALUES (?)";
        try (Connection con = dataSource.getConnection()) {
            boolean oldAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);                  // start a transaction
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                int count = 0;
                for (String m : messages) {
                    ps.setString(1, m);
                    ps.addBatch();
                    if (++count % 1000 == 0) ps.executeBatch();   // send in chunks
                }
                ps.executeBatch();
                con.commit();
                return count;
            } catch (SQLException e) {
                con.rollback();                        // all or nothing
                throw e;
            } finally {
                con.setAutoCommit(oldAutoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Batch insert failed", e);
        }
    }
}
