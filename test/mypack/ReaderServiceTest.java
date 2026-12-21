package mypack;

import java.time.LocalDate;

public class ReaderServiceTest {
    public static void main(String[] args) {
        ReaderService service = new ReaderService();
        Reader reader = new Reader(" r001 ", "Nguyen Van An", "0901234567");

        check("Add reader", service.addReader(reader));
        check("Reject duplicate", !service.addReader(reader));
        check("Reject invalid ID", !service.addReader("wrong", "An", "090"));
        check("Find by ID", service.findById(" r001 ") != null);
        check("Find missing", service.findById("R999") == null);
        reader.setFullName("Changed outside");
        check("Protect stored data",
                service.findById("R001").getFullName().equals("Nguyen Van An"));
        check("Update reader", service.updateReader("r001", "Tran Van Binh", "098"));
        check("Updated data", service.findById("R001").getFullName().equals("Tran Van Binh"));
        check("Invalid update", !service.updateReader("R001", "", "098")
                && service.findById("R001").getFullName().equals("Tran Van Binh"));
        check("List readers", service.getAll().size() == 1 && service.size() == 1);
        service.getAll().get(0).setReaderId("R999");
        check("Protect returned list", service.findById("R001") != null
                && service.findById("R999") == null);
        check("Can borrow", service.canBorrow("r001"));

        for (int i = 0; i < Config.MAX_BOOKS_PER_READER; i++) {
            if (!service.increaseBorrowing("R001")) {
                throw new AssertionError("Increase borrowing: FAIL");
            }
        }
        check("Borrowing count", service.findById("R001").getBorrowingCount()
                == Config.MAX_BOOKS_PER_READER);
        check("Borrowing limit", !service.canBorrow("R001")
                && !service.increaseBorrowing("R001"));
        check("Reject delete borrowing", !service.deleteReader("R001"));

        for (int i = 0; i < Config.MAX_BOOKS_PER_READER; i++) {
            if (!service.decreaseBorrowing("R001")) {
                throw new AssertionError("Decrease borrowing: FAIL");
            }
        }
        check("Return books", service.findById("R001").getBorrowingCount() == 0);
        check("Reject extra return", !service.decreaseBorrowing("R001"));
        check("Add fine", service.addFine("R001", 10000));
        check("Block borrowing with fine", !service.canBorrow("R001"));
        check("Reject delete with fine", !service.deleteReader("R001"));
        check("Reject negative fine", !service.addFine("R001", -1));
        check("Reject overflow", !service.addFine("R001", Integer.MAX_VALUE));
        check("Reject invalid payment", !service.payFine("R001", 10001)
                && !service.payFine("R001", 0));
        check("Partial payment", service.payFine("R001", 4000)
                && service.findById("R001").getUnpaidFine() == 6000);
        check("Pay remaining fine", service.payFine("R001", 6000)
                && service.canBorrow("R001"));
        check("Delete reader", service.deleteReader("R001")
                && service.findById("R001") == null);
        check("Reject missing delete", !service.deleteReader("R001"));
        check("Missing reader operations", !service.canBorrow("R999")
                && !service.decreaseBorrowing("R999")
                && !service.addFine("R999", 1000)
                && !service.payFine("R999", 1000));
        check("Error message", !service.getLastError().isEmpty());

        Reader restored = new Reader("R002", "Le Van C", "091",
                LocalDate.of(2025, 10, 1), 2, 5000);
        check("Load existing reader", service.addReader(restored)
                && service.findById("R002").getBorrowingCount() == 2
                && service.findById("R002").getUnpaidFine() == 5000
                && service.findById("R002").getRegisterDate().equals(restored.getRegisterDate()));
        check("Update preserves borrowing and fine",
                service.updateReader("R002", "Le Van D", "092")
                && service.findById("R002").getBorrowingCount() == 2
                && service.findById("R002").getUnpaidFine() == 5000);
        System.out.println("ALL READER SERVICE TESTS PASSED");
    }

    private static void check(String name, boolean passed) {
        if (!passed) {
            throw new AssertionError(name + ": FAIL");
        }
        System.out.println(name + ": PASS");
    }
}
