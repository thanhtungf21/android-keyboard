# Phát triển tungnt-keyboard

Dự án bàn phím Android cá nhân của tungnt phát triển tiếp từ Luma Keyboard. Xem [lộ trình](ROADMAP.md), [trạng thái và ghi chú phát hành](STATUS.md) hoặc [hướng dẫn tải và cài APK](../README.md).

## Chức năng đã triển khai

- Gõ tiếng Việt Telex/VNI; mở lại từ đã chốt để đổi dấu sau khi xóa dấu cách hoặc đặt lại con trỏ.
- Vùng chạm thông minh kết hợp vị trí chạm và xác suất ký tự kế tiếp, độc lập gợi ý từ, giữ tâm phím và bỏ qua trường nhạy cảm.
- 19 phương thức nhập: Việt, Anh, Trung Pinyin, Nhật Romaji→Kana, Nga và các bố cục Latin khác. Viết tay chữ Hán bằng ML Kit chỉ xuất hiện với tiếng Trung.
- Gõ bằng cách vuốt trên 8 corpus, gợi ý và tự sửa từ ngoại tuyến, từ điển cá nhân và phím tắt.
- Sáng/tối theo máy, bố cục ngang hết chiều rộng trên điện thoại Android 11+, cỡ phím/font, phím số/ký hiệu, một tay, âm/rung.
- Emoji Unicode 10 nhóm, thanh danh mục cuộn ngang, gần đây và tìm Việt/Anh.
- Clipboard opt-in: text/ảnh, ghim/xóa, mục thường hết hạn sau 1 giờ. Dán ảnh phụ thuộc app nhận.
- Giọng nói ngoại tuyến: tiếng Việt VietASR/Sherpa-ONNX/Silero VAD có sẵn. Có 12 model Vosk khác tải theo lựa chọn riêng.

Chưa có sticker/GIF trực tuyến, bộ chuyển Kana→Kanji, skin-tone picker riêng hoặc mô hình dự đoán câu như Gboard. Chính tả/ngữ pháp hiện ở mức cơ bản. Xem [ROADMAP](ROADMAP.md).

## Build

Yêu cầu JDK 17, Android SDK 35, NDK 27.0.12077973 và CMake 3.22.1. Dự án dùng Gradle 8.11.1, AGP 8.7.3, Kotlin 2.1.21 và Compose Foundation 1.8.2.

Clone repository rồi mở bằng Android Studio. Đặt SDK của bạn trong `local.properties` (không commit), ví dụ `sdk.dir=C:/Android/Sdk`.

Windows:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:assembleRelease :app:testReleaseUnitTest :app:lintRelease
```

macOS/Linux:

```sh
chmod +x gradlew
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
./gradlew :app:assembleRelease :app:testReleaseUnitTest :app:lintRelease
```

Gradle tạo APK debug trong `app/build/outputs/apk/debug/` và APK release chưa ký trong `app/build/outputs/apk/release/`. Xem [cách build, ký, cài thử và phát hành tungnt-keyboard](release-signing.md).

Repository có mã Kotlin/C++, resources, tests, từ điển, model Việt và AAR Sherpa cần cho bản hiện tại. Model/AAR khoảng 94 MiB; lần build đầu cần mạng tải Gradle, Android SDK và dependency Maven. Snapshot này không cần Git LFS.

## Kiểm thử

Xem [kiểm thử bản hiện tại](STATUS.md) và [kết quả kiểm thử các bản Luma trước đây](VALIDATION.md).

Script ADB cần `--serial <serial>`, dùng dữ liệu tổng hợp; một số script hình học dành riêng OPPO/Redmi được ghi trong docstring. Không dùng UTP/`connectedDebugAndroidTest` trên điện thoại cá nhân: cleanup có thể gỡ ứng dụng khi cài test APK thất bại. Ưu tiên máy thử nghiệm và đọc script trước khi chạy.

## Dữ liệu và quyền riêng tư

Ứng dụng không ghi nhật ký nội dung gõ, nét viết hoặc âm thanh. Từ điển cá nhân lưu mục do người dùng tự thêm. Học tần suất từ và cặp từ cục bộ, lưu clipboard và nhập bằng giọng nói đều cần bật riêng. Clipboard bỏ qua trường mật khẩu, mục nhạy cảm và chế độ ẩn danh. Mục không ghim hết hạn sau một giờ. Micro chỉ mở sau khi cấp quyền Android và chọn Bắt đầu nghe.

Giọng nói và viết tay được nhận dạng trên thiết bị. Internet phục vụ tải mô hình Vosk và ML Kit. SDK ML Kit gửi số liệu sử dụng và hiệu năng. Khi bật và cấu hình Dịch trực tuyến, nội dung trong bảng Dịch được gửi tới Google Cloud Translation. Xem mục Dịch và cá nhân hóa phía dưới.

Khóa ký, password/DPAPI, cấu hình SDK cá nhân, ảnh đính kèm, log kiểm thử máy riêng và thư mục build không thuộc repository công khai.

## Thành phần bên thứ ba và giấy phép

Nền tảng mã nguồn và lịch sử phát triển đến từ Luma Keyboard. Xem [repo Luma gốc](https://github.com/daitn02/luma-keyboard).

Xem [THIRD_PARTY_NOTICES](../THIRD_PARTY_NOTICES.md), [docs/licenses](licenses) và [notices đóng gói](../app/src/main/assets/licenses). Giữ attribution khi phân phối lại dữ liệu/thành phần bên thứ ba.

Mã ứng dụng do dự án viết chưa được chọn giấy phép mã nguồn mở chung; công khai repository không thay thế điều khoản từng thành phần bên thứ ba.

## Thiết kế

[Kiến trúc](systems/architecture.md) · [Chạm thông minh/sửa dấu](systems/smart-touch.md) · [Nhập liệu nâng cao](systems/advanced-input.md) · [Tham khảo giao diện](systems/ios-reference.md)

## Tham khảo bộ gõ tiếng Việt

Khi gặp lỗi đặt dấu, hoàn tác ký tự hoặc tương thích với ô nhập, có thể tra cứu các báo cáo tương tự trong EVKey để lấy chuỗi phím tái hiện và đối chiếu hành vi mong đợi. Kiểm chứng cách xử lý trên TKeyboard với kiểu gõ và ô nhập Android liên quan. [Repo EVKey](https://github.com/lamquangminh/EVKey) · [Báo cáo lỗi EVKey](https://github.com/lamquangminh/EVKey/issues)

[VietTelex](https://github.com/ptrinh/VietTelex) (MIT, Phil Trinh) là bàn phím Telex/VNI đa nền tảng. Bản Android viết bằng Kotlin, chuyển từ mã Swift của bản iOS, không dựa trên LatinIME. Dùng làm dự án tham chiếu khi phát triển tính năng hoặc xử lý lỗi bàn phím, nhất là về vùng chạm và hành vi phím. Đã dùng cho:
- **Vùng chạm phím** (0.8.4): `android/keyboard/.../TouchGeometry.kt` nới khung phím 3dp ngang và 5,5dp dọc, chọn phím gần nhất trong 21dp và bỏ qua dải gợi ý. TKeyboard làm theo trong `ui/KeyHit.kt`, nhưng tầm với là `max(21dp, 0,6 × bề rộng phím)` để đúng trên màn rộng.
- `TouchTarget.kt` của VietTelex có bộ xếp hạng lại theo ngữ cảnh Telex (thử nghiệm), có thể đối chiếu với `engine/TouchDecoder.kt` khi tinh chỉnh smart touch.

Bảng so sánh nhập liệu, đo bằng bộ 9.164 ca của VietTelex, và thứ tự nên học: [viettelex-comparison](systems/viettelex-comparison.md).

Chỉ học cách làm. Nếu chép mã thì giữ giấy phép MIT và ghi công trong Nguồn và giấy phép.

## Dịch và cá nhân hóa
Từ 0.6.0, bản dịch được ghi thẳng vào ô nhập khi bạn gõ (Xong/Return để chốt). Tùy chọn **Dịch trực tuyến** (Cài đặt › Dịch, mặc định tắt) gửi câu trong bảng dịch tới Google Cloud Translation bằng API key do bạn tự tạo; mất mạng/lỗi key thì tự dùng gói trên máy và không gửi câu lên mạng.

Dịch trong IME dùng [Google Translate](https://translate.google.com) qua [ML Kit on-device Translation](https://developers.google.com/ml-kit/language/translation). Tải gói theo thao tác rõ ràng (~30MB/ngôn ngữ), sau đó xử lý trên máy, không gửi câu nguồn/kết quả lên máy chủ hoặc lưu lịch sử. SDK gửi metrics và có thể cập nhật model theo [điều khoản ML Kit](https://developers.google.com/ml-kit/terms). Attribution chính thức từ bộ badge Google, giữ nguyên bitmap, chỉ dùng cạnh kết quả dịch; tài sản không thuộc giấy phép mã nguồn Luma. Bản dịch phù hợp giao tiếp thông thường, cần xem lại trước khi chèn.

Học từ/cặp từ opt-in, chỉ lưu đếm có giới hạn trên máy và có xóa; không câu thô/app/người nhận, không password/incognito/email/URL/NO_SUGGESTIONS/số/paste/voice. Không có federated upload. Chiều cao dọc-ngang riêng, mặt phím/khe hàng/cỡ chữ, xem trước và reset. Phím cách dùng nhãn theo ngôn ngữ.

Các script kiểm thử `scripts/redmi-*.py` yêu cầu `--serial <serial>` và nhận `--adb <đường-dẫn-adb>` (mặc định dùng `adb` trên PATH). Ví dụ: `python scripts/redmi-smoke.py --serial <serial> --adb C:/DevTools/android-sdk/platform-tools/adb.exe`. Đây là helper lịch sử cho debug fixture, không dùng để thay bản release trên điện thoại cá nhân.
