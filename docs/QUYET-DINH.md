# Sổ quyết định — ChickenGuitar

Mỗi mục: chọn gì · loại gì · vì sao · hệ quả phải chấp nhận.

**Luật:** sắp đổi một quyết định thì **đọc mục cũ trước**, viết mục mới nói rõ
thay thế mục nào, và **xoá đường cũ trong cùng commit**. Để lại nửa đường cũ
chính là cách rác sinh ra.

File này do Claude (vai điều phối) giữ. Agent làm nhiệm vụ **không ghi vào đây**.

---

## QĐ5 — Gõ lời ngay trên bản nhạc: thanh gõ cố định trên bàn phím (14/12/2026)

**Vấn đề.** Muốn viết lời phải mở hộp thoại Lời nhạc, gõ cả bài vào một ô chữ
mù, bấm OK rồi mới biết chữ nào rơi vào nốt nào. Chủ dự án giao 29/11: phải gõ
được lời ngay trên bản nhạc, chọn nốt rồi gõ, dấu cách nhảy sang nốt kế.

**Cách lời nhạc đang được lưu (đo trong mã, không suy diễn).**
- `TGLyric` giữ **một chuỗi chữ cho cả bè**, cộng `from` = số ô nhịp bắt đầu.
  **Không có ô chữ riêng cho từng nốt.**
- `getLyricBeats()` cắt chuỗi đó bằng **dấu cách** (`REGEX = " "`, sau khi đổi
  `\n`/`\r` thành dấu cách). Kết quả được **nhớ lại**, chỉ xoá khi
  `TGLyricImpl.update()` chạy (tức khi lời hoặc `from` đổi).
- `TGMeasureImpl.getLyricsByBeat()` (dòng 336-375) rải chữ thứ N vào **nốt thật
  thứ N** tính từ ô nhịp `from`: **bỏ qua dấu lặng** (`isRestBeat()`) và **bỏ qua
  nốt bị nối** (`lyric.isTiedBeat(beat)`).
- Hộp thoại cũ ghi nguyên chuỗi qua `TGSetTrackLyricsAction`
  (`TGLyricsDialogController.java:73-76`).

**Bốn hệ quả bắt buộc của cách lưu này:**
1. Dấu cách **luôn luôn** có nghĩa "xong chữ này, sang nốt sau" — một chữ không
   được chứa dấu cách.
2. Con trỏ phải nhảy tới **nốt thật** kế tiếp, không phải ô kế tiếp.
3. Một từ ngân qua nhiều nốt nối chỉ tốn **một** chữ — đúng như hát.
4. **Xoá hẳn một chữ ở giữa làm mọi chữ phía sau dồn lên một nốt.** Nên ô trống
   phải giữ bằng một chữ giữ chỗ, không được để mất.

**Đã chọn: phương án B — thanh gõ cố định ngay trên bàn phím.**
Một thanh nằm sát mép trên bàn phím mềm, chứa **một ô nhập chữ thật**
(`EditText`) hiện chữ của nốt đang chọn. Bản nhạc tự cuộn để nốt đang chọn luôn
nhìn thấy. Chạm vào nốt để chọn; **dấu cách = ghi chữ và nhảy sang nốt thật kế
tiếp**.

**Đã loại: phương án A — ô gõ dính ngay dưới nốt.** Sát ý "viết lên bản nhạc"
hơn, nhưng ô phải bay theo nốt: thêm một chỗ để sai, và ở mép màn hình thì ô bị
đẩy lệch hoặc bị bàn phím che.

**Rủi ro số 1: gõ tiếng Việt.** Bộ gõ Telex phải được quyền **sửa lại chữ vừa
gõ** (`mai` + `x` → `mãi`). Chặn phím thô là chữ ra không dấu. Nên **bắt buộc
dùng một `EditText` thật và để nó giữ `InputConnection`** — không được tự bắt
phím. App đã có sẵn một lỗi mất dấu khi nhập `.gp5`, không đẻ thêm cái thứ hai.

**Hệ quả phải chấp nhận.**
- Hiện **không có** `EditText` hay `InputMethodManager` nào trong `view/compose/`
  và `view/tablature/` — đây là vùng đất mới, không có mẫu sẵn để chép.
- **Giữ nguyên hộp thoại Lời nhạc** (chủ dự án chốt 29/11). Hai đường ghi vào
  **cùng một chuỗi** nên tự khớp nhau, không sinh luật thứ hai.
- **Không** tự cắt từ theo gạch nối. **Không** đụng vào lỗi mất 4 dòng lời khi
  nhập `.gp5`.

Trang mẫu đã chốt: https://claude.ai/artifact/Fvgdf4fb9XTcFi7JDtdCd1

## QĐ4 — Liên âm: vẽ lại bằng nốt nhạc, thêm liên hai, đưa liên 3 ra hàng trường độ (11/12/2026)

**Vấn đề.** Chủ dự án: *"cửa sổ chọn liên âm (tuplet) hiện tại phiên bản cũ do tôi
thiết kế khá xấu, icon thì tôi chụp hình rồi nhờ AI chuyển nên độ nét chưa đúng và
rõ (chỉ có icon liên 3 thì ok), về mặt nhạc lý thì chưa biết đúng không."*

**Đo được trước khi quyết (Claude, trên máy thật + mã nguồn):**

| Chỗ hỏng | Bằng chứng |
|---|---|
| `ic_tuplet_11/12/13.xml` **giống nhau từng byte** (md5 `8e07f426…`) | ba liên âm hiện chung một hình |
| Khổ hình từ 22×22 tới 582×244 | `ImageView` 75dp `fitCenter` nên hình bẹt bị thu nhỏ lại |
| Số liên âm trên ngoặc nhỏ tới mức không đọc nổi | ảnh chụp dialog trên Tab S10 FE |
| Nút `btn_cancel` ở đáy **không được đặt chữ** ở đâu cả | `view_division_type_dialog.xml` + controller không gọi `setText` |
| Tên tiếng Việt từng liên âm **có mà không hiện** | `action_set_duration_division_type_*` chỉ được gọi từ `res/menu/menu_duration.xml`, là mã chết (T80) |

**Nhạc lý: 11/11 tỉ lệ ĐÚNG.** Luật "mượn luỹ thừa 2 gần nhất ở dưới" (Gould,
*Behind Bars*): 3:2 · 5:4 6:4 7:4 · 9:8 → 13:8. `4:3` chủ dự án tự thêm cũng đúng
(liên bốn cho nhịp kép). **Không có gì phải sửa về tỉ lệ.**

**Đã chọn (chủ dự án, 11/12, sau khi xem trang mẫu):**

1. **Kiểu B — vẽ lại nốt nhạc**: liên 2…7 vẽ dầm + đầu nốt + ngoặc + số; **từ liên 9
   trở lên quay về kiểu số lớn** vì 9–13 đầu nốt dính vào nhau không đọc được.
2. **Thêm liên hai (2:3)** — bạn đôi của 4:3, dùng nhiều ở nhịp 6/8 và 9/8.
3. **Gọi tên: "liên ba, liên năm…"**, bỏ "chùm" và "chùm nốt". Thống nhất khắp app.
4. **Nút liên 3 vào hàng trường độ**, cạnh nút chấm dôi — cùng bản chất bật/tắt sửa
   nốt đang chọn. **Cửa sổ soạn rộng 336dp → 384dp** (8 ô × 48dp).

**Đã loại:**
- *Kiểu A — số lớn dưới ngoặc*: đọc được ở mọi cỡ nhưng chủ dự án thấy thiếu chất nhạc.
- *Đổi ô "1:1" thành "Bỏ liên âm"*: chủ dự án **không chọn**. Giữ nguyên ý nghĩa ô đó;
  chỉ dùng lại nhãn **đã có sẵn** trong app (`..._division_type_1`), chuyển theo từ
  vựng mới. **Không tự ý đặt tên mới cho ô này.**
- *Thu ô xuống 42dp để giữ 336dp*: phá luật nút tối thiểu 48dp của dự án.

**Hệ quả phải chấp nhận:** cửa sổ soạn rộng thêm 48dp, ngược chiều với T78 (thu gọn).
Chủ dự án đã xem con số và đồng ý.

**Một lỗi Claude tự gây rồi tự sửa:** trang mẫu bản đầu nói 10 hình "đen chết cứng
nên nền tối là đen trên đen". **Sai** — `grid_division_item.xml` có
`app:tint="?attr/colorOnSurface"` nên hình được nhuộm lúc chạy. Suy từ thuộc tính
thay vì đo trên máy, đúng lỗi đã bị cấm trong sổ ghi nhớ.

Trang mẫu: https://claude.ai/artifact/6rruCmKAAdXKkVTebh4wpd

## QĐ3 — Màn đăng nhập/đăng ký: thẻ gọn giữa màn hình (08/12/2026)

**Vấn đề:** trên Tab S10 FE nằm ngang (2304×1440), ô Email và nút "Đăng nhập"
kéo hết bề ngang màn hình. Chủ dự án nói thẳng: "thiết kế không giống ai".
Đo lại thì đúng: ô nhập dài 2304 điểm ảnh trong khi chỗ gõ chỉ chiếm vài phân
đầu, không app nào trên thị trường làm vậy.

**Đã chọn:** kiểu A — toàn bộ nội dung nằm trong một thẻ bề ngang tối đa
khoảng 430dp, đặt giữa màn hình. Áp cho cả `activity_login.xml` và
`activity_register.xml`.

**Đã loại:**
- Kiểu B (chia đôi: trái là mảng màu giới thiệu, phải là chỗ nhập) — chủ dự án
  thích kiểu này hơn về mặt nhìn, nhưng chọn A để đi nhanh. Lý do loại: B cần
  nuôi thêm bố cục riêng cho màn hẹp, tức ba màn hình phải trông coi thay vì một.
  **Nếu sau này quay lại B thì đọc mục này trước.**
- Kiểu C (giữ nguyên nền, chỉ bóp hẹp cột) — ít việc nhất nhưng vẫn trống trải.

**Hệ quả phải chấp nhận:** hai bên thẻ là khoảng trống trên màn hình rộng.
Đổi lại, cùng một thẻ đó chạy đúng trên điện thoại, máy tính bảng, cả hai chiều
xoay — chỉ phải chỉnh một lần.

**Ràng buộc bắt buộc khi làm:** `LoginActivity.kt` có 9 chỗ gọi tới các ô và nút
qua view binding; `RegisterActivity.kt` tương tự. Bố cục mới phải giữ **đủ** các
`android:id` cũ, thiếu một cái là app sập ngay khi mở màn. Phải đếm lại sau khi
sửa, không tin lời kể.

**Luật câu chữ:** không chữ nào trong hai màn này được nhắc tới "máy tính bảng"
hay bất kỳ loại máy nào. Chủ dự án nêu rõ: app không được tự đóng khung mình
thành app riêng cho một loại máy.

**Trang mẫu đã cho chủ dự án xem (giữ để sau này đối chiếu):**
https://claude.ai/artifact/JxH8fy71SyoQzkjQVgzPoK

## QĐ2 — Chiến lược giấy phép: sống chung với LGPL, cắt sạch AGPL (06/12/2026)

**Vấn đề.** Chủ dự án hỏi thẳng: *"nếu vậy kế hoạch marketing thương mại không
được sao?"* Câu hỏi nảy ra sau khi T94 phát hiện app không ghi công TuxGuitar.

**Sự thật đã kiểm, không phải phỏng đoán.** 1259 tệp `.java`, gói đã đổi tên từ
`org.herac.tuxguitar` sang `app.chickenguitar`, tệp như `TGSong.java` còn ghi
ngày tạo `23-nov-2005`. Đây là **bản rẽ nhánh thật** của TuxGuitar, tức tác phẩm
phái sinh, không phải chỉ gọi thư viện từ bên ngoài.

**Đã chốt — hai điều tách bạch:**

1. **LGPL-2.1 không cấm bán.** Được bán app, bán Premium, chạy quảng cáo, thu
   tiền trên Google Play. LGPL không nói gì về tiền. Cái nó đòi là **mã nguồn
   phần kế thừa** phải mở cho người dùng. Vì đây là bản rẽ nhánh nên phần phải
   mở gần như là toàn bộ mã hiện tại. **Chấp nhận.**
2. **AGPLv3 thì không sống chung được.** `itextpdf` 5.5.13 theo AGPLv3, đòi
   **toàn bộ** tác phẩm kết hợp mang AGPL, kể cả với người dùng qua mạng. Đây mới
   là thứ xung khắc thật với phát hành thương mại → **gỡ, thành T96**, ưu tiên
   trên cả T82/T83/T95.

**Đã loại:** đổi sang một thư viện PDF khác có giấy phép dễ chịu (Apache/MIT).
Vẫn là thêm một phụ thuộc, trong khi Android đã có sẵn `android.graphics.pdf.
PdfDocument` làm đúng việc đó, không giấy phép, không tốn dung lượng APK.

**Hệ quả phải chấp nhận:**

1. **Không giữ được độc quyền mã.** Người khác lấy mã, đổi tên, đăng store cũng
   được. Hào của dự án **không nằm ở mã**, mà ở bản dịch và từ vựng nhạc lý tiếng
   Việt, thương hiệu, kênh hỗ trợ, tài khoản và máy chủ. Ai định dựng kế hoạch
   kinh doanh dựa trên "mã là bí mật" thì sai ngay từ đầu.
2. **Phải thật sự mở mã khi phát hành** — kèm giấy phép LGPL. `NOTICE` và
   `LICENSE.LGPL-2.1` đã có từ T94, nhưng *đưa mã cho người dùng* là việc còn nợ.
3. Mọi phụ thuộc thêm vào về sau **phải soát giấy phép trước khi thêm**. Cấm
   AGPL và GPL; LGPL thì được nhưng kém hơn phương án không phụ thuộc.
4. **Claude không phải luật sư.** Trước ngày bật thu tiền thật, nên hỏi luật sư
   đúng hai chữ "LGPL" và "AGPL". Mục này là ghi chép kỹ thuật, không phải tư vấn
   pháp lý.

## QĐ1 — Lớp kính hộp thoại đi theo chế độ sáng/tối (28/11/2026)

**Vấn đề.** Tấm kính của hộp thoại là trong suốt, nên thứ nằm sau chữ chính là
tờ nhạc. T45a đổi tờ nhạc sang màu kem `#FFFBF5`, mà hai màu chữ
`text_color_white` / `title_text_color_white` là **trắng tuyệt đối, không có bản
`values-night`**. Kết quả đo được ở chế độ sáng:

| Tấm kính | Nền thật sau khi dán | Chữ trắng | Kết quả |
|---|---|---|---|
| `_20per` (33 hộp thoại) | rgb(255,251,246) | **1,03:1** | trượt |
| `_50per` | rgb(246,247,247) | **1,07:1** | trượt |
| `_80per` (xanh dương) | rgb(188,221,244) | **1,42:1** | trượt |
| `icon chip` | rgb(250,249,247) | **1,05:1** | trượt |
| `_deep` (đục 90%) | rgb(41,68,70) | 10,46:1 | đạt |

Ngưỡng tối thiểu của dự án và WCAG AA: **4,5:1**. Chế độ tối **không** bị
(8,6–14,3:1) — lỗi chỉ ở chế độ sáng.

**Đã chọn: kính và chữ đều đi theo chế độ.**
Chế độ sáng = thẻ sáng + chữ mực gỗ (`ebony`). Chế độ tối = kính gỗ + chữ ngà
(`ivory`), tức **giữ nguyên hiện trạng chế độ tối**. Chủ dự án chọn sau khi xem
trang mẫu: https://claude.ai/artifact/LkGjWH2gcTMdeX2ybRQXUE

Đo bản sửa: **14,56:1** (sáng) · **13,55:1** (tối).

**Vì sao chọn.** Bảng màu của dự án **đã định sẵn đúng hai màu cho việc này mà
chưa ai nối vào lớp kính**: `wood_light` = *"thẻ nổi trên nền sáng"*, `ebony` =
*"chữ trên nền sáng"*. Nên đây không phải một hướng mới, mà là dùng đúng cái
bảng màu T45a đã dựng.

**Đã loại:**

- **Kính tối ở cả hai chế độ, chữ trắng giữ nguyên** (đo được 6,69:1 — vẫn đạt,
  và là phương án ít sửa nhất). Loại vì: chọn chế độ sáng mà hộp thoại vẫn tối,
  và nó bỏ không dùng `wood_light` vốn được định nghĩa đúng cho việc này. Chủ dự
  án xem cả hai rồi chọn cái kia.
- **Tạo một tấm kính riêng cho hộp thoại rồi trỏ lại ~35 tệp layout**, giữ tấm
  kính cũ cho bàn phím/ngăn kéo. Loại vì nó sinh một tấm kính gần-trùng (đúng
  loại rác `app-intake` cấm) và vì 35 lần trỏ lại là 35 cơ hội sót một chỗ — mà
  sót ở đây là chữ vô hình, đúng loại lỗi câm dự án đã dính nhiều lần.

**Cách làm đã chốt:** cho **chính 5 tấm kính hiện có** một bản `drawable-night/`
(giữ nguyên hình dạng hôm nay) và viết bản sáng mới vào `drawable/`; đồng thời
thêm hai màu chữ vào `values-night/colors.xml` và đổi giá trị trong
`values/colors.xml` sang mực gỗ. **Không sửa một tệp layout nào** — 38 tệp hộp
thoại tự đúng theo.

**Hệ quả phải chấp nhận — đây là chỗ đắt nhất của quyết định này:**

1. **Tấm kính `_20per` KHÔNG chỉ dùng cho hộp thoại.** Nó còn là nền của
   `activity_tg.xml` (gốc màn hình), `view_main_drawer.xml` (ngăn kéo) và **từng
   phím của bàn phím số** (`view_tab_keyboard_modern/classic.xml`). Nên quyết
   định này **đổi cả ba chỗ đó theo**, không chỉ hộp thoại.
2. Đổi như vậy **chữa thêm** một lỗi cùng họ chưa ai báo: ở chế độ sáng, phím bàn
   phím số có nền rgb(255,251,246) và viền rgb(255,252,249) trên giấy kem
   rgb(255,251,246) — tức **không có ranh giới phím nào**.
3. **Nhưng nó cũng là rủi ro chính.** Con số trên phím là **ảnh**
   (`ic_keyboard_key_*_gray_24dp`), không phải chữ, và `drawable-night/` hiện chỉ
   có đúng một tệp (logo). T59 đã từng phải chữa chính chỗ này: ở chế độ tối là
   "12 con số màu mực đen trên 12 phím gỗ tối (~1,3:1)". Nếu T59 chữa bằng cách
   nhuộm ảnh sáng lên lúc chạy, thì **phím sáng + số sáng = vô hình lại**. Phải
   kiểm trên máy thật ở **cả hai** chế độ, và nếu vỡ thì chữa luôn trong nhiệm vụ
   này — vì chính thay đổi này gây ra.
4. Tên `rounded_dialog_bg_16dp_*` nay càng sai hơn (nó không chỉ là nền hộp
   thoại). **Không đổi tên trong nhiệm vụ này** — đổi tên là đụng 44 chỗ trỏ,
   không liên quan lỗi đang chữa. Ghi vào `TASKS.md` thành việc dọn riêng.
5. Hộp thoại đang mở **lúc** người dùng đổi chế độ sẽ giữ màu cũ (BẪY 41 — màu
   trong XML chỉ tra một lần lúc thổi layout). Hộp thoại mở **sau** đó thì đúng.
   Chấp nhận: hiếm, và chữa nó là phải thổi lại mọi hộp thoại đang mở.
