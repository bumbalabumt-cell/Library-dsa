
package mypack;

import java.time.LocalDate;
import java.util.Locale;

public final class Reader {
    
    // 1. THUOC TINH

    private String readerId;
    private String fullName;
    private String phone;
    private LocalDate registerDate;
    private int borrowingCount;
    private int unpaidFine;

    // 2. CONSTRUCTOR


    // Khoi tao doc gia moi
    public Reader(String readerId,
                  String fullName,
                  String phone) {

        this(readerId, fullName, phone,
             LocalDate.now(), 0, 0);
    }

    // Khoi tao day du thong tin
    public Reader(String readerId,
                  String fullName,
                  String phone,
                  LocalDate registerDate,
                  int borrowingCount,
                  int unpaidFine) {

        setReaderId(readerId);
        setFullName(fullName);
        setPhone(phone);
        setRegisterDate(registerDate);
        setBorrowingCount(borrowingCount);
        setUnpaidFine(unpaidFine);
    }

    // 3. GETTER

    public String getReaderId() {
        return readerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getRegisterDate() {
        return registerDate;
    }

    public int getBorrowingCount() {
        return borrowingCount;
    }

    public int getUnpaidFine() {
        return unpaidFine;
    }

    // 4. SETTER

    public void setReaderId(String readerId) {

        if (readerId == null
                || readerId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Ma doc gia khong duoc de trong");
        }

        this.readerId =
            readerId.trim().toUpperCase(Locale.ROOT);
    }

    public void setFullName(String fullName) {

        if (fullName == null
                || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Ho ten khong duoc de trong");
        }

        this.fullName = fullName.trim();
    }

    public void setPhone(String phone) {

        if (phone == null) {
            throw new IllegalArgumentException(
                "So dien thoai khong hop le");
        }

        this.phone = phone.trim();
    }

    public void setRegisterDate(
            LocalDate registerDate) {

        if (registerDate == null) {
            throw new IllegalArgumentException(
                "Ngay dang ky khong hop le");
        }

        this.registerDate = registerDate;
    }

    public void setBorrowingCount(
            int borrowingCount) {

        if (borrowingCount < 0) {
            throw new IllegalArgumentException(
                "So sach dang muon khong duoc am");
        }

        this.borrowingCount = borrowingCount;
    }

    public void setUnpaidFine(int unpaidFine) {

        if (unpaidFine < 0) {
            throw new IllegalArgumentException(
                "Tien phat khong duoc am");
        }

        this.unpaidFine = unpaidFine;
    }

    // 5. CHUYEN THANH CHUOI CSV

    public String toCsvLine() {

        return escapeCsv(readerId) + ","
             + escapeCsv(fullName) + ","
             + escapeCsv(phone) + ","
             + registerDate + ","
             + borrowingCount + ","
             + unpaidFine;
    }

    private static String escapeCsv(String value) {

        if (value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r")) {

            return "\""
                + value.replace("\"", "\"\"")
                + "\"";
        }

        return value;
    }

    // 6. DOC DU LIEU TU CSV

    public static Reader fromCsvLine(String line) {

        String[] parts = line.split(
            ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)",
            -1
        );

        if (parts.length != 6) {
            throw new IllegalArgumentException(
                "Dong CSV doc gia khong hop le");
        }

        return new Reader(
            unescapeCsv(parts[0]),
            unescapeCsv(parts[1]),
            unescapeCsv(parts[2]),
            LocalDate.parse(parts[3].trim()),
            Integer.parseInt(parts[4].trim()),
            Integer.parseInt(parts[5].trim())
        );
    }

    private static String unescapeCsv(String value) {

        value = value.trim();

        if (value.length() >= 2
                && value.startsWith("\"")
                && value.endsWith("\"")) {

            value = value.substring(
                1, value.length() - 1
            );

            value = value.replace("\"\"", "\"");
        }

        return value;
    }

    // 7. HIEN THI THONG TIN
    

    @Override
    public String toString() {

        return "Reader{"
            + "readerId='" + readerId + '\''
            + ", fullName='" + fullName + '\''
            + ", phone='" + phone + '\''
            + ", registerDate=" + registerDate
            + ", borrowingCount=" + borrowingCount
            + ", unpaidFine=" + unpaidFine
            + '}';
    }
}
