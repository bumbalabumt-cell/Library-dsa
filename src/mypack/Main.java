package mypack;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

// Diem vao chuong trinh. Chay tu thu muc goc du an (noi co thu muc data/).
public class Main {
    // Tren Windows, doi bang ma cua cua so console sang UTF-8 de tieng Viet khong bi vo chu.
    // Khong lam gi tren he dieu hanh khac, va bo qua neu khong chay duoc.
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

        // Xuat UTF-8 de hien thi dung dau tieng Viet
        try {
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8"));
            System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            // UTF-8 luon duoc ho tro, giu nguyen System.out mac dinh
        }

        BookService bookService = new BookService();
        ReaderService readerService = new ReaderService();
        BorrowService borrowService = new BorrowService(bookService, readerService);
        StatsService statsService = new StatsService(bookService, borrowService);

        new Menu(bookService, readerService, borrowService, statsService).run();
    }
}
