package pl.vistula.shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import pl.vistula.shop.service.DemoService;
import pl.vistula.shop.service.DemoService.QueryCount;

import static org.assertj.core.api.Assertions.assertThat;

class NPlusOneTest extends IntegrationTest {

    @Autowired DemoService demo;

    @Test
    void lazyLoadingInALoopIssuesOneQueryPerOrder() {
        QueryCount naive = demo.naive(1L);
        QueryCount fetched = demo.fetchJoin(1L);

        assertThat(naive.orders()).isGreaterThan(1);
        assertThat(fetched.orders()).isEqualTo(naive.orders());
        assertThat(fetched.itemsLoaded()).isEqualTo(naive.itemsLoaded());

        assertThat(naive.sqlStatements()).isGreaterThan(naive.orders());   // 1 + N (+ products)
        assertThat(fetched.sqlStatements()).isEqualTo(1);                  // a single JOIN
    }
}
