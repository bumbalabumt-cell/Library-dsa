import java.util.List;

public class BookService {
    private final AVLTree<String, Book> byId;
    private final AVLTree<String, Book> byTitle;

    public BookService() {
        this.byId = new AVLTree<>();
        this.byTitle = new AVLTree<>();
    }

    public Result<Book> addBook(Book b) {
        if (b == null || isBlank(b.getBookId()) || isBlank(b.getTitle())) {
            return Result.fail("Thieu ma hoac ten sach!");
        }
        if (b.getTotalQty() <= 0 || b.getAvailableQty() < 0
                || b.getAvailableQty() > b.getTotalQty()) {
            return Result.fail("So luong khong hop le!");
        }
        if (byId.find(b.getBookId()) != null) {
            return Result.fail("Ma sach da ton tai!");
        }
        byId.insert(b.getBookId(), b);

        if (!byTitle.insert(titleKey(b), b)) {
            byId.remove(b.getBookId());
            return Result.fail("Loi chi muc ten sach!");
        }
        return Result.ok(b);
    }

    public Result<Book> updateBook(String id, String newTitle, String newAuthor, int newTotal) {
        Book b = byId.find(id);
        if (b == null) {
            return Result.fail("Khong tim thay sach!");
        }
        if (isBlank(newTitle) || isBlank(newAuthor)) {
            return Result.fail("Du lieu khong hop le!");
        }
        int borrowed = b.getTotalQty() - b.getAvailableQty();
        if (newTotal < borrowed || newTotal <= 0) {
            return Result.fail("Tong so sach nho hon so sach dang duoc muon!");
        }
        if (!b.getTitle().equals(newTitle)) {
            byTitle.remove(titleKey(b));
            b.setTitle(newTitle);
            byTitle.insert(titleKey(b), b);
        }
        b.setAuthor(newAuthor);
        b.setTotalQty(newTotal);
        b.setAvailableQty(newTotal - borrowed);
        return Result.ok(b);
    }

    public Result<Void> deleteBook(String id) {
        Book b = findById(id);
        if (b == null) {
            return Result.fail("Khong tim thay sach!");
        }
        if (b.getAvailableQty() != b.getTotalQty()) {
            return Result.fail("Sach dang duoc muon!");
        }
        byTitle.remove(titleKey(b));
        byId.remove(id);
        return Result.ok(null);
    }

    // tim theo id
    public Book findById(String id) {
        return byId.find(id);
    }

    // lay het danh sach cac sach
    public List<Book> getAll() {
        return byId.inOrder();
    }

    public Result<Book> decreaseAvailable(String id) {
        Book b = findById(id);
        if (b == null) {
            return Result.fail("Khong tim thay sach!");
        }
        if (b.getAvailableQty() <= 0) {
            return Result.fail("Sach da duoc muon het!");
        }
        b.setAvailableQty(b.getAvailableQty() - 1);
        return Result.ok(b);
    }

    public Result<Book> increaseAvailable(String id) {
        Book b = findById(id);
        if (b == null) {
            return Result.fail("Khong tim thay sach!");
        }
        if (b.getAvailableQty() >= b.getTotalQty()) {
            return Result.fail("So luong vuot qua tong so sach!");
        }
        b.setAvailableQty(b.getAvailableQty() + 1);
        return Result.ok(b);
    }

    public List<Book> searchByTitlePrefix(String prefix) {
        String p = (prefix == null) ? "" : prefix.trim().toLowerCase();
        if (p.isEmpty()) {
            return getAll();
        }
        String lo = p, hi = p + '\uffff';
        return byTitle.rangeQuery(lo, hi);
    }

    // ham phu
    private String titleKey(Book b) {
        return b.getTitle().trim().toLowerCase() + "#" + b.getBookId();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}