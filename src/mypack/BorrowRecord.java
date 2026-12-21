package mypack;

import java.time.LocalDate;

public class BorrowRecord {
    private String borrowId;
    private String readerId;
    private String bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private BorrowStatus status;

    public BorrowRecord(String borrowId, String readerId, String bookId,
                        LocalDate borrowDate, LocalDate dueDate,
                        LocalDate returnDate, BorrowStatus status) {
        this.borrowId = borrowId;
        this.readerId = readerId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public String getBorrowId() { return borrowId; }
    public String getReaderId() { return readerId; }
    public String getBookId() { return bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public BorrowStatus getStatus() { return status; }

    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public void setStatus(BorrowStatus status) { this.status = status; }

    public String toCsvLine() {
        String ret = (returnDate == null) ? "" : returnDate.toString();
        return String.join(",", borrowId, readerId, bookId,
                borrowDate.toString(), dueDate.toString(), ret, status.name());
    }

    public static BorrowRecord fromCsvLine(String line) {
        String[] p = line.split(",", -1);
        LocalDate ret = p[5].trim().isEmpty() ? null : LocalDate.parse(p[5].trim());
        return new BorrowRecord(
                p[0].trim().toUpperCase(),
                p[1].trim().toUpperCase(),
                p[2].trim().toUpperCase(),
                LocalDate.parse(p[3].trim()),
                LocalDate.parse(p[4].trim()),
                ret,
                BorrowStatus.valueOf(p[6].trim())
        );
    }
}

