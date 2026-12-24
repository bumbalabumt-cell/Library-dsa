package mypack;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException; 

public class Main {
    private static void enableUtf8Console() {
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
            return;
        }
        try {
            new ProcessBuilder("cmd", "/c", "chcp 65001 >nul").inheritIO().start().waitFor();
        } catch (Exception e) {
            // Bo qua: chuong trinh van chay, chi co the hien thi sai dau
        }
    }

    public static void main(String[] args) {
        enableUtf8Console();
        try {
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8"));
            System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
        }

        BookService bookService = new BookService();
        ReaderService readerService = new ReaderService();
        BorrowService borrowService = new BorrowService(bookService, readerService);
        StatsService statsService = new StatsService(bookService, borrowService);

        new Menu(bookService, readerService, borrowService, statsService).run();
    }
}
