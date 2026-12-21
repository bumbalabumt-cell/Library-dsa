package mypack;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

// Doc, ghi CSV UTF-8 cho sach, doc gia, phieu muon.
// Chi phu thuoc cac lop model (Book, Reader, BorrowRecord) va IdGenerator,
// khong goi service nen biên dich doc lap.
public final class CsvStorage {
    private CsvStorage() {
    }

    public static final String DATA_DIR = "data";
    public static final String BOOKS_FILE = DATA_DIR + "/books.csv";
    public static final String READERS_FILE = DATA_DIR + "/readers.csv";
    public static final String BORROWS_FILE = DATA_DIR + "/borrows.csv";

    private static final String BOOK_HEADER =
            "bookId,title,author,category,year,totalQty,availableQty";
    private static final String READER_HEADER =
            "readerId,fullName,phone,registerDate,borrowingCount,unpaidFine";
    private static final String BORROW_HEADER =
            "borrowId,readerId,bookId,borrowDate,dueDate,returnDate,status";

    private interface LineParser<T> {
        T parse(String line);
    }

    // 1. SACH

    public static void saveBooks(List<Book> books) throws IOException {
        saveBooks(books, BOOKS_FILE);
    }

    public static void saveBooks(List<Book> books, String path) throws IOException {
        List<Book> sorted = nonNullCopy(books);
        sorted.sort(Comparator.comparingInt(
                (Book b) -> IdGenerator.parseBookNumber(b.getBookId())));
        save(path, BOOK_HEADER, sorted, Book::toCsvLine);
    }

    public static List<Book> loadBooks() throws IOException {
        return loadBooks(BOOKS_FILE);
    }

    public static List<Book> loadBooks(String path) throws IOException {
        List<Book> books = load(path, "bookId", Book::fromCsvLine);
        int max = 0;
        for (Book b : books) {
            max = Math.max(max, IdGenerator.parseBookNumber(b.getBookId()));
        }
        IdGenerator.resetBook(max + 1);
        return books;
    }

    // 2. DOC GIA

    public static void saveReaders(List<Reader> readers) throws IOException {
        saveReaders(readers, READERS_FILE);
    }

    public static void saveReaders(List<Reader> readers, String path) throws IOException {
        List<Reader> sorted = nonNullCopy(readers);
        sorted.sort(Comparator.comparingInt(
                (Reader r) -> IdGenerator.parseReaderNumber(r.getReaderId())));
        save(path, READER_HEADER, sorted, Reader::toCsvLine);
    }

    public static List<Reader> loadReaders() throws IOException {
        return loadReaders(READERS_FILE);
    }

    public static List<Reader> loadReaders(String path) throws IOException {
        List<Reader> readers = load(path, "readerId", Reader::fromCsvLine);
        int max = 0;
        for (Reader r : readers) {
            max = Math.max(max, IdGenerator.parseReaderNumber(r.getReaderId()));
        }
        IdGenerator.resetReader(max + 1);
        return readers;
    }

    // 3. PHIEU MUON

    public static void saveBorrowRecords(List<BorrowRecord> records) throws IOException {
        saveBorrowRecords(records, BORROWS_FILE);
    }

    public static void saveBorrowRecords(List<BorrowRecord> records, String path)
            throws IOException {
        List<BorrowRecord> sorted = nonNullCopy(records);
        sorted.sort(Comparator.comparingInt(
                (BorrowRecord r) -> IdGenerator.parseBorrowNumber(r.getBorrowId())));
        save(path, BORROW_HEADER, sorted, BorrowRecord::toCsvLine);
    }

    public static List<BorrowRecord> loadBorrowRecords() throws IOException {
        return loadBorrowRecords(BORROWS_FILE);
    }

    public static List<BorrowRecord> loadBorrowRecords(String path) throws IOException {
        List<BorrowRecord> records = load(path, "borrowId", BorrowRecord::fromCsvLine);
        int max = 0;
        for (BorrowRecord r : records) {
            max = Math.max(max, IdGenerator.parseBorrowNumber(r.getBorrowId()));
        }
        IdGenerator.resetBorrow(max + 1);
        return records;
    }

    // HAM DUNG CHUNG

    private static <T> List<T> nonNullCopy(List<T> items) {
        List<T> copy = new ArrayList<>();
        if (items != null) {
            for (T item : items) {
                if (item != null) {
                    copy.add(item);
                }
            }
        }
        return copy;
    }

    private static <T> void save(String path, String header, List<T> items,
                                 Function<T, String> toLine) throws IOException {
        Path target = Paths.get(path);
        Path parent = target.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path tmp = Paths.get(path + ".tmp");
        try (BufferedWriter bw = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            bw.write(header);
            bw.newLine();
            for (T item : items) {
                bw.write(toLine.apply(item));
                bw.newLine();
            }
        }
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
    }
    private static <T> List<T> load(String path, String headerStart,
                                    LineParser<T> parser) throws IOException {
        List<T> result = new ArrayList<>();
        Path p = Paths.get(path);
        if (!Files.exists(p)) {
            return result;
        }
        try (BufferedReader br = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            String line;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (lineNo == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (lineNo == 1 && line.trim().toLowerCase()
                        .startsWith(headerStart.toLowerCase())) {
                    continue;
                }
                try {
                    T item = parser.parse(line);
                    if (item == null) {
                        throw new IllegalArgumentException("dong khong hop le");
                    }
                    result.add(item);
                } catch (RuntimeException e) {
                    System.err.println("Bo qua dong " + lineNo + " trong "
                            + path + ": " + e.getMessage());
                }
            }
        }
        return result;
    }
}
