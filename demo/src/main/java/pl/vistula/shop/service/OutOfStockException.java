package pl.vistula.shop.service;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(Long productId, int requested) {
        super("Not enough stock for product " + productId + " (requested " + requested + ")");
    }
}
