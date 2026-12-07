# Bảng màu màn Cài đặt: thay "vàng nâu" theo VietTelex (đề xuất, 2026-12-07)

Trạng thái: đã làm phương án A và thêm 7 theme VietTelex (2026-12-07, chưa commit). Theme thêm: Hồng đào, Trời xanh, Oải hương, Xanh lá dịu, Xám trung tính, Máy chữ cổ, Neon; bỏ các theme có hoạ tiết/hiệu ứng (TKeyboard chưa vẽ được) và Bạc hà/Hồng (trùng tên theme sẵn có).

## Phạm vi

- "Vàng nâu" là bảng màu của app Cài đặt (`SettingsActivity.kt`, `LightPalette`/`DarkPalette`): nền kem `#FAF3E7`, thẻ `#FFFCF6`, nhấn nâu `#8C4605`; tối nâu đen `#191410`, nhấn hổ phách `#FFBD70`. Ô icon tiêu đề nền `#FFE8BC`.
- Bàn phím không dùng bảng này: mặc định là "Theo bố cục" (xám kiểu iOS), theme bàn phím chọn trong Giao diện.
- Người dùng: tungnt, mở Cài đặt để bật/tắt tuỳ chọn gõ, chọn theme, gõ thử. Hành động chính: tìm một tuỳ chọn và gạt công tắc.

## VietTelex làm thế nào

Nguồn: [VietTelex](https://github.com/ptrinh/VietTelex) (MIT), `android/app/src/main/kotlin/com/viettelex/android/ui/Theme.kt`, `Components.kt`, `android/docs/ANDROID-SPEC.md` §11.

- Danh sách nhóm kiểu iOS: nền xám trung tính `#F2F2F7` / đen `#000000`, thẻ trắng / `#1C1C1E`, bo 12 dp, tiêu đề nhóm chữ HOA 13 sp, chú thích 13 sp xám dưới thẻ, dòng tối thiểu 44 dp, đường kẻ 0,5 dp thụt 16 dp.
- Màu nhấn duy nhất là xanh dương `#0552D6` (tối `#4D85FF`); công tắc xanh lá hệ thống; đỏ cho thao tác xoá.
- Có bảng `VTColors` và ánh xạ sang `ColorScheme` để hộp thoại/menu không bị nền sáng chữ trắng ở chế độ tối.
- Theme bàn phím (`themes/builtin-themes.json`) tách riêng: mỗi theme có `bg/key/special/ink/accent`, sáng và tối (Hồng đào, Bạc hà, Trời xanh, Oải hương, Xanh lá…).

TKeyboard đã có cùng cấu trúc (Group, Toggle 51×31, Chevron, Separator thụt 16 dp). Khác biệt chủ yếu là màu.

## Tham khảo khác

| Nguồn | Pattern | Vì sao hiệu quả | Áp được |
|---|---|---|---|
| [Apple HIG: Color](https://developer.apple.com/design/human-interface-guidelines/color) | Nền nhóm + thẻ + nhãn phụ dùng màu hệ thống thích ứng sáng/tối | Thẻ nổi nhẹ trên nền, chữ phụ phân cấp rõ | Có, chỉ học giá trị trung tính, không dùng tài sản Apple |
| [Android settings design guidelines](https://source.android.com/docs/core/settings/settings-guidelines) | Nhóm có tiêu đề luôn kèm vạch chia; hành động tích cực dùng màu theme, phủ định dùng xám; liên kết dùng màu nhấn | Một màu nhấn mang nghĩa "bật / hành động" | Có |
| [Gboard Material You (9to5Google)](https://9to5google.com/2021/08/05/gboard-material-you/) | Trang theme dạng thẻ bo góc, chọn bằng dấu tick + viền | Nhìn ngay theme đang chọn | Đã có tương tự trong ThemePicker |
| [Gboard sắp xếp lại Cài đặt (Yahoo Tech)](https://tech.yahoo.com/apps/articles/gboards-settings-menu-finally-getting-065713256.html) | Chia danh sách dài thành nhóm rõ | Ít cuộn, dễ tìm | Ngoài phạm vi đổi màu |

## Tương phản (WCAG 2.1, đo bằng script)

| Bảng | Chữ/thẻ | Chữ phụ/thẻ | Chữ phụ/nền | Nhấn/thẻ | Công tắc bật/núm trắng |
|---|---|---|---|---|---|
| Hiện tại sáng | 15,3 | 7,4 | 6,8 | 6,9 | 6,9 (nhấn nâu) |
| Hiện tại tối | 14,7 | 8,7 | 9,8 | 9,9 | — (núm nâu đậm) |
| VietTelex sáng | 21,0 | **3,4 ✗** | **3,1 ✗** | 6,6 | **2,2 ✗** |
| VietTelex tối | 17,0 | 5,9 | 7,3 | 5,0 | 2,0 |
| Đề xuất A sáng | 17,0 | 5,2 | 4,7 | 6,1 | 6,1 (nhấn xanh) |
| Đề xuất A tối | 17,0 | 5,9 | 7,3 | 6,2 | 2,9 |

Chữ phụ 13 sp cần ≥ 4,5. Nhãn phụ 60% của VietTelex trượt ở chế độ sáng, nên phương án dưới dùng xám đặc `#6C6C70`. Công tắc xanh lá `#34C759` với núm trắng chỉ 2,2:1 (WCAG 1.4.11 cần 3:1), nên công tắc dùng màu nhấn.

## Phân tích

| Hiện tại | VietTelex | Khoảng cách | Mức |
|---|---|---|---|
| Nền kem, thẻ kem nhạt: thẻ/nền 1,08 | Xám `#F2F2F7` / thẻ trắng: 1,12 | Thẻ gần như hoà vào nền; trung tính giúp nhóm rõ hơn một chút | Vừa |
| Nhấn nâu `#8C4605` cho công tắc, liên kết, Gõ thử | Xanh dương một màu nhấn | Nâu đọc như "cảnh báo/ấm", ít giống trạng thái bật; nhưng đạt tương phản | Thấp (thẩm mỹ) |
| Tối nâu đen, nhấn hổ phách | Đen thuần + thẻ `#1C1C1E` | Tối hiện tại ấm, đạt tương phản; đen thuần tiết kiệm pin OLED | Thấp |
| Ô icon tiêu đề nền kem `#FFE8BC` | Không có | Nếu đổi sang trung tính, ô kem trở thành điểm nhấn duy nhất; hợp với icon launcher kem | Thấp |
| Màu viết thẳng trong `Palette`, `Color(0xffffe8bc)` ở tiêu đề | `VTColors` + `ColorScheme` | TKeyboard không dùng Material nên không cần ColorScheme; cần gom màu tiêu đề vào Palette | Thấp |

## Phương án

**A. Trung tính kiểu VietTelex + nhấn xanh dương (khuyến nghị)**
- Sáng: nền `#F2F2F7`, thẻ `#FFFFFF`, chữ `#1C1C1E`, chữ phụ `#6C6C70`, vạch `#D1D1D6`, nhấn `#0A5BD3`, chữ trên nhấn trắng.
- Tối: nền `#000000`, thẻ `#1C1C1E`, chữ `#FFFFFF`, chữ phụ `#98989F`, vạch `#38383A`, nhấn `#5E9BFF`, chữ trên nhấn `#00214F`.
- Giữ ô icon kem ở tiêu đề (gom vào Palette) để vẫn nhận ra TKeyboard.
- Công sức: đổi 2 hằng `Palette`, 1 màu tiêu đề, xem lại ảnh Robolectric. Rủi ro thấp.

**B. Trung tính + giữ nhấn nâu/hổ phách**
- Nền và thẻ như A, nhấn giữ `#8C4605` / `#FFBD70`.
- Giữ nhận diện "vàng nâu" ở công tắc và liên kết, bớt kem toàn màn. Rủi ro thấp; ít khác biệt.

**C. Trung tính + nhấn theo theme bàn phím đang chọn**
- Nền/thẻ như A; nhấn lấy `accent` của theme bàn phím (Cát → nâu, Bạc hà → xanh lá, Catppuccin → tím), ép tương phản ≥ 4,5 như `readable()`.
- Cài đặt và bàn phím cùng tông. Công sức vừa; rủi ro: vài theme (Nord, vàng của Tương phản cao) phải chỉnh nhấn riêng cho nền sáng.

Có thể làm thêm độc lập: thêm vài theme bàn phím từ `builtin-themes.json` của VietTelex (Hồng đào, Trời xanh, Oải hương, Xanh lá có đủ sáng + tối), ghi công MIT.
