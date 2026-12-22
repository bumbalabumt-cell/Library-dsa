package mypack;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class Menu {
    private static final int MAX_PRINT = 50;

    private final BookService bookService;
    private final ReaderService readerService;
    private final BorrowService borrowService;
    private final StatsService statsService;

    private final Scanner in = new Scanner(System.in, "UTF-8");
    private boolean eof = false;

    public Menu(BookService bookService, ReaderService readerService,
                BorrowService borrowService, StatsService statsService) {
        this.bookService = bookService;
        this.readerService = readerService;
        this.borrowService = borrowService;
        this.statsService = statsService;
    }

    // VONG LAP CHINH

    public void run() {
        loadAll();
        boolean running = true;
        while (running && !eof) {
            printMenu();
            String choice = ask("Chon: ");
            if (choice == null) {
                break;
            }
            System.out.println();
            switch (choice) {
                case "1": addBook(); break;
                case "2": editBook(); break;
                case "3": deleteBook(); break;
                case "4": findBookById(); break;
                case "5": searchBooksByTitle(); break;
                case "6": listBooks(); break;
                case "7": addReader(); break;
                case "8": editReader(); break;
                case "9": deleteReader(); break;
                case "10": listReaders(); break;
                case "11": payFine(); break;
                case "12": borrowBook(); break;
                case "13": returnBook(); break;
                case "14": listBorrowing(); break;
                case "15": listOverdue(); break;
                case "16": showTop10(); break;
                case "17": benchmark(); break;
                case "18": saveAll(); break;
                case "0": running = false; break;
                default: System.out.println("Lua chon khong hop le!");
            }
        }
        saveAll();
        System.out.println("Tam biet!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("QUAN LY THU VIEN ");
        System.out.println("-- SACH --");
        System.out.println(" 1. Them sach");
        System.out.println(" 2. Sua sach");
        System.out.println(" 3. Xoa sach");
        System.out.println(" 4. Tim sach theo ma");
        System.out.println(" 5. Tim sach theo ten (bat dau bang)");
        System.out.println(" 6. Danh sach sach");
        System.out.println("-- DOC GIA --");
        System.out.println(" 7. Them doc gia");
        System.out.println(" 8. Sua doc gia");
        System.out.println(" 9. Xoa doc gia");
        System.out.println("10. Danh sach doc gia");
        System.out.println("11. Thanh toan tien phat");
        System.out.println("-- MUON / TRA --");
        System.out.println("12. Muon sach");
        System.out.println("13. Tra sach");
        System.out.println("14. Sach dang duoc muon");
        System.out.println("15. Sach qua han");
        System.out.println("-- THONG KE --");
        System.out.println("16. Top 10 sach muon nhieu nhat");
        System.out.println("17. So sanh thoi gian AVL va tim tuan tu (100 000 sach)");
        System.out.println("-- HE THONG --");
        System.out.println("18. Luu du lieu");
        System.out.println(" 0. Luu va thoat");
    }

    // NAP / LUU FILE

    private void loadAll() {
        try {
            int books = 0;
            for (Book b : CsvStorage.loadBooks()) {
                Result<Book> r = bookService.addBook(b);
                if (r.isSuccess()) {
                    books++;
                } else {
                    System.out.println("Bo qua sach " + b.getBookId() + ": " + r.getMessage());
                }
            }
            int readers = 0;
            for (Reader r : CsvStorage.loadReaders()) {
                if (readerService.addReader(r)) {
                    readers++;
                } else {
                    System.out.println("Bo qua doc gia " + r.getReaderId() + ": "
                            + readerService.getLastError());
                }
            }
            int records = 0;
            for (BorrowRecord r : CsvStorage.loadBorrowRecords()) {
                borrowService.addRecord(r);
                records++;
            }
            System.out.println("Da nap " + books + " sach, " + readers + " doc gia, "
                    + records + " phieu muon.");
        } catch (IOException e) {
            System.out.println("Loi doc file: " + e.getMessage());
        }
    }

    private void saveAll() {
        try {
            CsvStorage.saveBooks(bookService.getAll());
            CsvStorage.saveReaders(readerService.getAll());
            CsvStorage.saveBorrowRecords(borrowService.getAll());
            System.out.println("Da luu du lieu vao thu muc " + CsvStorage.DATA_DIR + "/");
        } catch (IOException e) {
            System.out.println("Loi ghi file: " + e.getMessage());
        }
    }

    // SACH

    private void addBook() {
        String title = ask("Ten sach: ");
        String author = ask("Tac gia: ");
        String category = ask("The loai: ");
        Integer year = askInt("Nam xuat ban: ");
        Integer total = askInt("So luong: ");
        if (title == null || author == null || category == null || year == null || total == null) {
            return;
        }
        Book book = new Book(IdGenerator.nextBookId(), title, author, category, year, total);
        Result<Book> r = bookService.addBook(book);
        if (r.isSuccess()) {
            System.out.println("Da them: " + book);
        } else {
            System.out.println("Loi: " + r.getMessage());
        }
    }

    private void editBook() {
        String id = askId("Ma sach can sua: ");
        if (id == null) {
            return;
        }
        Book book = bookService.findById(id);
        if (book == null) {
            System.out.println("Khong tim thay sach!");
            return;
        }
        System.out.println("Hien tai: " + book);
        System.out.println("(Bam Enter de giu nguyen)");
        String title = askKeep("Ten moi", book.getTitle());
        String author = askKeep("Tac gia moi", book.getAuthor());
        Integer total = askIntKeep("Tong so luong moi", book.getTotalQty());
        if (title == null || author == null || total == null) {
            return;
        }
        Result<Book> r = bookService.updateBook(id, title, author, total);
        if (r.isSuccess()) {
            System.out.println("Da cap nhat: " + r.getData());
        } else {
            System.out.println("Loi: " + r.getMessage());
        }
    }

    private void deleteBook() {
        String id = askId("Ma sach can xoa: ");
        if (id == null) {
            return;
        }
        Result<Void> r = bookService.deleteBook(id);
        System.out.println(r.isSuccess() ? "Da xoa sach " + id : "Loi: " + r.getMessage());
    }

    private void findBookById() {
        String id = askId("Ma sach: ");
        if (id == null) {
            return;
        }
        Book book = bookService.findById(id);
        System.out.println(book == null ? "Khong tim thay sach!" : book.toString());
    }

    private void searchBooksByTitle() {
        String prefix = ask("Ten sach bat dau bang: ");
        if (prefix == null) {
            return;
        }
        List<Book> list = bookService.searchByTitlePrefix(prefix);
        System.out.println("Tim thay " + list.size() + " sach.");
        printBooks(list);
    }

    private void listBooks() {
        List<Book> list = bookService.getAll();
        System.out.println("Co " + list.size() + " sach.");
        printBooks(list);
    }

    private void printBooks(List<Book> list) {
        for (int i = 0; i < list.size() && i < MAX_PRINT; i++) {
            System.out.println(list.get(i));
        }
        if (list.size() > MAX_PRINT) {
            System.out.println("... con " + (list.size() - MAX_PRINT) + " sach nua.");
        }
    }

    // DOC GIA

    private void addReader() {
        String name = ask("Ho ten: ");
        String phone = ask("So dien thoai: ");
        if (name == null || phone == null) {
            return;
        }
        String id = IdGenerator.nextReaderId();
        if (readerService.addReader(id, name, phone)) {
            System.out.println("Da them doc gia " + id);
        } else {
            System.out.println("Loi: " + readerService.getLastError());
        }
    }

    private void editReader() {
        String id = askId("Ma doc gia can sua: ");
        if (id == null) {
            return;
        }
        Reader reader = readerService.findById(id);
        if (reader == null) {
            System.out.println("Khong tim thay doc gia!");
            return;
        }
        System.out.println("Hien tai: " + formatReader(reader));
        System.out.println("(Bam Enter de giu nguyen)");
        String name = askKeep("Ho ten moi", reader.getFullName());
        String phone = askKeep("So dien thoai moi", reader.getPhone());
        if (name == null || phone == null) {
            return;
        }
        if (readerService.updateReader(id, name, phone)) {
            System.out.println("Da cap nhat doc gia " + id);
        } else {
            System.out.println("Loi: " + readerService.getLastError());
        }
    }

    private void deleteReader() {
        String id = askId("Ma doc gia can xoa: ");
        if (id == null) {
            return;
        }
        if (readerService.deleteReader(id)) {
            System.out.println("Da xoa doc gia " + id);
        } else {
            System.out.println("Loi: " + readerService.getLastError());
        }
    }

    private void listReaders() {
        List<Reader> list = readerService.getAll();
        list.sort(Comparator.comparingInt(
                (Reader r) -> IdGenerator.parseReaderNumber(r.getReaderId())));
        System.out.println("Co " + list.size() + " doc gia.");
        for (int i = 0; i < list.size() && i < MAX_PRINT; i++) {
            System.out.println(formatReader(list.get(i)));
        }
        if (list.size() > MAX_PRINT) {
            System.out.println("... con " + (list.size() - MAX_PRINT) + " doc gia nua.");
        }
    }

    private void payFine() {
        String id = askId("Ma doc gia: ");
        Integer amount = (id == null) ? null : askInt("So tien thanh toan (VND): ");
        if (id == null || amount == null) {
            return;
        }
        if (readerService.payFine(id, amount)) {
            Reader r = readerService.findById(id);
            System.out.println("Da thanh toan. Con no: " + r.getUnpaidFine() + " VND");
        } else {
            System.out.println("Loi: " + readerService.getLastError());
        }
    }

    private String formatReader(Reader r) {
        return r.getReaderId() + " | " + r.getFullName() + " | " + r.getPhone()
                + " | dang ky " + r.getRegisterDate()
                + " | dang muon " + r.getBorrowingCount()
                + " | no phat " + r.getUnpaidFine() + " VND";
    }

    // MUON / TRA

    private void borrowBook() {
        String readerId = askId("Ma doc gia: ");
        String bookId = (readerId == null) ? null : askId("Ma sach: ");
        if (readerId == null || bookId == null) {
            return;
        }
        Result<BorrowRecord> r = borrowService.borrowBook(readerId, bookId, LocalDate.now());
        if (r.isSuccess()) {
            BorrowRecord rec = r.getData();
            System.out.println("Muon thanh cong. Ma phieu: " + rec.getBorrowId()
                    + ", han tra: " + rec.getDueDate());
        } else {
            System.out.println("Loi: " + r.getMessage());
        }
    }

    private void returnBook() {
        String borrowId = askId("Ma phieu muon: ");
        if (borrowId == null) {
            return;
        }
        LocalDate today = LocalDate.now();
        Result<BorrowRecord> r = borrowService.returnBook(borrowId, today);
        if (!r.isSuccess()) {
            System.out.println("Loi: " + r.getMessage());
            return;
        }
        System.out.println("Tra sach thanh cong.");
        long lateDays = ChronoUnit.DAYS.between(r.getData().getDueDate(), today);
        if (lateDays > 0) {
            System.out.println("Tra tre " + lateDays + " ngay, tien phat "
                    + (lateDays * Config.FINE_PER_DAY) + " VND.");
        }
    }

    private void listBorrowing() {
        List<BorrowRecord> list = borrowService.listBorrowing();
        sortRecords(list);
        System.out.println("Co " + list.size() + " phieu dang muon.");
        printRecords(list, null);
    }

    private void listOverdue() {
        LocalDate today = LocalDate.now();
        List<BorrowRecord> list = borrowService.listOverdue(today);
        sortRecords(list);
        System.out.println("Co " + list.size() + " phieu qua han.");
        printRecords(list, today);
    }

    private void sortRecords(List<BorrowRecord> list) {
        list.sort(Comparator.comparingInt(
                (BorrowRecord r) -> IdGenerator.parseBorrowNumber(r.getBorrowId())));
    }

    // today != null thi them so ngay tre vao cuoi dong
    private void printRecords(List<BorrowRecord> list, LocalDate today) {
        for (int i = 0; i < list.size() && i < MAX_PRINT; i++) {
            BorrowRecord r = list.get(i);
            Book book = bookService.findById(r.getBookId());
            String title = (book == null) ? "(sach da xoa)" : book.getTitle();
            String line = r.getBorrowId() + " | doc gia " + r.getReaderId()
                    + " | " + r.getBookId() + " " + title
                    + " | muon " + r.getBorrowDate() + " | han " + r.getDueDate()
                    + " | " + r.getStatus();
            if (today != null) {
                line += " | tre " + ChronoUnit.DAYS.between(r.getDueDate(), today) + " ngay";
            }
            System.out.println(line);
        }
        if (list.size() > MAX_PRINT) {
            System.out.println("... con " + (list.size() - MAX_PRINT) + " phieu nua.");
        }
    }

    // THONG KE

    private void showTop10() {
        List<StatsService.BookStat> top = statsService.top10Books();
        if (top.isEmpty()) {
            System.out.println("Chua co du lieu muon sach.");
            return;
        }
        System.out.println("Top " + top.size() + " sach duoc muon nhieu nhat:");
        for (int i = 0; i < top.size(); i++) {
            System.out.println((i + 1) + ". " + top.get(i));
        }
    }

    // So sanh tim theo ma: cay AVL (O(log n)) voi tim tuan tu (O(n)) tren 100 000 sach.
    // Dung du lieu sinh trong bo nho, khong dong vao du lieu thu vien dang chay.
    private void benchmark() {
        final int n = 100_000;
        final int queries = 1000;

        System.out.println("Dang sinh " + n + " sach ngau nhien...");
        List<Book> books = DataGenerator.generate(n, 42L);

        AVLTree<String, Book> tree = new AVLTree<>();
        long t0 = System.nanoTime();
        for (Book b : books) {
            tree.insert(b.getBookId(), b);
        }
        long buildMs = (System.nanoTime() - t0) / 1_000_000;
        System.out.println("Dung cay AVL: " + buildMs + " ms, chieu cao " + tree.height());

        Random rnd = new Random(1);
        String[] ids = new String[queries];
        for (int i = 0; i < queries; i++) {
            ids[i] = books.get(rnd.nextInt(n)).getBookId();
        }

        // Chay nong de JIT on dinh truoc khi do
        for (int i = 0; i < 100; i++) {
            tree.search(ids[i]);
        }
        for (int i = 0; i < 10; i++) {
            sequentialSearch(books, ids[i]);
        }

        int foundAvl = 0;
        t0 = System.nanoTime();
        for (String id : ids) {
            if (tree.search(id) != null) {
                foundAvl++;
            }
        }
        long avlNs = System.nanoTime() - t0;

        int foundSeq = 0;
        t0 = System.nanoTime();
        for (String id : ids) {
            if (sequentialSearch(books, id) != null) {
                foundSeq++;
            }
        }
        long seqNs = System.nanoTime() - t0;

        System.out.println("Tim " + queries + " ma sach ngau nhien trong " + n + " sach:");
        System.out.printf("  AVL     : %8.2f ms tong, %8.2f us/lan (tim thay %d)%n",
                avlNs / 1e6, avlNs / 1e3 / queries, foundAvl);
        System.out.printf("  Tuan tu : %8.2f ms tong, %8.2f us/lan (tim thay %d)%n",
                seqNs / 1e6, seqNs / 1e3 / queries, foundSeq);
        System.out.printf("  AVL nhanh hon khoang %.0f lan%n", (double) seqNs / Math.max(1, avlNs));
    }

    private Book sequentialSearch(List<Book> books, String id) {
        for (Book b : books) {
            if (b.getBookId().equals(id)) {
                return b;
            }
        }
        return null;
    }

    // NHAP LIEU

    // Doc mot dong; het du lieu nhap (EOF) thi tra ve null va dung chuong trinh
    private String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            eof = true;
            return null;
        }
        return in.nextLine().trim();
    }

    // Ma: bo khoang trang, viet hoa (theo quy uoc chung)
    private String askId(String prompt) {
        String s = ask(prompt);
        return (s == null) ? null : s.toUpperCase(Locale.ROOT);
    }

    private Integer askInt(String prompt) {
        while (true) {
            String s = ask(prompt);
            if (s == null) {
                return null;
            }
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so nguyen!");
            }
        }
    }

    // De trong thi giu gia tri hien tai
    private String askKeep(String label, String current) {
        String s = ask(label + " [" + current + "]: ");
        if (s == null) {
            return null;
        }
        return s.isEmpty() ? current : s;
    }

    private Integer askIntKeep(String label, int current) {
        while (true) {
            String s = ask(label + " [" + current + "]: ");
            if (s == null) {
                return null;
            }
            if (s.isEmpty()) {
                return current;
            }
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so nguyen!");
            }
        }
    }
}
