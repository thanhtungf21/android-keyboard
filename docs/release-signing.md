# Build và phát hành tungnt-keyboard

Repo phát hành là [thanhtungf21/android-keyboard](https://github.com/thanhtungf21/android-keyboard), nhánh `main`. Từ 0.7.0, Android nhận diện app là `dev.tungnt.keyboard`. Cài tungnt-keyboard song song với Luma (`dev.luma.keyboard`), rồi bật và chọn tungnt-keyboard trong cài đặt Android. Mỗi app có dữ liệu riêng. Tùy chọn, từ điển và clipboard của Luma ở lại trong Luma.

## Build và kiểm thử

Dùng JDK 17, Android SDK 35, Build Tools 36.0.0, NDK 27.0.12077973 và CMake 3.22.1. Đặt `JAVA_HOME` tới một JDK đầy đủ, vì JRE không có `javac`. Trỏ `sdk.dir` trong `local.properties` đến SDK trên máy.

```bash
./gradlew :app:assembleRelease :app:testReleaseUnitTest :app:lintRelease     # Linux/macOS
.\gradlew.bat :app:assembleRelease :app:testReleaseUnitTest :app:lintRelease # Windows
```

Gradle tạo APK chưa ký tại `app/build/outputs/apk/release/app-release-unsigned.apk`. Khi chuẩn bị bản kế tiếp, tăng `versionCode` và cập nhật `versionName` trong `app/build.gradle.kts`. Thêm ghi chú cùng mã và tên phiên bản vào đầu danh sách trong `app/src/main/java/dev/luma/keyboard/settings/UpdateHistory.kt` để Cài đặt hiển thị nội dung Có gì mới.

## Khóa ký (từ 0.8.0)

Khóa xác nhận danh tính nhà phát hành APK. Để cài đè, bản kế tiếp phải dùng cùng applicationId `dev.tungnt.keyboard` và cùng khóa. Từ 0.8.0 dùng khóa `tkeyboard-release` (RSA 4096, hạn 30 năm). Khóa cũ `tungnt-keyboard-release` (≤ 0.7.8) được bảo vệ bằng DPAPI và không còn dùng. Vân tay của cả hai khóa nằm trong `docs/tungnt-release-certificate.json`.

Khóa gồm hai tệp trong `.signing/tkeyboard/`, thư mục mà git bỏ qua:

- `release.p12`: khóa PKCS#12.
- `password`: mật khẩu một dòng. Chỉ chủ máy đọc được: quyền 600 trên Linux, ACL người dùng hiện tại trên Windows.

**Nguồn gốc duy nhất của khóa là trình quản lý mật khẩu của tungnt.** Lưu cả hai tệp, gồm `release.p12` dạng đính kèm và nội dung `password`, vào một mục riêng. Giữ thêm một bản offline, chẳng hạn USB, hoặc tệp 7-Zip AES-256 có passphrase riêng. Không commit, không gửi qua chat hay email, không để `.p12` chưa mã hóa trên dịch vụ đám mây. Mất khóa đồng nghĩa người dùng phải gỡ ứng dụng để cài bản sau.

Script tìm mật khẩu theo thứ tự: biến môi trường `TKEYBOARD_SIGNING_PASSWORD`, rồi tệp `password`, rồi hỏi khi chạy. Vì vậy có thể không lưu tệp `password` trên máy và nhập mật khẩu mỗi lần ký.

### Ký

```bash
scripts/sign-release.sh                                   # Linux/macOS (ANDROID_HOME mặc định ~/Android/Sdk)
```
```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\sign-tungnt-release.ps1 -SdkRoot "$env:LOCALAPPDATA/Android/Sdk"
```

Script kiểm tra applicationId, phiên bản, APK không debuggable, chữ ký, vân tay khớp chứng thư đã đăng ký và căn chỉnh 16 KiB. Sau đó ghi `outputs/tungnt-keyboard-<phiên bản>-release.apk` cùng tệp `.sha256`.

### Khôi phục trên máy mới hoặc Windows cài lại

1. Chép `release.p12` từ trình quản lý mật khẩu vào `.signing/tkeyboard/`. Ghi mật khẩu vào `.signing/tkeyboard/password` (Linux: `chmod 600`), hoặc bỏ qua bước này và nhập mật khẩu khi ký.
2. Kiểm tra vân tay: `keytool -list -v -keystore .signing/tkeyboard/release.p12 -alias tkeyboard-release`. Dòng SHA256 phải trùng trường `sha256` trong `docs/tungnt-release-certificate.json`. Script ký cũng tự từ chối nếu không khớp.

### Tạo khóa mới (chỉ khi chưa có khóa đăng ký)

Chạy `scripts/sign-release.sh --init-key` hoặc `-InitializeKey`. Script sinh mật khẩu ngẫu nhiên vào tệp `password` mà không in ra, tạo `release.p12`, ký APK, rồi ghi vân tay mới vào `docs/tungnt-release-certificate.json`. Khóa trước được giữ trong mục `previous`. Ngay sau đó phải sao lưu hai tệp như trên trước khi phát hành. Script từ chối tạo khóa khi alias hiện tại đã được đăng ký.

## Cài thử và phát hành

1. Cài APK đã ký trên máy thử. Khi cập nhật bản tungnt-keyboard đã cài, dùng `adb -s <serial> install -r outputs/tungnt-keyboard-<phiên bản>-release.apk` và kiểm tra tùy chọn đã lưu.
2. Bật và chọn tungnt-keyboard, mở **Gõ thử**, kiểm tra Telex, Xóa, Nhập và **Hàng phím gọn**. Ghi rõ kiểm thử trên máy ảo hay điện thoại thật trong STATUS.
3. Khi tungnt yêu cầu phát hành, cập nhật phiên bản và link tải APK trong `README.md` theo tag và tên asset mới. Tạo GitHub Release với tag phiên bản trỏ đúng commit đã build. Đính kèm APK đã ký và tệp `.sha256`, ghi các thay đổi và hướng dẫn cài song song với Luma.
4. Sau khi phát hành, kiểm tra link README trỏ đúng APK đã tải lên và đối chiếu SHA-256 của asset trên GitHub với tệp cục bộ.

Tham khảo [cách Android định danh ứng dụng](https://developer.android.com/build/configure-app-module) và [quy trình ký APK](https://developer.android.com/studio/publish/app-signing).
