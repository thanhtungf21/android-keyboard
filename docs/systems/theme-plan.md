# Hướng triển khai đổi theme bàn phím

Trạng thái: bước 1–3 đã code (2026-12-07): token màu, preset, bộ chọn, viền phím, màu theo hình nền. Khác bản phân tích: theme mặc định là "Theo bố cục" (giữ màu cũ của từng bố cục) thay cho migration; panel phụ mới đổi nền. Xem STATUS. Đi kèm [data-sync-plan](data-sync-plan.md) vì theme là một phần cài đặt được xuất/nhập.

## Hiện trạng

- `KeyboardTheme { SYSTEM, LIGHT, DARK }` ở `settings/KeyboardPreferences.kt` chỉ chọn sáng hay tối, không chọn được bảng màu.
- Màu nằm cứng trong 8 getter của `ui/IosKeyboardView.kt` (khoảng dòng 107–136), gồm `backgroundColor`, `keyColor`, `specialColor`, `foregroundColor`, `actionColor`, `actionInk` và `surfaceColor` (kính). Mỗi getter rẽ nhánh theo `layoutStyle` (GBOARD/iOS) và `ios26Style`. Như vậy **kiểu bố cục đang quyết định luôn màu**: chọn Gboard style thì phải dùng màu xanh Material, không đổi được.
- Các panel phụ (`ClipboardPanel`, `VoicePanel`, `TranslationPanel`, `KeyPreviewPopup`) chỉ nhận `palette(dark: Boolean)` rồi tự chọn màu bên trong. Có khoảng 51 chỗ `Color.rgb/argb` cứng trong `ui/`, `ime/` và `translation/`.
- Nền kính (`glass`) suy alpha từ `backgroundColor`. Theme mới phải giữ được cơ chế này.

## Tham khảo

| Nguồn | Pattern đáng học | Áp dụng |
|---|---|---|
| Bàn phím iOS (sáng/tối) | Hai bảng màu trung tính, phím chữ sáng hơn phím chức năng, Return xanh khi có hành động. Theo chế độ hệ thống. | Đã có (`ios26`). Giữ làm mặc định. Chỉ dùng màu đo từ ảnh, không dùng font SF hay icon Apple. |
| Gboard: nhóm Default | "System auto", "Default", "Default dark" và "Dynamic color" (Material You). Chỉ phím Enter có màu nhấn. Có công tắc **Key borders**. [9to5Google](https://9to5google.com/2021/08/02/gboard-material-you-redesign/), [Dynamic color 2024](https://9to5google.com/2024/10/29/gboard-new-dynamic-color-theme/), [2025](https://9to5google.com/2025/02/04/gboard-dynamic-color-update/) | Nên làm. Dynamic color lấy màu từ hình nền qua `android.R.color.system_accent1_*` / `system_neutral1_*` (API 31+), công sức thấp mà người dùng Android rất quen. |
| Gboard: nhóm Colors / gradient / ảnh | Lưới ô màu đơn sắc, gradient, ảnh phong cảnh, ảnh riêng của người dùng. | Làm vài màu đơn sắc. Ảnh nền để giai đoạn sau. Không chép ảnh của Google. |
| FlorisBoard (Snygg) | Theme là tệp stylesheet ngày/đêm đóng gói `.flex`, cộng đồng có Dracula, Catppuccin, AMOLED. [Thảo luận 0.3.14](https://www.github.com/florisboard/florisboard/discussions/1531), [Dracula](https://draculatheme.com/florisboard) | Học mô hình "theme = dữ liệu", nhưng giữ đơn giản: một bộ token màu dạng JSON, không cần ngôn ngữ CSS. |

Theme hay được dùng nhất trên bàn phím Android gồm theo hệ thống (sáng/tối tự động), màu theo hình nền, đen thuần AMOLED để tiết kiệm pin OLED, tương phản cao, cùng vài bảng màu cộng đồng như Dracula, Nord và Catppuccin (giấy phép MIT, cần ghi công).

## Phân tích khoảng cách

| Hiện tại | Tham khảo làm thế nào | Khoảng cách | Mức |
|---|---|---|---|
| Màu gắn với kiểu bố cục | Màu và hình dạng phím là hai lựa chọn độc lập | Không chọn được iOS layout + màu Gboard hoặc ngược lại | Cao |
| Chỉ sáng/tối | Danh sách preset có ảnh xem trước | Thiếu hẳn bộ chọn theme | Cao |
| Panel nhận `Boolean` | Mọi bề mặt đọc chung một bộ token | Đổi theme sẽ lệch màu clipboard, giọng nói, dịch, popup | Cao |
| Không có dynamic color | Gboard mặc định đề xuất màu theo hình nền | Thiếu lựa chọn quen thuộc | Vừa |
| Không viền phím trong layout Gboard | Công tắc Key borders | Thiếu | Thấp |
| Không kiểm tương phản tự động | Theme tương phản cao | Preset tối hoặc màu đậm dễ làm chữ phím khó đọc | Vừa (a11y) |

## Thiết kế đề xuất

### Mô hình dữ liệu

```kotlin
data class KeyboardColors(
    val background: Int, val key: Int, val specialKey: Int,
    val keyText: Int, val specialText: Int,
    val action: Int, val actionText: Int,
    val popup: Int, val divider: Int, val candidateText: Int,
    val keyBorder: Int?,       // null = không viền
    val isDark: Boolean,       // cho status icon, ForceDark, panel
)

data class ThemePreset(
    val id: String,            // ổn định, lưu vào DataStore và tệp sao lưu
    val name: String,
    val light: KeyboardColors,
    val dark: KeyboardColors?, // null = theme cố định, bỏ qua chế độ sáng/tối
)
```

- Cài đặt lưu `themeId: String` (mặc định `"ios"`) và giữ `theme` (SYSTEM/LIGHT/DARK) làm **chế độ** cho preset có cả hai biến thể.
- Một hàm `ThemeResolver.resolve(prefs, config, context): KeyboardColors` chạy khi tùy chọn hoặc `uiMode` thay đổi. Kết quả được cache (đúng quyết định "Theme/panel palette cache" trong DECISIONS).
- `IosKeyboardView` thay 8 getter bằng `colors: KeyboardColors`. Các panel đổi `palette(Boolean)` thành `palette(KeyboardColors)`. `surfaceColor` kính vẫn suy alpha từ `colors.background`.
- **Migration**: người đang chọn layout GBOARD được gán `themeId="gboard-green"` một lần để giữ màu đang thấy. Mọi người khác dùng `"ios"`. Từ đó `layoutStyle` chỉ quyết định hình dạng phím.

### Preset giai đoạn đầu

| id | Tên hiển thị | Biến thể | Ghi chú |
|---|---|---|---|
| `ios` | Mặc định (kiểu iOS) | sáng + tối | Màu `ios26` hiện có. Mặc định |
| `ios-classic` | iOS cổ điển | sáng + tối | Màu nhánh `else` hiện tại (có bóng) |
| `gboard` | Kiểu Gboard | sáng + tối | Nền xám trung tính, phím trắng / xám đậm, Enter xanh dương. Chỉ dùng cảm hứng, không lấy tên hay logo Google |
| `gboard-green` | Material xanh lá | sáng + tối | Màu nhánh `gboard` hiện tại |
| `dynamic` | Theo hình nền | sáng + tối | API 31+. Máy cũ ẩn mục này hoặc rơi về `gboard` |
| `amoled` | Đen AMOLED | chỉ tối | Nền `#000000`, phím `#1C1C1E` |
| `contrast` | Tương phản cao | sáng + tối | Chữ ≥ 7:1, có viền phím |
| Nhóm màu | Xanh đêm, Hồng, Bạc hà, Tím… | cố định | 4–6 màu đơn sắc kiểu nhóm Colors của Gboard |
| `nord`, `dracula`, `catppuccin` | Bảng màu cộng đồng | cố định | Giấy phép MIT. Ghi công trong `docs/licenses` |

Kèm công tắc **Viền phím** cho mọi preset.

### Màn cài đặt

- **Giao diện → Theme**: hàng nút phân đoạn *Tự động / Sáng / Tối* ở trên, bên dưới là lưới 2–3 cột ô xem trước. Mỗi ô vẽ bằng Compose `Canvas` với chính `KeyboardColors` của preset: nền, 3 hàng phím thu nhỏ, phím Enter. Không dùng ảnh chụp.
- Ô đang chọn có viền nhấn và dấu tích. Mục **Gõ thử** sẵn có dùng để xem trên bàn phím thật.
- Preset chỉ có một biến thể thì làm mờ nút Sáng/Tối và ghi chú "theme cố định".

### Kiểm tra tương phản (bắt buộc)

Thêm unit test duyệt mọi preset × biến thể và tính tỷ lệ tương phản WCAG cho `keyText/key`, `specialText/specialKey`, `actionText/action` và `candidateText/background`. Ngưỡng là ≥ 4.5:1 với chữ phím và ≥ 3:1 với icon. `contrast` phải đạt ≥ 7:1. Riêng `dynamic` không kiểm tĩnh được: resolver tự đẩy `keyText` về trắng hoặc đen nếu tỷ lệ dưới ngưỡng.

## Lộ trình

1. **Tách token, không đổi giao diện**: thêm `KeyboardColors` và resolver, chuyển `IosKeyboardView` và các panel sang dùng chúng. Ba bảng màu hiện có thành preset. Kiểm chứng bằng ảnh chụp trước/sau trên máy ảo (sáng, tối, kính, Gboard layout, clipboard, giọng nói, dịch). Đây là bước rủi ro nhất vì chạm ~51 chỗ màu.
2. **Bộ chọn và preset**: thêm `themeId`, migration, màn Theme, các preset ở bảng trên, test tương phản.
3. **Dynamic color** và công tắc viền phím.
4. **Theme tùy chỉnh** (tùy chọn): chỉnh từng token, sau đó ảnh nền riêng. Theme tùy chỉnh lưu dạng JSON nên được xuất/nhập cùng tệp sao lưu.

## Rủi ro

- Kính mờ với preset sáng có màu đậm có thể khó đọc. Có thể giới hạn alpha theo độ sáng nền hoặc tắt kính với preset cố định.
- ForceDark của OEM (OPPO) đang bị tắt ở root IME. Cần kiểm lại trên OPPO với AMOLED và preset màu.
- Popup chữ nổi, hàng emoji gần đây và thanh gợi ý cũng phải đọc token, không chỉ phím.
