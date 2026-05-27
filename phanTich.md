Phần 1 — Phân tích logic

Trong phương thức updateStock() hiện tại có 2 lỗi logic chính làm tồn kho bị sai lệch.

Lỗi 1: Sai loại Exception khi tồn kho âm
Quy tắc nghiệp vụ:

Không cho phép số lượng tồn kho xuống dưới 0

Code hiện tại:

if (newStock < 0) {
throw new IllegalStateException("Resulting stock would be negative");
}
Vì sao sai?

IllegalStateException thường dùng khi trạng thái hệ thống không hợp lệ.

Ở đây lỗi đến từ tham số đầu vào không hợp lệ (người dùng yêu cầu trừ quá số lượng hiện có).

Ví dụ:

Tồn kho hiện tại: 10
Gọi:
updateStock("P001", -15)

Kết quả:

newStock = -5

Đây là vi phạm nghiệp vụ đầu vào, nên phù hợp hơn với:

IllegalArgumentException
Lỗi 2: Quên lưu thay đổi xuống database

Code hiện tại:

product.setStockQuantity(newStock);

// productRepository.save(product);

Dòng save() bị comment.

Hậu quả

Chỉ cập nhật trên object trong RAM, không ghi vào database.

Ví dụ:

DB hiện tại

Product	Stock
P001	100

Gọi:

updateStock("P001", -10)

Trong memory:

stock = 90

Nhưng DB vẫn:

100

=> lần đọc tiếp theo dữ liệu vẫn sai.

Tổng số lỗi logic

Có 2 lỗi logic chính:

Sai loại exception (IllegalStateException → IllegalArgumentException)
Thiếu gọi productRepository.save(product)