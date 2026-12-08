# Âm thanh và rung: học từ VietTelex

Ghi ngày 2026-12-07. Nguồn: [VietTelex](https://github.com/ptrinh/VietTelex) (MIT), `android/docs/ANDROID-SPEC.md` §8, `android/app/src/main/kotlin/com/viettelex/android/ime/Feedback.kt`, `KeyVibrator.kt`, `android/keyboard/src/main/kotlin/com/viettelex/keyboard/HapticStrength.kt`, `KeySoundSynth.kt`.

## TKeyboard hiện tại

- `LumaInputMethodService.feedback()`: âm qua `audio/KeyboardSounds.kt` (SoundPool, 3 kiểu `KeySoundStyle`: mặc định, nhẹ, trầm; im khi máy không ở chế độ chuông); rung `VibrationEffect.createOneShot(8 ms, biên độ theo %)`, bỏ rung khi lặp ⌫.
- Mặc định: âm tắt, rung bật, độ mạnh 35%. Âm và rung phát lúc chạm xuống; ⌫ ở dải mép (0.8.5) phát lúc nhấc tay.

## VietTelex làm thế nào

| Chủ đề | VietTelex | Khác TKeyboard |
|---|---|---|
| Rung tiết kiệm pin | `HapticStrength.plan`: API 30+ có primitive ⇒ `Composition` PRIMITIVE_TICK (≤ 70%) / PRIMITIVE_CLICK (> 70%) có scale; có điều chỉnh biên độ ⇒ one-shot 7–16 ms; motor ERM cũ ⇒ chỉ đổi độ dài 5–30 ms | TKeyboard luôn one-shot 8 ms; trên ERM mọi mức % cảm như nhau |
| Rung theo hệ thống | Tuỳ chọn "Rung theo hệ thống" ⇒ `performHapticFeedback(KEYBOARD_TAP)` (theo cài đặt máy, không chỉnh độ mạnh); máy không motor ⇒ cũng dùng cách này | Không có |
| Mặc định | Rung tắt, độ mạnh 30% (45% bị tester chê mạnh) | Rung bật, 35% |
| Âm hệ thống | Âm tắt ⇒ `AudioManager.playSoundEffect(FX_KEYPRESS_*)`, chỉ kêu khi "Âm thanh khi chạm" của máy bật | Không có |
| Âm riêng | SoundPool, 5 kiểu tổng hợp tất định (subtle, wood, mechanical, typewriter, bubble) ghi WAV vào cache một lần; hoặc âm tự chọn (SAF → MediaCodec → cắt ≤ 300 ms, chuẩn hoá) | 3 kiểu |
| Vòng đời SoundPool | Ẩn bàn phím chỉ `autoPause`, giữ mẫu đã nạp ⇒ phím đầu kêu ngay; nhả hẳn sau 3 phút ẩn, thiếu RAM, đổi kiểu hoặc tắt âm | Cần đối chiếu `KeyboardSounds` |
| Kiểm tra chế độ chuông | Đọc lại ringer ≤ 1 lần / 2 s, không đọc mỗi phím | `KeyboardSounds.play` đọc `ringerMode` mỗi lần |
| Nghe/rung thử | Kéo thanh âm lượng / độ mạnh ⇒ phát thử, ≤ 1 lần / 120 ms và lúc thả | Cần đối chiếu màn Phản hồi bàn phím |
| Ngoài phạm vi | Piano, Đàn tranh, Ghi-ta, tiếng sóng, mưa, "éc" theo theme | Không cần |

## Thứ tự đề xuất khi làm

1. Rung: port `HapticStrength.plan` (hàm thuần, test JVM được) và dùng Composition primitive trên API 30+; thêm "Rung theo hệ thống".
2. Âm: thêm `playSoundEffect` khi tắt âm riêng (theo cài đặt máy); cache trạng thái chuông ≤ 2 s; giữ SoundPool khi ẩn, nhả sau 3 phút.
3. Nghe/rung thử khi kéo thanh trượt.
4. Tuỳ chọn: thêm kiểu âm tổng hợp (wood, mechanical, typewriter, bubble) theo công thức `KeySoundSynth` (MIT, ghi công).

Cần thử trên điện thoại thật: cảm giác rung khác nhau giữa máy LRA và ERM, độ trễ phím đầu sau khi hiện bàn phím.

## Đã làm (2026-12-08)

- Bước 1: `audio/KeyHaptics.kt` (`HapticPlan` thuần + `KeyVibrator`), công tắc Rung theo hệ thống.
- Bước 2: kiểu âm **Âm của máy** thay cho việc tự phát âm máy khi tắt âm (tránh tiếng bất ngờ); cache chế độ chuông 2 s; `autoPause` khi ẩn, không nhả sau 3 phút.
- Bước 3: màn cài đặt dùng nút +/−, mỗi lần bấm đã rung/nghe thử bằng đúng hiệu ứng thật; không có thanh kéo nên không cần giới hạn 120 ms.
- Bước 4: `audio/KeySoundSynth.kt` với 4 kiểu wood, mechanical, typewriter (chuông Nhập), bubble; WAV dựng vào cache theo `VERSION`. Chưa lấy các kiểu khác (rock, pop, water…) và âm tự chọn từ tệp.
