# Cổng 08 • Đề 24

[Trạng thái API](https://congso8siectayanh-node.onrender.com/health) · [Swagger](https://congso8siectayanh-node.onrender.com/docs/) · [Sự kiện](https://congso8siectayanh-node.onrender.com/events)

## Demo online

Mở riêng AndroidAdmin trong Android Studio. Chạy FlutterApp bằng `flutter pub get` rồi `flutter run`. Cả hai dùng cùng máy chủ Render. Chờ /health trả về ok trước khi đăng nhập. Trong mục Environment của dịch vụ congso8siectayanh-node, chủ dịch vụ xem ADMIN_PASSWORD cho admin, GATE_PASSWORD cho gate và CUSTOMER_PASSWORD cho customer. Không đưa JWT_SECRET vào ứng dụng.

1. Admin tạo sự kiện hoặc chọn một sự kiện mẫu còn vé.
2. Customer tải lại danh sách, đặt một vé, mở ví và sao chép mã QR.
3. Gate chọn đúng sự kiện, tải trước sau khi mua, bật ngoại tuyến, nhập mã và thử lại cùng mã. Đồng bộ rồi kiểm tra lịch sử. Tắt ngoại tuyến và quét lại để xác nhận máy chủ báo đã dùng.
4. Admin tải lại báo cáo. Customer tải lại ví vé. Kiểm tra số vé đã dùng và doanh thu.

Render đang kết nối PostgreSQL bên ngoài trên Supabase qua Session Pooler, có 11 bảng bật RLS. Kiểm tra /health trả về storage = external. Sự kiện Kiểm thử QR Supabase 08 đã hết vé. Dùng sự kiện 10 còn vé hoặc tạo sự kiện mới khi demo. Thanh toán mô phỏng.

Dùng thư mục gốc repo, cấu hình DATABASE_URL và các biến trong backend/README.md. Start Command: `NODE_EXTRA_CA_CERTS="$PWD/backend/prod-ca-2021.crt" bash backend/render-start.sh`. Thiếu DATABASE_URL thì script chuyển về dữ liệu tạm nếu đã cài PostgreSQL nhúng. Không chạy check-demo.js trên dữ liệu thật vì bài thử tạo hai vé và lịch sử quét.

Chạy thử trên máy theo DEMO.md. Đổi địa chỉ trong hai ứng dụng thành `http://10.0.2.2:8000` khi sử dụng máy ảo với máy chủ local.

# congso8siectayanh
** Danh sách thành viên **
Trần Tuấn Tú - 241A010591
Nguyễn Thanh Tiến - 231A010705
Lê Thiên Nga - 253A010012
Đỗ Nhật Long - 241A010052
