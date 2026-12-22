package mypack;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataGenerator {
    private DataGenerator() {
    }

    private static final String[] TITLE_PREFIXES = {
        "Giáo trình", "Nhập môn", "Cẩm nang", "Bài tập", "Lý thuyết",
        "Thực hành", "Tuyển tập", "Kỹ thuật", "Nguyên lý", "Tổng quan",
        "Phương pháp", "Căn bản", "Chuyên đề", "Hướng dẫn", "Ứng dụng"
    };

    private static final String[] SUBJECTS = {
        "lập trình", "toán rời rạc", "giải tích", "đại số", "xác suất",
        "cơ sở dữ liệu", "mạng máy tính", "hệ điều hành", "trí tuệ nhân tạo",
        "kinh tế vi mô", "kinh tế vĩ mô", "marketing", "kế toán", "tài chính",
        "vật lý", "hóa học", "sinh học", "địa lý", "lịch sử", "văn học",
        "triết học", "tâm lý học", "xã hội học", "tiếng Anh", "tiếng Nhật",
        "thiết kế đồ họa", "an toàn thông tin", "kiến trúc", "y học", "nông nghiệp"
    };

    private static final String[] CATEGORIES = {
        "Công nghệ thông tin", "Toán học", "Khoa học tự nhiên", "Văn học",
        "Lịch sử", "Kinh tế", "Ngoại ngữ", "Khoa học xã hội", "Nghệ thuật", "Y học"
    };

    private static final String[] LAST_NAMES = {
        "Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Vũ", "Đặng", "Bùi", "Đỗ", "Ngô"
    };

    private static final String[] MIDDLE_NAMES = {
        "Văn", "Thị", "Minh", "Quốc", "Thanh", "Hữu", "Đức", "Thu", "Anh", "Hải"
    };

    private static final String[] FIRST_NAMES = {
        "An", "Bình", "Cường", "Dũng", "Hà", "Hải", "Hương", "Khoa", "Lan", "Long",
        "Mai", "Nam", "Oanh", "Phương", "Quang", "Sơn", "Trang", "Tuấn", "Vân", "Yến"
    };

    private static String pick(Random rnd, String[] items) {
        return items[rnd.nextInt(items.length)];
    }

    // Cung seed thi cung du lieu, de moi nguoi do tren cung mot bo sach.
    public static List<Book> generate(int count, long seed) {
        Random rnd = new Random(seed);
        List<Book> books = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String id = IdGenerator.formatBookId(i + 1);
            String title = pick(rnd, TITLE_PREFIXES) + " " + pick(rnd, SUBJECTS)
                    + " tập " + (1 + rnd.nextInt(50));
            String author = pick(rnd, LAST_NAMES) + " " + pick(rnd, MIDDLE_NAMES)
                    + " " + pick(rnd, FIRST_NAMES);
            String category = pick(rnd, CATEGORIES);
            int year = 1950 + rnd.nextInt(76);
            int total = 1 + rnd.nextInt(10);
            books.add(new Book(id, title, author, category, year, total));
        }
        return books;
    }

    public static void main(String[] args) throws IOException {
        int count = args.length > 0 ? Integer.parseInt(args[0]) : 100_000;
        String path = args.length > 1 ? args[1] : "data/books_100k.csv";

        long start = System.currentTimeMillis();
        List<Book> books = generate(count, 42L);
        CsvStorage.saveBooks(books, path);
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("Da sinh " + books.size() + " sach ra " + path
                + " (" + elapsed + " ms)");
    }
}
