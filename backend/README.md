# Cổng 08 · Node.js + Express

Nguồn duy nhất là 11 bảng public của database/01_create_tables.sql. backend/schema.sql chỉ kiểm tra sự tồn tại. Không đọc, xóa hay nhập tự động dữ liệu demo cong08 cũ. Tải lại vé trước khi chạy offline. Không gửi hàng đợi thử của hệ thống cũ vào hệ thống mới.

## Chạy thử
Từ backend dùng Node.js 22, chạy npm ci --ignore-scripts, npm test, npm start. Giữ nguyên thư mục database bên cạnh backend. PGlite sẽ nạp 01 và 02 vào kho thử local khi trống. Truy cập http://127.0.0.1:8000/docs hoặc http://10.0.2.2:8000 trên máy ảo. Mật khẩu thử hiện ở terminal và đổi khi khởi động lại.

## Supabase
Dùng database/01_create_tables.sql trên dự án thử mới, chỉ chạy 02 trên CSDL trống với identity mới. Không chạy seed trên dữ liệu thật. Nếu Nga đã tạo các bảng thì chỉ kết nối và kiểm tra. Giới hạn quyền Data API và bật RLS trước khi đưa lên mạng. Dùng user PostgreSQL có quyền cần thiết, TLS và DATABASE_URL dạng Session pooler. Render dùng repo root. Đặt JWT_SECRET ngẫu nhiên tối thiểu 32 ký tự, ADMIN_PHONE, GATE_PHONE, CUSTOMER_PHONE đúng số điện thoại trong nguoi_dung và ADMIN_PASSWORD, GATE_PASSWORD, CUSTOMER_PASSWORD riêng biệt. Chế độ remote không tự tạo bảng hoặc seed. Kiểm tra GET /health. Dịch vụ congso8siectayanh-node đã dùng Supabase. Xem README ở thư mục gốc để cấu hình chứng chỉ TLS.

## Tích hợp
POST /auth/login với {"username":"gate","password":"<mật khẩu>"} trả {"access_token":"<JWT>","token_type":"bearer","role":"gate","vai_tro":"NHAN_VIEN"}. Gửi Authorization Bearer kèm JWT cho API riêng. Ba tài khoản thử ánh xạ theo số điện thoại và vai trò trong CSDL, chưa phải đăng nhập cá nhân bằng OTP.

- admin (QUAN_TRI) quản lý và soát vé. POST /events, PUT /events/:id, DELETE /events/:id chuyển DA_HUY để giữ lịch sử. Dùng ten, mo_ta, dia_diem, bat_dau, ket_thuc, anh_bia, trang_thai. Nếu gửi thêm capacity và price_vnd thì tạo hoặc sửa loại Thuong khi sự kiện chỉ có một loại. GET /statistics gồm cả bản nháp.
- /loai-ve, /khu-vuc, /ghe dùng GET, POST và PUT, DELETE với /:id. GET trả items, lọc theo su_kien_id hoặc khu_vuc_id cho ghế. Ví dụ cụ thể trên Swagger.
- customer (KHACH_HANG) xem GET /events, lấy ticket_types[].id đúng sự kiện cho POST /orders với {"event_id":1,"ticket_type_id":1,"quantity":1}. Có thể thêm ghe_id. Thanh toán giả lập, mỗi đơn một vé. GET /my-tickets lấy qr_token. Không cố định loại vé 1 trong Flutter.
- gate (NHAN_VIEN) chỉ xem thống kê và soát vé. GET /soat-ve/tai-truoc?event_id=1 trả {"event_id":1,"tickets":[{"id":1,"event_id":1,"qr_token":"QR","name":"Tên","used":0}]}. POST /soat-ve/quet với {"event_id":1,"qr_token":"QR","cong":"A"} trả {"ticket_id":1,"result":"HOP_LE"}. Dùng giá trị quét thực tế thay QR.
- POST /soat-ve/dong-bo nhận 1–500 lượt mỗi lần. Ví dụ minh họa
```json
{"scans":[{"ma_lan_quet":"a83e6670-1349-47c5-809e-034fd1663c51","ma_ve":"QR","su_kien_id":1,"thoi_gian_quet":1760000000000,"cong":"A"}]}
```
```json
{"results":[{"scan_id":"a83e6670-1349-47c5-809e-034fd1663c51","ma_lan_quet":"a83e6670-1349-47c5-809e-034fd1663c51","ticket_id":1,"result":"HOP_LE","ket_qua":"HOP_LE"}]}
```
ma_ve là nội dung QR (ve.ma_qr), thời gian là mili giây Unix. Giữ UUID khi thử lại. Cũng nhận scan_id, qr_token, event_id. Người quét lấy từ JWT. Kiểm tra từng kết quả HOP_LE, DA_DUNG, SAI_SU_KIEN, TRUNG_MA_DONG_BO, VE_KHONG_TON_TAI hoặc VE_KHONG_HOP_LE. Hai trường hợp cuối không ghi quet_ve vì ràng buộc khóa ngoại và trạng thái. HTTP 401 đăng nhập lại, 403 sai quyền, lỗi mạng giữ hàng đợi.

Chưa có API chuyển nhượng, tạo giữ chỗ và áp mã giảm giá. Chưa thay đổi mã Android và Flutter. Chỉ dùng dữ liệu thử.
