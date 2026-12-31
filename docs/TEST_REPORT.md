# Test report: SportsBooking

Ngày test: 31/12/2026. Bản test: `main` 85fbb39 (tree ef1721d). Làm theo `docs/TEST_PLAN.md`.

## Cách test
- **Tự động:**
  - Backend: `./mvnw test`.
  - Android: `./gradlew assembleDebug lintDebug testDebugUnitTest`.
- **API:**
  - Backend chạy local với MySQL 8 trong Docker.
  - Không dùng key Firebase thật. Bộ lọc token được thay bằng token test `test:<uid>:<ROLE>`, chỉ trong bản clone tạm.
  - Dữ liệu test: 1 admin, 2 owner, 2 user và 500 sân để đo hiệu năng.
  - Script gửi 67 request kiểm tra.
- **UI:**
  - Máy ảo API 37, nối backend qua `adb reverse`.
  - Đăng nhập bằng cách nạp token test vào session của app.
- **Chưa test được:**
  - Các phần cần key thật: đăng ký, đăng nhập, quên mật khẩu, nâng/hạ quyền, upload Cloudinary, VNPay, push FCM.
  - `docker compose up` với `.env` thật.
  - Máy thật, API 26 và API 30.

## Kết quả
- **Backend unit test:**
  - 20/20 ServiceTest đều qua.
  - `contextLoads` lỗi khi không có DB. CI và README chỉ chạy `*ServiceTest` nên không ảnh hưởng.
- **Android:**
  - Build qua.
  - Lint: 0 lỗi, 11 cảnh báo (UseKtx, NewerVersionAvailable…).
  - 5/5 unit test qua.
- **API:** 60/67 qua. Các mục lỗi là bug 1–4 bên dưới.
- **Hiệu năng (p95, 500 sân):**
  - Danh sách sân: 481 ms.
  - Gần tôi: 357 ms.
  - Tìm theo tên: 27 ms.
  - Lịch slot: 25 ms.
  - Tất cả đều đạt mục tiêu dưới 1 s.
- **Mở app lần đầu:** 2,9–4,4 s trên máy ảo, chưa đạt mục tiêu dưới 3 s. Cần đo lại trên bản release.
- **Hoạt động đúng:**
  - Phân quyền: USER bị chặn 403 ở API owner/admin; owner B không sửa hay xóa được sân của owner A.
  - Duyệt sân: sân chưa duyệt không hiện với user.
  - Tìm kiếm: tìm không dấu vẫn ra kết quả có dấu; lọc theo môn và theo bán kính đúng.
  - Đặt sân: báo trùng (409) khi đặt trùng hoặc chồng giờ tuần tự; khóa slot trong lịch.
  - Thanh toán và đánh giá:
    - user bấm "đã thanh toán", owner xác nhận;
    - đánh giá chỉ sau khi chơi và chỉ 1 lần;
    - user không xem, hủy hay đánh giá được booking của người khác.
  - Không bị SQL injection ở ô tìm kiếm. Mã HTML trong đánh giá hiện ra dưới dạng chữ, không chạy.
  - Scheduler tự hủy đơn chưa thanh toán sau 10 phút. Restart backend không mất booking.
  - Docker image build được.
- **UI hoạt động đúng:**
  - Đăng nhập, validate form.
  - Danh sách và chi tiết sân; Chỉ đường mở Google Maps.
  - Chọn slot (slot đã qua bị làm mờ), checkout, màn thanh toán, màn thành công.
  - Lịch đặt có lọc trạng thái.
  - Thông báo có badge và nhắc bật quyền.
  - Owner: xác nhận đơn, mở Photo Picker.
  - Báo lỗi mạng kèm nút "Thử lại".
  - Chế độ tối và chữ cỡ 1.3 không vỡ giao diện.

## Lỗi tìm được

| # | Mức | Lỗi | Tái hiện |
|---|---|---|---|
| 1 | Nghiêm trọng | **Đặt trùng giờ khi nhiều người đặt cùng lúc.** `createBooking` đếm booking chồng giờ rồi mới insert, không có lock. | 50 request đồng thời với các khung chồng nhau (17:30–18:30, 18:00–19:00, 18:00–20:00, 18:30–19:30) trên 1 court → 4 booking cùng được tạo. |
| 2 | Nghiêm trọng | **Scheduler tự hủy bị kẹt.** Unique index `(court_id, start_time, end_time, status)` không cho cùng 1 slot có 2 booking `CANCELED`. Lệnh hủy lỗi `Duplicate entry` làm rollback cả lô. | Slot có 1 booking đã hủy, đặt lại rồi không thanh toán. Sau 10 phút booking mới và mọi booking hết hạn khác vẫn ở `PENDING_PAYMENT` mãi, và slot bị khóa. |
| 3 | Nghiêm trọng | **Owner B thêm, sửa giá, xóa court trên sân của owner A.** `CourtService` không kiểm tra chủ sân. | Gọi `POST/PUT/DELETE /venues/{sân của A}/courts` bằng token owner B → 200/204. Court lạ hiện ra cho user ở màn chi tiết sân. |
| 4 | Nghiêm trọng (sai tiền) | **Hủy đơn chưa thanh toán vẫn tạo yêu cầu hoàn tiền.** `cancelBooking` tính tiền hoàn từ `depositAmount`, không xét đã trả chưa. Đơn chuyển `REFUND_PENDING` và slot bị khóa đến khi owner bấm "Đã hoàn tiền". | Đặt sân thanh toán toàn bộ, không chuyển khoản, bấm hủy → owner thấy "Hoàn 200.000 đ"; slot không đặt lại được (409). |
| 5 | Trung bình | **Sai mật khẩu hiện "Thiếu dữ liệu hoặc lỗi khác".** Firebase trả HTTP 400 khi sai mật khẩu, nhưng `AuthController` chỉ hiện "Sai thông tin đăng nhập" khi lỗi có chữ "401". | Đăng nhập với email đúng, mật khẩu sai. |
| 6 | Trung bình | **App gọi `10.0.2.2` bị chặn trên Android 17.** targetSdk 37 chặn app truy cập mạng nội bộ nếu không có quyền `ACCESS_LOCAL_NETWORK`, nên máy ảo API 37 luôn báo "Không có kết nối mạng". | Chạy app trên máy ảo API 37 với `api.url` mặc định. Cách vòng: `api.url=http://127.0.0.1:8080/api/v1/` trong `local.properties` và `adb reverse tcp:8080 tcp:8080`. |
| 7 | Nhỏ | Bỏ trống Quận/huyện ở form sân thì app chỉ báo "Lỗi máy chủ (400)". Form không validate trường này, còn backend trả 400 không kèm message. | Tạo sân, bỏ trống Quận/huyện. |
| 8 | Nhỏ | Tên thứ ở màn chọn giờ là tiếng Anh ("Thu", "Fri"). | Mở màn Đặt sân. |
| 9 | Nhỏ | Khi xoay ngang với cỡ chữ lớn, danh sách sân chỉ còn một dải hẹp. Nhãn "Thông báo" bị xuống dòng. | Cỡ chữ 1.3, xoay ngang. |

## Kết luận
Chưa đạt tiêu chí. Còn 4 lỗi nghiêm trọng: đặt trùng (1, 2), lộ quyền sửa sân (3) và sai tiền (4). Cần sửa các lỗi này rồi test lại, và test thêm những phần cần key thật trên máy thật.

## Test lại sau PR "Fix critical booking bugs"
- Lỗi 1–4 đã sửa:
  - **Lỗi 1:** khóa dòng court và dùng READ_COMMITTED khi tạo booking.
  - **Lỗi 2:** index slot không còn unique. Lúc khởi động, backend tự bỏ index unique cũ trên DB cũ.
  - **Lỗi 3:** chỉ chủ sân mới thêm, sửa, xóa được court.
  - **Lỗi 4:** đơn chưa thanh toán thì hủy luôn, không hoàn tiền.
- **Backend unit test:** 26/26 qua, trong đó có 6 test mới (`CourtServiceTest` và hủy đơn chưa thanh toán).
- **API:** 67/67 qua.
  - 50 request cùng slot → 1 booking.
  - 50 request khung chồng nhau → không có cặp chồng giờ.
  - Owner B sửa court của A → 403.
  - Hủy rồi đặt lại slot → được.
- **Scheduler:** slot đã có 1 booking hủy, booking mới quá hạn vẫn được hủy, log không còn `Duplicate entry`.
- **DB tạo từ bản cũ:** sau khi khởi động bản mới, index unique cũ được đổi thành index thường.
- **Còn lại:** các phần cần key thật chưa test.

## Test lại sau PR "Fix minor bugs from the test report"
- **Lỗi 5:** backend nhận ra mã lỗi sai email/mật khẩu của Firebase và trả 401 "Sai thông tin đăng nhập".
  - Có test mới `AuthServiceTest`.
  - Lỗi khác (ví dụ key không hợp lệ) vẫn không bị báo nhầm là sai mật khẩu.
  - Chưa thử với key thật.
- **Lỗi 6:** app mặc định gọi `127.0.0.1:8080` qua `adb reverse`. Trên máy ảo API 37, app tải được danh sách sân. README đã ghi cách chạy.
- **Lỗi 7:**
  - Form sân báo "Vui lòng nhập quận/huyện" (và thành phố) ngay trên app.
  - Backend trả message của lỗi validate, ví dụ "Quận/huyện không được để trống", thay vì 400 không có lý do.
- **Lỗi 8:** màn chọn giờ hiện "T5 31/12", "CN 03/01".
- **Lỗi 9:** cuộn danh sách thì ô tìm kiếm và hàng chip trượt đi. Khi xoay ngang với cỡ chữ 1.3, danh sách có thêm chỗ.
- **Kiểm tra chung:**
  - API test lại 67/67.
  - Backend 28/28 ServiceTest.
  - Android build, lint 0 lỗi, unit test qua.
