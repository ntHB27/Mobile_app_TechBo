# SportsBooking Android app

Native Android app in Kotlin and Jetpack Compose. It talks to the Spring Boot API in `../backend`.

## Requirements
- Android Studio (2026.2 or newer), which brings the JDK and the Android SDK
- The backend running on your computer: see [../backend/README.md](../backend/README.md)

## Run
1. Start the backend (`docker compose up -d mysqldb`, then `./mvnw spring-boot:run` in `backend/`).
2. Open the `android/` folder in Android Studio and wait for Gradle sync.
3. Choose an emulator or plug in a phone, then press Run.

The app calls `http://10.0.2.2:8080/api/v1/`, which is your computer as seen from the emulator.
On a real phone, put your computer's Wi-Fi IP in `android/local.properties` (this file is not committed):
```properties
api.url=http://192.168.1.10:8080/api/v1/
```
Phone and computer must be on the same Wi-Fi.

If the emulator shows "Không có kết nối mạng" while the backend is running, `10.0.2.2` is blocked on your computer.
Forward the port instead, then set `api.url=http://127.0.0.1:8080/api/v1/` and run the app again:
```bash
adb reverse tcp:8080 tcp:8080    # again after every emulator restart
```

From the command line: `./gradlew assembleDebug` builds `app/build/outputs/apk/debug/app-debug.apk`,
`./gradlew lintDebug testDebugUnitTest` runs lint and the unit tests.

## Test data
The backend makes the **first account that registers an admin**. To try every role:
1. Register `admin@demo.vn`: this is the admin.
2. Register `owner@demo.vn`, then log in as admin → Tài khoản → Quản lý người dùng → **Lên chủ sân**. Log in again as the owner.
3. As the owner: Tài khoản → Sân của tôi → **+** to add a venue (with a bank account for VietQR), then **Sân con** to add courts.
4. As admin: Tài khoản → Duyệt sân → **Duyệt**.
5. Register `player@demo.vn` and book a slot: Trang chủ → venue → Đặt sân → pick times → pay → "Tôi đã chuyển khoản".
6. As the owner: Tài khoản → Đơn đặt sân của khách → **Đã nhận tiền**.

## What to try for errors
- Turn on airplane mode: every list shows "Không có kết nối mạng" with a **Thử lại** button.
- Deny the location permission on the "Gần tôi" tab: the app explains and offers to open settings.
- Deny the notification permission: notifications still show in the "Thông báo" tab.
- Leave a form field empty or type a bad email or phone number: the field shows what is wrong.

## Code map
- `data/`: Retrofit APIs and models, one file per feature; `Session` keeps the login token.
- `ui/<feature>/`: the screens; `ui/*Routes.kt`: each feature's navigation routes.
- `ui/common/`: shared loading, error and empty states, page title bar, text field.
