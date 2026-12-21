package mypack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReaderService {
    private final MyHashMap<String, Reader> readers = new MyHashMap<>();
    private String lastError = "";

    private String normalizeId(String id) {
        return id == null ? "" : id.trim().toUpperCase(Locale.ROOT);
    }

    private boolean fail(String message) {
        lastError = message;
        return false;
    }

    private boolean success() {
        lastError = "";
        return true;
    }

    public String getLastError() {
        return lastError;
    }

    // Tao ban sao de bao ve du lieu trong bang bam
    private Reader copy(Reader reader) {
        return new Reader(reader.getReaderId(), reader.getFullName(),
                reader.getPhone(), reader.getRegisterDate(),
                reader.getBorrowingCount(), reader.getUnpaidFine());
    }

    public boolean addReader(Reader reader) {
        if (reader == null) {
            return fail("Thông tin độc giả không hợp lệ");
        }
        String id = normalizeId(reader.getReaderId());
        if (!id.matches("R[0-9]{3,}")) {
            return fail("Mã độc giả không hợp lệ");
        }
        if (readers.containsKey(id)) {
            return fail("Mã độc giả đã tồn tại");
        }
        readers.put(id, copy(reader));
        return success();
    }

    public boolean addReader(String readerId, String fullName, String phone) {
        try {
            return addReader(new Reader(readerId, fullName, phone));
        } catch (IllegalArgumentException e) {
            return fail("Thông tin độc giả không hợp lệ");
        }
    }

    public boolean updateReader(String readerId, String fullName, String phone) {
        Reader reader = readers.get(normalizeId(readerId));
        if (reader == null) {
            return fail("Không tìm thấy độc giả");
        }
        if (fullName == null || fullName.trim().isEmpty() || phone == null) {
            return fail("Thông tin độc giả không hợp lệ");
        }
        reader.setFullName(fullName);
        reader.setPhone(phone);
        return success();
    }

    public boolean updateReader(Reader reader) {
        if (reader == null) {
            return fail("Thông tin độc giả không hợp lệ");
        }
        return updateReader(reader.getReaderId(), reader.getFullName(),
                reader.getPhone());
    }

    public boolean deleteReader(String readerId) {
        String id = normalizeId(readerId);
        Reader reader = readers.get(id);
        if (reader == null) {
            return fail("Không tìm thấy độc giả");
        }
        if (reader.getBorrowingCount() != 0 || reader.getUnpaidFine() != 0) {
            return fail("Độc giả còn sách đang mượn hoặc tiền phạt");
        }
        readers.remove(id);
        return success();
    }

    public Reader findById(String readerId) {
        Reader reader = readers.get(normalizeId(readerId));
        return reader == null ? null : copy(reader);
    }

    public List<Reader> getAll() {
        List<Reader> result = new ArrayList<>();
        for (Reader reader : readers.values()) {
            result.add(copy(reader));
        }
        return result;
    }

    public int size() {
        return readers.size();
    }

    // Kiem tra gioi han muon va tien phat
    public boolean canBorrow(String readerId) {
        Reader reader = readers.get(normalizeId(readerId));
        if (reader == null) {
            return fail("Không tìm thấy độc giả");
        }
        if (reader.getBorrowingCount() >= Config.MAX_BOOKS_PER_READER) {
            return fail("Đã đạt giới hạn số sách được mượn");
        }
        if (reader.getUnpaidFine() > 0) {
            return fail("Độc giả chưa thanh toán tiền phạt");
        }
        return success();
    }

    public boolean increaseBorrowing(String readerId) {
        if (!canBorrow(readerId)) {
            return false;
        }
        Reader reader = readers.get(normalizeId(readerId));
        reader.setBorrowingCount(reader.getBorrowingCount() + 1);
        return success();
    }

    public boolean decreaseBorrowing(String readerId) {
        Reader reader = readers.get(normalizeId(readerId));
        if (reader == null) {
            return fail("Không tìm thấy độc giả");
        }
        if (reader.getBorrowingCount() == 0) {
            return fail("Độc giả không có sách đang mượn");
        }
        reader.setBorrowingCount(reader.getBorrowingCount() - 1);
        return success();
    }

    public boolean addFine(String readerId, int amount) {
        Reader reader = readers.get(normalizeId(readerId));
        if (reader == null) {
            return fail("Không tìm thấy độc giả");
        }
        if (amount < 0 || amount > Integer.MAX_VALUE - reader.getUnpaidFine()) {
            return fail("Số tiền phạt không hợp lệ");
        }
        reader.setUnpaidFine(reader.getUnpaidFine() + amount);
        return success();
    }

    public boolean payFine(String readerId, int amount) {
        Reader reader = readers.get(normalizeId(readerId));
        if (reader == null) {
            return fail("Không tìm thấy độc giả");
        }
        if (amount <= 0 || amount > reader.getUnpaidFine()) {
            return fail("Số tiền thanh toán không hợp lệ");
        }
        reader.setUnpaidFine(reader.getUnpaidFine() - amount);
        return success();
    }
}
