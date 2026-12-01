# Xiaomi Global Language V3 — Locked Edition
Prototype, chưa build hoặc thử trên Redmi K90. Không Accessibility, không overlay màn hình, không root.
## Build
JDK 17, Gradle 8.9, SDK 35. `gradle :app:assembleDebug` hoặc GitHub Actions Build APK. SDK 35 không chứng minh tương thích Android 17.
## ADB
`adb shell pm grant com.vietnhat.globallanguage android.permission.CHANGE_CONFIGURATION`
Chọn locale rồi áp dụng. API LocalePicker ẩn có thể bị chặn. Không thêm bản dịch thiếu.
## Shizuku
Cài Shizuku chính thức, khởi động qua Wireless debugging, cấp quyền trong app, chọn cấp quyền ADB. Cơ chế newProcess là API cũ, có thể không hoạt động trên bản Shizuku mới; khi đó dùng ADB máy tính. Không yêu cầu Trợ năng. Ngân hàng vẫn có thể phát hiện debugging hoặc Shizuku; không cam kết tương thích.
## RRO
Kiểm tra `adb shell cmd overlay list --user current com.android.settings`. Chỉ bật gói overlay đã cài và được ROM cho phép. Tắt bằng `adb shell cmd overlay disable --user current PACKAGE`. Không cung cấp overlay tiếng Việt hoàn chỉnh vì chưa có tài nguyên firmware và overlayable policy. Không cài overlay ngẫu nhiên. Xem rro/README.md.
