# DATABASE - HỆ THỐNG QUẢN LÝ SỰ KIỆN VÀ VÉ

Thư mục này chứa các tài liệu và mã SQL phục vụ việc thiết kế, khởi tạo, quản lý và kiểm thử cơ sở dữ liệu của dự án.

## 1. Cấu trúc thư mục
```text
database/
├── README.md
├── 01_create_tables.sql
├── 02_insert_sample_data.sql
└── tests/
    ├── 01_check_database_counts.sql
    ├── 02_test_foreign_keys.sql
    ├── 03_test_giu_cho.sql
    ├── 04_test_quet_ve.sql
    ├── 05_test_chuyen_nhuong.sql
    ├── 06_test_ma_qr.sql
    ├── 07_test_trang_thai_ve.sql
    ├── 08_test_don_ve.sql
    ├── 09_test_loai_ve.sql
    ├── 10_test_ghe.sql
    ├── 11_test_ma_giam_gia.sql
    └── 12_test_nguoi_dung.sql
```

## 2. Nội dung các file
- `01_create_tables.sql`: Tạo cấu trúc các bảng, khóa chính, khóa ngoại và các ràng buộc dữ liệu.
- `02_insert_sample_data.sql`: Thêm dữ liệu mẫu phục vụ quá trình kiểm thử.
- `tests/`: Chứa 12 file SQL kiểm tra dữ liệu, khóa ngoại, giữ chỗ, quét vé, chuyển nhượng, mã QR, trạng thái vé, đơn vé, loại vé, ghế, mã giảm giá và người dùng.

## 3. Công nghệ sử dụng
- PostgreSQL
- Supabase

## 4. Thứ tự thực thi
1. Chạy `01_create_tables.sql` để khởi tạo cấu trúc cơ sở dữ liệu.
2. Chạy `02_insert_sample_data.sql` nếu cần tạo dữ liệu mẫu.
3. Chạy các file trong thư mục `tests/` để kiểm tra dữ liệu.

## 5. Lưu ý
- Kiểm tra nội dung SQL trước khi thực thi trên cơ sở dữ liệu dùng chung.
- File dữ liệu mẫu chỉ nên chạy trên môi trường thử nghiệm riêng.
- Không chạy lệnh `TRUNCATE`, `DROP` hoặc các lệnh xóa dữ liệu trên cơ sở dữ liệu dùng chung khi chưa được sự đồng ý của nhóm.
- Dữ liệu mẫu chỉ phục vụ mục đích kiểm thử, không phải dữ liệu người dùng thực tế.
