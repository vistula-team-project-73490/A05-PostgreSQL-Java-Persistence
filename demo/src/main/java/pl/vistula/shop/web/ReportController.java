package pl.vistula.shop.web;

import org.springframework.web.bind.annotation.*;
import pl.vistula.shop.jdbc.SalesReportDao;
import pl.vistula.shop.jdbc.SalesReportDao.CategoryRevenue;
import pl.vistula.shop.jdbc.SalesReportDao.TopCustomer;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final SalesReportDao dao;

    public ReportController(SalesReportDao dao) {
        this.dao = dao;
    }

    @GetMapping("/revenue-by-category")
    public List<CategoryRevenue> revenueByCategory() {
        return dao.revenueByCategory();
    }

    @GetMapping("/top-customers")
    public List<TopCustomer> topCustomers(@RequestParam(defaultValue = "5") int limit) {
        return dao.topCustomers(Math.min(limit, 100));
    }
}
