Phần 1: Báo cáo phân tích và thiết kế giải pháp
1. Phân tích bài toán (I/O)
   Input: userId (Người mua), productId (iPhone 15), quantity (Số lượng mua, thường là 1).

Dữ liệu hiện tại: Product.stock = 5.

Output mong đợi: * Thành công: Tạo đơn hàng, stock giảm đi đúng số lượng, phản hồi "Đặt hàng thành công".

Thất bại: Nếu kho không đủ, phản hồi "Hết hàng". Nếu có tranh chấp (nhiều người mua cùng lúc), phản hồi "Hệ thống bận".

Ràng buộc: Không bao giờ để stock < 0.

2. Đề xuất giải pháp: Pessimistic Locking (Khóa bi quan)
   Trong bối cảnh Flash Sale, hàng nghìn request đổ về trong 1 giây cho 1 bản ghi duy nhất (iPhone 15).

Tại sao chọn Pessimistic Lock (LockModeType.PESSIMISTIC_WRITE): Khi Thread A đọc số lượng kho để kiểm tra, nó sẽ "khóa" dòng đó lại ở mức Database (tương đương SELECT ... FOR UPDATE). Thread B muốn đọc sẽ phải xếp hàng đợi cho đến khi Thread A hoàn tất Transaction (Commit/Rollback).

Ưu điểm: Tuyệt đối không bị "bán lố". Phù hợp với dữ liệu bị tranh chấp cực cao trong thời gian ngắn.

3. Thiết kế các bước thực hiện
   Bắt đầu Transaction.

Truy vấn Product bằng ID kèm theo LockMode.PESSIMISTIC_WRITE.

Kiểm tra điều kiện: Nếu product.getStock() < quantity -> Ném ngoại lệ "Hết hàng".

Thực thi: Trừ stock trong bộ nhớ, gọi session.update().

Tạo đơn hàng: Lưu bản ghi vào bảng Orders.

Commit Transaction: Lúc này khóa (Lock) mới được giải phóng cho người tiếp theo.

Xử lý ngoại lệ: Nếu có lỗi tranh chấp hoặc timeout, trả về thông báo thân thiện