package mypack;

public final class IdGenerator {
    private IdGenerator() {
    }
    private static final String BOOK_PREFIX = "B";
    private static final String READER_PREFIX = "R";
    private static final String LOAN_PREFIX = "L";
    private static final int WIDTH = 3;

    private static int nextBook = 1;
    private static int nextReader = 1;
    private static int nextLoan = 1;

    public static String nextBookId() {
        return format(BOOK_PREFIX, nextBook++);
    }

    public static String nextReaderId() {
        return format(READER_PREFIX, nextReader++);
    }

    public static String nextLoanId() {
        return format(LOAN_PREFIX, nextLoan++);
    }

    public static void resetBook(int nextValue) {
        nextBook = Math.max(1, nextValue);
    }

    public static void resetReader(int nextValue) {
        nextReader = Math.max(1, nextValue);
    }

    public static void resetLoan(int nextValue) {
        nextLoan = Math.max(1, nextValue);
    }
    public static int parseNumber(String id, String prefix) {
        if (id == null) {
            return 0;
        }
        String s = id.trim().toUpperCase();
        if (!s.startsWith(prefix)) {
            return 0;
        }
        try {
            return Integer.parseInt(s.substring(prefix.length()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static int parseBookNumber(String id) {
        return parseNumber(id, BOOK_PREFIX);
    }

    public static int parseReaderNumber(String id) {
        return parseNumber(id, READER_PREFIX);
    }

    public static int parseLoanNumber(String id) {
        return parseNumber(id, LOAN_PREFIX);
    }

    private static String format(String prefix, int n) {
        return prefix + String.format("%0" + WIDTH + "d", n);
    }
}

