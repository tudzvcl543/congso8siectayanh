# Cổng 08 • API Node.js và Express

Dùng Node.js 22. Tại thư mục backend chạy `npm ci --ignore-scripts`, `npm test` rồi `npm start`. Mở http://127.0.0.1:8000 và /docs. Trên máy ảo Android dùng http://10.0.2.2:8000.

Bản local dùng PGlite tại data/ và sinh mật khẩu thử cho gate và customer mỗi lần khởi động. Chỉ dùng dữ liệu thử. Đăng nhập POST /auth/login với username và password rồi dùng access_token làm Bearer JWT trong 8 giờ.

- gate tạo và sửa sự kiện, xem thống kê, GET /soat-ve/tai-truoc?event_id=1, POST /soat-ve/quet và POST /soat-ve/dong-bo. Giữ nguyên scan_id khi gửi lại lượt quét ngoại tuyến.
- customer đặt một vé mỗi yêu cầu POST /orders và xem GET /my-tickets. Đây là tài khoản khách dùng chung cho demo.

## Supabase và Render

Chạy schema.sql trong SQL Editor của dự án Supabase thử riêng. Schema cong08 độc lập với database/ hiện có, chưa chuyển dữ liệu cũ. Giữ schema ngoài Data API công khai. Dùng Render Blueprint ở gốc repo và chọn nhánh backend/nodejs-express. Đặt DATABASE_URL bằng chuỗi PostgreSQL session pooler có mật khẩu URL encoded, không kèm sslmode. Nếu cần, cấu hình NODE_EXTRA_CA_CERTS với chứng chỉ CA của dự án. Đặt GATE_PASSWORD và CUSTOMER_PASSWORD khác nhau. Render sinh JWT_SECRET. Không commit bí mật.

Kiểm tra /health trả PostgreSQL và thử luồng đặt vé, quét và đồng bộ trên HTTPS trước khi dùng. Nhánh này chỉ bổ sung backend, chưa tích hợp hai app trên main.
