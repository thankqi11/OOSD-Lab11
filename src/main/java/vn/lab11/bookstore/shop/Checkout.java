package vn.lab11.bookstore.shop;

import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
class Checkout {
    private final OrderManagement<Order> orders;
    private final TransactionTemplate transaction;

    Checkout(OrderManagement<Order> orders, TransactionTemplate transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    // Keep the lock through commit so concurrent checkouts see the latest stock.
    synchronized Order place(Cart cart, UserAccount buyer) {
        return transaction.execute(status -> {
            var order = cart.createOrderFor(buyer);
            order.setPaymentMethod(Cash.CASH);
            if (!orders.payOrder(order)) {
                throw new IllegalStateException("A new cash order must accept payment.");
            }
            orders.completeOrder(order);
            return order;
        });
    }
}