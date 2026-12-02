package vn.lab11.bookstore.shop;

import java.util.Comparator;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.Order.OrderIdentifier;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

import vn.lab11.bookstore.catalog.BookCatalog;

@Controller
class ShopController {
    private static final String CART = Cart.class.getName();
    private final BookCatalog catalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final OrderManagement<Order> orders;
    private final Checkout checkout;

    ShopController(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory,
            OrderManagement<Order> orders, Checkout checkout) {
        this.catalog = catalog;
        this.inventory = inventory;
        this.orders = orders;
        this.checkout = checkout;
    }

    @GetMapping("/cart")
    String cart(HttpServletRequest request, HttpSession session, Model model) {
        synchronized (WebUtils.getSessionMutex(session)) {
            var cart = sessionCart(session);
            model.addAttribute("items", cart.stream().toList());
            model.addAttribute("total", cart.getPrice());
            model.addAttribute("count", cart.getNumberOfItems());
            model.addAttribute("signedIn", request.getUserPrincipal() != null);
        }
        return "cart";
    }

    @PostMapping("/cart/add")
    String add(@RequestParam String id, @RequestParam(defaultValue = "1") int quantity,
            HttpSession session, RedirectAttributes flash) {
        var book = catalog.findById(ProductIdentifier.of(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        synchronized (WebUtils.getSessionMutex(session)) {
            var cart = sessionCart(session);
            if (quantity < 1 || quantity > 99 || inventory.findByProduct(book)
                    .filter(item -> item.hasSufficientQuantity(cart.getQuantity(book).add(Quantity.of(quantity))))
                    .isEmpty()) {
                flash.addFlashAttribute("errorMessage", "Số lượng yêu cầu vượt mức có thể thêm vào giỏ.");
            } else {
                cart.addOrUpdateItem(book, quantity);
                flash.addFlashAttribute("message", "Đã thêm sách vào giỏ.");
            }
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    String remove(@RequestParam String line, HttpSession session) {
        synchronized (WebUtils.getSessionMutex(session)) {
            sessionCart(session).removeItem(line);
        }
        return "redirect:/cart";
    }

    @GetMapping("/login")
    String login(HttpServletRequest request) {
        return request.getUserPrincipal() == null ? "login" : "redirect:/orders";
    }

    @GetMapping("/checkout")
    String confirmCheckout() {
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    String place(@LoggedIn UserAccount buyer, HttpSession session, RedirectAttributes flash) {
        synchronized (WebUtils.getSessionMutex(session)) {
            var cart = sessionCart(session);
            if (cart.isEmpty()) {
                flash.addFlashAttribute("errorMessage", "Hãy thêm sách vào giỏ trước khi xác nhận.");
                return "redirect:/cart";
            }
            try {
                var order = checkout.place(cart, buyer);
                cart.clear();
                flash.addFlashAttribute("message", "Đã hoàn tất đơn và cập nhật tồn kho.");
                return "redirect:/orders/" + order.getId();
            } catch (OrderCompletionFailure failure) {
                flash.addFlashAttribute("errorMessage", "Tồn kho đã thay đổi. Hãy kiểm tra lại giỏ sách.");
                return "redirect:/cart";
            }
        }
    }

    @GetMapping("/orders")
    @Transactional(readOnly = true)
    String orders(@LoggedIn UserAccount buyer, Model model) {
        var history = orders.findBy(buyer).stream()
                .map(Receipt::from)
                .sorted(Comparator.comparing(Receipt::date).reversed())
                .toList();
        model.addAttribute("orders", history);
        return "orders";
    }

    @GetMapping("/orders/{id}")
    @Transactional(readOnly = true)
    String order(@PathVariable String id, @LoggedIn UserAccount buyer, Model model) {
        var order = orders.get(OrderIdentifier.of(id))
                .filter(candidate -> candidate.getUserAccountIdentifier().equals(buyer.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("order", Receipt.from(order));
        return "order";
    }

    private Cart sessionCart(HttpSession session) {
        if (session.getAttribute(CART) instanceof Cart cart) {
            return cart;
        }
        var cart = new Cart();
        session.setAttribute(CART, cart);
        return cart;
    }
}
