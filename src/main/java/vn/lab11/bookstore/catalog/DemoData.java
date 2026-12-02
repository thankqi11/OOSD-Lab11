package vn.lab11.bookstore.catalog;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class DemoData implements DataInitializer {
    private final BookCatalog catalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final UserAccountManagement accounts;

    DemoData(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory,
            UserAccountManagement accounts) {
        this.catalog = catalog;
        this.inventory = inventory;
        this.accounts = accounts;
    }

    @Override
    @Transactional
    public void initialize() {
        if (accounts.findByUsername("docgia").isEmpty()) {
            accounts.create("docgia", UnencryptedPassword.of("BookStore25!"), Role.of("CUSTOMER"));
        }
        if (catalog.count() > 0) {
            return;
        }
        add("Dế Mèn phiêu lưu ký", "Tô Hoài", "9786040000003", "Văn học", 12, 8, "meadow",
                "Từ bờ cỏ quen thuộc đến những miền đất xa, Dế Mèn lớn lên qua các cuộc phiêu lưu và những lần học cách chịu trách nhiệm.");
        add("Cho tôi xin một vé đi tuổi thơ", "Nguyễn Nhật Ánh", "9786040000010", "Văn học", 14, 6, "peach",
                "Một chuyến trở về tuổi thơ qua góc nhìn hóm hỉnh của bốn người bạn và những trò chơi rất đỗi quen thuộc.");
        add("Clean Code", "Robert C. Martin", "9780132350884", "Công nghệ", 32, 5, "ink",
                "Những nguyên tắc thực hành để viết mã dễ đọc, dễ thay đổi và dễ kiểm thử.");
        add("Designing Data-Intensive Applications", "Martin Kleppmann", "9781449373320", "Công nghệ", 45, 1, "olive",
                "Một góc nhìn hệ thống về lưu trữ, xử lý dữ liệu và các lựa chọn trong kiến trúc phần mềm.");
        add("Tôi tự học", "Nguyễn Duy Cần", "9786040000027", "Kỹ năng", 16, 4, "clay",
                "Bàn về mục tiêu học tập, thói quen đọc và cách hình thành năng lực tự học bền vững.");
        add("Deep Work", "Cal Newport", "9781455586691", "Kỹ năng", 20, 0, "wave",
                "Các phương pháp dành thời gian tập trung cho những công việc cần suy nghĩ sâu.");
    }

    private void add(String title, String author, String isbn, String category, int euros,
            int stock, String cover, String description) {
        var book = catalog.save(new Book(title, author, isbn, category, euros, description, cover));
        inventory.save(new UniqueInventoryItem(book, Quantity.of(stock)));
    }
}
