# Xiaomi Global Language V4 — RRO Diagnostic

Dựa trên V3. Không root, không Accessibility, không unlock. Build GitHub Actions hoặc Gradle 8.9/JDK17/SDK35. Chưa biên dịch hoặc kiểm thử V4.

1. Khởi động Shizuku, cấp quyền.
2. Kiểm tra overlay Settings, cmd overlay help, đường dẫn APK. Sao chép kết quả.
3. Kiểm tra giá trị settings_label (tên dự kiến, có thể không tồn tại). Chỉ thử chuỗi đã xác nhận.
4. Tạo overlay thử nghiệm nếu cú pháp help hỗ trợ; nhóm overlayable phải đúng. Android thường giới hạn fabricate cho root; nếu từ chối, dừng.
5. Kiểm tra danh sách; chỉ bật com.android.shell:VietNhatLanguageProbe nếu xuất hiện. Kiểm tra giá trị và giao diện. Hoàn tác bằng nút disable. Disable không xóa đăng ký overlay; không tác động overlay Xiaomi.

Không có gói dịch hoàn chỉnh, không vượt chính sách chữ ký. Không bảo đảm ngân hàng hoạt động khi bật debugging. Tắt debugging/Shizuku sau thử nghiệm nếu không cần. APK ký debug từ runner khác có thể không cập nhật đè V3; cần cùng khóa ký hoặc gỡ V3 (mất dữ liệu/quyền).
