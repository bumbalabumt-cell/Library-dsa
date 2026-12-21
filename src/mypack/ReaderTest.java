
package mypack;

import java.time.LocalDate;

public class ReaderTest {

    public static void main(String[] args) {

        Reader reader = new Reader(
            "R001",
            "Nguyen Van An",
            "0901234567"
        );

        // Test 1: Ma doc gia
        check("Reader ID",
            reader.getReaderId().equals("R001"));

        // Test 2: Ho ten
        check("Full name",
            reader.getFullName().equals(
                "Nguyen Van An"));

        // Test 3: So dien thoai
        check("Phone",
            reader.getPhone().equals(
                "0901234567"));

        // Test 4: Ngay dang ky
        check("Register date",
            reader.getRegisterDate().equals(
                LocalDate.now()));

        // Test 5: So sach mac dinh
        check("Default borrowing count",
            reader.getBorrowingCount() == 0);

        // Test 6: Tien phat mac dinh
        check("Default unpaid fine",
            reader.getUnpaidFine() == 0);

        // Test 7: Cap nhat thong tin
        reader.setFullName("Tran Van Binh");
        reader.setPhone("0987654321");

        check("Update information",
            reader.getFullName().equals(
                "Tran Van Binh")
            && reader.getPhone().equals(
                "0987654321"));

        // Test 8: Cap nhat so sach
        reader.setBorrowingCount(2);

        check("Update borrowing count",
            reader.getBorrowingCount() == 2);

        // Test 9: Cap nhat tien phat
        reader.setUnpaidFine(10000);

        check("Update unpaid fine",
            reader.getUnpaidFine() == 10000);

        // Test 10: Chuyen thanh CSV
        String csv = reader.toCsvLine();

        check("Export CSV",
            csv.equals(
                "R001,Tran Van Binh,0987654321,"
                + reader.getRegisterDate()
                + ",2,10000"));

        // Test 11: Doc lai CSV
        Reader restored =
            Reader.fromCsvLine(csv);

        check("Import CSV",
            restored.getReaderId().equals(
                reader.getReaderId())
            && restored.getFullName().equals(
                reader.getFullName())
            && restored.getPhone().equals(
                reader.getPhone())
            && restored.getRegisterDate().equals(
                reader.getRegisterDate())
            && restored.getBorrowingCount() == 2
            && restored.getUnpaidFine() == 10000);

        // Test 12: Chuan hoa ma doc gia
        Reader normalized = new Reader(
            " r002 ",
            " Le Van C ",
            " 0912345678 "
        );

        check("Normalize reader data",
            normalized.getReaderId().equals("R002")
            && normalized.getFullName().equals(
                "Le Van C")
            && normalized.getPhone().equals(
                "0912345678"));

        // Test 13: Khong cho so sach am
        boolean rejected = false;

        try {
            reader.setBorrowingCount(-1);
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        check("Reject negative borrowing",
            rejected);

        // Test 14: Khong cho tien phat am
        rejected = false;

        try {
            reader.setUnpaidFine(-5000);
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        check("Reject negative fine",
            rejected);

        Reader special = new Reader(
            "R003",
            "Nguyen, Van \"An\"",
            "0901112222"
        );

        Reader specialRestored =
            Reader.fromCsvLine(
                special.toCsvLine());

        check("CSV special characters",
            special.getFullName().equals(
                specialRestored.getFullName()));

        System.out.println("--------------------");
        System.out.println("ALL READER TESTS PASSED");
    }

    private static void check(
            String name, boolean passed) {

        if (!passed) {
            throw new AssertionError(
                name + ": FAIL");
        }

        System.out.println(name + ": PASS");
    }
}
