package pl.vistula.shop.web;

import org.springframework.web.bind.annotation.*;
import pl.vistula.shop.service.DemoService;
import pl.vistula.shop.service.DemoService.BatchResult;
import pl.vistula.shop.service.DemoService.QueryCount;

import java.util.List;

/** Endpoints used only for the live demonstration. */
@RestController
@RequestMapping("/api/demo")
public class DemoController {

    private final DemoService demo;

    public DemoController(DemoService demo) {
        this.demo = demo;
    }

    @GetMapping("/n-plus-one")
    public List<QueryCount> nPlusOne(@RequestParam(defaultValue = "1") Long customerId) {
        return List.of(demo.naive(customerId), demo.fetchJoin(customerId));
    }

    @PostMapping("/batch")
    public BatchResult batch(@RequestParam(defaultValue = "5000") int rows) {
        return demo.batchInsert(Math.min(rows, 50_000));
    }
}
