# Phiên xem giao diện bàn phím và gõ thử (pending)

Ghi ngày 2026-12-08. **Chưa chạy.** Bản đang phát hành lúc ghi: 0.8.8 (versionCode 42).

## Chuẩn bị

- Ưu tiên điện thoại thật. Chạy trên máy ảo thì ghi rõ và không tick kiểm thử máy thật.
- Mở **Cài đặt TKeyboard › Gõ thử** (có ô Văn bản, Email, Địa chỉ web, Tìm kiếm, Số thập phân, Mật khẩu thử).
- Không nhập mật khẩu hay dữ liệu thật.
- Ghi máy, phiên bản Android, bố cục, theme. Mặc định giả định: Telex, Tự viết hoa bật, Dấu câu thông minh bật, Khôi phục phím khi âm tiết sai tắt, Chạm phím thông minh bật.

Ký hiệu: `[ ]` chưa thử, `[x]` đạt, `[!]` lỗi (ghi thêm ở bảng cuối).

## A. Xem giao diện

- [ ] A1. Ba bố cục iOS, Gboard style, Laban Key: khe phím, chữ trên phím, hàng dưới.
- [ ] A2. Giao diện sáng và tối ở từng bố cục.
- [ ] A3. 7 theme VietTelex (Hồng đào, Trời xanh, Oải hương, Xanh lá dịu, Xám trung tính, Máy chữ cổ, Neon): chữ đọc rõ, phím tách khỏi nền.
- [ ] A4. Màn Cài đặt ở giao diện tối.
- [ ] A5. Xoay ngang và chế độ một tay: phím không bị cắt, không lấn thanh điều hướng.
- [ ] A6. Chữ nổi khi gõ ở hàng trên cùng và hai mép; popup giữ phím.
- [ ] A7. Chuyển Emoji → ABC, Dịch → ‹: phím chữ hiện lại ngay, không trống.
- [ ] A8. Icon phím Enter theo ô: Văn bản (↵), Tìm kiếm (kính lúp), Số thập phân và Mật khẩu thử (✓).
- [ ] A9. Ô Mật khẩu thử: phím cách để trống. Gboard style giữ `?123` ở ô Email, Địa chỉ web, Mật khẩu.

## B. Kịch bản gõ

Gõ đúng chuỗi ở cột "Gõ" (␠ = phím cách).

| # | Ô | Gõ | Mong đợi |
|---|---|---|---|
| B1 | Văn bản | `xin chaof cacs banj` | Xin chào các bạn |
| B2 | Văn bản | `hoom nay trowif ddepj quas` | Hôm nay trời đẹp quá |
| B3 | Văn bản | `nguwowif dduwowngf truwowngf chuyeenr nghieeng` | người đường trường chuyển nghiêng (chữ đầu viết hoa) |
| B4 | Văn bản | `chuaw muaw cuawr quawng` | chưa mưa cửa quăng |
| B5 | Văn bản | gõ `tieengs`, xóa 1 ký tự, gõ lại `g` rồi cách | vẫn ra "tiếng", không nhân đôi dấu |
| B6 | Văn bản | `facebook google office message password␠` | giữ nguyên tiếng Anh |
| B7 | Văn bản | `ok␠␠tieeps␠␠` | hai lần cách thành dấu chấm, chữ sau tự viết hoa |
| B8 | Văn bản | `a--b` và một câu có `"..."` | `a—b`, dấu ngoặc kép cong |
| B9 | Văn bản | sang bàn phím số, gõ `5`, bấm cách | tự về bàn phím chữ |
| B10 | Email | `doof@x.vn` | giữ đúng `doof@x.vn` |
| B11 | Email | `Sown` | Sơn (tìm tên danh bạ) |
| B12 | Địa chỉ web | `vnexpress.net` | không thêm dấu, không tự viết hoa |
| B13 | Số thập phân | `12.5` | bàn phím số, nhận dấu thập phân |
| B14 | Mật khẩu thử | `Thuwr123` | giữ đúng phím, không Telex |
| B15 | Tìm emoji | `khocs`, `tym`, `cam on` | ra emoji phù hợp |

## C. Thao tác và phản hồi

- [ ] C1. Gõ nhanh B1–B3 hai lượt: không sót, không đảo chữ.
- [ ] C2. Gõ vào khe giữa hai hàng và mép hàng A–L: Gboard style ra phím hàng trên.
- [ ] C3. Giữ phím cách kéo con trỏ lên, xuống, ngang: con trỏ không rời ô.
- [ ] C4. Giữ ⌫ xóa liên tục. Vuốt Quay lại từ mép phải ngang qua ⌫: không xóa ký tự.
- [ ] C5. Vuốt gõ (glide) vài từ rồi xóa cả từ.
- [ ] C6. Rung ở 10%, 35%, 100% và **Rung theo hệ thống**.
- [ ] C7. Nghe Âm của máy, Gõ gỗ, Bàn phím cơ, Máy chữ (chuông khi Nhập), Bong bóng.

B11 cũng nên thử trong ô "Đến" của Gmail.

## Kết quả

| Mục | Máy / bố cục / theme | Thấy gì | Mong đợi |
|---|---|---|---|
| | | | |
