package mypack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class StatsService {
    public static final int TOP_N = 10;
  
    public static class BookStat {
        private final Book book;
        private final int borrowCount;

        public BookStat(Book book, int borrowCount) {
            this.book = book;
            this.borrowCount = borrowCount;
        }

        public Book getBook() {
            return book;
        }

        public int getBorrowCount() {
            return borrowCount;
        }

        @Override
        public String toString() {
            return book.getBookId() + " | " + book.getTitle() + " | "
                    + borrowCount + " luot muon";
        }
    }

    private final BookService bookService;
    private final BorrowService borrowService;

    public StatsService(BookService bookService, BorrowService borrowService) {
        this.bookService = bookService;
        this.borrowService = borrowService;
    }

    public List<BookStat> top10Books() {
        MyHashMap<String, Integer> counts = borrowService.countBorrowsByBook();

        // "Nho nhat" = it luot muon nhat; bang nhau thi ma lon hon bi coi la nho hon,
        // nen bi loai truoc khi dong vuot qua 10 phan tu.
        Comparator<BookStat> weakerFirst = (a, b) -> {
            int c = Integer.compare(a.borrowCount, b.borrowCount);
            if (c != 0) {
                return c;
            }
            return b.book.getBookId().compareTo(a.book.getBookId());
        };

        MinHeap<BookStat> heap = new MinHeap<>(weakerFirst);
        for (Book book : bookService.getAll()) {
            Integer count = counts.get(book.getBookId());
            if (count == null || count <= 0) {
                continue;
            }
            heap.push(new BookStat(book, count));
            if (heap.size() > TOP_N) {
                heap.pop();
            }
        }

        List<BookStat> result = new ArrayList<>(heap.size());
        while (!heap.isEmpty()) {
            result.add(heap.pop());
        }
        Collections.reverse(result);
        return result;
    }
}
