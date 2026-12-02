package vn.lab11.bookstore.shop;

import java.time.LocalDateTime;
import java.util.List;
import javax.money.MonetaryAmount;
import org.salespointframework.order.Order;

public record Receipt(String id, LocalDateTime date, String status, MonetaryAmount total, List<Line> lines) {
    static Receipt from(Order order) {
        return new Receipt(order.getId().toString(), order.getDateCreated(),
                order.isCompleted() ? "Đã hoàn tất" : order.getOrderStatus().name(), order.getTotal(),
                order.getOrderLines().stream()
                        .map(line -> new Line(line.getProductName(), line.getQuantity().getAmount().intValueExact(),
                                line.getPrice()))
                        .toList());
    }

    public record Line(String title, int quantity, MonetaryAmount price) {}
}