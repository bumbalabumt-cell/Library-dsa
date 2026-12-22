package mypack;

public final class IdGenerator {
    private IdGenerator() {
    }

    private static final String BOOK_PREFIX = "B";
    private static final String READER_PREFIX = "R";
    private static final String BORROW_PREFIX = "BR";
    private static final String RESERVATION_PREFIX = "RS";
    private static final int WIDTH = 3;

    private static int nextBook = 1;
    private static int nextReader = 1;
    private static int nextBorrow = 1;
    private static int nextReservation = 1;

    public static String nextBookId() {
        return format(BOOK_PREFIX, nextBook++);
    }

    // Dinh dang ma sach tu so thu tu ma khong dung toi bo dem
    // (DataGenerator va do thoi gian dung ham nay de khong lam lech bo dem dang chay)
    public static String formatBookId(int n) {
        return format(BOOK_PREFIX, n);
    }

    public static String nextReaderId() {
        return format(READER_PREFIX, nextReader++);
    }

    public static String nextBorrowId() {
        return format(BORROW_PREFIX, nextBorrow++);
    }

    public static String nextReservationId() {
        return format(RESERVATION_PREFIX, nextReservation++);
    }

    // Dat bo dem cho lan sinh ma tiep theo (CsvStorage goi sau khi nap file)
    public static void resetBook(int nextValue) {
        nextBook = Math.max(1, nextValue);
    }

    public static void resetReader(int nextValue) {
        nextReader = Math.max(1, nextValue);
    }

    public static void resetBorrow(int nextValue) {
        nextBorrow = Math.max(1, nextValue);
    }

    public static void resetReservation(int nextValue) {
        nextReservation = Math.max(1, nextValue);
    }

    // Lay phan so trong ma: "B012" -> 12. Phan sau tien to phai toan chu so,
    // nen "BR001" khong bi nhan nham la ma sach. Khong hop le thi tra ve 0.
    public static int parseNumber(String id, String prefix) {
        if (id == null) {
            return 0;
        }
        String s = id.trim().toUpperCase();
        if (!s.startsWith(prefix)) {
            return 0;
        }
        String digits = s.substring(prefix.length());
        if (digits.isEmpty() || !digits.matches("[0-9]+")) {
            return 0;
        }
        try {
            return Integer.parseInt(digits);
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

    public static int parseBorrowNumber(String id) {
        return parseNumber(id, BORROW_PREFIX);
    }

    public static int parseReservationNumber(String id) {
        return parseNumber(id, RESERVATION_PREFIX);
    }

    private static String format(String prefix, int n) {
        return prefix + String.format("%0" + WIDTH + "d", n);
    }
}
