package mypack;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BorrowService {
    private final MyHashMap<String, BorrowRecord> recordsById = new MyHashMap<>();
    private final BookService bookService;

    public BorrowService(BookService bookService) {
        this.bookService = bookService;
    }
    private final BookService bookService;
    private final ReaderService readerService;
    
    public BorrowService(BookService bookService, ReaderService readerService) {
        this.bookService = bookService;
        this.readerService = readerService
    }

    // Dùng khi Người 4 nạp dữ liệu từ CSV
    public void addRecord(BorrowRecord record) {
        if (record == null) return;
        String id = normalizeId(record.getBorrowId());
        if (id != null) {
            recordsById.put(id, record);
        }
    }

    public Result<BorrowRecord> borrowBook(String readerId, String bookId, LocalDate today) {
        String rId = normalizeId(readerId);
        String bId = normalizeId(bookId);
        if (rId == null || bId == null || today == null) {
            return Result.fail("Thieu ma doc gia, ma sach hoac ngay muon!");
        }

        Book book = bookService.findById(bId);
        if (book == null) {
            return Result.fail("Khong tim thay sach ma " + bId + "!");
        }
        if (book.getAvailableQty() <= 0) {
            if (!readerService.canBorrow(rId)) {
                return Result.fail(readerService.getLastError());
            }
            return Result.fail("Sach da het ban co san!");
        }

        Result<Book> decRes = bookService.decreaseAvailable(bId);
        if (!decRes.isSuccess()) {
            return Result.fail(decRes.getMessage());
        }

        String borrowId = normalizeId(IdGenerator.nextBorrowId());
        if (borrowId == null) {
            bookService.increaseAvailable(bId);
            return Result.fail("Khong sinh duoc ma phieu muon!");
        }

        LocalDate dueDate = today.plusDays(Config.BORROW_DAYS);
        BorrowRecord record = new BorrowRecord(
                borrowId, rId, bId, today, dueDate, null, BorrowStatus.BORROWING
        );
        recordsById.put(borrowId, record);
        readerService.increaseBorrowing(rId);
        return Result.ok(record);
    }

    public Result<BorrowRecord> returnBook(String borrowId, LocalDate today) {
        String id = normalizeId(borrowId);
        if (id == null || today == null) {
            return Result.fail("Ma phieu muon hoac ngay tra khong hop le!");
        }

        BorrowRecord record = recordsById.get(id);
        if (record == null) {
            return Result.fail("Khong tim thay phieu muon " + id + "!");
        }
        if (record.getStatus() == BorrowStatus.RETURNED) {
            return Result.fail("Phieu muon nay da duoc tra truoc do!");
        }

        Result<Book> incRes = bookService.increaseAvailable(record.getBookId());
        if (!incRes.isSuccess()) {
            return Result.fail(incRes.getMessage());
        }

        record.setReturnDate(today);
        record.setStatus(BorrowStatus.RETURNED);
        readerService.decreaseBorrowing(record.getReaderId());

        long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), today);
        if (overdueDays > 0) {
            long fine = overdueDays * Config.FINE_PER_DAY;
            readerService.addFine(record.getReaderId(), (int) fine);
        }

        return Result.ok(record);
    }

    public List<BorrowRecord> listBorrowing() {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : recordsById.values()) {
            if (r.getStatus() == BorrowStatus.BORROWING || r.getStatus() == BorrowStatus.OVERDUE) {
                result.add(r);
            }
        }
        return result;
    }

    public List<BorrowRecord> listOverdue(LocalDate today) {
        List<BorrowRecord> result = new ArrayList<>();
        if (today == null) return result;
        for (BorrowRecord r : recordsById.values()) {
            if (r.getStatus() != BorrowStatus.RETURNED && r.getDueDate().isBefore(today)) {
                r.setStatus(BorrowStatus.OVERDUE);
                result.add(r);
            }
        }
        return result;
    }

    public BorrowRecord findById(String borrowId) {
        String id = normalizeId(borrowId);
        return (id == null) ? null : recordsById.get(id);
    }

    public List<BorrowRecord> getAll() {
    List<BorrowRecord> result = new ArrayList<>();
    for (BorrowRecord r : recordsById.values()) {
        result.add(r);
    }
    return result;
}
    

    public List<BorrowRecord> findByReader(String readerId) {
        String rId = normalizeId(readerId);
        List<BorrowRecord> result = new ArrayList<>();
        if (rId == null) return result;
        for (BorrowRecord r : recordsById.values()) {
            if (rId.equals(normalizeId(r.getReaderId()))) {
                result.add(r);
            }
        }
        return result;
    }

    public List<BorrowRecord> findByBook(String bookId) {
        String bId = normalizeId(bookId);
        List<BorrowRecord> result = new ArrayList<>();
        if (bId == null) return result;
        for (BorrowRecord r : recordsById.values()) {
            if (bId.equals(normalizeId(r.getBookId()))) {
                result.add(r);
            }
        }
        return result;
    }

    public MyHashMap<String, Integer> countBorrowsByBook() {
        MyHashMap<String, Integer> counts = new MyHashMap<>();
        for (BorrowRecord r : recordsById.values()) {
            String bId = normalizeId(r.getBookId());
            if (bId == null) continue;
            Integer cur = counts.get(bId);
            counts.put(bId, (cur == null ? 0 : cur) + 1);
        }
        return counts;
    }

    private String normalizeId(String s) {
        if (s == null) return null;
        String t = s.trim().toUpperCase();
        return t.isEmpty() ? null : t;
    }
}
