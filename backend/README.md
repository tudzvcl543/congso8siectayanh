# Backend demo tuần 11

API cho luồng Flutter đặt một vé và Android Admin kiểm tra QR online. Demo có một sự kiện và một loại vé. SQLite cục bộ lưu vé và trạng thái soát vé để nhóm tích hợp trước khi có SQL của Nga. Đây là phạm vi demo. Các nghiệp vụ giữ chỗ, tồn kho, thanh toán và soát vé offline nằm ngoài bản này.

## Chạy local

Yêu cầu Python 3.12. Chạy từ thư mục `backend/`:

```bash
python -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
export DEMO_CUSTOMER_PASSWORD="$(python -c 'import secrets; print(secrets.token_urlsafe(18))')"
export DEMO_GATE_PASSWORD="$(python -c 'import secrets; print(secrets.token_urlsafe(18))')"
python -m uvicorn main:app --host 0.0.0.0 --port 8000
```

Hai tài khoản thử có tên `customer` (Flutter) và `gate` (Admin). Dùng mật khẩu từ hai biến môi trường tương ứng. Swagger UI ở `/docs`, kiểm tra dịch vụ ở `GET /health`. Android Emulator dùng `http://10.0.2.2:8000` khi backend chạy trên máy host. Nếu app chặn HTTP, cấu hình chỉ cho phép HTTP ở bản debug hoặc dùng URL HTTPS khi triển khai.

Khi chạy demo trên hosting, đặt hai mật khẩu qua biến môi trường, chạy một worker và dùng `DEMO_DB_PATH` trỏ tới ổ đĩa lưu trữ lâu dài nếu cần giữ vé qua lần khởi động lại. Token đăng nhập giữ trong bộ nhớ, hết hiệu lực khi backend khởi động lại hoặc khi tài khoản đó đăng nhập lần nữa.

## Hợp đồng API

JSON sử dụng `Content-Type: application/json`. Với API cần đăng nhập, gửi `Authorization: Bearer <access_token>`. Mã mẫu dưới đây chỉ minh họa hình dạng dữ liệu.

| API | Request | Response |
|---|---|---|
| `POST /auth/login` | `{"username":"customer","password":"<mật khẩu thử>"}` | `200 {"access_token":"<token>","token_type":"bearer","role":"customer"}` |
| `GET /events` | Không có body | `200 {"events":[{"id":1,"name":"Hội chợ sinh viên","ticket_types":[{"id":1,"name":"Vé thường","price_vnd":50000}]}]}` |
| `POST /orders` | Token `customer` và `{"event_id":1,"ticket_type_id":1,"quantity":1}` | `201 {"order_id":1,"total_vnd":50000,"tickets":[{"id":1,"event_id":1,"qr_token":"<mã ngẫu nhiên>"}]}` |
| `POST /check-ins` | Token `gate` và `{"event_id":1,"qr_token":"<nội dung đọc từ QR>"}` | `200 {"result":"HOP_LE","ticket_id":1}` lần đầu. Quét lại trả `DA_DUNG`. Sai sự kiện trả `{"result":"SAI_SU_KIEN"}`. |

**Tiến:** dùng nguyên giá trị `tickets[0].qr_token` làm nội dung QR, đồng thời giữ `event_id` của vé. **Long:** lấy `event_id` tại cổng, gửi cùng nội dung QR và đọc trường `result` để hiển thị kết quả.

Thông tin đăng nhập sai hoặc thiếu token trả `401`, sai vai trò trả `403`. Loại vé hoặc QR không tồn tại trả `404` với `detail` tương ứng là `TICKET_TYPE_NOT_FOUND` hoặc `VE_KHONG_TON_TAI`. Body sai định dạng hoặc đặt nhiều hơn một vé trả `422`.

## Kiểm tra bản tích hợp

Đăng nhập từng vai trò, lấy sự kiện, đặt một vé, quét vé đúng sự kiện, rồi quét lại cùng mã. Kết quả lần lượt là `HOP_LE` và `DA_DUNG`. Thử thêm QR sai sự kiện để xác minh mã đó vẫn quét được ở đúng cổng.

## Deploy demo trên Render

Blueprint `render.yaml` ở thư mục gốc. Khi kết nối repo với Render, chọn nhánh chứa Blueprint (`backend/demo-deploy` nếu PR còn mở, `main` sau khi merge). Nhập hai mật khẩu thử riêng qua biến môi trường khi Render hỏi. Sau khi deploy, dùng URL HTTPS của dịch vụ, kiểm tra `/health` và chạy thử luồng đặt vé, quét QR trong `/docs`.

Gói miễn phí dùng ổ đĩa tạm. Vé demo có thể mất khi dịch vụ khởi động lại hoặc deploy phiên bản mới. Dùng dữ liệu thử trong bản này.
