# Hệ thống quản lý thư viện

Đồ án môn Cấu trúc dữ liệu và giải thuật (DSA), Java

**Nhóm:** 5

## Thành viên

| STT | MSSV     | Họ và tên            |
|-----|----------|----------------------|
| 1   | 25133077 | Nguyễn Ngọc Bảo Trân |
| 2   | 25133035 | Phạm Thái Kỳ         |
| 3   | 25133064 | Phạm Ngọc Hiếu Thảo  |
| 4   | 25133051 | Phạm Phương Nhi      |

## Cách chạy chương trình

Yêu cầu: JDK 17 trở lên.

### Cách 1: Chạy bằng IDE (IntelliJ IDEA, Eclipse, VS Code)
1. Clone hoặc tải repository về máy.
2. Mở thư mục dự án bằng IDE.
3. Mở file `Main.java` và bấm Run.

### Cách 2: Chạy bằng PowerShell (tại thư mục gốc dự án)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out Main
```

### Sử dụng
Nhập số tương ứng trên menu:
- 1–6: quản lý sách
- 7–10: mượn, trả, sách đang mượn, sách quá hạn
- 11: top 10 sách mượn nhiều
- 12: lưu dữ liệu
- 0: lưu và thoát
