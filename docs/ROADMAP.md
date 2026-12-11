# Lộ trình TKeyboard

`[ ]` chưa làm · `[~]` đang làm · `[x]` đã build và kiểm chứng theo phạm vi ghi trong STATUS.
Repo hiện hành là [thanhtungf21/android-keyboard](https://github.com/thanhtungf21/android-keyboard), nhánh `main`. Xem [trạng thái hiện tại](STATUS.md) và [quy trình build và phát hành](release-signing.md).

## Phát triển tiếp từ Luma

- [~] Gboard style: khe ngang giữa phím bằng Gboard (khoảng 5,3 dp). Build, unit test, lint và đo ảnh trên máy ảo API 35 đạt. Chưa xem trên điện thoại thật.

- [~] Gboard style: khe giữa hai hàng thuộc phím hàng trên như Gboard. Build, unit test, lint và quét chạm trên máy ảo API 35 đạt. Chưa thử trên điện thoại.
- [~] Gboard style theo ảnh tham chiếu: khe phím, hàng dưới, icon quả địa cầu nhỏ lại, thêm nút Ẩn bàn phím. Build, test, lint đạt; chưa so trên máy.
- [ ] Xem lại Chạm phím thông minh ở chữ đầu từ (đổi phím ngay theo tần suất chữ, Gboard thì không). Chờ tungnt quyết.

- [x] Phát hành TKeyboard 0.8.6 (khe phím Gboard, rung và âm theo VietTelex, sửa crash khởi động). Release build, 236 unit test, lint và ký đạt; cài thử trên máy ảo. Chưa thử trên điện thoại.

- [x] Phát hành TKeyboard 0.8.4 (vùng chạm phím như Gboard). Release build, 215 unit test, lint và ký đạt. Chưa thử trên máy.

- [x] Phát hành TKeyboard 0.8.3 (bảng giữ phím nổi, ẩn ký hiệu nhỏ, tách/gộp emoji, phím `/` cho ô web). Release build, 213 unit test, lint và ký đạt. Chưa thử trên máy.

- [~] Công tắc **Gộp emoji vào phím dấu phẩy** (tách thành phím emoji riêng khi tắt); ô địa chỉ web có phím `/`, ô email có `@`, giữ `.` để chọn tên miền. Build, 213 unit test và lint đạt. Chưa thử trên máy.

- [~] Bảng ký tự khi giữ phím ở hàng đầu nổi hẳn lên trên bàn phím (cửa sổ popup riêng như ô chữ nổi), thêm công tắc **Hiện ký hiệu nhỏ trên phím** (ẩn/hiện ký hiệu góc phím trên mọi hàng). `assembleDebug`, `testDebugUnitTest` (211 đạt, 1 bỏ qua) và `lintDebug` (0 lỗi) đạt. Chưa thử trên máy ảo hay điện thoại vì máy không có thiết bị.

- [x] Tích hợp bộ âm đã duyệt **default TKeyboard sound** cho phím thường, Dấu cách và Xóa. Build, unit test, lint và Gõ thử trên máy ảo Android API 37 đạt. Chưa nghe thử trên điện thoại thật.

- [x] Thêm Lịch sử cập nhật và thẻ Có gì mới trong Cài đặt sau khi cài đè. Build debug, lint, 5 unit test của tính năng và luồng cài đè trên máy ảo Android API 37 đạt. Bộ test Robolectric đầy đủ còn vướng quyền đọc cache.

- [x] Phát hành TKeyboard 0.7.7 với hai kiểu âm phản hồi. Đã kiểm tra cài đè 0.7.6 trên máy ảo, SHA-256 trên GitHub và link tải trong README. Chưa nghe thử trên điện thoại thật.

- [x] Thêm hai kiểu âm phản hồi cho phím thường và phím Xóa, có nghe thử và lưu lựa chọn. Build, unit test, lint và kiểm tra trên máy ảo Android API 37 đạt. Chưa nghe thử trên điện thoại thật.

- [x] Phát hành TKeyboard 0.7.5 với vị trí bàn phím kéo trực tiếp, quả cầu neo ở đáy, ba lựa chọn bố cục và chữ nổi phía trên phím. Đã kiểm tra cài đè trên máy ảo, SHA-256 trên GitHub và link tải trong README.

- [x] Bỏ thanh công cụ phía trên của Gboard style và vẽ mặt cười nhỏ, căn giữa phía trên dấu phẩy. Build debug, unit test, lint và kiểm tra chạm/giữ trên máy ảo Android API 37 đạt.

- [x] Thêm bộ chọn bố cục Laban Key, iOS và Gboard style, chuyển tùy chọn Hàng phím gọn đã lưu sang Laban Key. Build debug, unit test, lint và thử chọn bố cục trên máy ảo Android API 37 đạt.

- [x] Đưa ô chữ nổi khi gõ lên phía trên phím, kể cả hàng đầu khi ẩn thanh gợi ý. Máy ảo Android API 37 xác nhận ở cả ba bố cục. Chưa thử máy thật.

- [x] Phát hành TKeyboard 0.7.3 với tên ngôn ngữ căn giữa phím cách. Đã xác nhận cài đè trên máy ảo, kiểm tra SHA-256 trên GitHub và link tải APK trong README.

- [x] Phát hành TKeyboard 0.7.2 có tên và biểu tượng mới. Đã xác nhận cài đè trên máy ảo, kiểm tra SHA-256 trên GitHub và link tải APK trong README.

- [x] Đổi tên hiển thị thành TKeyboard, dựng biểu tượng chữ T và bàn phím màu vàng kem theo ảnh mẫu, đồng bộ màu màn Cài đặt. Build và kiểm thử trên máy ảo API 37 đạt. Phạm vi kiểm tra các biến thể icon ghi trong STATUS.

- [x] Build và ký tungnt-keyboard 0.7.0 với mã ứng dụng và khóa release riêng. Máy ảo đã xác nhận cài song song, cài đè tungnt và gõ Telex/Xóa/Nhập. Xem quy trình build/phát hành cho tungnt trong `release-signing.md`.
- **Sửa lỗi** gặp khi gõ hằng ngày. Ghi cách tái hiện và kiểm tra lại trên thiết bị hoặc cấu hình gặp lỗi.
- **Phát triển tính năng mới** theo nhu cầu sử dụng của tungnt, ưu tiên các thao tác gõ và chỉnh sửa thường dùng.
- **Tùy biến cho tungnt** theo phản hồi thực tế về bố cục, cử chỉ và thiết lập mặc định. Tôn trọng các lựa chọn đã lưu khi cập nhật.

Các mục bên dưới ghi lại phần đã làm và các đầu việc còn mở từ nền tảng Luma. Kết quả kiểm thử được ghi theo từng bản và thiết bị.

Đã chạy chạm thật trên Redmi, theme live và xoay dọc/ngang trong fixture; lượt0.2 bổ sung các nhóm chức năng từ8ảnh Gboard. Ma trận ứng dụng, micro câu nói thật, quyền screenshot, hiệu năng, một tay trên máy và accessibility vẫn cần nghiệm thu riêng.

## Giai đoạn 0 — Nền tảng
- [x] Kiến trúc, dự án Kotlin/Gradle, bộ test tự động và build APK.
- [x] IME đăng ký hệ thống, onboarding kích hoạt, trường thử nghiệm và vòng đời InputConnection (đã bật/chọn bằng ADB và chạy editor thật; chưa nghiệm thu mọi app).
- [x] Kiểm thử chạm thật trên Redmi; chỉnh tỷ lệ chữ/phím, bóng, Shift và bỏ header/bánh răng theo phản hồi giao diện chưa giống iPhone (2026-12-05).

## Giai đoạn 1 — Gõ và giao diện
- [x] Gộp phím dấu phẩy và emoji khi bật cả hai tùy chọn. Chạm để gõ dấu phẩy, giữ để mở bảng emoji. Build debug, unit test, lint và kiểm thử bố cục thường/Hàng phím gọn trên máy ảo Android API 37 đạt.
- [x] Hiện tên ngôn ngữ đang dùng ở giữa phím cách theo ảnh mẫu, bao gồm Tiếng Việt cho Telex/VNI và English cho tiếng Anh. Build và kiểm tra chuyển ngôn ngữ trong ô Địa chỉ web trên máy ảo API 37 đạt.
- [x] Theo phản hồi mới: Enter thường cũng nền xanh, icon/chữ trắng trong cả theme; giữ hành vi Return/Search/Send/Done theo ô nhập. Bản0.2.1 build/68tests/lint đạt; Redmi6/6 checks Enter/Search xanh sáng-tối và Enter xuống dòng đúng. Cài đè thành công.
- [~] Ngôn ngữ tích hợp và phương thức nhập: catalog bật/tắt, Nga/Cyrillic và Latin, Nhật/Kana, Trung/Pinyin decoder thật, viết tay Hanzi bằng model cục bộ; không báo parity Gboard nếu chưa đủ corpus/engine.
- [x] Xoay ngang: chiều cao gọn, không fullscreen editor, Redmi dọc→ngang→dọc giữ text, cả hai theme live và vùng viết tay ngang; căn giữa một tay đã kiểm tra bounds cục bộ. Phạm vi native fixture, chưa mọi app/tablet.
- [~] Bám ảnh iPhone do người dùng gửi: đã nền sáng/Inter/tỷ lệ375pt/Shift-Delete spacers/Return icon/function sáng, chụp trực tiếp Redmi; còn thanh gợi ý/mic và feedback visual trước khi kết luận giống.
- [~] Custom View QWERTY/số/ký hiệu, sáng/tối, shift/caps lock, hit testing và popup (Caps/popup đã test Redmi; theme/một tay còn cần mở rộng).
- [x] Engine Telex/VNI: dấu thanh, nguyên âm, hoàn tác, xóa, kiểm thử tổ hợp và dữ liệu sai (JVM; mở rộng corpus còn ở nghiệm thu thiết bị).
- [x] Sửa dấu ngay trong từ Telex/VNI: đổi cả cụm ươ ↔ uô, thống nhất thao tác lặp w/7 sau vần và thêm tùy chọn khôi phục phím khi chốt âm tiết sai. Build, JVM và lint đạt. Máy ảo Android API 37 kiểm tra Telex trong hai chế độ viết của IME và chạy lại bốn ca gõ nhanh. Chưa thử máy thật. [Chi tiết](STATUS.md#sửa-dấu-tiếng-việt-trong-từ-đang-gõ)
- [~] Nhập liệu an toàn: selection/composition, mật khẩu, email/URL, số/điện thoại, enter/search (password/PIN/email/URL/decimal/multiline đã test Redmi; còn selection/search/phone).
- [~] Giữ Space di chuyển con trỏ, giữ Delete lặp, double-space period, viết hoa, âm/rung (gesture/delete/caps đã test Redmi; cảm giác rung/âm chưa nghiệm thu).
- [x] Compose settings + DataStore: chiều cao, cỡ phím, theme, ngôn ngữ, feedback, một tay; navigation/grouped lists/công tắc phong cách iPhone. Build/render và điều hướng thật trên Redmi; lưu scroll riêng từng trang. Độ giống/cảm giác còn cần người dùng đánh giá.
- [x] Emoji Unicode theo nhóm, gần đây và tìm kiếm cục bộ:0.4thanh10nhóm/cuộn ngang; OPPO13checks nhóm/recents/tìmAnh và6checks tìmViệt/ABC ởsáng-tối,99unit/build/lint đạt. Skin-tone picker riêng còn trong backlog.

## Giai đoạn 2 — Hỗ trợ nhập liệu
- [x] Theo ảnh Gboard — tùy chọn phím/giao diện/thao tác đã nối vào renderer/InputSession/DataStore: hàng số thường/mật khẩu, emoji/globe/comma/period, font/cỡ chữ/emoji, long-press/flick/độ nhạy/thời gian, âm lượng, punctuation-space/apostrophe-return, khóa hoa/delete-word. Build/lint và54 tests đạt; Redmi hàng số/flick/comma-space3/3. Chưa nghiệm thu cảm giác mọi cấu hình trên máy.
- [x] Theo ảnh Gboard — từ điển cá nhân/shortcut CRUD, suggestions/correction/undo/spelling dùng lexicon thật; provider Android Luma và grammar quy tắc cơ bản Việt/Anh. Build/lint +corpus Helo→Hello đạt; Redmi correction/undo/shortcut4/4 và Android spellchecker binder spelling/grammar flags đạt. Chưa ngang chất lượng Gboard.
- [x] Theo ảnh Gboard — clipboard text/image, gợi ý/entity, pin/xóa/TTL1giờ; mặc định tắt, bỏ sensitive/password/incognito, screenshot theo quyền ảnh. Build/lint +66 tests; Redmi dải gợi ý/panel dán text và PNG content URI đọc thật đạt. Chưa thử ảnh sang mọi app hoặc quyền screenshot.
- [~] Theo ảnh Gboard — giọng nói đã tích hợp Vosk offline, permission theo thao tác người dùng, start/stop/cancel và generationguard; Việt VietASR int8 (~56MB nén) kèm app,12pack tải explicit. Build/lint/68tests và nativeARM64Model+PCMdecoder đạt. Redmi ON_DEVICE=false/thiếu TTS Việt offline; người dùng đã thử giọng thật và xác nhận hài lòng ngày2026-12-05; chưa benchmark mọi phươngngữ/nhiễu/Bluetooth.
- [~] Hoàn tất kiểm tra media: PNG đã dán qua InputConnection image/png thật; quyền ảnh full/selected Android14+ có code/UI, chưa nghiệm thu permission/screenshotflow trên ảnh máy cá nhân. Kết quả đã đóng gói.
- [ ] Menu giữ globe/emoji kiểu ảnh: Settings/Emoji/ngôn ngữ và nút một tay trái/giữa/phải, chọn là có tác dụng và menu đóng.
- [~] Text Replacement: dictionarymanualCRUD/shortcut đã triển khai; Việt/Anh thay tại Space và undo, không password/email/URL; Redmi btw→LumaPhrase đạt. Còn thống nhất undo/boundary cho nhánh CJK.
- [x] Enable Caps Lock: công tắc đã nối service, tắt chặn double-tap và bỏ khóa đang bật, giữ Shift một lần; build/tests prefs+caps/session, caps mặc định chạm thật đạt. Chưa nghiệm thu mọi tổ hợp cấu hình trên máy.
- [ ] Smart Punctuation: dấu ngoặc kép/gạch theo ngữ cảnh, undo và loại trừ URL/email/code, có kiểm thử.
- [ ] Show Math Results: parser offline có giới hạn, candidate kết quả chèn được; không eval mã.
- [ ] Gợi ý/sửa lỗi/dự đoán offline với từ điển có nguồn và benchmark chất lượng.
- [~] Thanh ba gợi ý/công tắc đề xuất-tự sửa-chính tả độc lập đã có candidate thật/commit/undo; corpus Helo và Redmi đạt. Còn benchmark chất lượng và prediction câu.
- [~] Glide Typing: đã DTW+frequency, wordfreq8 corpus, worker và candidate; Redmi vuốt Hello/Chào đạt. Cần benchmark độ chính xác Việt/Anh và hiệu năng trước nghiệm thu.
- [x] Delete Slide-to-Type by Word: xóa nguyên từ vừa vuốt chưa chấp nhận hoặc xóa codepoint theo công tắc; sau Space trở về xóa grapheme. JVM/RedmiHello→Delete đạt, công tắc đã lưu/nối InputSession.
- [x] Phân tích giọng nói offline Android/HyperOS/quyền riêng tư: ON_DEVICE=false nên chọn Vosk/local, mô hình/licence/SHA rõ, mic explicit và không cloud fallback; native model chạy thật. Nghiệm thu câu nói theo mục voice riêng.
- [ ] Sticker cá nhân offline khi editor hỗ trợ commitContent; không tải GIF/sticker mạng trong bản đầu.

## Giai đoạn 3 — Nghiệm thu
- [x] Sửa gõ có dấu trong Tin nhắn mặc định OPPO: đã xác nhận0xac041/0x44000004 và baseline tieengs literal; sửa policy short-message compose,106tests/build/lint đạt, cài0.4.3OPPO. User yêu cầu để họ thử sau, không chạm draft đang có nội dung. Tiếp tục cùng đợt rà soát bảng chuyển dạng Telex/VNI (lấmw→lắm, dấu mũ/râu/trăng, d/đ, thứ tự linh hoạt), giữ rào cản nhạy cảm; 109tests release/build/lint đạt (0lỗi13cảnh báo), bảng chuyển shape/6tone/case/restore/undo đã kiểm tra; native SMS sau sửa còn chờ user, không đánh dấu đã chạy máy thật.
- [x] Sửa Telex theo phản hồi: yeue và yeeu cùng ra yêu; kéo dài i trong lộiiiii không làm chạy dấu sang cuối. Hỗ trợ các cặp nguyên âm có dấu mũ hợp lệ, giữ escape/backspace/VNI/re-edit, build/test/lint release đạt103/103 và0lỗi13cảnh báo; Redmi13/13 gõ thật đạt, đã cài0.4.2release ký cùng khóa và xác minh SHA/bảo toàn dữ liệu. Không tự publish lượt này.
- [x] Theo yêu cầu mới: nâng Redmi Turbo4Pro vừa kết nối từ0.2.1debug lên0.4.1release bằng migration+r, không uninstall; version/non-debug/SHA APK/firstInstallTime giữ nguyên đã xác minh, mở Settings và chọn Luma mặc định. Chỉ nghiệm thu cài/nâng cấp/khởi động/chọn IME, chưa benchmark gõ/voice mới.
- [x] Tối ưu0.3.1: WordSuggestions có index/cancel/constant-memory edit1, batch editor, cache render/candidate-only updates, giữ pointer qua đổi pager và reuseDTW buffers.81tests/lint/unsigned release build đạt; OPPO3×120phím trước/sau đúng, layout rebuild120→0, median keyp95=11.40→10.53ms, IME missed deadlines22.98%→16.91% trong controlleddebugreplay. Còn jank/không coi mượt iPhone; giữ voice người dùng xác nhận đã hài lòng.
- [x] Theo giải thích mới của người dùng: giải mã điểm chạm theo vị trí + xác suất ký tự kế tiếp, độc lập dải gợi ý; chỉ điều chỉnh sát ranh giới, giữ tâm phím và phím chức năng, Telex/VNI đúng và bỏ qua trường nhạy cảm. 87tests/build/lint và OPPO7/7: sửa biên e/r, g/h sauT, Telexs/d; tắtgợiý vẫnhoạtđộng, off/center/email literal. Mô phỏngclosedloop15360touch giảm lỗi trên cụmđãchọn nhưngcóđổi nhầm; không gọi ngang iOS/humanaccuracy.
- [x] Theo ví dụ mới: sau gõ viề+dấu cách, xóa dấu cách rồi s phải thành viế; mở lại vùng soạn thảo từ Việt an toàn sau xóa/đặt con trỏ, Telex/VNI/Unicode, không nhân đôi hoặc xóa nhầm; 96tests/lint/debug+unsignedrelease build đạt, OPPO11/11 gồm đúngviềSpaceDelete+s→viế vàVNI, lặpDelete vẫn xóagrapheme, giữprefix/suffix, email/URLliteral.
- [x] Tối ưu lượt vẽ cuối: cache lớp phím tĩnh bằng RenderNode API29+, chỉ vẽ lại phím đang nhấn/dải gợi ý; fallback API26/software, giữ nguyên màu/kích thước/touch. Đã build/lint/97tests, OPPO8/8 glyph/pressed checks và3×120phím đúng; IMEdeadline22.98%→9.80%, drawp95median3.98→1.34ms (lượt cuối deadline16.38%; lượt trước9.80%); QA toàn luồng có kết quả riêng.
- [x] Theo yêu cầu mới: khi xoay ngang dùng hết chiều rộng qua vùng camera; cửa sổ IME cho phép display cutout, bỏ padding cutout ngang nhưng giữ caption/navigation, mở rộng hàng phím trên điện thoại và kiểm tra hai hướng xoay trên OPPO.
- [x] Kiểm thử OPPO FindX9Pro/Dimensity9500: cài đè0.3.0,38/38 checks/quan sát fixture thật (Telex/VNI/emoji/correction/clipboard/PNG/Pinyin/Kana/Nga/glide/theme/ngang/nativeASR). Password là OEMsecurekeyboard takeover, không test Luma password; mic câu thật và ma trận app tách ở mục còn mở. Báo cáo docs/qa/STATUS-0.3.0.md.
- [x] OPPO ColorOS16: ImeInsetFrame dành chỗ cho captionBar/navigation/cutout cho mọi panel, hết đè globe/mic. Build/70tests/lint đạt; ảnh OPPO và chạm globe→VNI/mic→panel đúng, hệ thống còn nút ẩn/đổi IME riêng. QA tổng tiếp tục mục OPPO.
- [x] Theo yêu cầu mới: tìm emoji/icon thuận tiện — ô tìm48dp ở đầu bảng, kính lúp/nút X, ABC, xếp hạng kết quả ngắn sát từ khóa; không gửi query vào editor. Build/lint71tests đạt; OPPO4/4 keywordheart/cuoi, querykhônglọt và chènemoji đúng. Còn polish chung theo mục chất lượng.
- [~] Chất lượng theo phản hồi voice/lag/UI:0.3 VietASR/Sherpa+VAD Việt, IO/prewarm/cancel guards, cache palette và lazy glide, màn voice/emoji mới;76tests/lint0lỗi, OPPO11voiceUI+4emoji và PCM3WAV đạt. Flick-down tranh glide đã sửa/chạy thật. Profile cuối446frames,p95=15ms,jank14.57% (lượt trước7.94%); còn jank, micro câu thật và đánh giá ngoại hình nên chưa nghiệm thu mượt/đúng như iPhone. ForceDark=false ở rootIME/AppThemeAPI29+: OPPO xác minh8/8 pixelchecks Shift/Return đều hiện sáng-tối ở fixture và trangGõthử, ảnh thực tế đã xem.
- [~] Nghiệm thu nhóm Gboard mới: correction/undo/shortcut/provider, clipboard text/PNG và native voice engine đã đạt;39checks vật lý/quan sát trong lượt0.2. Còn micro câu nói thật/quyền screenshot, corpus chất lượng và nhiều app.
- [ ] Ưu tiên profile frame timing trên Redmi: baseline debug/fixture 546 frames, janky 145 (26.56%), p95 20ms. Tách chi phí editor/IME/refresh rate trước tối ưu; chưa đạt tiêu chí mượt như iPhone.
- [ ] Kiểm thử IME chạy thật trên emulator: ô nhập, chuyển app, xoay, con trỏ, emoji, mật khẩu.
- [ ] Kiểm thử Redmi Turbo 4 Pro/HyperOS: độ trễ, rung, gesture insets, pin, gõ liên tục.
- [ ] Kiểm thử Samsung/Pixel/Xiaomi nhiều API, WebView, messaging và trình soạn thảo.
- [ ] TalkBack virtual keys, font lớn, landscape, một tay và reduced motion.
- [ ] Đo cold start/frame time/CPU/memory và regression, so sánh iPhone với người dùng.
- [ ] Hoàn thiện layout date/time riêng, skin-tone picker emoji và autofill inline; hiện chưa có.

## Giai đoạn 4 — Phát hành nếu cần
- [x] Theo yêu cầu chia sẻ bản build: đăng GitHub Release v0.4.1 với APK release đã ký và SHA256, hướng dẫn cài, xác minh asset công khai; không đưa khóa/sourcezip chứa ghi chép riêng lên. Đã publish https://github.com/daitn02/luma-keyboard/releases/tag/v0.4.1 (latest),2assets APK/SHA256 khớp digest máy chủ, tải anonymous HTTP200 và tag đúng commit.
- [x] Lịch sử repo cũ: đã đưa full source lên GitHub công khai sau khi rà soát secrets, quyền riêng tư và giấy phép. Giữ đủ app, native, assets và tests để build. Repo cũ https://github.com/daitn02/luma-keyboard, nhánh main, 209 tệp. Đã xác minh cây Git qua API công khai, clean build, 99 bài kiểm thử và lint.
- [x] Người dùng yêu cầu bản release dùng hằng ngày:0.4.1 không debug/test fixture, khóa ký riêng, nâng cấp không gỡ dữ liệu; kiểm tra release trên OPPO và giao APK đã ký. QA phát hiện ô Gõ thử bị che ở landscape, thêm bring-into-view theo caret và nhãn phiên bản đúng build trước khi chốt.99release tests/lint0lỗi13cảnh báo, OPPO10/10 gõ/UI và3/3 voice quan sát/check đạt, APK ký mới/cài khớp SHA và firstInstallTime không đổi. Chưa tuyên bố đủ tính năng Gboard hoặc đã nghiệm thu mọi máy; không publish cửa hàng.
- [ ] Rà soát chính sách Play hiện hành, ký release bằng khóa của người dùng và privacy disclosure.
- [ ] Release AAB, listing và ảnh chụp thiết bị; chỉ publish khi người dùng yêu cầu.

## Assets
| Tài sản | Nguồn | Trạng thái |
|---|---|---|
| Phím và icon | Canvas/vector tự triển khai | Đang làm |
| Emoji | Unicode, font Android của thiết bị | Đang làm |
| Font | Inter 400 (SIL-OFL), đóng gói; không dùng SF của Apple | Đã tích hợp |
| Từ điển thương mại | Cần chọn nguồn/licence và đo chất lượng | Chưa có |

## Ngoài bản đầu theo master prompt
- GIF/sticker trực tuyến: KHÔNG làm — user quyết định 2026-12-06 "không cần gif nữa" (đã tra: Tenor API đóng 30/6/2026; thay thế là KLIPY/GIPHY, cần API key riêng).

- [x] Theo yêu cầu mới: thanh nhóm emoji bấm trực tiếp (biểu cảm, cử chỉ/người, động vật, đồ ăn…), nhóm đang chọn rõ, cuộn ngang nhóm còn lại; tìm kiếm/ABC/Delete vẫn thuận tiện;99tests/build/lint đạt, OPPO13/13 nhóm+6/6 tìm Việt/ABC sáng-tối đạt.

- [ ] Theo ảnh thanh công cụ: gom cài đặt/clipboard/micro thành menu công cụ thuận tiện; menu ô vuông/sticker/GIF hiện chưa có. Người dùng mới hỏi tình trạng, chưa triển khai dịch vụ GIF mạng.

## Gợi ý và học thói quen cục bộ — user yêu cầu sau sửa bộ gõ
113tests/build/lint release đạt; model/store/epoch/optout/clear/normalization/ranking/case/language/privacy đã chạy JVM/Robolectric. Native và hiệu năng sẽ kiểm chứng trên gói tích hợp; chưa tuyên bố chất lượng Gboard.
- [x] Lát chạy đầu: model từ/từ-kề có giới hạn, opt-in và xóa dữ liệu; học từ đã chốt an toàn, xếp hạng gợi ý theo tần suất/ngữ cảnh, không học password/incognito/NO_SUGGESTIONS/email/URL/paste/voice, không lưu câu thô hoặc gửi mạng. Kiểm tra học→gợi ý→xóa và lưu qua khởi động.
- [x] Nâng chất lượng gợi ý Việt/Anh: không phân biệt hoa thường khi khử trùng, ưu tiên chữ/từ đang gõ và dấu tiếng Việt, tách completion/correction/next-word; test corpus và tránh tự sửa quá tay.
- [~] Tích hợp tối ưu/QA: worker+snapshot/generation, reset ngữ cảnh khi đổi field/con trỏ/ngôn ngữ/undo, ranking bounded không quét history trên UI, DataStore writer coalesce; native Redmi dữ liệu lumina tổng hợp đã học→lưu qua mở lại→gợi ý→clear0từ, restoredOFF; batch IO250ms/32events và boundedchannel128, flow decode Default, epoch stale tests đạt. Chưa baseline/profile jank với model lớn, chưa corpus quality/human accuracy.

## Tùy chỉnh kích thước — user yêu cầu làm kỹ sau bộ gõ/gợi ý
116tests/build/lint release đạt. Mới kiểm tra tự động dọc/ngang min/max/một tay/giới hạn parent/persistence, native còn ở gói tích hợp.
- [x] Tách chiều cao dọc/ngang, kích thước/độ thoáng mặt phím và cỡ chữ; UI live preview/reset, lưu DataStore và áp dụng ngay không đổi nhầm hitbox/phím đặc biệt.
- [x] Khoảng cách dưới bàn phím 0–32 dp. Kéo trong bản xem trước, xác nhận để lưu hoặc hủy. IME chừa vùng nút hệ thống và giảm khoảng đệm khi thiếu chỗ. Build, kiểm thử JVM và máy ảo API 37 đạt. Kiểm thử điện thoại thật và xoay ngang thuộc mục bên dưới.
- [x] Chỉnh vị trí bằng cách kéo trực tiếp khung phím trong bản xem trước. Hàng nút dưới, gồm quả cầu đổi ngôn ngữ, neo cạnh vùng điều hướng. Build debug, kiểm thử JVM và máy ảo dọc API 37 đạt. Xoay ngang đã kiểm tra bố cục bằng JVM.
- [~] Kiểm tra min/max trên điện thoại nhỏ/lớn, dọc/ngang/một tay, fontScale lớn và insets/camera/caption: không chồng phím, không che editor, không mất globe/mic/ABC/Return. Nativegraphics unit min/max/dọc-ngang/một tay/parentheight/persistence đạt, Redmi nút tăng→103%/105%/105%/7 rồi giảm về100/100/100/6 và preview đã kiểm. Còn nhiều kích thước/máy và fontScale thực.

## Dịch ngay trên bàn phím — user yêu cầu làm lần lượt
User đã chê bố cục0.5.0 cồng kềnh:0.5.1 thay thành toolbar40dp+source44dp; chỉ thêmpreview28dp khi cókếtquả, gomChèn/Tải/Hủy trênthanh, bỏstriptrống/footercompact. Đã có ảnh nativefinal dọc/ngang/sáng/tối và cài-r cùng khóa release, APK máy khớp SHA.
- [x] Engine dịch trên máy có model tải theo lựa chọn rõ ràng, chọn nguồn/đích và đảo chiều, trạng thái tải/lỗi/hủy, không upload câu/nét viết/audio và không lưu lịch sử dịch; đối chiếu ML Kit Translation/terms hiện hành trước triển khai.
- [x] Panel dịch với ô nguồn riêng, xem bản dịch/chèn/ABC, dùng bộ gõ Luma và không nhập query nguồn vào editor ngoài; giữ focus/generation khi đổi app/field/ngôn ngữ, bỏ qua trường nhạy cảm, dọc/ngang/theme/insets tốt. Việt↔Anh model download explicit/swap/Insert/offline đã chạy Redmi0.5.0;0.5.1 compact2hàng+preview28dp/clear/Chèn/native nguồn không vào host, dọc-ngang/sáng-tối đã kiểm.120tests/build/lint0lỗi17cảnhbáo đạt. Không lưu draft khi app tạo ô nhập mới lúc xoay; các cặp ngoàiVI/EN chưa nghiệm thu máy.

- [x] Theo yêu cầu mới: nhãn phím cách theo ngôn ngữ (Việt/Anh/Trung/Nhật/Nga và toàn catalog), giữ tìm emoji riêng, 120tests/build/lint và native Việt/Anh trong bảng dịch đã đạt; mapping toàncatalog được unit kiểm tra. Không đổi Enter/space behavior.

## Dịch xịn như Gboard (0.6) — user chê dịch offline "cùi bắp"
User chọn: chất lượng kém, phải bấm Chèn, ô chật, chọn ngôn ngữ bất tiện; hướng online khi có mạng (Cloud Translation API key của user), offline ML Kit khi mất mạng/tắt.
- [~] Engine lai: Cloud Translation v2 bằng API key user nhập (công tắc, mặc định tắt) + fallback ML Kit; tách câu/giữ xuống dòng cho offline; trạng thái nguồn dịch rõ ràng. Code+unit (fake cloud: ưu tiên online, lỗi 403→offline, mất mạng→offline) đạt; offline native Redmi đạt. CHƯA chạy online thật: chờ user nhập API key.
- [x] Ghi bản dịch trực tiếp vào ô của app dạng composing khi gõ (như Gboard), Return/Xong chốt và xóa nguồn; đổi app/field/đóng panel chốt hoặc bỏ an toàn. Native Redmi 0.6.0: Tôi yêu em→I love you live, Xong chốt, câu sau tự thêm dấu cách, đóng ‹ giữ bản dịch; unit field cũ không nhận text.
- [x] Ô nguồn nhiều dòng (tối đa 3), bỏ preview cắt chữ; bộ chọn ngôn ngữ có Gần đây, Tự nhận diện (online), dấu gói đã tải; nhớ cặp ngôn ngữ. Native: picker có nhãn "ngoại tuyến", đảo Anh→Việt và nhớ cặp sau mở lại. Tự nhận diện chỉ hiện khi online bật+có key (chưa chạy thật).
- [ ] Ô tìm kiếm trong bộ chọn ngôn ngữ (cần định tuyến phím Luma vào ô tìm).

## Trackpad phím cách kiểu iOS (yêu cầu chi tiết của user)
- [x] Giữ Space vượt ngưỡng (cấu hình được) vào trackpad, layout không đổi; kéo ngang di con trỏ bằng setSelection theo grapheme (dấu Việt/emoji/ZWJ), tốc độ thích ứng theo vận tốc ngón; không chèn dấu cách khi đã vào trackpad; nhả tay thoát; đồng bộ vị trí với editor (ExtractedText/onUpdateSelection), có selection sẵn thì thu về con trỏ; fallback phím mũi tên khi InputConnection hạn chế. Test đoạn dài, tiếng Việt, Việt-Anh, dấu câu, emoji, ô có selection sẵn; native trên app nhắn tin/trình duyệt/ghi chú.
  0.6.4: thêm kéo dọc lên/xuống dòng (iOS 2-D): ~26dp/dòng, gửi DPAD_UP/DOWN để editor tự tính dòng, chỉ ô nhiều dòng (ô một dòng bỏ qua để không nhảy focus); snapshot ngang làm mới sau khi đổi dòng. Native Redmi: kéo lên vào dòng trên, kéo xuống 1 dòng giữ cột ("Dyong hai"). Test trackpadMovesBetweenLines…
  Đã làm 0.6.0: engine/CursorTrackpad.kt (Graphemes, TrackpadMotion 9dp/ký tự, gain tới 4x, TrackpadCursor snapshot getSurroundingText/ExtractedText+setSelection, fallback DPAD); vuốt ngang trên Space vào trackpad ngay; ngưỡng giữ 150–800ms (mặc định 350) trong Lựa chọn ưu tiên; layout không đổi; CURSOR_END khi nhả/cancel. 127 unit (dấu Việt tổ hợp, ZWJ, cờ, Việt-Anh, chọn sẵn thu về). Native Redmi ô Gõ thử: vuốt chậm lùi 2 ký tự, vuốt nhanh về đầu, giữ+kéo phải 5 ký tự, không chèn dấu cách. Chưa thử native app nhắn tin/trình duyệt/ghi chú và ô có selection sẵn.

## Phản hồi người dùng (Facebook, 2026-12-06)
- [x] Gõ tiếng Việt không chạy trong ô tìm kiếm Bare Browser (ảnh: "chafo bạn" — Telex chỉ áp dụng một phần). Tìm inputType/imeOptions của ô đó, xem policy nào tắt compose (URL/NO_SUGGESTIONS/raw) và cho Telex chạy an toàn trong ô tìm kiếm/URL của trình duyệt.
  Nguyên nhân đo trên Brave: thanh địa chỉ inputType=0x80011 (URL+NO_SUGGESTIONS) imeOptions=0x12000002 (GO+NO_EXTRACT+NO_PERSONALIZED_LEARNING) → policy.url tắt Telex hoàn toàn; inline autocomplete bôi chọn phần đuôi làm onUpdateSelection reset từ. Đã sửa (chưa native): `EditorPolicy.vietnameseInUrl`, `InputSession.urlLiteral` (tên miền/đường dẫn giữ nguyên, google.com không thành gôgle.com), bỏ qua inline autocomplete. BrowserFieldTest đạt. Ô TYPE_NULL giao cho phiên underline-fix (key event). Native 0.6.1 Brave+Chrome thanh địa chỉ: chaof banj→chào bạn, nguwowif vieetj→người việt, google/facebook giữ nguyên (restoreForeign+VietnameseSpelling). Chưa thử chính Bare Browser (máy không cài) và ô tìm kiếm trong trang web.
- [x] Đưa nút Dịch/Clipboard/Voice/Viết tay lên thanh trên (toolbar kiểu Gboard, hiện khi chưa có gợi ý; có gợi ý thì thay bằng gợi ý). User chốt: nút Ngôn ngữ giữ ở dưới cho giống iPhone (dọc: góc trái dưới; ngang: đầu hàng dưới). Bản cuối: nhóm icon cố định mép phải thanh gợi ý (gợi ý từ tiếp theo gần như luôn có nên không thay thế). Native Redmi dọc: Dịch+Clipboard ở phải, quả cầu góc trái dưới.
  Bản cuối theo yêu cầu 2 trường hợp: tắt Dải gợi ý → thanh trên là hàng nút chia đều (space-evenly, 2 nút thẳng 2 vạch); bật → 1 nút ⋯ đầu thanh, bấm mở hàng nút + ✕, gõ/chọn bất kỳ phím tự thu. Vạch ngăn gợi ý cố định. Native Redmi cả 2 trường hợp đã chụp (Luma-0.6.1-strip-on/tools/off.png). Test toolsAreARow…

## Phản hồi mới về gõ (2026-12-06) — ưu tiên cao
- [x] Lỗi gạch chân khi gõ: từ đang gõ hiện gạch chân (composing). Làm chế độ gõ không composing kiểu Laban Key: commit trực tiếp và thay từ bằng deleteSurroundingText+commitText khi bỏ dấu, có fallback cho editor không hỗ trợ; giữ Telex/VNI, undo, gợi ý.
  0.6.1/code16: InputSession.directWrite + EditorPort.rewriteBefore (chỉ thay phần đuôi khác, kiểm getTextBeforeCursor, batch edit); lệch/editor từ chối → khóa direct cho ô đó, quay lại composing. onUpdateSelection kiểm chữ trước con trỏ thay cho candidatesEnd. Cài đặt › Bàn phím › "Gõ không gạch chân" (mặc định bật). DirectTypingTest 12 ca (JVM + EditText Robolectric), 142/142 unit, lint 0 lỗi. Native Redmi Gõ thử: "Tiếng việt"→"viết"→"đây" không gạch chân, gợi ý vẫn hiện (outputs/Luma-0.6.1-direct-typing*.png). Chưa thử native: app nhắn tin/web view/OPPO, glide, undo sửa từ.
  Bổ sung (chưa build lại APK): ô raw TYPE_NULL gõ được Telex/VNI bằng DEL+ký tự (RawTelexTest 6 ca); direct chấp nhận vùng chọn tự điền phía sau từ của trình duyệt. 148/148 unit, lint 0 lỗi. Chưa thử native ô raw.
- [x] Chạm phím thông minh kiểu iOS (user yêu cầu nghiên cứu công thức mở rộng vùng chạm theo ký tự kế tiếp): Bayes Gaussian×P(ký tự|tiền tố)^λ có mỏ neo; thêm xác suất chữ đầu từ, tính đồng bộ lúc chạm, tham số theo ngôn ngữ; bộ đo TouchFormulaResearchTest. Kết quả mô phỏng và công thức ở docs/systems/smart-touch.md. Chỉ kiểm JVM + build/lint; CHƯA cài/thử tay trên máy.
- [ ] Học độ lệch chạm riêng từng người theo từng phím (cục bộ, bật/tắt/xóa được) và dùng bigram cho xác suất chữ đầu từ.
- [x] Thử tham số chạm theo tên cờ Gboard (σ dọc hẹp, ngưỡng xác suất tối thiểu) trên mô phỏng Telex: không cải thiện ngoài nhiễu, giữ tham số cũ; thêm `minPrior` (mặc định 0) và `TouchFormulaResearchTest.gboardIdeas`. Chỉ mô phỏng JVM, không đổi hành vi trên máy. [Kết quả](systems/smart-touch.md#thử-ý-tưởng-từ-gboard-2026-12-10-không-đổi-tham-số)
- [x] Bảng nhớ tạm làm lại (user chê tạm bợ/xấu): tiêu đề + "Xóa tất cả" (chạm 2 lần mới xóa), lưới thẻ 2 cột (3 khi ngang) mục ghim lên đầu, icon ghim vector (viền/đặc xanh) và thùng rác thay chữ, nút ABC kiểu phím chức năng, cao bằng bàn phím. ClipboardPanelTest; native Redmi 0.6.2 ghim/hiển thị đạt (outputs/Luma-0.6.2-clipboard*.png). Chưa xem chế độ tối/ngang.
- [x] Bỏ chữ tên ngôn ngữ ("Telex") ở thanh đề xuất khi chưa có gợi ý (user chê "phèn"). Chỉ kiểm build; chưa xem trên máy.
- [ ] Thanh gợi ý/sửa từ chưa chuẩn như Laban Key (kể cả khi Laban chưa học): đánh giá lại nguồn từ điển/bigram tiếng Việt, xếp hạng theo ngữ cảnh, sửa lỗi gõ Telex sai phổ biến; học thói quen nhanh hơn (Laban ~1 tuần đạt ~95% đúng ý). Cần bộ đo chất lượng trước/sau.
- [ ] Giao diện thanh gợi ý "không hay lắm": làm lại kiểu iOS/Laban (3 ô, ô giữa đậm, vạch ngăn, từ đang gõ trong ngoặc kép).

## Khóa ký và dữ liệu (2026-12-07)
- [~] Release 0.8.0 với khóa ký mới, sao lưu được qua trình quản lý mật khẩu, script ký cho Linux và Windows. Build, test và lint đạt. Đã sao lưu khóa. GitHub Release v0.8.0 đã đăng; link README và SHA-256 đều khớp. Còn lại: thử trên điện thoại, chạy thử `.ps1` trên Windows.
- [ ] Sao lưu/khôi phục dữ liệu, giai đoạn 1: xuất/nhập tệp JSON qua SAF, có mã hóa tùy chọn. [Kế hoạch](systems/data-sync-plan.md)
- [ ] Giai đoạn 2: Android Backup cho cài đặt và từ điển (cùng khóa).
- [ ] Giai đoạn 3 (tùy chọn): đồng bộ nhiều máy qua tệp trong thư mục của người dùng.

## Đối chiếu Telex với EVKey (2026-12-07)
- [~] Sửa lỗi gõ `Ez` mất `z`. Trước đây `z` sau nguyên âm luôn bị nuốt và chặn khôi phục khi gõ dấu cách, nên `Pizza` thành `Pia`, `quiz` thành `qui`. Theo lựa chọn của tungnt, `z`/`0` chỉ xóa dấu thanh. Thêm `w` đứng riêng→`ư`, `ww`→`w`, và `uo`+`w` ở cuối từ→`uơ` (`thuở`, `huơ`). Ma trận 57 chuỗi đối chiếu khớp. Đã chạy 46 test JVM của engine bằng kotlinc vì máy thiếu Android SDK. Chưa chạy `./gradlew` đầy đủ, lint, Robolectric hoặc thử trên máy.
- [~] Đối chiếu UniKey ukengine và làm theo: sửa crash `aiw`, spell-check khi gõ, luật dấu với âm cuối p/t/c/ch, phím thoát dính, viết tắt có đ. 49 test JVM và đối chiếu khoảng 64 000 chuỗi đều đạt. Chưa chạy build Gradle, lint, Robolectric hoặc thử trên máy. [Báo cáo](systems/unikey-comparison.md)

## Hỏi thêm của user (2026-12-06)
- [x] Benchmark Telex ở 120 WPM trên máy ảo Android API 37. Khớp 528/528 ký tự qua ba ca gõ đều và chạm chồng. Ca đối chiếu khoảng 10 lần chạm/giây khớp 176/176. Build/test/lint đạt. Chưa đo chạm lệch, điện thoại thật hoặc ô nhập ứng dụng khác. [Kết quả benchmark](STATUS.md#benchmark-gõ-nhanh-telex)
- [x] Kiểm tra một lượt độ nhạy/phản hồi: độ trễ chạm→vẽ/commit, rung/âm, jank khi gõ nhanh, glide, gợi ý; so ngưỡng iOS/Gboard và sửa điểm chậm. Đo 0.6.1 Redmi 120Hz gõ nhanh trong Brave: IME 200 khung, 0 jank, p50/p90/p99 5/5/6ms; jank chỉ ở màn Gõ thử Compose. Rung/âm phát trên key-down; đã cache Vibrator/AudioManager/VibrationEffect. Chưa đo độ trễ chạm→commit (cần bản debug probe).
- [x] Tự động viết hoa đầu câu: tùy chọn đã có, đổi tên "Tự động viết hoa đầu câu". "Cảm ứng" → "Rung khi gõ"/"Cường độ rung".

## Theme kính mờ iOS 26 (user gửi ảnh mẫu 2026-12-06)
- [x] Theme tối "kính mờ" kiểu iOS 26: nền trong suốt/blur nhìn xuyên nội dung, phím bo tròn xám mờ không viền, chữ trắng, hàng emoji gần đây trên thanh gợi ý, "A/a" và "Return ↵" dạng chữ. Ảnh mẫu thêm (iOS 18 vs 26): khung bàn phím bo góc trên lớn, phím cách trống không chữ, Return chỉ icon ↵, vạch ngăn mảnh giữa 3 gợi ý, emoji/quả cầu góc trái dưới + mic góc phải dưới. Cần nghiên cứu blur cho cửa sổ IME (Android 12+ setBackgroundBlurRadius / RenderEffect) và fallback.
  0.6.1: tùy chọn "Kiểu iOS 26" (Giao diện, mặc định bật): khung bo góc trên 22dp (outline clip, app nhìn xuyên ngoài góc), phím bo 8.5 không bóng đồng màu (sáng trắng/nền 222,224,230; tối 78,78,82/nền 36,36,38), phím cách trống, Return thường xám ↵ (hành động vẫn xanh), setBackgroundBlurRadius khi máy hỗ trợ. Nút công cụ chuyển về cuối phải, icon lưới 4 ô như SwiftKey/iOS 26. Ngang: quả cầu ra lề trái ngang hàng dưới (theo ảnh iOS 26 ngang). Native Redmi sáng/tối đã chụp (Luma-0.6.1-ios26-light/dark.png). Đợt 2: nền kính thật — root tint alpha 175/190 + setBackgroundBlurRadius 28dp khi isCrossWindowBlurEnabled (Redmi: supports_background_blur=1), view/panel không tô nền; bo đủ 4 góc; hàng emoji gần đây khi thanh trống. Native sáng/tối/ngang/bảng dịch đã chụp (Luma-0.6.1-glass-*.png). Trước đó còn: nền trong suốt thật + blur kiểu "kính" (chưa xác minh blur hiển thị trên Redmi), hàng emoji gần đây, bàn phím nổi cách mép như ảnh iOS 26 tối, ngang/bảng dịch/clipboard theo style mới.

- [ ] Theme iOS 26 còn lại: chụp native hàng emoji gần đây, clipboard/giọng nói/viết tay trên nền kính; máy không hỗ trợ blur (Android <12/OPPO) dùng nền đặc — kiểm OPPO.

## Rà Cài đặt + đối chiếu iOS 26/27 (2026-12-06)
- [x] Cài đặt: xem trước chữ (phông/cỡ) và emoji (theo cỡ chọn); rung/âm thử khi chỉnh cường độ/âm lượng; bỏ trùng "Tự động viết hoa đầu câu" và "Dải gợi ý"; "Chạm hai lần dấu cách để thêm dấu chấm". Build/155 unit đạt; native Redmi màn Giao diện có mẫu chữ + emoji. Rung/âm thử chưa cảm nhận tay.
- [x] Dấu câu thông minh kiểu iOS (mặc định bật, chỉ ô văn xuôi): “ ” ‘ ’ và -- → —. SmartPunctuationTest.
- [ ] iOS: Hiển thị dự đoán trong dòng (chữ mờ ở ô nhập, Space/Tab chấp nhận).
- [ ] iOS: Gõ đa ngôn ngữ (Việt + Anh không cần đổi bàn phím, gợi ý/sửa theo cả hai).
- [ ] iOS: giữ Xóa lâu tăng tốc sang xóa theo từ.
- [x] Tối ưu tìm emoji (0.6.3): từ khóa CLDR 45 Anh+Việt và ~60 nhóm từ chat (tim/tym, haha, huhu, cảm ơn, ok, nhậu…; scripts/prepare_emoji.py), chỉ mục từ đã bỏ dấu, xếp hạng khớp đúng > tiền tố > trong từ, cụm từ, ưu tiên đúng dấu ("chó"≠"cho"), emoji gần đây + phổ biến; ẩn biến thể màu da trừ khi hỏi; ô tìm hiện Telex/VNI đã ghép ("khocs"→"khóc") và tìm cả phím thô; giữ truy vấn sau khi chọn (chèn liên tiếp), báo "Không có emoji phù hợp". EmojiSearchTest 7 + KeyboardViewTest Telex; 165/165, lint 0 lỗi. Redmi: khóc/tym/cam on/không kết quả/chèn 🙏🙏 đạt (outputs/emoji-search-0.6.3-*.png).
- [ ] iOS 27: thanh "Dán" sau khi sao chép — Luma đã có gợi ý dán văn bản/ảnh trên dải gợi ý; cân nhắc hiển thị xem trước nội dung (Android không cho biết app nguồn).

## Phản hồi 2026-12-06 (sau 0.6.3)
- [x] Hạ chiều cao mặc định không làm nhỏ phím: hàng quả cầu 66→50dp (−16dp), native Redmi 1133→1079px.
- [x] Thiếu dấu chấm/phẩy ở giao diện nhắn tin: phím "," và "." mặc định bật hai bên phím cách (layoutVersion 2 migration), tắt được trong Lựa chọn ưu tiên. Native đã chụp (Luma-0.6.4-punct-keys.png).

- [x] Chỉ giữ phím "." (user bỏ ","), migration layoutVersion 3.
- [x] Tùy chọn "Nền kính mờ (Liquid Glass)" (mặc định bật) trong Giao diện; trên máy user Kiểu iOS 26 bị tắt nên mất kính — đã bật lại.

- [x] Bỏ cả phím "." theo user (hàng dưới 123·emoji·cách·↵), migration layoutVersion 4.
- [~] Bảng dịch "nhiều bugs": đã sửa gạch chân bản dịch trong ô app và ô nguồn (ghi trực tiếp), kiểm luồng gõ/Xong/xóa/đóng trên OPPO. Còn chờ user chỉ rõ các lỗi khác; nghi vấn nháy vùng phím khi gõ trong bảng dịch.
- [x] Sửa vùng phím chữ trống khi quay về từ Emoji/Dịch bằng cách thay RenderNode khi cache cần làm mới. Trước/sau trên máy ảo API 37: `Emoji → ABC` và `Dịch → ‹` hiện lại phím trước khi chạm tiếp, xác nhận qua 3 vòng lặp. Build debug, unit và lint đạt. Chưa kiểm thử bản sửa trên điện thoại.

- [x] OPPO có nút ⌄ dưới bàn phím (thanh nút IME của hệ thống, ColorOS bật, HyperOS tắt): Android 16 ẩn bằng insetsController.hide(captionBar()); native OPPO đạt. Máy Android 15 trở xuống vẫn theo hệ thống.

- [x] Nút Dịch/Clipboard "vô duyên" trên hàng số: chuyển hết xuống hàng dưới cạnh quả cầu như iPhone, bỏ hàng nút trên/nút ⊞ (0.6.6). Native OPPO đạt.

- [x] Trackpad kéo mạnh làm con trỏ biến mất: nguyên nhân DPAD lên/xuống ở dòng đầu/cuối chuyển focus ra ngoài ô. 0.6.7 tính dòng trên snapshot + chặn mép; unit đạt; native OPPO: kéo lên/xuống cực mạnh giữ đúng cột, dừng ở đầu/cuối, vuốt ngang 30–150ms vẫn ở đúng ô (focus không đổi), chữ gõ sau đó vào đúng ô. Hạn chế: dòng tự xuống (soft wrap) trong đoạn dài được coi là cùng một dòng.

- [x] Góp ý FB: "chuaw" ra "chuă" → sửa hornTarget (ua mở → ưa, trừ sau q); test hornAfterOpenUaLandsOnU.
- [x] Góp ý FB: muốn xóa hàng emoji đề xuất → tùy chọn mặc định tắt.
- [ ] Góp ý FB: bàn phím "dịch lên trên quá" trên máy điều hướng 3 nút — ảnh cho thấy bật hàng số + hàng emoji + hàng công cụ + thanh 3 nút; cần ảnh/thông tin máy để xác định có khoảng trống thừa không.

- [x] Góp ý: gõ ký tự bên bàn phím số rồi bấm cách phải tự về bàn phím chữ (iPhone) — 0.6.7, native OPPO đạt.

## Bàn phím ngang gọn như iPhone
- [x] User chê bố cục ngang "chán, chưa gọn": đối chiếu iPhone landscape (phím rộng, hàng thấp, phím chức năng hai bên/khoảng trống mép) và làm lại bố cục ngang; ảnh native trước/sau.
  Theo ảnh mẫu iPhone user gửi: phone landscape vùng phím giữa, lề hai bên 10.5% (40–110dp), quả cầu đầu hàng dưới và mic/ABC cuối hàng dưới, bỏ footer; Dịch/Clipboard/Viết tay thành icon ở lề; khe ngang 4.5, chữ 20. Ảnh outputs/Luma-0.6.0-landscape-before/after.png. Unit landscape căn giữa/lề/quả cầu cùng hàng Space đạt. Chưa có mic trong ảnh vì voice máy đang tắt; chưa kiểm tablet/OPPO.

## Hàng phím gọn

- [x] Sắp xếp lại Cài đặt và chuyển **Chữ nổi khi gõ** vào Giao diện. Sửa ô chữ nổi bị cắt khi thiếu chỗ phía trên. Build release, test vẽ và kiểm tra lưu tùy chọn trên máy ảo đạt.

- [x] Đặt **Hàng phím gọn** ngay dưới **Nền kính mờ (Liquid Glass)** trong cùng nhóm với **Kiểu iOS 26**. Build release và máy ảo xác nhận vị trí mới và việc lưu độc lập của ba tùy chọn.

- [x] Thêm **Giao diện → Hàng phím gọn** (mặc định tắt). Hàng cuối theo tỷ lệ 15 / 10 / 47,5 / 10 / 17,5% cho 123 hoặc ABC, phẩy, cách, chấm, Nhập. Shift hoặc đổi trang ký hiệu và Xóa ở hai mép hàng áp chót. Giữ Nhập mở emoji nếu bật phím emoji. Build debug, 172 unit test đạt (1 bỏ qua), lint 0 lỗi. Đã thử trong ô văn bản thường trên máy ảo Android API 37. Chưa thử máy thật.

## Cập nhật theo yêu cầu sau0.5.1

- [x] Tắt mặc định giọng nói, Dịch, dải gợi ý và bàn phím VNI. Build debug và 173 unit test đạt (1 bỏ qua), lint 0 lỗi. Máy ảo xác nhận công tắc Dịch lưu qua lần mở lại.
- [x] Chuẩn bị mã nguồn 0.6.9 (code 24) trên `main` của `thanhtungf21/android-keyboard`. Build từ `4b736bf`, 173 unit test đạt (1 bỏ qua), lint release 0 lỗi và căn chỉnh APK 16 KiB đạt.
- [~] Đăng APK 0.6.9 đã ký lên GitHub Releases của repo hiện hành sau khi khôi phục `.signing`.
- [x] Cài cùng APK0.5.1 release lên OPPO bằng install-r; xác minh version/chữ ký/SHA và giữ dữ liệu, không dùng debug/uninstall/UTP hoặc đụng SMS. Đã cài thành công, version14/0.5.1/non-debug/SHA APK khớp, firstInstallTime giữ nguyên, Luma mặc định và Settings mở được; không nghiệm thu lại toàn bộ tính năng/SMS trên OPPO.
- [~] Rà soát thay đổi0.4.2–0.5.1, kiểm tra source/secrets/giấy phép/build/test/lint, commit và push source lên main theo yêu cầu mới; không tạo tag/GitHub Release hoặc upload APK.

## Sao lưu và theme (2026-12-07)

- [~] Sao lưu và khôi phục bằng tệp JSON (bản tối giản theo [data-sync-plan](systems/data-sync-plan.md)): đã có code, build, 204 unit test và lint. Chưa thử luồng chọn tệp và IME trên máy ảo hoặc điện thoại.
- [ ] Sao lưu giai đoạn sau: dữ liệu học (tùy chọn), cài đặt dịch (bỏ `apiKey`), mã hóa bằng mật khẩu, Android Backup.
- [~] Đổi theme theo [theme-plan](systems/theme-plan.md): đã có token màu, 16 preset, bộ chọn, viền phím, màu theo hình nền. Build, 211 unit test (1 bỏ qua) và lint 0 lỗi, 50 cảnh báo đạt; ảnh dựng Robolectric đã xem. Chưa thử trên máy.
- [ ] Theme giai đoạn sau: thẻ và chữ trong panel clipboard/giọng nói/viết tay theo token, theme tự chỉnh, ảnh nền riêng.

## Học từ VietTelex (2026-12-07)

- [~] Mục 1 (commit `14b468d`): luật huỷ dấu thanh ở xa và danh sách từ tiếng Anh khi chốt từ ([viettelex-comparison](systems/viettelex-comparison.md)). Build, 216 unit test và lint đạt; từ Anh bị biến đổi được trả đúng 88,5% → 97,9%. Chưa thử trên máy.
- [~] Mục 2 (commit `358073a`): viết tắt in hoa, token mã lệnh (`_`, `.`, `/`), đơn vị sau số, tên kèm chữ viết tắt. Build, 219 unit test và lint đạt; bộ ca VietTelex `restore_raw` 98,1%, `transform` 424/427. Chưa thử trên máy. Còn lại: `os.path`, `MAX_SIZE`, `is_valid` (từ đứng trước dấu nối), từ rút gọn (`didn't`).
- [~] Mục 3 (commit `7aa0f88`): gõ Telex ở ô email, trả phím gốc khi gặp ký tự không phải chữ; ⌫ ở dải cử chỉ mép chỉ xoá khi nhấc tay. Build, 220 unit test và lint đạt. Chưa thử trên máy (Gmail, vuốt Quay lại từ mép phải).
- [ ] Cân nhắc bật mặc định Khôi phục phím khi âm tiết sai.
- [~] Âm thanh và rung theo VietTelex ([viettelex-sound-haptics](systems/viettelex-sound-haptics.md)): rung primitive/độ dài theo loại motor, công tắc **Rung theo hệ thống**, kiểu âm **Âm của máy**, đọc chế độ chuông ≤ 1 lần/2 s, dừng tiếng khi ẩn bàn phím. Thêm 4 kiểu âm tổng hợp Gõ gỗ, Bàn phím cơ, Máy chữ (chuông khi Nhập), Bong bóng. Build, 232 unit test (1 bỏ qua) và lint 0 lỗi đạt. Chưa thử trên máy.
- [~] Màn Cài đặt màu trung tính kiểu VietTelex (thay vàng nâu) và 7 theme bàn phím VietTelex ([settings-palette-plan](systems/settings-palette-plan.md)). Build, 222 unit test, lint đạt; ảnh Robolectric đã xem. Chưa thử trên máy.

## Chữ trên phím (2026-12-08)

- [~] Âm phím sát VietTelex: kiểu Nhẹ nhàng mặc định, âm lượng bình phương, 6 tiếng cùng lúc, tiếng phím chức năng cho Shift/?123/emoji, Âm của máy không kèm âm lượng. Build, unit test, lint đạt. Chưa nghe trên máy. Còn lại: rung mặc định 30%, rung giữ lâu, thêm kiểu âm.
- [~] Phím Enter dùng icon theo action (như VietTelex) và Gboard style giữ `?123` ở ô email, web, mật khẩu, tìm emoji. Build, 237 unit test (1 bỏ qua) và lint 0 lỗi đạt; ảnh Robolectric đã xem. Phát hành trong 0.8.7. Chưa thử trên máy.
- [~] Ô mật khẩu để trống phím cách. Build, 238 unit test (1 bỏ qua) và lint 0 lỗi đạt. Phát hành trong 0.8.8; đã xem trên máy ảo API 35. Chưa thử trên điện thoại.

## Vùng chạm phím như Gboard (2026-12-07)

- [~] Chạm vào khe giữa các phím hoặc khoảng trống hai bên hàng A–L được tính cho phím gần nhất (`ui/KeyHit.kt`). Build, 215 unit test (1 bỏ qua) và lint 0 lỗi, 50 cảnh báo đạt. Chưa thử trên máy.

## Phiên xem giao diện và gõ thử (2026-12-08)

- [ ] Xem giao diện bàn phím và gõ thử theo kịch bản trong [preview-typing-test](systems/preview-typing-test.md). Gộp luôn các mục đang chờ thử trên máy (0.8.5–0.8.8). Chưa chạy.
- [~] Xem trước bàn phím ghim trên màn Giao diện và Bài gõ mẫu trong Gõ thử. Build, unit test và lint đạt; phát hành trong 0.8.9. Còn kiểm trên máy: chiều cao khung ghim ở màn nhỏ và xoay ngang, gõ bài mẫu bằng IME thật.

## Ô nhập app React Native (2026-12-11)

- [~] Công tắc **Ô mật khẩu tự gõ tiếng Anh** (mặc định bật); tắt để gõ Telex/VNI ở ô mật khẩu chữ (Shopee nghi dùng `VISIBLE_PASSWORD` giả). Build, unit test, lint đạt. Chưa thử trên máy; chưa xác nhận inputType ô Shopee.
