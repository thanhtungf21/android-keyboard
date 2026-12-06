# tungnt-keyboard

Dự án bàn phím Android của **tungnt**, phát triển tiếp từ mã nguồn **Luma Keyboard**. Mã nguồn được duy trì trên nhánh `main` của [thanhtungf21/android-keyboard](https://github.com/thanhtungf21/android-keyboard).

## Định hướng phát triển

- Sửa lỗi ảnh hưởng đến việc gõ hằng ngày.
- Bổ sung tính năng theo nhu cầu sử dụng của tungnt.
- Tùy biến bố cục phím, cử chỉ và thiết lập mặc định cho tungnt.

Xem [lộ trình](docs/ROADMAP.md) và [trạng thái hiện tại](docs/STATUS.md).

## Thay đổi trong 0.7.1

- Mục **Giao diện** nằm ở đầu nhóm **Tùy chỉnh**. Kiểu iOS 26, Liquid Glass và Hàng phím gọn nằm cùng nhóm **Kiểu phím và bố cục**.
- Bật **Giao diện → Khi gõ → Chữ nổi khi gõ** để xem ký tự khi chạm phím. Ô chữ nổi có viền và hiện bên dưới phím khi thiếu chỗ ở phía trên.

## Từ bản 0.7.0

- tungnt-keyboard có mã ứng dụng và chữ ký release riêng. Cài song song với Luma, sau đó bật và chọn tungnt-keyboard trong cài đặt Android. Dữ liệu và tùy chọn của Luma ở lại trong Luma.
- Sửa lỗi bàn phím trống sau khi thoát bảng Emoji hoặc Dịch.
- Bật **Cài đặt → Giao diện → Hàng phím gọn** để đặt dấu phẩy và dấu chấm hai bên phím cách. Hai mép hàng áp chót dành cho Shift hoặc đổi trang ký hiệu ở bên trái và Xóa ở bên phải.
- Thiết lập mới bật Telex và tiếng Anh. VNI, nhập bằng giọng nói, nút Dịch và dải gợi ý mặc định tắt. Các lựa chọn đã lưu vẫn được ưu tiên khi cập nhật.

## Tải bản cài

Bản 0.7.0 có APK đã ký cho Android 8.0+ (ARM64 hoặc x86_64) và tệp kiểm tra SHA-256 trong mục **Assets**. [Tải tungnt-keyboard 0.7.0](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.0).

## Chức năng đã triển khai

- Gõ tiếng Việt Telex/VNI; mở lại từ đã chốt để đổi dấu sau khi xóa dấu cách hoặc đặt lại con trỏ.
- Vùng chạm thông minh kết hợp vị trí chạm và xác suất ký tự kế tiếp, độc lập gợi ý từ, giữ tâm phím và bỏ qua trường nhạy cảm.
- 19 phương thức nhập: Việt, Anh, Trung Pinyin, Nhật Romaji→Kana, Nga và các bố cục Latin khác. Viết tay chữ Hán bằng ML Kit chỉ xuất hiện với tiếng Trung.
- Gõ bằng cách vuốt trên8 corpus, gợi ý/tự sửa từ ngoại tuyến, từ điển cá nhân và phím tắt.
- Sáng/tối theo máy, bố cục ngang hết chiều rộng trên điện thoại Android11+, cỡ phím/font, phím số/ký hiệu, một tay, âm/rung.
- Emoji Unicode10 nhóm, thanh danh mục cuộn ngang, gần đây và tìm Việt/Anh.
- Clipboard opt-in: text/ảnh, ghim/xóa, mục thường hết hạn sau1 giờ. Dán ảnh phụ thuộc app nhận.
- Giọng nói ngoại tuyến: tiếng Việt VietASR/Sherpa-ONNX/Silero VAD có sẵn;12 model Vosk khác tải theo lựa chọn riêng.

Chưa có sticker/GIF trực tuyến, bộ chuyển Kana→Kanji, skin-tone picker riêng hoặc mô hình dự đoán câu như Gboard. Chính tả/ngữ pháp hiện ở mức cơ bản. Xem [ROADMAP](docs/ROADMAP.md).

## Build

Yêu cầu JDK17, Android SDK35, NDK27.0.12077973 và CMake3.22.1. Gradle8.11.1, AGP8.7.3, Kotlin2.1.21 và Compose1.8.2; không dùng Material UI.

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

Gradle tạo APK debug trong `app/build/outputs/apk/debug/` và APK release chưa ký trong `app/build/outputs/apk/release/`. Xem [cách build, ký, cài thử và phát hành tungnt-keyboard](docs/release-signing.md).

Repository có mã Kotlin/C++, resources, tests, từ điển, model Việt và AAR Sherpa cần cho bản hiện tại. Model/AAR khoảng94 MiB; lần build đầu cần mạng tải Gradle, Android SDK và dependency Maven. Snapshot này không cần Git LFS.

## Kiểm thử

Xem [kiểm thử bản hiện tại](docs/STATUS.md) và [kết quả kiểm thử các bản Luma trước đây](docs/VALIDATION.md).

Script ADB cần `--serial <serial>`, dùng dữ liệu tổng hợp; một số script hình học dành riêng OPPO/Redmi được ghi trong docstring. Không dùng UTP/`connectedDebugAndroidTest` trên điện thoại cá nhân: cleanup có thể gỡ ứng dụng khi cài test APK thất bại. Ưu tiên máy thử nghiệm và đọc script trước khi chạy.

## Dữ liệu và quyền riêng tư

Không log nội dung gõ/nét viết/audio; không học mật khẩu hoặc lịch sử gõ. Từ điển chỉ lưu mục tự thêm. Clipboard chỉ lưu khi bật, bỏ sensitive/password/incognito; mục không ghim TTL1 giờ. Micro chỉ mở sau quyền Android và thao tác Bắt đầu nghe, không tự bật khi mở bảng voice.

Không gửi văn bản/nét viết/âm thanh lên dịch vụ nhận dạng. Internet phục vụ model Vosk do người dùng chọn và ML Kit tải/cập nhật model. ML Kit gửi metrics SDK theo điều khoản Google, đã công bố trong app. Không có Accessibility service.

Khóa ký, password/DPAPI, cấu hình SDK cá nhân, ảnh đính kèm, log kiểm thử máy riêng và thư mục build không thuộc repository công khai.

## Thành phần bên thứ ba và giấy phép

Nền tảng mã nguồn và lịch sử phát triển đến từ Luma Keyboard. Xem [repo Luma gốc](https://github.com/daitn02/luma-keyboard).

Xem [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES.md), [docs/licenses](docs/licenses) và [notices đóng gói](app/src/main/assets/licenses). Giữ attribution khi phân phối lại dữ liệu/thành phần bên thứ ba.

Mã ứng dụng do dự án viết chưa được chọn giấy phép mã nguồn mở chung; công khai repository không thay thế điều khoản từng thành phần bên thứ ba.

## Thiết kế

[Kiến trúc](docs/systems/architecture.md) · [Chạm thông minh/sửa dấu](docs/systems/smart-touch.md) · [Nhập liệu nâng cao](docs/systems/advanced-input.md) · [Tham khảo giao diện](docs/systems/ios-reference.md)

## Dịch và cá nhân hóa0.6.0
Từ 0.6.0, bản dịch được ghi thẳng vào ô nhập khi bạn gõ (Xong/Return để chốt). Tùy chọn **Dịch trực tuyến** (Cài đặt › Dịch, mặc định tắt) gửi câu trong bảng dịch tới Google Cloud Translation bằng API key do bạn tự tạo; mất mạng/lỗi key thì tự dùng gói trên máy và không gửi câu lên mạng.

Dịch trong IME dùng [Google Translate](https://translate.google.com) qua [ML Kit on-device Translation](https://developers.google.com/ml-kit/language/translation). Tải gói theo thao tác rõ ràng (~30MB/ngôn ngữ), sau đó xử lý trên máy, không gửi câu nguồn/kết quả lên máy chủ hoặc lưu lịch sử. SDK gửi metrics và có thể cập nhật model theo [điều khoản ML Kit](https://developers.google.com/ml-kit/terms). Attribution chính thức từ bộ badge Google, giữ nguyên bitmap, chỉ dùng cạnh kết quả dịch; tài sản không thuộc giấy phép mã nguồn Luma. Bản dịch phù hợp giao tiếp thông thường, cần xem lại trước khi chèn.

Học từ/cặp từ opt-in, chỉ lưu đếm có giới hạn trên máy và có xóa; không câu thô/app/người nhận, không password/incognito/email/URL/NO_SUGGESTIONS/số/paste/voice. Không có federated upload. Chiều cao dọc-ngang riêng, mặt phím/khe hàng/cỡ chữ, xem trước và reset. Phím cách dùng nhãn theo ngôn ngữ.

Các script kiểm thử `scripts/redmi-*.py` yêu cầu `--serial <serial>` và nhận `--adb <đường-dẫn-adb>` (mặc định dùng `adb` trên PATH). Ví dụ: `python scripts/redmi-smoke.py --serial <serial> --adb C:/DevTools/android-sdk/platform-tools/adb.exe`. Đây là helper lịch sử cho debug fixture, không dùng để thay bản release trên điện thoại cá nhân.
