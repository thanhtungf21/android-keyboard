# Hướng triển khai sao lưu và đồng bộ dữ liệu (bản sau 0.8.0)

Mục tiêu: người dùng chuyển máy, cài lại hoặc sau một lần đổi khóa như 0.8.0 vẫn giữ được cài đặt, từ điển tay và dữ liệu học. Không cần máy chủ riêng và không thêm quyền INTERNET.

## Dữ liệu hiện có

| Kho | Vị trí | Sao lưu? |
|---|---|---|
| Cài đặt (`TypingOptions`, giao diện, âm thanh…) | DataStore `keyboard_settings` | Có, mặc định |
| Từ điển tay, phím tắt | DataStore `personal_dictionary` | Có, mặc định |
| Tần suất từ/cặp từ đã học | DataStore `typing_memory` | Chỉ khi người dùng chọn. Giữ `epoch` và `enabled` |
| Lịch sử clipboard và ảnh | DataStore `clipboard_history`, `files/clipboard_images` | Không. Dữ liệu nhạy cảm, có TTL |
| Cài đặt dịch | SharedPreferences `translation` | Có, nhưng **bỏ `apiKey`** (khóa Google Cloud của người dùng, `TranslationEngine.kt:202`). Không có câu dịch |
| Mô hình giọng nói, viết tay, dịch, pinyin | `files/voice_models`, ML Kit, `pinyin-system-v1.dat` | Không. Tải lại được |

Manifest đang đặt `allowBackup="false"`, và `data_extraction_rules.xml` loại trừ mọi miền dữ liệu.

## Giai đoạn 1: Xuất/nhập tệp (ưu tiên)

- Thêm mục **Cài đặt › Sao lưu và khôi phục**. Nút Xuất dùng `ACTION_CREATE_DOCUMENT`, nút Nhập dùng `ACTION_OPEN_DOCUMENT` (Storage Access Framework). Người dùng tự chọn nơi lưu: bộ nhớ máy, USB, hoặc Google Drive qua trình chọn tệp. App không cần quyền INTERNET hay quyền bộ nhớ.
- Định dạng `tkeyboard-backup.json` có `schema` (số nguyên), `appVersion`, `createdAt` và các khối `settings`, `personalDictionary`, `learning` (tùy chọn) và `translationSettings`. Mỗi khối có version riêng để nhập được bản sao lưu cũ.
- Hỗ trợ mã hóa tùy chọn bằng mật khẩu người dùng: AES-256-GCM, khóa sinh bằng PBKDF2-HMAC-SHA256 (≥ 310 000 vòng) hoặc Argon2 nếu có thư viện nhẹ. Dữ liệu học chỉ được đưa vào tệp khi bật mã hóa hoặc khi người dùng xác nhận rõ.
- Không ghi nhật ký nội dung khi xuất hay nhập. Không đưa clipboard, mật khẩu, nội dung ô nhập hay audio vào tệp.
- Quy tắc nhập:
  - Cài đặt: ghi đè. Bỏ qua khóa không biết và giữ giá trị mặc định cho khóa còn thiếu.
  - Từ điển tay: hợp nhất theo `(language, shortcut, word)`, giữ bản mới hơn khi trùng.
  - Dữ liệu học: chỉ nhập khi tính năng học đang bật. Cộng tần suất có giới hạn trên, rồi tăng `epoch` để chặn ghi cũ đang chờ.
- Kiểm thử:
  - Unit test: serialize/parse round-trip, schema cũ, tệp hỏng hoặc sai mật khẩu báo lỗi rõ và không ghi dở.
  - Robolectric: xuất rồi nhập trên DataStore thật.
  - Máy ảo: thử SAF với Downloads và Drive giả lập.

### Bản tối giản (đã code 2026-12-07, chưa thử trên máy)

- Chỉ xuất/nhập JSON **không mã hóa** gồm `settings` (cả `themeId` sau khi có [theme-plan](theme-plan.md)) và `personalDictionary`. Dữ liệu học và mã hóa để bản sau.
- `settings` đã gần sẵn: `TypingOptions` vốn lưu thành chuỗi JSON (`options`) và có hàm encode/decode dùng `org.json`. Các trường còn lại của `KeyboardPreferences` serialize theo tên khóa DataStore. Enum không nhận ra thì rơi về mặc định, giống `enumValue()` hiện có.
- Tách `BackupCodec` thuần Kotlin (JSON ↔ data class, không phụ thuộc Android) để test bằng JVM. `BackupRepository` lo đọc/ghi DataStore, mỗi store ghi trong một lần `edit {}`. Parse và kiểm tra toàn bộ tệp trước khi ghi để không ghi dở.
- Giới hạn kích thước tệp nhập (ví dụ 5 MiB) và số mục từ điển. Hiện hộp xác nhận tóm tắt ("Ghi đè cài đặt, thêm N từ") trước khi ghi.
- Sau khi nhập, IME nhận thay đổi qua Flow DataStore như khi đổi cài đặt bình thường. Nếu ngôn ngữ đã bật cần mô hình (giọng nói, viết tay, dịch) mà máy chưa có, hiện nhắc tải lại.
- 0.8.0 đã phát hành trước khi có tính năng này, nên nó chỉ có tác dụng từ bản sau 0.8.0.

## Giai đoạn 2: Android Backup (tự động, cùng khóa)

- Bật `allowBackup="true"`. Sửa `data_extraction_rules.xml` để chỉ gồm tệp DataStore `keyboard_settings`, `personal_dictionary` và SharedPreferences `translation`. Loại trừ `typing_memory`, `clipboard_history`, `clipboard_images` và mô hình. Có thể thêm `typing_memory` cho device-transfer nếu người dùng bật học.
- Cách này chỉ khôi phục được khi cài lại cùng applicationId và cùng khóa ký. Nó bổ sung cho giai đoạn 1 chứ không thay thế. Với lần đổi khóa như 0.8.0, chỉ tệp xuất ở giai đoạn 1 cứu được dữ liệu.
- Kiểm thử bằng `adb shell bmgr backupnow dev.tungnt.keyboard` và `bmgr restore`, cài lại trên máy ảo.

## Giai đoạn 3 (tùy chọn): Đồng bộ nhiều máy qua thư mục của người dùng

- Người dùng chọn một tệp trong Drive hoặc thư mục đồng bộ bằng `ACTION_OPEN_DOCUMENT` và cấp quyền lâu dài (`takePersistableUriPermission`). App xuất tệp mã hóa khi cài đặt hoặc từ điển thay đổi, có debounce và WorkManager. Khi mở Cài đặt, app đọc tệp và hợp nhất theo quy tắc nhập ở trên.
- Không cần máy chủ và không cần quyền INTERNET, vì ứng dụng Drive lo việc tải lên. Chỉ làm khi có yêu cầu riêng, sau khi giai đoạn 1 ổn định.

## Ghi chú về lần đổi khóa 0.8.0

Người dùng bản ≤ 0.7.8 phải gỡ bản cũ, nên mất dữ liệu, vì bản cũ chưa có chức năng xuất. Từ khi có giai đoạn 1, mọi lần đổi máy hay đổi khóa sau này đều giữ được dữ liệu.
