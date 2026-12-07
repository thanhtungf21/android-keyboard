# Đối chiếu nhập liệu với VietTelex (2026-12-07)

[VietTelex](https://github.com/ptrinh/VietTelex) (MIT) là dự án tham chiếu (xem [DEVELOPMENT](../DEVELOPMENT.md#tham-khảo-bộ-gõ-tiếng-việt)). Tài liệu này ghi những chỗ VietTelex xử lý nhập liệu tốt hơn TKeyboard và cách học theo. Chỉ học cách làm, không chép mã.

## Cách đo

- Lấy bộ kiểm thử `TelexCore/Tests/TelexCoreTests/Resources/telex_test_suite.csv` của VietTelex: 9.164 dòng, chia theo hành vi mong đợi.
- Một test JVM tạm (không commit) chạy `VietnameseComposer` của TKeyboard trên từng dòng. Chữ cái được đưa vào bộ gõ; ký tự khác (dấu cách, số, `_`, `.`, `'`…) chốt từ rồi giữ nguyên. Khi bật khôi phục, từ được chốt qua `foreignKeys()`, tức tùy chọn **Khôi phục phím khi âm tiết sai**.
- Harness đơn giản hơn của VietTelex: không có ngữ cảnh câu, không xử lý dấu nháy đơn trong từ.

## Kết quả

| Nhóm | Nghĩa | TK, khôi phục tắt (mặc định) | TK, khôi phục bật | VietTelex |
|---|---|---|---|---|
| `transform` | Từ Việt phải ra đúng dấu | 423/427 | 415/427 | 100% |
| `keep_as_typed` | Từ Anh không bị biến đổi phải giữ nguyên | 364/373 | 371/373 | 100% |
| `restore_raw` | Từ Anh bị biến đổi, khi chốt phải trả phím gốc | 3.929/7.251 (54%) | 6.415/7.251 (88,5%) | 98,9% |
| `cancel_keep_composed` | Phím đôi thoát dấu, giữ chữ đang hiện | 66/66 | 66/66 | 100% |
| `ambiguous_needs_context` | `is`, `as`, `of`… chỉ lật được nhờ ngữ cảnh tiếng Anh | 0/1.047 | 0/1.047 | 60% |

Hai ca `transform` "sai" (`hoas` → `hóa`, `thuyr` → `thủy`) là do kiểu đặt dấu, không phải lỗi. Mười ca sai còn lại là tên kèm chữ viết tắt in hoa (`PhuwowngTH`).

Với tiếng Việt, TKeyboard đã ngang VietTelex. Khoảng cách nằm ở **từ tiếng Anh**, kể cả khi bật khôi phục.

## 836 ca tiếng Anh còn sai khi bật khôi phục

| Nhóm lỗi | Số ca | Ví dụ (gõ → TK ra) |
|---|---|---|
| Phụ âm đôi bị nuốt một chữ | ~520 | `office` → ofice, `message` → mesage, `password` → pasword, `different` → diferent, `traffic` → trafic |
| Phím thanh ở xa bị huỷ, mất chữ | nằm trong nhóm trên | `posts` → pots, `costs` → cots, `lists` → lits, `basis` → bais, `uses` → ues |
| Ra âm tiết hợp lệ nên không khôi phục | ~290 | `more` → mỏe, `those` → thóe, `post` → pót, `keep` → kêp, `war` → ửa, `major` → mảo |
| Viết tắt in hoa | 8 | `OS` → Ó, `AWS` → Ắ, `ASAP` → ẤP, `WWDC` → WDC |
| Mã lệnh, đường dẫn, đơn vị | 17 | `MAX_SIZE` → MÃ_SIZE, `os.path` → ó.path, `/usr` → /ủ, `my_var` → my_vả, `100W` → 100Ư |
| Từ rút gọn | vài ca | `didn't` → đin't, `won't` → ươn't, `isn't` → ín't |
| Tên biến chữ hoa giữa từ | 2 (khi tắt khôi phục) | `MySQL` → MýQL, `DataDB` → ĐâtB |

## Cách VietTelex làm, và gợi ý cho TKeyboard

Xếp theo ảnh hưởng tới người gõ.

### 1. Phụ âm đôi và phím thanh huỷ ở xa (nhóm lớn nhất)

TKeyboard hiện không bao giờ khôi phục khi người dùng đã chủ động thoát dấu (`ss`, `ff`…), nên `office` thành `ofice`. VietTelex (`shouldRestoreRaw()`, ghi chú trong `docs/REGRESSION.md`) chia làm ba trường hợp:

- **Phím đôi kề nhau** (`tessted`, `gooogle`, `hoass`): giữ chữ đang hiện, vì đây có thể là thoát dấu có chủ ý.
- **Phím thanh huỷ ở xa** (`posts`, `costs`, `basis`): luôn trả phím gốc, không cần từ điển. Thoát dấu có chủ ý luôn là hai phím liền nhau.
- **Phím gốc có trong từ điển tiếng Anh nhỏ** (`office`, `message`, `class`): trả phím gốc. Từ điển thắng mọi luật.

Từ điển của VietTelex có 757 từ, sinh từ [google-10000-english](https://github.com/first20hours/google-10000-english). Chỉ lấy từ từ 5 chữ trở lên, vì từ ngắn dễ trùng tiếng Việt (`cos` = có, `max` = mã). Có thêm danh sách bảo vệ, ví dụ `won` = ươn, `worst` = ướt. Từ điển chỉ được tra lúc chốt từ, không làm chậm mỗi phím.

### 2. Từ Anh ra âm tiết Việt hợp lệ

`more` → mỏe, `those` → thóe là âm tiết hợp lệ về cấu trúc nên kiểm tra chính tả không bắt được. VietTelex dùng cùng từ điển ở trên. Đây là chính sách: từ Việt thật luôn thắng (`gif` vẫn ra gì).

### 3. Viết tắt in hoa, mã lệnh, đơn vị

- Chuỗi toàn chữ in hoa ra âm tiết hiếm (`NAS`, `AWS`, `OS`) thì trả phím gốc.
- Chữ đứng sau `_`, `.`, `/` trong cùng token, hoặc đơn vị ngay sau số (`100W`, `10kW`), gõ thô. TKeyboard mới làm điều này ở ô địa chỉ web (`urlLiteral`).
- Chữ hoa giữa từ sau chữ thường (`MySQL`, `DataDB`) là tên biến, gõ thô. Riêng tên kèm viết tắt (`PhuwowngTH` → PhươngTH) thì tách phần in hoa cuối ra.

### 4. Ngữ cảnh tiếng Anh

Trong câu đang là tiếng Anh, `is`, `as`, `of` được khôi phục. Thán từ (`ok`, `wow`, `hi`) chỉ được khôi phục khi câu đã là tiếng Anh, không tự mở chế độ tiếng Anh, vì người Việt hay mở câu bằng "ok", "wow". Rủi ro cao hơn các mục trên, nên làm sau.

### 5. Ngoài bộ gõ

| Tính năng VietTelex | TKeyboard hiện tại | Gợi ý |
|---|---|---|
| **EmailTokenGuard**: ô email vẫn gõ Telex (ô người nhận Gmail cũng là ô tìm danh bạ theo tên, ví dụ "Sơn"); khi gõ `@` hoặc `.` thì trả lại phím thô của token | Tắt Telex hoàn toàn ở ô email | Nên làm: nhỏ, sửa được ca tìm tên tiếng Việt |
| **EdgeTouch**: chạm ở dải cử chỉ mép màn hình chỉ chốt khi nhấc tay; bị huỷ (vuốt Quay lại) thì bỏ | Chữ chốt khi nhấc tay, nhưng ⌫ chạy ngay lúc chạm, nên vuốt Quay lại từ mép phải gần ⌫ có thể xoá một ký tự | Nên làm: nhỏ |
| **HitBias**: khe giữa dấu cách và `,`/`.` nghiêng về dấu cách, nhưng không bao giờ lấy điểm nằm trong khung phím dấu câu | Khe chia đôi theo khoảng cách (từ 0.8.4) | Cân nhắc nếu thấy hay bấm nhầm `,` |
| **AddTones**: chip "Thêm dấu" biến câu không dấu thành có dấu (Viterbi trên mô hình âm tiết), chỉ chạy khi người dùng bấm | Không có | Tính năng lớn, cần dữ liệu bigram |
| **SwipeDelete**: vuốt trên ⌫ để xoá theo từ, kiểu Gboard | Không thấy | Vừa |
| **AdjacentKeyFixer**: gợi ý trên thanh gợi ý khi phím thanh bị trượt (`casn` → cân) | Smart touch đoán lúc chạm (`TouchDecoder`) | Bổ sung cho nhau, làm sau |
| **EnglishAssist**: gợi ý và sửa chính tả từ tiếng Anh dài khi đang ở chế độ tiếng Việt | Không có | Làm sau |
| **ReEdit**: sửa lại dấu cho từ vừa gõ xong | Đã có (`reopenVietnamese`) | Không cần |

## Đã làm: mục 1 (2026-12-07)

- **Luật huỷ dấu thanh ở xa.** `VietnameseComposer.render` báo vị trí của mỗi lần thoát dấu, và báo việc thoát đó có phải phím đôi liền nhau không. Chỉ phím đôi liền nhau, `z`/`0` và thoát dấu mũ/móc mới được coi là có chủ ý. Dấu thanh bị huỷ bởi phím gõ xa hơn (`posts`, `costs`, `basis`) được trả phím gốc.
- **Danh sách từ tiếng Anh** `engine/EnglishWords.kt`: 519 từ lấy từ `EnglishCollisions` của VietTelex (MIT, ghi công ở `licenses/VIETTELEX-MIT.txt` và màn Nguồn và giấy phép). Đã bỏ các từ TKeyboard vốn giữ nguyên, các từ mà Telex ra một từ có trong `vi.tsv` (`cast` → cát, `rest` → rét, `these` → thế), và hai từ bỏ tay là `test` (tét) và `most` (mót). Trong danh sách thì trả phím gốc kể cả sau thoát dấu phím đôi (`office`) hay khi ra âm tiết hợp lệ (`more` → mỏe).
- **Phím thoát ở cuối từ giữ chữ đang hiện**, như VietTelex: `pass` → pas, `passs` → pass, `Miss` → Mis.
- Chỉ có tác dụng khi bật **Khôi phục phím khi âm tiết sai** (mặc định tắt). Khi tắt, kết quả không đổi.

| Nhóm (khôi phục bật) | Trước | Sau | VietTelex |
|---|---|---|---|
| `restore_raw` | 6.415/7.251 (88,5%) | **7.101/7.251 (97,9%)** | 98,9% |
| `cancel_keep_composed` | 66/66 | 66/66 | 100% |
| `keep_as_typed` | 371/373 | 371/373 | 100% |
| `transform` | 415/427 | 415/427 | 100% |
| `ambiguous_needs_context` | 0/1.047 | 37/1.047 | 60% |

`LexiconRestoreTest` gõ 10.344 từ của `vi.tsv` (11.059 lượt, dấu cuối từ và giữa từ) và kiểm rằng không từ nào bị trả về phím gốc, trừ 8 từ mượn nhiều âm tiết đã bị như vậy từ trước (`đôla`, `lênin`, `rôma`…).

## Đã làm: mục 2 (2026-12-07)

Cũng chỉ chạy khi bật **Khôi phục phím khi âm tiết sai**, chỉ với Telex, chỉ lúc chốt từ.

- **Viết tắt in hoa.** Token 2–3 phím toàn chữ in hoa, ra âm tiết hợp lệ nhưng hiếm, được trả phím gốc (`NAS`, `OS`, `AWS`, `NOW`). Nếu có dấu thanh thì phím dấu phải là phím cuối, còn dấu giữa từ là chính tả Việt (`USP` → ÚP). Bảng âm tiết thường gặp (`engine/CommonSyllables.kt`) gồm 359 âm tiết 1–2 chữ, Zipf ≥ 4 trong `vi.tsv`. Vì wordfreq không có từ một chữ, bảng thêm 16 âm tiết một chữ của VietTelex và 5 thán từ hay gõ khi chat (ủa, ừm, ối, ây, ới). Âm tiết chỉ có đ (`ĐU`) vẫn giữ. Danh sách đóng `ASAP ISP USSR WWDC WWF AAPL EEG EEK OOTD AWE` luôn trả phím gốc.
- **Dính mã lệnh.** `InputSession` đọc ký tự ngay trước phím đầu của từ (chỉ khi bật khôi phục). Sau `_`, hoặc sau `.`/`/` khi từ trước là chữ ASCII thường không phải âm tiết Việt, một từ chỉ có dấu thanh được trả phím gốc (`my_var`, `self.bar`). Từ có â ê ô ă ơ ư đ được giữ (`ok.đi`).
- **Đơn vị sau số.** Sau chữ số, ư do một mình phím `w` tạo (không gõ `u`) là đơn vị: `100W`, `10kW`. `5trăm`, `100đ` giữ nguyên.
- **Tên kèm chữ viết tắt.** Tên viết hoa chữ đầu, theo sau là 2–4 chữ in hoa, thì giữ phần tên tiếng Việt và giữ chữ viết tắt: `PhuwowngTH` → PhươngTH, `NguyeenXJ` → NguyênXJ, `DDinhNV` → ĐinhNV. Không áp cho viết tắt mã (`MaxID`, `PosURL`), cho phần tên có phím huỷ dấu, hay cho dấu mũ gõ cách phụ âm (`DataDB`: tên thật gõ `aa`, `ee`, `oo` liền nhau).

| Nhóm (khôi phục bật) | Sau mục 1 | Sau mục 2 | VietTelex |
|---|---|---|---|
| `restore_raw` | 7.101/7.251 (97,9%) | **7.113/7.251 (98,1%)** | 98,9% |
| `transform` | 415/427 | **424/427** | 100% |
| `keep_as_typed` | 371/373 | 371/373 | 100% |
| `cancel_keep_composed` | 66/66 | 66/66 | 100% |
| `ambiguous_needs_context` | 37/1.047 | 90/1.047 | 60% |

Đánh đổi: 118 âm tiết trong `vi.tsv` có Zipf dưới 4, gõ in hoa 2–3 phím, sẽ thành phím gốc (`VÒ` → VOF, `BÚ` → BUS, `MỲ` → MYF). VietTelex có cùng đánh đổi. Chưa làm: từ đứng trước dấu nối (`os.path`, `MAX_SIZE`, `is_valid`) và từ rút gọn (`didn't`), vì cần biết ký tự sau từ.

## Đã làm: mục 3 (2026-12-07)

- **Ô email** (`InputSession.emailLiteral`, chỉ Telex): Telex bật để tìm danh bạ theo tên (`Sown` → Sơn). Khác VietTelex (chỉ `@` và `.`), mọi phím không phải chữ đều trả từ đang gõ về phím gốc, vì `_`, `-`, `+` và số cũng là ký tự địa chỉ (`sown123@`, `nguyeen_vawn@`). Sau đó chữ trong cùng token gõ thẳng, giống ô URL. VNI vẫn tắt vì số là phím dấu.
- **⌫ ở mép** (`IosKeyboardView.inGestureBand`): dải lấy từ `systemGestureInsets` nên điều hướng 3 nút không bị ảnh hưởng. Trong dải, ⌫ chốt lúc nhấc tay; ACTION_CANCEL hoặc trượt quá `touchSlop` thì bỏ; giữ yên vẫn lặp. Các phím chữ vốn đã chốt lúc nhấc tay nên không cần đổi.

## Thứ tự đề xuất

1. ~~Luật phím thanh huỷ ở xa và từ điển tiếng Anh nhỏ dùng lúc chốt từ.~~ Đã làm, xem trên.
2. ~~Viết tắt in hoa, token mã lệnh, đơn vị sau số, tên kèm chữ viết tắt.~~ Đã làm, xem trên.
3. ~~EmailTokenGuard và EdgeTouch cho ⌫.~~ Đã làm, xem trên.
4. Cân nhắc bật mặc định **Khôi phục phím khi âm tiết sai** sau khi làm mục 1–2. Khi tắt, chỉ 54% ca tiếng Anh bị biến đổi được trả đúng.
5. Ngữ cảnh tiếng Anh, Thêm dấu, vuốt ⌫ xoá theo từ.
