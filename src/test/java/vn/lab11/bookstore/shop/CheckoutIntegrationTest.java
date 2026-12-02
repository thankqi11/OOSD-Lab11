package vn.lab11.bookstore.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import vn.lab11.bookstore.catalog.Book;
import vn.lab11.bookstore.catalog.BookCatalog;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:checkout-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CheckoutIntegrationTest {
    @Autowired Checkout checkout;
    @Autowired BookCatalog catalog;
    @Autowired UniqueInventory<UniqueInventoryItem> inventory;
    @Autowired OrderManagement<Order> orders;
    @Autowired UserAccountManagement accounts;

    @Test
    void salespointCompletesOrderAndDeductsStockExactlyOnce() {
        var buyer = accounts.findByUsername("docgia").orElseThrow();
        var book = catalog.findByName("Clean Code").stream().findFirst().orElseThrow();
        int before = stockOf(book);
        var cart = new Cart();
        cart.addOrUpdateItem(book, 2);

        var order = checkout.place(cart, buyer);

        assertThat(orders.get(order.getId()).orElseThrow().isCompleted()).isTrue();
        assertThat(order.getTotal().getNumber().intValueExact()).isEqualTo(64);
        assertThat(stockOf(book)).isEqualTo(before - 2);
    }

    @Test
    void insufficientStockRollsBackTheOrderAndEveryStockChange() {
        var buyer = accounts.findByUsername("docgia").orElseThrow();
        var available = catalog.findByName("Tôi tự học").stream().findFirst().orElseThrow();
        var unavailable = catalog.findByName("Deep Work").stream().findFirst().orElseThrow();
        int before = stockOf(available);
        long orderCount = orders.findBy(buyer).stream().count();
        var cart = new Cart();
        cart.addOrUpdateItem(available, 1);
        cart.addOrUpdateItem(unavailable, 1);

        assertThatThrownBy(() -> checkout.place(cart, buyer)).isInstanceOf(OrderCompletionFailure.class);

        assertThat(orders.findBy(buyer).stream().count()).isEqualTo(orderCount);
        assertThat(stockOf(available)).isEqualTo(before);
        assertThat(stockOf(unavailable)).isZero();
        assertThat(cart.getNumberOfItems()).isEqualTo(2);
    }

    private int stockOf(Book book) {
        return inventory.findByProduct(book).orElseThrow().getQuantity().getAmount().intValueExact();
    }
}