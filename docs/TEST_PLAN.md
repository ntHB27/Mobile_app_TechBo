# Test plan: SportsBooking (Android Kotlin + Spring Boot)

## Phạm vi và môi trường
- App Android (Compose, minSdk 26, targetSdk 37) và backend Spring Boot (Java 21), chạy với MySQL trong Docker (cổng 3307). Đăng nhập qua Firebase Auth; ảnh lưu trên Cloudinary; thanh toán bằng VietQR, cấu hình sandbox VNPay.
- Vai trò:
  - USER
  - OWNER
  - ADMIN: tài khoản đăng ký đầu tiên.
- Máy test: máy ảo API 37 và 1 điện thoại thật (Android 8–14). Khi chạy ở máy, nối backend bằng `adb reverse`.
- Dữ liệu test: 1 admin, 2 owner, mỗi owner 2 sân, mỗi sân 2 court, 3 user, 2 voucher.

## Functional: kiểm thử tự động (đã có, chạy trong CI)
- Backend: 20 unit test cho `BookingService` và `PaymentService`, gồm trùng slot, tính giá, voucher, hết hạn thanh toán.
- Android: `SlotSelectionTest` (chọn slot liên tiếp, bỏ chọn).
- CI chạy trên mỗi PR:
  - `assembleDebug lintDebug testDebugUnitTest`
  - `mvn package` và `-Dtest='*ServiceTest'`

## Functional: kiểm thử thủ công theo luồng
- **Auth**:
  - đăng ký, đăng nhập, quên mật khẩu;
  - sai mật khẩu, email trùng, bỏ trống field;
  - token hết hạn thì app tự đưa về màn đăng nhập.
- **Hồ sơ**: sửa thông tin, đổi mật khẩu (sai mật khẩu cũ), đăng xuất.
- **Sân**:
  - tìm sân theo tên, lọc theo môn;
  - xem chi tiết sân: court, đánh giá, nút chỉ đường mở Google Maps;
  - tab "Gần tôi" theo bán kính: khi cho phép vị trí, khi từ chối vị trí, khi tắt GPS.
- **Đặt sân**:
  - chọn slot → checkout → mã VietQR → "đã thanh toán" → màn hình thành công;
  - slot đã có người đặt thì bị khóa;
  - 2 user cùng đặt 1 slot: chỉ 1 người thành công;
  - booking chưa thanh toán bị tự hủy sau 10 phút.
- **Lịch đặt của tôi**: lọc theo trạng thái, hủy đặt theo chính sách hoàn tiền, đánh giá sau khi chơi (chỉ 1 lần).
- **Owner**:
  - tạo/sửa sân, upload ảnh bằng Photo Picker, thêm/xóa court;
  - kiểm tra validate form;
  - xác nhận thanh toán, từ chối, hoàn tiền.
- **Admin**: duyệt sân, nâng quyền và hạ quyền user. Sân chưa duyệt thì không hiện với user.
- **Thông báo**:
  - badge số chưa đọc, đánh dấu đã đọc;
  - thông báo hệ thống trong khoảng 60 giây khi có sự kiện;
  - trường hợp từ chối quyền thông báo.
- **Phân quyền ở API**: gọi `/v1/owner/**` và `/v1/admin/**` bằng token USER thì nhận 403; owner A không sửa được sân của owner B.

## Non-functional
- **Hiệu năng**:
  - API danh sách sân và lịch slot trả về dưới 1 giây (p95) với khoảng 500 sân;
  - app mở lần đầu dưới 3 giây, cuộn danh sách không giật.
- **Tải**: 50 request đồng thời vào cùng một slot thì không có booking trùng và không lỗi 500. Dùng JMeter hoặc k6.
- **Bảo mật**:
  - không có secret trong repo (`.env`, key Firebase);
  - HTTPS khi deploy;
  - kiểm tra chống SQL injection và XSS ở các ô tìm kiếm và đánh giá;
  - API không trả về dữ liệu của người khác.
- **Độ tin cậy**:
  - mất mạng giữa chừng thì app báo lỗi và có nút thử lại;
  - backend khởi động lại thì không mất booking;
  - scheduler chạy đúng giờ.
- **Tương thích**: API 26, 30 và 37; màn hình nhỏ và lớn, xoay ngang; chế độ tối; cỡ chữ lớn.
- **Khả dụng**: chữ tiếng Việt đúng dấu; có trạng thái đang tải, trống, lỗi trên mọi màn; nút đủ lớn (48dp); TalkBack đọc được các nút chính.
- **Bảo trì**: lint không có lỗi, CI xanh ở mọi PR, mỗi commit đều build được.
- **Triển khai**: chạy được `docker compose up` từ README; tag `v1.0.0` build được image.

## Tiêu chí đạt
- Toàn bộ test tự động xanh.
- 100% luồng thủ công ở trên qua trên máy ảo và máy thật.
- Không còn lỗi mức nghiêm trọng (crash, sai tiền, đặt trùng, lộ dữ liệu).
- Lỗi được ghi vào GitHub Issues, có các bước tái hiện và ảnh chụp.
