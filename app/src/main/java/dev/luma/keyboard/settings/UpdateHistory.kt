package dev.luma.keyboard.settings

internal data class KeyboardRelease(
    val versionCode: Int,
    val versionName: String,
    val changes: List<String>,
)

// Add release notes in descending versionCode order when preparing a new build.
private val releases = listOf(
    KeyboardRelease(46, "0.8.12", listOf(
        "Thêm công tắc Ô mật khẩu tự gõ tiếng Anh (Phím › Tiếng Việt, mặc định bật). Tắt để gõ được tiếng Việt ở các ô ứng dụng đánh dấu là mật khẩu, như một số ô trên Shopee. Ô mật khẩu vẫn không học từ và không gợi ý.",
    )),
    KeyboardRelease(45, "0.8.11", listOf(
        "Bố cục Gboard ở ô nhập link và email: / hoặc @ nằm sát trái phím cách, còn . và .com (chỉ ô link) nằm bên phải. Giữ . hoặc .com để chọn đuôi miền.",
    )),
    KeyboardRelease(44, "0.8.10", listOf(
        "Bố cục Gboard sát ảnh Gboard hơn: khe giữa các phím rộng hơn, hàng phím dưới cân lại (phím cách hẹp hơn, Enter rộng hơn).",
        "Biểu tượng đổi ngôn ngữ nhỏ lại, và có nút Ẩn bàn phím ở góc phải hàng chân.",
    )),
    KeyboardRelease(43, "0.8.9", listOf(
        "Màn Giao diện có khung xem trước bàn phím ghim phía trên: đổi theme, bố cục hay kích thước là thấy ngay. Có nút Ẩn/Hiện và chọn Dọc/Ngang.",
        "Gõ thử có Bài gõ mẫu: hiện phím cần gõ, kết quả mong đợi và báo đúng/sai theo từng ký tự. Từ Giao diện vào Gõ thử rồi Quay lại sẽ về Giao diện.",
        "Âm phím gần VietTelex hơn: thêm kiểu Nhẹ nhàng (mặc định cho cài đặt mới), âm lượng chỉnh mượt hơn, gõ nhanh không cắt tiếng, phím chức năng có tiếng riêng.",
    )),
    KeyboardRelease(42, "0.8.8", listOf(
        "Ô mật khẩu để trống phím cách, không còn ghi tên ngôn ngữ đang chọn. Mật khẩu vẫn gõ đúng phím tiếng Anh như trước.",
    )),
    KeyboardRelease(41, "0.8.7", listOf(
        "Phím Enter hiện biểu tượng theo thao tác của ô nhập (đi, gửi, tiếp theo, xong, tìm kiếm) thay cho chữ tiếng Anh. TalkBack đọc tên thao tác bằng tiếng Việt.",
        "Bố cục Gboard giữ phím ?123 ở ô email, địa chỉ web, mật khẩu và khi tìm emoji.",
    )),
    KeyboardRelease(40, "0.8.6", listOf(
        "Bố cục Gboard: khe giữa các phím hẹp như Gboard, và chạm vào khe giữa hai hàng phím được tính cho phím hàng trên như Gboard.",
        "Rung phím theo cách của VietTelex: mỗi mức cường độ rung cảm khác nhau rõ hơn. Thêm công tắc Rung theo hệ thống.",
        "Thêm các kiểu âm phím Gõ gỗ, Bàn phím cơ, Máy chữ, Bong bóng và Âm của máy, có tiếng riêng cho Dấu cách, Xóa và Nhập.",
    )),
    KeyboardRelease(39, "0.8.5", listOf(
        "Màn Cài đặt đổi sang màu trung tính, dễ đọc hơn. Thêm 7 theme bàn phím: Hồng đào, Trời xanh, Oải hương, Xanh lá dịu, Xám trung tính, Máy chữ cổ và Neon.",
        "Ô email gõ được tiếng Việt để tìm danh bạ theo tên (Sown → Sơn); địa chỉ email vẫn giữ đúng phím đã gõ.",
        "Vuốt Quay lại từ mép phải trên phím Xóa không còn xóa nhầm một ký tự.",
        "Khi bật Khôi phục phím khi âm tiết sai: từ tiếng Anh (office, message, posts), viết tắt in hoa (NAS, ASAP), tên biến (my_var), đơn vị (100W) và tên kèm chữ viết tắt (PhươngTH) được giữ đúng.",
    )),
    KeyboardRelease(38, "0.8.4", listOf(
        "Chạm vào khe giữa các phím, hay khoảng trống bên trái A và bên phải L, giờ được tính cho phím gần nhất như Gboard.",
    )),
    KeyboardRelease(37, "0.8.3", listOf(
        "Bảng ký tự khi giữ phím ở hàng đầu nay nổi hẳn lên trên bàn phím, không còn che hàng phím.",
        "Thêm công tắc Hiện ký hiệu nhỏ trên phím để ẩn số và ký hiệu nhỏ ở góc phím.",
        "Thêm công tắc Gộp emoji vào phím dấu phẩy; tắt đi để có phím emoji riêng.",
        "Ô địa chỉ web có phím / thay cho @. Giữ phím . để chọn .com, .vn, .net…",
    )),
    KeyboardRelease(36, "0.8.2", listOf(
        "Chọn theme trong Giao diện › Theme: 16 bảng màu gồm Kiểu iOS, Kiểu Gboard, Theo hình nền (Android 12+), Tương phản cao, Đen AMOLED, Nord, Dracula, Catppuccin và nhiều màu khác.",
        "Thêm công tắc Viền phím. Theme mặc định Theo bố cục giữ nguyên màu bạn đang dùng.",
    )),
    KeyboardRelease(35, "0.8.1", listOf(
        "Sao lưu và khôi phục trong Cài đặt: xuất cài đặt và từ điển cá nhân ra tệp, rồi nhập lại khi đổi máy hoặc cài lại.",
        "Tệp sao lưu không chứa từ đã học, bảng nhớ tạm, khóa API dịch hay nội dung đã gõ. Từ điển khi nhập được gộp, không xóa từ đang có.",
    )),
    KeyboardRelease(34, "0.8.0", listOf(
        "Đổi khóa ký ứng dụng để sao lưu được an toàn. Bản này cần gỡ bản cũ trước khi cài; cài đặt và từ điển cũ không được giữ lại.",
        "Telex và VNI kiểm tra chính tả như UniKey: từ tiếng Anh như class, website, micro không còn bị thêm dấu.",
        "Gõ được z sau nguyên âm (Ez, pizza, quiz), w đứng riêng thành ư (nhw → như), thuowr → thuở.",
        "Gõ lặp sau khi đã hủy dấu giữ nguyên chữ (asss → ass). Viết tắt có đ (đc, vnđ) không bị khôi phục về phím gốc.",
        "Sửa lỗi bàn phím đóng đột ngột khi gõ w sau một số nguyên âm.",
    )),
    KeyboardRelease(33, "0.7.8", listOf(
        "Xem tính năng mới và các bản sửa lỗi trong Cài đặt › Lịch sử cập nhật.",
        "Sau khi cập nhật, thẻ Có gì mới xuất hiện khi bạn mở Cài đặt.",
    )),
    KeyboardRelease(32, "0.7.7", listOf(
        "Chọn Tiếng nhẹ hoặc Tiếng trầm cho phím thường và phím Xóa trong Phản hồi bàn phím › Âm thanh.",
        "Nghe thử từng loại phím và chỉnh âm lượng ngay trong Cài đặt.",
    )),
    KeyboardRelease(31, "0.7.6", listOf(
        "Sửa cách đổi dấu mũ, dấu móc và dấu thanh trong từ đang gõ bằng Telex và VNI.",
        "Thêm tùy chọn Khôi phục phím khi âm tiết sai trong Lựa chọn ưu tiên › Tiếng Việt.",
    )),
    KeyboardRelease(30, "0.7.5", listOf(
        "Chọn bố cục Laban Key, iOS hoặc Gboard style trong Giao diện.",
        "Kéo chỉnh vị trí bàn phím trong mục Khoảng cách dưới bàn phím. Nút quả cầu giữ nguyên ở đáy.",
        "Chữ nổi khi gõ hiển thị phía trên phím.",
    )),
    KeyboardRelease(29, "0.7.4", listOf(
        "Thêm thanh chỉnh khoảng cách dưới bàn phím và bản xem trước trong Giao diện.",
        "Khi bật cả phím dấu phẩy và emoji, chạm để gõ dấu phẩy và giữ để mở bảng emoji.",
    )),
    KeyboardRelease(28, "0.7.3", listOf(
        "Tên ngôn ngữ đang dùng hiển thị giữa phím cách và cập nhật khi chuyển bằng phím quả cầu.",
    )),
    KeyboardRelease(27, "0.7.2", listOf(
        "Đổi tên ứng dụng thành TKeyboard và cập nhật biểu tượng chữ T.",
        "Cài đặt dùng bảng màu vàng kem ở chế độ sáng và hổ phách ở chế độ tối.",
    )),
    KeyboardRelease(26, "0.7.1", listOf(
        "Đưa Giao diện lên đầu nhóm Tùy chỉnh và sắp xếp lại các mục.",
        "Chữ nổi khi gõ có viền và tự đổi vị trí khi thiếu chỗ.",
    )),
    KeyboardRelease(25, "0.7.0", listOf(
        "Bản tungnt-keyboard đầu tiên có thể cài song song với Luma.",
    )),
)

internal fun updateHistory(installedVersion: Int): List<KeyboardRelease> =
    releases.filter { it.versionCode <= installedVersion }

internal fun unreadRelease(
    installedVersion: Int,
    seenVersion: Int?,
    wasUpdated: Boolean,
): KeyboardRelease? {
    val previousVersion = seenVersion ?: return null
    val hasUpdate = if (previousVersion == 0) wasUpdated else previousVersion < installedVersion
    return releases.firstOrNull { hasUpdate && it.versionCode == installedVersion }
}
