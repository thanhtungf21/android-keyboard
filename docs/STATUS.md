# Trạng thái TKeyboard

Dự án của tungnt phát triển tiếp từ Luma Keyboard để sửa lỗi, bổ sung tính năng và tùy biến cho nhu cầu gõ hằng ngày. Repo hiện hành là [thanhtungf21/android-keyboard](https://github.com/thanhtungf21/android-keyboard), nhánh `main`.

## Tùy chọn Telex ở ô mật khẩu, lỗi gõ tiếng Việt trên Shopee (2026-12-11, chưa thử trên máy)

- Báo lỗi: một số app (Shopee…) ở chế độ tiếng Việt không gõ được dấu; VietTelex và Gboard gõ bình thường. Tắt "Gõ không gạch chân" vẫn lỗi.
- Nghi vấn: app React Native đánh dấu ô là `VISIBLE_PASSWORD` chỉ để tắt gợi ý; `EditorPolicy` coi là mật khẩu nên gõ chữ trơn. VietTelex (`FieldMapping.kt`) coi `VISIBLE_PASSWORD + MULTI_LINE` là mật khẩu giả. Chưa xác nhận inputType thật của Shopee (cần `adb shell dumpsys input_method`).
- Thêm công tắc **Ô mật khẩu tự gõ tiếng Anh** (Cài đặt › Phím › Tiếng Việt, mặc định bật, khóa `passwordEnglish`). Tắt thì ô mật khẩu chữ (`textPassword`) gõ Telex/VNI bằng composing; vẫn không học từ, không gợi ý, không ghi trực tiếp. Mã PIN số giữ nguyên.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (thêm 2 test trong `BrowserFieldTest`) và `lintDebug` đạt với JDK 17. Chưa thử trên máy và trên Shopee.
- Bản 0.8.12 (versionCode 46): `assembleRelease`, `testReleaseUnitTest` (248 test, 2 bỏ qua, 0 lỗi) và `lintRelease` (0 lỗi) đạt với JDK 17. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`). SHA-256 APK `ee42c9b8…15eb`. Đã phát hành GitHub Release `v0.8.12` (latest); SHA-256 của asset trên GitHub khớp bản cục bộ, link README đúng. Chưa thử trên máy.

## Thử ý tưởng chạm phím từ Gboard (2026-12-10, chỉ mô phỏng)

- Gboard_Pro (clone ở `../Gboard_Pro`) không có cơ chế sửa lỗi gõ để mang về: chỉ đặt giá trị cờ phenotype cho bộ giải mã đóng của Google, không có cờ riêng tiếng Việt.
- Đã thử hai ý từ tên cờ (σ dọc hẹp như `key_gaussian_height_multiplier 0.7`, ngưỡng `min_lm_score_for_best_key_consideration`) trên mô phỏng Telex. Không cải thiện ngoài nhiễu: σy 0.24 giảm chạm bị đổi sai 105 → 95 ở mức mid nhưng tăng lỗi ở thumb/high. Giữ nguyên tham số; hành vi trên máy không đổi. Chi tiết ở `docs/systems/smart-touch.md`.
- Thêm `TouchParams.minPrior` (mặc định 0) và `TouchFormulaResearchTest.gboardIdeas`.
- Kiểm chứng: `assembleDebug` và `lintDebug` (0 lỗi) đạt với JDK 17 (`~/.jdks/jdk-17.0.21.1+2`). `testDebugUnitTest`: 246 test, 2 bỏ qua, 1 lỗi ở `KeyboardLayoutTest.gboardTextRowsUseWideSpaceAndHoldCommaForEmoji`, do thay đổi chưa commit trong `KeyboardLayout.kt`/`IosKeyboardView.kt` (khe phím Gboard style) không thuộc lượt này; trên HEAD sạch test này đạt.

## Hàng dưới ô URL/email ở Gboard style (2026-12-10, chưa thử trên máy)

- Trước: `/` (URL) hoặc `@` (email) và `.` cùng nằm bên trái dấu cách. Nay theo Gboard: `/`/`@` sát trái dấu cách; `.` và phím `.com` (chỉ URL) bên phải, rồi Enter. URL: `?123` 1,5 · `/` 1 · dấu cách 3,6 · `.` 1 · `.com` 1,3 · Enter 1,6. Email: `?123` 1,5 · `@` 1 · dấu cách 4,9 · `.` 1 · Enter 1,6.
- Giữ `.` hoặc `.com` mở danh sách đuôi miền (`.com .vn .com.vn .net .org .edu`). Bố cục iOS/Laban giữ nguyên.
- Số đo suy từ trí nhớ về Gboard, chưa đối chiếu ảnh chụp. Test `gboardTextRowsUse…` không còn so ô URL/email với iOS.
- Bản 0.8.11 (versionCode 45): `assembleRelease`, `testReleaseUnitTest` và `lintRelease` đạt với JDK 17. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`). SHA-256 APK `5915fedd…3487`. Chưa thử trên máy ảo hay điện thoại.

## Release 0.8.10 (2026-12-10)

- Bản 0.8.10 (versionCode 44) gồm: bố cục Gboard sát ảnh tham chiếu, icon địa cầu nhỏ lại và nút Ẩn bàn phím (commit `9bcc3f9`).
- `assembleRelease`, `testReleaseUnitTest` (246 test, 2 bỏ qua, 0 lỗi) và `lintRelease` (0 lỗi) đạt với JDK 17. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`). SHA-256 APK `73bc66d1…0f0a`.
- Chưa cài APK này lên máy ảo hay điện thoại; thay đổi bố cục chưa thử trên máy.

## Kích thước phím Gboard style theo ảnh tham chiếu (2026-12-10, chưa thử trên máy)

- Theo ảnh Gboard của tungnt: khe ngang mỗi bên phím 2,4 → 3,3 đơn vị; khe dọc tối thiểu 5 đơn vị ở Gboard style (thanh Khe dọc dưới 5 không còn thu nhỏ khe ở kiểu này; vùng chạm nâng lên hàng trên dùng cùng giá trị).
- Hàng dưới Gboard: `?123` 1,5 · `,` 1 · dấu cách 4,9 (3,9 khi tách Emoji) · `.` 1 · Enter 1,6 (trước 1,4 / 0,95 / 5,3 / 0,95 / 1,4).
- Biểu tượng quả địa cầu (đổi ngôn ngữ) thu từ 1,18 xuống 0,86 lần ở Gboard style (~44 → ~32 px như ảnh 2).
- Thêm nút **Ẩn bàn phím** (chevron xuống) ở góc phải hàng chân, chỉ Gboard style, không hiện ở emoji, tìm emoji và khi công cụ nằm ở lề ngang (`HIDE` → `requestHideSelf`). Các công cụ khác chừa 64 đơn vị bên phải.
- Số đo lấy từ ảnh chụp, chưa so trên máy. Kiểm chứng (2026-12-10): `assembleDebug`, `testDebugUnitTest` (246 test, 2 bỏ qua, 0 lỗi) và `lintDebug` đạt với JDK 17. Chưa thử trên máy ảo hay điện thoại.

## Release 0.8.9 (2026-12-09)

- Bản 0.8.9 (versionCode 43) gồm: xem trước bàn phím ghim ở Giao diện, Bài gõ mẫu trong Gõ thử và âm phím sát VietTelex (commit `ae3534d`, `e264c84`).
- `assembleRelease`, `testReleaseUnitTest` (245 test, 1 bỏ qua, 0 lỗi) và `lintRelease` (0 lỗi) đạt với JDK 17. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`). SHA-256 APK `1905b81d…8dca33`.
- Chưa cài APK này lên máy ảo hay điện thoại; mọi tính năng trong bản mới chưa thử trên máy.

## Xem trước cố định ở Giao diện và bài gõ mẫu (2026-12-09, chưa thử trên máy)

- Màn **Giao diện** có khung **Xem trước bàn phím** ghim phía trên danh sách cuộn, nên đổi theme, bố cục, kích thước, khoảng cách hàng hay cỡ chữ đều thấy ngay mà không phải cuộn xuống. Có nút Ẩn/Hiện và chọn Dọc/Ngang. Khung cũ nằm cuối trang đã bỏ.
- Giao diện có mục **Gõ thử bàn phím**; từ đó vào Gõ thử rồi Quay lại sẽ về Giao diện, không về màn chính.
- **Gõ thử** có **Bài gõ mẫu** (5 câu Telex): hiện phím cần gõ, kết quả mong đợi và trạng thái đúng/sai theo từng ký tự (chữ, không chỉ màu; đọc bằng TalkBack). Có Làm lại và Bài tiếp theo. So khớp không phân biệt hoa/thường để tự viết hoa không bị tính lỗi. Logic ở `settings/TypingPractice.kt`.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (thêm `TypingPracticeTest`, 7 ca) và `lintDebug` đạt với JDK 17. Chưa chạy trên máy ảo hay điện thoại: chưa xem chiều cao khung ghim trên màn nhỏ/xoay ngang, chưa thử bài mẫu bằng IME thật.

## Âm phím sát VietTelex hơn (2026-12-09, chưa thử trên máy)

- Thêm kiểu **Nhẹ nhàng** (công thức `SUBTLE` của VietTelex, 32 ms) và đặt làm mặc định cho cài đặt mới. Người đã lưu kiểu khác giữ nguyên kiểu đó.
- Âm lượng nay tính bình phương như VietTelex (50% → biên độ 0,25). Mặc định 50%. Giá trị đã lưu được đổi bằng căn bậc hai (`soundCurve` = 2) nên âm lượng nghe như cũ.
- SoundPool cho 6 tiếng cùng lúc (trước 2), gõ nhanh không cắt tiếng, chuông Máy chữ không đứt.
- Shift, `?123`, emoji, ngôn ngữ, micro, viết tay, clipboard, dịch, cài đặt dùng tiếng phím chức năng (trầm, dài hơn) ở các kiểu tổng hợp.
- **Âm của máy** gọi `playSoundEffect(loại)` không kèm âm lượng. Bản có âm lượng dành cho app tự quản việc bật/tắt, có thể bỏ qua cài đặt Âm thanh khi chạm. Thanh âm lượng không còn tác dụng với kiểu này.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (đạt; thêm kiểm tra gain, chuyển đổi âm lượng cũ, mặc định mới) và `lintDebug` đạt với JDK 17. Chưa nghe trên máy; chưa xác nhận Âm của máy tôn trọng Âm thanh khi chạm.
- Chưa làm (phương án B/C): rung mặc định 30%, rung khi giữ lâu, các kiểu âm và nhạc cụ khác của VietTelex.

## Release 0.8.8 (2026-12-08)

- Bản 0.8.8 (versionCode 42) gồm: phím cách để trống ở ô mật khẩu (commit `9e9338e`).
- `assembleRelease`, `testReleaseUnitTest` (238 test, 1 bỏ qua, 0 lỗi) và `lintRelease` (0 lỗi, 22 cảnh báo) đạt với JDK 17. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`). SHA-256 APK `0cd2b480…fb1314`.
- Đã cài APK đã ký trên máy ảo API 35 (`gaptest35`), bố cục iOS, giao diện sáng: trong form thêm mạng Wi-Fi, ô SSID hiện `Tiếng Việt` ở phím cách, ô Password để trống; không crash. Chưa thử trên điện thoại.

## Nhãn phím cách ở ô mật khẩu (2026-12-08, chưa thử trên điện thoại)

- Ô mật khẩu nay để trống phím cách, không ghi tên ngôn ngữ đang chọn (ví dụ `Tiếng Việt`). Cách gõ không đổi: ô mật khẩu vốn đã dùng hàng QWERTY tiếng Anh, giữ đúng phím, không Telex/VNI, không tự viết hoa.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (238 test, 1 bỏ qua, 0 lỗi; thêm `passwordFieldsLeaveTheSpaceBarBlank`) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt. Chưa thử trên máy ảo hay điện thoại; trên OPPO/ColorOS ô mật khẩu có thể chuyển sang bàn phím bảo mật của hãng.

## Release 0.8.7 (2026-12-08)

- Bản 0.8.7 (versionCode 41) gồm: icon phím Enter theo action và `?123` ở mọi hàng chữ của Gboard style (commit `9d06139`).
- `assembleRelease`, `testReleaseUnitTest` (237 test, 1 bỏ qua, 0 lỗi) và `lintRelease` (0 lỗi, 22 cảnh báo) đạt với JDK 17. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`). SHA-256 APK `42eea519…d97f3e`.
- Đã cài APK đã ký trên máy ảo API 35 (`gaptest35`): IME khởi động, ô Tên trong Danh bạ hiện mũi tên ở phím Enter (bố cục iOS), không crash. Chưa thử trên điện thoại.

## Icon phím Enter và nhãn ?123 ở Gboard style (2026-12-08, chưa thử trên điện thoại)

- Phím Enter hiện icon thay chữ tiếng Anh, ở cả ba bố cục, theo cách của VietTelex: **go**/**next** mũi tên, **send** máy bay giấy, **done** dấu ✓, **search** kính lúp, **previous** và mặc định ↵. Icon vẽ bằng path của TKeyboard, cùng nét với các icon khác. TalkBack đọc bằng tiếng Việt: Đi, Tìm kiếm, Gửi, Tiếp theo, Xong, Ô trước, Xuống dòng.
- Gboard style giữ nhãn `?123` ở ô email, địa chỉ web, mật khẩu và khi tìm emoji (trước đổi về `123`). Hàng phím và độ rộng không đổi.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (237 test, 1 bỏ qua, 0 lỗi) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt với JDK 17. Đã xem ảnh dựng Robolectric giao diện sáng cho mọi action. Chưa thử trên điện thoại, giao diện tối, xoay ngang hay TalkBack.
- Chưa làm: app đặt nhãn Enter riêng (VietTelex hiện ✓) vẫn bị bỏ qua; ô nhiều dòng có action vẫn hiện icon action.

## Release 0.8.6 (2026-12-08)

- Bản 0.8.6 (versionCode 40) gồm: khe phím và khe giữa hai hàng theo Gboard (Gboard style), rung và âm phím theo VietTelex, và sửa crash khi khởi động IME do `KeyVibrator` đọc `applicationContext` trước khi service gắn context (commit `f9317f8`, phát hiện ở phiên đo typo).
- `assembleRelease`, `testReleaseUnitTest` (236 đạt, 1 bỏ qua) và `lintRelease` (0 lỗi, 22 cảnh báo) đạt với JDK 17. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`). SHA-256 APK `be45e2bc…0b0801`.
- Đã cài APK đã ký trên máy ảo API 35 (`gaptest35`): IME khởi động, bàn phím hiện trong ô nhập Danh bạ, không crash. Chưa thử trên điện thoại.

, Gboard style (2026-12-08, chưa thử trên điện thoại)

- Ở Gboard style, chạm vào khe giữa hai hàng nay ra phím hàng trên, như Gboard. Điểm chạm được đẩy lên bằng đúng khoảng hở dọc đã vẽ (`KeyHit.liftToUpperRow`, gọi từ `hit` và `hitTap` của `IosKeyboardView`). Chạm phím thông minh dùng cùng vị trí đã đẩy. Hàng trên cùng không lấn lên thanh gợi ý. Phím cách nhận thêm phía dưới tối đa bằng khoảng hở đó nhưng không lấn vào hàng công cụ. iOS và Laban Key giữ cách chia đôi khe.
- Quét lại trên máy ảo `gaptest35` (Chạm phím thông minh tắt): E/D, F/C, góc E|R/D, V/Dấu cách nay đổi sang phím dưới đúng ở mép trên của phím dưới, giống Gboard (trước đổi ở giữa khe). Dưới phím cách vẫn khoảng 15 px (Gboard khoảng 33 px) vì giới hạn không lấn hàng công cụ.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (236 đạt, 1 bỏ qua; thêm `liftToUpperRowGivesTheGapBelowARowToThatRow`, `gboardStyleGivesTheRowGapToTheUpperKeyAndIosSplitsIt`) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt. Chưa thử trên điện thoại; chưa đo khi bật Chạm phím thông minh, khi xoay ngang hay chế độ một tay.

## Khe phím Gboard style và so vùng chạm với Gboard (2026-12-08, chưa thử trên điện thoại)

- Gboard style vẽ khe ngang giữa hai phím 2,4 unit mỗi bên thay vì 3 (`IosKeyboardView`, nhánh `gboard`). Trên máy ảo 1080×2400 mật độ 420, khe ở giữa phím nay khoảng 13 px, Gboard 14.2 khoảng 14 px (trước là khoảng 20 px). Vùng chạm không đổi; iOS và Laban Key giữ nguyên.
- Đã so khung phím với Gboard 14.2 trên máy ảo: hàng cao bằng nhau (khoảng 155 px một hàng, phím 121–123 px), hàng A–L thụt nửa phím, Shift/⌫ rộng 1,5 phím. Cụm phím của TKeyboard cao hơn khoảng 50 dp vì Gboard có thanh công cụ phía trên, còn TKeyboard có hàng quả địa cầu phía dưới. tungnt giữ cách này vì đã chỉnh được vị trí dọc trong Cài đặt.
- Đã chạm quét từng 3 px qua các khe (máy ảo riêng `gaptest35`, script trong scratchpad, không đưa vào repo), mỗi bàn phím đo theo khung phím của chính nó:
  - Khe ngang (Q|W, G|H): cả hai chia đôi khe.
  - Khe giữa hai hàng (E/D, F/C, góc E|R/D, C/Dấu cách): **Gboard tính cả khe cho phím hàng trên**; phải vào khung phím dưới mới ra phím dưới. TKeyboard chia đôi khe: khi tắt Chạm phím thông minh, nửa dưới khe (khoảng 19 px ≈ 7 dp) ra phím hàng dưới.
  - Khi bật Chạm phím thông minh (mặc định), ranh giới đổi ngay theo tần suất chữ đầu từ. Ở đầu ô trống, chạm khe F/C ra C từ +3 px, góc E|R ra R, khe Q|W nghiêng về Q. Gboard luôn hiện đúng phím theo hình học, sửa từ sau.
  - Dưới phím cách: Gboard nhận thêm khoảng 33 px; TKeyboard khoảng 15 px, phần còn lại là hàng công cụ (bỏ qua chạm).
  - Lề trái/phải hàng A–L và mép màn hình: giống nhau.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (234 đạt, 1 bỏ qua) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt với JDK 17. Ảnh và số đo chỉ từ máy ảo API 35; chưa so trên điện thoại thật, khi xoay ngang hay chế độ một tay.

## Kiểu âm tổng hợp theo VietTelex (2026-12-08, chưa thử trên máy)

- Thêm 4 kiểu âm vào **Cài đặt › Phản hồi bàn phím › Kiểu âm thanh**: **Gõ gỗ**, **Bàn phím cơ**, **Máy chữ**, **Bong bóng**. Công thức và seed lấy từ `KeySoundSynth` của VietTelex (MIT), port ở `audio/KeySoundSynth.kt`: vài sóng sin tắt dần cộng nhiễu lọc, có lọc thông thấp nên không chói.
- Mỗi kiểu có 3 tiếng: phím chữ, Xóa (trầm hơn), phím chức năng cho Dấu cách và Nhập (trầm và dài hơn). Máy chữ có thêm tiếng chuông khi bấm Nhập (280 ms).
- Không thêm tệp vào APK. Lần đầu bật âm, một luồng phụ dựng WAV 16-bit mono vào `cache/key-sounds/v1/` (13 tệp: 12 tệp khoảng 4 KB và tiếng chuông khoảng 25 KB) rồi nạp vào SoundPool. Đổi công thức thì tăng `KeySoundSynth.VERSION`. Nếu cache bị xóa, tệp được dựng lại ở lần nạp sau.
- Màn cài đặt hiện **Nghe thử Dấu cách** cho mọi kiểu có tiếng riêng (trừ Tiếng nhẹ, Tiếng trầm) và **Nghe thử phím Nhập** cho Máy chữ và Âm của máy.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (232 đạt, 1 bỏ qua; thêm `KeySoundSynthTest` 5 test: độ dài, chuẩn hóa đỉnh, tắt dần, tất định, các tiếng khác nhau, chuông chỉ ở Máy chữ, định dạng WAV) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt. Chưa nghe trên máy; chưa so tai với VietTelex; chưa đo thời gian dựng cache trên điện thoại.

## Âm thanh và rung theo VietTelex (2026-12-08, chưa thử trên máy)

- Rung phím đi qua `audio/KeyHaptics.kt` (port `HapticStrength` của VietTelex, MIT). Máy API 30+ có primitive dùng `Composition` TICK (≤ 70%) hoặc CLICK (> 70%) có scale. Máy chỉnh được biên độ dùng nhịp 7–16 ms. Motor ERM cũ chỉ đổi độ dài 5–30 ms, nên các mức % nay cảm khác nhau. Trước đây luôn là nhịp 8 ms. Máy không có motor dùng `performHapticFeedback(KEYBOARD_TAP)`.
- **Cài đặt › Phản hồi bàn phím** thêm công tắc **Rung theo hệ thống** (mặc định tắt). Bật thì bàn phím dùng hiệu ứng rung bàn phím của máy, theo cài đặt rung của máy, và ẩn ô Cường độ rung. Cường độ rung nay từ 10%; giá trị đã lưu dưới 10% được tính như 10%. Nút +/− rung thử bằng đúng hiệu ứng bàn phím dùng.
- Kiểu âm mới **Âm của máy** (`KeySoundStyle.SYSTEM`) gọi `AudioManager.playSoundEffect(FX_KEYPRESS_*)`, có âm riêng cho Dấu cách, Xóa và Nhập. Chỉ kêu khi máy bật Âm thanh khi chạm. Khác VietTelex: không tự phát âm máy khi tắt Âm thanh, để người đã tắt âm không bỗng nghe tiếng sau khi cập nhật.
- `KeyboardSounds` đọc chế độ chuông tối đa 1 lần mỗi 2 s thay vì mỗi phím. Khi ẩn bàn phím chỉ `autoPause`, giữ mẫu đã nạp. Không thêm việc nhả SoundPool sau 3 phút vì 6 mẫu ngắn tốn ít RAM.
- Mặc định không đổi (Rung bật, 35%; Âm tắt). Sao lưu JSON mang theo `systemHaptics`.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (227 đạt, 1 bỏ qua; thêm `KeyHapticsTest` 6 test và kiểm tra mã hóa `systemHaptics`) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt với JDK 17. Chưa thử trên máy ảo hay điện thoại: chưa cảm nhận rung trên LRA/ERM, chưa nghe Âm của máy, chưa xem màn Phản hồi bàn phím mới.

## Release 0.8.5 (2026-12-07)

- Bản 0.8.5 (versionCode 39) gồm: màn Cài đặt màu trung tính và 7 theme VietTelex, Telex ở ô email, ⌫ an toàn ở mép, và các luật khôi phục từ tiếng Anh/viết tắt/mã lệnh (mục 1–3 của [viettelex-comparison](systems/viettelex-comparison.md)).
- `assembleRelease`, `testReleaseUnitTest` (222 test đạt, 1 bỏ qua) và `lintRelease` (0 lỗi, 23 cảnh báo) đạt với JDK 17 trên Linux. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`). SHA-256 APK `10cc6927…d108`.
- [v0.8.5](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.8.5) là bản Latest, đăng bằng `scripts/publish-release.sh`. Tag trỏ `75dd409`. Script xác nhận link README tải đúng APK, SHA-256 khớp.
- Chưa cài thử trên máy ảo hay điện thoại.

## Cài đặt màu trung tính và theme VietTelex (2026-12-07, commit `0b4d419`, chưa thử trên máy)

- Phương án A của [settings-palette-plan](systems/settings-palette-plan.md): màn Cài đặt bỏ bảng "vàng nâu" (kem, nhấn nâu `#8C4605`). Nay nền xám `#F2F2F7` / khung trắng, chữ phụ `#6C6C70`, nhấn xanh `#0A5BD3`; tối nền đen / khung `#1C1C1E`, nhấn `#5E9BFF`. Công tắc dùng màu nhấn. Ô icon tiêu đề giữ màu kem như icon launcher (`Palette.iconTile`).
- Thêm 7 theme bàn phím lấy màu từ VietTelex (MIT): Hồng đào, Trời xanh, Oải hương, Xanh lá dịu, Xám trung tính, Máy chữ cổ (có sáng + tối) và Neon (chỉ tối). Mã `vt-*` nên không đụng theme cũ; không lấy hoạ tiết, hiệu ứng viền hay âm thanh. Ghi công trong `licenses/VIETTELEX-MIT.txt` và màn Nguồn và giấy phép.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (222 đạt, 1 bỏ qua; thêm `vietTelexThemesFollowLightAndDark`, `settingsPaletteTextReadsOnBackgroundAndCards`; `everyThemeKeepsKeyLabelsReadable` tự kiểm cả 7 theme mới) và `lintDebug` (0 lỗi, 51 cảnh báo, như trước) đạt. Đã xem ảnh Robolectric `settings.png` và `themes.png`. Chưa xem trên máy; chưa chụp màn Cài đặt chế độ tối.

## Telex ở ô email và ⌫ ở mép màn hình (2026-12-07, commit `7aa0f88`, chưa thử trên máy)

- Mục 3 của [viettelex-comparison](systems/viettelex-comparison.md).
- **Ô email** (Telex): trước đây tắt Telex hẳn, nên ô "Đến" của Gmail (cũng tìm danh bạ theo tên) không gõ được "Sơn". Nay vẫn gõ Telex, nhưng phím không phải chữ (`@ . _ - +`, số) trả từ đang gõ về đúng phím đã bấm, và từ đó chữ trong token gõ thẳng: `thuongw@gmail.com`, `sown123@x.vn` giữ nguyên, `Sown` → Sơn. Dấu cách giữ âm tiết Việt hợp lệ, âm tiết sai trả phím gốc (`google`). VNI vẫn tắt ở ô email vì số là ký tự địa chỉ. Không học từ, không gợi ý ở ô email (như cũ).
- **⌫ ở dải cử chỉ mép**: ⌫ vẫn xoá ngay lúc chạm, trừ khi chạm bắt đầu trong dải cử chỉ Quay lại của hệ thống (`systemGestureInsets`, Android 10+; điều hướng 3 nút thì dải rộng 0). Khi đó ⌫ xoá lúc nhấc tay, bị huỷ (hệ thống nhận vuốt Quay lại) hoặc trượt quá ngưỡng thì bỏ. Giữ yên vẫn xoá liên tục. Âm/rung cũng dời tới lúc xoá.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (220 đạt, 1 bỏ qua; thêm `emailFieldsKeepTelexForNamesButAddressesAsTyped`, `deleteInBackGestureBandActsOnLiftAndIgnoresCancelledSwipes`, `deleteOutsideGestureBandStillActsOnTouchDown`) và `lintDebug` (0 lỗi, 51 cảnh báo, như trước) đạt. Robolectric giả lập dải mép; chưa kiểm trên máy rằng cửa sổ IME nhận đúng `systemGestureInsets` và ACTION_CANCEL khi vuốt Quay lại. Chưa thử Gmail thật.

## Viết tắt in hoa, mã lệnh, đơn vị và tên kèm chữ viết tắt (2026-12-07, commit `358073a`, chưa thử trên máy)

- Mục 2 của [viettelex-comparison](systems/viettelex-comparison.md). Chỉ có tác dụng khi bật **Khôi phục phím khi âm tiết sai** (mặc định tắt), chỉ với Telex.
- Viết tắt in hoa 2–3 phím có cách đọc là âm tiết hiếm được trả phím gốc: `NAS`, `OS`, `AWS`, `NOW`, `HOW`. Âm tiết thường gặp vẫn là tiếng Việt (`CÓ`, `ĐI`, `Ở`, `ỦA`). Bảng âm tiết thường gặp `engine/CommonSyllables.kt` sinh từ `vi.tsv` (Zipf ≥ 4) cộng các âm tiết một chữ của VietTelex. Thêm danh sách đóng `ASAP`, `WWDC`, `USSR`…
- Từ ngay sau `_`, hoặc sau `.`/`/` khi từ trước là mã (`self.bar`), chỉ mang dấu thanh thì trả phím gốc (`my_var`). Từ có â ê ô ă ơ ư đ vẫn giữ (`ok.đi`). Sau số, ư do một mình phím w tạo là đơn vị (`100W`, `10kW`); `5trăm`, `100đ` vẫn giữ.
- Tên kèm 2–4 chữ viết tắt in hoa giữ phần tên tiếng Việt: `PhuwowngTH` → PhươngTH, `NguyeenXJ` → NguyênXJ. Không áp cho viết tắt mã (`MaxID`) hay tên biến (`DataDB`).
- Đánh đổi: 118 âm tiết hiếm (Zipf < 4) gõ in hoa 2–3 phím sẽ thành phím gốc, ví dụ `VÒ`, `BÚ`, `MỲ`. Âm tiết chỉ có đ (`ĐU`) vẫn giữ.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (219 đạt, 1 bỏ qua) và `lintDebug` (0 lỗi, 51 cảnh báo, bằng code cũ) đạt. Bộ ca VietTelex khi bật khôi phục: `restore_raw` 7.101 → 7.113/7.251 (98,1%), `transform` 415 → 424/427, `keep_as_typed` giữ 371/373. Chưa thử gõ trên máy.

## Khôi phục từ tiếng Anh theo VietTelex (2026-12-07, commit `14b468d`, chưa thử trên máy)

- Khi bật **Khôi phục phím khi âm tiết sai**, từ tiếng Anh như `office`, `message`, `password`, `posts`, `more`, `those` nay được trả đúng phím đã gõ khi chốt từ. Trước đây chúng thành ofice, mesage, pasword, pots, mỏe, thóe. Từ tiếng Việt thật luôn được ưu tiên: `cast` vẫn ra cát, `rest` ra rét, `test` ra tét. Phím thoát ở cuối từ giữ chữ đang hiện (`pass` → pas, `passs` → pass).
- Mã nguồn: `engine/EnglishWords.kt` (519 từ, lọc từ danh sách MIT của VietTelex, ghi công trong Nguồn và giấy phép) và `VietnameseComposer.foreignKeys`. Chi tiết và số đo: [viettelex-comparison](systems/viettelex-comparison.md).
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (216 đạt, 1 bỏ qua; thêm `LexiconRestoreTest` và các ca trong `InputSessionTest`) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt. Đo trên bộ ca của VietTelex: từ Anh bị biến đổi được trả đúng tăng từ 88,5% lên 97,9%. Khi tắt khôi phục (mặc định), kết quả không đổi. Chưa thử gõ trên máy.

## Release 0.8.4 (2026-12-07)

- Bản 0.8.4 (versionCode 38) gồm vùng chạm phím như Gboard (mục dưới). Đã ghi [VietTelex](https://github.com/ptrinh/VietTelex) làm dự án tham chiếu trong `docs/DEVELOPMENT.md` và `AGENTS.md`.
- `assembleRelease`, `testReleaseUnitTest` (215 test đạt, 1 bỏ qua) và `lintRelease` (0 lỗi, 22 cảnh báo) đạt với JDK 17 trên Linux. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`). SHA-256 APK `3877633b…3ffc`.
- [v0.8.4](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.8.4) là bản Latest, đăng bằng `scripts/publish-release.sh`. Tag trỏ `50ade45`. Script xác nhận link README tải đúng APK, SHA-256 khớp.
- Chưa cài thử trên máy ảo hay điện thoại.

## Vùng chạm phím như Gboard (2026-12-07, chưa thử trên máy)

- Trước đây `hit()` chỉ nhận điểm nằm trong khung một phím. Khoảng trống hai bên hàng A–L (hàng này thụt vào nửa phím mỗi bên) và các khe giữa các phím không nhận chạm. Vuốt từ phím vào khe rồi nhả tay cũng làm mất ký tự.
- Nay nếu điểm chạm không trúng khung phím nào, `KeyHit.nearest` (`ui/KeyHit.kt`) chọn phím gần nhất, đo khoảng cách tới mép khung nên phím cùng hàng được ưu tiên. Tầm với tối đa là `max(21dp, 0,6 × bề rộng phím)`, đủ phủ phần thụt nửa phím trên điện thoại và tablet, nhưng không phủ lề rộng của chế độ một tay hay lề công cụ trên tablet. Cách làm tham khảo [VietTelex](https://github.com/ptrinh/VietTelex) `TouchGeometry.kt`: nới khung phím, lấy phím gần nhất với tầm 21dp và bỏ qua dải gợi ý. Ở đây tầm với tính theo bề rộng phím để vẫn đúng trên màn rộng.
- Chỉ áp dụng trong dải các hàng phím. Dải gợi ý, khoảng đệm dưới và hàng công cụ cuối (đổi ngôn ngữ, micro) vẫn bỏ qua chạm trượt, để chạm nhầm không mở micro. Bảng emoji không dùng cơ chế này. Smart touch (`TouchDecoder`) vẫn nhận ký tự vật lý đã chọn như cũ.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (215 đạt, 1 bỏ qua; thêm `tapsBesideTheInsetMiddleRowGoToTheEdgeKeys`, `nearestKeyFallbackStaysInsideTheKeyRows`) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt với JDK 17. Chưa thử trên máy; chưa kiểm cảm giác gõ thật ở mép A/L và khi dùng chế độ một tay.

## GitHub Release 0.8.3 (2026-12-07)

- [v0.8.3](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.8.3) là bản Latest, đăng bằng `scripts/publish-release.sh` (curl + REST API, không dùng `gh`). Tag trỏ `37f5eae`. Ghi chú phát hành gồm cả theme (0.8.2) và sao lưu (0.8.1), vì hai bản này không đăng riêng; tag `v0.8.1` và `v0.8.2` vẫn còn nhưng không có release.
- Script xác nhận link README tải đúng APK, SHA-256 `14b54664…c2e` khớp tệp cục bộ.
- Chưa cài thử APK release 0.8.3 trên máy ảo hay điện thoại.

## Tách/gộp phím emoji và hàng cuối theo loại ô nhập (2026-12-07, chưa commit, chưa thử trên máy)

- **Cài đặt › Phím › Gộp emoji vào phím dấu phẩy** (`TypingOptions.mergeEmojiComma`, mặc định bật, giữ hành vi cũ). Công tắc hiện khi bật phím emoji và đang dùng Gboard style hoặc đã bật phím dấu phẩy. Khi tắt: iOS có phím emoji riêng cạnh phím dấu phẩy; Gboard style thêm phím emoji sau dấu phẩy, dấu cách hẹp lại (4.3 thay 5.3); Laban Key mở emoji bằng cách giữ Return như khi chưa gộp. Biểu tượng emoji nhỏ ở góc phím luôn hiện, không phụ thuộc **Hiện ký hiệu nhỏ trên phím**.
- Hàng cuối theo loại ô nhập, theo cách của LatinIME AOSP (gốc của Gboard): ô địa chỉ web (`TYPE_TEXT_VARIATION_URI`) có phím `/` thay vì `@`; ô email và email web giữ `@`. Trong cả hai, giữ `.` để chọn `.com`, `.vn`, `.com.vn`, `.net`, `.org`, `.edu` (thả tay ngay thì gõ `.com`); tên miền không bị viết hoa khi bật Shift. Không tìm được tài liệu chính thức của Gboard về các phím này; hành vi dựa vào bố cục AOSP.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (213 đạt, 1 bỏ qua; thêm `emojiCanBeSplitFromTheCommaKey`, `webAddressesGetSlashAndEmailGetsAt` và kiểm tra mã hóa `mergeEmojiComma`) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt. Chưa thử trên máy; chưa xác minh ô nhập của trình duyệt mà người dùng gặp thật sự khai báo kiểu URI (thanh địa chỉ Chrome là URI; ô chat trong trang web thường là văn bản thường và không có phím `@`/`/`).

## Bảng giữ phím nổi trên hàng đầu và ẩn ký hiệu nhỏ trên phím (2026-12-07, chưa commit, chưa thử trên máy)

- Trước đây bảng ký tự khi giữ phím được vẽ trong canvas của bàn phím, vị trí bị kẹp về mép trên của view nên ở hàng Q–P bảng đè lên chính hàng đầu. Nay bảng nằm trong `PopupWindow` riêng (`ui/AlternativesPopup.kt`), đặt phía trên phím giống ô chữ nổi (`KeyPreviewPopup`), chỉ kẹp theo mép màn hình. Popup không nhận chạm; view bàn phím vẫn theo dõi ngón tay và chọn ô theo trục ngang như cũ. Nếu không mở được popup (cửa sổ IME vừa đóng) thì vẽ lại trong canvas như trước.
- **Cài đặt › Phím tắt › Hiện ký hiệu nhỏ trên phím** (`TypingOptions.keyHints`, mặc định bật): tắt để ẩn mọi ký hiệu nhỏ ở góc phím trên mọi hàng (số hàng đầu, ký hiệu khi bật giữ/vuốt để nhập ký hiệu). Biểu tượng emoji nhỏ ở góc phím không bị ẩn. Giữ phím và vuốt vẫn nhập như cũ. Tùy chọn lưu trong `OptionsCodec`, nên đi kèm tệp sao lưu.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (211 đạt, 1 bỏ qua; thêm kiểm tra mã hóa `keyHints` vào `SettingsAndEmojiTest`) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt với JDK 17 trên Linux. Không có máy ảo hay điện thoại, nên chưa xem bảng nổi thực tế, chưa kiểm khi bàn phím sát mép trên màn hình (ngang, một tay, OEM) và chưa thử công tắc trên máy.

## Release 0.8.3 (2026-12-07)

- Bản 0.8.3 (versionCode 37) gồm bảng giữ phím nổi trên hàng đầu, công tắc **Hiện ký hiệu nhỏ trên phím**, **Gộp emoji vào phím dấu phẩy**, phím `/` cho ô địa chỉ web và giữ `.` để chọn tên miền.
- `assembleRelease`, `testReleaseUnitTest` (213 test đạt, 1 bỏ qua) và `lintRelease` (0 lỗi, 22 cảnh báo) đạt với JDK 17 trên Linux. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`), đạt căn chỉnh 16 KiB. SHA-256 APK `14b54664…6c2e`.
- Chưa cài thử trên máy ảo hay điện thoại vì máy không có thiết bị. Các tính năng mới chưa được kiểm trên máy.

## Release 0.8.2 (2026-12-07)

- Bản 0.8.2 (versionCode 36) gồm theme bàn phím và sao lưu của 0.8.1. GitHub Release 0.8.1 không được tạo vì `gh` chưa đăng nhập; tag `v0.8.1` vẫn còn nhưng không có APK, nên 0.8.2 là bản phát hành tiếp theo sau 0.8.0.
- `assembleRelease`, `testReleaseUnitTest` (211 test đạt, 1 bỏ qua) và `lintRelease` (0 lỗi, 22 cảnh báo) đạt với JDK 17 trên Linux. Ký bằng `tkeyboard-release` (vân tay `0ff3e74a…cf357c`), đạt căn chỉnh 16 KiB. SHA-256 APK `5eae67ed…fa22`.
- GitHub Release v0.8.2 đã được tạo. Chưa cài thử trên máy ảo hay điện thoại.

## Đổi theme bàn phím (2026-12-07, chưa commit, chưa thử trên máy)

- **Giao diện → Theme** có lưới ô xem trước vẽ bằng chính màu của từng theme, công tắc **Viền phím** và nhóm **Sáng hay tối**. Có 16 theme: Theo bố cục (mặc định), Kiểu iOS, iOS cổ điển, Kiểu Gboard, Material xanh lá, Theo hình nền (Android 12+), Tương phản cao, Đen AMOLED, Catppuccin, Nord, Dracula, Xanh đêm, Tím, Hồng, Bạc hà, Cát. Theme chỉ có một biến thể không đổi theo Sáng/Tối.
- Mặc định "Theo bố cục" giữ đúng màu cũ của từng bố cục, nên người dùng cũ không thấy thay đổi và không cần migration. Màu từ nay là `KeyboardColors` (`settings/KeyboardThemes.kt`). `IosKeyboardView` cache màu theo đối tượng cài đặt và chế độ đêm. Service, panel dịch, clipboard, giọng nói, viết tay và thanh điều hướng lấy nền và sáng/tối từ theme. `themeId` và `keyBorders` được lưu trong DataStore và đi kèm tệp sao lưu.
- Theo hình nền dùng màu hệ thống `system_accent*/neutral*`, tự đẩy chữ về đen hoặc trắng nếu tương phản dưới 4.5:1. Máy cũ hơn Android 12 không thấy mục này.
- Ghi công bảng màu Nord, Dracula, Catppuccin (MIT) ở `docs/licenses/THEME-PALETTES.txt` và trong Nguồn và giấy phép.
- Kiểm chứng: `KeyboardThemesTest` (6 test: tương phản chữ phím ≥ 4.5:1 và Return ≥ 3:1 cho mọi theme × sáng/tối, Tương phản cao ≥ 7:1, màu cũ không đổi, theme cố định, viền phím, sao lưu) và `ThemeRenderTest` (dựng bàn phím bằng Robolectric cho cả 32 biến thể, ảnh ở `app/build/test-screenshots/themes.png`, đã xem). Toàn bộ `testDebugUnitTest` và `lintDebug` đạt; số liệu ở mục ROADMAP. Chưa xem màn chọn theme hay bàn phím trên máy ảo hoặc điện thoại. Panel clipboard, giọng nói, viết tay mới chỉ đổi màu nền; thẻ và chữ bên trong vẫn theo sáng/tối.
- Với Kiểu iOS 26, phím Return thường vẫn xám như iOS; màu nhấn của theme chỉ hiện ở Return dạng hành động (Tìm, Gửi…) và ở lựa chọn ký tự khi giữ phím.

## Release 0.8.1 (2026-12-07)

- Bản 0.8.1 (versionCode 35) thêm Sao lưu và khôi phục bằng tệp JSON. Bản này cài đè được lên 0.8.0 vì dùng cùng khóa `tkeyboard-release`.
- `assembleRelease`, `testReleaseUnitTest` (204 test đạt, 1 bỏ qua) và `lintRelease` (0 lỗi, 22 cảnh báo) đạt với JDK 17 trên Linux. `scripts/sign-release.sh` ký và kiểm tra vân tay `0ff3e74a…cf357c` cùng căn chỉnh 16 KiB. SHA-256 APK `2544d6c0…9bc0`.
- Chưa cài thử trên máy ảo hay điện thoại vì máy không có emulator. Luồng chọn tệp xuất/nhập và cài đè từ 0.8.0 chưa được kiểm trên thiết bị.

## Sao lưu và khôi phục bằng tệp JSON (2026-12-07, chưa thử trên máy)

- **Cài đặt → Sao lưu và khôi phục** có **Xuất ra tệp** và **Nhập từ tệp**. App dùng trình chọn tệp của hệ thống, nên người dùng tự chọn nơi lưu (bộ nhớ máy, USB, Drive) và app không cần thêm quyền. Tệp `tkeyboard-backup-<ngày>.json` (`format`, `schema` 1) gồm cài đặt bàn phím và từ điển cá nhân.
- Tệp không có từ đã học, bảng nhớ tạm, khóa API dịch, emoji gần đây hay nội dung đã gõ, và không được mã hóa.
- Khi nhập, app đọc và kiểm tra cả tệp trước, rồi hiện xác nhận (ngày, phiên bản, số từ). Cài đặt bị ghi đè; giá trị sai kiểu hoặc ngoài khoảng dùng mặc định hoặc bị kẹp lại. Từ điển được gộp: từ đã có giữ id và nhận phím tắt trong tệp. App từ chối tệp lạ, tệp hỏng, tệp từ phiên bản mới hơn và tệp trên 5 MiB.
- Mã nguồn: `settings/Backup.kt` (`BackupCodec`, `BackupRepository`). Đọc/ghi cài đặt tách thành `decodeKeyboardPreferences` / `writeKeyboardPreferences`, dùng chung cho luồng sống và khi nhập. Thêm `PersonalDictionary.merge`.
- Kiểm chứng: `assembleDebug`, `testDebugUnitTest` (204 test đạt, 1 bỏ qua, trong đó có 6 test mới của `BackupCodecTest`) và `lintDebug` (0 lỗi, 50 cảnh báo) đạt với JDK 17 trên Linux. Máy chưa có emulator, nên chưa thử luồng chọn tệp, việc IME nhận cài đặt sau khi nhập, hay Drive trên máy ảo hoặc điện thoại thật.
- Tính năng này vào sau 0.8.0, nên người dùng ≤ 0.7.x vẫn không mang được dữ liệu sang khóa ký mới.

## Release 0.8.0 với khóa ký mới (2026-12-07)

- Khóa ký mới `tkeyboard-release` (RSA 4096) được tạo trên máy Linux, đặt tại `.signing/tkeyboard/{release.p12,password}`. Vân tay `0ff3e74a…cf357c` đã ghi vào `docs/tungnt-release-certificate.json`, vân tay khóa cũ giữ trong `previous`. Script ký mới `scripts/sign-release.sh`; script `.ps1` dùng chung cấu trúc, không còn DPAPI. Quy trình sao lưu và khôi phục viết trong `docs/release-signing.md`.
- tungnt đã sao lưu khóa vào trình quản lý mật khẩu.
- Build release với Temurin JDK 17 và Android SDK cài ở `~/Android/Sdk`. Kết quả: 198 unit test đạt (gồm Robolectric), 1 bỏ qua; `lintRelease` 0 lỗi, 22 cảnh báo. APK `outputs/tungnt-keyboard-0.8.0-release.apk` qua `apksigner verify` (v2+v3), căn chỉnh 16 KiB đạt và SHA-256 khớp tệp `.sha256`. Script `.ps1` mới chưa chạy thử trên Windows. Chưa cài thử trên máy ảo hay điện thoại thật.
- GitHub Release [v0.8.0](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.8.0) là bản Latest, tag trỏ commit af97f02. Link trong README trả HTTP 200. APK tải về từ GitHub có SHA-256 `39b7158b…644346`, khớp tệp cục bộ và tệp `.sha256` đã đăng, và được ký bằng chứng thư `0ff3e74a…cf357c`.
- Hướng sao lưu và đồng bộ dữ liệu cho bản sau nằm trong [data-sync-plan](systems/data-sync-plan.md).

## Spell-check theo UniKey (2026-12-07, chưa build APK)

- Phát hành dưới tên 0.8.0 (versionCode 34), xem mục trên.

- Đã build ukengine cục bộ làm bản đối chứng. Sửa crash `aiw` trong `canStartHorn` (do commit 2ae2092).
- Theo UniKey: dừng biến đổi khi từ không thể là tiếng Việt (`class`, `website`); từ chối dấu làm sai chính tả (`micro`, `hocr`, `manha`); phím thoát dính (`asss`→`ass`); giữ `đc`/`vnđ`. Thêm luật p/t/c/ch chỉ sắc/nặng, không `-ing`, `-nh`/`-ch` sau a/ê/i/y/oa/uê/uy. Bảng âm tiết dựng sẵn ở luồng nền khi IME khởi động.
- Kiểm chứng: 49 test JVM đạt. Đối chiếu ukengine trên khoảng 64 000 chuỗi cho kết quả 0 từ Việt sai, và tiếng Anh bị biến dạng giảm từ 12 321 xuống 2 790. Chưa chạy `./gradlew` (máy thiếu Android SDK), nên chưa biên dịch `LumaInputMethodService`. Chưa chạy lint, Robolectric (RawTelexTest, DirectTypingTest…) và chưa thử trên máy. Chi tiết trong [unikey-comparison](systems/unikey-comparison.md).

## Telex theo EVKey (2026-12-07, chưa build APK)

- Đã sửa lỗi `Ez`/`Pizza`/`quiz` mất chữ `z`. `z` (VNI `0`) chỉ xóa dấu thanh, không còn xóa mũ/móc/đ. Thêm `w`→`ư` khi không có nguyên âm để gắn (`nhw`→`như`, `ww`→`w`), và `thuowr`→`thuở`. Quyết định ghi trong DECISIONS.
- Kiểm chứng: biên dịch engine bằng Kotlin compiler đi kèm Gradle và chạy 46 test JVM (VietnameseComposer, ShapeEditing, Restore, InputSession, BrowserField, SmartPunctuation), tất cả đạt. Ma trận 57 chuỗi Telex đối chiếu đều khớp. Máy làm việc thiếu Android SDK nên chưa chạy `assembleDebug`, `testDebugUnitTest` đầy đủ, `lintDebug`, Robolectric hoặc thử trên điện thoại.

## Chuẩn bị release 0.7.8

- Build release, unit test và lint đạt với JBR 21: 191 test đạt, 1 bỏ qua. APK đã ký khớp chứng thư đăng ký và kiểm tra căn chỉnh 16 KiB đạt.
- Máy ảo cài đè bản 0.7.7 lên 0.7.8 thành công, giữ thời điểm cài ban đầu và IME đang chọn. Chưa kiểm tra lại thao tác gõ trên APK release hoặc trên điện thoại thật. GitHub Release [v0.7.8](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.8) là bản Latest; tag trỏ commit 9e3a2ed, link README trả HTTP 200 và SHA-256 APK trên GitHub khớp tệp cục bộ.

## default TKeyboard sound

- **Cài đặt → Phản hồi bàn phím → Âm thanh** có bộ **default TKeyboard sound** đã duyệt với mẫu tổng hợp riêng cho phím thường, Dấu cách và Xóa. Có nút nghe thử cho cả ba. Giữ Xóa phát âm theo nhịp lặp hiện có.
- Dùng bộ âm mới khi chưa có kiểu âm lưu. Các lựa chọn **Tiếng nhẹ** và **Tiếng trầm** đã lưu vẫn được đọc từ DataStore. Công tắc âm thanh mặc định tắt.
- Build debug và APK kiểm thử đạt với JBR 21, đích Java 17. Có 191 unit test đạt, 1 bỏ qua, lint 0 lỗi và 50 cảnh báo. Máy ảo Android API 37 xác nhận chọn và lưu kiểu âm sau khi mở lại, ba mục nghe thử, phát âm và thao tác phím thường, Dấu cách, chạm và giữ Xóa trong Gõ thử. Sáu ca kiểm thử IME đều đạt. APK thử ở `outputs/TKeyboard-0.7.8-default-sound-debug.apk`. Chưa nghe thử trên điện thoại thật.

## Lịch sử cập nhật

- Bản đang phát triển 0.7.8 (versionCode 33) có **Cài đặt → Lịch sử cập nhật**. Ghi chú từ 0.7.0 đến bản đang cài được đóng gói cùng APK và sắp từ mới đến cũ.
- Sau khi cài đè, thẻ **Có gì mới** trong Cài đặt mở thẳng lịch sử. DataStore lưu mã phiên bản đã xem để ẩn thẻ sau khi mở. Lần cài mới ghi nhận phiên bản ban đầu khi mở Cài đặt và vẫn cho phép xem lịch sử.
- `assembleDebug` và `assembleDebugAndroidTest` đạt với JBR 21, đích Java 17. Năm unit test của Lịch sử cập nhật đạt. `lintDebug` có 0 lỗi và 50 cảnh báo. Build dùng cache trong workspace và cấu hình Gradle cục bộ cho các lớp Java `BuildConfig` sinh tự động do giới hạn quyền của môi trường. Bộ unit test đầy đủ chưa đạt vì Robolectric không đọc được các JAR Android trong cache Maven.
- Máy ảo Android API 37 cài đè 0.7.6 debug lên 0.7.8 debug và giữ thời điểm cài ban đầu. Đã kiểm tra thẻ sau cập nhật, lịch sử đến 0.7.0, ẩn thẻ khi quay lại và mở lại ứng dụng, và mở lịch sử từ mục cố định trong Cài đặt. Cả 6 ca kiểm thử IME đạt. APK thử ở `outputs/TKeyboard-0.7.8-update-history-debug.apk`. Chưa thử trên điện thoại thật hoặc build release.

## TKeyboard 0.7.7

- Release `v0.7.7` (versionCode 32) phát hành hai kiểu âm phản hồi bàn phím. `assembleRelease`, `testReleaseUnitTest` và `lintRelease` đạt với JBR 21, đích Java 17. Có 186 unit test đạt, 1 bỏ qua, lint 0 lỗi và 15 cảnh báo. APK dùng chứng thư release đã đăng ký và đạt kiểm tra zipalign 16 KiB.
- Máy ảo Android API 37 cài đè APK đã ký từ 0.7.6, giữ bản cài và IME đang chọn. Tùy chọn âm thanh đã bật dùng Tiếng nhẹ sau cập nhật. Đã kiểm tra hai kiểu âm, lưu Tiếng trầm, Telex, chạm và giữ Xóa, Nhập và chọn bố cục Laban Key. Android ghi nhận luồng phát âm. Chưa nghe thử trên điện thoại thật.
- GitHub Release `v0.7.7` là bản Latest. Tag và metadata APK cùng trỏ tới commit `eb35d5a`. Link README trả HTTP 200. SHA-256 của APK và tệp kiểm tổng công khai khớp với bản cục bộ. [Bản phát hành 0.7.7](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.7).

## Hai kiểu âm phản hồi bàn phím

- **Phản hồi bàn phím → Âm thanh** cho chọn **Tiếng nhẹ** hoặc **Tiếng trầm**. Mỗi kiểu dùng hai mẫu tổng hợp riêng cho phím thường và phím Xóa, có nút nghe thử và dùng mức âm lượng chung. Âm thanh mặc định tắt. Cài đặt cũ chưa chọn kiểu sẽ dùng Tiếng nhẹ.
- IME nạp trước mẫu bằng `SoundPool`. Giữ phím Xóa phát âm theo nhịp lặp của phím. Máy ảo Android API 37 xác nhận lựa chọn Tiếng trầm được lưu sau khi đóng và mở lại, phát sinh luồng âm khi nghe thử và khi gõ, đồng thời chạm và giữ Xóa sửa nội dung đúng trong Gõ thử.
- `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest` và `lintDebug` đạt với JBR 21, đích Java 17. Có 186 unit test đạt, 1 bỏ qua, lint 0 lỗi và 50 cảnh báo. Cả 6 ca kiểm thử IME chạy đạt trên máy ảo Android API 37. Chưa nghe thử trên điện thoại thật.

## TKeyboard 0.7.6

- Bản release (versionCode 31) cập nhật sửa dấu Telex/VNI trong từ đang gõ và thêm tùy chọn khôi phục phím khi chốt âm tiết sai. Tùy chọn mặc định tắt.
- `assembleRelease`, `testReleaseUnitTest` và `lintRelease` đạt với JBR 21, đích Java 17. Có 186 test đạt, 1 bỏ qua, lint 0 lỗi và 15 cảnh báo. APK dùng chứng thư release đã đăng ký và đạt kiểm tra zipalign 16 KiB.
- Máy ảo Android API 37 cài đè APK đã ký từ 0.7.5, giữ thời điểm cài ban đầu và giữ TKeyboard làm IME được chọn. Màn Gõ thử xác nhận **tuổi**, hai cách gõ `thuongw`, **gôgle** → **google** khi bật tùy chọn, cùng Dấu cách, Xóa và Nhập. Chưa thử trên điện thoại thật.
- GitHub Release `v0.7.6` là bản Latest. Tag và metadata APK cùng trỏ tới commit `a11d7a7`. Link README trả HTTP 200. SHA-256 của APK và tệp kiểm tổng công khai khớp với bản cục bộ. [Bản phát hành 0.7.6](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.6).

## Sửa dấu tiếng Việt trong từ đang gõ

- Telex/VNI đổi cả cụm `ươ` ↔ `uô` và giữ dấu thanh. Ví dụ, `tuoiwr` thành **tưởi**, thêm `o` thành **tuổi**. Sau phụ âm cuối hoặc nguyên âm lướt, lặp `w` hoặc `7` gỡ móc nhất quán dù móc được gõ sớm hay muộn. `thuwongw` và `thuowngw` cùng cho `thuongw`. Phím Xóa hoàn tác lần gõ gần nhất.
- **Lựa chọn ưu tiên → Tiếng Việt → Khôi phục phím khi âm tiết sai** mặc định tắt. Khi bật, Dấu cách, dấu câu hoặc Nhập có thể trả lại phím đã gõ nếu đầu ra sai cấu trúc âm tiết, ví dụ **gôgle** → **google**. Tùy chọn tôn trọng thao tác gỡ dấu và thoát dấu chủ động, chỉ dùng các phím thật của từ đang gõ và chỉ áp dụng ở ô văn bản thường ngoài chế độ riêng tư.
- `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest` và `lintDebug` đạt với JBR 21, đích Java 17. Có 186 unit test đạt, 1 bỏ qua, lint 0 lỗi và 50 cảnh báo. APK ở `outputs/TKeyboard-vietnamese-editing-debug.apk`. Chưa thử trên điện thoại thật.
- Máy ảo Android API 37 chạy đạt cả 6 ca IME. Ca sửa dấu mới kiểm tra **tuổi**, hai cách gõ `thuongw`, và **gôgle** → **google** sau Dấu cách trong cả kiểu có và không có gạch chân. Bốn ca gõ nhanh cũ vẫn khớp toàn bộ ký tự. VNI được kiểm ở JVM.

## Benchmark gõ nhanh Telex

- [FastTypingBenchmarkTest](../app/src/androidTest/java/dev/luma/keyboard/FastTypingBenchmarkTest.kt) bơm sự kiện chạm qua Android vào TKeyboard 0.7.5 debug và so nguyên văn đầu ra trong `EditText`. Mỗi ca có 240 lần chạm và 176 ký tự kỳ vọng, tính cả dấu cách. Tốc độ đích 120 WPM quy theo 5 ký tự mỗi từ, tương đương khoảng 13,66 lần chạm mỗi giây với mẫu Telex này. Ca chạm chồng đặt hai lần chạm xuống cách nhau 30 ms và nhấc ngón thứ hai trước. [Cách tính WPM của Scott MacKenzie](https://www.yorku.ca/mack/RN-TextEntrySpeed)
- Máy ảo Android API 37 khớp 176/176 ký tự ở cả ba ca 120 WPM gồm gõ trực tiếp chạm đều, gõ trực tiếp chạm chồng và gõ có gạch chân chạm chồng. Mỗi ca chạy 17,5 giây từ lần chạm xuống đầu đến cuối. P95 độ lệch so với lịch bơm sự kiện là 1–2 ms. Ca đối chiếu khoảng 10 lần chạm/giây (87,9 WPM đầu ra) cũng khớp 176/176.
- Khi ngón thứ hai chạm xuống, bàn phím ghi nhận phím đang giữ trước rồi đánh dấu đã xử lý để lần nhấc ngón thứ nhất không nhập thêm phím. Nhịp chạm chồng kiểm tra đúng tình huống có thể đảo hoặc lặp ký tự này.
- Build debug và APK kiểm thử đạt với JBR 21, đích Java 17. Có 181 unit test đạt, 1 bỏ qua, lint 0 lỗi và 50 cảnh báo. Script kiểm thử thiết bị chạy đạt 5 ca, gồm 4 ca benchmark và 1 ca Telex có sẵn.
- Benchmark dùng bố cục iOS mặc định, chạm giữa phím, tắt tự viết hoa, tự sửa và học cá nhân. Chưa đo chạm lệch mép phím, độ trễ chạm đến khi chữ xuất hiện, điện thoại thật, VNI hoặc các ô nhập trong ứng dụng khác. Báo cáo EVKey về mất/lặp/đảo chữ cũng ghi nhận hành vi khác nhau theo ô nhập. [EVKey #85](https://github.com/lamquangminh/EVKey/issues/85)

## TKeyboard 0.7.5

- Bản release (versionCode 30) gồm kéo chỉnh vị trí bàn phím với quả cầu cố định, bộ chọn bố cục Laban Key, iOS và Gboard style, cùng chữ nổi phía trên phím.
- `assembleRelease`, `testReleaseUnitTest` và `lintRelease` đạt với JBR 21, đích Java 17. Có 181 test đạt, 1 bỏ qua, lint 0 lỗi và 15 cảnh báo. APK dùng chứng thư release đã đăng ký và đạt kiểm tra zipalign 16 KiB.
- Máy ảo Android API 37 xác nhận cài đè từ 0.7.4, chuyển **Hàng phím gọn** sang Laban Key và giữ khoảng cách đã lưu 12 dp. Đã chọn Gboard style và thử kéo lên 32 dp. Cụm phím nâng 84 px, quả cầu giữ nguyên vị trí. Gõ thử xác nhận Telex, Dấu cách, Xóa và Nhập. Chưa thử trên điện thoại thật.
- GitHub Release `v0.7.5` là bản Latest. Tag và metadata trong APK trỏ cùng commit `3be065a`. Link tải trong README trả HTTP 200. SHA-256 của APK và tệp checksum công khai khớp với bản cục bộ. [Bản phát hành 0.7.5](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.5).

## Kéo chỉnh vị trí bàn phím

- **Giao diện → Kích thước → Khoảng cách dưới bàn phím** dùng khung viền và tay nắm để kéo trực tiếp cụm phím. **Đặt lại** đưa bản xem trước về 0 dp, **Xong** lưu và **Hủy** bỏ thay đổi. Vẫn dùng mức đã lưu từ các bản trước.
- Khoảng đệm nằm giữa cụm phím và hàng nút đáy. Quả cầu đổi ngôn ngữ nằm sát vùng điều hướng cả khi xoay ngang và giữ nguyên vị trí khi tăng khoảng đệm. Khoảng đệm nhường chỗ cho phím và nút đáy nếu màn hình thấp.
- Máy ảo Android API 37 xác nhận kéo, đặt lại, hủy, lưu và mở lại. Ở mức 32 dp, khung phím trong xem trước và bàn phím khi gõ đều nâng 84 px, quả cầu giữ nguyên tọa độ. Một test gõ Telex bằng IME hệ thống đạt. Chưa thử khi xoay ngang trên máy ảo, trên điện thoại thật hoặc với điều hướng ba nút.
- Build debug đạt, 181 unit test đạt, 1 bỏ qua, lint 0 lỗi và 50 cảnh báo. JVM xác nhận cụm phím di chuyển khi xoay ngang, chạm quả cầu vẫn đổi ngôn ngữ và chạm khoảng đệm không phát phím. APK ở `outputs/TKeyboard-keyboard-position-debug.apk`.

## Thanh công cụ và phím phẩy của Gboard style

- Gboard style bỏ hàng công cụ phía trên. Các nút Dịch, Bảng nhớ tạm và Giọng nói theo tùy chọn nằm cùng vị trí với các bố cục khác. Dải gợi ý vẫn hiện khi được bật hoặc khi bộ gõ cần hiển thị ứng viên chuyển đổi.
- Phím phẩy kiêm emoji của Gboard style dùng mặt cười nét tròn, căn giữa phía trên dấu phẩy. Chạm gõ dấu phẩy, giữ mở bảng emoji.
- Build debug đạt, 181 unit test đạt, 1 bỏ qua, lint 0 lỗi và 50 cảnh báo. Máy ảo Android API 37 xác nhận bố cục dọc bỏ hàng công cụ, chạm phẩy gõ dấu phẩy, giữ mở bảng emoji và chạy đạt một test gõ Telex. Chưa thử trên điện thoại thật hoặc khi xoay ngang. APK ở `outputs/TKeyboard-gboard-comma-debug.apk`.

## Bố cục bàn phím và chữ nổi

- **Giao diện → Bố cục bàn phím** chọn **Laban Key**, **iOS** hoặc **Gboard style**. Dữ liệu cũ chuyển **Hàng phím gọn** sang Laban Key, còn mặc định là iOS. iOS giữ tùy chọn bo góc kiểu iOS 26 và Liquid Glass đã lưu.
- Gboard style có gợi ý số cho hàng QWERTY khi ẩn hàng số riêng, phím cách rộng, phẩy/chấm và phím Nhập màu nhấn. Giữ dấu phẩy để mở emoji khi bật phím emoji. Bảng màu sáng/tối và biểu tượng dùng thiết kế TKeyboard.
- Bản trước vẽ chữ nổi bên trong Canvas của bàn phím và chuyển xuống dưới khi thiếu chỗ phía trên. Chữ nổi nay dùng cửa sổ gắn với IME, đặt phía trên phím kể cả khi hàng đầu sát mép bàn phím. Cửa sổ không nhận chạm hay lấy tiêu điểm của ô nhập và tắt khi hủy chạm hoặc ẩn bàn phím. Bảng biến thể khi giữ phím tiếp tục dùng cách vẽ hiện có.
- `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest` và `lintDebug` đạt với JBR 21, đích Java 17. Có 180 unit test đạt, 1 bỏ qua, lint 0 lỗi và 50 cảnh báo. APK ở `outputs/TKeyboard-layouts-debug.apk`.
- Máy ảo Android API 37 xác nhận chọn ba bố cục, chỉ hiện tùy chọn iOS khi chọn iOS và giữ Gboard style khi mở lại Giao diện. Ảnh trước/trong/sau khi chạm xác nhận chữ nổi phía trên hàng chữ iOS và Gboard style, cùng hàng số Laban Key. Màn Gõ thử xác nhận giữ W gõ số 2 và chạm phẩy gõ dấu phẩy trong Gboard style. Một test gõ Telex bằng IME hệ thống đạt. Chưa kiểm tra điện thoại thật, xoay ngang trên thiết bị hoặc cài đè APK release.

## TKeyboard 0.7.4

- Bản release (versionCode 29) gồm tùy chọn khoảng cách dưới bàn phím và phím dấu phẩy kiêm emoji.
- `assembleRelease`, `testReleaseUnitTest` và `lintRelease` đạt với JBR 21, đích Java 17. Có 178 test đạt, 1 bỏ qua, lint 0 lỗi và 15 cảnh báo. APK dùng chứng thư release đã đăng ký và đạt kiểm tra zipalign 16 KiB.
- Trên máy ảo Android API 37, APK release cài đè từ 0.7.3 và giữ thiết lập Giao diện. Màn Gõ thử xác nhận gõ Telex, Dấu cách, Xóa, Nhập và mở Hàng phím gọn. Kéo, lưu và mở lại ở 32 dp nâng bàn phím 84 px. Kéo về 0 dp đưa bàn phím về vị trí ban đầu. Chưa thử trên điện thoại thật.
- GitHub Release `v0.7.4` trỏ tới commit build `b29cf9e` và được đặt là Latest. Link APK trong README trả HTTP 200. SHA-256 của APK trên GitHub và tệp checksum công khai khớp với bản cục bộ. [Bản phát hành 0.7.4](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.4).

## Khoảng cách dưới bàn phím

- **Giao diện → Kích thước → Khoảng cách dưới bàn phím** mở bản xem trước để kéo tay nắm hoặc dùng nút −/+. **Xác nhận** lưu mức 0–32 dp qua DataStore, **Hủy** bỏ bản chỉnh. Mặc định là 0 dp. IME đặt khoảng đệm phía trên vùng điều hướng của Android và giảm khoảng đệm khi thiếu chiều cao.
- Máy ảo Android API 37 xác nhận kéo lên/xuống, hủy, lưu qua mở lại và gõ Telex. Ở mức 32 dp, mép trên IME dời từ y=1571 lên y=1487 (84 px ở mật độ 420 dpi). Khôi phục mặc định đưa bàn phím về vị trí ban đầu. Chưa thử trên điện thoại thật, khi xoay ngang hoặc với thanh điều hướng ba nút.
- `assembleDebug`, `testDebugUnitTest` và `lintDebug` đạt với JBR 21, đích Java 17. Có 178 test đạt, 1 bỏ qua, lint 0 lỗi và 50 cảnh báo. APK debug ở `outputs/TKeyboard-bottom-spacing-debug.apk`.

## Phím dấu phẩy kiêm emoji

- Bật **Phím dấu phẩy** và **Phím biểu tượng cảm xúc** để dùng một phím ở hàng cuối của trang chữ, số và ký hiệu. Chạm gõ dấu phẩy, giữ mở bảng emoji. Phím có biểu tượng emoji nhỏ và thao tác **Mở emoji** cho TalkBack. Trong **Hàng phím gọn**, thao tác mở emoji chuyển từ Nhập sang dấu phẩy khi bật cả hai tùy chọn.
- `assembleDebug`, `testDebugUnitTest` và `lintDebug` đạt với JBR 21, đích Java 17. Có 177 test đạt, 1 bỏ qua, lint 0 lỗi và 50 cảnh báo. Ba test thiết bị đạt trên máy ảo Android API 37 với bản debug cài riêng, gồm chạm và giữ dấu phẩy trong bố cục thường và Hàng phím gọn, cùng kiểm tra gõ Telex. Chưa thử trên điện thoại thật. APK debug ở `outputs/TKeyboard-comma-emoji-debug.apk`.

## TKeyboard 0.7.3

- Tên ngôn ngữ căn giữa phím cách trên các bố cục có phím này. Telex và VNI dùng **Tiếng Việt**, tiếng Anh dùng **English**. Đổi ngôn ngữ bằng phím địa cầu cập nhật nhãn theo bố cục đang dùng. Chế độ tìm emoji vẫn hiện nhãn tìm kiếm.
- `assembleRelease`, `testReleaseUnitTest` và `lintRelease` đạt với JBR 21, đích Java 17. Có 175 test đạt, 1 bỏ qua, lint 0 lỗi và 15 cảnh báo. APK dùng chứng thư release hiện có và đạt kiểm tra zipalign 16 KiB.
- Máy ảo Android API 37 xác nhận cài đè từ 0.7.2, giữ thiết lập Giao diện, đổi nhãn Tiếng Việt → English → Tiếng Việt trong ô Địa chỉ web ở chế độ tối và gõ Telex, Dấu cách, Xóa, Nhập trong Gõ thử. Đã bật Hàng phím gọn để kiểm tra và khôi phục thiết lập sau khi thử. Chưa thử trên điện thoại thật.
- GitHub Release `v0.7.3` (versionCode 28) trỏ tới commit build `b678a0c` và được đặt là Latest. Link tải trong README trả HTTP 200. SHA-256 của APK trên GitHub và tệp checksum công khai khớp với bản cục bộ. [Bản phát hành 0.7.3](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.3).

## TKeyboard 0.7.2

- Tên TKeyboard dùng cho launcher, màn Cài đặt, trình chọn bàn phím và trình kiểm tra chính tả. Cài đặt dùng bảng màu vàng kem ở chế độ sáng và hổ phách ở chế độ tối. Mã ứng dụng vẫn là `dev.tungnt.keyboard`.
- Icon chữ T trên bàn phím được dựng lại dạng vector theo ảnh mẫu. APK có icon màu thích ứng từ Android 8.0, lớp đơn sắc cho trình khởi chạy hỗ trợ icon theo chủ đề từ Android 13 và PNG dự phòng ở 5 mật độ. Phiên bản Android tối thiểu là 8.0.
- `assembleRelease`, `testReleaseUnitTest` và `lintRelease` đạt với JBR 21, đích Java 17. Có 174 test đạt, 1 bỏ qua và 15 cảnh báo lint. APK dùng chứng thư release hiện có và đạt kiểm tra zipalign 16 KiB.
- Máy ảo Android API 37 xác nhận bản release cài đè từ 0.7.1, giữ các tùy chọn Giao diện và gõ Telex, Xóa, Nhập trong Gõ thử. Đã kiểm tra bố cục Hàng phím gọn và khôi phục tùy chọn sau khi thử. Bản debug xác nhận icon màu với mặt nạ tròn, icon theo chủ đề trên màn hình chính, tên trong trình chọn bàn phím và Cài đặt sáng/tối. Chưa thử trên điện thoại thật hoặc Android phiên bản cũ.
- GitHub Release `v0.7.2` (versionCode 27) trỏ tới commit build `0b7de03` và được đặt là Latest. Link tải ở README trả HTTP 200. SHA-256 của APK trên GitHub và tệp checksum công khai khớp bản cục bộ. [Bản phát hành 0.7.2](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.2).

## tungnt-keyboard 0.7.1

- Đưa Giao diện lên đầu nhóm Tùy chỉnh. Trang Giao diện chia thành Kiểu phím và bố cục, Khi gõ, Màu giao diện và Kích thước. **Chữ nổi khi gõ** dùng lại tùy chọn đã lưu của **Xem trước ký tự**.
- Khi thiếu khoảng trống phía trên, ô chữ nổi hiển thị phía dưới phím. Ô có viền dùng được với nền sáng, tối và nền kính, đồng thời được giữ trong vùng bàn phím.
- Build release, 174 unit test đạt (1 bỏ qua), lint 0 lỗi và 13 cảnh báo. Test hồi quy vẽ phím hàng đầu với iOS 26 và nền kính. Máy ảo Android API 37 xác nhận thứ tự cài đặt và lưu tùy chọn chữ nổi. Chưa thử trên điện thoại thật.
- GitHub Release `v0.7.1` (versionCode 26) trỏ tới commit build `94b13be`. APK dùng cùng chứng thư với 0.7.0, đạt kiểm tra zipalign 16 KiB. Đã cài đè từ 0.7.0 và giữ tùy chọn chữ nổi trên máy ảo. SHA-256 của APK và tệp checksum trên GitHub khớp tệp cục bộ. [Bản phát hành 0.7.1](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.1).

## Vị trí Hàng phím gọn trong Cài đặt

- Trong Giao diện, Hàng phím gọn nằm ngay dưới Nền kính mờ (Liquid Glass), cùng nhóm với Kiểu iOS 26. Ba tùy chọn lưu độc lập.
- Build release, 173 unit test đạt (1 bỏ qua), lint 0 lỗi và 13 cảnh báo. Máy ảo Android API 37 xác nhận đúng thứ tự và trạng thái ba công tắc sau khi mở lại Cài đặt. Chưa thử trên điện thoại thật.

## tungnt-keyboard 0.7.0

- Bản cá nhân đầu tiên mang tên `tungnt-keyboard`, applicationId `dev.tungnt.keyboard`, versionCode 25. Cài song song với Luma. Android quản lý riêng dữ liệu của từng app.
- APK dùng khóa tungnt-keyboard riêng. Kiểm tra chữ ký, SHA-256 chứng thư và zipalign 16 KiB đều đạt. Xem [quy trình build và phát hành](release-signing.md).
- GitHub Release `v0.7.0` trỏ tới commit build `6f81e0d`. Đã đối chiếu SHA-256 của cả APK và tệp checksum với asset trên GitHub. [Bản phát hành 0.7.0](https://github.com/thanhtungf21/android-keyboard/releases/tag/v0.7.0).
- `assembleRelease`, `testReleaseUnitTest` (173 đạt, 1 bỏ qua) và `lintRelease` (0 lỗi, 13 cảnh báo) đạt. Máy ảo Android API 37 cài song song với Luma, cài đè APK tungnt cùng khóa giữ thời điểm cài ban đầu, bật được IME và gõ Telex, Xóa, Nhập trong Gõ thử. Chưa thử bản này trên điện thoại thật.

## Lịch sử các bản Luma kế thừa

## Luma 0.6.3/code18 — tìm emoji tối ưu; đã cài Redmi
Ngày 2026-12-06. Chưa commit/push. APK outputs/LumaKeyboard-0.6.3-release.apk SHA 4A0C20E921739556DC234D9331FA65EE8A0A630E987B5B1098DA9F8A8D9F515C, khóa release, install -r Redmi (giữ dữ liệu). 0.6.2 (bảng nhớ tạm mới, rà Cài đặt, dấu câu thông minh) đã commit local dd9e583.

## Mới trong 0.6.3: tìm emoji
- Dữ liệu: emoji.tsv thêm tên + từ khóa CLDR 45 Anh/Việt và ~60 nhóm từ chat Việt/Anh có thứ hạng (scripts/prepare_emoji.py; nguồn CLDR ở work/cldr, ghi trong THIRD_PARTY_NOTICES). Asset 160→365 KB.
- EmojiRepository: chỉ mục từ đã bỏ dấu (khớp đúng > tiền tố > trong từ, mọi từ phải khớp), cụm từ, ưu tiên đúng dấu khi gõ có dấu, cộng điểm emoji gần đây và phổ biến; biến thể màu da chỉ hiện khi hỏi ("dark", "màu da").
- IosKeyboardView: ô tìm hiện chữ đã ghép Telex/VNI ("khocs"→"khóc"; từ không phải âm tiết Việt giữ phím gốc, "fire"), tìm cả phím thô; giữ truy vấn sau khi chọn để chèn liên tiếp; "Không có emoji phù hợp".
- Trước/sau (top 8, JVM): "tim" ⏲️ đầu → ❤️; "tym", "haha", "buồn", "cam on", "ca phe", "like" trống → đúng; "cuoi" ☺️ → 😂; "ngu" 👅 → 😴; "love" 🧤 → ❤️; "khocs" (qua bàn phím) trống → 😭. Tốc độ ~0.19 ms → 0.10–0.22 ms/phím (nhiễu đo), dựng chỉ mục 50–115 ms một lần trên luồng IO. Bảng đầy đủ: EmojiSearchBenchmarkTest → app/build/emoji-search-benchmark.txt.
- 165/165 unit (EmojiSearchTest 7 + KeyboardViewTest Telex), assembleRelease, lintRelease 0 lỗi (21 cảnh báo như cũ).
- Redmi native: khocs→khóc (😭 sau 🥲 vì 🥲 trong gần đây), tym→❤️, cam on→🙏, chèn 🙏🙏 giữ truy vấn, qzqx→báo không có. Ảnh outputs/emoji-search-0.6.3-*.png. Chưa thử VNI/sáng/ngang trên máy, chưa đo thời gian trên máy.

## Tiếp theo
1. Theme iOS 26: chụp native hàng emoji gần đây, clipboard/giọng nói/viết tay trên nền kính; OPPO nền đặc.
2. Chất lượng gợi ý/sửa từ như Laban; cân nhắc mở restoreForeign cho mọi ô.
3. Chưa native: trackpad trên app nhắn tin/web, smart touch, glide/undo với direct typing, OPPO (chưa cài 0.6.x).

## Lưu ý
- Redmi 7e34b69b. Helper work/qa-060.py (open/shot/nodes; `type` hỏng do dò Return xanh — dùng adb shell input tap theo tọa độ). work/qa-061-browser.py <package> <chuỗi...>. Build `.\gradlew.bat :app:testReleaseUnitTest :app:assembleRelease :app:lintRelease`, ký scripts/sign-personal-release.ps1. Khóa .signing không đưa Git.
- Lịch sử repo cũ daitn02/luma-keyboard: Release v0.6.4 phát hành ngày 2026-12-06. Các mục release lịch sử bên dưới thuộc repo cũ.

0.6.4/code19: trackpad phím cách kéo dọc lên/xuống dòng (ô nhiều dòng). 166/166 unit, lint 0 lỗi, SHA 4c21f643a03e3a49b2bb7d38111b95734271e7789ff90e393fd50ff3e7e9dd31, cài Redmi, native đạt. CHƯA commit/push; Release GitHub vẫn v0.6.3.
- 0.6.4 thêm: hàng quả cầu dưới 66→50dp (IME Redmi 1133→1079px, phím giữ nguyên); phím "," và "." bật mặc định (migration layoutVersion 2 bật một lần cho máy cũ, sau đó tôn trọng lựa chọn). 167/167 unit, lint 0 lỗi, SHA 45316d9a91e90b0a806a03825a4758e69814ea205a0e2e01f147f20afd10a9d3, đã cài Redmi. Trên Redmi user đang để Kiểu iOS 26 TẮT và chiều cao dọc 103% (không tự đổi). CHƯA commit/push.
- 0.6.4 cập nhật: chỉ phím "." (bỏ ","; layoutVersion 3 chuyển một lần). Tùy chọn mới "Nền kính mờ (Liquid Glass)" mặc định BẬT, độc lập với "Kiểu iOS 26" (bo góc/phím); trên Redmi đã bật lại Kiểu iOS 26 + kính. Redmi đang để Gboard làm bàn phím mặc định nên chưa chụp được bàn phím Luma. 167 unit, lint 0 lỗi, SHA d72a6b6116f8c52fc5b8ead4919ccc2153365c60d30cc8f253906cbc91a39850. đã commit.
- OPPO (PLG110, 3B167900J7500000): cài -r 0.6.1→0.6.4/code19, SHA APK trên máy khớp, firstInstallTime giữ nguyên, Luma là bàn phím mặc định. Chưa thử tay trên OPPO.
- Đã push main 49802af và tạo GitHub Release v0.6.4 (Latest, APK SHA d72a6b61…9850 khớp).

0.6.5/code20 (chưa commit): bỏ luôn phím "." (layoutVersion 4); bảng dịch ghi bản dịch thẳng vào ô app không gạch chân (replaceTranslation thay đúng đoạn đã ghi, app đổi chữ → hostCommitted; ô từ chối → quay về composing), ô nguồn bảng dịch cũng gõ không gạch chân. Native OPPO: gõ tiếp cập nhật tại chỗ, Xong + câu sau tự cách, xóa hết nguồn xóa bản dịch, đóng ‹ rồi gõ tiếp đúng. 167 unit, lint 0 lỗi, SHA 48ed4d259d3a036ab51a67e2d4d81ee47df50b1975bae0aede50379e73a3cb97, cài OPPO. Redmi chưa cài 0.6.5 (không kết nối). Lưu ý: 1 ảnh chụp thấy vùng phím trống thoáng qua khi gõ trong bảng dịch (chụp lại thì bình thường) — theo dõi xem có nháy thật không. Helper qa-050 nhận LUMA_SERIAL và LUMA_SPACE_Y (OPPO: 2000, bảng dịch 2022; nút ‹ bảng dịch y≈1232).
- Ẩn thanh nút hệ thống dưới bàn phím (⌄ ẩn bàn phím/đổi bàn phím) mà ColorOS vẽ khi điều hướng cử chỉ: Android 16+ gọi insetsController.hide(captionBar()) ở onStartInputView. Native OPPO (Android 16/API 36): nút ⌄ biến mất, bàn phím thấp hơn. Android <16 bỏ qua. OPPO đang bật "Hàng số" (lựa chọn user). Đã commit + GitHub Release v0.6.5.

0.6.6/code21 (đã commit + Release v0.6.6): Dịch/Clipboard/Viết tay/Mic chuyển xuống hàng dưới cùng cạnh quả cầu (kiểu iPhone: quả cầu trái, mic phải), bỏ hàng nút trên và nút lưới ⊞; thanh gợi ý chỉ còn gợi ý. Native OPPO: hàng dưới 🌐 · 文A · 📋 (mic không hiện vì OPPO đang tắt Nhập bằng giọng nói). 167 unit, lint 0 lỗi, SHA fc1ca42e0e68bf31d24439fc4c2bd4918a27f1e70228f830241c2f64fc53608c. Đã xóa APK v0.6.4 trên Releases (Latest v0.6.5). outputs/LumaKeyboard-0.6.5-release.apk đã tải lại từ GitHub sau khi bị ký đè do build lỗi.

0.6.7/code22 (đã commit + Release v0.6.7): sửa trackpad kéo mạnh làm mất con trỏ — kéo dọc không dùng phím mũi tên nữa (mũi tên ở dòng đầu/cuối làm Android chuyển focus ra ngoài ô), tính dòng trên snapshot theo xuống dòng cứng, giữ cột, dừng ở đầu/cuối; fallback mũi tên ngang dừng ở mép văn bản. 168 unit, lint 0 lỗi, SHA 2d17cd2f413d98b397f33002d4039a3a0a2fb85beb29a04e35904f25572c812b, đã cài OPPO nhưng CHƯA thử tay (máy đang khóa màn hình). Release GitHub v0.6.6 (Latest), v0.6.5 còn APK.
- 0.6.7 thêm (góp ý FB): Telex "ua"+w cuối từ → ưa (chuaw→chưa, luawr→lửa, vuawf→vừa; quaw→quă giữ nguyên), VNI chua7→chưa; hàng emoji gần đây trên thanh gợi ý thành tùy chọn "Emoji gần đây khi chưa có gợi ý" (Chỉnh sửa và đề xuất), mặc định TẮT. 169 unit, lint 0 lỗi, SHA 6223c7df6c7b63576a5730af8eecd2a717433fc003c329ec49fe68e9997a7b42, đã cài OPPO; native: Telex "Chưa lửa vừa" đúng, trackpad kéo mạnh không mất con trỏ. Đã commit.
- 0.6.7 thêm: bàn phím số/ký hiệu tự về chữ sau khi gõ ký tự rồi bấm phím cách (kiểu iPhone; phím cách khi chưa gõ gì thì ở lại). Native OPPO: "?" + cách → bàn phím chữ, Shift tự bật. 170 unit, lint 0 lỗi, SHA 8248b66a1448c8b87ed54b421f09bf680d543252cc01327ab74d36d833f82868. Đã commit.
- GitHub: Release Latest v0.6.7 (APK+sha256); đã gỡ APK của v0.6.6 và v0.6.5 (cùng v0.6.4, v0.6.3, v0.4.1 trước đó).

## Sửa bàn phím trống khi thoát Emoji hoặc Dịch

- Trên máy ảo Android API 37, trước sửa, vùng phím chữ vẫn trống sau 2 giây khi đóng bằng `ABC` hoặc `‹`. Nền và dải gợi ý vẫn hiện, chạm tọa độ phím vẫn nhập được chữ.
- `HardwareKeyCache` thay RenderNode khi nội dung đổi. HWUI giữ vòng đời node cũ nếu khung hình trước vẫn tham chiếu tới nó. Dải gợi ý và xử lý chạm có đường riêng nên vẫn hoạt động khi lớp phím chữ biến mất.
- Sau sửa, trên cùng máy ảo, cả hai luồng hiện phím ngay sau khi đóng, sau 2 giây và qua 3 vòng lặp liên tiếp. Gõ tiếp vào ô thử thành công. Ảnh trước/sau ở `outputs/qa-emulator-emoji-translation/`.
- `assembleDebug`, `testDebugUnitTest` (169 đạt, 1 bỏ qua), `lintDebug` (0 lỗi, 49 cảnh báo). APK debug đã cài trên máy ảo. Chưa kiểm thử trên OPPO/Redmi và chưa build release.

## Hàng phím gọn

- Tùy chọn **Giao diện → Hàng phím gọn** lưu qua DataStore, mặc định tắt và dùng được cùng các tùy chọn giao diện hiện có. Hàng cuối là `123/ABC · , · cách · . · Nhập`, phím cách chiếm 47,5% chiều ngang vùng phím. Shift hoặc đổi trang ký hiệu và Xóa ở hai mép hàng áp chót. Nếu bật phím emoji, giữ Nhập để mở emoji và giữ 123/ABC để mở Cài đặt.
- Áp dụng cho bàn phím chữ, số và ký hiệu của ô văn bản thường. Mật khẩu, email, URL, bàn phím số chuyên dụng và tìm emoji dùng bố cục riêng hiện có.
- `assembleDebug`, `testDebugUnitTest` (172 đạt, 1 bỏ qua) và `lintDebug` (0 lỗi, 49 cảnh báo) chạy ngoại tuyến với JBR 21, đích biên dịch Java 17. Máy ảo Android API 37 đã xác nhận tùy chọn được lưu khi mở lại, ba trang phím hiển thị đúng, chạm dấu câu nhập đúng, chạm Nhập xuống dòng và giữ Nhập mở emoji. Ảnh ở `outputs/qa-compact-rows/`. Chưa kiểm tra kiểu mới ở chế độ ngang trên máy ảo hoặc trên OPPO/Redmi. Chưa build release.

## Giá trị mặc định của bàn phím

- Thiết lập mới bật Telex và tiếng Anh. VNI, nhập bằng giọng nói, Dịch và dải gợi ý đều mặc định tắt. DataStore vẫn ưu tiên danh sách ngôn ngữ và các lựa chọn đã lưu. Dải chọn ký tự của Pinyin và Kana vẫn phục vụ việc nhập chữ.
- **Dịch → Hiện nút Dịch trên bàn phím** lưu riêng trạng thái hiển thị nút. Khi tắt, IME đóng bảng dịch đang mở. Máy ảo Android API 37 đã xác nhận trạng thái mặc định và việc lưu cả hai trạng thái khi mở lại Cài đặt.
- `assembleDebug`, `testDebugUnitTest` (173 đạt, 1 bỏ qua) và `lintDebug` (0 lỗi, 49 cảnh báo) đạt. Chưa thử trên điện thoại thật và chưa build release.

## Repo GitHub của workspace

- `origin` trỏ tới `https://github.com/thanhtungf21/android-keyboard.git` và `main` theo dõi `origin/main`. Bản 0.6.9 (code 24) giữ bản sửa bàn phím trống, tùy chọn Hàng phím gọn và các mặc định mới.
- Nhánh cục bộ `archive/other-repo-integration` lưu lần hợp nhất với repo khác trước khi địa chỉ được sửa. Nhánh `main` dùng lịch sử của repo đúng.
- Build lại bản Luma 0.6.9 từ commit `4b736bf`. `assembleRelease`, `testReleaseUnitTest` (173 đạt, 1 bỏ qua) và `lintRelease` (0 lỗi, 13 cảnh báo) đạt. APK chưa ký đạt kiểm tra manifest, DEX và zipalign 16 KiB. Chưa thử bản 0.6.9 trên điện thoại thật. Bản Luma 0.6.9 dừng ở APK chưa ký tại thời điểm chuyển sang tungnt-keyboard 0.7.0.
