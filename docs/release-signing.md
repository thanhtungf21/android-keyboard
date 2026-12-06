# Build và phát hành tungnt-keyboard

Repo phát hành là [thanhtungf21/android-keyboard](https://github.com/thanhtungf21/android-keyboard), nhánh `main`. Từ 0.7.0, Android nhận diện app là `dev.tungnt.keyboard`. Cài tungnt-keyboard song song với Luma (`dev.luma.keyboard`), rồi bật và chọn tungnt-keyboard trong cài đặt Android. Mỗi app có dữ liệu riêng. Tùy chọn, từ điển và clipboard của Luma ở lại trong Luma.

## Build và kiểm thử

Dùng JDK 17, Android SDK 35, Build Tools 36.0.0, NDK 27.0.12077973 và CMake 3.22.1. Đặt `JAVA_HOME` và trỏ `sdk.dir` trong `local.properties` đến SDK trên máy. Chạy từ thư mục gốc trên Windows.

```powershell
.\gradlew.bat :app:assembleRelease :app:testReleaseUnitTest :app:lintRelease
```

Gradle tạo APK chưa ký tại `app/build/outputs/apk/release/app-release-unsigned.apk`. Khi chuẩn bị bản kế tiếp, tăng `versionCode` và cập nhật `versionName` trong `app/build.gradle.kts`. Thêm ghi chú cùng mã và tên phiên bản vào đầu danh sách trong `app/src/main/java/dev/luma/keyboard/settings/UpdateHistory.kt` để Cài đặt hiển thị nội dung Có gì mới.

## Ký APK release trên Windows

Khóa xác nhận danh tính nhà phát hành APK. Tên dự án và địa chỉ GitHub có thể đổi độc lập với khóa. Để cài đè lên tungnt-keyboard, bản kế tiếp phải dùng cùng applicationId và khóa đã đăng ký.

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\sign-tungnt-release.ps1 -SdkRoot "$env:LOCALAPPDATA/Android/Sdk"
```

Lần thiết lập khóa đầu tiên dùng thêm `-InitializeKey` để tạo khóa và đăng ký vân tay SHA-256 của chứng thư trong `docs/tungnt-release-certificate.json`. Sau khi đã đăng ký, các lần ký tiếp theo dùng lệnh trên. Script kiểm tra mã ứng dụng, chữ ký, vân tay chứng thư và căn chỉnh 16 KiB trước khi ghi APK cùng tệp `.sha256` vào `outputs/`.

Khóa PKCS#12 và mật khẩu DPAPI nằm trong `.signing/tungnt-keyboard/`. Sao lưu khóa và lưu mật khẩu riêng bằng phương thức có thể khôi phục trước khi chuyển máy hoặc tài khoản Windows. DPAPI bảo vệ mật khẩu trong ngữ cảnh Windows hiện tại. Chỉ đưa vân tay chứng thư công khai vào Git. Giữ thư mục `.signing` và mật khẩu ngoài GitHub.

## Cài thử và phát hành

1. Cài APK đã ký trên máy thử. Khi cập nhật bản tungnt-keyboard đã cài, dùng `adb -s <serial> install -r outputs/tungnt-keyboard-0.7.0-release.apk` và kiểm tra tùy chọn đã lưu.
2. Bật và chọn tungnt-keyboard, mở **Gõ thử**, kiểm tra Telex, Xóa, Nhập và **Hàng phím gọn**. Ghi rõ kiểm thử trên máy ảo hay điện thoại thật trong STATUS.
3. Khi tungnt yêu cầu phát hành, cập nhật phiên bản và link tải APK trong `README.md` theo tag và tên asset mới. Tạo GitHub Release với tag phiên bản trỏ đúng commit đã build. Đính kèm APK đã ký và tệp `.sha256`, ghi các thay đổi và hướng dẫn cài song song với Luma.
4. Sau khi phát hành, kiểm tra link README trỏ đúng APK đã tải lên và đối chiếu SHA-256 của asset trên GitHub với tệp cục bộ.

Tham khảo [cách Android định danh ứng dụng](https://developer.android.com/build/configure-app-module) và [quy trình ký APK](https://developer.android.com/studio/publish/app-signing).
