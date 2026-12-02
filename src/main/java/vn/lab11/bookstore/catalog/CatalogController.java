package vn.lab11.bookstore.catalog;

import java.util.List;
import java.util.Locale;
import java.util.stream.StreamSupport;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
class CatalogController {
    private final BookCatalog catalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;

    CatalogController(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {
        this.catalog = catalog;
        this.inventory = inventory;
    }

    @GetMapping("/")
    String catalog(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String category, Model model) {
        var books = category.isBlank() ? catalog.findAll() : catalog.findByCategory(category);
        String query = q.strip().toLowerCase(Locale.ROOT);
        var rows = StreamSupport.stream(books.spliterator(), false)
                .filter(book -> book.getName().toLowerCase(Locale.ROOT).contains(query)
                        || book.getAuthor().toLowerCase(Locale.ROOT).contains(query)
                        || book.getIsbn().contains(query))
                .sorted()
                .map(this::listing)
                .toList();
        model.addAttribute("books", rows);
        model.addAttribute("categories", List.of("Văn học", "Công nghệ", "Kỹ năng"));
        model.addAttribute("category", category);
        model.addAttribute("query", q);
        return "catalog";
    }

    @GetMapping("/books/{id}")
    String detail(@PathVariable String id, Model model) {
        var book = catalog.findById(ProductIdentifier.of(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("row", listing(book));
        return "book";
    }

    private Listing listing(Book book) {
        int stock = inventory.findByProduct(book)
                .map(item -> item.getQuantity().getAmount().intValueExact()).orElse(0);
        return new Listing(book, stock);
    }

    public record Listing(Book book, int stock) {}
}