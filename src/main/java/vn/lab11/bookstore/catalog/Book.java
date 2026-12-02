package vn.lab11.bookstore.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.core.Currencies;

@Entity
public class Book extends Product {
    @Column(unique = true, length = 13)
    private String isbn;
    private String author;
    @Column(length = 1200)
    private String description;
    private String cover;

    protected Book() {}

    Book(String title, String author, String isbn, String category, int euros,
            String description, String cover) {
        super(title, Money.of(euros, Currencies.EURO));
        this.author = author;
        this.isbn = isbn;
        this.description = description;
        this.cover = cover;
        addCategory(category);
    }

    public String getIsbn() { return isbn; }
    public String getAuthor() { return author; }
    public String getDescription() { return description; }
    public String getCover() { return cover; }
}