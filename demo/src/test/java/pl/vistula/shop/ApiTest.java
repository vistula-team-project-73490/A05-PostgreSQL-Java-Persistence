package pl.vistula.shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ApiTest extends IntegrationTest {

    @Autowired MockMvc mvc;

    @Test
    void placeOrderReturns201WithItems() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 3, "items": [{"productId": 7, "quantity": 1}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(3))
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void outOfStockReturns409() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 3, "items": [{"productId": 8, "quantity": 999999}]}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidRequestReturns400() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 3, "items": []}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingOrderReturns404() throws Exception {
        mvc.perform(get("/api/orders/999999")).andExpect(status().isNotFound());
    }

    @Test
    void staleVersionReturns409() throws Exception {
        mvc.perform(put("/api/products/12/price").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"price": 10.00, "version": 12345}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void reportsAndPagingWork() throws Exception {
        mvc.perform(get("/api/reports/revenue-by-category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
        mvc.perform(get("/api/products").param("category", "books").param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3));
    }
}
