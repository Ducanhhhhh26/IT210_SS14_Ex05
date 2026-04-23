# Giải thích bài tập Rikkei Flash-Payment

## Phần 1: Thiết kế kiến trúc (Architecture Design)

**1. Xác định các Module (Entity & Mối quan hệ):**
- `UserWallet`: Quản lý số dư người mua.
- `Vendor`: Quản lý ví tiền nhà cung cấp.
- `Product`: Quản lý hàng hoá, nối với `Vendor` (Many-to-One).
- `Order`: Đơn hàng tổng quát lưu tổng tiền và trạng thái.
- `OrderDetail`: Lưu lịch sử từng món hàng, nối với `Order` và `Product` (Many-to-One).

**2. Luồng dữ liệu (Data Flow):**
- Console (Menu) -> `PaymentOrderService` -> `VendorPaymentService` -> `PaymentDao` (DB).
- Quản lý Transaction:
    - Phương thức `checkout()` dùng `@Transactional(propagation = Propagation.REQUIRED)` bao bọc cả giao dịch tổng.
    - Vòng lặp giao dịch gọi hàm của `VendorPaymentService` cho từng món. Nếu bất kỳ vendor nào gặp sự cố (văng Exception),
  toàn bộ transaction ở `PaymentOrderService` sẽ lập tức bị Rollback, đảm bảo tính nguyên tử.

## Phần 2: Phân tích rủi ro (Edge Cases)

**1. Kịch bản 1: Lỗi hết kho giữa chừng**
- *Tình huống*: Mua thành công sản phẩm từ Vendor A, chuyển sang xử lý mua từ Vendor B thì số lượng tồn kho = 0.
- *Xử lý*: Hệ thống quăng Exception. Cơ chế Transaction tổng sẽ kích hoạt Rollback, tự động trả kho của Vendor 
A về như cũ và không lưu Order.

**2. Kịch bản 2: Thiếu tiền thanh toán**
- *Tình huống*: Chạy vòng lặp tính xong chi phí các món, chuyển tiền vào ví vendor xong,
nhưng tiền tổng lại lớn hơn số dư ví của khách hàng.
- *Xử lý*: Có câu lệnh check điều kiện số dư so với Total ở cuối hàm. Nếu thiếu, văng Exception khiến 
Transaction tự động lật lại toàn bộ tiền đã cộng cho Vendor và hoàn lại toàn bộ kho.

**3. Kịch bản 3: Đầu vào độc hại (Gây sập chương trình âm tiền/crash)**
- *Tình huống*: Người dùng nhập số lượng âm (kẻ gian trục lợi) hoặc nhập chữ cái vào phần "ID sản phẩm".
- *Xử lý*: Validate số lượng > 0 ở mức API. Bọc đoạn nhập liệu console bằng `try-catch (NumberFormatException)`,
in ra thông báo lỗi người dùng thay vì bung crash thoát ứng dụng.