# Cổng 08 • Đề 24

[Trạng thái API](https://congso8siectayanh-node.onrender.com/health) · [Swagger](https://congso8siectayanh-node.onrender.com/docs/) · [Sự kiện](https://congso8siectayanh-node.onrender.com/events)

## Demo online

Mở riêng AndroidAdmin trong Android Studio. Chạy FlutterApp bằng `flutter pub get` rồi `flutter run`. Cả hai dùng cùng máy chủ Render. Chờ /health trả về ok trước khi đăng nhập. Trong mục Environment của dịch vụ congso8siectayanh-node, chủ dịch vụ xem ADMIN_PASSWORD cho admin, GATE_PASSWORD cho gate và CUSTOMER_PASSWORD cho customer. Không đưa JWT_SECRET vào ứng dụng.

1. Admin tạo sự kiện hoặc chọn một sự kiện mẫu còn vé.
2. Customer tải lại danh sách, đặt một vé, mở ví và sao chép mã QR.
3. Gate chọn đúng sự kiện, tải trước sau khi mua, bật ngoại tuyến, nhập mã và thử lại cùng mã. Đồng bộ rồi kiểm tra lịch sử. Tắt ngoại tuyến và quét lại để xác nhận máy chủ báo đã dùng.
4. Admin tải lại báo cáo. Customer tải lại ví vé. Kiểm tra số vé đã dùng và doanh thu.

PostgreSQL 17 demo tạo lại 11 bảng và dữ liệu mẫu mỗi lần khởi động. Thanh toán mô phỏng. Chưa kết nối Supabase. Render Free dùng Node, thư mục gốc repo, Build Command `cd backend && npm ci --ignore-scripts && npm install --ignore-scripts --no-save @embedded-postgres/linux-x64@17.12.0-beta.19`, Start Command `bash backend/render-start.sh`. Cần ba mật khẩu trên và JWT_SECRET ngẫu nhiên từ 32 ký tự. Khi có Supabase, thiết lập DATABASE_URL và ánh xạ số điện thoại theo backend/README.md. Chế độ này không tự nạp dữ liệu mẫu.

Chạy thử trên máy theo DEMO.md. Đổi địa chỉ trong hai ứng dụng thành `http://10.0.2.2:8000` khi sử dụng máy ảo với máy chủ local.

# congso8siectayanh
** Danh sách thành viên **
Trần Tuấn Tú - 241A010591
Nguyễn Thanh Tiến - 231A010705
Lê Thiên Nga - 253A010012
Đỗ Nhật Long - 241A010052
