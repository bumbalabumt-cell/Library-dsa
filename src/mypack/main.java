package mypack;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

// Diem vao chuong trinh. Chay tu thu muc goc du an (noi co thu muc data/).
public class Main {
    public static void main(String[] args) {
        // Xuat UTF-8 de hien thi dung dau tieng Viet (tren Windows nen chay "chcp 65001" truoc)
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
