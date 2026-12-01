# RRO — quy trình kiểm tra trên firmware thật
1. `adb shell pm path com.android.settings` — lấy đường dẫn APK và split.
2. `adb pull <đường dẫn APK>` — lấy tài nguyên để phân tích bằng aapt2 dump resources và overlayable.
3. Đối chiếu với Settings ROM quốc tế tương thích; chỉ dùng tên resource và targetName được xác nhận. Không giả định các resource được phép overlay.
4. Build APK overlay riêng bằng aapt2/Android Studio, ký và thử cài qua adb install. Nếu policy từ chối, dừng.
5. `adb shell cmd overlay enable --user current PACKAGE` và `adb shell cmd overlay dump PACKAGE` để xác minh; disable để hoàn tác.
Không có APK overlay mẫu giả định vì chưa xác định targetName, resource và policy của Redmi K90.
