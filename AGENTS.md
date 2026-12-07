# tungnt-keyboard

Dự án phát triển tiếp từ Luma Keyboard. Ưu tiên sửa lỗi khi dùng hằng ngày, bổ sung tính năng theo yêu cầu và tùy biến trải nghiệm gõ cho tungnt. Giữ ghi công nguồn Luma và các thành phần bên thứ ba.

## Bắt đầu phiên
- Repo GitHub của workspace: `https://github.com/thanhtungf21/android-keyboard`, nhánh `main`. Dùng repo này cho push và GitHub Releases.
- Đọc `docs/STATUS.md`, sau đó mục liên quan trong `docs/ROADMAP.md`.
- Dùng ROADMAP và yêu cầu của tungnt để chọn việc tiếp theo. Các tài liệu yêu cầu và brief của Luma là tham chiếu nền tảng khi có trong workspace.
- Khi xử lý lỗi gõ tiếng Việt, tra cứu EVKey nếu có trường hợp tương tự. Xem mục [Tham khảo bộ gõ tiếng Việt](docs/DEVELOPMENT.md#tham-khảo-bộ-gõ-tiếng-việt).
- Dự án tham chiếu khi phát triển hoặc xử lý lỗi bàn phím (vùng chạm, hành vi phím, Telex): [VietTelex](https://github.com/ptrinh/VietTelex) (MIT). Ghi chú ở cùng mục trên.
- Mỗi lần làm một mục; `[~]` đang làm, `[x]` chỉ sau build và kiểm thử tương ứng.
- Codex điều phối và quản lý ROADMAP/STATUS/DECISIONS/AGENTS; không dùng agent khác nếu chưa được yêu cầu.
- Không ghi nhật ký nội dung gõ, không học từ mật khẩu. Theo yêu cầu mới, được học tần suất từ/cặp từ cục bộ sau khi người dùng bật riêng, có tắt/xóa/epoch chặn ghi cũ; không lưu câu thô hoặc upload model. Từ điển tay độc lập và clipboard sau khi họ bật; bỏ qua sensitive/password/incognito, TTL mục thường1giờ. Voice Việt dùng VietASR/Sherpa-ONNX, ngôn ngữ khác Vosk ngoại tuyến, micro chỉ sau thao tác người dùng, không lưu audio. Internet chỉ phục vụ tải mô hình Vosk theo yêu cầu riêng và ML Kit tải/cập nhật mô hình viết tay và dịch được user yêu cầu (tải gói explicit, dịch trên máy, không lưu lịch sử/câu dịch); công bố SDK Google có gửi số liệu sử dụng/hiệu năng. Không gửi văn bản/nét viết/audio lên dịch vụ nhận dạng.
- Kotlin; Custom View cho IME; Compose cho cài đặt; DataStore; không Material UI.
- Không dùng tài sản Apple; font hệ thống Android và icon vector tự triển khai.

## Build và test
- JDK 17; SDK Android 35; Gradle 8.11.1; AGP 8.7.3; Kotlin 2.1.21.
- `./gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`
- Kiểm thử thiết bị: `./gradlew.bat :app:connectedDebugAndroidTest` (cần emulator/điện thoại).
- Trên thiết bị thử nghiệm, dùng `scripts/run-device-tests.ps1 -Adb <adb> -Serial <serial>` với APK debug sau khi bật/chọn tungnt-keyboard. Kiểm tra bản release trong màn Gõ thử. UTP có thể tự gỡ target app khi cài test APK bị HyperOS từ chối; không dùng UTP trên điện thoại cá nhân.
- Không tick kiểm thử máy thật khi chỉ kiểm thử JVM/emulator.
- Không tự commit/push/publish; APK debug để cài thử, chưa dùng phát hành.
- Trước kết thúc lượt có code, cập nhật STATUS và ROADMAP, ghi rõ giới hạn kiểm chứng.
- OPPO/ColorOS16: root IME phải tính cả captionBar (nút hide/switch), không chỉ navigationBars. Password có thể chuyển OEM securekeyboard; không tắt để ép kiểm thử. Installer phải chọn continue→acknowledge→still install, tránh nút取消安装 và ads. Nếu tạm giữ máy sáng bằngsvc power stayon, ghi giá trị cũ và khôi phục cuối lượt.

## Release cá nhân đã được yêu cầu
- `tungnt-keyboard` dùng applicationId `dev.tungnt.keyboard`. Từ 0.8.0 khóa ký là `.signing/tkeyboard/release.p12` kèm tệp `password` (gitignored). Bản gốc của khóa nằm trong trình quản lý mật khẩu của tungnt, không phụ thuộc DPAPI. Giữ cùng khóa cho mọi bản cập nhật. Vân tay chứng thư (hiện tại và trước đây) nằm trong `docs/tungnt-release-certificate.json`.
- Build/test/lint và ký theo `docs/release-signing.md`, dùng `scripts/sign-release.sh` (Linux/macOS) hoặc `scripts/sign-tungnt-release.ps1` (Windows). Script ký và đóng gói Luma cũ dành cho lịch sử `dev.luma.keyboard`. Chỉ phát hành khi có yêu cầu.
- Mỗi lần phát hành, cập nhật tên phiên bản và link tải APK trong `README.md` theo tag và tên asset mới. Sau khi phát hành, kiểm tra link README trỏ đúng APK vừa tải lên.
