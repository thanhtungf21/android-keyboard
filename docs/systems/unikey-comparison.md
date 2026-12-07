# Đối chiếu VietnameseComposer với UniKey ukengine (2026-12-07)

## Cách đo

- Bản gốc: `ukengine` lấy từ [fcitx/fcitx5-unikey](https://github.com/fcitx/fcitx5-unikey), giấy phép LGPL-2.0-or-later. Chỉ biên dịch và chạy cục bộ trong thư mục tạm, làm bản đối chứng. Không chép mã UniKey vào dự án.
- Harness C++ gọi thẳng `UkEngine` theo cách `unikeyinputcontext.cpp` dùng nó. Bỏ `usrkeymap.cpp` và lớp context vì chúng phụ thuộc fcitx-utils. Tùy chọn giống mặc định fcitx5-unikey: freeMarking bật, spellCheck bật, kiểu dấu cũ (`hòa`). Chế độ commit bật thêm autoNonVnRestore và gửi một dấu cách.
- Phía TKeyboard: biên dịch các tệp engine không phụ thuộc Android bằng Kotlin compiler đi kèm Gradle. Chương trình nhỏ gọi `VietnameseComposer.append/backspace`. Chế độ commit lấy thêm `foreignKeys()`, tức tùy chọn "Khôi phục phím khi âm tiết sai" (mặc định tắt).
- Dữ liệu: 10 344 mục `assets/glide/vi.tsv` mã hóa ngược sang Telex theo 3 kiểu (dấu cuối từ, dấu ngay sau nguyên âm đầu, `w` gõ cuối). Dữ liệu này cũng được mã hóa sang VNI. Ngoài ra có 17 470 từ tiếng Anh (`/usr/share/dict`), 20 000 chuỗi Telex ngẫu nhiên và 6 000 ca có Backspace.

## Kết quả

| Bộ | Số ca | TK sai, UK đúng | UK sai, TK đúng |
|---|---|---|---|
| Từ tiếng Việt có dấu, Telex, preedit | ~9 000 | 1 (`hddnd`) | 26 |
| Như trên, dấu đặt giữa từ | | 1 | 88 (`qusa`→UK `qusa`) |
| VNI | 10 831 | 0 | 38 |
| Tiếng Anh, commit có khôi phục | 17 470 | ~2 265 | — |

Với âm tiết tiếng Việt, TKeyboard bằng hoặc tốt hơn UniKey. UniKey không nhận `kông`, `krông`, `đắk`, `kitô`, hay dấu gõ giữa từ sau `qu`. Khác biệt lớn nằm ở chữ không phải tiếng Việt.

## Lỗi đã sửa ngay

- `canStartHorn` (thêm ở commit 2ae2092) gọi `vowels.single()` trước khi kiểm tra kích thước. Gõ `w` sau từ có từ hai nguyên âm trở lên mà không có chỗ đặt móc (`aiw`, `yew`) làm **crash IME**. Đã đổi sang `singleOrNull()` và thêm test `aiw`, `yew`.

## Khác biệt ban đầu

1. **Spell-check khi đang gõ.** UniKey ngừng biến đổi khi tiền tố không thể là âm tiết Việt: `class`, `press`, `grass`, `staff`, `website` giữ nguyên. TKeyboard vẫn biến đổi (`clas`, `ưebíte`) và chỉ trả lại phím gốc khi bật khôi phục. Với từ có phím lặp, TKeyboard coi đó là sửa chủ động nên không khôi phục. Đây là nguồn khác biệt lớn nhất với tiếng Anh.
2. **Ràng buộc dấu với âm cuối p/t/c/ch.** Âm tiết kết thúc bằng p, t, c, ch chỉ mang sắc hoặc nặng. `VietnameseSpelling.valid` đang chấp nhận `tỏt`, `hỏp`, `thãc`, `sàch`, nên `tort`, `hopr` không được khôi phục. UniKey trả `tort`, `hopr`.
3. **Phím thoát dính.** Sau khi `ss` thoát dấu, UniKey coi `s` tiếp theo là chữ thường: `asss`→`ass`, `esss`→`ess`, `offf`→`off`, `aaaa`→`aaa`. TKeyboard gắn lại dấu: `ás`, `és`, `òf`, `aâ`.
4. **Viết tắt có đ.** UniKey giữ `đc`, `đt`, `vnđ`, `hđnd` khi khôi phục. TKeyboard (khi bật khôi phục) trả `ddc`, `ddt`, `vndd`. Ngoài ra, preedit `hddnd` của TKeyboard ra `hdnd`.
5. **Backspace.** UniKey xóa ký tự cuối đang hiển thị (`laox` + Backspace → `lã`). TKeyboard hoàn tác phím cuối (`lao`), đúng chủ ý ghi trong mã. Giữ nguyên, chỉ ghi nhận.
6. **Kiểu đặt dấu.** TKeyboard khớp kiểu cũ của UniKey (`hòa`, `thủy`) nhiều hơn kiểu mới. Không đổi.

## Đã sửa theo UniKey (tungnt chọn mục 1–4)

- **Spell-check khi gõ.** Khi từ không còn là đầu của âm tiết Việt nào (so theo chữ cái, bỏ qua dấu), mọi phím sau gõ thành chữ thường. Một phím dấu thanh, mũ hoặc móc làm từ sai chính tả sẽ bị hoàn tác và gõ thành chữ: `micro`, `hocr`, `manha`, `tootf`→`tôtf`. Ngoại lệ là `dd`/`d9` trong từ chưa có nguyên âm (`vnđ`, `hđnd`).
- **Luật chính tả mới trong `VietnameseSpelling`.** Âm cuối p/t/c/ch chỉ mang sắc hoặc nặng. Không có vần `-ing`. `-nh`/`-ch` chỉ đi sau a, ê, i, y, oa, uê, uy.
- **Phím thoát dính.** Phím đã dùng để huỷ dấu sẽ gõ thành chữ thường trong phần còn lại của từ (`asss`→`ass`, `aaaa`→`aaa`).
- **Viết tắt.** Không khôi phục từ toàn phụ âm (`đc`, `vnđ`).
- **Hiệu năng.** Bảng âm tiết dựng một lần, khoảng 50 ms trên JVM có JIT, và được dựng sẵn ở luồng nền trong `onCreate` của IME. Tra cứu dùng tìm nhị phân.
- **Giữ khác UniKey có chủ ý.** Không áp luật `k` chỉ đứng trước e/i/y, để giữ được `Kạn`, `Kon Tum`, `Krông`, `Đắk`. Vì vậy `kara`, `korea` vẫn bị bỏ dấu. Backspace vẫn hoàn tác phím cuối.

### Số liệu sau khi sửa

| Bộ | Trước | Sau |
|---|---|---|
| Từ Việt có dấu, TK sai mà UK đúng (Telex 3 kiểu + VNI) | 1–8 | 0 |
| Tiếng Anh, preedit khác UK | 12 321 / 17 470 | 2 790 |
| Tiếng Anh, commit có khôi phục, không giữ nguyên | 3 045 (UK 807) | 869 (UK 807) |
| Chuỗi Telex ngẫu nhiên khác UK | 6 561 / 20 000 | 1 177 |

Phần còn lệch chủ yếu là nhóm `k` nói trên. Test `InputSessionTest` đổi theo hành vi mới: `googlesz` → `googlesz`; từ mở lại `gôgle` + `s` → `gôgles`.
