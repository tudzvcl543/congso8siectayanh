# Cổng 08 · Bản chạy trên máy

Đọc TAP-DEMO.txt trước khi chạy. Bản mã nguồn dùng đường dẫn FlutterApp/lib/demo.dart để giữ lại giao diện cũ của nhóm. Tại FlutterApp chạy `flutter pub get` rồi `flutter run -t lib/demo.dart`. Backend dùng Node.js 22 tại backend, chạy `npm ci --ignore-scripts`, `npm test`, `npm start`. Mở riêng AndroidAdmin trong Android Studio. Hai file CMD dành cho gói Windows có sẵn node.exe và hai APK.

Admin có đăng nhập, sự kiện, chi tiết, báo cáo, soát vé và lịch sử. Danh sách và báo cáo dùng RecyclerView. Trang quản trị demo tập trung tạo sự kiện, không kết nối toàn bộ màn quản lý cũ. APK Admin 11 dùng bản rút gọn Activity và ZXing trong thư mục AdminAPK bên cạnh gói nguồn, thay cho AppCompat và ML Kit trong AndroidAdmin. Gói nguồn Gradle chưa được build trên Windows. Dùng dữ liệu thử. Mật khẩu tạm cho từng vai trò, không dùng tài khoản thật.

Flutter có đăng nhập, danh sách sự kiện, chi tiết, loại vé, xác nhận, ví vé và vé QR. Thanh toán giả lập. API không bao gồm toàn bộ nghiệp vụ chuyển nhượng, giảm giá và giữ ghế. Chưa kết nối dịch vụ Supabase hay Render.
