# Sổ nhiệm vụ ChickenGuitar

Cập nhật: 06/12/2026. Chủ dự án bổ sung nhiệm vụ trong quá trình làm việc.
Claude giữ sổ này, giao việc cho tối đa **2 Agent** cùng lúc, và review kết quả
trước khi báo lại.

## Cách làm việc (chủ dự án chốt 29/11/2026)

**Phòng dev ba cấp: chủ dự án › Claude (quản lý) › các Agent.**
Chủ dự án **chỉ nói chuyện với Claude**. Claude không tự viết mã cho việc có
tầm vóc — Claude **viết brief, mở Agent, nghiệm thu trên máy thật, commit + đẩy,
rồi báo lại bằng tiếng Việt dễ hiểu**. Lý do chủ dự án nêu: token một phiên
không đủ cho cả sửa lỗi lẫn làm tính năng mới, và họ không chuyên dev nên
brief đi thẳng từ họ sang Agent sẽ thiếu.

Ngoại lệ duy nhất Claude tự làm: sửa một–hai dòng, đổi một chuỗi, cập nhật sổ
— mở Agent cho những việc đó còn tốn hơn chính việc. **Người soi không bao giờ
là Agent vừa viết.**

**Thứ tự ưu tiên (29/11):**

1. **Trải nghiệm SOẬN NHẠC** — chủ dự án đánh giá *"lỗi thời và kém xa các app
   khác"*, và: *"app soạn nhạc mà soạn nhạc là trở ngại thì thua rồi"*. Đây là
   thước đo thật của dự án, xếp trên mọi thứ khác.
2. **Việc BÊN TRONG app** — lỗi đang gặp và tính năng mới.
3. **Việc NGOÀI app** — trang Google Play, tài liệu, giấy tờ. **Làm sau.**

**Luật ngôn ngữ thường trực:** ưu tiên **Tiếng Việt > Anh > Trung**, ở mọi nơi
— trong app, trên Google Play, trong tài liệu, bất kỳ đâu.

---

## NỢ ĐANG CHỜ

**LUẬT:** một nhiệm vụ **chưa được coi là đóng** cho tới khi mọi món nợ của nó có
mặt trong danh sách này; **chữa xong một món thì xoá nó khỏi đây trong cùng
commit**. Đây là thứ **duy nhất** một phiên mới đọc để biết còn gì chưa làm —
đừng chôn nợ trong thân tệp (3.400 dòng, không ai đọc tới).

Gom ngày 29/11/2026 (T61) từ toàn bộ thân tệp + `ORIENT.md`. Mỗi món **đã kiểm
lại trên mã nguồn hoặc đối chiếu nhiệm vụ sau**; những món nhiệm vụ sau đã chữa
rồi thì **không chép vào đây**.

### Đang làm / việc tiếp theo — đọc bảng này TRƯỚC

Cập nhật 06/12/2026. Một phiên mới chỉ cần bảng này để biết đang đứng ở đâu.

| Việc | Trạng thái | Ghi chú |
|---|---|---|
| **T88** — thu bảng điều khiển Phát thành **đĩa nhạc 56dp có tam giác phát**, đập theo nhịp thật | **XONG 06/12**, đã kiểm trên máy thật | Chủ dự án xem trang mẫu 3 kiểu rồi **chọn kiểu A (đĩa than)**: https://claude.ai/artifact/TEdF8qDT47BEiexLpeGNq4 · Đã chốt: **chỉ nháy khi đang phát**, và **nháy theo tempo thật của ô nhịp đang trỏ** (`songTempo` × `speedPercent`), không theo chu kỳ cố định |
| **T92** — 105 chuỗi tiếng Việt bị bỏ trống | **XONG 06/12**, đã kiểm trong APK và trên máy thật | 98 dịch · 6 cố ý giữ nguyên · 1 khoá chết xoá. Kèm **sửa sai nhạc lý khoá Sol** và **xoá 2 chuỗi chết `about_dlg_*`** |
| **T94** — ghi công TuxGuitar (LGPL) | **XONG 06/12**, đã thấy dòng ghi công trên máy thật | Một dòng cuối màn Giới thiệu + `NOTICE` + `LICENSE.LGPL-2.1` (bản chính thức tải từ gnu.org, 501 dòng) |
| **T96** — gỡ hẳn `itextpdf` (AGPLv3), giữ xuất PDF | **XONG 06/12**, đã mở PDF ra xem tận mắt | **Thứ duy nhất đang thật sự chặn phát hành thương mại.** Xem QĐ2 trong `docs/QUYET-DINH.md`. Thay bằng `android.graphics.pdf.PdfDocument`, không thêm phụ thuộc |
| **T95** — chuỗi viết cứng | **XONG 07/12**, đã kiểm trong APK và trên máy thật | Thực tế **65** chuỗi chứ không phải 45, nhưng phần lớn **không nên dịch**. Đã xử lý **17 chuỗi layout + 5 mảnh ghép trong Java**. Còn ~20 chuỗi viết cứng khác trong `src/` — xem mục T95 phía dưới, **chưa mở** |
| **T122** — đăng nhập từ TRONG app xong, thẻ Tài khoản vẫn hiện "Chưa đăng nhập." | **XONG 11/12**, đã kiểm trên máy thật | Gốc: `setupAccountButtons()` đọc `getCurrentUser()` **một lần** trong `onFinishInflate`. `TGActivity` là `singleTask` nên `LoginActivity` chỉ đưa Activity cũ lên trước qua `onNewIntent` → ngăn kéo không được thổi lại. Sửa: thêm `refreshAccountSection()`, gọi ở `onNewIntent` **và** mỗi lần mở ngăn kéo. Đăng XUẤT vốn đúng vì nó dùng `FLAG_ACTIVITY_CLEAR_TASK` |
| **BẪY 63 — ngăn kéo CÓ bị thổi lại trong vài tình huống.** `TGDrawerManager.java:142` gọi `drawerView.removeAllViews()` mỗi lần đổi trang (Cài đặt, Nhạc cụ…), và `reloadThemeColors()` đi qua đúng đường đó khi đổi sáng/tối. Nên lỗi loại "giao diện ngăn kéo đứng ở trạng thái cũ" sẽ **lúc có lúc không**: đăng nhập xong ghé Cài đặt rồi quay lại là tự nhiên đúng. Đừng kết luận "hết lỗi" từ một lần thử như vậy | Ghi 11/12 (T122) | |
| **T123 (QĐ4)** — cửa sổ chọn liên âm xấu, hình chụp ảnh dò lại, nhạc lý chưa ai kiểm | **XONG 14/12**, đã bấm từng ô trên máy thật | **Nhạc lý: 11/11 tỉ lệ cũ ĐÚNG** (luật mượn luỹ thừa 2 gần nhất ở dưới). Đã thêm **liên hai 2:3**. Vẽ lại 12 hình cùng khung 24×24 (cũ: 22×22 → 582×244); **`ic_tuplet_11/12/13` vốn giống nhau TỪNG BYTE** nay là 3 hình khác nhau. Mỗi ô có tên tiếng Việt + tỉ lệ. Nút đáy vốn **bỏ trống**, nay ghi "Đóng". Từ vựng: bỏ "chùm", dùng **"liên"** (TU-NGU.md). Thêm **ô liên 3 vào hàng trường độ** cạnh chấm dôi, cửa sổ soạn 336 → **384dp**. **Sửa lần cuối 14/12 theo chủ dự án: BỎ HẾT CHỮ dưới hình, chỉ còn hình** — 12 ô vừa đủ 3×4, không phải cuộn. Tên ô giờ nằm ở **mẹo chạm-giữ** (`TooltipCompat`) + `contentDescription`; đã kiểm trên máy: nhấn giữ hiện "Liên ba 3:2". **Đừng bỏ hai thứ đó** — mất chữ mà mất cả chúng là ô câm hoàn toàn |
| **BẪY 64 — đánh chỉ số cứng vào `TGDivisionType.DIVISION_TYPES` là bẫy đã nổ một lần.** Chèn 2:3 vào giữa làm lệch **3 chỗ**, nặng nhất là `TGChangeDivisionTypeDurationAction` (mã SỐNG) bật nhầm liên hai thay vì liên ba. Nay có `TGDivisionType.TRIPLET` và `getDivisionType(int enters)` — **tra theo số nốt, đừng bao giờ tra theo thứ tự mảng** | Ghi 14/12 (T123) | |
| **BẪY 65 — `res/values-b+vi/strings.xml` trộn HAI cách mã hoá Unicode.** Có dòng viết kiểu tổ hợp (`u` + dấu huyền rời), có dòng viết kiểu dựng sẵn. **Tìm-thay theo chuỗi chữ tiếng Việt sẽ trượt một nửa số dòng mà không báo lỗi.** Phải thay theo TÊN KHOÁ | Ghi 14/12 (T123) | |
| **BẪY 66 — `android:clickable="true"` trên ô ảnh con sẽ NUỐT cú chạm của ô cha.** Trong lưới chọn liên âm, bấm vào hình không ăn, phải bấm vào chữ — lỗi có sẵn từ lâu, chỉ lộ ra khi đo trên máy. Đã bỏ khỏi ảnh và khai tường minh cho ô cha | Ghi 14/12 (T123) | |
| **T124 — gõ lời ngay trên bản nhạc (QĐ5, phương án B)** | **XONG 14/12**, đã đo trên máy | Thanh gõ cố định ở đáy, ô nhập chữ thật. Chạm nốt để chọn, **dấu cách = ghi chữ + nhảy sang nốt thật kế tiếp** (bỏ dấu lặng, bỏ nốt nối). Ô "Gõ lời" trong hàng *Thêm vào bản nhạc*, hộp thoại Lời nhạc cũ **giữ nguyên**. Ô trống giữ chỗ bằng **một từ rỗng** (hai dấu cách liền) nên không đổi định dạng tệp. Đã đo: 4 chữ rơi đúng 4 nốt, 5 dấu lặng liên ba bị bỏ qua, chạm lại nốt nạp đúng chữ cũ, Back thoát một lần bấm |
| **BẪY 67 — máy bảng của chủ dự án CÓ BÀN PHÍM CỨNG gắn liền.** Samsung Book Cover Keyboard Slim EF-DX720 (`dumpsys input`, Device 260/263), và `show_ime_with_hard_keyboard = 0` → **bàn phím mềm KHÔNG BAO GIỜ hiện trên máy này**. Mọi tính năng dựa vào bàn phím mềm phải đo lại với bàn phím cứng, và mọi phím đơn đều là phím thật người dùng gõ | Ghi 14/12 (T124) | |
| **BẪY 68 — `TGShortcutManager` bắt PHÍM ĐƠN không cần phím bổ trợ**, và chạy từ `TGActivity.onKeyDown`, tức là **mọi phím mà ô nhập chữ không nuốt đều rơi vào nó**. Đo thật: ô nhập rỗng rồi bấm Backspace thêm một cái → `TGDeleteNoteOrRestAction` **xoá luôn nốt nhạc**, người dùng đang nhìn ô chữ nên không biết. Cùng gốc: ESCAPE, TAB (chèn dấu lặng), DPAD, **phím số 0-9** (đổi ngăn bấm — gõ "Verse 1" là đổi cao độ nốt), chữ cái đơn T/L/G/A/Q. Đã chặn sạch ở đầu `handleKeyDown` khi chế độ gõ lời bật | Ghi 14/12 (T124) | Mọi chế độ nhập chữ MỚI đều phải chặn tương tự |
| **Nợ T124 — chạm vào nốt làm ô nhập MẤT TIÊU ĐIỂM.** Đo trên máy: chạm nốt → gõ phím cứng → không ăn; phải chạm vào ô nhập một lần nữa. Dòng chảy chính (gõ chữ → dấu cách → chữ tiếp) thì **giữ tiêu điểm đúng**, chỉ cú chạm chọn nốt mới mất | Hàng chờ, chưa mở | |
| **Nợ T124 — ESC không làm gì trong chế độ gõ lời.** Với người đặt tay trên bàn phím cứng, ESC là phím thoát tự nhiên nhất. Cho ESC = thoát chế độ tốn ~3 dòng, đặt ở `TGLyricBarView` (hành vi của chế độ), không phải ở `TGShortcutManager` | Chờ chủ dự án quyết | |
| **Telex/gõ dấu tiếng Việt trong chế độ gõ lời** | **CHỦ DỰ ÁN ĐÃ ĐO 14/12: ỔN** | Chủ dự án tự gõ trên máy và xác nhận chữ ra đúng dấu. Cách làm đã chứng minh được: một `EditText` thật giữ `InputConnection`, bắt dấu cách ở tầng VĂN BẢN (`TextWatcher`), tuyệt đối không bắt phím thô. **Mọi ô nhập chữ tiếng Việt sau này làm y hệt** |
| **T125 — ESC thoát chế độ gõ lời** | **XONG 14/12, ĐÃ ĐO · chủ dự án đã gõ lại tiếng Việt sau bản sửa: ỔN** | Bấm **MỘT** cái là thoát. Bắt ở `TGActivity.dispatchKeyEvent`, KHÔNG phải `onKeyDown` — xem BẪY 69 |
| **T126 — đĩa nhạc đập theo PHÁCH, không theo nốt đen** | **XONG 14/12, ĐÃ ĐO TRÊN MÁY** | Quay màn hình 8s, tách khung 60fps, đếm diện tích đĩa xanh: 4/4 → **500,0 ms** · 6/8 → **750,0 ms** (tempo ♩=120, cùng một bài). Trước bản sửa 6/8 cũng đập 500ms = 3 cái mỗi ô, sai cảm giác nhạc |
| **BẪY 69 — từ Android 15, ô nhập chữ TỰ NUỐT phím ESC.** `TextView.doKeyDown` có nhánh `KEYCODE_ESCAPE` khoá sau cờ `com.android.text.flags.escape_clears_focus`; cờ này **đang BẬT** trên máy chủ dự án (`adb shell device_config get text com.android.text.flags.escape_clears_focus` → `true`, Android 16). Đo thật: đặt ESC ở `Activity.onKeyDown` thì cú đầu bị ô chữ nuốt (nó tự bỏ tiêu điểm), phải bấm **hai** cái. Chuyển sang `Activity.dispatchKeyEvent` — chạy TRƯỚC cây view — thì một cái là xong | Ghi 14/12 (T125b) | Mọi phím thoát đặt cạnh ô nhập chữ đều phải bắt ở `dispatchKeyEvent`, không phải `onKeyDown` |
| **BẪY 70 — chạm vào đĩa nhạc lúc đang gập là MỞ BẢNG RA, không phải phát.** Hình ▶ trên đĩa chỉ là trạng thái, không phải nút. Muốn đo nhịp đập phải: bấm Phát ở bảng mở → rồi mới gập lại. `onCollapsedTouch` chỉ gọi `setCollapsed(false)` | Ghi 14/12 (T126) | |
| **BẪY 71 — `adb shell input keyevent` KHÔNG kiểm chứng được gõ tiếng Việt.** Bàn phím Samsung có 3 kiểu nhập phù hợp bàn phím cứng (English US / Tiếng Việt / 简体中文) và lệnh giả lập đi qua kiểu đang chọn, thường là English → ra chữ không dấu dù app hoàn toàn đúng. **Chỉ chủ dự án gõ tay mới kết luận được** | Ghi 14/12 (T125b) | |
| **T127 — chạy thử bản release sau khi gỡ iText** | **XONG 14/12, DỰNG ĐẠT** | `./gradlew :apk:bundleRelease` → **BUILD SUCCESSFUL in 2m 20s**, ra `ChickenGuitar-1.0.261214.1300-release.aab` (25,1 MB, 1427 mục, 2 tệp dex). R8 + rút gọn tài nguyên chạy đủ, **không một cảnh báo lớp thiếu nào**. Bản này **KHÔNG ĐƯỢC KÝ** (không có `keystore.properties`) → không cài được, nên **chưa ai chạy thử bản release trên máy** |
| **T127 — bằng chứng iText đã sạch** | Đã đo 14/12 | `mapping.txt`: **0** dấu vết `lowagie` / `itextpdf`. Không còn lệnh `import` iText nào trong mã nguồn (mọi chỗ khớp chỉ là **lời chú thích** kiểu "thay cho BaseColor của iText"). `apk/libs/` rỗng. 8 lớp `io.pdf.*` còn nguyên trong bản release, kể cả `PDFPainter` và `PDFSongWriterPlugin` |
| **T127 — 32/32 lớp trình cắm sống sót qua R8** | Đã đo 14/12 | Hệ thống trình cắm nạp lớp **bằng tên đọc từ tệp văn bản** `META-INF/services/…TGPlugin`, mà `proguard-rules.pro` **không có dòng keep nào** cho chúng. Đã đối chiếu từng tên với `mapping.txt`: **thiếu 0**. (R8 tự hiểu tệp dịch vụ.) Phải kiểm lại phép này mỗi lần thêm trình cắm mới |
| **BẪY 72 — tệp `META-INF/services/…TGPlugin` dùng xuống dòng kiểu Windows (CRLF)** | Ghi 14/12 (T127) | Đọc từng dòng bằng `while read` rồi `grep -F "$c -> "` sẽ **trượt 33/34 dòng** và báo động giả "R8 đã xoá hết trình cắm". Phải `tr -d '\r'` trước khi so. Cùng họ với BẪY 65 |
| **BẪY 73 — `usage.txt` của R8: dấu hai chấm cuối dòng đổi hẳn nghĩa** | Ghi 14/12 (T127) | Dòng **có** `:` = lớp CÒN GIỮ, chỉ bỏ bớt thành phần bên trong. Dòng **không có** `:` = lớp bị xoá hẳn. Đếm gộp hai loại sẽ ra "1769 lớp bị xoá" trong khi thực tế chỉ 358, và gần hết là `databinding`/`R` tự sinh |
| **T128 — dựng bản release CÓ KÝ** | **XONG 14/12, CHỮ KÝ ĐÃ ĐỐI CHIẾU** | Chủ dự án tự điền mật khẩu vào `keystore.properties` (Claude không đọc tệp đó). `assembleRelease` + `bundleRelease` → **BUILD SUCCESSFUL 57s**, có chạy `validateSigningRelease`. Ra APK 20,7 MB + AAB 25,2 MB (`1.0.261214.1330`). Vân tay SHA-256 **CB:5B:98:95:83:83:FE:F5…** — **trùng khít** bản `1.0.260820.0949` đã gửi Play, chủ thể `C=VN, ST=Binh Dinh, CN=Jay`. Tên khoá **JAY_01** (đọc từ `META-INF/JAY_01.RSA` của bản cũ, không cần mật khẩu). Đã xoá bản AAB không ký `1300` khỏi thư mục ra để khỏi nhầm |
| **BẪY 74 — ANDROID_ID đổi theo KHOÁ KÝ, nên bản release = một "thiết bị mới"** | Ghi 14/12 (T128) | App lấy mã thiết bị bằng `Settings.Secure.ANDROID_ID` (LoginActivity:120, TGActivity:382, LoginViewModel:132, PremiumFeatureManager:40). Từ Android 8, mã này **khác nhau giữa bản ký debug và bản ký release**. Đăng nhập trên bản release sẽ **ăn mất suất thiết bị thứ 2** (hiện 1/2). Chưa kiểm xem gỡ thiết bị trong hộp thoại quản lý có trả lại suất không |
| **BẪY 75 — không cài đè bản release lên bản debug được** | Ghi 14/12 (T128) | Bản đang cài trên máy chủ dự án có cờ `DEBUGGABLE`, ký bằng khoá debug. Cài bản release lên sẽ báo `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. Phải **gỡ hẳn app trước**, và gỡ là **mất dữ liệu trong app** (đăng nhập, cài đặt). 13 tệp `.cg` ở thư mục Tải về **không bị đụng** |
| **T128 — Android Studio ẩn menu Generate Signed Bundle / APK** | Đã tìm ra nguyên nhân 14/12 | Chủ dự án mở nhầm thư mục trên cùng `D:\01_PROJECTS\ChickenGuitar` — chỗ đó **không có `settings.gradle`**, hồ sơ `.idea` chỉ có một module rỗng, nên Android Studio không thấy module app → ẩn menu, **không báo lỗi gì**. Dự án Android thật ở `app\android\build-scripts\chickenguitar-android` (có `gradle.xml` liệt kê đủ 8 module kể cả `apk`). Nguyên nhân gốc: chủ dự án vừa dọn và đổi thư mục lưu dự án |
| **T129 — chạy thử bản release CÓ KÝ trên máy thật** | **XONG 14/12, ĐÃ ĐI HẾT LUỒNG** | Gỡ bản debug → cài APK release ký thật → đi hết: mở `.cg` (hợp âm + dấu nối vẽ đúng) · **xuất PDF 6 trang, lời nhạc đủ dấu tiếng Việt** · xuất `.gp5` rồi **mở lại**, giữ nguyên tiêu đề/hợp âm · phát nhạc (AudioTrack 44,1 kHz stereo từ đúng pid app, con trỏ chạy) · chế độ Soạn: nút liên 3 bấm có tác dụng (sáng lên), bảng công cụ hiện đủ hình · thanh Gõ lời báo đúng "Ô nhịp 1 · nốt 1" và chặn đúng dấu lặng · màn hình đăng nhập dựng đủ. **0 sự cố, 0 ClassNotFound/NoSuchMethod.** Đã gỡ release, cài lại debug `1.0.261214.1226`, xoá 2 tệp thử tự tạo, 13 tệp `.cg` còn nguyên |
| **T129 — danh sách định dạng xuất tự chứng minh trình cắm chạy** | Đã đo 14/12 | Hộp "Chọn định dạng tệp" trong bản release liệt kê đủ: ChickenGuitar 2.0 · TuxGuitar 2.0 · GP3 · GP4 · GP5 · LilyPond · PDF · ASCII · MIDI. Đây là bằng chứng **lúc chạy** (không chỉ lúc dựng) rằng R8 không xoá trình cắm nào |
| **Nợ mới — thẻ Tài khoản lặp dòng "Chưa đăng nhập."** | Thấy 14/12 (T129), chưa sửa | Khi chưa đăng nhập, thẻ hiện **hai dòng giống nhau**: một dòng thường, một dòng đậm. Nhiều khả năng ô email và ô trạng thái cùng rơi về một chuỗi dự phòng. Lỗi hình thức, không phải do R8 |
| **Nợ mới — biểu tượng "QUẢN LÝ THIẾT BỊ" hiện ô vuông rỗng** | Thấy 14/12 (T129), chưa sửa | Trong thẻ Tài khoản, mục này dùng một ký tự mà phông chữ không có glyph → hiện ô tofu `□`. Nên thay bằng hình vẽ trong `res/drawable` như các mục khác |
| **Nợ mới — lời nhạc trong PDF dính chữ** | Thấy 14/12 (T129), chưa đo gốc | Trang 1 bản xuất hiện `cuốntheo` liền nhau. Chưa rõ do dữ liệu nguồn hay do `PDFPainter` đặt hai chữ trùng toạ độ. Có từ trước, không phải do R8 |
| **T130 — thẻ Tài khoản hết hiện hai dòng "Chưa đăng nhập."** | **XONG 14/12, ĐÃ ĐO TRÊN MÁY** | Gốc: `TGMainDrawer.updateUserInfo()` nhánh khách gán **cùng chuỗi `main_drawer_guest`** cho cả `user_email_text` lẫn `account_type_text` (ô sau có `textStyle=bold` → một dòng thường, một dòng đậm). Sửa: nhánh khách ẩn `account_type_text`, nhánh đã đăng nhập đặt lại `VISIBLE` + chữ chờ `main_drawer_user_type_loading`. Đo: chưa đăng nhập còn **đúng một dòng**; đăng nhập ngay trong app (ngăn kéo KHÔNG dựng lại) → hiện **"Tài khoản thường"**; "Thiết bị: 1 / 2" không đổi; 0 sự cố |
| **Agent bổ sung một chỗ brief của Claude bỏ sót (T130)** | Ghi 14/12 | Nhánh `user != null` **không hề** đặt chữ cho `account_type_text` — nó chờ listener Firestore. Nếu chỉ bỏ `setText` ở nhánh khách thì ô sẽ **chớp lại chữ cũ** (ví dụ "Premium còn 30 ngày" của phiên trước) trong lúc chờ Firestore. Agent tự thêm chữ chờ để chặn |
| **LGPL — chủ dự án chốt 14/12: CÔNG KHAI kho GitHub hiện tại** | Đang làm | Kho `Thanhnguyen94-python/ChickenGuitarProject` đang **PRIVATE**. Đã quét: **không có khoá riêng nào** trong kho hay trong lịch sử. Ba thứ tìm thấy (khoá Firebase `AIza…`, khoá RevenueCat `goog_…`, mã AdMob `ca-app-pub-…`) đều là **định danh công khai theo thiết kế** và đã nằm sẵn trong APK phát hành. App đã ghi công đúng trong hộp Giới thiệu (`about_credits`, có hiện thật ở `view_about_dialog.xml:327`). Còn thiếu: **đường dẫn để người dùng lấy mã** + bật công khai |
| **T131 — địa chỉ mã nguồn trong hộp Giới thiệu (nghĩa vụ LGPL)** | **XONG 14/12, ĐÃ BẤM THỬ TRÊN MÁY** | Thêm `about_source_code` + `about_source_code_url` (Việt + Anh) và hai TextView cuối `view_about_dialog.xml`. Đo trên máy: chữ hiện đúng, **màu cam khớp hàng liên kết quyền riêng tư** (không ra xanh hệ thống), có gạch chân, **bấm mở trình duyệt tới đúng kho**. Trang mở ở trạng thái **chưa đăng nhập** → chứng minh kho thật sự công khai. GitHub tự nhận diện giấy phép, hiện "LGPL-2.1 license" |
| **Agent bác một tiền đề trong brief (T131)** | Ghi 14/12 | Tôi bảo dùng `autoLink="web"` và cấm Intent thủ công. Nhưng dự án **đã cố ý bác `autoLink`** từ T101-B/T45a: autoLink vẽ chữ theo `textColorLink` của theme và **bỏ qua `textColor` đặt trong layout**, làm liên kết thoát khỏi bảng màu gỗ/hổ phách. Agent tìm đường giữ cả hai: dùng `autoLink` nhưng đặt thẳng `textColorLink="?attr/colorSecondary"` → đúng màu mà **không phải sửa tệp Java** (giữ đúng phạm vi) |
| **Nợ LGPL — chưa đóng văn bản giấy phép vào app** | Thấy 14/12, chưa làm | LGPL §6 đòi **kèm một bản sao của chính giấy phép** cho người dùng, không chỉ đòi mã nguồn. Kiểm: `res/raw/` **không tồn tại**, không có tệp giấy phép nào trong APK. Hiện tạm ổn vì kho công khai có `LICENSE.LGPL-2.1`, nhưng chặt hơn là nhét vào app |
| **Nợ LGPL — `about_credits` ghi thiếu "or-later"** | Thấy 14/12, chưa sửa | Chuỗi cũ ghi `(LGPL-2.1)` trơn, giấy phép thật là **LGPL-2.1-or-later** — khác nhau về pháp lý. Agent tưởng phải sửa 25 tệp ngôn ngữ nên không đụng; **tôi đếm lại: chỉ có 2 tệp** (`values/` và `values-b+vi/`), nên sửa rất nhẹ |
| **THỨ TỰ LÀM VIỆC MỚI — chủ dự án chốt 14/12** | **Thay thế thứ tự 29/11** | **Bút BỊ HUỶ, không làm nữa.** Thứ tự còn lại: **(1) Ưu tiên 3 — đường phát hành · (2) nợ T124 · (3) Ưu tiên 2.** Ưu tiên 1 (soạn nhạc) coi như đóng: ba bước đầu đã xong, bước 4 huỷ |
| **T82** hộp thoại gọn · **T83** vẽ lại biểu đồ níu dây | Hàng chờ, chưa mở | |
| **T84** marketing / quảng cáo | Hàng chờ | **Không quảng cáo thật trên máy dev** |

### T88 — đo được gì trên máy thật (06/12)

| Phép thử | Kết quả |
|---|---|
| Bề rộng bảng trước / sau | **679×427 px không đổi** — nhánh `grip` mới trong `deckWidth()` không làm bảng rộng ra |
| Gập | ô view **147×147 px = 84×84dp**, đĩa vẽ 56dp ở giữa |
| Bản nhạc lấy lại chỗ | **~222.000 điểm ảnh đổi**, hiện thêm một khuông — bản vá `notifyScoreRelayout()` chạy |
| Chạm bản nhạc lúc khoá + đang gập | bảng **tự mở ra** (147 → 679 px) — lỗ hổng đã bịt |
| Hàng khoá T87b | bấm chữ trái → mở khoá; bấm chữ trạng thái phải → khoá lại; bấm giữa → gập. **Cả ba đúng** |
| Nhớ trạng thái | ra Xem rồi vào lại Phát → vẫn gập |
| Tắt hoạt ảnh toàn máy | **0/16 khung** có vòng thở (lúc bật: 14–22/40), nhạc vẫn chạy suốt |
| Nhịp đập có bám tempo? | Ở 25% (♩=18), giả thuyết “chu kỳ cố định 857ms” bị **bác** (tán mạc 0.970 ≈ ngẫu nhiên); ở 50% khớp nhất rơi vào **1702ms** so với 1714ms dự đoán |

**BA LẦN TÔI KẾT LUẬN SAI vì không kiểm “nhạc có đang chạy không” trước.** Nhạc hết bài thì tự dừng, đĩa ngừng đập — đúng thiết kế, nhưng nhìn giống hệt “tính năng hỏng”. **Luật: trước và sau mỗi đợt đo nhịp đập, phải chụp nút Phát để chứng minh nhạc chạy suốt đợt đó.**

**Phương pháp đo không dùng được:** `screencap` qua Wi-Fi chỉ được ~1 khung/570ms. Mọi phép khớp chu kỳ dưới ~1200ms đều bị chính nhịp chụp đánh lừa (luôn cho ra P ≈ 568ms). Muốn đo nhịp nhanh thì phải hạ tốc độ bài xuống trước, hoặc để mắt chủ dự án quyết.

### Nợ mới từ T88

| Món nợ | Vì sao |
|---|---|
| Nhịp đập tính theo **nốt đen**, nên bài nhịp **6/8** sẽ đập 3 lần mỗi ô thay vì 2 — đúng kỹ thuật, sai cảm giác nhạc. Bài test là 4/4 nên chưa lộ | T88, Claude tự soi |
| `notifyScoreRelayout()` là **vá**: bảng đẩy cho bản nhạc vẽ lại. Gốc đúng là `TGSongView` tự quan sát bố cục của bảng | T88 |
| Lúc mở, `contentDescription` chỉ có một nhãn cho cả bảng 5 nút + 2 thanh trượt — TalkBack chưa đủ dùng | T88 |

## T92 — XONG 06/12, 105 chuỗi tiếng Việt bị bỏ trống

**Tình trạng trước:** `values-b+vi/strings.xml` có 618 chuỗi sống, **105 chuỗi
bị comment rỗng**, và 15 khoá thiếu hẳn so với bản tiếng Anh. Mỗi chuỗi trống là
một chỗ app rơi về tiếng Anh — trái luật ngôn ngữ **Việt > Anh > Trung**.

**Đã làm:** 98 chuỗi dịch mới · 6 chuỗi **cố ý giữ nguyên, có ghi chú ngay trong
tệp** (`app_name`, `global_button_ok`, và 4 tên hiệu ứng âm thanh Chorus/Phaser/
Tremolo/Reverb — dịch ra tiếng Việt thì người dùng khó nhận ra hơn) · 1 khoá chết
`action_fix_voice` xoá (không tồn tại trong bản tiếng Anh) · `action_track_list`
được nối vào nút thanh công cụ. Còn 12 khoá cố ý không có bản Việt: 8 ký hiệu
cường độ `ppp…fff` (ký hiệu nhạc quốc tế), `app_version`, 2 khoá máy khách, và
`action_lyric` (bản tiếng Anh cũng đang tắt).

**Sửa sai nhạc lý, nằm ngoài 105 chuỗi nhưng bắt buộc phải sửa cùng lúc:**
`clef_dlg_clef_value_treble` đang ghi **"Âm bổng"**. Đó không phải tên một khoá
nhạc, mà là mô tả cao độ. Không thể đặt tên ba khoá còn lại (Fa, Đô) cho đúng mà
để khoá thứ tư sai, nên đã sửa thành **"Khoá Sol (treble)"**, cùng bộ với
"Khoá Fa (bass)" và "Khoá Đô (alto/tenor)".

**Cách tự kiểm (không phải nhìn mã):** `aapt2 dump resources` trên chính tệp APK
vừa dựng, rồi so **từng byte** giá trị `(vi)` của 100 chuỗi với bảng dịch, sau khi
chuẩn hoá NFC. Kết quả **100/100 khớp**. Đây là cách kiểm rẻ và chắc hơn chụp màn
hình từng hộp thoại, vì nó chứng minh chuỗi đã đi hết đường biên dịch tài nguyên.
Chụp màn hình vẫn cần, nhưng chỉ để soi **tràn chữ**, không phải để soi nội dung.

### Nợ mới từ T92

| Món nợ | Vì sao |
|---|---|
| **T94 — không ghi công TuxGuitar ở bất cứ đâu.** Màn "Giới thiệu" thật kết thúc bằng khẩu hiệu, không có một dòng nào nhắc dự án gốc. Trong kho **không có tệp LICENSE/NOTICE nào**. TuxGuitar là LGPL-2.1, bắt buộc ghi công. **Chặn phát hành.** | T92, Claude tự soi |
| **T95 — 45 chuỗi viết cứng trong `res/layout/*.xml`** (`android:text`/`contentDescription`/`hint` không qua `@string/`). Nguy hơn: một số là **tiếng Việt viết cứng** ("Đổi mật khẩu", "Quên mật khẩu?", "Lưu vào thư viện") → bản tiếng Anh sẽ hiện tiếng Việt | T92 |
| **Xung đột từ vựng `dải` ↔ `bè`.** `docs/TU-NGU.md` chốt **TGTrack = "Bè"**, cấm gọi "dải". Nhưng `strings.xml` gọi track là **"Dải"** ở 10+ chỗ, đồng thời gọi **voice** là **"Bè"**. Vậy "bè" đang chỉ hai thứ khác nhau. T92 **theo đúng cái đang chạy trong app** (track = Dải, voice = Bè) để app nhất quán với chính nó, và để chủ dự án quyết | T92 |
| `grace_dlg_fret_label` ghi **"Phím đàn:"**, trong khi `TU-NGU.md` chốt `fret` = **"Ngăn"** và cấm gọi "phím" | T92 |
| `action_set_duration_division_type` = **"Chùm ba"** dùng làm nhãn chung cho mọi loại chùm (3…13). Nhãn đúng phải là "Chùm nốt" | T92 |

## T96 — XONG 06/12, gỡ hẳn iText và chữa luôn lỗi mất dấu tiếng Việt

Xem QĐ2. `itextpdf` 5.5.13 theo **AGPLv3** là thứ duy nhất thật sự chặn phát hành
thương mại. Thay bằng `android.graphics.pdf.PdfDocument` + `Canvas`/`Paint`/`Path`
/`Typeface` — **không thêm phụ thuộc nào**, nên không sinh vấn đề giấy phép mới.

**Đo được trên máy thật (Tab S10 FE, bài thử 36 ô nhịp, có lời tiếng Việt):**

| Phép thử | Kết quả |
|---|---|
| iText còn trong mã nguồn | **0** (chỉ còn tên trong 3 dòng chú thích) |
| iText còn trong APK | **0 lần** trong cả 33 tệp `.dex`; `android/graphics/pdf/PdfDocument` thì có |
| Cỡ APK | 33,77 MB → **32,30 MB**, nhẹ đi **1,47 MB** (đo thật, không suy từ cỡ jar) |
| Số trang PDF | 6 trang, **bằng đúng bản cũ** |
| Bản nhạc có lộn ngược không | **Không.** Tiêu đề trên, số trang dưới phải, đúng chiều |
| Dấu tiếng Việt | **Đây là phần được nhất.** Xem bên dưới |
| Lệch vị trí so với bản cũ | **+1 đến +3 điểm** trên 80 đoạn chữ — chỉ là chênh lệch tự nhiên giữa hai bộ chữ |

**Bản cũ xuất PDF HỎNG mà chưa ai biết.** `PDFFont` ép bảng mã `BaseFont.CP1252`,
bảng này không có chỗ cho chữ Việt, nên iText **âm thầm bỏ hẳn** mọi ký tự nó
không mã hoá được. Đo trên cùng một bài:

- Tiêu đề: bản cũ ra `HOA N KHÔNG MÀU` (mất chữ "Ở") · bản mới `HOA NỞ KHÔNG MÀU`
- Lời: bản cũ ra `Ch là ni nh mãi ng / sau cuc tình ã / l.` · bản mới
  `Chỉ là nỗi nhớ mãi đứng / sau cuộc tình đã / lỡ.`

Tức là tính năng xuất PDF **vốn vô dụng với người dùng Việt**. Gỡ iText chữa luôn.

**Một lỗi tôi tự gây ra rồi tự bắt được.** Bản Agent giao đổi phép đo chữ sang quy
ước của `TGPainterImpl` (ascent **âm**, theo điểm). Quy ước đó đúng cho màn hình,
nhưng **bộ dàn trang bản in** đã được căn theo quy ước cũ của iText (ascent
**dương**). Hậu quả đo được: tiêu đề tụt lên `y = -3,2` tức **tràn khỏi mép giấy,
cắt mất dấu**, và tên hợp âm chui vào trong khung thế bấm (lệch −11,9). Đã sửa
bằng cách đảo dấu trong `getFMAscent()` và trả `getFMHeight()`/`getFMMiddleLine()`
về đúng công thức cũ. Sau khi sửa, tiêu đề nằm ở `y = 13,5` (bản cũ 9,5).

**BẪY 62 — cài lại APK là xoá phiên làm việc.** Lần so sánh đầu tiên của tôi **vô
giá trị**: sau khi `adb install -r` bản cũ, app mở lại thành bài trống "Chưa có
tên." ♩=120, nên bản PDF "cũ" tôi đem ra so chỉ là một trang giấy trắng. Suýt nữa
tôi kết luận bản cũ hỏng hoàn toàn. **Luật: sau mỗi lần cài lại, phải chụp thanh
tiêu đề để chứng minh đang mở đúng bài, trước khi đo bất cứ thứ gì.** Đây đúng là
luật tôi đã tự viết ở T88 mà vẫn sa vào lần nữa.

**Phụ thu:** xuất PDF **không bị trừ** vào giới hạn 3 lần lưu/ngày (đã đọc
`save_limit.xml` trước và sau: không đổi). Bỏ `getFMDescent()` vì không ai gọi.

### Nợ mới từ T96

| Món nợ | Vì sao |
|---|---|
| **Chưa thật sự mở mã nguồn cho người dùng.** LGPL đòi người cài app được lấy mã phần kế thừa. `NOTICE` + `LICENSE.LGPL-2.1` đã có, nhưng đường để người dùng **lấy mã** thì chưa | QĐ2 |
| Chưa chạy `assembleRelease` (ProGuard/R8) sau khi gỡ thư viện | T96 |
| `drawImage` trong `PDFPainter` vẫn là hàm rỗng như trước — PDF không có ảnh nào | T96, vốn có từ trước |

## T94 — ghi công TuxGuitar, CHẶN PHÁT HÀNH

Phát hiện trong lúc làm T92. Chuỗi `about_dlg_description` trong bản tiếng Anh ghi:
*"This project is inspired by and references the **ChickenGuitar** open source
project … Credits to the original **ChickenGuitar** developers"* — một phép đổi tên
hàng loạt TuxGuitar → ChickenGuitar đã **xoá mất tên dự án gốc** và biến câu ghi
công thành câu tự nhắc chính mình. Hai chuỗi này **không có nơi nào gọi tới** nên
đã xoá hẳn; nhưng vì thế **màn Giới thiệu thật không ghi công ai**.

**Chủ dự án chốt 06/12: một dòng cuối màn Giới thiệu + tệp NOTICE.** Đã làm:

- `about_credits` (en + vi) đặt ngay dưới khẩu hiệu trong `view_about_dialog.xml`,
  chữ 11sp màu `#777777` — đọc được nhưng không giành chỗ với phần giới thiệu.
- `NOTICE` ở gốc kho: nêu ChickenGuitar là **tác phẩm phái sinh của TuxGuitar**
  (LGPL-2.1-or-later), và liệt kê giấy phép của 7 nhóm thư viện bên thứ ba.
- `LICENSE.LGPL-2.1`: **toàn văn chính thức tải từ gnu.org**, không gõ lại từ trí
  nhớ. NOTICE trỏ đúng tên tệp này, không hứa suông.
- Đã kiểm trên máy thật: dòng ghi công hiện đủ, một dòng, không bị cắt chữ.

**NOTICE còn một mục phải sửa khi gỡ xong `itextpdf`** — hiện đang ghi trung thực
là iText 5.5.13 theo **AGPLv3**, không hợp với cách app định phát hành.

### Đã đóng từ 29/11 tới 06/12 — ĐỪNG mở lại, đừng làm lại

Đây là mục chữa đúng cái bệnh *"loanh quanh các việc lặp lại"* mà chủ dự án đã
nêu. Trước đây sổ dừng ở 29/11 nên mỗi phiên phải tự suy lại hàng đợi từ ký ức
và hay bắt tay vào việc đã xong. Lấy từ `git log`, không lấy từ ký ức.

T72 (số 8 dưới khoá Sol) · T74 (không nuốt chữ Việt khi lưu Guitar Pro) ·
T77 (cửa sổ công cụ nổi cho Soạn) · T78 (bỏ ép xoay ngang, thu thành viên thuốc) ·
T79 (thẻ Cần đàn) · T80 (thẻ "Công cụ" ba hàng) · T81 (gỡ thanh phụ
`toolbar_edit_actions`) · T85 (gỡ lưới công cụ nhấn-giữ, trả lại cử chỉ) ·
T86 + T86b (nhấn giữ → kéo ngang chọn ngăn → nhấc ngón đặt nốt, khuông hiện nốt
mờ theo thời gian thực) · T87a (chạm đúng ô nhịp khi bản nhạc đang nghiêng) ·
T90 (bỏ hẳn làm mờ nền sau hộp thoại) · T91 (sửa dịch sai tiêu đề hộp ô nhịp +
8 chuỗi Quạt dây) · T89 (gom 8 cổng chặn cử chỉ về **một bảng duy nhất**
`TGGestureTable`) · T93 (tự thêm đuôi tệp khi lưu) · T87b (nút mở khoá ở chế độ
Phát — hàng PLAY mượn hàng VIEW).

**Ba quyết định đã chốt, không đem ra bàn lại:**
- **Đĩa thu nhỏ GIỮ TAM GIÁC, không đổi sang hai sọc tạm dừng** dù đang phát (T88,
  06/12). Chủ dự án hỏi, nghe giải thích rồi chốt: *"bạn giải thích tôi thấy hợp lý
  nên không cần đổi hình tam giác nữa."* **Lý do phải nhớ:** chạm vào đĩa là **mở
  bảng điều khiển**, không phải dừng nhạc. Vẽ hai sọc là hứa một việc nó không làm.
  Trạng thái đang phát nói bằng **nhịp đập + vòng rãnh quay**, không bằng icon.
  Ai muốn đổi về sau thì phải đổi kèm: chạm lúc đó **dừng nhạc thật**.
- **Không phóng to khi đang phát nhạc.** Chủ dự án 06/12: *"không chạy được khi
  đang phát, hiện tại tôi thấy đang đúng rồi."*
- **Chữ Việt thiếu dấu trong các bài hát cũ là DỮ LIỆU CŨ SAI, không phải lỗi mã.**
  Chủ dự án đã nhắc hai lần. Một ảnh chụp bài cũ **không phải** bằng chứng có lỗi.

### Luật test từ 05/12 (BẪY 60)

Chỉ được test trên **`/sdcard/ChickenGuitar-Test/hoa nở không màu.cg`** (36 ô nhịp)
— bài duy nhất chủ dự án đã tự sửa xong chữ Việt. Thư mục
`/sdcard/Download/Zalo/ChickenGuitar_new/` (42 tệp) **cấm dùng**: dữ liệu chưa sửa.
13 tệp `.cg` trong `/sdcard/Download/` là **bất khả xâm phạm** — không đọc, không
ghi, không mở; đếm lại phải vẫn đúng 13.

### Nợ mới sinh từ T86b → T93 (chưa ai nhận)

| Món nợ | Từ đâu |
|---|---|
| `error.unsupported-format` hiện nguyên văn mã lỗi cho người dùng | T93 |
| Tiêu đề viết cứng trong `view_division_type_dialog.xml` | T91 |
| Mã chết: `TGMeasureCleanDialog.java`, `TGMeasureRemoveDialog.java` | T91 |
| `TGSongViewScaleGestureDetector.isInProgress()` chết từ T37 | T89 |
| Bộ lọc intent trong manifest chỉ khớp theo **đuôi tệp**, và **không có bộ dò nội dung** cho `.gp5/.gp4/.gp3` → xuất ra rồi app không nhận lại được | T93 |
| Hàng khoá 48dp tụt còn ~44dp trên màn 360dp | T87b |
| **Không có một test tự động nào** cho bảng cử chỉ T89 lẫn bản sửa T93 | T89, T93 |

### Đã soi lại hôm 06/12 trên mã nguồn — 4 món dưới đây VẪN CÒN ĐÚNG

Không phải tin sổ, mà đã grep: trang **Cài đặt** vẫn không ai tham chiếu
`TGPreferencesFragmentController`; `TGOpenDocumentAction` **vẫn** tự `new AlertDialog`
song song với `PremiumFeatureManager`; **`itextpdf` vẫn còn** trong
`apk/build.gradle:207-208`; **không module nào** khai `testImplementation`.

### Cao — người dùng gặp phải, hoặc đụng dữ liệu / tiền / tài khoản

| Món nợ | Từ đâu | Vì sao chưa làm / chặn ở đâu |
|---|---|---|
| Thư viện xuất PDF `itextpdf 5.5.13.3` mang giấy phép **AGPL** trong một app có bán gói trả phí | Tồn đọng kỹ thuật, `BRIEF.md` | **ĐÃ QUYẾT 29/11: bỏ hẳn `itextpdf`, chuyển sang thư viện không cần giấy phép.** Không mua giấy phép. Claude tự chọn thư viện thay thế, không hỏi lại. Làm cùng T5 (xuất PDF) |
| Trước khi phát hành phải kiểm lại **ba cờ của bản debug**: `FORCE_TEST_ADS=false`, giới hạn 3 lần lưu còn nguyên, Premium không tự mở | T42, T43 | Hai `BuildConfig.DEBUG` đang nới giới hạn lưu và mở Premium. Lọt lên bản release là mất tiền thật. Chưa có checklist chạy được, chỉ là ghi chú rải trong sổ |
| Đường Premium của người **đã đăng nhập** chưa ai kiểm nổi: đăng xuất, giới hạn 2 máy, `DEVICE_LIMIT_REACHED`, `DEVICE_DISABLED` | T30 | **HẾT CHẶN 29/11: máy thử và tài khoản Google của chủ dự án đã được cấp quyền kiểm thử trên Google Play.** Kiểm được rồi — không còn lý do hoãn |
| Nhập tệp `.gp5` **xoá lặng 4 dòng lời** (định dạng chứa 5 dòng, app lấy 1 rồi vứt 4). Mở ra lưu lại là mất vĩnh viễn, không báo gì | T12 | Đã kiểm còn đúng (`GP5InputStream.readLyrics`, vòng `for i<4` đọc rồi bỏ). Phải sửa từ tầng dữ liệu (`TGTrack` chứa **danh sách** `TGLyric`) + định dạng `.cg` → việc riêng, chưa mở |
| ~~nghi mất chữ Việt **hai dấu** khi nhập `.gp5`~~ — **ĐÃ ĐÓNG 06/12, KHÔNG PHẢI LỖI CỦA APP** | chủ dự án 28/11 | Đã đo bằng byte thật (xem mục T97 phía dưới). Chữ hai dấu **mất ngay trong tệp gốc**: bảng mã một byte của Guitar Pro không chứa Ợ nên chính Guitar Pro ghi dấu `?` (byte 63) vào đó. Không phần mềm nào đoán lại được. Nhánh đọc tệp cũ của app **đang chạy đúng** (ISO-8859-15), chữ một dấu còn nguyên — đã chụp ảnh máy thật |
| Lỗi đua nhau `TGTransportCache.getPlayBeat()` → hộp thoại "Error: TGBeat.countVoices() on a null object" đập vào mặt **giữa lúc đang phát nhạc** | T32, BẪY 17 | Đã kiểm: trong tệp **không có một chữ `synchronized` nào**. Bên trong lại chờ khoá của luồng phát → thêm một monitor nữa là công thức deadlock. Phải làm riêng, cẩn thận |
| Cuộn và phát tốn **19–20 ms/khung** (~50 fps), mốc dự án là 16 ms. `BRIEF.md`: tụt dưới 60 fps là **lỗi**, không phải "tạm chấp nhận" | T7c, ORIENT mục 4 | Mỗi bước cuộn vẽ lại ảnh đệm cả bản nhạc bằng Canvas phần mềm. Cách chữa đã nghĩ ra (ảnh đệm rộng hơn màn hình ~25%) nhưng tốn 12–18 MB và sai toạ độ một chút là **mất trắng bản nhạc** → phải là commit riêng, lùi được độc lập |
| Bỏ **làm mờ nền toàn màn hình** khi mở hộp thoại, và **đẩy hộp thoại "áp dụng tại chỗ" ra mép màn hình** để còn thấy bản nhạc | T21 (chủ dự án nêu 15/11) | Nằm im hai tuần vì bị gộp vào một đợt không bao giờ chạy. Đợt hộp thoại đang chạy (Agent khác) chỉ gộp kiểu kính — **phần đẩy ra mép vẫn còn nợ kể cả sau đợt đó** |
| Chữ trắng trên nền hổ phách ở chế độ tối: nút OK hộp Máy gõ nhịp **1,79:1** (BẪY 52) và thanh tab ngăn kéo `Tập tin`/`Tài khoản` ~**2,1:1** | T47, T58, T59 | Cả hai là nợ **có sẵn từ T45a**, không phải T47 gây ra. Cách chữa đã đo sẵn: một token `@color/onPrimary` (6,43:1 / 9,50:1). **Đừng** dùng `wood`/`ebony` — hỏng ở chế độ sáng |
| Xoá sạch lời trong hộp thoại **Lời nhạc** thì lời **vẫn còn** trên bản nhạc | T56 | Chưa truy ra gốc. Có từ trước T56 và không liên quan bố cục → việc riêng, chưa ai nhận |
| **Làm lại thao tác SOẠN NHẠC** — chủ dự án: *"lỗi thời và kém xa các app khác"*, *"app soạn nhạc mà soạn nhạc là trở ngại thì thua rồi"* | chủ dự án 29/11 | **ƯU TIÊN SỐ 1. ĐÃ CÓ PHƯƠNG ÁN 29/11**, bốn bước: (1) **chạm là ra nốt** — T69, đang làm; (2) **vuốt trên nốt để đổi ngăn**; (3) bảng công cụ lại gần chỗ soạn; (4) bút — **CHỦ DỰ ÁN HUỶ 14/12** (xem thứ tự mới ngay dưới bảng này). Chủ dự án chốt **bỏ hẳn soạn bằng cửa sổ bàn phím**, nhưng **chỉ được xoá bàn phím số (~785 dòng) trong ĐÚNG commit mà bước 2 lên sóng** — trước đó nó là đường duy nhất gõ thẳng một số ngăn cụ thể trên máy cảm ứng |
| **Bộ máy tính thế tay và số ngón tay** (T68) | Claude đề xuất 29/11, chủ dự án duyệt | **Đang làm, song song với T69.** Một cao độ trên guitar bấm được ở tới 6 chỗ → đoán từng nốt một (greedy) cho ra TAB đúng tone nhưng tay nhảy loạn, có khi không chơi nổi. Cách đúng, bốn dự án độc lập xác nhận (FretPath/MuseScore, guitar_dp, FretOPT, pima): **quy hoạch động trên (dây, ngăn, ngón, thế tay), chọn đường tốn sức ít nhất**. Tự viết, KHÔNG chép mã ai (FretPath là GPL-3.0, FretOPT vô giấy phép). Thuần logic, nằm ở `ChickenGuitar-lib` cạnh `TGHitTester`, có kiểm thử. **Luật cứng: ngăn do người dùng tự chọn thì máy không bao giờ được đổi.** Ngăn 0 (dây buông) luôn miễn phí, ngoài vòng thế tay |
| **Lưới công cụ ngữ cảnh phải có NÚT RIÊNG, để giải phóng cử chỉ nhấn giữ** | chủ dự án 29/11 | **ĐÃ ĐO: lưới KHÔNG chết, và chỉ có ĐÚNG HAI đường vào** — nhấn giữ bản nhạc (`TGSongViewGestureDetector.java:185`) và phím cứng `Shift+O` (`TGShortcutManager.kt:73`). **Không có một nút nào.** Trên máy bảng không bàn phím rời, nhấn giữ là **cửa duy nhất** tới ~50 lệnh soạn thảo chia 6 nhóm (bài hát · bè · ô nhịp · phách · trường độ · sắc thái). Nên **không được lấy nhấn giữ đi mà không mở cửa khác trước**. Chủ dự án: *"ưu tiên soạn nhạc… mode edit hiện nhiều công cụ không sao cả."* **Quyết: thêm nút mở lưới vào thanh công cụ chế độ Soạn** (thanh đó đã có sẵn ~7 nút) → nhấn giữ được giải phóng hoàn toàn cho việc đặt nốt. **Bỏ** đề xuất cũ "nhấn giữ chỗ trống = đặt nốt, nhấn giữ trên nốt = lưới" — một nút rõ ràng hơn một luật phải nhớ. Dọn sau, chưa làm: lưới có ~10 món trường độ **trùng** với vòng bán nguyệt |
| **Soạn lời NGAY TRÊN bản nhạc: chọn nốt rồi gõ lời** | chủ dự án 29/11 | Chủ dự án: *"cho phép người dùng soạn lời trực tiếp trên sheet nhạc chứ không nhất thiết mở hộp thoại… mà không biết lời đặt đúng không."* Hộp thoại Lời nhạc hiện là **một ô chữ mù** — gõ xong mới biết lời rơi vào nốt nào. Cách chuẩn của mọi app ký âm: chọn nốt → gõ → **dấu cách nhảy sang nốt kế**, **dấu gạch nối tách một từ ra nhiều nốt**. **Dính hai món nợ sẵn có:** (a) xoá sạch lời trong hộp thoại mà lời vẫn còn trên bản nhạc; (b) `.gp5` xoá lặng 4 dòng lời. **Hai rủi ro phải nêu trước:** (1) bàn phím mềm che mất bản nhạc → phải tự cuộn để nốt đang gõ luôn nằm trên bàn phím; (2) **gõ tiếng Việt Telex/VNI** — tuyệt đối không được chặn phím thô, phải đi qua input connection đúng cách, nếu không là mất dấu (app đã có sẵn một lỗi mất dấu khi nhập `.gp5`). **CHỦ DỰ ÁN CHỐT THÊM 29/11:** (a) **KHÔNG bỏ hộp thoại Lời nhạc** — nó đang làm tốt việc *dán cả đoạn lời rồi tự rải sang các nốt tiếp theo*, gõ từng từ cũng ổn. Việc mới là **THÊM** đường soạn trên bản nhạc, không thay thế. Dán trên bản nhạc cũng phải tự rải tiếp y như vậy → **dùng lại đúng đoạn mã tách âm tiết của hộp thoại**, không viết luật thứ hai. (b) **Có, phải bấm một nút để vào chế độ soạn lời** — nếu không thì chạm nốt nào bàn phím cũng bật lên, phá thao tác soạn nhạc. Nút này nằm cùng thanh công cụ Soạn với nút mở lưới |
| **CHẠM GIỮ rồi KÉO rồi mới buông — thay cho chạm một phát** | chủ dự án thử T69 trên máy thật, 29/11 | Chủ dự án dùng thử ngay sau khi T69 lên: *"tôi chạm ra nốt thật, nhưng **chạm đúng dòng kẻ cần thì rất khó**, tôi muốn chạm vào giữ và có thể di chuyển note theo luôn, khi nào buông tay mới đặt nốt."* Gốc vấn đề: **ngón tay che mất chỗ cần ngắm** — chạm một phát thì không sửa được, trúng hay trật biết ngay lúc đã muộn. Hạ tầng **đã có sẵn**: `TGNoteDragController` vẽ nốt mờ + vạch chỉ điểm + số ngăn gợi ý cho đường kéo-thả, chỉ cần cho nó khởi động từ một cú chạm lên bản nhạc thay vì từ vòng bán nguyệt. **Gộp luôn bước 2** (vuốt đổi ngăn) vào cùng một cử chỉ. **Vướng cần quyết: nhấn giữ hiện đang mở lưới công cụ ngữ cảnh** (`onLongPress` → `TGContextGridDialogController`). Đề xuất: nhấn giữ trên **chỗ trống** = đặt nốt, nhấn giữ trên **nốt đã có** = lưới công cụ — khớp sẵn với luật T69 (chạm trúng nốt thì không chèn đè). **Phải làm SAU T71**, vì buông tay xuống một phách đã có nốt sẽ dính đúng lỗi T71 đang sửa |
| **Bộ máy T68 không gán nổi ngón tay cho HỢP ÂM** | Claude tự soi 29/11, sau khi T68 báo xong | **Giới hạn thiết kế, không phải lỗi chỉnh số.** `TGFingeringPlanner.java:432` suy ngón bằng đúng một công thức `ngón = ngăn − thế tay + 1`, nên **mọi nốt cùng ngăn luôn ra cùng một ngón**. Hợp âm Mi trưởng ra `0-2-2-1-0-0` (đúng thế bấm) nhưng ngón là **2-2-1**, trong khi người chơi thật dùng **2-3-1** — một ngón không bấm hai dây khác nhau ở thế mở. Giai điệu một bè thì công thức này ĐÚNG; chỉ hợp âm mới sai. **Chặn trực tiếp cửa sổ thế bấm khi phát nhạc** (ảnh tham khảo của chủ dự án có ①②③④ mỗi ngón một dây). Cách chữa đã nghĩ ra: thêm **một lượt gán ngón riêng sau khi quy hoạch động chọn xong vị trí** — xếp ngón khác nhau cho các dây khác nhau ở cùng ngăn, trừ khi thật sự là hợp âm chặn. Không phải sửa lõi |
| ~~Khuông 5 dòng vẽ nhạc guitar thấp hơn quy ước một quãng tám~~ → **SAI, ĐÃ BÁC BỎ 29/11. Chỉ thiếu con số 8, đã vẽ xong (T70)** | chủ dự án nêu, T68 phân tích SAI, T70 bác bỏ bằng đo đạc | **Ghi lại để không ai kết luận nhầm lần nữa.** T68 nói bậc 0 = dòng kẻ dưới cùng → kết luận app vẽ thấp một quãng tám. **Sai.** Công thức vẽ thật: `y = đỉnh khuông + bậc × nửa-khoảng-dòng + nửa-khoảng-dòng`, nên **bậc −1 = dòng kẻ TRÊN cùng, bậc 7 = dòng dưới cùng**. Dây 1 buông (Mi, MIDI 64) → bậc 0 = **KHE TRÊN CÙNG**, đọc thành Mi quãng 5 trong khi tiếng thật là Mi quãng 4 → **app đã vẽ đúng quy ước guitar từ đầu**. Chứng cứ độc lập: bộ xuất LilyPond (`LilypondOutputStream.java:452`) **vốn đã** ghi `treble_8`/`bass_8`. Thứ duy nhất thiếu là **hình con số 8**, T70 đã vẽ (2 tệp, thuần vẽ, không đổi dữ liệu, so pixel: chỉ 699 điểm ảnh đổi, đúng vùng con số 8). **Bài học: đừng suy vị trí nốt từ hằng số khoá, hãy đo công thức vẽ.** |
| **Mọi dòng kẻ khuông nhạc và TAB đều bị NGHIÊNG** (bên phải cao hơn bên trái) | T70 phát hiện 29/11, người quản lý tự nhìn thấy trên ảnh cắt | Thấy rõ trên `scratchpad/t70/crop_clef_after.png`: năm dòng kẻ khuông nhạc **không nằm ngang**. Không liên quan T70 (có cả trước khi sửa). **NHIỀU KHẢ NĂNG KHÔNG PHẢI LỖI:** một ảnh cắt khác chụp cùng ngày (`scratchpad/t71/D7-crop.png`) cho dòng kẻ **thẳng bình thường**. Nghi là chuyện của riêng ảnh cắt kia. Vẫn để trong sổ ở mức **thấp**, ai rảnh thì liếc lại trên máy — phải nhìn tận mắt trên máy, hoặc đo toạ độ hai đầu một dòng kẻ. Nếu là lỗi vẽ thật thì nó ảnh hưởng cả bản in PDF |
| **Bè khoá Fa cũng thiếu số 8** | T70 báo, chưa sửa | Khoá Fa cũng ghi cao hơn tiếng thật một quãng tám (`offset 18`), LilyPond đã ghi `bass_8`. Với **bass guitar** thì đúng quy ước, chỉ thiếu hình số 8. Với bè khoá Fa **không phải bass** thì là lệch thật. Cần quyết định riêng, T70 cố ý không đụng |
| **Cửa sổ thế bấm hiện khi phát nhạc** — cần đàn kèm số ngón, chạy theo nốt đang vang | chủ dự án 29/11 | Chưa mở. **Dùng chung bộ máy T68** — đây là lý do T68 bắt buộc trả về **số ngón tay và số thế tay ngay từ ngày đầu**, dù chưa ai hiển thị: thêm sau thì phải viết lại lõi. Hạ tầng đã có: `FretboardView` (518 dòng, vẽ+bấm được, đang dùng ở hộp thoại hợp âm) và `TGChordPlaybackOverlayPanel` (354 dòng, tấm phủ lúc phát nhạc). **Vẽ cần đàn phẳng, KHÔNG làm bàn tay 3D** — app đang nợ 19–20 ms/khung. **Tính trước một lần lúc mở bài, lúc phát chỉ tra bảng**, không tính trong lúc vẽ |
| **Nút chuyển ngôn ngữ ngay trong app** | chủ dự án 29/11 | Việc mới. App đã có 24 bộ chuỗi nhưng người dùng **không có đường đổi**, phải đổi ngôn ngữ cả máy. Liên quan: trang **Cài đặt không có đường vào** (mức Vừa) — nên làm cùng một đợt |
| Trang giới thiệu CH Play **thiếu tiếng Việt và tiếng Trung** (`fastlane/` chỉ có 6 thứ tiếng châu Âu: de, en-US, es, fr, it, pl) | `BRIEF.md` 28/11 | **LUẬT NGÔN NGỮ 29/11: ưu tiên Tiếng Việt > Anh > Trung, ở MỌI nơi** (trong app, Google Play, tài liệu). Chủ dự án: *"tôi không cần biết trước đây có bao nhiêu ngôn ngữ"* — cứ áp luật mới. Việc **ngoài app**, làm sau |
| Lệch giữa lời trên store ("LƯU TRỮ KHÔNG GIỚI HẠN") và mã đang chặn **3 lần lưu mỗi ngày** | `BRIEF.md` | **ĐÃ QUYẾT 29/11: giữ nguyên 3 lần/ngày, CỐ Ý**, để thúc người dùng nâng cấp. **Không ai được nới `SaveLimitManager`.** Việc cần làm là **sửa lời trên store cho khớp**, không phải ngược lại — việc **ngoài app**, làm sau |

### Vừa — xấu, khó dùng, hoặc nợ kỹ thuật sẽ đắt dần

| Món nợ | Từ đâu | Vì sao chưa làm / chặn ở đâu |
|---|---|---|
| Còn **10 tệp hộp thoại / 18 ô vuông đánh dấu** (`CheckBox`) thay vì công tắc gạt: Chế độ phát (2), Nhịp lặp (8), khoá nhạc, hoá biểu, số chỉ nhịp, cảm giác chùm ba, nốt hoa mỹ, sao chép ô nhịp | `CLAUDE.md` ("không dựng giao diện kiểu desktop"), T11 | Đã đếm lại: `dialog_view_options` **đã hết** (T14 đổi 6 ô sang công tắc). Một tệp trong số còn lại thuộc trang sửa kênh đã chết (BẪY 31) nên rẻ hơn 10 tệp | **Chuẩn công tắc đã đổi sau BẪY 54 (29/11): KHÔNG dùng `scaleX/scaleY` — cỡ nhỏ nay lấy từ dimen `mtrl_switch_*` đã ghi đè sẵn, cứ dùng `@style/TGDialogSwitch` là đúng.**
| Nhóm `TGOpen*DialogAction` **không bị cổng chế độ chặn** | ORIENT mục 3 | Ở chế độ Xem vẫn mở được hộp thoại sửa, điền xong bấm OK mới bị từ chối — một đường cùng vô ích |
| **Hai cổng Premium song song**: `TGOpenDocumentAction` tự dựng hộp thoại mời nâng cấp riêng thay vì đi qua `PremiumFeatureManager` | T30 | Đã kiểm còn đúng (tệp tự `new AlertDialog`). Đúng loại "danh sách thứ hai" mà `CLAUDE.md` cấm |
| Tên tiếng MIDI chỉ là con số `Tiếng #0 … #127`, không phải "Acoustic Guitar" | T43 mục 1 | `MidiPlayer.getInstruments()` trả mảng **rỗng**; `createInstrumentPrograms()` dựng danh sách rỗng chứ không rơi về `createUnamedPrograms()` (nhánh đó chỉ chạy khi `null`). Chỗ cần sửa đã chỉ rõ |
| Bật **solo** cho một bè rồi **đổi tên** bè đó thì solo tự tắt | T43 mục 4 | Chưa rõ do `TGSetTrackSoloAction` hay do đường đổi tên ghi thẳng `track.setName()` + `updateSong()`. Cần dựng lại trên máy |
| **Cường độ nốt đặt được nhưng không đọc lại được ở đâu** | T41 việc 3, T43 mục 7, BẪY 31 | `TGVelocityMenu` là chỗ duy nhất hiện cường độ đang chọn, mà cả 10 trình đơn Ngăn kéo là **mã chết** (không ai gọi `fillListView`) |
| Trang **Cài đặt** không có đường vào | BẪY 44, T59b | Đã kiểm: `TGPreferencesFragmentController` **không ai tham chiếu**. Nó khoá luôn đường đổi bảng mã GP5 (xem mức Cao) và mọi tuỳ chọn khác |
| Hộp **Phím tắt** vẫn là danh sách **viết tay** nên đã lạc hậu từ T41 | T57 việc 4 | Phải **suy ra** từ `TGActionConfigMap` / `TGActionInstaller`, không được liệt kê tay. Hết lượt dùng trong tuần — cố ý không làm dở |
| Bảng điều khiển Phát rộng ~356 dp, **chưa thử trên điện thoại 360 dp**; và vào chế độ Phát mà chưa bấm phát thì bản nhạc **không tự cuộn** tới chỗ đang xem | T31, T55 | Chỉ thử trên tablet. Ngưỡng "bản che quá nửa khung nhìn thì thôi né" cũng chưa ai đo ở màn hẹp |
| Giới hạn nghiêng phối cảnh `TGDepthPrefs.MIN_RIGHT_SCALE = 0.65f` **viết cứng**, không biết bản nhạc đang phóng bao nhiêu | T34 | Phải tính theo khoảng cách dòng kẻ hiện tại (sàn 14 px, thoải mái 19 px). Định làm kèm T33 — **T33 bị bỏ thì vẫn phải làm**, vì nó sai ở phối cảnh đang có |
| Mấy chỗ còn **kiểu desktop**: `Spinner` số chỉ nhịp (Máy gõ nhịp), `Spinner` nhịp độ (Đổi nhịp độ), ô chọn số "Thêm ô nhịp"; và **chưa có tap tempo thật** | T56, T57, T57b | `CLAUDE.md` bảo thay bằng chạm/thanh trượt. Chỗ đúng của tap tempo là hộp Đổi nhịp độ |
| Hàng **"Side Stick" trong hộp Máy gõ nhịp bị nút OK đè lên** | T62 | Có từ trước T62; Agent thấy khi làm bố cục nhưng ngoài phạm vi. Chưa ai dựng lại để đo |
| Hai nhãn trơn trong **Tuỳ chọn hiển thị** còn 14sp, lệch nhãn công tắc 15sp (`option_perspective_strength_label`, nhãn vòng chọn nốt) | T62 | Việc nhỏ, gộp vào đợt hộp thoại sau |
| Hộp **Phím tắt**: còn lẫn "**Xóa**" và "**Xoá**" giữa các chuỗi | T64, 29/11 | Hai lỗi nặng hơn đã sửa ở T65 ("Đặt ngăn", "Mở menu Xem"). Còn lại là chuyện thống nhất một cách viết trên toàn bộ tệp chuỗi, nên gom vào một lượt riêng |
| **Test chưa bao giờ chạy** (4 module có `src/test/` mà không module nào khai `testImplementation`/junit) và `lint.xml` **rỗng**, chưa từng có cổng chặn lint | Tồn đọng kỹ thuật | Chưa ai mở việc. Test không biên dịch được thì coi như không tồn tại |
| **Ô nhập ở màn Đăng nhập/Đăng ký giữ nền TRẮNG ở chế độ tối** nên chói mắt và lệch hẳn với thẻ nền nâu quanh nó | QĐ3, chủ dự án đo trên máy thật 08/12/2026 | Lỗi có sẵn, **không sửa trong QĐ3**. Gốc: `LoginEditTextStyle` trong `values/styles.xml` viết cứng `boxBackgroundColor="#FFFFFF"` (và `android:textColorHint="#49454F"`). Cách sửa đúng là cho nền ô **đi theo chế độ** (thêm màu nền ô ở `values/colors.xml` + `values-night/colors.xml`, bỏ mã màu cứng trong style), rồi màu mực `login_input_ink` cũng phải đổi theo cho đủ tương phản. Đụng vào style dùng chung nên phải đo lại cả hai chế độ trên máy thật trước khi nhận là xong |

### Thấp — dọn dẹp, chưa ai thấy

| Món nợ | Từ đâu | Vì sao chưa làm / chặn ở đâu |
|---|---|---|
| Xoá 6 tài nguyên chết (`modern_edittext_bg`, `cg_arrow_u_up_left`/`_right`, `ic_delete_note_24dp_organe`, `ic_volume_up_white_24dp_orange`, `ic_pause_circle_outline_white_32dp`) + chuỗi `metronome_status*` | T45b, T57b | Đã kiểm lại: grep trong `res/layout` và `src` ra **0 chỗ dùng** cho cả sáu. Để một việc dọn riêng, không tô lại màu cho chúng |
| Đổi tên `rounded_dialog_bg_16dp_*` cho đúng bản chất (**44 chỗ trỏ**) | QĐ1 mục 4, T47 | Tên đã sai: mấy tấm kính đó còn là nền gốc màn hình, ngăn kéo và từng phím bàn phím số. Đổi tên không liên quan lỗi đang chữa nên cố ý hoãn |
| 9 ảnh PNG đáng lẽ là vector (`tunning_image`, `string_count_image`, `sample_song`, `bass_guitar_image`…) — **không đổi màu theo chế độ sáng/tối** | T58 | Đổi thì **phải thêm `android:tint`** như các vector anh em (bài học đã trả giá hai lần) |
| Sửa tài liệu cho khớp sự thật: "**8 ngôn ngữ**" trong `README.md` (thư mục cha) và `CLAUDE.md` — thật ra store có **6**, trong app có **24**; và mấy chỗ còn ghi khoá ký release là `debug.keystore` | `BRIEF.md`, ORIENT, Tồn đọng kỹ thuật | Đã kiểm: `fastlane/metadata/android/` đúng 6 thư mục, và `apk/build.gradle` **từ 23/11 đã đọc khoá từ `keystore.properties`**, không ký bằng `debug.keystore` nữa — tài liệu lạc hậu. Ba tệp đó thuộc **Claude điều phối**, Agent nhiệm vụ không ghi |
| `doubleDotted` (nốt hai chấm) chưa có giao diện nào gọi tới | T39 | Thêm một công tắc nữa là ô nút thứ tám, không còn chỗ ở 360 dp. Hướng: cho công tắc Chấm dôi **ba trạng thái** |
| Năm món nhỏ còn ngỏ: đèn rọi + phối cảnh bật cùng lúc thì dải tối lệch · một lần bấm A không ăn (không tái lập được) · fragment con giữ màu cũ khi đổi chế độ · đổi chế độ Xem↔Soạn vẫn kéo màn hình về con trỏ · mở app lần thứ hai lại là trang trắng | T31, T38, T30, T59, ORIENT | Mỗi món đều có lý do chưa ai thấy: hai thứ mặc định không cùng bật · chưa đủ bằng chứng · phần lớn đường vào trang con đã mất (BẪY 31) · chưa ai phàn nàn · đúng theo đặc tả "chỉ lần đầu" |
| Rác còn lại: `TGActivity.loadDefaultSong()` là mã chết trên đường khởi động (BẪY 12) · lệch phiên bản thư viện giữa hai module · chưa có `gradle/libs.versions.toml` · `google-services.json` còn client `app.tuxguitar.android` · ảnh chụp cũ `a*.png`/`q*.png` còn trong `/sdcard` của máy thật | T30, T39, Tồn đọng kỹ thuật | Chạy được, chưa gấp. Ảnh chụp cũ **không xoá** vì không phải của phiên nào đang chạy |

---

## Đang làm

| # | Nhiệm vụ | Trạng thái | Ghi chú |
|---|---|---|---|
| T47 | **Kính hộp thoại + chữ đi theo chế độ sáng/tối** | **Xong 28/11** | Thi hành QĐ1. 6 commit `ec232f7` → `9aeffde` (xem cuối tệp). Còn BẪY 52 — đã ghi ở *NỢ ĐANG CHỜ* |
| — | **Đồng nhất hộp thoại + bỏ làm mờ nền** | **Đang chạy song song** | Một **Agent khác** đang làm. Agent đó sở hữu `android/` và `docs/ORIENT.md` — **đừng đụng vào**. Phần "đẩy hộp thoại ra mép" (T21) **không** thuộc đợt này |
| T61 | **Dựng mục `## NỢ ĐANG CHỜ`** ở đầu sổ | Đang làm 29/11 | Chính mục ngay trên. Chỉ ghi `docs/TASKS.md` |

**Bảng này trước đây đứng yên từ 16/11** (chỉ nhắc T1–T8, T19, T24) trong khi việc
đã chạy tới T59 — đó là lý do sinh ra mục *NỢ ĐANG CHỜ*. Từ nay: bảng này chỉ nói
**việc đang chạy ngay lúc này**; mọi thứ chưa làm nằm ở *NỢ ĐANG CHỜ*; nhiệm vụ đã
đóng giữ nguyên ghi chép trong thân tệp theo số T.

**Việc lớn đã chốt hướng nhưng CHƯA ai mở lại** (hướng và bẫy giữ nguyên trong
thân tệp, đọc trước khi bắt tay): T1 sơ đồ hợp âm · T4 bút cảm ứng · T5 xuất PDF ·
T6 kiểu đánh dấu nốt đang phát · T8 cửa sổ hợp âm · T12 nhiều dòng lời · T13 gợi ý
nốt · T16/T17/T18/T20 phông–màu–màn cài đặt có xem trước · T23 cử chỉ thay bàn
phím · T25/T26 soạn trên khuông nhạc + tầng cao độ · T27 soạn hai tay · T28 ký hiệu
quãng tám · T29 phân tích bài hát · T30 bước 3–5 dẫn dắt người mới · T33 uốn cong.

## T1 — hướng đã chốt (14/11)

Engine **đã có sẵn** chức năng vẽ sơ đồ hợp âm trên bản nhạc, thừa hưởng từ TuxGuitar:

```
TGChordImpl.paint()                vẽ sơ đồ + tên hợp âm
TGChordImpl.paintDiagram()         vẽ khung phím, chấm bấm, ký hiệu ✕ và ◯
TGChordImpl.calculateFirstFret()   tự tính ngăn bắt đầu
TGLayout.getDefaultChordSpacing()  tự chừa khoảng trống phía trên khuông
```

Nó vẽ qua `UIPainter` nên chạy luôn cho cả màn hình, in ấn và xuất PDF.

`ChordDiagramView` trên nhánh WIP là một View Android riêng, tự vẽ lại từ đầu —
**làm lại đúng việc engine đã làm**, nhưng chỉ chạy trên màn hình. Chủ dự án xác
nhận: trước đây không biết engine có sẵn nên mới viết mới.

**Bước 1 — ĐÃ XONG (15/11).** Chạy engine ngoài thiết bị, xuất PDF một bản nhạc
8 hợp âm: engine vẽ **đầy đủ và đẹp** — khung phím, chấm bấm, ký hiệu ✕/◯, số
ngăn bắt đầu, tên hợp âm bên dưới. Không cần viết mới.

Cách tái lập (hữu ích cho mọi việc về engine vẽ sau này):

```
scratchpad/chordgen/Gen.java     tạo file .tg có hợp âm
scratchpad/chordgen/ToPdf.java   chạy engine → PDF, không cần thiết bị
javac -sourcepath common/ChickenGuitar-lib/src/main/java;common/ChickenGuitar-pdf/src
```

**Vì sao chức năng bị tắt:** không phải vì engine hỏng. Commit `8c618ed`
(16/05/2026) khoá hai ô chọn với ghi chú *"do đang phát triển"*. Nút "Chord"
trên thanh công cụ cũng chỉ hiện Toast *"Chức năng này đang được phát triển!"*
(`TGActivity.kt:280`), phần gọi `openAddChordDialog()` bị comment.

**Còn lại của T1:**
1. Nhìn tận mắt sơ đồ hợp âm **trên màn hình** (mới chỉ kiểm chứng qua PDF)
2. Mở lại nút "Chord" trên thanh công cụ → `openAddChordDialog()`
3. Cho `TGChordPlaybackOverlayPanel` một công tắc riêng (hiện đang ẩn hẳn)

`TGChordPlaybackOverlayPanel` (bảng hợp âm lớn chạy theo nốt đang phát) là tính
năng KHÁC, không trùng engine — tách thành việc riêng, giữ lại.

## Thứ tự đã chốt

T1 (chord) → T4 (bút cảm ứng). Hai việc này đụng cùng vùng code vẽ bản nhạc nên
không chạy song song.

## Bối cảnh thiết kế (chủ dự án nói rõ 14/11)

Giao diện trong suốt kiểu kính **là chủ ý**, không phải lỗi: muốn dựng phong cách
hiện đại như iOS/iPhone. Báo cáo UI/UX của Agent hiểu nhầm đây là hỏng và đề xuất
bỏ nền trong suốt — **không làm theo**. Hướng đúng: làm cho hiệu ứng kính đó
**hoạt động đúng** (nền mờ thật, chữ tương phản đủ ở cả Sáng và Tối), không phải gỡ bỏ.

## Việc thường trực

- **Dọn code chết.** Được phép xoá hàm/file không còn ai gọi. Bắt buộc theo quy
  trình trong `CLAUDE.md` — dự án có 3 cơ chế gọi gián tiếp mà grep thường không ra.

## Tồn đọng kỹ thuật (Claude phát hiện, chưa xử lý)

| Mức | Việc | Chi tiết |
|---|---|---|
| Cao | Bản release ký bằng `debug.keystore` | Mất file = không cập nhật được app trên Play. Đã sao lưu `_secrets/keystore-backup/`. Nên chuyển sang keystore riêng có mật khẩu thật |
| Cao | `itextpdf 5.5.13.3` giấy phép **AGPL** | Dùng trong app có bán gói trả phí mà không mở mã nguồn là rủi ro pháp lý. Cần xem xét thay bằng thư viện khác hoặc mua giấy phép |
| Vừa | Test chưa bao giờ chạy | 4 module có `src/test/` nhưng **không module nào khai báo `testImplementation`/junit**. Test không biên dịch được, coi như không tồn tại |
| Vừa | `lint.xml` rỗng, không có cổng chặn lint | Chưa từng chạy lint/detekt/ktlint |
| Vừa | Lệch phiên bản thư viện giữa các module | `play-services-auth` 20.7.0 vs 21.2.0; `material` 1.9.0 vs 1.12.0. Gradle lấy bản cao nhất nên chạy được nhưng dễ gây bất ngờ |
| Vừa | Chưa có version catalog | Phiên bản rải rác trong 2 file `build.gradle`. Nên gom vào `gradle/libs.versions.toml` |
| Thấp | `google-services.json` còn client cũ `app.tuxguitar.android` | Phải xoá trong Firebase Console rồi tải file mới |
| Thấp | Phụ thuộc cũ dần | AGP 8.7.3, Gradle 8.9, Kotlin 2.0.0, Firebase BOM 33.1.2. Chạy tốt, chưa gấp |

## Đã xong (14/11/2026)

- Clean dự án: 1.77 GB → ~1 GB; `.git` 189 MB → 49 MB (giữ nguyên lịch sử)
- Tách `_secrets/` ra khỏi repo; sao lưu upload key
- Sửa `main` không build được (thiếu 2 file `view/overlay/`)
- Bản debug tắt hẳn quảng cáo, bản release không đổi
- Sửa plugin MIDI không được đăng ký do sót tên cũ khi đổi TuxGuitar → ChickenGuitar
- Đổi tên thư mục repo `tuxguitar` → `app`, cập nhật mọi đường dẫn tài liệu
- Tắt minify ở bản debug: build 2 phút → **21 giây**
- Thêm `CLAUDE.md`

## Chốt hướng T7 — T8 (15/11)

**T7 — cuộn liên tục.** Làm **cả hai kiểu**, người dùng chọn trong menu Hiển thị:
1. *Một hàng dài, cuộn ngang* — nốt đang phát ghim giữa màn hình, bản nhạc trôi
   sang trái. Kiểu máy nhắc chữ, hợp khi biểu diễn.
2. *Dạng trang, cuộn dọc mượt* — giữ dòng đang phát ở khoảng giữa màn hình,
   cả trang trôi lên đều thay vì nhảy từng trang. Hợp khi luyện tập.

Hiện `moveScrollTo()` chỉ cuộn khi ô nhịp ra khỏi màn hình nên bị nhảy giật.
Cờ `TGLayout.CONTINUOUS_SCROLL` **có khai báo nhưng chưa dòng nào dùng** — thừa
hưởng từ TuxGuitar bản desktop, không mang theo phần hiện thực.

**T8 — cửa sổ hợp âm.** Không làm bộ tự sinh hợp âm. Làm:
- Thư viện thế bấm **cơ bản có sẵn** để chọn nhanh
- Người dùng **tự tạo thêm** thế bấm và lưu vào thư viện
- Vẽ lại cần đàn cho ra hình cần đàn thật

**Bẫy bắt buộc đọc trước khi code T8:** thứ tự dây bị lật giữa lưới giao diện và
bản nhạc. Xem mục *Bẫy đã gặp* trong `CLAUDE.md`. Chủ dự án đã vấp lỗi này.

## T8 — yêu cầu chi tiết (chủ dự án bổ sung 15/11)

Cửa sổ chèn hợp âm phải theo **nguyên tắc giao diện** trong `CLAUDE.md`:

1. **Chỉ hiện 4–6 ngăn đàn một lúc.** Không hiện hết hơn 20 ngăn: che kín màn
   hình điện thoại, mỗi ngăn bé tí không bấm trúng.
2. **Thanh trượt để dời cửa sổ nhìn dọc cần đàn.** Bỏ hẳn ô nhập số "Ngăn đầu"
   — chủ dự án gọi đây là phương pháp cũ, lỗi thời. Người dùng kéo tới vùng
   mình cần, thấy ngay ngăn mấy, không phải tự tính con số rồi gõ vào.
3. Thư viện thế bấm cơ bản có sẵn để chọn nhanh.
4. Người dùng tự tạo thêm thế bấm, lưu vào thư viện.
5. Vẽ lại cho ra hình cần đàn thật.

Bẫy bắt buộc đọc trước khi code: **thứ tự dây bị lật** giữa lưới giao diện và bản
nhạc — xem mục *Bẫy đã gặp* trong `CLAUDE.md`.

## Bổ sung 15/11 (sau khi chủ dự án thử T7)

| # | Nhiệm vụ | Ghi chú |
|---|---|---|
| T7b | **Làm mượt chuyển động khi phát** | Chủ dự án thử T7 và xác nhận: "note nhạc nhảy chuyển nốt không mượt". Hiện vị trí cuộn chỉ tính lại mỗi khi đổi nốt. Cần nội suy theo đồng hồ MIDI để trôi đều từng khung hình. **Ưu tiên cao** — liên quan trực tiếp nguyên tắc "mượt là cốt lõi" |
| T9 | **Tự co giãn bản nhạc vừa màn hình khi mở** | Hiện mở ra chữ rất bé, không tự cân theo bề ngang màn hình. Phải vừa mắt ngay khi mở |

### T8 — chốt thêm cách thao tác và thẩm mỹ

- **Thanh trượt DỌC đặt cạnh cần đàn.** Người dùng vuốt thanh trượt, khung nhìn
  chạy dọc theo cần đàn. Bỏ hẳn ô nhập số ngăn.
- Chỉ hiện **ngăn đang cần** (4–6 ngăn), trượt tới đâu hiện tới đó.
- **Thẩm mỹ: dựa trên cần đàn guitar classic thật.** Tông màu lấy theo thực tế —
  gỗ cần, phím kim loại, dây nylon. Bỏ kiểu 6 dây 6 màu cầu vồng hiện tại.

## Bổ sung 15/11 — đợt 2

| # | Nhiệm vụ | Ghi chú |
|---|---|---|
| T10 | **Dấu nối (tie) vẽ cụt, không nối tới nốt kia** | ĐÃ TÌM RA NGUYÊN NHÂN, xem bên dưới |
| T11 | **Bàn phím chỉnh sửa chiếm quá nhiều màn hình** | Không cần theo lối mòn code cũ. Phải tính chung với T4 (viết nốt bằng bút cảm ứng) |

### T10 — nguyên nhân đã xác định

`TGNoteImpl.getNoteForTie()` (dòng 584) **chỉ tìm trong CÙNG MỘT Ô NHỊP**:

```java
for (int i = getMeasureImpl().countBeats() - 1; i >= 0; i--) {
```

Không tìm thấy thì trả về `null`, và chỗ vẽ rơi vào nhánh dự phòng — vẽ một đoạn
cong cụt dài cố định `20 * layoutScale`:

```java
float tX = x - (20.0f * layoutScale);   // TGNoteImpl dòng 305, bản vẽ khuông nhạc
tX = (fromXtab + ... - (stringSpacing * 2));  // dòng 233, bản vẽ tab
```

Đúng trường hợp ảnh chủ dự án gửi: nốt ở đầu ô nhịp 29, nốt nó nối tới nằm ở ô
nhịp 28 — **ô nhịp trước**. Hàm không tìm sang ô nhịp trước nên trả `null`.

Còn một trường hợp nữa cũng trả `null` sai: dòng 589, nếu phách liền trước là
dấu lặng thì thoát luôn, dù nốt cần nối nằm xa hơn về trước.

**Khi sửa phải cẩn thận:** nếu nốt kia nằm ở **dòng khác** (bản nhạc đã xuống
dòng), KHÔNG được kẻ một đường cong vắt ngang cả trang. Chuẩn ký âm là vẽ nửa
dấu nối chạy ra mép phải của dòng trên và nửa còn lại từ mép trái của dòng dưới.

### T11 — bàn phím chỉnh sửa + định hướng chung với T4

Bàn phím số hiện chiếm khoảng 1/4 màn hình và luôn nằm đó. Trên điện thoại thì
phần nhìn được của bản nhạc còn rất ít.

Không bắt buộc giữ cách cũ. Phải tính đường dài cùng **T4 — viết nốt bằng bút cảm
ứng**: nếu sau này viết nốt bằng bút/tay thì bàn phím số chỉ còn là một trong vài
cách nhập, không nên chiếm chỗ cố định.

## Chốt hướng nhập nốt (15/11) — thay cho phương án "viết số" ban đầu

**Hoãn kho nhạc + cộng đồng.** Chủ dự án: đang giai đoạn hoàn thiện tính năng,
chưa làm. Rào cản chính đã nêu rõ là **bản quyền** chứ không phải kỹ thuật —
đóng gói sheet bài có bản quyền vào app có thể bị gỡ khỏi Play. Khi nào làm thì
đọc lại phần phân tích đó trước.

**Hai cách nhập được chọn, chia theo thiết bị:**

| Thiết bị | Cách nhập | Vì sao |
|---|---|---|
| Máy tính bảng có bút | **Vẽ nốt bằng bút** | Chủ dự án có tablet + bút, muốn thử thật |
| Điện thoại | **Kéo thả nốt từ bảng mẫu** | Không cần bút, không cần biết nhạc |

**Bỏ phương án "viết số ngăn".** Lý do: số trên tab là ký hiệu chứ không phải
hình ảnh — nhìn số 7 không biết nốt cao hay thấp, dài hay ngắn. Và viết số chỉ
dùng được cho tab, vô dụng với người soạn trên khuông nhạc. Vẽ nốt dùng được cả
hai. Chủ dự án nói đúng hơn đề xuất ban đầu của Claude.

**Thứ tự làm — kéo thả TRƯỚC, bút SAU.** Không phải vì kéo thả quan trọng hơn,
mà vì hai cách này dùng CHUNG khoảng 80% hạ tầng:

```
chạm/thả tại (x,y)  →  dò ra (ô nhịp, phách, dây/cao độ)  →  xem trước  →  chèn nốt
```

Phần dò toạ độ và chèn nốt là phần dễ sai nhất và phải có cho cả hai. Làm kéo thả
trước thì dựng xong hạ tầng đó với rủi ro thấp nhất (không nhận dạng nét, không
lo lòng bàn tay tì màn hình). Xong bút chỉ còn phải thêm phần bắt nét vẽ và nhận
dạng hình nốt, chạy trên nền đã chắc.

**Quy tắc vẽ nốt** (vị trí = cao độ, hình dáng = trường độ):

| Vẽ | Thành |
|---|---|
| Chấm tròn rỗng | nốt trắng |
| Chấm tròn đặc | nốt đen |
| Chấm + gạch đuôi | móc đơn |
| Chấm + hai gạch | móc kép |
| Chấm nhỏ bên phải | nốt chấm dôi |

**Nguyên tắc chung:** làm từng cách một, cài lên máy cho chủ dự án dùng thử thật,
rồi mới làm cách tiếp theo. Cách nào dùng thấy không tự nhiên thì BỎ, đừng giữ
cho đủ bộ — càng nhiều cách nhập càng nhiều thứ phải bảo trì.

## T12 — lời 2 trở đi (phát hiện 15/11)

Mô hình dữ liệu **chỉ chứa được MỘT dòng lời cho mỗi bè**: `TGTrack` có đúng một
`TGLyric` (một chuỗi + số ô nhịp bắt đầu).

**Và app đang âm thầm xoá lời 2–5 khi nhập file .gp5.** `GP5InputStream.readLyrics()`:

```java
lyric.setLyrics(readStringInteger());   // lay loi 1
for (int i = 0; i < 4; i++) {
    readInt();  readStringInteger();    // doc roi BO DI loi 2, 3, 4, 5
}
```

Định dạng .gp5 chứa được 5 dòng lời. Người dùng mở file có lời 2, lưu lại là mất
vĩnh viễn. Không báo gì — lại đúng kiểu lỗi câm.

Việc thật không phải "hiện lời 2" mà là **chứa được nhiều dòng lời**, phải sửa từ
tầng dữ liệu lên:

| Tầng | Việc |
|---|---|
| Dữ liệu | `TGTrack` chứa **danh sách** `TGLyric` |
| Đọc/ghi .cg | Thêm nhiều thẻ lời, **phải đọc được file cũ một dòng** |
| Đọc .gp5 | Lấy đủ 5 dòng thay vì vứt 4 |
| Tính chỗ | `POSITION_LYRIC` hiện chừa chỗ một dòng — nhân theo số dòng |
| Vẽ | Xếp chồng, đánh số 1. 2. ở đầu dòng |
| Giao diện | Hộp thoại Lời nhạc thành nhiều ô, thêm/bớt dòng |

Đụng tới định dạng tệp nên **tách riêng**, đừng gộp với việc khác.

## T13 — gợi ý nốt dựa trên những gì đã có trong bản nhạc (15/11)

Chủ dự án đề xuất: app tự gợi ý nốt dựa trên các khuông nhạc đã viết trước đó.

### App ĐÃ nắm sẵn những gì (đã tra, không phải phỏng đoán)

| Dữ liệu | Ở đâu | Trạng thái |
|---|---|---|
| Hoá biểu / giọng của bài | `TGMeasure.keySignature` | Có sẵn, đang dùng |
| Hợp âm từng phách | `TGBeat.getChord()` | Có sẵn, đang dùng |
| Dây đàn và cách lên dây | `TGTrack.getStrings()` | Có sẵn, đang dùng |
| Mô hình gam | `TGScale` (key + nốt nào thuộc gam) | **Có lớp nhưng gần như chưa ai dùng** — chỉ `TGFactory` và `TGMusicKeyUtils` nhắc tới. Thừa hưởng từ TuxGuitar desktop |

Nghĩa là **không cần AI, không cần dữ liệu huấn luyện**. Mọi gợi ý dưới đây đều
tính được bằng thuật toán thuần, giải thích được, và chạy nhanh.

### Ba mức, làm từ rẻ tới đắt

**Mức 1 — Tô sáng nốt thuộc giọng (rẻ nhất, lợi nhất)**
Khi người dùng đang đặt nốt, tô nhạt các vị trí thuộc giọng của bài. Không hiện
hộp thoại, không chặn thao tác — chỉ là nền chỉ dẫn. Người mới tập đỡ đoán mò;
người giỏi bỏ qua không vướng gì. Dùng `keySignature` + `TGScale` có sẵn.
**Ăn khớp với kéo thả và bút**: đúng chỗ cần chỉ dẫn nhất là lúc thả nốt.

**Mức 2 — Phát hiện ô nhịp lặp lại**
Rất nhiều bài lặp nguyên đoạn. So ô nhịp đang viết với các ô nhịp đã có; nếu đầu
ô nhịp trùng khớp thì gợi ý chép nốt phần còn lại. Thuật toán so khớp thuần, kết
quả đúng tuyệt đối khi trùng. Tiết kiệm nhiều thời gian nhất cho người soạn bài
có điệp khúc.
LƯU Ý: `TGMeasure`/`TGBeat` **chưa có hàm so sánh bằng nhau** — phải tự viết, và
phải quyết rõ "giống nhau" nghĩa là gì (cùng cao độ? cùng trường độ? cùng cả hai?).

**Mức 3 — Tiếp nối tiết tấu theo hợp âm — KHÔNG LÀM BÂY GIỜ**
Ý tưởng: người dùng viết xong một ô nhịp theo điệu nào đó (bolero, ballad, slow
rock); app giữ nguyên tiết tấu, đổi nốt theo hợp âm của ô nhịp kế.

Chủ dự án chốt **gác lại**: để dành cho giai đoạn sau khi cắm AI vào app. Lý do
đúng — làm bằng luật cứng thì gợi ý sẽ cứng và sai nhiều, trong khi đây lại là
đúng loại việc mô hình ngôn ngữ/âm nhạc làm tốt. Làm nửa vời bây giờ thì sau này
vứt đi, lại còn để lại code chết phải dọn.

**Ghi nhớ định hướng:** chủ dự án có kế hoạch cắm AI vào app sau này. Khi thiết
kế T13 mức 1-2, nên để chỗ cho một nguồn gợi ý thứ hai cắm vào sau (tách phần
"ai sinh ra gợi ý" khỏi phần "hiện nốt mờ và nhận/bỏ"), nhưng **đừng dựng sẵn hạ
tầng AI khi chưa dùng tới**.

### Quy tắc bắt buộc, không được phá

1. **GỢI Ý, KHÔNG BAO GIỜ TỰ CHÈN.** Hiện dạng nốt mờ (nốt ma). Không chạm vào
   thì không có gì thay đổi. Người dùng đang soạn bài của họ — tự ý sửa là làm
   hỏng công sức người ta mà họ không biết.
2. **Một chạm để nhận, một chạm để bỏ.** Không có hộp thoại xác nhận.
3. **Tắt được hoàn toàn.** Có người không muốn ai gợi ý gì cả.
4. **Không làm chậm.** Tính gợi ý không được chạy trên luồng vẽ. Thuộc nguyên
   tắc "mượt là cốt lõi".

### Thứ tự đã chốt
Mức 1 trước (làm cùng lúc với kéo thả, vì cùng đụng phần dò toạ độ), rồi mức 2.
**Mức 3 gác lại chờ AI.**

## Việc nảy sinh sau T7b/T8 (15/11) — chưa làm

| # | Việc | Ghi chú |
|---|---|---|
| T7c | **Đạt 60fps khi phát** | Đã ĐO: mỗi khung hình tốn **20–25ms**, tức ~30–40fps, trong khi mốc mượt là 16ms. Thủ phạm xác định rõ: `TGSongViewLayoutPainter.paint()` vẽ lại toàn bộ phần nhìn thấy **mỗi khi giá trị cuộn đổi** — mà từ T7b nó đổi mỗi khung. Phần dán ảnh đệm chỉ tốn 2.3ms, không đáng kể |
| T14 | **Nhớ trạng thái các ô trong Tuỳ chọn hiển thị** | Cả 5 ô (lời nhạc, ghi chú, tên hợp âm, sơ đồ hợp âm, cuộn liên tục) đều quên sau khi tắt app. Làm một thể, lưu vào `SharedPreferences` như `layout_horizontal` |
| T15 | **Chốt chặn null ở `TGBeatImpl.paintExtraLines()`** | Hiện chỉ cần `note == null` là **cả bản nhạc không vẽ được gì**. Quá giòn. Agent T8 đã viết rồi gỡ ra vì file thuộc Agent khác |

### T7c — cách sửa đã nghĩ ra, CHƯA làm

Vẽ vào một ảnh đệm **rộng/cao hơn màn hình** (dư ~25% mỗi bên), mỗi khung chỉ
**dịch** ảnh đó, chỉ vẽ lại khi cuộn ra khỏi vùng đã vẽ. Ước tính: mỗi khung còn
~2–3ms, và chỉ một lần vẽ lại 21ms mỗi khoảng 3 giây.

**Vì sao chưa làm ngay** (lý do của Agent, tôi đồng ý):
- Tốn thêm 12–18MB bitmap, cần cân nhắc máy yếu
- Sai toạ độ một chút là **mất trắng cả bản nhạc** — đúng loại lỗi câm mà dự án đã dính 6 lần
- Nên là commit riêng để lùi lại được độc lập

### Hạn chế còn lại của T7b (đã đo, chấp nhận có ý thức)

Tốc độ trôi **không đều tuyệt đối ở vạch nhịp**: giữa ô nhịp đi 5–8px/khung, qua
vạch nhịp vọt 15–35px/khung trong ~0.2 giây. Lý do: khoảng cách VẼ của engine
không tỉ lệ với thời gian NHẠC ở chỗ vạch nhịp (có thêm vạch + lề đầu ô nhịp).

Muốn đều tuyệt đối thì phải ánh xạ thời gian → X theo cả ô nhịp, nhưng khi đó
**khung đỏ nốt đang phát sẽ lệch khỏi giữa màn hình** — trái với chính yêu cầu
T7. Đã chọn giữ nốt đúng giữa. Đây là đánh đổi có ý thức, không phải bỏ sót.

## T11 — chốt lại giao diện chọn nốt (15/11, chủ dự án bác phương án đầu)

Agent làm **thanh công cụ nốt nhạc** (sub toolbar). Chủ dự án xem và **bác bỏ**:
chiếm dụng màn hình, trông cũ. Đúng với mục "Nguyên tắc giao diện" trong
`CLAUDE.md` — thanh công cụ thứ hai là kiểu desktop.

**Chốt: bảng chọn nửa hình tròn ở mép màn hình.**

| | |
|---|---|
| Lúc đóng | một mẩu nửa tròn nhỏ ở mép, gần như không chiếm chỗ; thu nhỏ/mờ thêm khi không ở chế độ chỉnh sửa |
| Mở | chạm hoặc vuốt vào mẩu đó → nở thành nửa vòng |
| Món đang dùng | **nổi bật ở vị trí 9 giờ** = đỉnh cung, xa mép nhất, dễ với tới nhất (yêu cầu nguyên văn) |
| Số món | **tối đa ~8 một vòng**. Nhiều hơn là dính nhau, chạm sai. Món ít dùng → vòng 2, hiện khi giữ lâu |
| Đổi bên | **bắt buộc đổi được sang mép trái** — cầm bút tay phải thì bàn tay che đúng chỗ đặt vòng bên phải |
| Di chuyển | kéo mẩu đó lên/xuống dọc mép cho hợp tầm tay |
| Nhớ trạng thái | bên nào, cao thấp, món đang chọn — lưu vào kho `app_prefs`, dùng `TGViewOptionsPrefs` làm mẫu |
| Mượt | nở/thu phải có nội suy, mốc 16ms/khung |

**Phương án "cửa sổ nổi kéo đi khắp màn hình"** cũng do chủ dự án nêu, đã bàn và
**KHÔNG làm**: vẫn là cửa sổ che bản nhạc và vẫn bắt người dùng tự dọn chỗ cho nó.
Kéo dọc mép + đổi bên đã đủ linh hoạt mà không che gì.

**Không đụng tới**: lớp dò toạ độ (`TGHitTester`/`TGHitPoint`), phần chèn nốt,
T13 mức 1. Chỉ đổi lớp ngoài — đây cũng là lý do đổi hướng gần như không mất gì.

## T16 — chiều sâu khi hiển thị (chủ dự án yêu cầu 15/11)

Chủ dự án: app đang render kiểu cũ, **2D phẳng, không nhấn nhá, không đổ bóng,
không làm mờ**. Muốn có chiều sâu. Ý ban đầu: bản nhạc **lớn bên trái, bé dần
sang phải** để tạo phối cảnh.

### Đã tra — cơ sở kỹ thuật

- Lớp vẽ `UIPainter` **chỉ có** `setAlpha()` và `setAntiAlias()`. Không có đổ
  bóng, không làm nhoè, không lớp nổi. Đúng là đang vẽ phẳng.
- **Tin tốt**: `TGSongViewLayoutPainter` đã vẽ cả bản nhạc vào **một ảnh đệm**
  rồi mới dán lên màn hình. Can thiệp lúc dán thì thêm được chiều sâu mà **không
  sửa engine vẽ nhạc** — rẻ và an toàn hơn nhiều so với đổi hình học.

### Cảnh báo đã nêu với chủ dự án

**Hướng "nhỏ dần về phải" ngược chiều đọc nhạc.** T7 làm bản nhạc trôi từ phải
sang trái, nốt đang chơi ghim giữa màn hình → **nốt sắp phải chơi nằm bên phải**.
Làm bên phải nhỏ và mờ thì chỗ cần đọc trước nhất lại khó đọc nhất. Người chơi
phải đọc trước nửa ô nhịp mới kịp đặt tay.

### Chủ dự án đã quyết

| Câu hỏi | Quyết định |
|---|---|
| Chiều sâu tính theo gì | **Cả hai, cho người dùng chọn**: (a) theo nốt đang phát, (b) phối cảnh to-trái-nhỏ-phải |
| Thứ tự so với T7c (60fps) | **Làm chiều sâu TRƯỚC**, T7c sau |

Claude đã nêu rõ chi phí: hiện 20–25ms/khung (~30–40fps), đã thiếu so với mốc
16ms. Thêm hiệu ứng trước khi sửa T7c thì **mượt sẽ tệ hơn**. Chủ dự án chấp
nhận có ý thức.

### Claude tự chốt (hệ quả kỹ thuật, không phải thẩm mỹ)

**Chế độ phối cảnh = chế độ XEM, không soạn nhạc.** Khi bản nhạc bị thu nhỏ/
nghiêng, toạ độ chạm không còn khớp vị trí nốt thật — mà `TGHitTester` dựa vào
đúng chỗ đó. Bật phối cảnh thì **tắt nhập nốt và nói rõ lý do**, đừng để người
dùng chạm mà không hiểu sao nốt rơi sai chỗ.

Mức (a) — nhấn nhá theo nốt đang phát — **không đổi hình học**, nên soạn nhạc
vẫn chạy bình thường. Đó là lý do làm (a) trước.

## T16 — chủ dự án bác bản nháp (15/11, có ảnh)

Agent chưa commit gì, toàn bộ còn là bản nháp → sửa hướng không mất gì.

1. **Hiệu ứng mờ ra LOANG TRẮNG như chói sáng, không phải nhoè ống kính.** Chủ
   dự án: *"vô tình làm hiểu lầm cho người dùng, họ nghĩ màn hình bị lỗi"*. Lỗi
   chỉ thị của Claude (cấm làm nhoè thật vì sợ tốn). Cách đúng đã ghi trong
   `CLAUDE.md` mục "Chiều sâu: NHOÈ như ống kính".
2. **Áp hiệu ứng cho tất cả mà không chọn lọc thì tệ hơn thiết kế phẳng.** Bằng
   chứng: dải nền xám sau dòng lời bài hát, khung chữ nhật quanh số toạ độ.
3. **Vòng chọn nốt: không ai đoán ra cách dùng.** Đang là "giữ rồi trượt" (nhấn
   giữ mẩu → vòng mở → vẫn giữ ngón, trượt tới nốt → nhả). Chạm-rồi-nhả thì mở
   ra đóng lại ngay. **Không có gì trên màn hình gợi ý phải giữ và trượt** → coi
   như không dùng được. Phải thêm lối **chạm để vòng mở và Ở YÊN**, rồi chạm
   thẳng vào nốt; giữ-trượt vẫn giữ cho người quen.
4. **T17 — tuỳ chọn phông chữ**: kiểu chữ, cỡ, màu. Engine đã có sẵn ~50 thuộc
   tính hiển thị trong `TGLayoutStyles` (gồm 7 phông) — chủ yếu là dựng giao
   diện nối vào, không phải viết engine.

### T16 — chủ dự án bỏ hẳn phần làm mờ bản nhạc (15/11)

*"tôi thấy phương án làm mờ nhoè sheet nhạc không đạt nên loại bỏ. có thể thử
sức với góc nhìn bên trái sheet nhạc lớn và bé dần về bên phải màn hình tôi xem."*

| | |
|---|---|
| **Bỏ** | Làm mờ/nhoè **bản nhạc** (cả mức A lẫn bản nhoè thật). Bản nhạc về vẽ nét, phẳng, sạch. Gỡ code, đừng để lại code chết |
| **Giữ** | Làm mờ phía sau **hộp thoại** — việc khác, để tách lớp, đúng chất kính muốn từ đầu |
| **Làm ngay** | Mức B — phối cảnh lớn trái, bé dần phải |

**Điều kiện để bản phối cảnh không bị bác tiếp:**
- Nhẹ tay: ~100% trái xuống ~70–75% phải. Mạnh quá là mất đọc được
- Có **sàn chữ đọc được** ở mép phải; sàn đó thắng, nếu cần thì giảm độ thu nhỏ
- **Không mờ, không loang sáng, không đổ bóng thêm.** Thuần hình học, giữ sắc nét
- Bật lọc ảnh khi dán, không thì cuộn sẽ rung lấp lánh — lại "trông như lỗi"
- Cường độ chỉnh bằng **thanh trượt** nếu không tốn thêm công

**Mặc định TẮT**, bật/tắt được, chủ dự án tự thử rồi quyết giữ hay bỏ. Claude đã
nêu lại lo ngại (khi phát, nhạc trôi phải→trái nên **nốt sắp chơi nằm bên phải**
= chỗ nhỏ nhất); chủ dự án vẫn muốn thử. Phải có ảnh **lúc đang phát nhạc** để
ông ấy thấy rõ mà quyết.

Giữ nguyên: phối cảnh là **chế độ XEM**, bật thì tắt nhập nốt (toạ độ biến dạng
→ `TGHitTester` sai).

### T16 — đã làm xong, đã đo, đã xem trên máy thật (15/11)

Ba commit: `f890c55` phối cảnh, `5e2e666` chuyển xuống lớp vẽ phần cứng,
`18e9078` kính mờ hộp thoại.

**Phối cảnh.** `TGDepthRenderer` dùng `Matrix.setPolyToPoly` chứ không dùng
`Camera.rotateY`: Camera cho *góc quay*, không cho biết **mép phải còn lại bao
nhiêu phần** — mà đó mới là con số quyết định chữ còn đọc được hay không. Mép
phải 65–100%, người dùng kéo thanh trượt; mặc định 0.7 → mép phải còn ~75%.
Công tắc + thanh trượt nằm trong hộp thoại *Tuỳ chọn hiển thị*, nhớ qua
`TGDepthPrefs` (kho `app_prefs`), **mặc định TẮT**.

**Bẫy tốc độ, đã đo trên máy thật** (bài 18 ô nhịp, bố cục ngang):

| Dán ảnh đệm | ms/khung |
|---|---|
| phẳng | 2,0 |
| phối cảnh, **Canvas phần mềm** (`TGSongViewLayoutPainter`) | **40,5** |
| phối cảnh, **Canvas phần cứng** (`TGSongView.onDraw`) | 2,0 (không đo được chênh lệch) |

Phép biến đổi phối cảnh **không phải affine** nên Skia phải lấy mẫu từng điểm
ảnh. Chỗ vẽ bản nhạc vẽ vào một `Bitmap` = Canvas phần mềm = CPU gánh hết. Cùng
phép đó trên lớp vẽ cuối cùng của `TGSongView` thì GPU làm, gần như miễn phí.
**Quy tắc rút ra: mọi phép biến đổi cả-màn-hình phải đặt ở lớp vẽ cuối cùng.**

Tiện thể: con trỏ soạn và khung đỏ nốt đang phát nằm trong cùng ảnh đệm đó nên
biến dạng **cùng** bản nhạc, không lệch.

**Kính mờ hộp thoại.** `TGGlassWindow`, gọi từ `TGDialogUIUtils.applyStandardSize`
— chỗ 32 hộp thoại đều đã đi qua, nên không phải vá từng cái.

Phát hiện quan trọng: **máy của chủ dự án KHÔNG hỗ trợ làm mờ cửa sổ của hệ
thống.** `isCrossWindowBlurEnabled()` trả về `false` và
`ro.surface_flinger.supports_background_blur` không được đặt (Galaxy Tab S10 FE,
Android 16). Tức `setBlurBehindRadius` sẽ **không bao giờ** chạy trên chính máy
đó — chỉ kiểm tra `Build.VERSION` rồi coi là xong thì hiệu ứng sẽ im lặng không
có gì.

Nên đường chạy thật là tự làm lớp nền mờ trong app: chụp màn hình đang có, thu
nhỏ hai nửa liên tiếp rồi phóng to có lọc song tuyến (phép lọc thông thấp thật),
đặt làm lớp nền ngay dưới hộp thoại. Chạy từ Android 5. **11–13 ms, một lần duy
nhất lúc mở hộp thoại**, không làm lại mỗi khung hình.

**Chưa làm được:** chặn *thả nốt từ bảng màu* khi đang phối cảnh. Chạm và giữ
lâu đã chặn (`TGDepthGuard` trong `TGSongViewGestureDetector`), nhưng đường thả
nốt đi qua `TGDropNoteAction` — file đang bị khoá sửa. Cần thêm 5 dòng gọi
`TGDepthGuard.blockEditing(getContext())` ở đầu `processAction`.

## T18 — thiết kế lại mục cài đặt (chủ dự án yêu cầu 15/11)

*"nó đang phình to và còn mở rộng trong tương lai như kiểu chữ font, size,
màu,... nếu dư thừa thì bỏ qua."*

**Hiện trạng**: `dialog_view_options.xml` có **9 công tắc xếp phẳng** + thanh
trượt góc nhìn. Không nhóm. Thêm phông/cỡ/màu nữa là thành cuộn dài vô vọng.

**Chủ dự án chọn: màn cài đặt có XEM TRƯỚC.**

| | |
|---|---|
| Bố cục rộng (tablet) | chia đôi: danh sách nhóm bên trái, **bản nhạc thu nhỏ đổi ngay** bên phải |
| Bố cục hẹp (điện thoại) | **xếp dọc**: xem trước ghim trên, danh sách cuộn dưới. KHÔNG ép chia đôi |
| Nhóm | Nội dung · Chữ và màu · Khi phát · Nâng cao |
| Xem trước | dùng **engine thật** để đúng y bản nhạc; không có bài đang mở thì dùng đoạn mẫu dựng sẵn |

**Lý do chọn**: chọn phông và màu mà không thấy ngay trên bản nhạc thì chỉ là
đoán mò — gạt xong phải thoát ra xem rồi quay vào sửa, lặp mãi.

### Dọn bớt — áp đúng ý "dư thừa thì bỏ qua"

**"Hiện khuông nhạc" + "hiện tablature" đang là MỘT lựa chọn bị tách làm hai
công tắc.** Người dùng thực chất chọn một trong ba: khuông / tab / cả hai. Tách
đôi thì gạt tắt cả hai ra **màn hình trắng trơn** — đã phải viết thêm chốt chặn
để ngăn. Gộp thành **một lựa chọn ba trạng thái** thì chốt chặn đó **biến mất**,
vì tình huống sai không còn tồn tại nữa.

Rà tiếp khi làm: tên hợp âm + sơ đồ hợp âm có nên gộp thành một nhóm không.

**Xếp hàng sau T16** — cùng đụng `dialog_view_options.xml` và cùng cần máy thật
(xem rule "một thiết bị, một Agent").

## T19 — vòng chọn nốt: xoay được + thẩm mỹ (chủ dự án 15/11)

Chủ dự án: *"tôi thấy nó còn thiết kế đơn giản quá"*. Đúng — hiện mới là vòng
tròn **chạy được**, chưa đẹp.

**Đã có**: vòng 1 (7 món) + vòng 2 (3 món, giữ lâu), kéo nốt xuống chèn được,
đổi mép trái/phải, nhớ vị trí, món dấu nối đã nối vào `TGChangeTiedNoteAction`.

**Chủ dự án yêu cầu thêm:**
- **2–3 vòng** chứa các đối tượng
- **Xoay được hai chiều**; đưa món tới **9 giờ là chọn**
- **Khung nhìn vẫn CHỈ là nửa hình tròn** dù xoay
- **Thẩm mỹ: cơ khí hiện đại kiểu game, hoặc dễ thương cho trẻ nhỏ**, có icon,
  đổi được bộ giao diện từ thư viện trong cài đặt app

### Ý xoay vòng GỠ BỎ giới hạn 8 món mà Claude tự đặt ra

Trước đó Claude ràng buộc "tối đa ~8 món/vòng vì nhiều hơn là dính nhau". Nhưng
nếu vòng **xoay được** và khung nhìn chỉ nửa hình tròn, món ngoài cung **ẩn chứ
không mất** — đó là một **băng chuyền**, chứa bao nhiêu cũng được. Ràng buộc
"chỉ nửa hình tròn" không phải hạn chế, nó chính là thứ làm việc xoay có nghĩa.

Thêm: **xoay tới 9 giờ là chọn** khiến cách dùng **tự lộ ra** — nó thành một núm
vặn. Khác hẳn "giữ rồi trượt" hiện tại, không có gì gợi ý nên không ai đoán ra.

### Ba điều chỉnh của Claude

1. **Xoay để tìm, nhưng CHẠM THẲNG cũng phải được.** Vặn núm trực quan nhưng
   chậm; nốt đen dùng cả trăm lần một bài. Món đang nhìn thấy → chạm là chọn;
   món ở xa → vặn tới.
2. **Ba vòng thì điện thoại không chứa nổi.** Vòng 1 ở 128dp, vòng 2 ở 190dp,
   vòng 3 sẽ ~250dp. Tablet 823dp ngang thì thoải mái; điện thoại 360dp thì vòng
   3 **tràn khỏi màn hình**. → tự co: tablet 3 vòng, điện thoại 2 vòng.
3. **Giao diện dễ thương dễ MẤT RÕ khi thu nhỏ.** Món trên vòng chỉ 25dp; nét
   mập nhiều màu bo tròn ở cỡ đó thành một đốm không đọc ra nốt gì. Ràng buộc:
   **bộ nào cũng phải nhìn ra được nốt gì ở cỡ thật trên máy** — không đạt thì
   chỉnh nét, không phóng to vòng.
   Làm **2–3 bộ dựng sẵn** (cơ khí / dễ thương / tối giản) điều khiển từ MỘT
   chỗ; **không** mở cho nạp ảnh tuỳ ý — mở ra thì mỗi lần thêm món mới phải vẽ
   lại cho mọi bộ.

**Vẫn còn nợ từ trước**: lối **chạm để vòng mở và Ở YÊN** rồi chạm thẳng vào
món. Hiện là "giữ rồi trượt" — chủ dự án thử và không đoán ra cách dùng.

**Xếp hàng sau T16** (cần máy thật — xem rule "một thiết bị, một Agent").

## T20 — nền bản nhạc: màu, ảnh, xuyên thấu (chủ dự án 15/11)

*"sheet nhạc chạy được như một cuốn film... hoặc cài đặt xuyên thấu để thấy
background của app dưới nữa thì lúc này chúng ta sẽ có các dòng kẻ, note
nhạc,... như đang lơ lửng"*

### Đã tra — rẻ hơn tưởng

- **Màu nền ĐÃ là thuộc tính sẵn có** của engine: `TGLayoutStyles.getBackgroundColor()`
  và `getBackgroundColorPlaying()`. Chỉ thiếu giao diện nối vào.
- **Ảnh đệm vốn đã có kênh alpha** (`Bitmap.Config.ARGB_8888` trong `TGImageImpl`).
  Nên "xuyên thấu để nốt lơ lửng" **không phải viết lại từ đầu** — chỉ là thôi tô
  nền trắng trong `paintArea()`.

Ý "chạy như cuốn phim" đúng hướng: bản nhạc trôi ngang trên nền đứng yên sinh ra
chiều sâu **bằng chuyển động**, không phải bằng hiệu ứng đắp lên chữ. Đây là loại
chiều sâu **không làm hỏng khả năng đọc** — khác hẳn hai lần trước đã bị bác.

### Chỗ sẽ giết tính năng này nếu không chặn trước

**Màu nốt đang cố định và chọn cho nền trắng**: nốt xanh dương, số ngăn xanh lá,
dòng kẻ đen. Đặt lên ảnh là mất đọc ngay — ảnh sáng thì số xanh lá biến mất, ảnh
tối thì dòng kẻ đen biến mất.

**Bắt buộc**: giữa ảnh nền và bản nhạc luôn có **lớp màn che chỉnh được độ đậm**
(thanh trượt). Không có lớp đó thì chắc chắn bị bác như hai lần trước.

**Bắt buộc**: ảnh nền **KHÔNG đi vào bản in / PDF** — tốn mực, xấu, che nốt. Chỉ
trên màn hình.

### Thứ tự

1. **Màu nền + bộ màu dựng sẵn** (gồm nền TỐI — nhiều người tập đàn buổi tối).
   Rẻ nhất, và nó **buộc phải tách màu nốt ra khỏi màu nền** — việc bắt buộc phải
   làm trước khi tới ảnh.
2. **Xuyên thấu / lơ lửng.** Cũng rẻ, và đẹp nhất trong ba theo đánh giá của Claude.
3. **Ảnh nền** sau cùng — chỗ chữ chết; chỉ an toàn khi đã có lớp màn che + bộ màu
   tách bạch.

**Gộp một đợt với T17 (phông/cỡ/màu) và T18 (màn cài đặt có xem trước)** — cùng một
màn hình, cùng cần xem trước mới chọn được. Làm riêng lẻ thì phải mở ra sửa 3 lần.

## T21 — kính mờ chỉ dưới khung cửa sổ, và chia loại hộp thoại (chủ dự án 15/11)

*"nếu làm mờ toàn bộ như vậy thì nhiều cửa sổ edit và sheet nhạc apply để kiểm
tra trực tiếp sẽ làm người dùng không nhìn thấy điều đó. cho nên tôi đề nghị chỉ
làm mờ khu vực phía sau cửa sổ đo thôi"*

Chủ dự án đúng, và còn đúng hơn thế: **làm mờ cả màn hình vốn đã không phải là
kính.** Kính thật chỉ nhoè đúng phần nằm DƯỚI tấm kính. Bản hiện tại
(`TGGlassWindow`, commit `18e9078`) phủ lớp nhoè toàn màn hình — một lớp màn
mượn danh kính.

### Nhưng thu hẹp vùng mờ CHƯA giải hết vấn đề

Hộp thoại đổi cách hiển thị **thay đổi chính cái người dùng đang muốn nhìn**. Kể
cả không mờ gì, cửa sổ vẫn **nằm đè giữa bản nhạc** — gạt công tắc xong vẫn phải
đoán, vì phần bị che chính là phần cần xem.

### Chia hộp thoại làm HAI LOẠI, đối xử khác nhau

| Loại | Ví dụ | Cách làm |
|---|---|---|
| **Áp dụng tại chỗ** | tuỳ chọn hiển thị, phông, màu, nền, phối cảnh | **Không mờ, không màn che.** Đẩy ra **mép** màn hình (bảng bên / bảng dưới), chừa bản nhạc nhìn thấy được |
| **Chặn thao tác** | xác nhận xoá, mở/lưu file, nhập liệu | Cố ý đòi người dùng dừng lại → **xứng đáng có kính mờ + màn che**, vì mục đích là kéo chú ý ra khỏi nền |

**Cả hai loại**: vùng nhoè **chỉ nằm dưới khung cửa sổ**, không tràn toàn màn hình.

Loại "áp dụng tại chỗ" chính là hướng **T18** (màn cài đặt có xem trước) đang đi
tới → **gộp T21 vào cùng đợt với T17/T18/T20**, đừng làm riêng.

Việc kỹ thuật: `TGGlassWindow` hiện chụp cả màn hình rồi phủ. Sửa thành **cắt
theo khung cửa sổ** và dùng làm nền của chính hộp thoại.

## T22 — ĐÃ ĐÓNG, gộp vào T24 (16/11)

**Không còn việc riêng.** T24 giải quyết tận gốc: phối cảnh chỉ còn được **vẽ
trong chế độ Xem**, nên sang chế độ Soạn bản nhạc tự phẳng lại và toạ độ chạm
luôn khớp — không còn gì phải chặn, `TGDepthGuard` đã xoá hẳn. Quy định "một
chế độ tắt bớt chức năng thì phải có dấu hiệu thường trực trên màn hình" nay
do **chip chế độ** thực hiện cho cả ba chế độ. Phần ghi chép gốc giữ lại dưới
đây để biết vì sao quy định đó tồn tại.

### (ghi chép gốc) chế độ phối cảnh phải HIỆN DIỆN, không được im lặng (15/11)

Chủ dự án hỏi: *"ủa chức năng nhấn giữ vào sheet nhạc 2 giây sẽ mở một cửa sổ
Grid chứa các công cụ edit nhạc đâu rồi?"*

**Chức năng còn nguyên**, không ai xoá: `TGSongViewGestureDetector.onLongPress()`
→ `TGContextGridDialogController().showDialog()`. Nhưng ngay trên nó là
`TGDepthGuard.blockEditing()` — **bật phối cảnh thì nhấn giữ bị từ chối**. Máy
của chủ dự án đang bật phối cảnh (Agent T16 để lại).

### Lỗi thiết kế, không chỉ là hiểu nhầm

App có hiện toast giải thích, nhưng chủ dự án **vẫn tưởng mất chức năng**. Toast
hiện SAU khi đã thao tác, trôi qua vài giây, không ở lại để nối nguyên nhân với
kết quả.

**Quy định: một chế độ TẮT BỚT CHỨC NĂNG của app thì không được im lặng.** Phải
có **dấu hiệu thường trực trên màn hình** — ví dụ một chip nhỏ "Chế độ xem —
chạm để tắt" — nhìn là biết ngay vì sao app không phản ứng, và **tắt được ngay
tại đó** không phải đi tìm trong cài đặt.

Đây đúng loại **lỗi câm** dự án đã dính 6 lần: không có gì hỏng, build xanh,
không crash — chỉ là người dùng mất một chức năng mà không hiểu vì sao.

Áp cho mọi chế độ tương tự sau này, không riêng phối cảnh.

## T23 — cử chỉ chạm thay bàn phím (chủ dự án 16/11)

*"trong chế độ edit thì có thể tận dụng tối đa thao tác chạm cảm ứng... tôi muốn
dần dần loại bỏ edit bằng bàn phím... tôi cần kết quả phù hợp với các thiết bị
thông minh hiện tại chứ không phải phần mềm nhập phím từ 20 năm trước."*

Chủ dự án cũng nói rõ: **Claude phải chủ động đề xuất thiết kế, không đợi nhắc.**
Thiết kế đã dựng trên canvas (bảng 7 "Cử chỉ chạm thay bàn phím", bảng 8 "Vòng
chọn nốt"): https://claude.ai/artifact/WCoNY3pdPxZYkFVa8b3fYQ

### Phát hiện quan trọng: gần như KHÔNG phải viết engine

`TGActionInstaller` đã đăng ký **206 lệnh**. Đã có sẵn, chỉ thiếu đường dẫn tới:

| Nhóm | Đã có |
|---|---|
| Kỹ thuật đàn (12) | Hammer, Slide, Bend, Vibrato, PalmMute, DeadNote, GhostNote, Harmonic, TremoloPicking, TremoloBar, GraceNote, Accentuated |
| Chia nhịp | `TGOpenDivisionTypeDialogAction` — liên ba, liên năm… |
| Ô nhịp | Copy/Paste/Clean/Insert/Add Measure, `TGMoveBeatsLeft·RightAction` |
| Cao độ & trường độ | `TGIncrement·DecrementNoteSemitone`, `TGIncrement·DecrementDuration` |
| Khuôn nhạc | ChangeTimeSignature, ChangeClef, ChangeKeySignature, ChangeTempo |

Việc còn lại là **nối cử chỉ vào lệnh đã có**, không phải viết engine.

### Ba quy tắc cho đợt này

1. **Không có cử chỉ bí mật.** Cử chỉ không đoán ra được thì phải có đường thay
   thế nhìn thấy được. Vòng tròn đã dính lỗi này một lần.
2. **Hoàn tác được tất.** Chạm nhầm dễ hơn gõ nhầm. Mọi cử chỉ đi qua lệnh có
   sẵn nên đã nằm trong lịch sử hoàn tác — không phải làm gì thêm.
3. **Chưa gỡ bàn phím vội.** Giữ tới khi cử chỉ thay được hết. Gỡ sớm là mất
   đường lùi khi một cử chỉ dùng thấy không tự nhiên.

## T19 — chốt lại sau khi chủ dự án thử (16/11)

- **BỎ vòng 3 "vừa dùng".** Món nào trong đó cũng đã nằm sẵn ở vòng 1 hoặc 2,
  chỉ khác chỗ — thêm một vành màn hình chỉ để rút ngắn vài chục độ. Bỏ nó cũng
  **gỡ luôn** phần cắt bớt theo chiều cao vừa phải viết vì vòng 3 tràn khung.
- **Vòng 2 từ 3 món → ~15 món**: thêm liên ba + 11 kỹ thuật đàn (xem bảng trên).
- **Vòng 2 phải XOAY ĐƯỢC** — hiện chưa. Với 15 món thì vặn là bắt buộc.

## T19 — ĐÃ XONG (16/11), đã thử trên máy thật

**Phát hiện đầu tiên: hai vòng ĐÃ xoay được từ trước.** Sổ nhiệm vụ ghi "vòng 2
phải xoay được — hiện chưa" là **sai**: việc đó đã làm ở `b5716a3` (vặn hai
chiều + quán tính + bấm nấc) và `14d88a4` (hai vòng dùng chung một bộ quy tắc
hình học). Đã đo lại trên Galaxy Tab: vặn vòng 2 lên 85° thì GHOST/HARMONIC/
TREMOLO hiện ra, vặn vòng 1 thì trường độ ở đỉnh cung đổi theo. Quán tính cũng
thật: một cú vặn 85° bị **trôi thêm 2 nấc** rồi mới bám nấc.

| Việc | Kết quả |
|---|---|
| `TGRadialTheme` | **Nối vào**, không xoá. Mọi màu của vòng nay đi qua bộ giao diện. Chọn bộ trong "Tuỳ chọn hiển thị" bằng **ba ô vẽ thẳng một món thật ở đúng cỡ 25dp** — tên bộ không nói được bộ đó trông thế nào |
| Cảm giác núm vặn | Thêm **rung một cái mỗi khi vượt qua một nấc**. Núm vặn thật có nấc bấm tay, màn hình kính thì không |
| Dấu nối im lặng | Engine từ chối dấu nối khi nốt trước khác ngăn (đúng nhạc lý). Trước đây **không báo gì**. Nay hỏi lại mô hình sau khi lệnh chạy xong rồi mới báo — không viết lại điều kiện của engine thành danh sách thứ hai |
| Màn hình thấp cắt mất món | Phép kiểm "vòng có vừa không" chỉ đo **bề rộng**. Ép máy về 360×640dp và chụp: vòng 2 tràn lên thanh công cụ và xuống bàn phím số. Sửa bằng cách **thu hẹp cung nhìn theo chiều cao**, không bỏ vòng 2 — vì vòng xoay được nên món ở rìa vốn đã mờ và không chạm được, người dùng luôn vặn món cần tới đỉnh cung |
| Dọn | Xoá `KIND_DELETE` / `KIND_SEMI_UP` / `KIND_SEMI_DOWN` + hai hàm vẽ — đã rà đủ bốn cơ chế gọi gián tiếp, không chỗ nào dùng |

**Đã thử từng món một trên máy thật, đủ 15 món vòng 2** (có ảnh chụp đúng cỡ
thật): GRACE, ACCENT, VIBRATO, BEND, SLIDE, DIVISION, REST, DOTTED, TIE,
HAMMER, PALM_MUTE, DEAD, GHOST, HARMONIC, TREMOLO — mỗi món đều cho ra đúng
thay đổi trên bản nhạc. Cả 15 hình đều đọc ra được ở cỡ 25dp.

**Đo tốc độ vẽ sau khi thêm bộ giao diện:** trung bình **0,70–1,41 ms** một
khung, xấu nhất 3,6 ms (lúc vòng đang nở). Mốc cũ với 15 món là 1,26–1,91 ms —
**không chậm đi**.

**Chưa thử / còn nợ:**
- Chip chế độ (T24) **đè lên** món ở cung trên của vòng khi vòng ở mép phải.
- Trên điện thoại dọc, cung nhìn chỉ còn ~3 món một lúc. Dùng được nhưng chật —
  nếu muốn rộng hơn thì phải **co bán kính vòng** theo màn hình, chưa làm.
- Máy Android dưới 12. Vặn vòng bằng ngón tay thật ở tốc độ cao (adb không bấm
  được vận tốc cao: mỗi lệnh cách nhau ~100 ms).

## T24 — ba chế độ Xem / Soạn / Phát (chủ dự án 16/11)

*"có thể chạm trực tiếp lên note để chỉnh sửa không? đó cũng là một lợi thế. lưu
ý chúng ta cần phân ra ở các chế độ edit, phát nhạc,... giống như các phần mềm
trên máy tính để tránh thao tác người dùng làm hư sheet nhạc"*

### App hiện KHÔNG có khái niệm chế độ nào

Đã grep cả mã nguồn: không có `editMode`, `isEditMode`, `EDIT_MODE` hay gì tương
đương. **Mọi cử chỉ lúc nào cũng sống.** Càng thêm cử chỉ (T23) thì càng dễ làm
hỏng bản nhạc → nền móng này phải có TRƯỚC T23.

| Chế độ | Nội dung |
|---|---|
| **Xem** (mặc định khi mở app) | Đọc và tập đàn. Chạm chỉ để cuộn, phóng to. **KHÔNG cử chỉ nào sửa được bản nhạc.** Đây là lúc người dùng đang cầm đàn, dễ quệt tay vào màn hình nhất |
| **Soạn** | Mọi cử chỉ sống. Vòng chọn nốt hiện ra. Chạm thẳng vào nốt là sửa được ngay tại chỗ |
| **Phát** | Khoá hết trừ nút điều khiển phát. Cuộn liên tục, nốt ghim giữa màn hình |

### Hệ quả tốt: T22 tan luôn

Phối cảnh hiện là một trạng thái riêng chặn thao tác, chỉ báo bằng toast thoáng
qua — chính cái làm chủ dự án tưởng mất cửa sổ lưới công cụ. Có chế độ đàng
hoàng thì **phối cảnh chỉ là một kiểu hiển thị của chế độ Xem**, không còn là
bẫy im lặng. `TGDepthGuard` sẽ gộp vào hệ thống chế độ thay vì sống riêng.

### Chạm thẳng lên nốt để sửa

**Một nửa đã chạy**: `onSingleTapUp` → `moveToAxisPosition` đưa con trỏ soạn tới
đúng nốt được chạm. Còn thiếu: chạm xong thì **có gì hiện ra ngay tại chỗ** để
sửa. Đó chính là lợi thế của cảm ứng so với bàn phím — không phải nhắm con trỏ
rồi mới gõ.

**Thứ tự: T24 trước T23.** Thêm cử chỉ trước khi có chế độ là tự chuốc lỗi.

Thiết kế trên canvas, bảng 7: https://claude.ai/artifact/WCoNY3pdPxZYkFVa8b3fYQ

### T24 — ĐÃ XONG (16/11), đã thử trên máy thật

**Đã dựng gì**

| Thành phần | Việc |
|---|---|
| `mode/TGAppMode` | Ba chế độ + nhãn + màu nhận diện (Xem xanh ngọc, Soạn vàng, Phát xanh lá) |
| `mode/TGModeManager` | **Một chỗ duy nhất** trả lời "có được sửa không". Không nhớ chế độ giữa hai lần mở app |
| `mode/TGModeSwitchView` | Chip ba ô **thường trú** đè lên bản nhạc, góc trên phải, cao 38dp. Chạm thẳng vào ô là đổi chế độ |
| `action/listener/mode/TGModeEditGateInterceptor` | Chặn ở tầng lệnh: mọi lệnh sửa bản nhạc |

**Cổng chặn hoạt động thế nào.** Danh sách lệnh bị chặn **không viết tay**:
`TGActionInstaller` tự đẩy vào interceptor mọi lệnh có cờ `documentModifier`
trong `TGActionConfigMap` — chính là cờ sinh ra bộ hoàn tác. Lệnh nào sửa được
bản nhạc thì phải hoàn tác được, nên hai danh sách đó là một. Thêm hai cờ:
`EDITS_SONG` (lệnh sửa nhưng không tự gắn hoàn tác: Undo/Redo/Xoá bản
nhạc/thả nốt kéo) và `READ_ONLY_SAFE` (tắt/mở tiếng từng bè **vẫn cho phép** ở
Xem/Phát — đó là thao tác tập đàn).

Ngoài cổng lệnh, từng cử chỉ vẫn hỏi chế độ trước để dừng sớm: giữ lâu mở lưới
công cụ, chạm đưa con trỏ, bắt đầu kéo nốt, vòng chọn nốt, bàn phím số.

**T22 tan vào đây.** Phối cảnh chỉ được **vẽ** ở chế độ Xem. Sang Soạn bản nhạc
tự phẳng lại → toạ độ chạm luôn khớp → `TGDepthGuard` **xoá hẳn**, không giữ
lớp mỏng nào.

**Đã kiểm chứng trên Galaxy Tab (16/11), có ảnh:**
- Mở app sau khi tiến trình bị huỷ → vào thẳng **Xem** dù lần trước đang ở Phát
- Xem: giữ lâu **không** mở lưới công cụ (chỉ hiện lời nhắn + chip nháy), chạm
  **không** di con trỏ, bàn phím số và vòng chọn nốt ẩn hẳn, vuốt vẫn cuộn
- Soạn: bàn phím trượt lên, vòng chọn nốt hiện, giữ lâu mở lưới công cụ, gõ số
  chèn được nốt, khuông nhạc **phẳng** (phối cảnh tự tắt)
- Phát: nút xoá nốt trên thanh công cụ bị từ chối (nốt còn nguyên + lời nhắn),
  cuộn liên tục tự bật, đang phát mà chuyển sang Xem thì **nhạc dừng** và khung
  đỏ nốt đang phát biến mất

**Chưa thử:** đổi chế độ đúng lúc ngón tay đang kéo dở một nốt (đường huỷ kéo
đã viết nhưng chưa dựng được tình huống bằng adb); máy Android dưới 12; điện
thoại màn hình hẹp.

## T25 — soạn trên khuông nhạc (score-first) — chủ dự án hỏi 16/11

*"nếu chúng ta edit trực tiếp trên score thì tab nhạc có sinh ra số đúng ý không
hay phải bắt buộc edit trên tab?... tôi mong muốn hiển thị và edit ưu tiên trên
score"*

### Sự thật mô hình dữ liệu: TAB LÀ BẢN GỐC

`TGNote` lưu đúng hai thứ: `value` (**số ngăn**) và `string` (**dây**).
**KHÔNG có trường cao độ.** Cao độ được TÍNH RA từ dây + ngăn mỗi lần vẽ
(`dây.getValue() + ngăn`, nên tự đúng với mọi kiểu lên dây).

Hệ quả dứt khoát:
- **Sửa trên tab → khuông nhạc luôn đúng theo.** Cùng một dữ liệu, hai cách nhìn.
- **Sửa trên khuông nhạc → app BUỘC phải tự chọn** dây nào, ngăn nào.

### Chỗ có vấn đề

Cùng một cao độ đánh được ở nhiều dây (Mi giữa: ngăn 5 dây 2, ngăn 9 dây 3,
ngăn 14 dây 4 — cùng cao độ, **khác âm sắc và khác thế tay**).

`TGHitTester.findStringAndFret()` hiện chọn **ngăn thấp nhất**. Nghe hợp lý
nhưng sai thực tế: cả bài dồn về mấy ngăn đầu, nốt mới **chửi nhau với thế tay**
của các nốt xung quanh.

**Cách chọn đúng ĐÃ CÓ trong dự án**: phần gợi ý nốt (T13) chọn ngăn **gần vùng
tay hiện tại nhất** (trung vị ngăn của các nốt trong ô nhịp). Chỉ là chưa dùng
cho việc này.

### Ý kiến Claude: đồng ý ưu tiên khuông nhạc, kèm BA điều kiện

1. **Sửa cách chọn dây TRƯỚC khi mở việc này.** Dùng cách theo thế tay, bỏ
   "ngăn thấp nhất". Không thì càng dễ soạn càng ra nhiều bản **không đánh được**.
2. **Phải có cử chỉ đổi dây sau khi đặt**: vuốt dọc số ngăn trên tab → chuyển
   nốt sang dây khác, **giữ nguyên cao độ**, ngăn tự tính lại. Một cử chỉ, không
   hộp thoại. Máy đoán giỏi mấy cũng có lúc sai; sai thì phải sửa dễ.
3. **Đừng giấu hẳn tab.** Đây là app guitar — bản nhạc không nói **bấm ở đâu**
   thì mất một nửa giá trị. Khuông nhạc to và rõ là phần chính, tab là dải mỏng
   bên dưới để liếc thấy máy chọn gì. Ai không cần thì tắt trong cài đặt.

Tóm: **cho soạn trên khuông nhạc, nhưng đừng để người dùng quên bên dưới vẫn là
thế bấm.**

Ghi chú: `TGNote.altEnharmonic` đã có sẵn (A# ↔ Bb) — cần tới khi soạn trên
khuông nhạc.

## T26 — tầng soạn nhạc nói bằng CAO ĐỘ (chuẩn bị cho nhiều nhạc cụ, 16/11)

Chủ dự án: app sau này **không chỉ guitar**, mà là app soạn nhạc cho nhiều nhạc
cụ. Nhạc lý là gốc.

### Engine đã chuẩn bị tới đâu (đã tra)

| Có sẵn | Ở đâu |
|---|---|
| Bộ gõ: nhận diện, khoảng cao độ riêng, phần vẽ đã rẽ nhánh | `TGTrack.isPercussion()`, `TGMeasureImpl:968` |
| Nhạc cụ dịch giọng | `TGTrack.offset` |
| Số dây mỗi bè 1–25, không khoá ở 6 | `TGTrack.MIN_STRINGS` / `MAX_STRINGS` |

### Vấn đề gốc vẫn còn

Mọi nốt vẫn khai báo bằng **dây + ngăn**. Piano / giọng hát / kèn sáo **không có
dây**. Cách lách: khai một "dây" duy nhất, số ngăn chính là cao độ — chạy được
nhưng là **một lời nói dối trong mô hình dữ liệu**, sẽ đòi trả nợ.

### Quyết định: KHÔNG viết lại mô hình bây giờ

Định dạng `.cg` và phần đọc Guitar Pro đều phụ thuộc vào nó. Viết lại lúc này là
đánh cược cả dự án để đổi một thứ chưa cần tới.

### Thay vào đó: tầng soạn nhạc nói bằng cao độ

- Mọi logic sửa nốt (chạm, kéo, vẽ, gợi ý) **chỉ nói bằng cao độ + cách viết nốt**.
- Bên dưới **một lớp mỏng duy nhất** dịch cao độ ↔ dây+ngăn.
- Guitar: lớp dịch chọn dây **theo thế tay** (T25). Piano: phép đồng nhất.
- Thêm nhạc cụ mới = **chỉ thay lớp dịch**, không đụng phần soạn nhạc.

**Gần như không tốn thêm công ngay bây giờ** — tầng đó đang được viết cho
T23/T25. Chỉ là viết cho đúng chỗ ngay từ đầu thay vì dính vào guitar rồi phải gỡ.

**Làm cùng T25**, không tách riêng.

## T27 — soạn bằng HAI TAY, bố cục kiểu tay cầm game (chủ dự án 16/11)

*"tận dụng tối đa 2 tay người dùng như chơi game. tay trái cần điều khiển toạ độ
đặt note nhạc, tay phải xoay vòng tròn chọn món. giảm tải thời gian kéo di
chuyển note"*

### Vì sao đúng

- **Xoá hẳn thao tác kéo.** Chỗ tệ nhất hiện nay là kéo nốt từ vòng ở mép phải
  sang mép trái — hơn 800dp. Phương án này làm thao tác đó **biến mất**, không
  phải tối ưu nó.
- **Chính xác hơn chạm.** Ngón tay chạm mục tiêu 10dp luôn có xác suất trượt;
  bước từng phách thì **không thể trượt** — không ai đứng được giữa hai phách.
- Đây là ý tưởng **duy nhất đáng giữ** từ phần mềm soạn nhạc 20 năm trước: di
  chuyển rồi mới đặt, không bao giờ kéo. Giữ cái lõi, bỏ cái vỏ (bàn phím).

### Gần như KHÔNG phải viết mới (đã tra)

`TGGoLeftAction`, `TGGoRightAction`, `TGGoUpAction`, `TGGoDownAction` đã đăng ký
sẵn; `TGCaret` có `moveLeft/Right/Up/Down`. Tay trái chỉ là điều khiển bốn lệnh
đó. Tay phải là vòng tròn đã chạy. Đặt nốt = chạm món trên vòng, cũng đã chạy.

### Bốn điều kiện

1. **Hai góc dưới, không phải giữa mép.** Cầm máy hai tay thì ngón cái với tới
   góc dưới. Vòng hiện nằm giữa mép phải → phải tụt xuống.
2. **Điều khiển bên trái hiện ra NƠI NGÓN ĐẶT XUỐNG**, không phải chấm cố định
   phải dò tìm. Mắt đang ở bản nhạc, không nhìn xuống tay.
3. **Có đường đi nhanh.** Từng phách thì chậm khi cần sang ô nhịp thứ 30. Đẩy xa
   hơn → bước to hơn (ô nhịp thay vì phách).
4. **Con trỏ phải nổi bật hẳn.** Không còn chỉ tay vào chỗ đang sửa nữa; không
   thấy con trỏ ở đâu thì cả cách làm này sụp.

**Chỉ bật trong chế độ Soạn (T24), chỉ trên máy tính bảng.** Điện thoại: hai ngón
cái che nửa màn hình → giữ nguyên chạm và kéo.

Thiết kế: canvas bảng 9 — https://claude.ai/artifact/WCoNY3pdPxZYkFVa8b3fYQ

## T28 — nốt nằm ngoài khuông nhạc (chủ dự án hỏi 16/11)

Ba phần, tình trạng khác nhau:

| Phần | Tình trạng |
|---|---|
| **Hiển thị** | **Đã có.** `TGBeatImpl.paintExtraLines()` vẽ dòng kẻ phụ. (Chính là hàm mà T15 phải vá — một nốt null là cả bản nhạc trắng trơn) |
| **Giới hạn khi soạn** | **Đã có**, nhưng nói bằng ngôn ngữ guitar: chặn bởi cách lên dây + `getMaxFret()`. `TGNoteDragController` báo *"ngoài tầm cần đàn"*. Đúng về nhạc — cây đàn có tầm của nó |
| **Ký hiệu chuyển quãng tám (8va/8vb)** | **CHƯA CÓ.** Grep toàn bộ lib: không có gì |

**Thiếu thật và đúng loại sai nhạc lý.** Dòng kẻ phụ chỉ đọc được tới 3–4 vạch;
quá đó mắt người không đếm nổi. Chuẩn ký âm giải bằng ký hiệu chuyển quãng tám.

Với guitar còn đỡ vì tầm đàn hẹp. **Nhưng khi mở sang piano/sáo (T26) thì đây
thành lỗi hiển nhiên** — sẽ có bản nhạc đúng dữ liệu nhưng **không ai đọc nổi**.

**Chưa làm bây giờ**, chỉ thành vấn đề thật khi có nhạc cụ tầm rộng. Làm cùng T26.

## T29 — phân tích bài hát giúp người dùng (chủ dự án 16/11)

*"app không chỉ hỗ trợ soạn nhạc cho những người đã am hiểu về nhạc mà người
mới cũng hoàn toàn cần đến giải pháp của app"*

### Điểm xuất phát: app chưa hiểu gì về hoà âm

`TGChord` chỉ là **hộp chứa rỗng** — giữ số ngăn trên từng dây và một cái tên
**do người dùng tự gõ**. Tên hợp âm KHÔNG suy ra từ nốt. Không có nhận diện hợp
âm, không có phân tích bậc. App biết từng nốt nhưng không biết chúng họp lại là
hợp âm gì. Đó là viên gạch đầu tiên còn thiếu.

### Dữ kiện nào suy ra dữ kiện nào

| Người dùng đưa | Suy ra chắc chắn | Có xác suất | **Không** suy ra được |
|---|---|---|---|
Sheet nhạc (app đã có!) | giọng · hợp âm từng ô nhịp · vòng bậc · nốt ngoài giọng · độ khó | cấu trúc verse/chorus · thế bấm dễ hơn | — |
Hợp âm + lời | giọng · vòng bậc · capo/chuyển giọng · hình bấm | bản phối đệm chơi được | **melody** |
Lời không | — | số âm tiết mỗi câu | hầu hết |
Thu âm | — | nhịp độ · giọng · hợp âm | — |

**Hai ranh giới không được mờ hoá:** hợp âm không suy ra được melody (đó là
sáng tác, không phải phân tích — vô số bài dùng chung một vòng). Lời không cho
ra gì về nhạc; làm nó là làm tính năng giả.

### Ba tầng

**Tầng 1 — từ sheet đã có.** Nhạc lý thuần, ngoại tuyến, đúng/sai kiểm chứng
được, **không cần người dùng đưa thêm gì**. Nhận diện hợp âm từ nốt, giọng,
vòng bậc, nốt ngoài giọng, độ khó, chỗ khó nhất.
**Tầng 2 — từ hợp âm + lời.** Đúng thứ người Việt dùng hằng ngày. Chuyển giọng
+ capo cho vừa giọng hát. Dùng lại bộ máy tầng 1.
**Tầng 3 — từ thu âm.** Cần xử lý tín hiệu thật, là dự án riêng, chất lượng có
ngưỡng trần. Nếu làm thì **xử lý hoàn toàn trên máy**, không gửi âm thanh đi đâu.

### Nguyên tắc bắt buộc

**App chỉ được nói điều nó chứng minh được, còn lại nói "không chắc".** Người am
hiểu thấy sai thì bỏ qua; người mới thì TIN và học sai. Hợp âm nhập nhằng thì
ghi "có thể là Am7 hoặc C6", đừng chọn bừa.

### Trạng thái

**Xếp sau** (chủ dự án 16/11: *"cứ xếp nó sau đi để tránh rối các dự án hiện
tại"*). Phạm vi đợt đầu khi làm: **tầng 1**.

Ghi chú điều phối: tầng 1 là logic thuần trong `lib`, **test được không cần
tablet** — nhiệm vụ duy nhất trong sổ chạy song song được với việc trên máy thật
mà không tranh thiết bị.

## T30 — 60 giây đầu của người mới tải app (chủ dự án 16/11)

*"người mới tải app thì làm sao để app dẫn dắt họ sử dụng, tránh app có tính
năng hay mà người mới chưa biết sử dụng lại bỏ app"*

### Bức tường đứng trước câu hỏi đó

`SplashActivity` → kiểm tra `currentUser != null && isEmailVerified` → **chưa thì
sang `LoginActivity`**. Màn đăng nhập **không có nút bỏ qua, không có chế độ
khách**. Người vừa tải app phải tạo tài khoản, thoát app, mở hộp thư, bấm link
xác minh, quay lại — **rồi mới nhìn thấy app lần đầu**.

Họ chưa thấy một nốt nhạc nào mà đã bị đòi trả giá trước. Đây là chỗ mất người
dùng nặng nhất của sản phẩm, và **không đếm được** vì họ chưa kịp thành người
dùng. Làm hướng dẫn hay cho những người vượt qua bức tường này là đánh bóng căn
phòng sau cánh cửa khoá.

### Vì sao app này khó tự giải thích hơn app thường

**Cử chỉ chạm vốn dĩ vô hình.** Nút thì thấy, "vuốt dọc trên nốt để lên nửa
cung" thì không có cách nào tự lộ ra. Càng bỏ bàn phím chuyển sang cảm ứng —
đúng hướng đã chọn — thì app càng khó tự giải thích. Nỗi lo này sẽ **nặng dần**.

Hai loại người mới cần hai thứ ngược nhau: mới với **app** nhưng biết nhạc (chỉ
cần biết cử chỉ ở đâu) · mới với **nhạc** (cần T29).

### Thứ tự

1. **Gỡ bức tường đăng nhập.** Vào thẳng, dùng được ngay. Đăng nhập chỉ đòi khi
   cần thứ đáng đăng nhập (đồng bộ, mua bản trả phí, lưu đám mây). Bỏ hẳn xác
   minh email trước lần dùng đầu.
2. **Mở app là có bản nhạc thật, không phải trang trắng.** App luôn mở ở chế độ
   Xem (T24) → ấn tượng đầu là "bản nhạc tôi đọc được", không phải "trình soạn
   thảo tôi sợ làm hỏng".
3. **Dạy đúng lúc chuyển sang Soạn, mỗi lần MỘT thứ.** Lần đầu bấm Soạn — và chỉ
   lần đầu — một chỉ dẫn trỏ vào mảu vòng chọn nốt. Chip chế độ vô tình tạo ra
   cái móc dạy tự nhiên này.
4. **Mọi cử chỉ phải có đường thay thế NHÌN THẤY ĐƯỢC.** Cử chỉ là lối tắt cho
   người quen, không bao giờ là con đường duy nhất. Đây mới là thứ bảo vệ thật
   khỏi "tính năng hay mà không ai biết".
5. **Màn "các cử chỉ" tra cứu bất cứ lúc nào.** Từ điển, không phải tour.

**KHÔNG làm:** vài màn giới thiệu vuốt qua lúc mở app. Rẻ, nhưng không ai đọc.

### T30 bước 1 + 2 — ĐÃ XONG (16/11), đã thử trên máy thật

**Bước 1 — khách dùng được app.** `SplashActivity` không còn cổng chặn, vào
thẳng `TGActivity`. Màn đăng nhập thêm nút "Dùng thử, không cần tài khoản".
Khách = `FirebaseAuth.currentUser == null` (cố ý **không** dùng anonymous auth:
uid ẩn danh vẫn được cấp trial). Đăng nhập + xác minh email giữ nguyên cho ai
chọn đăng nhập; chỉ bị **mời** khi chạm vào thứ cần danh tính (mua gói, quản lý
thiết bị) — `PremiumFeatureManager.requireSignedInUser()`, kèm lời giải thích.

**Ba chỗ giữ tiền:** `PremiumStatusRepository.clearForSignedOutUser()` (đăng xuất
không còn là cách lấy premium miễn phí) · `launchPremiumUpgrade` từ chối khách
(RevenueCat sẽ gắn đơn hàng vào danh tính ẩn danh, Firestore không có hồ sơ để
ghi `premiumExpiry` → mất tiền thật) · `DeviceManager` tách `DEVICE_DISABLED` ra
khỏi `FAILURE`.

**Bước 2 — mở app là có bản nhạc thật.** `TGWelcomeSong` (Ode to Joy,
Beethoven 1824, hết bản quyền toàn cầu; thế bấm tự đặt ở thế bấm đầu cần đàn)
viết thẳng bằng code, nạp qua `action.song.load` ở lần mở app đầu tiên
(`app_prefs/t30_first_run_done`). Màn duyệt file trong app có trạng thái rỗng.

**Đã kiểm chứng trên Galaxy Tab, có ảnh:** xoá sạch dữ liệu → mở **từ launcher**
→ vào thẳng "Ode to Joy" 8 ô nhịp, chế độ Xem, không màn đăng nhập · bấm phát
chạy đúng nhịp · ngăn kéo khách đúng trạng thái · "Nâng cấp ngay" và "Quản lý
thiết bị" ra hộp thoại mời đăng nhập, không chết app · hộp thoại Giới thiệu mở
được · `premium_cache` của khách = false/false/0 · lần mở thứ hai không nạp lại
bài mẫu · không có FATAL nào trong logcat.

**CHƯA kiểm chứng được:** người đã đăng nhập có premium. Máy không có tài khoản
nào (đã xác nhận trước khi xoá dữ liệu) và không có mật khẩu để đăng nhập. Phải
thử lại khi có tài khoản thật. Kéo theo: đăng xuất, hộp thoại quản lý thiết bị
có dữ liệu, `DEVICE_LIMIT_REACHED`, `DEVICE_DISABLED`.

### Nợ phát hiện trong lúc làm T30 (chưa xử lý)

- **Hai cổng premium song song.** `TGOpenDocumentAction` tự dựng hộp thoại
  premium riêng thay vì đi qua `PremiumFeatureManager`. Đúng loại "danh sách thứ
  hai" mà CLAUDE.md cấm.
- **Thẻ "Tập tin / Tài khoản" của ngăn kéo nằm DƯỚI thanh trạng thái** — chạm
  vào là kéo thanh thông báo của hệ thống xuống. Lỗi bố cục có sẵn, không phải
  do T30.
- **Lần mở app thứ hai lại là trang trắng** nếu người dùng chưa lưu gì. Đúng
  theo đặc tả ("chỉ lần đầu"), nhưng đáng cân nhắc: giữ bài mẫu cho tới khi
  người dùng có tài liệu riêng.
- `TGActivity.loadDefaultSong()` vẫn là code chết trên đường khởi động (xem
  ORIENT mục 7b, BẪY 12). Cố ý không đụng trong đợt này.

### Phạm vi đợt này: bước 1 + 2

Bước 1 và 2 **phải đi cùng nhau** — gỡ tường mà người mới rơi vào trang trắng
thì còn tệ hơn. Bước 3 và 5 đợi bộ cử chỉ xong (T23). Bước 4 là luật, áp cho
mọi việc từ nay.

## T23 đợt 1 — XONG 16/11, đã thử trên máy thật

### Ngón tay che nốt: lệch ĐIỂM DÒ, không lệch hình vẽ

**24dp ngang + 40dp dọc (≈47dp)**, hướng lên và ra xa mép đặt vòng (chéo, vì
ngón tay và mu bàn tay che cả phía dưới lẫn phía vòng).

Quyết định cốt lõi: `updateDrag()` dò tại `(ngón tay + offset)`, nốt mờ **vẫn vẽ
tại điểm dò được**. Nhờ vậy "thấy ở đâu = thả vào đó" đúng **theo định nghĩa**,
không còn chỗ nào để lệch. Làm ngược lại (lệch hình vẽ, dò theo ngón tay) thì
nốt rơi vào chỗ người dùng không nhìn — đúng loại lỗi câm đã dính nhiều lần.

**Vùng cấm hỏi thẳng kích thước thật của chip chế độ**, không đặt hằng số thứ
hai. Bản nháp đầu cấm cả dải ngang 58dp trên cùng và đo trên máy mới thấy
**khuông nhạc đầu tiên nằm đúng trong dải đó** → không kéo nốt lên nó được nữa.

**Thêm vạch chỉ điểm** (nét mờ, alpha 95): cột phách sẽ rơi vào · dòng dây (chỉ
ở tablature — trên khuông nhạc cao độ đã hiện bằng tên nốt) · dây nối tới đầu
ngón tay. Chỉ đẩy nốt ra xa là chưa đủ: một nốt lơ lửng cách tay 47dp mà không
gì nối lại thì người dùng không dám chắc nó sẽ rơi đúng cột, đúng dây.

### Chip chế độ đè vòng: VÒNG nhường, không ai đổi chỗ

Vòng coi dải 54dp trên cùng như đã tràn ra ngoài màn hình và tự thu hẹp cung
nhìn — **dùng lại đúng luật đã có cho màn hình thấp**, không sinh luật song
song. Món ở đó không mất, vặn tới đỉnh cung là lấy được. Chip giữ nguyên thường
trú góc trên phải (điều kiện cốt lõi của T24).

**Đã thử đổi chip sang góc trên trái và BÁC**: đó là chỗ đông nhất của bản nhạc
(số ô nhịp, khoá nhạc, hoá biểu, nhịp độ) — đè lên bản nhạc tệ hơn đè lên vòng.

### Hoàn tác KHÔNG hỏng

Đã thử thật: thả nốt vào tablature, thả vào khuông nhạc 5 dòng, gài PALM_MUTE
rồi chạm nốt — Undo/Redo đều đúng. Nghi ngờ của lượt T19 là một cú chạm nhầm.
Cơ chế lồng cấp hoạt động đúng như đọc code.

### Sổ ghi SAI một điểm: chỉ có MỘT đường kéo nốt

`TGRadialNoteMenuView.forwardToDrag()` quy đổi toạ độ rồi gọi thẳng
`TGNoteDragController`. Vòng không tự vẽ nốt bay theo tay. Nên "hai đường phải
hành xử giống nhau" là tự động đúng.

### Hai lỗi vẽ CÓ TỪ TRƯỚC, sửa kèm

1. **`PATH_FILL` lấy màu từ `setBackground`, không phải `setForeground`.** Chỗ
   vẽ nốt mờ chỉ đặt foreground → **tô ra màu nền = vô hình**. Nghĩa là từ T11
   tới giờ: kéo nốt ra ngoài ô nhịp **không thấy gì**, và nốt mờ trên khuông
   nhạc chỉ hiện với nốt trắng/tròn. Build chạy, không log gì.
   **Sửa tại chỗ gọi, KHÔNG sửa `TGPainterImpl`** — lớp vẽ đó dùng chung cả app.
2. `addCircle(x,y,w)` nhận **tâm** hình tròn, không phải góc trái trên.

### Khung hình lúc kéo

50% = 6ms · 90% = 16ms · 95% = 18ms. Đạt mốc 16ms ở phân vị 90. (Không đo bản
trước đó để so sánh trực tiếp.)

### Nợ mới phát hiện

**Vòng đặt mép TRÁI thì ngăn kéo ăn mất cú chạm** vào handle (~35px sát mép) —
`DrawerLayout` của chính app, vùng loại trừ cử chỉ hệ thống không chặn được.
**Lỗi thật với người thuận tay trái.** Chưa sửa. Xem BẪY 14 trong ORIENT.md.

### Chưa thử

Điện thoại hẹp 360dp · Android dưới 12 · kéo bằng ngón tay thật (adb không bấm
được vận tốc cao) · đổi chế độ đúng lúc đang kéo dở (nợ cũ từ T24).

## T24b — XONG 16/11, đã thử trên máy thật (chủ dự án góp ý sau khi test)

### Ngăn kéo chỉ mở bằng icon — BẪY 14 đã hết

*"mở DrawerLayout của app bằng icon hiện đang có ở góc trên bên trái, nhường chỗ
vuốt cho edit."*

Hoá ra việc này gồm **hai** phần, không phải một: `TGActivity` **chưa từng
override `onOptionsItemSelected`**, nên cú chạm icon ☰ rơi vào xử lý mặc định
của AppCompat và **không mở ngăn kéo**. Trước hôm nay đường duy nhất mở được
ngăn kéo chính là vuốt mép trái — đúng cái phải tắt. (Đã đối chiếu `git show`
bản cũ: không có hàm đó.)

Đóng: ngăn kéo đang đóng thì khoá hẳn, đang mở thì mở khoá — nên **vuốt để đóng
và chạm ra ngoài để đóng vẫn chạy như cũ**. Chỉ chặn đường *mở*.

**Đã kiểm chứng:** vòng chọn nốt đặt ở mép TRÁI, chạm handle ở x=18 → vòng nở
đầy đủ, không mở ngăn kéo. Nợ ghi ở T23 đợt 1 nay đã xử lý.

### Chế độ Phát giờ khác hẳn Xem

*"tôi thấy chế độ xem với chế độ phát là sao nhỉ? có vẻ giống nhau."* — Chủ dự
án đúng, và lỗi nằm ở thiết kế ban đầu của Claude chứ không phải ở bản dựng.

Năm thứ đổi cùng lúc khi vào Phát:
1. **Ẩn hàng 17 icon sửa nhạc** — ở Phát mọi nút trong đó đều bị cổng chế độ từ
   chối, để lại là bày ra một hàng nút không bao giờ ăn.
2. **Bảng điều khiển riêng trượt lên từ đáy, chính giữa** (`view/play/TGPlayDeckView`):
   Dừng 56dp · Phát/Tạm dừng **76dp** · Nhịp 56dp. Đặt ở đáy + giữa vì lúc này
   người dùng đang ôm đàn. Trước đây nút phát là một icon 40dp lẫn giữa 17 icon.
3. **Đèn rọi**: phần ngoài ô nhịp đang phát tối dần (alpha 0.65, dải mờ 110dp).
4. **Khoá chạm thật**: cuộn, phóng to, đặt con trỏ đều chết. Quệt lòng bàn tay
   không làm gì.
5. **Nói ra**: dòng "🔒 Đã khoá chạm" **thường trú**, sáng cam khi có cú chạm.
   Không dùng toast (luật T24).

**Bấm phát khi đang ở Xem thì tự vào Phát** — phát nhạc là một *trạng thái*.
Ở **Soạn thì KHÔNG tự chuyển**: người soạn bấm nghe thử rồi sửa tiếp, kéo họ ra
là phá việc.

**Làm TỐI chứ không làm NHOÈ, có lý do:** cách nhoè đúng cần lớp nền đứng yên để
nhoè một lần rồi dùng lại. Ở Phát bản nhạc cuộn liên tục nên ảnh đệm vẽ lại mỗi
khung → ảnh nhoè cũng phải làm lại mỗi khung, quá đắt. Đây là **tối dần ra
ngoài**, không phải loang sáng — cái loang trắng bị bác ở T16 không quay lại.

**Đo A/B thật:** đèn rọi tốn **~1ms/khung** (28/32ms có, 27/31ms không).

### Hai lỗi lộ ra khi thử máy, đã sửa

- **Vùng sáng lệch đúng bằng giá trị cuộn**: `measure.getPosX()/getPosY()` **đã
  là toạ độ màn hình**, trừ thêm lần nữa là sai. Ở đầu bài cuộn = 0 nên nhìn vẫn
  đúng, chỉ lộ khi bắt đầu phát — lỗi câm. → ORIENT BẪY 16.
- `setMode` phải ép về luồng giao diện: từ nay có đường gọi từ luồng nền (bấm
  phát), mà listener đều gọi `setVisibility`.

### RỦI RO CÒN LẠI — bố cục DỌC chưa chạy thử lần nào

Nhánh vẽ dải sáng cho bố cục dọc **đã viết nhưng chưa thử**. Máy để ở bố cục
ngang suốt lượt. **Đây là chỗ dễ hỏng nhất còn lại.**

Chưa thử thêm: điện thoại hẹp 360dp · Android dưới 12 · tiếng gõ nhịp (chỉ thấy
nút đổi màu, chưa nghe) · đổi chế độ lúc đang kéo dở (nợ cũ T24).

## T31 — tốc độ và đoạn lặp cho người tập đàn

Phát hiện khi làm T24b: **Phát vẫn chưa cho người tập thứ họ cần nhất** — chỉnh
tốc độ (tập chậm rồi tăng dần) và lặp một đoạn. Hai thứ đó đang nằm trong hộp
thoại nhỏ trên thanh công cụ, mà thanh công cụ thì Phát vừa ẩn đi.

Bảng điều khiển Phát nên có **thanh trượt tốc độ** và **nút đặt đoạn lặp**.
Thiếu nó thì Phát chưa trọn vai "chế độ tập". Đụng `TGTransportProperties` và
vòng lặp.

## T32 — `TGTransportCache.getPlayBeat()` không an toàn đa luồng (NỢ, mức Vừa–Cao)

Lỗi **có sẵn**, người dùng nhìn thấy được: hộp thoại "Error: TGBeat.countVoices()
on a null object" đập vào mặt giữa lúc đang phát nhạc.

Hàm này **sửa** trạng thái chung (`playBeat`, `playMeasure`, `playBeatEnd`) và
được gọi từ **cả** luồng transport lẫn luồng giao diện (mỗi khung hình). Giữa
`if (playBeat != null)` và lần dùng kế tiếp, luồng kia đặt `playBeat = null`.
Đã kiểm: trong file **không có một chữ `synchronized` nào**.

**Chưa sửa, có lý do:** bên trong hàm gọi `MidiPlayer.getTickPosition()` mà chú
thích ngay trong file nói phải chờ khoá của luồng phát — thêm một monitor nữa là
đúng công thức sinh deadlock. Cần làm riêng và cẩn thận.

T24b đã né được phía mình (dùng lại ô nhịp/nốt đã lấy, không hỏi lại cache mỗi
khung) nên cửa sổ đua nhau trở về đúng như trước, **nhưng gốc vẫn còn**.

## Đính chính nợ T7c: nặng hơn sổ đang ghi

Ở **toàn màn hình 2304×1440** lúc phát là **27–28ms/khung**, không phải 19–20ms.
Con số cũ đo trong cửa sổ DeX nhỏ hơn. Soạn rẻ hơn Phát không phải nhờ thiếu đèn
rọi mà vì bàn phím số chiếm ~1/4 chiều cao → ảnh đệm nhỏ hơn.

## T33 — uốn cong bản nhạc: BẢN THỬ MỘT LẦN, không đạt thì BỎ HẲN

Chủ dự án 16/11: *"nếu bản thử tạo sheet uốn cong không đạt thì không cần làm
nữa nhé, vì bản góc nghiêng đã đủ ấn tượng rồi."*

**Đây là điều kiện dừng, không phải lời động viên.** Làm một bản chạy được, chủ
dự án nhìn, không đạt thì **xoá, không sửa tới sửa lui**. Phối cảnh nghiêng hiện
có đã đủ dùng.

**Ưu tiên: SAU các việc đã định hướng** (T23 quét chọn, T25 chọn dây theo thế
tay). Không chen lên trước.

### Hướng đã chốt (khỏi bàn lại)

- **Giữ nguyên chiều ngang: trái to → phải nhỏ dần.** Chủ dự án đúng, đó là logic
  không gian như nhìn dọc con đường. Claude từng lập luận "ngược chiều mắt đọc"
  — tự nghĩ ra, không có cơ sở. Đường cong dọc là chiều **cộng thêm**.
- Kỹ thuật: phép biến đổi 4 điểm hiện tại **chỉ ra được hình thang, cạnh thẳng**.
  Muốn cong phải vẽ theo lưới (lưới ~24×12), đặt ở tầng phần cứng.
- Thanh trượt **chỉ hiện khi đang chỉnh**, gọi bằng nút rồi ẩn — mép trái/phải
  là chỗ của vòng chọn nốt. Trái = độ cụp trên, phải = độ cụp dưới.
- **Soạn vẫn phẳng** — uốn cong làm lệch toạ độ chạm y như phối cảnh.

## T34 — giới hạn nghiêng phải TÍNH RA, không được viết cứng (nợ, phát hiện 16/11)

`TGDepthPrefs.MIN_RIGHT_SCALE = 0.65f` là hằng số viết cứng. Nó **không biết gì
về bản nhạc đang hiển thị**, trong khi khoảng cách dòng kẻ = `cỡ cơ bản × mức
phóng` và đổi theo thao tác phóng to/thu nhỏ của người dùng.

Hậu quả hai đầu: thu nhỏ bản nhạc → dòng kẻ đã sát nhau, nhân 0,65 nữa thì
**nhoè thành khối, không đọc được nốt ở dòng nào** (sai nhạc lý bằng hình vẽ).
Phóng to → 0,65 quá dè dặt, đáng nghiêng sâu hơn mà không cho.

### Thay bằng phép chia

Máy chủ dự án: 2304×1440, 280dpi = **11px/mm**. Chuẩn khắc nhạc: khuông 5 dòng
cao 7mm là đọc thoải mái, 5mm là sàn. Khuông = 4 khoảng, nên:

| | Cao khuông | Khoảng dòng | Điểm ảnh |
|---|---|---|---|
Thoải mái | 7mm | 1,75mm | **19px** |
Sàn | 5mm | 1,25mm | **14px** |

> **mức thu nhỏ tối thiểu = 14px ÷ khoảng cách dòng hiện tại**

Dòng 30px → được thu tới 0,47 (sâu hơn 0,65 nhiều). Dòng 18px → chỉ tới 0,78,
app tự khoá. **Thanh trượt tự co giãn theo bản nhạc đang xem**, kéo hết tầm lúc
nào cũng còn đọc được. Vạch đánh dấu ở 19px, chặn cứng ở 14px.

Độ cong tối đa của T33 lấy từ đúng ngưỡng 14px này.

Làm kèm T33. Nếu T33 bị bỏ thì **vẫn phải làm T34** — nó sai ở phối cảnh đang có.

## T31 — XONG 16/11, đã thử trên máy thật

Chủ dự án: *"chế độ phát đang thừa thải và giới hạn tầm nhìn bởi chiếu rọi, còn
mất đi chế độ phối cảnh mà tôi tâm huyết, đã vậy còn không chỉnh sửa được phát
chủ đích."* Đúng cả ba.

### Sửa lại luật T24: phối cảnh ở Xem **và** Phát

Luật cũ "phối cảnh chỉ ở Xem" **rộng hơn lý do sinh ra nó**. Lý do thật: phối
cảnh làm lệch toạ độ chạm **khi sửa** — chỉ áp cho Soạn. Lúc phát không ai sửa.
Nay chỉ Soạn ép phẳng. Đã kiểm: Soạn vẫn phẳng, cổng sửa T24 không suy suyển.

### Đèn rọi thành tuỳ chọn, MẶC ĐỊNH TẮT

Nó được thêm để Phát *trông* khác Xem — tức là tô vẽ. Giữ code cho ai thích
phòng tối, không áp đặt nữa.

### Cái gì ĐÃ CÓ SẴN (đừng dựng lại)

- `MidiPlayerMode` giữ **tất cả**: `simplePercent` (tốc độ), `loop`,
  `loopSHeader/EHeader`, cả chế độ tăng dần tốc độ mỗi vòng lặp.
- `action.transport.set-loop-start/end` đã đăng ký đủ hai chỗ.
- **Phát-từ-con-trỏ VỐN ĐÃ CHẠY**: `TGTransport.play()` gọi
  `gotoCaretPosition()` ngay dòng đầu (đã đối chiếu mã nguồn). Chủ dự án tưởng
  không có vì **không chỗ nào nói ra**, và trong Phát không đặt được con trỏ.
  → Bài học: tính năng không ai thấy thì bằng không có.

### Dựng mới (ít nhất có thể)

`getFocusMeasureNumber()` (ô nhịp đang vang, tính từ tick, **không hỏi
`TGTransportCache`** — tránh nợ T32) · `reapplyPlayerMode()` · sửa 2 action loop
lấy ô nhịp **đang phát** thay vì ô nhịp con trỏ, và tự bật vòng lặp (trước phải
vào hộp thoại tick ô "Lặp" mới ăn — lỗi câm) · hàng tốc độ + A/B + dòng vị trí.

### Đoạn lặp = hai nút A/B kiểu bàn đạp tập đàn

Nghe tới đâu bấm tới đó, lấy ô nhịp **đang vang lên**; bấm lại thì xoá. Không
dùng thanh trượt hai đầu trên trục ô nhịp vì người dùng **đang ôm đàn, mắt nhìn
bản nhạc, nhắm là hỏng**. A/B vùng chạm 56+6dp, trượt vài chục pixel vẫn trúng —
**thời điểm bấm mới mang thông tin, không phải vị trí bấm**.

Tốc độ: thanh trượt 25–200%, hiện cả `100% ♩=88` (người tập theo số nhịp thật).
Áp lúc **nhả tay**, không áp từng bước kéo — mỗi lần áp là dựng lại chuỗi MIDI.

### Khung hình: TỐT LÊN

| | p50 | p90 |
|---|---|---|
Trước (đèn rọi bật, phẳng) | 28ms | 31ms |
Sau (đèn rọi tắt, **phối cảnh BẬT**) | **20ms** | **28ms** |

Phối cảnh ở tầng phần cứng gần như miễn phí. Nợ T7c còn nguyên.

### Phán quyết: GIỮ Phát — nhưng vì lý do khác lý do nó sinh ra

Nay Phát là **mặt bàn tập**: tốc độ, A–B, điểm bắt đầu — ba thứ chỉ có nghĩa khi
đang phát và cần **chỗ đặt nút to ở đáy** mà Xem không có. Cộng khoá chạm.

**Không bảo vệ vô điều kiện.** Nếu chủ dự án dùng thử vẫn thấy thừa: cho bản
điều khiển trượt lên **trong chính Xem** khi bấm phát, khoá chạm thành công tắc
nhỏ trên đó. Mất đúng một thứ: chip 3 ô không còn nói rõ đang ở trạng thái nào.
Chi phí gộp ~nửa ngày, không phải làm lại.

### Đã hết nợ: bố cục DỌC đã chạy thử, không crash

### Nợ mới

- **Bản điều khiển rộng ~356dp → nhiều khả năng TRÀN trên điện thoại 360dp.**
  Chỉ thử trên tablet. Rủi ro cụ thể nhất còn lại.
- Đèn rọi + phối cảnh bật cùng lúc thì dải tối lệch (tính theo toạ độ chưa bóp
  méo). Mặc định không cùng bật.
- Vài ô vuông đen nhỏ ở mép trên lúc phát, nghi rác ảnh đệm, chưa rõ có từ trước.
- Một lần bấm A không ăn, không tái lập được. Nghi trùng đầu đoạn lặp cũ nên bị
  xoá thay vì đặt. Chưa đủ bằng chứng để sửa.

---

## T31b — thanh trượt hai đầu chọn đoạn lặp (XONG 22/11, đã kiểm trên máy)

Chủ dự án bác lý do của T31: đợi nhạc phát tới đoạn cần lặp rồi mới bấm A/B thì
lâu và bất tiện. Đặt đoạn lặp là việc làm **TRƯỚC** khi tập, lúc đó mắt còn rảnh
nên nhắm trúng thoải mái — T31 lập luận sai về **thời điểm**. Giữ cả A/B vì nó
phục vụ lúc đang nghe: hai đường vào, **một** trạng thái
(`MidiPlayerMode.loopSHeader/loopEHeader`, ghi qua `TGTransportLoopUtil.armAndReapply`).

Kéo phủ cả bài = tắt lặp, nên không cần nút xoá. Bài dài thì chụm về ô nhịp
nguyên, có dòng chữ đọc được và hai nút − / + nhích từng ô.

**Đã kiểm trên máy:** kéo A→ô 3, B→ô 6 chụm đúng, chữ "Lặp ô 3–6 · bài 8 ô",
hai nút A/B hàng dưới sáng theo thanh trượt, và lặp chạy thật (18 giây vẫn quanh
trong 3–6 trong khi bài 8 ô không lặp thì đã hết).

**Hai lỗi chỉ lòi ra khi thử trên máy** (build xanh, logcat sạch cả hai lần):

1. Cơ chế tự thu nhỏ cho màn hẹp là **code chết** — `onMeasure` tính
   `metricScale` rồi `dp()` không nhân nó. Màn 360dp bị cắt đều hai đầu, mất nửa
   nút nhịp và nút −. Đã sinh ra luật trong CLAUDE.md: biến tính ra thì phải
   grep xem **ai đọc** nó.
2. Dòng chữ "Bắt đầu từ ô N" nói sai khi đã đặt đoạn lặp. Thêm `startMeasure()`.

Commit: `dad2c0e`, `7497eef`, `5d26dd6`.

**Còn nợ, đã thấy tận mắt:** ô vuông đen nhỏ ở mép trên khi đang phát · đèn rọi
lệch khi bật cùng phối cảnh · chip chế độ hơi tràn mép phải ở màn 360dp.

**Chờ chủ dự án:** thử lại chế độ Phát với thanh trượt mới xem còn thấy thừa so
với Xem không. Nếu vẫn thừa thì gộp, tốn khoảng nửa ngày.

## T35 — quét chọn hình chữ nhật trên khuôn nhạc (XONG 22/11, đã kiểm trên máy)

Chủ dự án chốt mô hình thao tác, không bàn lại:

| Kéo bắt đầu từ | Kết quả |
|---|---|
| Vùng trống của khuôn nhạc | **Quét chọn hình chữ nhật** |
| Trúng một nốt | Để dành cho di chuyển/sửa nốt (**chưa có**, xem dưới) |
| Vòng tròn chọn nốt | Đặt nốt (`TGNoteDragController`, đã có) |
| Khoảng trắng **ngoài** khuôn nhạc | Cuộn bản nhạc, như trước |

**Không có quy ước trái→phải / phải→trái.** Hai chiều cho kết quả y nhau.

### Brief giao việc sai — ghi lại để không ai chép lại

Brief ghi "kéo trúng nốt = di chuyển nốt, đã có sẵn". **Sai.** `TGNoteDragController`
chỉ được gọi từ `TGRadialNoteMenuView`. Trước T35, kéo một ngón ở bất kỳ đâu
trên khuôn nhạc đều **cuộn**. Vì thế T35 phải tự lo giữ lại đường cuộn.

### Quyết định kiến trúc

**Vùng chọn lưu bằng toạ độ NHẠC — bè + khoảng tick + khoảng dây — không lưu
con trỏ tới `TGNote`.** Bộ hoàn tác thay cả ô nhịp bằng bản sao khác, nên danh
sách con trỏ sẽ trỏ vào những nốt không còn thuộc bài hát: "chọn rồi bấm xoá thì
không xoá gì". Ba giá trị đó cũng đúng là thứ **xoá / chuyển quãng / đổi trường
độ** cần. Đã chứng minh trên máy: cuộn bản nhạc thì vùng chọn trôi theo đúng ô nhịp.

### Chỗ nối cho bước sau

`TGSongViewController.getMarqueeController().getSelection()` → `TGScoreSelection`.
Lệnh mới chỉ đọc `getTrackNumber / getStartTick / getEndTick / getMinString /
getMaxString / contains(TGNote)`. Đăng ký ở **cả hai** chỗ (BẪY 1) và cho nó bộ
hoàn tác — cổng chế độ tự suy ra từ đó, không viết danh sách liệt kê.

Chỗ nối cho **kéo nốt để di chuyển**: `TGMarqueeController.begin()`, đúng dòng
`if( note != null ) return false;`.

### Còn nợ

**Kéo hai ngón để cuộn chưa kiểm được** — `adb shell input` chỉ có một con trỏ.
Code đã huỷ quét ở `ACTION_POINTER_DOWN`; phải thử bằng tay. Hỏng thì viết bộ
pan hai ngón riêng trong `TGSongViewGestureDetector.processTouchEvent`.

### T35 — còn nợ sau khi xong

- **Kéo hai ngón để cuộn ở chế độ Soạn: CHƯA ai kiểm.** `adb shell input
  motionevent` chỉ nhận một con trỏ nên không giả lập được đa chạm (BẪY 19).
  Code đã huỷ quét ở `ACTION_POINTER_DOWN` và `GestureDetector` tính tâm theo
  trung bình các ngón nên `onScroll` vẫn phải chạy — **nhưng phải thử bằng tay**.
  Hỏng thì việc cần làm là viết bộ pan hai ngón riêng trong `processTouchEvent`.
  Rủi ro thật: ở Soạn, kéo một ngón trong khuôn nhạc giờ là quét chọn, nên nếu
  hai ngón cũng hỏng thì chỉ còn cuộn được ở vùng trống ngoài khuôn nhạc.
- Chưa làm gì **với** vùng chọn (xoá, chuyển quãng, đổi trường độ). Chỗ nối:
  `TGSongViewController.getMarqueeController().getSelection()` → `TGScoreSelection`
  (`getTrackNumber/getStartTick/getEndTick/getMinString/getMaxString/contains`).
  Lệnh mới nhớ đăng ký ở **cả hai** chỗ (BẪY 1) và cho nó bộ hoàn tác.
- Quét vắt qua nhiều bè chỉ lấy bè của điểm neo — có chủ ý.
- Chưa thử ở màn hẹp 360dp.

## T36 — làm việc VỚI vùng chọn (XONG 22/11, đã kiểm trên máy)

T35 quét chọn được nhưng chưa làm gì với vùng chọn. T36 cho nó hai đường, theo
đúng mô hình chủ dự án chốt (không bàn lại):

| Thao tác | Kết quả |
|---|---|
| Kéo từ **bên trong** vùng chọn | Di chuyển cả vùng — chụm về phách (ngang) và về dây (dọc) |
| Kéo từ vùng trống trong khuôn nhạc | Quét chọn mới, như T35 |
| Nhả tay chốt vùng chọn | Thanh công cụ nổi hiện ngay **trên** vùng chọn |

Thanh công cụ: **Nhân bản · Xoá · Thăng · Giáng · Trường độ**. Bấm Trường độ thì
chính hàng nút đó đổi thành hàng trường độ (Tròn·Trắng·Đen·Đơn·Kép·Quay lại) rồi
quay lại — không mở hộp thoại.

Commit: `33992ea` (T36a), `f1fe740` (T36b).

### Quyết định kiến trúc (đừng bàn lại)

- **Thứ tự phép thử trong `TGMarqueeController.begin()`**: hỏi "có đặt TRONG
  vùng chọn không" **TRƯỚC** phép thử trúng nốt. Hỏi sau thì kéo từ giữa vùng
  chọn rơi vào nhánh "kéo nốt" và di chuyển chỉ chạy ở các khe trống giữa nốt.
- **Độ dịch không tính từ pixel ra tick.** Lấy điểm neo (`findSelectionAnchor`)
  cộng độ dịch ngón tay rồi ném vào `findHitPoint` — dùng lại đúng phép khớp
  phách của engine. Khoảng cách VẼ không tỷ lệ với thời gian NHẠC.
- **Mọi lệnh T36 dùng `UNDOABLE_SONG_GENERIC`**, không dùng
  `UNDOABLE_MEASURE_GENERIC`: vùng chọn vắt qua nhiều ô nhịp mà measure-generic
  chỉ chụp đúng một ô nhịp (cái ở `ATTRIBUTE_MEASURE`).
- **Không gọi lồng các lệnh có sẵn** (`increment-semitone`, `set-duration`) dù
  chúng nhận đúng kiểu dữ liệu: lồng một lệnh có bộ hoàn tác vào lệnh khác cũng
  có bộ hoàn tác sẽ sinh **hai** bước hoàn tác cho một thao tác.
- **Không sửa mapping của `TGDeleteNoteOrRestAction`** sang
  `TGUndoableNoteRangeController`: lệnh đó còn ba nhánh khác (beat range, một
  beat) mà ở đó note range RỖNG — đổi là mất hoàn tác của các nhánh đó.
- **Lệnh từ chối làm thì NÚT SÁNG ĐỎ một nhịp**, không im lặng. Không dùng
  Toast: `setOnFinish` chạy ở luồng nền, Toast ở luồng nền làm app chết thật.
  Kết quả đi ngược về qua `TGSelectionActionUtil.Result` vì `setOnFinish` không
  được đưa `TGActionContext` vào.
- **Thanh công cụ là View thật** trong `main_body` (cùng hệ toạ độ `TGSongView`),
  không vẽ lên canvas: cần vùng chạm 48dp, đổ bóng, và mờ dần được mà không kéo
  theo một vòng vẽ lại ảnh đệm bản nhạc nào.

### Brief giao việc thiếu — ghi lại để không ai chép lại

Brief nói "không có lệnh nào nhận khoảng tick + khoảng dây tuỳ ý" — đúng, nhưng
**bỏ sót** rằng engine đã có `TGNoteRange` và nhiều lệnh nhận
`ATTRIBUTE_NOTE_RANGE` = một **tập nốt bất kỳ** (`TGDeleteNoteOrRestAction`,
`TGIncrementNoteSemitoneAction`, `TGDecrementNoteSemitoneAction`,
`TGShiftNoteAction`, `TGChangeVelocityAction`), và `TGSetDurationAction` nhận
`ATTRIBUTE_BEAT_RANGE`. Cuối cùng T36 vẫn phải viết lệnh riêng, nhưng vì **bộ
hoàn tác** chứ không phải vì thiếu đường nhận dữ liệu.

### Đã kiểm trên máy (Galaxy Tab, bài thật `Anh còn nợ em.gp5`)

Kéo di chuyển · Xoá · Nhân bản · Thăng · Giáng · Trường độ (Đen), mỗi cái kèm
**hoàn tác và làm lại**. Ảnh chụp sau hoàn tác trùng **từng điểm ảnh** với ảnh
trước thao tác; ảnh sau làm lại trùng từng điểm ảnh với ảnh sau thao tác.
Thăng rồi Giáng trả về đúng trạng thái cũ. Giáng trên dây buông bị từ chối đúng
và nút sáng đỏ. Nhấn giữ mở lưới công cụ và cuộn ngoài khuôn nhạc không bị ảnh
hưởng. Logcat không có lỗi nào của app.

### Còn nợ

- **Kéo hai ngón để cuộn ở Soạn: vẫn CHƯA ai kiểm** (BẪY 19 — `adb shell input`
  không đa chạm). Nợ từ T35, T36 không đụng tới đường đó.
- **Nhân bản / di chuyển GHI ĐÈ** lên nốt đã có ở chỗ đến, và nếu nhịp điệu của
  vùng chọn không khớp lưới phách ở chỗ đến thì các nốt rơi vào tick lẻ — nhìn
  thấy hai con số chồng nhau trên tab. Đúng theo nghĩa "dán đè", nhưng chưa đẹp.
  Hướng sửa nếu chủ dự án thấy vướng: chụm độ dịch về **đầu ô nhịp** thay vì về
  phách gần nhất.
- Thanh công cụ có thể nằm dưới chip chế độ ở góc trên phải khi vùng chọn ở sát
  mép đó. Chưa thấy khi thử, chỉ là chưa có gì chặn.
- Chưa thử ở màn hẹp 360dp (nợ chung với T35). Thanh 5 nút rộng ~292dp nên vừa,
  nhưng chưa đo.
- Chưa có nút "chấm đôi" trong hàng trường độ (lệnh đã nhận `dotted`, giao diện
  chưa gọi tới).

## T37 — cuộn hai ngón ở Soạn + Nhân bản chọn được chỗ đặt (XONG 22/11, đã kiểm trên máy)

Commit: `4f8050d` (pan hai ngón) · `b4e583a` (bộ bơm đa chạm + BẪY 19 hết)
· `4487118` (lệnh nhân bản nhận chỗ đặt/kiểu đặt) · `45690bb` (hàng đặt chỗ).

### Việc 1 — cuộn hai ngón ở chế độ Soạn

Nợ từ T35, chưa ai kiểm bao giờ. **Nó hỏng thật**, và lý do truy được từ mã
nguồn Android chứ không phải đoán: `onScroll` chỉ chạy khi
`ScaleGestureDetector.isInProgress()` còn false; bộ dò phóng bắt đầu ngay khi
khoảng cách hai ngón lệch quá `spanSlop` (≈16dp) rồi **ở nguyên trạng thái đó
tới hết cử chạm**. Tay người không giữ nổi 16dp suốt một cú kéo dài → cuộn hai
ngón chết giữa đường. Chú thích cũ trong code khẳng định ngược lại — sai, đã thay.

Cách sửa (đã chốt, đừng bàn lại): **bộ pan hai ngón riêng** trong
`TGSongViewGestureDetector.processTouchEvent`, tính theo tâm các ngón, chạy
**song song** với bộ phóng to; bỏ hẳn cổng `isInProgress`. Nhấc bớt một ngón thì
loại ngón đó khỏi phép tính tâm, không loại thì bản nhạc giật một đoạn.

Kèm một lỗi thứ hai lòi ra khi thử: `GestureDetector` hẹn giờ nhấn-giữ ngay ở
`ACTION_DOWN` và **không tự huỷ khi ngón thứ hai đặt xuống**, nên cuộn hai ngón
chậm tay bật ra lưới công cụ. Chặn bằng cờ `multiTouchPan`.

**Đã biết, chưa sửa (có từ trước T37):** chốt xong một cú phóng to thì bài tự
cuộn về đầu — `TGSongViewEventListener` → `resetScroll()`.

### Việc 2 — Nhân bản mở hàng ĐẶT CHỖ

Bấm **Nhân bản** không ghi ngay nữa. Hàng nút đổi tại chỗ thành
`◀ Lùi · ▶ Tiến · [Chèn ô nhịp ⇄ Ghi đè] · ✓ Xong · ✕ Huỷ`, bóng mờ nét đứt cho
thấy bản sao sẽ rơi vào đâu.

- **Chưa ghi gì vào bài cho tới khi bấm Xong.** Nên Huỷ không phải hoàn tác gì và
  lịch sử hoàn tác không có bước rác. Đây là lý do chọn kiểu "xem trước rồi chốt"
  thay vì "đặt rồi cho kéo".
- **Dịch theo PHÁCH** (`TGDuration.QUARTER_TIME`) nên không bao giờ rơi vào tick
  lẻ — đúng cái mà kéo tay của T36 làm hỏng. Giữ mũi tên thì lặp (400ms rồi
  120ms/bước), **rung nấc `CLOCK_TICK`** mỗi bước, cùng kiểu rung của vòng chọn nốt.
- **Bản nhạc tự cuộn theo bóng mờ** (`followGhost`). Không có nó thì giữ mũi tên
  vài giây là bóng mờ chạy khỏi màn hình — mất đúng cái buộc phải thấy.
- **Thanh công cụ ĐỨNG YÊN trong lúc đặt chỗ.** Đã thử cho nó bám theo bóng mờ:
  hàng nút nhảy đi ngay lúc vừa bấm, ngón tay mất dấu nút và cú nhấn giữ rơi
  xuống bản nhạc (mở lưới công cụ). Hàng đặt chỗ có đúng 5 nút như hàng chính nên
  bề rộng không đổi, giữ nguyên vị trí là đủ.
- **Chèn ô nhịp** gọi thẳng `TGSongManager.addNewMeasure` **trong** lệnh nhân bản,
  không lồng `TGAddMeasureAction`: lồng một lệnh có bộ hoàn tác vào lệnh khác
  cũng có bộ hoàn tác thì một thao tác sinh **hai** bước hoàn tác (BẪY 21). Số ô
  nhịp chèn = `ceil((độ lệch trong ô nhịp + bề rộng bản sao) / độ dài ô nhịp)` —
  làm tròn LÊN, thiếu một ô là đuôi bản sao đè lên nhạc cũ mà không ai thấy.
- Lệnh vẫn là `TGDuplicateSelectionAction` cũ, chỉ thêm hai thuộc tính **có thể bỏ
  trống**; bỏ trống thì chạy y hệt T36b. Không thêm lệnh mới nên không có rủi ro
  BẪY 1, và cờ `UNDOABLE_SONG_GENERIC` sẵn có vẫn đúng.

### Đã kiểm trên máy (Galaxy Tab R52Y509V2CY, bài thật `Anh còn nợ em.gp5`)

- **Cuộn hai ngón ở Soạn**: cuộn từ ô nhịp 1 sang 2–7, không quét chọn, không mở
  lưới công cụ. **Chụm/xoè hai ngón**: vẫn phóng to được. Chạy lại trên đúng bản
  đã commit: ảnh trùng từng điểm ảnh.
- Không hồi quy: Xem cuộn một ngón · Soạn quét chọn một ngón · cuộn ngoài khuôn nhạc.
- **Chèn ô nhịp**: bài 34 ô nhịp → 36 sau khi chèn; **hoàn tác trả về đúng 34**,
  **làm lại ra đúng 36**, mỗi cái một bước. Ảnh sau hoàn tác trùng nội dung với
  bài vừa nạp lại từ file.
- **Ghi đè**: ảnh sau làm lại trùng **từng điểm ảnh** với ảnh sau thao tác.
- **Huỷ**: bóng mờ biến mất, bản nhạc không đổi một nốt nào.
- **Giữ mũi tên**: bóng mờ chạy nhiều phách một lượt, bản nhạc cuộn theo.
- **Màn hẹp 360dp** (`wm size 1080x2340` + `density 480` + ép dọc): cả hàng chính
  lẫn hàng đặt chỗ vừa màn, chữ "Chèn ô nhịp" tự thu nhỏ cho vừa nút, không chồng
  chữ, không tràn mép. Đã **trả lại hết** `wm size`/`density`/xoay.
- Logcat không có lỗi nào của app.

### Còn nợ

- **Mũi tên cho việc DI CHUYỂN (không nhân bản): chưa làm.** Không rẻ như tưởng:
  hàng chính đã đủ 5 nút và ở 360dp nó đã chiếm ~292/360dp, thêm nút thứ sáu là
  tràn. Muốn làm thì phải tính lại bố cục hàng nút trước, không phải thêm một nút.
- **Ghi đè vẫn là "chồng lên", không xoá nốt cũ** ở chỗ đến — nốt mới và nốt cũ
  nằm chồng nhau trên tab. Có từ T36b. Nay đã có đường tránh (Chèn ô nhịp) nên
  không còn chặn người dùng, nhưng vẫn chưa đẹp.
- Chèn ô nhịp luôn chèn vào **bè đang chọn và mọi bè khác** (`addNewMeasure` thêm
  ô nhịp cho cả bài, đúng theo cấu trúc TuxGuitar). Chưa ai hỏi khác đi.
- Lưới công cụ nhấn giữ còn lẫn chữ Anh: "Context Menu", "Composition / Track /
  Measure / Beat" chưa dịch. Không thuộc T37, thấy thì ghi lại.

## T38 — phóng to/cuộn hai ngón không còn ném màn hình về con trỏ (XONG 22/11, đã kiểm trên máy)

Commit: `f291dae` (giữ khung nhìn) · `9775500` (ngưỡng phóng mới) · `aee4ef4`
(ảnh đệm phải vẽ lại thì toạ độ ô nhịp mới đúng mức phóng mới).

Chủ dự án báo: cuộn hai ngón chỉ thành công ~50%, hỏng thì màn hình **về vị trí
con trỏ** — ở Soạn thì về chỗ vừa đặt con trỏ (gần), ở Xem con trỏ luôn ở đầu
bài và không đặt được nên **về đầu sheet**. Chẩn đoán của chủ dự án đúng.

### Chuỗi gây lỗi (đã truy trên mã nguồn, không phải suy đoán)

`onScaleEnd` → `applyScale()` → lệnh `action.view.layout-set-scale`, lệnh này
mang cờ **`UPDATE_SONG_CTL`** (`TGActionConfigMap:488`) → `TGSongViewEventListener`
nhánh `SONG_UPDATED` → `updateTablature()` → `TGCaret.update()` → `moveTo()` →
**`setChanges(true)`** → lần vẽ kế tiếp thấy `hasChanges` và gọi
`moveScrollTo(caret.getMeasure())`.

**Hai chỗ tài liệu/brief ghi sai, ghi lại để không ai chép lại:**
- Brief nói `loadStyles()` làm `hasChanges` thành true — **sai mắt xích**:
  `loadStyles` không đụng tới con trỏ, thủ phạm là `updateTablature()` đi kèm cờ
  `UPDATE_SONG_CTL`.
- T37 ghi "phóng to xong bài tự cuộn về đầu — `TGSongViewEventListener` →
  `resetScroll()`" — **sai**: `resetScroll()` chỉ chạy ở nhánh `SONG_LOADED`
  (mở file), không liên quan tới phóng to.

### Cách chữa (đã chốt, đừng bàn lại)

**Neo khung nhìn, không nâng ngưỡng.** Trước khi bắn lệnh phóng, ghi lại **số bè
+ số ô nhịp** đang ở mép khung nhìn (`TGHitTester.findHitPoint`, thăm 5 điểm theo
chiều dọc vì mép trên có thể rơi vào khoảng trắng giữa hai dòng). Nạp lại bố cục
xong thì `moveScrollTo(measure, area, force=true)` kéo đúng ô nhịp đó về mép, và
**nuốt** `hasChanges` của đúng lần vẽ đó.

- **Lưu số ô nhịp, không lưu toạ độ và không giữ con trỏ `TGMeasureImpl`** — nạp
  lại bố cục tính lại toàn bộ toạ độ.
- **Cờ riêng, không dùng chung**: `layoutReloaded` chỉ được đặt trong
  `TGSongViewController.scale()`. Người dùng dịch con trỏ thật (mũi tên, chạm
  vào nốt) không đặt cờ nào nên màn hình **vẫn chạy theo con trỏ** như cũ.
- **`force=true`** chứ không dùng phép thử "chỉ chỉnh khi cần" của `moveScrollTo`:
  ở mức phóng mới ô nhịp neo vẫn có thể nằm lọt trong khung nhìn nên phép thử cũ
  sẽ bỏ qua, mà chỗ đang xem thì đã trôi đi rồi.
- Chữa luôn bệnh cũ: **phóng to thật cũng giữ được chỗ đang xem** (bệnh có từ
  trước T37).

**BẪY 22 (mới, trả giá thật trong T38):** `loadStyles()` đổi mức phóng nhưng
**toạ độ ô nhịp (`setPosX`) chỉ được tính lại trong `paintSong`, mà `paintSong`
chỉ chạy khi ảnh đệm được đánh dấu vẽ lại** (BẪY 5). Bản sửa đầu tiên đặt lại giá
trị cuộn ngay trong `scale()` nên trừ nhầm theo toạ độ của **mức phóng cũ** —
đo trên máy: phóng nhỏ một nửa thì bản nhạc nhảy đi **đúng hai ô nhịp**. Phải
đợi `updateTablature()` (gọi `updateSong()`) **và** xin `refreshBuffer()` thì lần
vẽ mang cờ mới có toạ độ đúng.

### Ngưỡng phân biệt PHÓNG với KÉO (việc 2)

Thay ngưỡng 2% cũ bằng **hai điều kiện**: mức phóng đổi ≥ **10%**, VÀ độ đổi
khoảng cách hai ngón ≥ **40% quãng đường tâm hai ngón đi được**. Lý do: chụm/xoè
thật thì hai ngón chạy ngược chiều nên tâm gần như đứng yên; kéo để cuộn thì tâm
đi cả màn hình còn khoảng cách chỉ rung quanh giá trị cũ. Quãng đường tâm **cộng
dồn từng bước**, không lấy điểm đầu trừ điểm cuối (kéo đi rồi kéo về sẽ ra 0).
Nâng được 2% lên 10% là nhờ việc 1: một cú phóng bị bỏ sót nay chỉ làm bản nhạc
giữ nguyên cỡ, không còn ném màn hình đi đâu.

### Việc 3 — chế độ Xem không đặt được con trỏ: GIỮ NGUYÊN luật chế độ

`TGModeManager.canPointAtScore()` không đổi. Sau việc 1 thì chuyện con trỏ nằm ở
đầu bài không còn gây hại, đã chứng minh bằng phép thử (xem dưới).

### Đã kiểm trên máy (Galaxy Tab R52Y509V2CY, bài thật `50 năm về sau.cg`)

Bơm cử chỉ bằng `misc/testing/gen_multitouch.py`, cú kéo hai ngón **cố ý không
hoàn hảo**: hai ngón lệch nhau (skew 40–60px) và khoảng cách giữa chúng phình ra
co vào **±10–15%** suốt cú kéo.

- **A/B trên cùng một cú bơm**: bản trước T38 → màn hình về **ô nhịp 1** (đúng
  triệu chứng chủ dự án tả); bản sau T38 → dừng ở ô nhịp 3–6, không bị ném đi.
- **Xem**: 6 cú kéo không hoàn hảo liên tiếp → cuộn tới ô nhịp 12–15, cỡ chữ
  **không đổi**, không lần nào về đầu bài.
- **Soạn**: 4 cú kéo không hoàn hảo → cuộn tới ô nhịp 9–13, không quét chọn,
  không bật lưới công cụ, không về con trỏ (con trỏ vẫn ở ô nhịp 1).
- **Phóng nhỏ thật**: ô nhịp 2 ở mép trái trước khi phóng → **vẫn là ô nhịp 2 ở
  mép trái** sau khi phóng.
- **Phóng to thật**: ô nhịp 5 ở mép trái trước → **ô nhịp 5 ở mép trái** sau.
- **Không hồi quy con trỏ**: đang ở ô nhịp 9–13, bấm mũi tên phải (con trỏ ở ô
  nhịp 1) → màn hình **chạy về ô nhịp 1** đúng như trước.
- Logcat không có lỗi nào của app.

### Còn nợ

- Thăm 5 điểm theo chiều dọc là đủ cho bố cục ngang và dọc đã thử; bài nhiều bè
  (mỗi bè một khuông) chưa thử — nếu mép trên rơi vào bè khác thì neo sẽ là ô
  nhịp của bè đó. Không sai về vị trí ngang, chỉ là chưa ai kiểm.
- Đổi chế độ (Xem ↔ Soạn) vẫn kéo màn hình về con trỏ. Đó là đường khác (đổi chế
  độ đổi cả phối cảnh lẫn bố cục), không thuộc T38. Chưa ai phàn nàn.
- Chưa đo khung hình lại: T38 không thêm việc gì vào vòng vẽ (chỉ thăm 5 điểm và
  xin vẽ lại ảnh đệm **một lần** mỗi cú phóng), nên không có lý do nghi ngờ.

## T39 — Di chuyển cũng có mũi tên đặt chỗ, hàng nút tính lại, có nút chấm dôi (XONG 22/11, đã kiểm trên máy)

Commit: `d91b322` (lệnh di chuyển nhận chỗ đặt + kiểu đặt, dọn phép chèn ô nhịp
về dùng chung, sửa lỗi chèn khi đặt LÙI) · `8451e22` (hàng nút dùng ô cố định,
nút Di chuyển, nút Chấm dôi) · `d5f30ae` (hàng trường độ từ chối âm thầm thì nút
sáng đỏ, dọn code chết).

T37 làm xong hàng đặt chỗ cho **Nhân bản**; **Di chuyển** trước T39 chỉ dịch
được bằng cách kéo tay — mà kéo tay thì rơi vào tick lẻ (nợ của T36a). Nay hai
việc dùng **chung một** bước đặt chỗ.

### Quyết định kiến trúc (đừng bàn lại)

**1. Bề rộng thanh công cụ tính theo hàng DÀI NHẤT, không theo hàng đang hiện.**
T37 giữ được "thanh đứng yên trong lúc đặt chỗ" nhờ một **sự trùng hợp**: hàng
chính và hàng đặt chỗ đều đúng 5 nút. T39 phá trùng hợp đó (hàng chính 6, hàng
trường độ 7, hàng đặt chỗ vẫn 5). Nếu bề rộng chạy theo số nút thì mỗi lần đổi
hàng là một `requestLayout` — thanh nhảy ngang ngay dưới ngón tay đang giữ mũi
tên, đúng cái T37 đã phải chữa. Nên: **một bề rộng cho cả ba hàng** (7 ô), hàng
ít nút hơn thì **căn giữa**. Hệ quả tốt: trong cả lớp này **không còn một lời gọi
`requestLayout` nào**, nên không có đường nào làm thanh nhảy nữa.

**2. Ô nút tự thu nhỏ, sàn cứng 48dp.** Bề rộng một ô =
`min(56dp, (bề_rộng_cha − lề − đệm) / 7)`, không bao giờ dưới 48dp. Đo trên máy
ở 360dp: ô ra **48,57dp**, thanh rộng 1056/1080px — vừa màn, còn bo góc hai đầu.
Không chia hai hàng (hàng nút hai tầng cao gấp đôi, che mất chính vùng chọn),
không gộp Thăng–Giáng (hai việc ngược nhau, gộp thành một nút là bắt người dùng
đoán), không ẩn sau một lớp "thêm" (tính năng không ai thấy thì **bằng không có**).

**3. Nút ✓ Xong mang TÊN việc sắp làm** — "Nhân bản" hoặc "Di chuyển". Hàng đặt
chỗ dùng chung cho hai việc cho kết quả khác hẳn nhau (một bên thêm bản sao, một
bên dời đi và để lại dấu lặng), mà bóng mờ nét đứt thì **giống hệt nhau**. Một
chữ "Xong" trơn là cách chắc chắn để người dùng bấm nhầm.

**4. Chỗ đặt ban đầu của Di chuyển là MỘT PHÁCH về phía trước**, không phải 0.
Để 0 thì bóng mờ trùng khít vùng chọn — nhìn như không có gì xảy ra — mà dịch 0
tick thì bấm Xong cũng không làm gì. Hết đường phía trước thì lùi một phách.

**5. Mũi tên chỉ dịch theo THỜI GIAN.** Đổi dây vẫn là việc của cú kéo tay
(T36a). Thêm cặp mũi tên lên/xuống là thêm hai ô nút nữa, mà "đổi dây" chỉ có
nghĩa ở khuôn tab chứ không có nghĩa ở khuông nhạc 5 dòng.

**6. Chấm dôi là CÔNG TẮC trong hàng trường độ**, áp cho trường độ bấm ngay sau
nó. Làm riêng từng nút (Tròn, Tròn-chấm, Trắng, Trắng-chấm…) là 10 nút, không
hàng nào vừa màn 360dp. Trạng thái công tắc **không ẩn**: nút tô nền màu chủ đạo
**và** mọi hình nốt trong hàng hiện ra dấu chấm ngay khi bật. Ra khỏi hàng thì
công tắc tắt hẳn.

**7. Vẫn không thêm lệnh mới.** `TGMoveSelectionAction` chỉ nhận thêm thuộc tính
`ATTRIBUTE_INSERT_MEASURES` **có thể bỏ trống** và một đường trả kết quả. Lệnh
mới phải đăng ký ở cả hai chỗ (BẪY 1), sót một chỗ là lỗi câm; cờ
`UNDOABLE_SONG_GENERIC` sẵn có vẫn đúng cho đường mới.

### Hai lỗi tìm ra khi làm, đều là lỗi câm

**a. Chèn ô nhịp khi đặt LÙI đặt sai chỗ (lỗi của T37, nay đã sửa).**
`insertRoom` chèn ô nhịp **trước**, rồi `copyNotes` đọc `beat.getStart()` **sau**.
Mà `TGSongManager.addNewMeasure(song, number)` chèn vào **trước** ô nhịp số
`number` và dời **mọi** ô nhịp từ đó trở đi — kể cả chính vùng chọn, khi chỗ đặt
nằm trước nó. Nên `nguồn + độ_dịch` trỏ sang nhạc cũ đã bị đẩy đi chứ không vào
những ô nhịp vừa chèn. Cách chữa: đo mốc thời gian **sống** của cụm nốt trước và
sau khi chèn rồi bù đúng bằng độ lệch đó; độ dịch dùng để **chép** khác độ dịch
người dùng **chọn**, còn vùng chọn mới thì vẫn tính theo độ dịch người dùng chọn.
Phép chèn nay nằm ở `TGSelectionActionUtil.insertRoom`, dùng chung cho cả hai
lệnh — hai chỗ tự chèn lấy là "danh sách thứ hai", chắc chắn lệch nhau.

**b. Hàng trường độ từ chối âm thầm.** Chọn một ô nhịp đã đầy rồi bấm "Đen" thì
**không có gì xảy ra và không có dấu hiệu nào**. Gốc ở engine chứ không ở giao
diện: `TGMeasureManager.changeDuration` gọi `validateDuration`, không vừa ô nhịp
thì nó **trả lại trường độ cũ**. Ở ô nhịp đã đầy, mọi phép làm **dài** thêm đều
bị từ chối; làm **ngắn** lại thì chạy. Có từ T36b, không ai thấy vì T36 chỉ thử
"Đen" trên một chỗ còn trống. Nay lệnh đếm số phách thật sự đổi được và báo
ngược qua `Result`, nút "Trường độ" sáng đỏ một nhịp — **đã chụp được ảnh nút đỏ**.

### Brief giao việc sai ở đâu

- Brief ghi `TGSelectionToolbarView.java` nằm ở `.../view/play/`. **Sai**, nó ở
  `.../view/tablature/`. `view/play/` chỉ có `TGPlayDeckView`.
- Brief ghi "thêm nút Di chuyển thứ sáu là **tràn** ở 360dp". **Không đúng về số
  học**: 6 nút × 56dp + đệm = 348dp, vẫn lọt 360dp. Cái tràn thật là **hàng
  trường độ khi có thêm chấm dôi**: 7 × 56 + 12 = 404dp. Kết luận "phải tính lại
  bố cục" thì đúng, nhưng lý do brief nêu không phải lý do thật — và nếu chỉ chữa
  đúng cái brief nói (hàng chính) thì hàng trường độ vẫn tràn.
- Brief gọi là nút "chấm đôi". Thuộc tính lệnh đang có là `dotted` = **dấu chấm
  dôi** (một chấm). `TGDuration` có riêng `doubleDotted` (hai chấm) và **chưa có
  giao diện nào gọi tới**. T39 nối `dotted`, nhãn ghi đúng là "Chấm dôi".

### Đã kiểm trên máy (Galaxy Tab R52Y509V2CY, bài thật `Anh còn nợ em.gp5`)

Mọi mốc dưới đây là **ảnh chụp đã tự xem bằng Read tool**, không phải suy đoán:

- **Hàng chính 6 nút** hiện đúng `Nhân bản · Di chuyển · Xoá · Thăng · Giáng ·
  Trường độ`, chữ không chồng, hàng căn giữa trong bề rộng 7 ô.
- **Bấm Di chuyển** mở hàng `◀ Lùi · ▶ Tiến · [Ghi đè] · ✓ Di chuyển · ✕ Huỷ`,
  bóng mờ nét đứt hiện ở +1 phách. Thanh **không nhúc nhích** khi đổi hàng.
- **Giữ ▶ Tiến 1,6 giây**: bóng mờ chạy từ ô nhịp 2 tới ô nhịp 6 và **bản nhạc tự
  cuộn theo** (khung nhìn đổi từ ô nhịp 1–5 sang 2–6).
- **Huỷ**: bóng mờ biến mất, bản nhạc không đổi một nốt nào; bấm Hoàn tác ngay
  sau đó **không trả lại gì** (nội dung ô nhịp 1–5 y nguyên) → không có bước hoàn
  tác rác.
- **Di chuyển + Ghi đè** (+2 phách): ảnh trước `82c4ca91…`, sau `6053d6a1…`,
  **hoàn tác → `82c4ca91…` trùng từng điểm ảnh**, **làm lại → `6053d6a1…` trùng
  từng điểm ảnh**, mỗi cái đúng một bước.
- **Di chuyển + Chèn ô nhịp**: chèn 2 ô nhịp, nhạc cũ của ô nhịp 3 lùi xuống ô
  nhịp 5 **nguyên vẹn**, cụm nốt rơi vào chỗ vừa chèn. Sau `ee8f506b…`, hoàn tác
  → `82c4ca91…`, làm lại → `ee8f506b…`, **trùng từng điểm ảnh**.
- **Nhân bản + Lùi 6 phách + Chèn ô nhịp** (đường từng sai, mục a ở trên): chèn
  đúng 1 ô nhịp ở đầu bài, bản sao `2 2 0 / 0` nằm gọn trong ô nhịp 1, bài cũ dời
  xuống ô nhịp 2–5 **không mất nốt nào**. Sau `91b184dc…`, hoàn tác → `82c4ca91…`,
  làm lại → `91b184dc…`, trùng từng điểm ảnh.
- **Chấm dôi**: bật công tắc thì nút tô nền cam **và** cả 5 hình nốt trong hàng
  mọc dấu chấm. Áp "Kép + chấm dôi" lên 4 phách đã chọn: ảnh cho thấy cả 4 phách
  thành móc kép có chấm; hoàn tác trả lại đúng ảnh cũ.
- **Từ chối sáng đỏ**: "Tròn" lên ô nhịp 3/4 đã đầy → **ảnh chụp cho thấy nút
  "Trường độ" tô nền đỏ**.
- **Màn hẹp 360dp** (`wm size 1080x2340` + `density 480` + ép dọc): cả **bốn**
  hàng đều vừa màn, còn bo góc hai đầu (không tràn): hàng chính 6 nút, hàng
  trường độ 7 nút có Chấm dôi, hàng đặt chỗ của Nhân bản, hàng đặt chỗ của Di
  chuyển. Đo trên ảnh: thanh rộng **1056/1080px**, một ô **48,57dp** ≥ 48dp.
  "Chèn ô nhịp" tự thu nhỏ vừa đúng bề ngang nút, không đè sang nút bên. Đã
  **trả lại hết** `wm size` / `density` / `accelerometer_rotation`.
- **Không hồi quy**: quét chọn một ngón vẫn chạy (dùng suốt phép thử); **cuộn hai
  ngón ở Soạn** (bơm bằng `misc/testing/gen_multitouch.py`, hai ngón lệch nhau)
  cuộn từ ô nhịp 1 sang 3–8, không quét chọn, không bật lưới công cụ; **chụm
  phóng nhỏ** giữ nguyên ô nhịp ở mép trái (ô nhịp 2 trước và sau) → T38 còn
  nguyên; xoè phóng to trở lại ra đúng bố cục cũ.
- Logcat không có lỗi nào của app.

### Còn nợ

- **Rung nấc `CLOCK_TICK` khi giữ mũi tên: chưa kiểm chứng được.** Mã dùng lại
  đúng đường của T37 (không sửa một dòng nào), nhưng ảnh chụp không thấy được
  rung và không có cách đọc nó qua adb. Nói thẳng: **chưa kiểm**.
- **Ghi đè vẫn là "chồng lên", không xoá nốt cũ** ở chỗ đến — nợ từ T36b, T39
  không đụng tới. Đường tránh vẫn là bật Chèn ô nhịp.
- **Hàng trường độ không làm dài nốt được trong ô nhịp đã đầy.** Nay đã báo bằng
  nút đỏ, nhưng người dùng vẫn không có cách nào làm nốt dài ra ngoài việc tự xoá
  bớt phách. Muốn chữa thật thì phải cho lệnh **nuốt phách sau** như
  `TGSetDurationAction` làm ở đường một phách — việc riêng, chưa làm.
- **`doubleDotted` (hai chấm) vẫn chưa có giao diện nào gọi tới.** Thêm một công
  tắc nữa là ô nút thứ tám, không còn chỗ ở 360dp. Hướng nếu cần: cho công tắc
  Chấm dôi **ba trạng thái** (không chấm → một chấm → hai chấm).
- **Chưa thử bài nhiều bè**, và chưa thử chỗ đặt vắt qua đầu/cuối bài bằng tay.
- Chưa đo lại khung hình: T39 không thêm việc gì vào vòng vẽ.
- Ảnh chụp cũ của các phiên trước còn nằm trong `/sdcard` của máy (`a*.png`,
  `q*.png`…). **Không xoá** vì không phải của phiên này.

## T40 — "Ghi đè" xoá thật, lưới công cụ nói tiếng Việt, và hai phép đo còn nợ (XONG 22/11, đã kiểm trên máy)

Commit: `99d93f9` (ghi đè xoá nốt cũ ở chỗ đến + đếm đúng số nốt đặt được)
· `3e2031d` (lưới công cụ nhấn-giữ sang tiếng Việt qua tài nguyên chuỗi).

### Việc 1 — "Ghi đè" phải xoá nốt cũ ở chỗ đến

Nợ từ T36b, T37 và T39 đều không đụng tới.

**Gốc rễ đúng, không phải như brief tả.** Brief viết "nốt mới chỉ chồng lên nốt
đã có". Đúng một nửa: `TGMeasureManager.addNote` **đã tự xoá** nốt cũ nằm ở
**đúng cùng mốc thời gian và đúng cùng dây** (vòng *"Borro lo que haya en la
misma posicion"*, quét qua mọi voice). Thứ nó **không** xoá là nốt cũ nằm ở
**mốc thời gian khác** bên trong vùng đến, hoặc trên **dây khác**. Đó mới là
chỗ sinh ra hai con số chồng nhau trên tab. Biết đúng chỗ này quan trọng vì nó
quyết định phép thử: phải chọn một nốt cũ **khác dây** mới chứng minh được.

### Quyết định kiến trúc (đừng bàn lại)

**1. Phạm vi xoá = đúng VÙNG CHỌN ĐÃ DỊCH ĐI** (`TGScoreSelection.translated`),
tức đúng cái **bóng mờ nét đứt** người dùng đang nhìn trước khi bấm Xong. Không
xoá cả ô nhịp. Và **không tự viết vòng quét** "nốt nào nằm trong vùng này" —
dùng lại `TGScoreSelection.collectNotes`, là định nghĩa duy nhất của việc đó
(xem chú thích đầu lớp đó). Hai vòng quét song song chắc chắn lệch nhau.

Hệ quả tốt: cái bị xoá **đúng bằng cái người dùng vừa nhìn thấy**. Không có
luật thứ hai phải giải thích.

**2. Đọc trước, xoá sau, đặt cuối — nay là BỐN pha.** Pha đọc thứ hai (nốt ở
chỗ đến) phải đọc **xong** trước khi xoá bất cứ gì, cùng lý do đã ghi từ T36.

**3. Nguồn giao nhau với đích thì loại bằng phép so sánh ĐỒNG NHẤT ĐỐI TƯỢNG.**
Di chuyển 1–2 phách thì vùng nguồn và vùng đích chồng nhau; không loại thì lệnh
sẽ xoá mất chính cụm nốt đang chuyển — "bấm Di chuyển thì nhạc biến mất". Dùng
`==` chứ không `equals`: `TGNote` không định nghĩa `equals`, và hai nốt khác
nhau vẫn có thể bằng nhau về giá trị.

**4. Đường "Chèn ô nhịp" KHÔNG xoá gì** (`clearDestination = !insert`): ô nhịp
vừa chèn còn rỗng, xoá là việc thừa.

**5. Không thêm lệnh mới, không lồng lệnh có bộ hoàn tác.** Vẫn một bước hoàn
tác cho một thao tác (BẪY 21). `copyNotes` nhận thêm hai tham số, hai lệnh cũ
truyền vào.

**6. Không đặt được nốt nào thì KHÔNG xoá gì cả.** Phép thử "chỗ đến có ô nhịp
không" chuyển lên **pha đọc**. Trước T40 nó nằm ở pha đặt, nên một cú đặt vắt
ra ngoài cuối bài sẽ xoá nhạc ở chỗ đến rồi không đặt được gì — mất nhạc mà
không được gì. Nay nút sáng đỏ và bài hát còn nguyên.

### Lỗi câm thứ hai tìm ra khi làm

`copyNotes` **đếm số nốt đặt được bằng số lần gọi `addNote`**. Mà `addNote` gọi
`validateDuration`, không vừa ô nhịp thì nó **không làm gì và không báo gì cho
ai** — đúng họ hàng của BẪY 23. Nên `placed` là con số dối, và nút đỏ của T36b
sẽ không bao giờ sáng ở đường này. Nay đếm bằng `entry.note.getVoice() != null`:
nốt vừa `clone` ra có `voice == null` (xem `TGNote.clone`), chỉ khi được đặt
thật nó mới có voice.

### Việc 2 — lưới công cụ nhấn-giữ nói tiếng Việt

**Gốc rễ không phải thiếu bản dịch mà là chỗ đặt chuỗi.** 69 nhãn của lưới được
**viết cứng** trong `TGContextGridDialogController`, nên không có đường nào dịch
mà không sửa mã nguồn — và vì thế một nửa lưới đứng im bằng tiếng Anh từ đầu.

Nay `GridMenuItem` giữ **mã tài nguyên** (`R.string.ctxgrid_*`) thay cho
`String`: tiếng Anh ở `res/values` (mặc định), tiếng Việt ở `res/values-b+vi` —
đúng cách phần còn lại của app đang làm. Máy thật đặt `vi-VN` nên nó lấy bản
tiếng Việt. Tiêu đề và các đầu mục đã sẵn là tài nguyên, chỉ thiếu bản dịch.

**Vì sao có bộ nhãn RIÊNG chứ không dùng lại `action_*` đã có.** Ô chữ của lưới
rộng **60dp**, cỡ **9sp**, tối đa **2 dòng** rồi bị cắt. Chuỗi `action_*` là câu
đầy đủ cho bảng chọn — "Cực nhẹ (ppp)", "Ô nhịp đầu tiên" — không vừa. Lý do là
**độ dài**, không phải nghĩa; đã ghi hẳn điều đó vào `strings.xml` để không ai
nhét nghĩa mới vào bộ nhãn này.

Ký hiệu cường độ `ppp…fff` giữ nguyên và đánh dấu `translatable="false"`: đó là
ký hiệu nhạc, không dịch ở ngôn ngữ nào.

**Ba nhãn SAI NGHĨA bắt được khi rà, đã sửa:**

| Nhãn cũ | Trỏ tới lệnh | Đúng ra là |
|---|---|---|
| "Hammer" | `TGOpenHarmonicDialogAction` | **Âm bồi** (harmonic, không phải hammer-on) |
| "Nhân bản" | `TGAddNewTrackAction` | **Thêm bè** (không nhân bản gì cả) |
| "Dấu nghỉ" | `TGInsertRestBeatAction` | **Dấu lặng** (thuật ngữ nhạc lý đúng của rest) |

Thêm `track_manager_title` tiếng Việt ("Danh sách bè") — hộp thoại danh sách bè
còn ghi "Track List", thấy khi thử.

### Brief giao việc sai / thiếu ở đâu

1. **"Nốt mới chỉ chồng lên nốt đã có"** — chỉ đúng cho nốt ở mốc thời gian
   khác hoặc dây khác. Nốt ở **đúng cùng tick + cùng dây** thì engine đã ghi đè
   từ trước. Xem mục Việc 1 ở trên.
2. **"Dịch qua tài nguyên chuỗi, không viết cứng chuỗi trong code"** — brief nói
   như thể chỉ cần sửa bản dịch. Thực tế 69 nhãn **đang** viết cứng; việc thật
   là đổi `GridMenuItem` sang mã tài nguyên, lớn hơn brief hình dung.
3. **"Nếu có file `values-en/` thì giữ bản tiếng Anh ở đó"** — dự án **không**
   có `values-en/`; nó có `values-b+en/` (một bản dịch TuxGuitar cũ, không đầy
   đủ) còn tiếng Anh thật nằm ở `res/values` mặc định. Để tiếng Anh ở đó là
   đúng, không phải ở `values-b+en`.
4. **"T38 với bài NHIỀU BÈ: nếu mép trên rơi vào bè khác thì neo thành ô nhịp
   của bè đó"** — **không xảy ra được trong app hiện nay**. `TGLayout.
   DISPLAY_MULTITRACK` **không được đặt ở bất cứ đâu** trong nhánh Android (grep
   ra đúng các chỗ ĐỌC, không có chỗ ghi), nên `getTrackSelection()` luôn trả về
   bè của con trỏ và lớp vẽ **chỉ vẽ MỘT bè một lúc**. Bài nhiều bè vẫn chỉ hiện
   một khuông. Nợ này **không tồn tại**, không phải "chưa kiểm".

### Đã kiểm trên máy (Galaxy Tab R52Y509V2CY, bài thật `50 năm về sau.cg`)

Mọi mốc dưới đây là **ảnh chụp đã tự xem bằng Read tool**.

- **Di chuyển + Ghi đè, nguồn GIAO NHAU với đích** (chọn cả ô nhịp 2, dịch +1
  phách): cụm nốt `2 0 2 / 0 / 3 / 1` dịch sang phải đúng một phách, **không mất
  một nốt nào**; ô nhịp 2 mọc thêm hai dấu lặng ở đầu. Trong vùng bóng mờ rơi
  sang ô nhịp 3, nốt cũ `0` ở mốc đầu ô nhịp 3 **biến mất** đúng như phải thế,
  còn nốt `1` nằm **ngoài** bóng mờ thì **còn nguyên** — xoá đúng phạm vi.
- **Nhân bản + Ghi đè, nốt cũ KHÁC DÂY** (phép thử quyết định): chọn `2 2 0` ở
  ô nhịp 1, bấm ▶ Tiến 2 lần cho bóng mờ phủ lên nốt `3` của ô nhịp 2 — nốt `3`
  nằm ở **dây khác** với bản sao, nên engine không bao giờ tự xoá nó. Sau khi
  bấm Xong: ảnh cho thấy `2 2 0` nằm ở chỗ mới và **`3` đã biến mất**, trong khi
  nốt `1` ở ngay bên phải bóng mờ vẫn còn. Trước T40 chỗ đó sẽ là hai con số
  chồng nhau.
- **Hoàn tác và làm lại**, đo bằng **md5 của vùng bản nhạc** (xem BẪY 26 — ảnh
  chụp cả màn hình không bao giờ trùng vì có đồng hồ):
  - Di chuyển: sau thao tác `a52d1e9b…`, hoàn tác → ảnh trùng **từng điểm ảnh**
    với trạng thái trước đó, làm lại → `a52d1e9b…` trùng từng điểm ảnh.
  - Nhân bản: trước `f88f6b03…`, sau `383ee6f9…`, hoàn tác → `f88f6b03…`, làm
    lại → `383ee6f9…`. Mỗi cái **đúng một bước** hoàn tác.
- **Lưới công cụ tiếng Việt**: ảnh cho thấy tiêu đề **"Lưới công cụ"** và các
  đầu mục **Gần đây · Bài nhạc · Bè · Ô nhịp · Phách · Trường độ · Cường độ ·
  Hiệu ứng**. Toàn bộ nhãn tiếng Việt, **không còn chữ Anh nào** ngoài ký hiệu
  cường độ `ppp…fff` (cố ý). Chữ **không chồng, không bị cắt**: nhãn dài nhất
  ("Tăng nửa cung", "Giảm nửa cung", "Gõ/nhấc ngón", "Nốt đánh nhẹ") tự xuống
  **2 dòng** và hiện đủ. Hàng nào dài hơn màn thì trượt ngang được như cũ.
- **T38 trên bài 2 BÈ** (thêm bè bằng chính nút "Thêm bè" vừa dịch): cuộn hai
  ngón (bơm bằng `misc/testing/gen_multitouch.py`, hai ngón lệch nhau) chạy từ
  ô nhịp 1–4 sang 2–5 rồi sang 5–12, **không quét chọn, không bật lưới công cụ,
  không bị ném về con trỏ** (con trỏ vẫn ở ô nhịp 1). **Chụm phóng nhỏ**: mép
  trái đang ở ô nhịp 1 → sau khi phóng vẫn là ô nhịp 1. **Xoè phóng to**: mép
  trái đang ở ô nhịp 5 → sau khi phóng ô nhịp 5 **vẫn nằm trong khung nhìn**,
  lệch vào trong **chưa tới một ô nhịp** (mép trái rơi vào đuôi ô nhịp 4). Không
  phải triệu chứng của T38 (ném về đầu bài), nhưng cũng **không phải đúng mép** —
  xem Còn nợ.
- **Quét chọn ở màn hẹp 360dp** (`wm size 1080x2340` + `density 480` + ép dọc):
  quét chọn một ngón **chạy đúng**, vùng chọn ôm đúng `2 2 0`. Thanh công cụ
  hàng chính **6 nút vừa màn**, rộng ~1042/1080px, chữ đủ, không chồng, còn bo
  góc hai đầu. Hàng đặt chỗ **5 nút** cũng vừa, căn giữa. Đã **trả lại hết**:
  `wm size` và `wm density` in ra **không còn dòng Override**,
  `accelerometer_rotation` = 1.
- Logcat **không có lỗi nào của app** trong suốt phép thử.

### Hai lỗi phép đo lòi ra — ghi lại, CHƯA sửa (việc riêng)

**a. Thanh công cụ vùng chọn ĐÈ LÊN chip chế độ ở 360dp.** T36 đã ngờ chuyện
này ("có thể nằm dưới chip chế độ... chưa thấy khi thử"). Ở 360dp **thấy rồi**:
thanh chiếm gần trọn bề ngang nên nó phủ kín chữ `Xem / Soạn / Phát`. Không
chặn thao tác nào (thanh nằm trên, bấm vào thanh là trúng thanh), nhưng người
dùng mất chỗ đổi chế độ cho tới khi bỏ chọn. Hướng chữa: khi thanh và chip giao
nhau thì đẩy thanh **xuống dưới vùng chọn** thay vì lên trên.

**b. Neo khung nhìn khi PHÓNG TO lệch vào trong gần một ô nhịp.** `moveScrollTo`
chỉ bảo đảm ô nhịp neo **nằm trong** khung nhìn, không bảo đảm nó **sát mép
trái**. Ở mức phóng nhỏ (T38 đo) sai số này không thấy được; phóng to thì thấy.
Không phải hồi quy của T40.

### Còn nợ

- Hai lỗi (a) và (b) ngay trên — **việc riêng, chưa làm**.
- **Chưa làm A/B với bản trước T40.** Bằng chứng "nốt cũ bị xoá" đến từ việc
  chọn một nốt **khác dây** (engine không bao giờ tự xoá nốt khác dây) chứ
  không từ việc dựng lại bản cũ rồi so. Đủ chắc, nhưng nói thẳng là chưa A/B.
- **Chưa thử Ghi đè vắt qua cuối bài** (đường "không đặt được nốt nào thì không
  xoá gì"): đọc được từ mã nguồn, chưa dựng được tình huống trên máy.
- **`values-b+en/` vẫn thiếu các chuỗi mới** — không sao, nó rơi về `res/values`
  (cũng là tiếng Anh). Các ngôn ngữ còn lại cũng vậy: lưới sẽ hiện tiếng Anh.
- **Dãy cường độ `ppp…fff` dùng CHUNG một `actionName`** (`TGChangeVelocityAction`)
  nên 8 ô đó không phân biệt được nhau, và danh sách "Gần đây" chỉ nhớ được một
  ô duy nhất cho cả tám. Lỗi có từ trước T40, không thuộc T40.
- Ảnh chụp của phiên này còn nằm trong `/sdcard` của máy (`t40_*.png`) và bài
  thử ở `/data/data/com.jay.chickenguitar/files/t40/` — **đã xoá khi đóng việc**.


## T41 — bốn việc, TẤT CẢ XONG 22/11 (việc 1 chip · việc 2 neo khung nhìn · việc 3 cường độ · việc 4 dấu A/B)

Commit: `c82e6e0` (việc 1) · `5886c06` (việc 2) · `9e2b244` (việc 3) ·
`05b8b33` (việc 4). Cả bốn việc đã làm xong và đã kiểm trên máy thật; chỗ nào
chưa kiểm được thì ghi rõ ở mục "Còn nợ" cuối T41.

### Việc 1 — thanh công cụ vùng chọn ĐÈ KÍN chip chế độ ở màn hẹp

Nợ T40 đo được ở 360dp: thanh chiếm gần trọn bề ngang nên phủ kín chip
`Xem / Soạn / Phát`. Không chặn thao tác nào (bấm vào thanh là trúng thanh),
nhưng người dùng mất chỗ đổi chế độ cho tới khi bỏ chọn.

**Quyết định kiến trúc (đừng bàn lại):**

1. **Né theo chiều DỌC, không né sang ngang.** Ở 360dp thanh rộng ~1056/1080px
   nên không còn chỗ trống bên trái hay bên phải để dịch ngang — mọi phương án
   "đẩy thanh sang bên" đều là ảo tưởng về số học. Đường duy nhất còn lại là
   **đặt thanh xuống dưới vùng chọn** khi nó giao với chip.
2. **Chỉ đổi `translationY`, KHÔNG thêm `requestLayout`.** T39 đã bỏ hết lời gọi
   `requestLayout` trong lớp này để thanh không nhảy ngang dưới ngón tay đang
   giữ mũi tên; việc này không đưa cái đó trở lại. Hàng đặt chỗ vẫn đi nhánh
   `placeRow` thoát sớm trong `syncTo` nên vẫn đứng yên tuyệt đối.
3. **Căn bề ngang TRƯỚC khi quyết định trên/dưới.** Phép thử "có phủ chip không"
   phải hỏi về đúng chỗ thanh SẼ nằm sau khi đã kẹp vào mép màn, không phải chỗ
   mong muốn. Thứ tự cũ (quyết định y rồi mới kẹp x) sẽ trả lời sai ở mép màn.
4. **Hỏi chip bằng `getLeft()/getTop()`, không quy đổi qua toạ độ màn hình.**
   Chip `R.id.tgModeSwitch` và thanh này là **hai con của cùng một**
   `FrameLayout` (`main_body`, xem `view_main.xml`), nên toạ độ bố cục của chip
   đã cùng hệ với `translation` của thanh. Tìm chip **một lần rồi nhớ lại**:
   hàm này chạy trong vòng vẽ.
5. **Dưới không đủ chỗ thì THÀ để nguyên ở trên.** Đẩy thanh ra ngoài màn hình
   là mất hẳn thanh, tệ hơn hẳn việc che chip.

**Đã kiểm trên máy (Galaxy Tab R52Y509V2CY, bài thật `50 năm về sau.cg`).**
Mọi mốc dưới đây là **ảnh chụp đã tự xem bằng Read tool**:

- **A/B thật ở 360dp** (`wm size 1080x2340` + `density 480` + ép dọc), **cùng
  một cú quét chọn, cùng một toạ độ**: bản **trước** T41 — thanh nằm đè lên
  chip, ảnh cho thấy chữ `Xem` và `Phát` bị thanh phủ, chỉ còn viên `Soạn` màu
  cam ló ra dưới mép bo tròn của thanh. Bản **sau** T41 — thanh nằm **dưới**
  vùng chọn, chip `Xem / Soạn / Phát` hiện **đủ ba chữ, không bị che**.
- **Không hồi quy đường "ở trên"**: ở cỡ màn gốc (2304×1440, density 280), quét
  chọn ở nửa trái bản nhạc → thanh vẫn nằm **TRÊN** vùng chọn như cũ, và chip ở
  góc phải vẫn đọc được (hai thứ không giao nhau nên nhánh mới không chạy).
- **Không hồi quy "thanh đứng yên khi đặt chỗ"**: bấm `Di chuyển` → hàng
  `◀ Lùi · ▶ Tiến · Ghi đè · ✓ Di chuyển · ✕ Huỷ` hiện ra **đúng tại chỗ cũ**;
  giữ mũi tên 1,8 giây rồi chụp lại → thanh **không nhúc nhích một pixel nào**.
- Đã **trả lại hết** `wm size` / `wm density` / `accelerometer_rotation`.
- Logcat không có lỗi nào của app.

### Việc 2 — neo khung nhìn khi PHÓNG TO: XONG 22/11, đã kiểm trên máy

Commit: `5886c06`.

**Bệnh.** Cái neo của T38 chỉ lưu **số ô nhịp** (`viewportAnchorMeasure`), nên khi
phục hồi nó chỉ đưa được **đầu ô nhịp** về mép và **mất phần người dùng đã cuộn
VÀO TRONG ô nhịp đó**. Sai số tối đa bằng một bề rộng ô nhịp. Phóng nhỏ ô nhịp
hẹp nên không ai thấy; phóng to ô nhịp rộng ra nên lộ (BẪY 27).

**Brief của phiên trước SAI một mắt xích — ghi lại để không ai đi nhầm đường.**
Brief viết *"`moveScrollTo` chỉ bảo đảm ô nhịp neo nằm trong khung nhìn, không
bảo đảm nó sát mép trái"*. **Không đúng**: nhánh `force` đặt thẳng
`scroll = scrollX + mX − marginWidth`, ô nhịp neo **về đúng mép** rồi. Bệnh nằm
ở chỗ khác: *đầu* ô nhịp về mép mới là sai, vì chỗ đang xem không ở đầu ô nhịp.

**Cách chữa đã làm (đúng như bản thiết kế đã chốt, không có chỗ nào phải đổi).**

- `captureViewportAnchor()` ghi thêm **TỶ LỆ**: `ratioX = −posX / width(layout)`,
  `ratioY = −posY / ts.getSize()`. Lưu **tỷ lệ chứ không phải pixel** — tỷ lệ
  không phụ thuộc mức phóng nên sống được qua lần nạp lại bố cục.
  (BẪY 16: `getPosX()` đã là toạ độ màn hình nên "mép khung nhìn" chính là 0.)
- **Tỷ lệ được phép ÂM** và phải để nó âm: ở đầu bài ô nhịp 1 bắt đầu tại
  `posX = lề đầu dòng > 0`, tỷ lệ âm đó khi phục hồi đưa nó về lại đúng cái lề
  ấy. Kẹp tỷ lệ vào `[0;1]` là làm hỏng trường hợp này.
- Đường riêng `scrollToAnchor(measure, area)`:
  `target = scrollX + posX − (area.getX() − ratioX × bề_rộng_MỚI)`, kẹp bằng
  `applyScroll` (đã có sẵn, kẹp `[0; maximum]`). Trục Y làm y hệt.
- **Không sửa `moveScrollTo`.** Tham số `force` thành code chết → đã xoá, phép
  thử "chỉ chỉnh khi cần" trả về nguyên bản.
- `scrollToAnchor` **luôn trả `true`** kể cả khi giá trị cuộn không đổi: vòng vẽ
  dựa vào đó để nuốt `caret.hasChanges()` của đúng lần vẽ ấy.
- Cờ `layoutReloaded` vẫn chỉ đặt ở `TGSongViewController.scale()`.

### Đã kiểm trên máy (Galaxy Tab R52Y509V2CY, bài thật `50 năm về sau.cg`)

Cử chỉ hai ngón bơm bằng `misc/testing/gen_multitouch.py`. Chế độ **Soạn** (bản
nhạc phẳng, không phối cảnh) để đo được bằng pixel. Cách đo: tìm **chữ số ô nhịp
màu đỏ** trên ảnh chụp bằng Pillow rồi so toạ độ x trước/sau — chắc hơn đếm vạch
nhịp bằng mắt, vì vạch nhịp dễ bắt nhầm chân nốt.

- **A/B thật, cùng một kịch bản, bản TRƯỚC và bản SAU bản sửa.** Trước khi phóng,
  mép trái nằm trong **đuôi ô nhịp 6** (số `7` ở x=70, tức gần hết ô nhịp 6 đã
  cuộn qua). Bản **trước**: phóng to xong **số `6` bị kéo về x=27** — đầu ô nhịp
  neo nhảy về sát mép, và số `7` đi tới **x=746** trong khi chỗ đáng lẽ của nó là
  **155** → **lệch 591 px, gần đúng một bề rộng ô nhịp**. Đúng y triệu chứng chủ
  dự án tả. Bản **sau**: số `7` đi từ **x=120 tới x=268**, đúng bằng
  `120 × 2,21` (2,21 là hệ số phóng đo được từ khoảng cách giữa các ô nhịp); các
  số ô nhịp khác (`8`, `9`, `10`) đều khớp trong **3 px**.
- **Phóng nhỏ**: số ô nhịp 4..7 từ `[16, 566, 1308, 2048]` về
  `[6, 243, 561, 878]` — đúng bằng nhân `0,4286` cho cả bốn, tức **mép trái màn
  hình là điểm cố định**, không xê dịch.
- **Không hồi quy T38 (a)**: ba cú cuộn hai ngón liên tiếp đưa màn hình từ ô nhịp
  1 tới ô nhịp 4–7 và **đứng yên sau 3 giây** (hai ảnh chụp cách nhau 3 giây cho
  cùng một bộ toạ độ), trong khi con trỏ vẫn ở ô nhịp 1 — **không bị ném về con
  trỏ**.
- **Không hồi quy T38 (b)**: đang xem ô nhịp 7–10, bấm **mũi tên dịch con trỏ
  thật** → màn hình **chạy về ô nhịp 1** nơi con trỏ đang đứng, đúng như cũ.
- Logcat không có lỗi nào của app.

### Còn nợ của việc 2

- **Chỉ thử ở bố cục NGANG.** Trục Y đi cùng một công thức và cùng một đường mã,
  nhưng bố cục dọc (dạng trang) chưa ai dựng được tình huống để chụp.
- **Chưa thử bài nhiều bè.** Giống T38: nếu mép trên rơi vào bè khác thì neo sẽ
  là ô nhịp của bè đó.
- **Chưa đo lại khung hình.** Việc 2 không thêm gì vào vòng vẽ — nó thay một
  phép đặt giá trị cuộn bằng một phép đặt giá trị cuộn khác, chạy **một lần**
  mỗi cú phóng.

### Việc 3 — dãy cường độ `ppp…fff`: XONG 22/11, đã kiểm trên máy

Commit: `9e2b244`.

**Bệnh (đúng như đã truy ra).** `TGContextGridDialogController.performActualAction`
gọi `TGActionManager.execute(actionName)` — không truyền thuộc tính nào, tức là
lấy **ngữ cảnh mặc định**, mà `TGActionContextFactoryImpl` đã điền sẵn
`ATTRIBUTE_VELOCITY = caret.getVelocity()`. Nên cả tám ô đều đặt lại đúng giá
trị đang có: không làm gì, không báo gì. Mục "Gần đây" nhớ sai cũng từ đây.

**Cách chữa đã làm.** `GridMenuItem` mang thêm một **túi thuộc tính**
(`getAttributes()`, không bao giờ null) và một **khoá riêng** cho mục "Gần đây"
(`getRecentKey()`, mặc định = `actionName` nên các ô cũ và các mục đã lưu từ
trước không hỏng). Tám ô cường độ dựng bằng `GridMenuItem.withAttribute(...)`
với `TGVelocities.PIANO_PIANISSIMO … FORTE_FORTISSIMO` và hậu tố khoá
`"#ppp" … "#fff"`. `performActualAction` dựng
`TGActionManager.createActionContext()`, đổ thuộc tính của ô vào rồi
`execute(name, context)` — vẫn qua interceptor và pre/post listener nên bộ hoàn
tác và cập nhật giao diện không mất gì.

**Danh sách ô khác cùng bệnh: KHÔNG CÓ.** Đã soi `ATTRIBUTE_*` của mọi lệnh
không-phải-hộp-thoại trong lưới: chúng chỉ đọc các thuộc tính kiểu "đối tượng
đang trỏ tới" (`TRACK` / `MEASURE` / `HEADER` / `BEAT` / `VOICE` / `NOTE` /
`NOTE_RANGE` / `DURATION`) hoặc tự mang hằng số `VALUE` của mình
(`TGSet*DurationAction`). `ATTRIBUTE_VELOCITY` ở `TGChangeTiedNoteAction` và
`TGChangeDeadNoteAction` là cường độ cho **nốt mới sinh ra** — đúng, không phải
bệnh. Vậy BẪY 29 hết sau commit này.

### Đã kiểm trên máy (Galaxy Tab R52Y509V2CY, bài thật `50 năm về sau.cg`)

Cường độ **không vẽ ra trên bản nhạc**, nên phép kiểm đi bằng hai đường khác
nhau, cả hai đều là bằng chứng đọc được:

- **Xuất MIDI rồi đọc byte velocity.** Đặt `ppp` cho nốt 1, `mf` cho nốt 2,
  `fff` cho nốt 3 của ô nhịp 1 rồi `Lưu dạng → Export MIDI`, kéo file về và
  phân tích: ba nốt đó mang **velocity 15 / 79 / 127** đúng bằng
  `TGVelocities.PIANO_PIANISSIMO / MEZZO_FORTE / FORTE_FORTISSIMO`, mọi nốt
  khác của bài vẫn 95 (`FORTE`, mặc định). Bản xuất làm **trước** khi bấm ba ô:
  cả ba nốt đều 95. `MidiSequenceParser.getRealVelocity` đọc thẳng
  `note.getVelocity()` nên đây là giá trị thật trong mô hình.
- **Hoàn tác.** Đọc `note.getVelocity()` của nốt 1 qua một bản dựng có log tạm
  (log đã gỡ trước khi commit): **95 → (bấm ppp) 15 → (bấm hoàn tác) 95**.
- **Mục "Gần đây".** Sau khi bấm ba ô khác nhau, lưới mở lại hiện **ba mục
  riêng biệt** `fff · mf · ppp` (ảnh chụp đã tự xem), đứng trước `Thông tin` và
  `Thêm bè`. Trước bản sửa cả tám ô chung một khoá nên chỉ nhớ được một mục.

### Bản thiết kế sai một chỗ — và một bẫy mới

Mục này trước đây viết: *"Cách xem kết quả bằng mắt: mở Ngăn kéo → mục cường độ
(`TGVelocityMenu`, nhãn `action_menu_dynamic`), nó đánh dấu ô đang được chọn"*.
**Không làm được**: `TGMainDrawerToolsListAdapter` được dựng và được
`attachListeners()`, nhưng **không ai gọi `fillListView` cho nó** — tab
`R.id.main_drawer_tools_tab` trong `view_main_drawer.xml` đã bị thay bằng trang
quản lý tài khoản ("Tài khoản"). Nên cả mười mục công cụ của ngăn kéo, trong đó
có `TGVelocityMenu`, **không có đường nào vào từ giao diện**. Xem BẪY 31.

Và một bẫy đo đạc: **chạm vào con số trên tab dễ trượt lên một dây** — xem BẪY 32.

### Việc 4 — dấu đoạn lặp A/B màu đen: XONG 22/11, đã kiểm trên máy

Commit: `05b8b33`.

**Bệnh.** `TGMeasureImpl.paintLoopMarker` tô một hình vuông đặc cạnh
`loopMarkerSpacing − 1` tại `TGTrackSpacing.POSITION_LOOP_MARKER` (sát mép trên
ô nhịp), màu lấy từ `TGSongViewStyles.kt` nơi
`loopSMarkerColor = loopEMarkerColor = UIColorModel(0,0,0)` — đen, thừa kế từ
TuxGuitar máy tính. Chỉ hiện khi `pm.isLoop()`.

**Đã làm.** `loopSMarkerColor = UIColorModel(102, 187, 106)` (xanh
`0xFF66BB6A`, đúng `TGPlayDeckView.COLOR_ACCENT`) và
`loopEMarkerColor = UIColorModel(255, 179, 0)` (cam `0xFFFFB300`). Chỉ hai hằng
số màu, không đụng engine.

### Đã kiểm trên máy (Galaxy Tab R52Y509V2CY, bài thật `50 năm về sau.cg`)

- Vào chế độ **Phát**, kéo tay cầm **B** của thanh A/B (T31b) sang trái tới khi
  bản điều khiển ghi **"Lặp ô 1–3 · bài 35 ô"** và hai nút A, B sáng xanh.
- Đổi sang chế độ **Xem** rồi chụp (dấu này không phụ thuộc chế độ, đó là cách
  phân biệt chắc chắn nó với mọi thứ của chế độ Phát). Trên ảnh: một ô vuông
  **XANH** ~20×14px ở `(39..58, 251..264)` nằm sát mép trên **đầu ô nhịp 1**, và
  một ô vuông **CAM** ở `(2204..2212, 358..367)` nằm sát mép trên **cuối ô nhịp
  3** (đúng vạch sang ô nhịp 4). Màu đo trên ảnh là `(123,185,114)` và
  `(244,182,63)` — chính là hai màu mới sau khi hoà với nền trắng. **Không còn
  ô vuông đen nào.**
- Kéo tay cầm B về hết bên phải để tắt đoạn lặp rồi chụp lại: **cả hai dấu biến
  mất hẳn**, quét lại toàn dải mép trên không còn điểm ảnh xanh hay cam nào.

**Bản thiết kế sai một chỗ nhỏ:** mục này (và lời giao việc) nói hai tay cầm A/B
trên bản điều khiển là "xanh cho A, cam cho B". Thật ra trên `TGPlayDeckView`
**cả hai nút A và B đều dùng `COLOR_ACCENT` xanh**; cam `0xFFFFB300` đang dùng
cho nút nhịp (metronome) và cho nhịp nháy của dòng khoá. Vẫn giữ quyết định
"A xanh, B cam" vì hai dấu trên bản nhạc **phải phân biệt được đầu với cuối**,
mà hai ô vuông cùng màu thì không.

### Còn nợ

- **Chưa sửa (và không thuộc việc được giao):** mười mục công cụ của ngăn kéo
  (`TGMainDrawerToolsListAdapter`: Sửa · Xem · Bài nhạc · Bè · Ô nhịp · Phách ·
  Trường độ · **Cường độ** · Hiệu ứng · Điều khiển) không có đường vào từ giao
  diện — xem BẪY 31. Đây là chỗ duy nhất của app **nhìn thấy được** cường độ
  đang chọn, nên nợ này làm cường độ thành một giá trị người dùng đặt được mà
  không bao giờ đọc lại được.
- **Chưa thử đoạn lặp ở bố cục nhiều dòng:** mới chụp được ở một dòng. Dấu A
  nằm ở đầu dòng nên không biết ở dòng thứ hai trở đi nó có bị lề đầu dòng che
  không.
- **Không đo lại khung hình:** việc 3 chỉ thêm vài phép đặt thuộc tính trong
  đường đã có; việc 4 chỉ đổi hai hằng số màu.
- Việc 1 **chưa thử ở bố cục dọc nhiều dòng**: khi vùng chọn nằm ở dòng cuối màn
  hình thì nhánh "dưới không đủ chỗ → để nguyên ở trên" sẽ chạy, và lúc đó thanh
  vẫn che chip. Đọc được từ mã nguồn, chưa dựng được tình huống trên máy.
- Việc 1 **chưa đo lại khung hình**: nó chỉ thêm một phép so hình chữ nhật trong
  đường đã có, và chip được tìm một lần rồi nhớ.

---

## T42 — bỏ giới hạn "3 lần lưu mỗi ngày" ở bản DEBUG (23/11) — XONG

**Vì sao:** giới hạn 3 lần lưu/ngày chặn chính việc kiểm thử; một Agent đêm
trước bị chặn giữa lúc đang kiểm. Chủ dự án chốt: **bản debug bỏ giới hạn, bản
release giữ nguyên.**

### Đã làm (2 file, 27 dòng thêm, không xoá dòng nào)

- `android/ChickenGuitar-android/build.gradle` — bật `buildFeatures.buildConfig
  true` để module thư viện có `app.chickenguitar.android.BuildConfig.DEBUG`.
  (Ghi chép cũ nói module library "không có BuildConfig" — nay đã hết đúng.)
- `.../manager/ads/SaveLimitManager.kt` — thêm
  `private val unlimitedSavesForDebugBuild = BuildConfig.DEBUG`, rồi
  `canSaveNonPremium()` trả `true` sớm và `incrementSaveCount()` thoát sớm khi
  cờ đó bật. **Không xoá** mã kiểm tra giới hạn, **không xoá** hộp thoại, không
  đụng logic Premium nào khác.

**Chọn sửa ở manager chứ không ở hai action:** cả
`action.storage.save-document` và `action.storage.save-document-as` đều hỏi
cùng một `SaveLimitManager`. Một đường tránh ở đó là đủ cho cả hai; sửa ở từng
action thì hai chỗ sẽ lệch nhau.

**Bộ đếm thật không bị làm bẩn:** `incrementSaveCount()` thoát trước khi ghi, và
`canSaveNonPremium()` trả về trước khi gọi `getTodaySaveCount()` nên cũng không
kích hoạt `resetIfNewDay()`. Bản debug không chạm một byte nào vào
`shared_prefs/save_limit.xml`.

### Đã kiểm trên máy thật (Galaxy Tab R52Y509V2CY)

Dựng `:apk:assembleDebug` **xanh**, cài, mở app, **lưu 5 lần liên tiếp**:

- Lần 1: nút Lưu → bảng chọn định dạng → "ChickenGuitar 2.0" → hộp chọn file
  của hệ thống → đặt tên `t42-luu.cg` → LƯU. File sinh ra thật: **792 byte,
  07:05**.
- Lần 2–5: mỗi lần bấm nút Lưu, file **được ghi lại thật**, mốc thời gian nhích
  từng lần: `07:05:47` → `07:05:52` → `07:05:57` → `07:06:01`.
- **Thấy gì trên ảnh:** cả 5 ảnh chụp sau mỗi lần lưu **giống hệt nhau từng
  byte** (md5 `acec42a4…`) và đều là màn soạn nhạc bình thường — thanh tiêu đề
  "Chưa có tên.", thanh công cụ xanh ngọc, một ô nhịp rỗng, bộ ba Xem/Soạn/Phát
  ở góc phải. **Không có hộp thoại "Hết lượt lưu trong ngày" nào ở bất kỳ lần
  nào.** (Với giới hạn cũ thì lần thứ 4 đã phải hiện hộp thoại.)
- Bộ đếm trước và sau phép thử **y nguyên**: `today_count=3`,
  `last_date=20261122` — đúng như thiết kế, bản debug không đọc cũng không ghi.
- Bài thật `/sdcard/Download/50 năm về sau.cg` còn nguyên: **4441 byte,
  2026-07-03 19:05:50**. File thử đã xoá, `stay_on_while_plugged_in` trả về `0`.

### Bản release KHÔNG bị nới — kiểm bằng ĐỌC MÃ, không kiểm trên máy

**Vì sao không kiểm trên máy:** dựng và chạy bản release trên máy lập trình làm
quảng cáo thật chạy → AdMob tính là lưu lượng gian lận → khoá tài khoản. Luật
tuyệt đối của dự án.

Lập luận: điều kiện duy nhất là `BuildConfig.DEBUG`, đọc một lần vào
`unlimitedSavesForDebugBuild` (`private val`, `grep` ra đúng 4 dòng: 1 dòng gán,
2 dòng đọc, 1 dòng trong bình luận — **không ai ghi lại nó**). `BuildConfig` do
Gradle sinh theo biến thể; bản debug sinh ra tại
`ChickenGuitar-android/build/generated/source/buildConfig/debug/app/chickenguitar/android/BuildConfig.java`
với `DEBUG = Boolean.parseBoolean("true")`, bản release sinh file tương ứng với
`false`. Module này là `project(':chickenguitar-android')` của `:apk`, nên
Gradle nối đúng biến thể: `:apk:bundleRelease` kéo thư viện release. Không có
cờ tay, không có `SharedPreferences`, không có biến môi trường nào xen vào
được.

**NHẮC TRƯỚC KHI XUẤT BẢN: phải kiểm lại giới hạn lưu còn nguyên ở bản
release** — thêm vào checklist cùng chỗ với `FORCE_TEST_ADS = false`.

### Các giới hạn KHÁC đang chặn việc test — chưa nới, chờ chủ dự án quyết

Tất cả đều đi qua `PremiumStatusRepository.isPremium` (**khác đường mã** với
giới hạn lưu), nên không tự nới:

| Chỗ | Chuyện gì xảy ra với người chưa Premium |
|---|---|
| `TGOpenDocumentAction` | Mỗi lần **mở file** đều hiện hộp mời nâng cấp; bấm "Để sau" thì vẫn mở được, nhưng phải xem quảng cáo xen giữa |
| `TGTrackManagerDialogController` | **Quản lý bè** bị chặn |
| `TGLyricsDialogController` | **Lời bài hát** bị chặn |
| `TGTextDialogController` | **Chèn chữ** bị chặn |
| `TGMeasurePasteDialogController` | **Dán ô nhịp** bị chặn |
| `TGViewOptionsDialogController` | **Tuỳ chọn hiển thị** bị chặn |
| `TGStorageLoadSettingsAction` | Đi qua `requirePremiumFeature` — chặn cứng, lại còn phải có tài khoản Firebase |

Không thấy giới hạn số lần **xuất file** riêng: xuất file đi qua chính
`save-document-as`, nên nó đã được nới cùng lúc.

## T43 — Quản lý bè thành nhà của mọi thứ thuộc bè (23/11) — XONG phần chính

**Vì sao:** 10 trình đơn Ngăn kéo chết (BẪY 31) đã lấy mất ba thứ cơ bản: đổi
**nhạc cụ MIDI** của bè, **lên dây**, và **solo bè**. Ba hộp thoại lõi vẫn còn
trong mã nhưng không còn cửa vào.

**Quyết định kiến trúc (chủ dự án chốt, đừng bàn lại):** KHÔNG dựng lại tab
trình đơn cũ. Mọi thứ thuộc về **bè** về **hộp thoại Quản lý bè**. Không thêm
mục nào vào giao diện chính.

### Việc 0 — bản DEBUG coi như đã có Premium

`PremiumStatusRepository.kt`: thêm `premiumUnlockedForDebugBuild = BuildConfig.DEBUG`
và `isPremium` phát ra một flow hằng `true` khi cờ đó bật. **Một chỗ duy nhất** —
cùng khuôn T42. Không xoá logic Firestore/RevenueCat, không đụng mua hàng.
Thêm vào checklist upload Play trong `CLAUDE.md`.

**BRIEF SAI, và đây là chỗ đáng nói:** brief (và bảng trong T42) viết rằng
`TGTrackManagerDialogController`, `TGLyricsDialogController`, `TGTextDialogController`,
`TGViewOptionsDialogController`, `TGMeasurePasteDialogController` **"bị chặn"**
với người chưa Premium. **Không đúng.** Đọc mã: cả năm chỗ chỉ dùng
`isPremium()` để quyết định **có nạp banner quảng cáo trong hộp thoại hay không**
— `if (!isPremium) { nạp banner } else { bannerContainer.GONE }`. Không có
`return`, không có hộp mời nâng cấp. Hộp thoại **vẫn mở được** với người chưa
Premium từ trước tới giờ. Đã kiểm trên máy: mở Quản lý bè bằng nút thanh công cụ
→ ra ngay, không hộp mời nào. Cái thật sự đi qua cổng Premium chỉ có
`TGStorageLoadSettingsAction` (`requirePremiumFeature`).

Nới vẫn đáng làm, nhưng lý do thật là: **Premium = không quảng cáo**, nên bản
debug nay không còn đường nào nạp banner/interstitial thật trên máy lập trình.

### Việc 1 — những gì đã làm

**(a) Nút Solo** cạnh nút loa trong `item_track_manager.xml`. Hai hình mới
`cg_solo_on` / `cg_solo_off` (chữ S trong vòng tròn, bản bật nét dày hơn), và
**màu** đổi theo trạng thái: `dark_orange #CC7000` khi đang solo, màu theme khi
tắt. Nút **hiện trạng thái** `track.isSolo()`, không phải nút bấm suông.
Hàng bè nay cao 48dp, hai nút 44dp.

**(b) Trang "Cài đặt bè"** (`dialog_track_settings.xml`): chạm vào hàng bè mở ra
một thẻ 2×2 — **Nhạc cụ · Lên dây · Tên · Nhân đôi bè** — mỗi ô 104dp, biểu
tượng + nhãn. Bè gõ thì ô thứ hai đổi thành **Số dòng** (hỏi
`songManager.isPercussionChannel(song, track.getChannelId())`, đúng cách
`TGTrackMenu` cũ làm). Cử chỉ nhấn đúp để đổi tên **vẫn còn**.

**(c) Ba lệnh mới**, đăng ký đủ **CẢ HAI** nơi (`TGActionInstaller.installAction`
+ `TGActionConfigMap.map`, cờ `LOCKABLE | SYNC_THREAD`, `UPDATE_ITEMS_CTL` —
giống `TGOpenTrackNameDialogAction`):
`action.open.trackchannel.dialog` · `action.open.tracktuning.dialog` ·
`action.open.trackstringcount.dialog`.

Ba lệnh này **không** dùng `activity.openDialog(...)`. Lý do: `openDialog` đặt
`isDialogShowing = true` và **tắt thanh công cụ**, rồi trông chờ
`AlertDialog.setOnDismissListener` gọi `resetDialogState()` để bật lại. Chúng tự
dựng `TGDialogContext` từ chính `TGActionContext` rồi gọi `showDialog` — nhờ vậy
`ATTRIBUTE_TRACK` người gọi truyền vào **đi tới được** hộp thoại.

**(d) Ba hộp thoại viết lại cho đúng khuôn của app.** Bản gốc TuxGuitar là
`TGModalFragment` — chúng **THAY cả bản nhạc** bằng một TRANG toàn màn hình kiểu
máy tính. Chủ dự án nhìn thấy và bác: *"không phải hộp thoại"*. Nay có
`TGTrackSheet` (khung chung: `MyCustomAlertDialogTheme` + nền trong suốt để lộ bo
góc + `TGDialogUIUtils.applyStandardSize`) và ba lớp dùng nó:

| Mới | Thay cho | Nội dung |
|---|---|---|
| `TGTrackChannelSheetController` | `TGTrackChannelDialogController` | danh sách kênh (ô 56dp, dấu ✓) + một dòng **"Tiếng: …"** mở bảng 128 tiếng |
| `TGTrackTuningSheetController` | `TGTrackTuningDialogController` | **Số dây** · một dòng **−/+** cho từng dây · **Dịch giọng (capo)** |
| `TGTrackStringCountSheetController` | `TGTrackStringCountDialogController` | một dòng **−/+** |

Không dùng Spinner, không ô nhập số: mọi thứ là nút bấm 44–56dp.
**Ba lớp fragment cũ vẫn còn nguyên** (`TGTrackMenu` chết vẫn trỏ vào chúng),
chỉ không còn ai gọi từ đường sống.

**(e) Sửa một lỗi LÀM CHẾT APP nằm im trong `view_channel_list_item.xml`** — xem
BẪY 34. Bắt buộc phải sửa vì trang danh sách kênh nằm trên đúng đường mà việc
này mở ra.

### Đã thấy gì trên ảnh (máy thật Galaxy Tab R52Y509V2CY, bài `50 năm về sau`)

- **Quản lý bè** mở từ nút thanh công cụ: hộp thoại kính bo góc, một hàng
  `track 1`, nút tròn cam chọn bè, chữ **S** trong vòng tròn, loa. **Không có
  banner quảng cáo** (vùng banner GONE vì debug = Premium), **không có hộp mời
  nâng cấp**.
- **Solo**: bấm S → vòng tròn và chữ S chuyển **cam đậm, nét dày**. Đóng hộp
  thoại rồi mở lại: **vẫn cam** → `track.isSolo()` thật sự đổi. Bấm Hoàn tác →
  S trở lại **trắng mảnh**.
- **Cài đặt bè**: thẻ nền xanh đen đậm, tiêu đề "Cài đặt bè", dòng tên
  `track 1`, bốn ô vuông bo góc với biểu tượng phím đàn / đàn ghi-ta / bút /
  hai tờ chồng nhau.
- **Nhạc cụ** (hộp thoại mới): tiêu đề "Nhạc cụ", hai dòng kênh
  `Unnamed 1` (có ✓) và `instrument.drumkit 1`, dòng `Tiếng: Tiếng #25`, hai nút
  `Thôi` / `OK`. Chạm dòng "Tiếng" → hộp "Chọn tiếng" cuộn được, 128 dòng.
  Chọn `Tiếng #0` → OK → **mở lại hộp thoại thấy `Tiếng: Tiếng #0`** (đọc lại từ
  mô hình). Hoàn tác → quay về `#25`.
- **Đổi kênh sang `instrument.drumkit 1`** → bản nhạc **vẽ lại thành ký âm bộ
  gõ** (mất khoá Sol, nốt dồn về một dòng), và mở lại Cài đặt bè thì ô thứ hai
  **đổi từ "Lên dây" sang "Số dòng"**. Hoàn tác → trở lại như cũ.
- **Lên dây** (hộp thoại mới): `Số dây − 6 +`, `Dây 1 − E5 +`, `Dây 2 B4`,
  `Dây 3 G4`, `Dây 4 D4`, `Dây 5 A3`, cuộn tiếp tới `Dây 6` và
  `Dịch giọng (capo)`. Bấm `−` hai lần ở Dây 1 → `D5`; OK; **mở lại vẫn là
  `D5`**.
- **Số dòng** (hộp thoại mới): một dòng `Số dòng − 6 +`. Bấm `+` ba lần → OK →
  **khuông tab trên bản nhạc từ 6 dòng thành 9 dòng** (đếm trên ảnh cắt). Hoàn
  tác → về 6 dòng.
- **Nhân đôi bè**: danh sách từ **1 hàng thành 2 hàng**, cả hai tên `track 1`.
- **Ba vùng chạm**: bấm S ở hàng 2 → chỉ hàng 2 đổi; bấm loa hàng 2 → loa gạch
  chéo, **không** mở trang cài đặt; bấm vùng tên hàng 2 → mở trang cài đặt **và**
  chuyển bè đang chọn sang hàng 2. Không lẫn lần nào.
- **Tên**: mở hộp đổi tên cũ (dùng chung với cử chỉ nhấn đúp), đổi thành
  `Be thu 2` → danh sách hiện tên mới ngay.

### Chưa làm được / còn lệch — phiên sau đọc kỹ chỗ này

1. **Tên tiếng MIDI là con số, không phải "Acoustic Guitar".**
   `MidiPlayer.getInstruments()` trên máy này trả mảng **rỗng**, nên bảng chọn
   lui về `Tiếng #0 … Tiếng #127`. Chọn được và **đổi tiếng thật**, chỉ là không
   đọc được tên. Đây cũng là lý do trang sửa kênh cũ có Spinner "Program"
   **trống trơn** (`createInstrumentPrograms()` lấy `count = instruments.length`
   = 0 rồi dựng danh sách rỗng, **không** rơi vào nhánh `createUnamedPrograms()`
   vì nhánh đó chỉ chạy khi mảng `null`). Chỗ cần sửa: đổi điều kiện thành
   `instruments != null && instruments.length > 0`, và/hoặc tìm xem vì sao
   soundbank không trả tên.
2. **Trang danh sách kênh và trang sửa kênh vẫn là fragment toàn màn hình kiểu
   cũ** — chưa đưa về khuôn hộp thoại. Nay chúng **không còn nằm trên đường đi
   nào của người dùng** (hộp thoại "Nhạc cụ" mới làm hết việc), nên để lại cho
   việc làm lại hệ màu/kiểu hộp thoại của cả app.
3. **Hộp đổi tên bè (`view_track_name_dialog.xml`) có nút OK màu cam sáng trên
   nền sáng** — đúng cái chủ dự án than khó đọc. Chưa sửa, thuộc việc làm lại hệ
   màu.
4. **Một quan sát chưa giải thích được:** sau khi bật solo cho bè 2 rồi đổi tên
   bè đó, mở lại danh sách thì nút S của bè 2 **về trạng thái tắt** (nút tắt
   tiếng thì vẫn giữ). Solo của bè 1 trước đó đã được kiểm là **giữ đúng** qua
   đóng/mở hộp thoại. Chưa rõ do `TGSetTrackSoloAction` hay do đường đổi tên
   ghi thẳng `track.setName()` + `updateSong()`. **Cần kiểm lại**.
5. **Không có bản xuất MIDI để nghe thử.** Bằng chứng "đổi nhạc cụ" ở đây là
   **đọc lại mô hình** (hộp thoại mở lại thấy giá trị mới) và **bản nhạc vẽ lại
   theo bộ gõ**, chưa phải byte program change trong file MIDI.
6. **Bản release chưa dựng thử** — luật dự án cấm. Chứng minh bằng đọc mã:
   điều kiện duy nhất là `BuildConfig.DEBUG`, đọc một lần vào
   `premiumUnlockedForDebugBuild` (`private val`, không ai ghi lại).
7. **BẪY 31 mới hết MỘT PHẦN.** Phần còn lại: mười `TG*Menu` vẫn là mã chết,
   và **`TGVelocityMenu` vẫn là chỗ duy nhất hiện cường độ đang chọn** → vẫn
   chưa có cách đọc lại cường độ. Bốn trình đơn "smart" cũng chưa dọn.

---

## T45a — Bảng màu guitar + gộp kiểu hộp thoại + bản nhạc theo chế độ (23/11)

Chủ dự án than hai việc: *"các hộp thoại đang không đồng bộ mỗi cái một kiểu,
màu sắc cũng vậy, không có cá tính hoặc style riêng của guitar"* và *"nhiều chỗ
màu cam sáng làm mắt người nhìn không rõ ở các hộp thoại không có nền tối"*.

**Quy tắc đã chốt — MỘT màu nhấn, HAI sắc độ, chọn theo NỀN.**
Nền tối dùng hổ phách `#FFB300` (8,8:1 trên gỗ cẩm). Nền sáng dùng hổ phách đậm
`#A85C00` (5,0:1 trên giấy `#FFFBF5`). **Không bao giờ** dùng `#FF8F00`/`#FF9800`
làm màu chữ hay biểu tượng trên nền sáng nữa — đo được 2,29:1 và 2,15:1, chuẩn
tối thiểu cho chữ thường là 4,5:1.

### Đã làm

1. **`res/values/colors.xml` + `res/values-night/colors.xml` viết lại.** Giữ
   nguyên mọi tên cũ, chỉ đổi giá trị; thêm tên theo vai trò (`wood`,
   `wood_raised`, `pine`, `wood_light`, `amber_on_dark`, `amber_on_light`,
   `ivory`, `ebony`, `steel`, `steel_on_wood`, `song_*`). Đã xoá ba dấu backtick
   lọt vào từ markdown sau `dark_orange` — có ở **cả hai** file, brief chỉ nói
   file sáng.
2. **`@color/dark_orange` = `#A85C00` / `#FFB300`.** Đây là đòn bẩy lớn nhất:
   33 file layout hộp thoại dùng đúng tên này cho **màu chữ nút OK/Huỷ**. Đổi
   một giá trị là chữa một lượt cả 33 hộp thoại.
3. **Nối bảng màu vào các vai trò của Material** (`AppBaseTheme`). Trước đây
   chỉ `colorPrimary` được gán, nên `?attr/colorSurface`, `?attr/colorOnSurface`
   (**151 chỗ dùng**) và nền cửa sổ vẫn là bảng mặc định tím nhạt của thư viện.
   Đó chính là "màu lạc từ Material vào" mà grep trong `res/` không bao giờ ra:
   nó không nằm trong dự án, nó là mặc định của thư viện.
4. **Gộp ba theme hộp thoại.** `MyCustomAlertDialogTheme` / `_2` / `_3` nay cùng
   trỏ về `TGDialog.Alert`; `TGDialog.Alert.Primary/.Secondary/.Teal` đã xoá vì
   không ai tham chiếu. `TGDialog.Alert` nay mang sẵn bo góc 16dp, khoảng cách,
   **nút cao tối thiểu 48dp**, nút không VIẾT HOA HẾT, và đủ bộ vai trò màu —
   nên hộp thoại viết mới tự động đúng mà không ai phải nhớ gì.
5. **Bản nhạc đi theo chế độ tối.** `TGSongViewStyles` nay **đọc màu từ
   `colors.xml`/`values-night`** (tên `song_*`) thay vì số cứng trong Kotlin —
   một nguồn duy nhất, Android tự chọn bộ nào. Vì manifest khai
   `configChanges="…|uiMode"` nên đổi chế độ **không** dựng lại Activity: thêm
   `TGActivity.onConfigurationChanged` → `TGSongViewController.reloadColors()`
   (đọc lại màu → `layout.loadStyles` → `resetLayout`, vì BẪY 5).
6. **Hai chỗ tô trắng ghi cứng mà brief không biết:**
   `TGSongViewLayoutPainter.paintArea` và `TGSongView.paintArea` đều gọi
   `createColor(255,255,255)` — đó mới là **tờ giấy** thật sự. Nay lấy từ
   `getStyles().getBackgroundColor()`.
7. **Mảng trắng cạnh bản nhạc ở chế độ tối.** Phối cảnh bóp ảnh đệm thành hình
   thang; phần canvas ngoài hình thang trước đây là màu trắng của cửa sổ nên
   không ai thấy (giấy cũng trắng). Giấy đổi sang gỗ tối là nó lộ ra ngay. Chữa
   bằng một lệnh `canvas.drawColor(giấy)` trong `TGSongView.onDraw`, ở tầng
   tăng tốc phần cứng.
8. **`color/color_text_light.xml`**: nhánh `enabled` trước đây trỏ vào
   `@color/lightestColor`, mà ở chế độ sáng màu đó là hổ phách nhạt `#FFECB3`
   — chữ sáng trên nền sáng. Nay trỏ vào `@color/lightColor`.

### Brief sai ở ba chỗ — nói lại cho rõ

1. **"Mã Java đang gọi tên `_2`, `_3` ở nhiều chỗ".** Thật ra `_2` **không có ai
   gọi**, `_3` chỉ 2 chỗ (`TGChordDialogController`). Và **ba theme đó vốn đã
   giống hệt nhau** (`Primary`/`Secondary`/`Teal` đều rỗng) — nên thứ làm hộp
   thoại "mỗi cái một kiểu" **không phải ba theme**, mà là màu cứng trong từng
   file layout cộng với lớp kính mỗi hộp một màu.
2. **"Nền hộp thoại là gỗ cẩm `#2B2119` ở cả hai chế độ".** Đã thử thật rồi phải
   gỡ ra: khoảng **30 controller** gọi
   `dialog.getWindow().setBackgroundDrawable(TRANSPARENT)`, nên
   `android:windowBackground` của theme **không hiện ra** ở những hộp thoại đó —
   cái nhìn thấy là "tấm kính" do chính file layout vẽ. Ép nền tối ở theme là
   được hộp thoại này và hỏng hộp thoại kia. Nên theme đi theo chế độ, đúng quy
   tắc cốt lõi.
3. **"Dây thép `#8A9BA8` cho chế độ sáng".** Trên giấy `#FFFBF5` nó chỉ đo được
   **2,8:1** — trượt chính cái chuẩn bảng màu đặt ra. Chế độ sáng dùng `#4E5F6B`
   (4,9:1); `#8A9BA8` giữ nguyên dưới tên `steel_on_wood` cho nền gỗ tối.

### Đã kiểm bằng mắt trên Galaxy Tab (ảnh đã tự xem)

- Chế độ **sáng**: hộp Thuộc tính (nút OK nay là hổ phách đậm, đọc rõ), hộp
  Giới thiệu, hộp Keyboard Shortcuts. Tờ nhạc nền kem `#FFFBF5` (đo pixel ra
  `(254,251,246)`), dòng kẻ xanh thép.
- Chế độ **tối**: đúng ba hộp thoại đó — thẻ gỗ tối, chữ ngà, nút hổ phách.
  Tờ nhạc nền gỗ `#2B2119`, không còn mảng trắng nào.
- **Đổi chế độ giữa lúc chạy** (`cmd uimode night yes/no`): tờ nhạc đổi màu
  **ngay**, không cần mở lại app; đổi cả hai chiều đều chạy.
- `logcat` không có `FATAL` / `AndroidRuntime`.
- Xuất PDF **không dính**: `PDFSongWriter` dùng `PDFLayoutStyles` riêng (đen
  trên trang trắng) và không bao giờ đi qua `TGSongViewStyles`. Đây là suy từ
  mã + grep mọi chỗ dùng `TGLayoutStyles`, **chưa xuất một file PDF thật**.

### Còn lệch — chưa sửa, cố ý để lại

- **Số ô nhịp không còn màu đỏ** (nay là thép `#4E5F6B`/`#6E7C88`). Mẹo đo vị
  trí cuộn "tìm chữ số đỏ" trong `ORIENT.md` **đã hết đúng** — đã sửa ghi chú
  đó. Nốt đang phát vẫn đỏ.
- `@color/text_color_white` (74 chỗ) và `@color/title_text_color_white`
  (33 chỗ) vẫn là trắng tuyệt đối. Ở chế độ sáng, tiêu đề trắng nằm trên tấm
  kính sáng là **khó đọc** — nhưng đổi chúng là đụng vào lớp kính, tức T47.
- Thanh công cụ chính `#2C2C2C` và thanh phụ lam `#4db6ac` vẫn ghi cứng → T45b.
- Hộp "Keyboard Shortcuts" dùng kính **xanh dương** `#4D2196F3` + chữ trắng: ở
  chế độ tối đọc được, ở chế độ sáng rất khó đọc. T45b/T47.

## T45b — chữa ba chỗ T45a làm hỏng + màu ghi cứng trong layout (23/11, XONG phần A)

Chủ dự án mở app ở chế độ tối và chỉ ra **ba chỗ hỏng**. Cả ba đã chữa và đã
kiểm bằng mắt trên máy thật ở cả hai chế độ.

### A1 — nốt nhạc ở chế độ tối quá nhạt

Chủ dự án nói rõ: *"ở chế độ tối thì màu trắng là màu nổi bật và dễ nhìn
nhất."* Hai màu cũ `#8FB4E8` / `#7FCF9B` quá pastel. Nay:

| | cũ | mới | độ tương phản trên gỗ cầm `#2B2119` |
|---|---|---|---|
| `song_score_note` (tối) | `#8FB4E8` | `#CFE2FF` | 12,0:1 |
| `song_tab_note` (tối) | `#7FCF9B` | `#CFF5DF` | 13,3:1 |

Mốc so sánh: chữ ngà của tờ nhạc đo 13,6:1. Tức là hai màu này **ngang mức
trắng**, chỉ còn một chút ám sắc xanh dương / xanh lá để vẫn phân biệt được
nốt khuông nhạc với số ngăn tab — giữ đúng quyết định cũ là KHÔNG gộp hai màu
làm một. Chế độ sáng không đụng tới.

### A2 — con trỏ chìm vào nền tối. **Brief đoán sai nguyên nhân.**

Brief bảo "con trỏ vẽ bằng `color1`/`color2`, truy ngược xem `cm` lấy từ đâu".
Thực tế: **`setColor1`/`setColor2` KHÔNG CÓ MỘT CHỖ GỌI NÀO trong cả dự án.**
Nên `color1`/`color2` luôn `null`, `setPaintStyle` không làm gì, và con trỏ vẽ
bằng màu mặc định còn sót lại của painter — màu **đen**. Hồi tờ giấy còn trắng
thì may mà nhìn được; T45a đổi giấy sang gỗ cầm là nó biến mất.

Chữa: màu con trỏ đi qua `TGLayoutStyles` → `TGResources` như mọi màu khác của
tờ nhạc, nên nó tự đổi theo chế độ (BẪY 40). Hai tên mới `song_caret` và
`song_caret_other_voice`. Con trỏ dùng **màu nhấn** (`#A85C00` trên giấy,
`#FFB300` trên gỗ) — đúng đề nghị của brief; bè khác dùng sắc thép.
Hai setter chết đã xoá.

### A3 — ba chế độ Xem/Soạn/Phát mờ nhạt

Không chỉ ba màu trong enum. **Cả viền thuốc của chip cũng ghi cứng**
(`0xE61C2024`, xám lạnh) và chữ ô không bật cũng vậy (`#B9C2C9`). Ở chế độ tối
tờ giấy **cũng** là màu tối, nên cả cái chip gần như tan vào nền — đó mới là
cái chủ dự án thấy là "mờ nhạt".

- `TGAppMode.getAccentColor()` → `getAccentColorRes()`, trả về **mã tài nguyên**.
  Nơi gọi tự đổi ra màu thật lúc vẽ → đổi chế độ là đổi theo.
- `mode_view` `#C9D6DE` (thép sáng, trung tính) · `mode_edit` `#FFB300` (hổ
  phách) · `mode_play` `#6EDC8A` (xanh lá sáng). Ba sắc độ tách hẳn nhau, cả
  ba đều sáng nên ô đang bật (mảng màu đặc + chữ ebony đậm, 9,5–11,5:1) nổi
  hẳn so với hai ô kia (chữ mờ 5,0:1).
- `mode_chip_bg` đi theo chế độ: gỗ cầm `#F02B2119` trên giấy kem, gỗ sáng hơn
  một bậc `#F03A2E24` trên giấy tối.
- Hai vạch ngắm lúc phát (`TGSongView.paintFocusMarker`) trước đây dùng chung
  màu với chip Phát. Nó vẽ **trên tờ giấy** chứ không nằm trên viền thuốc, nên
  tách thành `song_play_focus_marker` và theo màu giấy.

### Phần B — màu ghi cứng trong layout/drawable (làm được phần lớn)

Quy tắc áp thẳng: mọi màu cam/lam lạc bộ đều là **cùng một vai trò** ("chỗ
đang được chú ý"), nên về chung một tên `@color/dark_orange`. 11 mã màu khác
nhau gom còn 1.

**Đã làm:**
- `activity_tg.xml`: thanh chính `#2C2C2C` → `@color/wood` (vẫn luôn tối ở cả
  hai chế độ); tên bài `?attr/colorPrimary` → `@color/amber_on_dark` (trên gỗ
  cầm, `#A85C00` chỉ đo 3,1:1). Thanh phụ `#4db6ac` → `toolbar_edit_bg`, **đi
  theo chế độ thật sự**: lật được là vì 14 biểu tượng của nó đều là hình vẽ
  một màu, thêm `android:tint` theo cùng cặp token là chúng lật cùng lúc. Nút
  hợp âm dùng ảnh PNG nhiều màu nên không tint.
- Ô bấm quanh biểu tượng tách thành `toolbar_icon_chip` riêng, **không** sửa
  `rounded_icon_bg_2` — cái đó còn được `grid_menu_item` dùng trên một nền khác.
- 18 drawable: `button_primary_bg` `badge_save` `subscription_card_bg_premium`
  `chord_chip_bg_user` `chord_action_btn` `ic_paste` `ic_delete_note_24dp`
  `cg_metronome_on` `cg_play` `cg_pause` `cg_pen` `cg_crown` `cg_plus_circle`
  `cg_minus_circle` `cg_solo_on` `cg_solo_off` `cg_speaker_high`
  `ic_play_circle_outline_white_32dp`.
- 5 layout: `view_about_dialog` (9 chỗ) · `view_subscription_dialog` (2) ·
  `dialog_metronome_select` (5) · `view_chord_dialog` (6) ·
  `view_track_tuning_dialog` (nền `#009688` → `?attr/colorSurface`, **không**
  phải một màu cứng: đó là nền cả hộp thoại mà chữ trong danh sách/spinner lấy
  màu mặc định theo chế độ).

**CÒN SÓT — phiên sau làm:**
- `modern_edittext_bg.xml` (`#2196F3`, `#F8F9FA`, `#F1F3F4`, `#DADCE0`) —
  **không ai dùng**. Cùng nhóm tài nguyên chết: `cg_arrow_u_up_left`,
  `cg_arrow_u_up_right`, `ic_delete_note_24dp_organe`,
  `ic_volume_up_white_24dp_orange`, `ic_pause_circle_outline_white_32dp`. Sáu
  file này có trong danh sách soi của T45a nhưng grep trong `res/layout` và
  `src` **không ra một chỗ dùng nào**. Nên xoá ở một việc dọn riêng chứ không
  phải tô lại màu cho chúng.
- `view_about_dialog.xml` còn một kính **xanh dương** `#4D2196F3` (hộp Keyboard
  Shortcuts) — thuộc lớp kính, để cùng T47.
- `@color/text_color_white` (74 chỗ) và `title_text_color_white` (33 chỗ):
  **chưa đụng, cố ý** — dính chặt với lớp kính của T47.
- `#000000` 288 chỗ: **chưa đụng, cố ý** — gần hết là nét vẽ icon.

**Chưa kiểm được bằng mắt trong lượt này:** hộp Đăng ký, Quản lý bè, hộp chọn
Metronome, hộp Lên dây. Bốn hộp này chỉ suy từ mã, chưa mở ra nhìn.

### Một thứ ORIENT.md ghi SAI, đã sửa — xem BẪY 41

T45a viết "đổi chế độ thì giao diện XML tự đổi màu, bản nhạc thì không". **Nửa
đầu sai.** Đo thật: `cmd uimode night yes` lúc app đang chạy thì bản nhạc, chip
chế độ và mọi thứ vẽ bằng `Canvas` đổi ngay, còn **thanh công cụ và mọi màu
đặt trong XML thì đứng yên** cho tới khi mở lại app. Lý do ở BẪY 41.

### Thấy trong logcat, KHÔNG phải do T45b — cần xem lại

Logcat còn hai lần `FATAL EXCEPTION` của `com.jay.chickenguitar` lúc 14:29 và
14:36 (giờ máy), **trước** lần cài đầu tiên của T45b (15:12), đúng hình dạng
BẪY 34: `view_channel_list_item` dòng 31, *"You must supply a layout_width
attribute"*. Mà file đó đã có chú thích của T43 nói là đã chữa. Nghĩa là còn
một `?attr/...Style` rỗng nữa trong file đó, hoặc bản cài lúc ấy là bản cũ.
Đáng kiểm lại trước khi ai đó mở lại trang danh sách kênh.

## T45b — danh sách màu ghi cứng (bản soi của T45a, giữ để đối chiếu)

Danh sách đã soi sẵn. **Không** gộp vào T45a theo lệnh.

**Cam lạc bộ (thay bằng `@color/dark_orange` hoặc `?attr/colorPrimary`):**

```
layout/view_about_dialog.xml:55,78,102,173,198,217    #FF9800
layout/view_subscription_dialog.xml:45,120            #FF9800
drawable/button_primary_bg.xml:3                      #FF9800
drawable/cg_arrow_u_up_left.xml:8                     #FF9800
drawable/cg_arrow_u_up_right.xml:8                    #FF9800
drawable/cg_metronome_on.xml:8                        #FF9800
drawable/ic_delete_note_24dp_organe.xml:8             #FF9800
drawable/ic_volume_up_white_24dp_orange.xml:14,18     #FF9800
drawable/cg_play.xml:8                                #FFC107
drawable/ic_pause_circle_outline_white_32dp.xml:8,12  #FFC107
drawable/ic_play_circle_outline_white_32dp.xml:12     #FFC107
drawable/badge_save.xml:3                             #FF6F00
drawable/subscription_card_bg_premium.xml:5           #FFB74D
drawable/cg_solo_off.xml:14,19                        #AB6602
drawable/cg_solo_on.xml:13,18                         #AB6602
drawable/cg_speaker_high.xml:8                        #AB6602
drawable/chord_chip_bg_user.xml:6                     #C9962E
```

**Xanh dương / lam lạc từ Material mặc định vào:**

```
layout/activity_tg.xml:25                             #2C2C2C  (thanh công cụ chính)
layout/activity_tg.xml:36                             #4db6ac  (thanh công cụ phụ)
layout/view_track_tuning_dialog.xml:6                 #009688
layout/dialog_metronome_select.xml:85,109,110,151,152 #0099FF
layout/view_about_dialog.xml:246,265                  #2196F3
drawable/cg_minus_circle.xml:8                        #2196F3
drawable/cg_plus_circle.xml:8                         #2196F3
drawable/cg_pen.xml:8                                 #2196F3
drawable/ic_play_circle_outline_white_32dp.xml:8      #2196F3
drawable/modern_edittext_bg.xml:8                     #2196F3
drawable/cg_crown.xml:8                               #03A9F4
drawable/cg_pause.xml:8                               #03A9F4
drawable/ic_pause_circle_outline_white_32dp.xml:16    #03A9F4
drawable/ic_volume_up_white_24dp_orange.xml:8,11      #3F51B5
```

**Nâu/kem ghi cứng trong hộp hợp âm (đã gần bảng màu, chỉ cần đổi sang tên):**

```
layout/view_chord_dialog.xml:30,31,32,43,92,105       #F4EBD2 #8A7A60 #D8C39A #A8977B #D9CCB4 #FFF6E7
drawable/chord_action_btn.xml:4,5                     #8A5A2E / #D8C39A
drawable/ic_paste.xml:9,14                            #BB8E5F / #EBEBDA
drawable/ic_delete_note_24dp.xml:13                   #5E3737
```

**Trắng tuyệt đối dùng làm màu chữ** — `@color/text_color_white` (74 chỗ) và
`@color/title_text_color_white` (33 chỗ). Chúng đúng khi nền tối, sai khi nền
sáng. Việc này **dính chặt với lớp kính của T47**
(`rounded_dialog_bg_16dp_20per` trắng 10%, `_50per` lam nhạt, `_80per` xanh
dương 30%, `_deep` lục thẫm 90%), nên xử lý cùng lúc, đừng tách ra.

**Lưu ý khi làm T45b:** `#000000` xuất hiện 288 lần nhưng gần hết là đường vẽ
trong `drawable/*.xml` (icon vector) — chỉ **một** chỗ dùng làm màu chữ
(`layout/view_about_dialog.xml:275`). Đừng quét đổi hàng loạt `#000000`.

---

## T54 — không bao giờ mất bài đang soạn (23/11) — XONG, đã kiểm trên máy

**Vì sao có việc này:** một Agent cài đè bản debug (`install -r`) trong lúc chủ dự
án đang mở một bài. App mở lại ra bài trống, bài đang soạn mất hẳn. Đây không
phải lỗi của riêng phòng thí nghiệm: Android giết tiến trình nền khi thiếu bộ
nhớ, Play tự cập nhật app, người dùng vuốt tắt app — mọi trường hợp đó đều làm
mất việc đang dở. Trước T54 app **không có bất kỳ cơ chế lưu tự động nào**:
`onSaveInstanceState` chỉ ghi đúng một `putBoolean("TG_STATE_SAVED", true)`.

**Đã làm:**
- Mới: `android/.../manager/recovery/TGSessionRecoveryManager.kt`. Ghi bản nhạc đang
  làm ra `filesDir/recovery/session.cg` + `session.properties`, bằng đúng bộ ghi
  `.cg` sẵn có (`TGFileFormatManager` + `TGStream.TG_FORMAT`).
- `TGActivity.kt`: tạo bộ này trong `createModules` (sau
  `TGActionAdapterManager.initialize`), đăng ký làm post-execution listener;
  `restorePendingSession()` trong `setupManagers`; `onPause -> flushNow()`;
  `onDestroy -> gỡ listener + dispose`; `showRecoveryNotice()`.
- 3 chuỗi mới: `recovery_restored`, `recovery_restored_named`,
  `recovery_restored_save_now` (cả `values/` lẫn `values-b+vi/`).

**Quyết định đã chốt (đừng bàn lại):**

1. **SỰ TỒN TẠI của file khôi phục = CÒN VIỆC CHƯA LƯU.** Không so mốc thời
   gian, không băm nội dung. File được tạo khi có lệnh sửa bản nhạc, bị xoá khi
   `action.song.write` (lưu thật) hoặc `action.song.load` (nạp bài khác). Nhờ vậy
   lần mở app sau chỉ phải hỏi một câu: file còn không? — và "lưu thật rồi mở lại
   không hiện thông báo thừa" là hệ quả tự nhiên, không phải một luật riêng.
2. **Danh sách "lệnh có sửa bản nhạc" KHÔNG viết tay.** Suỷ ra từ
   `TGModeEditGateInterceptor` (= cờ `isDocumentModifier`, cũng là cái sinh ra cổng
   chặn chế độ). Thêm lệnh mới vào `TGActionConfigMap` là tự động có lưu tự động.
3. **Tuyệt đối không đi qua `SaveLimitManager`.** Lưu tự động không phải người dùng
   bấm Lưu. Đã kiểm bằng chứng: sau trọn kịch bản thử, `save_limit.xml` vẫn là
   `today_count=3 / last_date=20261122` — đúng như hôm trước, không đổi một đơn vị.
4. **Khôi phục LUÔN, kèm một câu thông báo; KHÔNG hỏi trước.** Hỏi "có khôi phục
   không" mỗi lần mở app là đặt một cái bẫy: bấm quen một nút là mất hẳn bản nhạc,
   không lấy lại được. Thông báo: Snackbar chữ ngà trên nền gỗ `wood_raised`,
   nút "Lưu ngay" màu hổ phách `amber_on_dark` — nền luôn tối ở cả hai chế độ nên
   không bao giờ rơi vào trường hợp "hổ phách sáng trên nền sáng" (T45a).
5. **KHÔNG đặt lại Uri vào `TGSafSession`.** Dự án không gọi
   `takePersistableUriPermission`, nên quyền ghi vào Uri đó chết theo tiến trình;
   đặt lại là `SecurityException` đúng lúc người dùng bấm Lưu. Uri + tên file chỉ
   được lưu để **hiển thị**. Sau khi khôi phục, bấm Lưu sẽ ra "Lưu thành" — đúng
   và an toàn. *Đây là chỗ brief đề nghị sai: brief bảo lưu đường dẫn file gốc để
   khôi phục, nhưng chỉ dùng được để nói cho người dùng biết, không dùng được để
   ghi đè lại.*
6. Ghi **trên luồng riêng**, gộp các cú sửa liên tiếp trong 1,2s, nhưng không bao
   giờ để quá 5s kể từ cú sửa đầu tiên mà chưa ghi — nếu chỉ gộp không, ai gõ liên
   tay sẽ không được ghi lần nào. Ghi file tạm rồi đổi tên, và ghi trong
   `TGEditorManager.lock()` để không đọc phải mô hình nửa vờ nửa chín.

**Đã kiểm bằng mắt trên Galaxy Tab (ảnh đã tự xem):**

| Bước | Thấy gì |
|---|---|
Gõ 3 nốt ở chế độ Soạn, **không lưu** | tab ra `9 5 7` + một dấu lặng; `files/recovery/session.cg` xuất hiện (850 B) |
`am force-stop` rồi mở lại | **đúng `9 5 7` trở lại**, kèm Snackbar "Đã khôi phục bài đang soạn dở · Lưu ngay" |
Sửa thành `6 5 7` rồi `install -r` | mở lại ra **`6 5 7`** + thông báo — đúng tình huống đã làm mất bài của chủ dự án |
Lưu thật (ChickenGuitar 2.0) | `files/recovery/` **rỗng ngay** |
Mở lại sau khi lưu | bài trống, **không có thông báo khôi phục** |

Logcat sạch, không `AndroidRuntime`/`FATAL` nào trong cả lượt.

**Chưa kiểm được bằng mắt (chỉ suy từ mã):**
- Android giết tiến trình nền vì thiếu bộ nhớ (không giả lập được; `force-stop`
  là thứ gần nhất và **khắc nghiệt hơn**: nó không gọi `onPause`).
- Bài rất lớn: chưa đo thời gian ghi. Bài thử ra file 850–881 B.

## T54b — BẪY 34 còn ba chỗ nữa, nhưng KHÔNG ở trang danh sách kênh (23/11) — XONG

Ghi chú của T45b đoán "còn một `?attr/...Style` rỗng nữa trong
`view_channel_list_item.xml`". **Đoán sai.** File đó còn hai `?attr/` rỗng
(`channelListItemStyle`, `channelListItemTextViewStyle`) nhưng **cả hai view đều
đã có `layout_width`/`layout_height` viết thẳng**, nên không chết. Hai lần
`FATAL` trong logcat là của bản cài **trước** khi T43 chữa.

Chỗ thật sự còn chết là **màn duyệt file trong app** (hiện ra khi tắt
"Use SAF provider" trong Cài đặt), ba view không có kích thước nào:
`view_browser.xml` (`browser_save_button`), `view_browser_collections_dialog.xml`
(`browser_collections_dlg_add_button`), `view_browser_collections_item.xml`
(`browser_collections_item_icon`). Style rỗng cũng là chỗ lẽ ra cấp `src`, nên
không có nó thì nút còn **vô hình**. Đã viết thẳng kích thước 48dp + `src`
(`cg_save` / `cg_plus` / `cg_trash`) + `tint` theo `@color/icon_tint_default`.

**Đã kiểm bằng mắt:** tắt SAF provider rồi mở **Tập tin → Mở** — màn duyệt file
trong app hiện ra không chết; mở tiếp trang **Collections** — thấy nút `+` và ba
nút thùng rác hiện đúng màu ngà trên nền tối. Sau đó đã trả lại SAF provider.

## T59 — đổi chế độ sáng/tối lúc app đang mở (23/11) — XONG, đã kiểm trên máy

**Hiện tượng:** `cmd uimode night yes` lúc app đang mở thì tờ nhạc đổi màu ngay
còn hai thanh công cụ, ngăn kéo và bàn phím số đứng yên → giao diện nửa sáng nửa
tối cho tới khi mở lại app. Gốc: manifest khai `configChanges="…|uiMode"` nên
Android không dựng lại Activity, mà không dựng lại thì **màu viết trong XML chỉ
được tra đúng một lần lúc thổi layout**. T45a mới chỉ gọi `reloadColors()` cho
phần vẽ bằng Canvas. (BẪY 40/41 — nay đã sửa lại hai bẫy đó trong ORIENT.)

### Quyết định: KHÔNG bỏ `uiMode` khỏi `configChanges`

Sổ nhiệm vụ nghiêng về việc để Android dựng lại Activity (đường sạch theo chuẩn
Android), cho rằng T54 đã chặn được rủi ro mất bài. **Đọc mã thì không đúng:**
`TGActivity.findContext()` tạo `TGContext` theo **từng Activity**
(`private var context: TGContext? = null`), nên dựng lại Activity là có một
`TGContext` mới → `TGDocumentManager` mới → **mất bài đang soạn ngay tại chỗ**,
chưa kể mất chế độ đang ở, vị trí cuộn, ô nhịp đang chọn, mức phóng, bàn phím.
`TGSessionRecoveryManager` chỉ cứu được khi *tiến trình* bị giết, nó không phải
là lưới an toàn cho một lần `recreate()` trong cùng tiến trình.

Vì vậy chọn đường (B): giữ `configChanges`, nạp lại màu bằng tay.
`getResources()` **đã** cập nhật ngay sau khi đổi chế độ — chỉ thiếu người đọc lại.

### Đã làm

| Thứ | Cách |
|---|---|
`TGActivity.applyThemeColors()` | Đặt lại nền cửa sổ, nền `AppBarLayout`, nền thanh phụ, màu hình vẽ + ô bấm từng nút, vạch phân cách. **Duyệt** con của hàng nút chứ không liệt kê theo id → thêm/bớt nút trong XML không phải sửa hàm |
Gọi từ **cả** `onCreate` | Để nếu hàm đó lệch khỏi XML thì lệch hiện ra ngay lần mở app đầu tiên, không âm thầm chờ một lần đổi chế độ (CLAUDE.md: danh sách thứ hai là nguồn lỗi câm) |
`TGDrawerManager.reloadThemeColors()` | Thổi lại ngăn kéo qua chính `onOpenFragment` — đường vẫn chạy mỗi lần đổi trang |
`TGTabKeyboard.reloadThemeColors()` | Thổi lại bàn phím qua đúng ba bước của `switchLayout()` — đường vẫn chạy mỗi lần đổi kiểu bàn phím |

Hai cụm sau **không đặt lại từng màu được**: màu của chúng nằm trong `?attr/…`
của hàng chục view con. Thổi lại cả cụm là rẻ và không có danh sách nào để lệch.

### Bàn phím số: lỗi thứ hai, chỉ ảnh chụp mới bắt được

Sau khi chữa xong hai thanh công cụ, ảnh chụp ở chế độ tối cho thấy **12 con số
của bàn phím là màu mực đen nằm trên 12 phím gỗ tối** (`?attr/colorOnSurface`
của chế độ sáng, đo được ~1,3:1 — gần như vô hình), và các phím hổ phách thì
đang là `#A85C00` trên nền tối. Không suy ra từ mã được, vì nền bàn phím *có*
đổi (nó là tấm kính trong suốt trên nền cửa sổ, mà nền cửa sổ đã được đặt lại).
Chữa bằng `reloadThemeColors()` của bàn phím. Sau khi chữa: ngà + `#FFCC80`.

### Đã kiểm bằng mắt (Galaxy Tab, KHÔNG mở lại app)

1. Mở ở chế độ sáng → `night yes` → `night no`: cả hai thanh, chip, tờ nhạc,
   ngăn kéo, bàn phím đổi **đồng bộ** ở cả hai chiều. `pid` không đổi suốt.
2. Gõ ba nốt (3-5-7) **chưa lưu** rồi đổi chế độ hai chiều: **ba nốt còn nguyên**,
   vẫn ở chế độ Soạn, vẫn đúng vị trí cuộn, bàn phím vẫn mở.
3. Mở ngăn kéo ở cả hai chế độ: đúng màu.

### Còn hở, KHÔNG sửa ở T59

- **Chữ trắng trên thanh tab của ngăn kéo ở chế độ tối** (`Tập tin` / `Tài khoản`
  trên nền `#FFB300`, ~2,1:1). Đã đối chiếu pixel: **y hệt khi mở app sạch ở chế
  độ tối**, nên là nợ có sẵn chứ không phải T59 gây ra. → ghi vào T58.
- Các **fragment con** (không phải trang chính) cũng không được thổi lại. Ai đang
  mở một trang con rồi đổi chế độ sẽ thấy trang đó giữ màu cũ. Chưa gặp trên
  thực tế vì hầu hết đường vào trang con đã mất (BẪY 31).

## T59b — bỏ versionCode khỏi tên file SharedPreferences (23/11) — XONG

BẪY 44. Tên cũ `chickenguitar-<versionCode>.<module>-<resource>` → mỗi lần cập
nhật app là đọc một file khác và thấy rỗng. Nay tên là
`chickenguitar.<module>-<resource>`, và `getSharedPreferencesName` làm luôn việc
**chuyển dữ liệu**: quét `shared_prefs`, chép file có versionCode lớn nhất sang
tên mới (không ghi đè nếu tên mới đã có dữ liệu), rồi xoá hết file cũ.

Đặt việc chuyển trong chính hàm lấy tên vì đó là chỗ duy nhất cả hai đường đọc
đều đi qua — `TGPreferencesFragment` chỉ **xin tên** rồi tự mở
(`setSharedPreferencesName`) nên không chen vào sau được.
**Không** đụng tới `TGStorageProperties.RESOURCE` / `TGTransportProperties.RESOURCE`
(ghi chú T54).

**Đã kiểm trên máy:** đặt một file `chickenguitar-179543237.chickenguitar-settings.xml`
có ba mục, mở app → `chickenguitar.chickenguitar-settings.xml` ra đúng ba mục đó
và file cũ biến mất. Đã dọn sạch file thử sau khi kiểm.

**SỔ NHIỆM VỤ NÓI SAI MỘT CHỖ:** brief gọi đây là "nợ thật với người dùng trên
Play". Thật ra **trang Cài đặt hiện không có đường vào** —
`TGPreferencesFragmentController` không được ai tham chiếu (cùng họ với BẪY 31),
và `shared_prefs` của máy thật **không hề có file settings nào**, tức là chưa ai
từng ghi một tuỳ chọn. Nên BẪY 44 đúng về cơ chế nhưng **chưa gây thiệt hại cho
người dùng**. Vẫn nên chữa (rẻ, và là bẫy chờ sẵn cho ngày trang Cài đặt có
đường vào trở lại), nhưng đừng xếp nó vào nhóm "nợ đang chảy máu".

## T56 — Lời bài hát chồng lên nhau (23/11) — XONG, đã kiểm trên máy

Đã dựng lại được hiện tượng rồi mới chữa. Bài trống, bốn nốt đen, lời
`xuong rong thuong nghieng` → ra `xuongrong  thuongghieng`, đúng y hệt ảnh chủ
dự án gửi. Ảnh trước/sau của **cùng một bài** nằm trong báo cáo 23/11.

**Nguyên nhân đúng như dự đoán, nhưng dự đoán chỉ đúng một nửa.** Bề rộng dành
cho mỗi beat sinh ra từ trường độ nốt (`getDisplayPosition` × `quarterSpacing`)
và không hỏi chữ bên dưới rộng bao nhiêu — đúng. Nhưng **không chữa được bằng
cách nới từng beat**: ở chế độ thường vị trí beat là một hàm của trường độ, nên
phải nâng `quarterSpacing` của cả ô nhịp. Các hướng khác đã loại bằng cách đọc
mã: lời **không** gắn sai phách (phép đếm beat lúc vẽ và lúc tính là **một hàm**,
`countMeaningfulBeats`), và phông đo trùng với phông vẽ.

**Chốt: `commit c01aa75`.** Ba mảnh:

| Mảnh | Việc |
|---|---|
`UIResourceFactory.getFontWidth(font, text)` | Đo bề rộng chữ **ngoài** lúc vẽ. Bắt buộc phải có: tầng bố cục chạy trước, lúc đó **chưa có `UIPainter` nào**. Bản mặc định ước lượng; bản Android đo thật bằng đúng `Typeface`/`textSize` mà `TGPainterImpl.setFont` dùng |
`TGLayout.updateLyricBeatIndexes()` | Một lượt O(số ô nhịp) gán trước chỉ số từ cho từng ô nhịp, chạy **trước** vòng tính bề rộng |
`TGMeasureImpl.calculateLyricQuarterSpacing()` | Nâng `quarterSpacing` của **riêng** ô nhịp đó cho đủ chứa từ dài nhất. Đúng y cách hợp âm đã làm sẵn ngay trên nó |

**Bài không có lời thoát sớm ngay ở bước đầu** → bố cục không đổi một pixel nào.
Đã đối chiếu pixel: ảnh bài bốn nốt không lời của bản cũ và bản mới **giống hệt
tuyệt đối** (`ImageChops.difference(...).getbbox()` trả `None`).

Đã kiểm trên máy thật: ngắt dòng sang dòng mới vẫn đúng ở bố cục dọc (4 ô nhịp,
mỗi ô 4 từ dài 20 ký tự → tự tách thành 2 dòng, cả dòng được căn đều lẫn dòng
cuối không căn đều đều đọc được); cả chế độ sáng lẫn tối.

**Chữa kèm một chỗ tốn kém có sẵn:** `getLyricBeats()` chạy hai `replaceAll` +
một `split` trên **cả** bài lời, và nó bị gọi cho **từng ô nhịp, mỗi lần vẽ**.
Nay nhớ lại kết quả, xoá khi lời đổi.

### Thấy được khi làm, CHƯA chữa
- **Xoá sạch lời trong hộp thoại Lời nhạc thì lời vẫn còn trên bản nhạc.** Gõ
  rỗng rồi bấm OK: tiêu đề đổi thành "Chưa có tên." (tức lệnh có chạy) nhưng chữ
  không biến mất. Chưa truy ra, **không liên quan tới T56** (có từ trước, bố cục
  không dính dáng). Việc riêng.
- Hộp "Thêm ô nhịp" còn nhãn tiếng Anh `Add Count:` và dùng ô chọn số — đúng
  kiểu desktop cũ mà `CLAUDE.md` bảo thay bằng thanh trượt.

## T46 — Người dùng tự chọn màu bản nhạc (24/11) — XONG, đã kiểm trên máy

Đường vào: **Tùy chọn hiển thị → "Màu bản nhạc…"** (hàng đầu tiên). Không dựng
lại tab trình đơn cũ của Ngăn kéo — BẪY 31 nói rõ 10 trình đơn đó là mã chết, và
chủ dự án đã bác kiểu đó là "nhìn rối". Học đúng cách T43 đặt "Cài đặt bè" vào
trong hộp Quản lý bè.

Sáu đối tượng đổi được: nền giấy, nốt khuông nhạc, số ngăn tab, dòng kẻ, lời bài
hát/chữ, số ô nhịp. Danh sách nằm ở **một chỗ duy nhất** — `TGSongColorPrefs.ITEMS`
— hộp thoại dựng hàng từ đó, `TGSongViewStyles` tra màu từ đó, nút "Trả về mặc
định" xoá từ đó.

### Quyết định kiến trúc: MỖI CHẾ ĐỘ MỘT BỘ MÀU RIÊNG

Câu hỏi khó nhất của T46 là "tuỳ chọn của người dùng sống thế nào cùng chế độ
sáng/tối". Đã chọn: **mỗi chế độ giữ một bộ riêng, lúc chỉnh là chỉnh cho chế độ
đang hiện**. Khoá prefs mang hậu tố `_light` / `_dark`.

Lý do: một bộ màu chung thì chắc chắn sinh ra chữ tối trên nền tối. Nốt navy
`#1F3A6E` đẹp trên giấy kem, mang nguyên sang nền gỗ cam `#2B2119` thì được
1,4:1 — mất nốt. Không có phép biến đổi nào chữa được chuyện đó mà không đổi màu
người dùng chọn thành một màu khác — và khi đã đổi thì nó không còn là lựa chọn
của họ nữa.

### Không thể bấm ra màu không đọc được

Bảng màu chia theo **vai trò**: `song_sw_paper_*` (nền) và `song_sw_mark_*` (vết
vẽ), và cả hai bảng được định nghĩa lại trong `values-night/`. Nên ở chế độ tối
bảng "giấy" chỉ có món tối, bảng "vết vẽ" chỉ có món sáng. Android tự lấy bộ
đúng — không có chỗ nào trong mã phải hỏi "đang sáng hay tối" để chọn bảng.

### Không đăng ký lệnh mới — cố ý

Màu tờ nhạc không động vào mô hình bản nhạc: không cần hoàn tác, không cần bị
chặn theo chế độ, không làm bản nhạc "có việc chưa lưu". Thêm một lệnh ở đây chỉ
để "cho đúng khuôn" là tự đặt một bẫy: lệnh đó sẽ mang cờ `isDocumentModifier`
rồi bộ khôi phục (T54) tưởng người dùng vừa sửa nhạc. Đúng như thanh trượt phối
cảnh và ô chọn bộ giao diện vòng chọn trong cùng hộp thoại này.

### Đã kiểm bằng mắt (Galaxy Tab R52Y509V2CY, ảnh đã tự xem)

1. Chế độ tối: chọn nền `#1C2430` + nốt hồng → bản nhạc **đổi ngay**, hộp thoại
   vẫn mở.
2. Tắt hẳn app rồi mở lại → màu vẫn còn (ghi trong `app_prefs`, không mang
   versionCode nên sống qua mọi lần cập nhật — xem BẪY 44).
3. Chuyển sang chế độ sáng → **không** thấy bộ màu của chế độ tối; thấy bộ riêng
   của chế độ sáng. Hai bộ tách rời, kiểm được cả hai chiều.
4. "Trả về mặc định" ở chế độ sáng → giấy về kem `#FFFBF5`, dòng kẻ về thép.
   Nút tự mờ đi khi không còn gì để trả về.
5. "Trả về mặc định" ở chế độ tối → giấy về gỗ `#2B2119`.

Máy đã trả về nguyên trạng: `night=auto`, `stay_on=0`, 13 tệp `.cg` của chủ dự
án còn nguyên (`50 năm về sau.cg` 4441 byte, 2026-07-03 19:05).

### Thấy được khi làm, CHƯA chữa
- Hộp **Tùy chọn hiển thị** còn một hàng tiếng Anh: `Show Tablature`. Mọi hàng
  khác đã tiếng Việt. Gom vào việc dọn chữ chung.

## T55 — Ban dieu khien phat che khuat ban nhac

Chu du an quan sat 23/11: o che do Phat, ban dieu khien (TGPlayDeckView) phu len
mot phan khuong tab, che mat chinh cai o nhip dang phat. Nguoi dung khong nhin
duoc not dang keu - dung thu ho mo che do Phat de xem.

Huong: ban dieu khien phai TRANH vung dang phat, khong phai chi "dat o duoi".
Da co tien le o T41 viec 1 (thanh cong cu tranh chip che do) - doc lai cach lam
do truoc. Hoac cho thu lai/an bot khi khong cham vao.

## T56 — Loi bai hat chong len nhau

Chu du an quan sat 23/11, co anh: hai tu "xuong" va "rong" de len nhau duoi
khuong tab. Loi bo tri that, khong phai mau sac.

Nguyen nhan can tim: be rong o nhip tinh theo TRUONG DO not, khong tinh theo
be rong CHU loi bai hat. Chu dai hon o nhip thi tran sang o ben canh.
Cho soi: TGLyricImpl / cach do chu trong TGMeasureImpl.

## T55 — Ban dieu khien phat khong con che ban nhac (24/11) — XONG, da kiem tren may

Commit: xem `git log --grep T55`.

### Nguyen nhan THAT (khong phai "ban dat qua thap")
`TGPlayDeckView` la mot view ANH EM de len bai nhac, khai `layout_gravity=bottom`
trong `main_body` va **khong chiem cho bo cuc** — co y tu T24b. Nhung
`TGSongView.paintTablature` / `paintTablaturePlayMode` lai dua **ca chieu cao
view** (`UIRectangle area`) cho `updateScroll`, `moveScrollTo` va
`moveScrollToCenter`. Khong ai biet ~450px day man hinh da bi che, nen:

1. **Ghim giua theo truc Y ghim vao giua CA view**, tuc la thap hon giua vung
   thuc su nhin thay — nua duoi cua he thong dang phat (hang tab + hang loi) roi
   vao sau ban. Do tren may: o nhip 6, khung con tro do keo tu y=650 den y=940
   trong khi ban che tu y=898.
2. **`maximum` cuon Y khong cong phan bi che**, nen cuoi bai KHONG cach nao keo
   he thong cuoi len khoi ban — cuon het co thi day ban nhac van trung day view.

Noi cach khac: khong phai ban dat sai cho, ma **khung nhin bi noi doi**.

### Cach chua, va vi sao chon cach nay
Lam **dung theo tien le T41 viec 1** (thanh cong cu vung chon ne chip che do):
hoi view anh em bang `getTop()` — ban va `TGSongView` deu la con cua `main_body`
va `TGSongView` la `match_parent`, nen toa do bo cuc cua ban da cung he voi toa
do trong `TGSongView`, khong phai quy doi qua man hinh. Tim view **mot lan roi
nho lai** (ham chay trong vong ve), **khong** `requestLayout`.

Them vao `TGSongView`:
- `getPlayDeckInset()` — bao nhieu px day khung nhin dang bi che (0 khi khong o
  che do Phat, vi luc do ban `GONE`).
- `unobstructedArea(area)` — `area` da tru phan do, dung mot `UIRectangle` dem
  dung lai; khong bi che thi tra ve **chinh `area`** nen duong di thuong khong
  doi mot byte nao.
- `paintTablaturePlayMode` nay nhan hai khung: `area` de VE (den roi van phu kin
  man hinh) va `visible` de CUON.

Ba quyet dinh, dung ban lai:
1. **KHONG cong `translationY`.** Luc vao/ra Phat ban truot 260ms; lay ca do
   truot thi phan bi che doi moi khung hinh va gia tri cuon giat theo suot cu
   truot. Lay cho dung yen: phan bi che doi dung mot lan, ban nhac tu troi toi
   cho moi bang `easeTowards` san co.
2. **Ban che qua NUA khung nhin thi tha de nguyen** (kep `inset <= height/2`).
   Don ban nhac vao mot khe hep con te hon bi che — cung ly le voi T41 viec 1
   ("duoi khong du cho thi tha de nguyen o tren"). Tren may that ban cao ~450px
   tren khung nhin ~1270px nen khong cham han nay.
3. **Dua `visible` cho `updateScroll` luon**, chu khong chi cho hai ham cuon:
   mot cho sua thi `maximum` cuon tu dong cong them dung bang phan bi che, nen
   he thong cuoi bai keo len khoi ban duoc. Day la nua thu hai cua benh.

Khong them lenh moi nen khong dung toi BAY 1.

### Da kiem tren may (Galaxy Tab R52Y509V2CY, bai thu RIENG `t38.cg`)
Moi moc duoi day deu la **anh chup da tu xem bang Read tool**, cung mot bai,
cung mot o nhip, cung mot cu bam:
- **TRUOC/SAU o bo cuc DOC, dang phat o nhip 6**: truoc — khung con tro do keo
  xuong duoi mep ban, hang tab va ca dong loi "chenh venh kho khan" nam SAU ban.
  Sau — ca he thong (khuong + tab + loi) nam gon TREN ban, mep duoi dong loi o
  y=663 con mep tren ban o y=780.
- **Cuoi bai (lap o 33–35)**: o nhip 35 — o nhip CUOI cung cua bai — hien du ca
  dong loi "nhau." tren ban. Day la phan `updateScroll`; truoc khi sua thi cuon
  het co van khong keo duoc no len.
- **Bo cuc NGANG**: khong hoi quy — ban nhac van o nua tren, he thong dang phat
  (o nhip 34) hien du ca dong loi tren ban.
- **Che do TOI**: kiem ca ngang lan doc, hinh hoc y het che do sang.
- **Muot**: `gfxinfo` trong suot mot luot phat o bo cuc doc: 50th 19ms, 90th
  24ms — dung bang no T7c da biet (cuon ban nhac 19–20ms/khung), khong them gi.
  Thay doi nay chi them mot phep doc `getTop()` cua view da nho san moi khung.
- Logcat khong co loi nao cua app. May da tra ve nguyen trang (`night auto`,
  `stay_on_while_plugged_in 0`), 13 tep `.cg` cua chu du an con nguyen
  (`50 năm về sau.cg` 4441 byte, 2026-07-03 19:05).

### Chua chua / con ngo
- **Ban che theo chieu NGANG thi chua ai lo.** O bo cuc ngang, vi tri dang phat
  duoc ghim o GIUA man hinh theo truc X — dung cot ma ban nam duoi. Hien khong
  thay vi ban nhac o nua tren, nhung neu sau nay phong to den muc mot he thong
  cao hon vung con lai thi se lo ra. Luc do phai ne theo truc X hoac thu ban
  lai, khong phai sua lai cho nay.
- **Vao che do Phat ma CHUA bam phat thi khong tu cuon.** Chi khi con tro doi
  cho (`caret.hasChanges()`) hoac bat dau phat moi co ai goi ham cuon. Dung o
  dau bai thi khong sao (o nhip 1 o tren cung), nhung neu dang xem o nhip nam
  sau ban roi moi doi sang Phat thi phai bam phat no moi nhay len.
- Chua do tren man hep 360dp. Han "che qua nua thi thoi" sinh ra chinh cho do;
  tren man hep ban cao tuong doi hon nen co the cham han va khong ne nua.

## T57 — Don lai thanh cong cu (24/11) — XONG, da kiem tren may

Commit: `9be2824` (viec 3) · `7e48cab` (viec 1).

### Quyet dinh phuong an (chot 23/11, giu nguyen, dung ban lai)

**PHUONG AN B — toi uu thanh cong cu theo CHE DO, KHONG bo thanh.**
Ly do chu du an dua ra va la ly do dung: *"khong the nao bo duoc vi con nhieu
chuc nang nhu sheet nhac ngang doc... van dang can"*. Bo cuc ngang/doc, phoi
canh, be, loi la nhung thu PHAI NHIN THAY MOI BIET LA CO. Bo thanh di khong
phai la mo rong man hinh ma la GIAU MAT TINH NANG. Phuong an C (thuan cu chi)
LOAI. Phuong an A (tu an khi cuon) khong chon.

### Viec 1 — thanh cong cu theo che do (XONG)

**Phat hien quan trong khi bat tay vao:** bot nut trong mot hang cuon ngang
cao 48dp **khong them mot pixel nao** cho ban nhac. Ma muc tieu chu du an neu
ra la *mo rong man hinh nhin ban nhac*. Nen cach chua khong phai "an bot nut"
ma la **chia theo BAN CHAT cua nut**, de ca mot HANG bien mat:

| Nhom | O dau | Hien o che do nao |
|---|---|---|
| Khong sua ban nhac: bo cuc ngang/doc · tuy chon hien thi · be · lap A-B · nhip · luu | **Hang nut chung tren THANH CHINH** (`toolbar_global_actions`) | Ca ba |
| Sua ban nhac: copy · paste · xoa not · hop am · loi · chu · thong tin bai | Thanh phu 48dp (`toolbar_edit_actions`) | **Chi Soan** |
| Hoan tac · Lam lai · Ban phim so (MenuItem) | Trinh don thanh chinh | **Chi Soan** |
| Phim tat · Gioi thieu · May go nhip | Trinh don tran (ba cham) | Ca ba |

Thanh chinh von da ton tai va con trong o giua, nen 6 nut chuyen len do ton
**0 pixel**. Doi lai, o **Xem va Phat thanh phu bien mat han**: ban nhac cao
them **48dp that**.

**Khong co danh sach "che do nao hien nut nao".** Ca hai cho (thanh phu va
ba muc trinh don) deu chi hoi `TGAppMode.isEditable()` — cho duy nhat tra loi
"che do nay co sua duoc khong" trong app.

**Quyet dinh kien truc (dung ban lai):**

1. **Hang nut chung la ImageButton THAT nam trong `<Toolbar>`, khong phai
   MenuItem.** Giu nguyen id nen `TGLayoutManager` (doi bieu tuong ngang/doc)
   va `TGMetronomeManager` (doi bieu tuong bat/tat) **khong phai sua mot dong
   nao**; `addClickEffect()` cung con. Lam bang MenuItem la phai viet lai ca
   hai cho do de doi `setIcon`.
2. **Mau hang nut chung la mau TUYET DOI** (`@color/ivory` tren `@color/wood`),
   va o bam dung drawable rieng `toolbar_main_icon_chip`. Thanh chinh **toi o
   ca hai che do sang/toi**, nen dung lai `toolbar_icon_chip` cua thanh phu
   (cai do lat mau theo che do) se cho ra o bam toi tren nen toi o che do sang.
   Vi la mau tuyet doi nen `applyThemeColors()` **khong** dat lai hang nay.
3. **MenuItem phai di qua `invalidateOptionsMenu()`.** MenuItem khong phai View
   nen khong co duong nao dat lai truc tiep. `applyModeChrome` goi
   `invalidateOptionsMenu()` moi lan doi che do; `TGMainMenu.applyMode` dat lai
   `setVisible`. Re: mot lan thoi lai 7 muc.

### Viec 2 — copy / paste / xoa con can khong? **CON CAN. Giu lai.**

Chu du an hoi "T36a da co thanh cong cu ngu canh roi, ba nut nay thua chua?".
Da doi chieu ma nguon: **khong trung lap**, ba cap lenh khac nhau han.

| Tren thanh | Thuc chat | Tren thanh ngu canh T36a |
|---|---|---|
| Copy | `TGMeasureCopyDialogController` — chep **CA O NHIP** vao clipboard, co hop thoai chon khoang | khong co gi tuong duong (thanh ngu canh khong dung clipboard) |
| Paste | `TGMeasurePasteDialogController` — dan o nhip, co tuy chon | khong co |
| Xoa not | `TGDeleteNoteOrRestAction` — xoa tai **CON TRO**, khong can quet chon | `Xoa` chi chay tren **vung da quet chon** |

Thanh ngu canh T36a co dung sau nut: `Nhan ban · Di chuyen · Xoa · Thang ·
Giang · Truong do` (`TGSelectionToolbarView`, dong 434-454). "Nhan ban" la
nhan doi tai cho tren ban nhac, **khong phai** chep vao clipboard de dan sang
cho khac. Va muon dung bat ky nut nao cua no thi phai quet chon truoc.

Nen: **giu**. Doi lai, tu T57 ba nut do chi con hien o Soan — dung cho duy
nhat dung duoc chung.

### Viec 3 — nut nhip chi con MOT viec (XONG)

**Brief giao viec noi SAI mot cho, ghi lai de khong ai chep lai:** brief viet
nhan giu nut nhip la *"go nhip (tap tempo)"*. **Khong dung** — grep ca du an
khong co tap tempo o dau. Nhan giu mo `TGMetronomeDialogController`, tuc la ca
mot bang **May go nhip** doc lap: nhip do rieng, so chi nhip, den bao phach,
chon am thanh (Side Stick/Woodblock/Cowbell/Agogo/Triangle), am luong, nut
phat/dung.

Van de chu du an neu ra **van dung**: mot nut hai viec, va viec thu hai khong
co gi tren man hinh noi la no ton tai.

Da lam: bo `setOnLongClickListener`. Nut chi con bat/tat tieng go nhip cua bai.
Bang "May go nhip" co **hai duong vao nhin thay duoc**: nut trong hop thoai
**Doi nhip do** (dung cho no thuoc ve) va muc **May go nhip** trong trinh don
tran.

### Da kiem tren may (Galaxy Tab R52Y509V2CY)

Anh chup truoc/sau o ca ba che do, da tu xem bang Read tool:

- **Truoc**, Xem: hang 15 nut day du, trong do 7 nut dan toi lenh bi chan o
  Xem; them Hoan tac/Lam lai/Ban phim so tren thanh chinh cung bi chan.
- **Truoc**, Phat: thanh phu da an (T24b) nhung Hoan tac/Lam lai/Ban phim so
  **van con** tren thanh chinh.
- **Sau**, Xem: thanh phu bien mat, hang nut chung 6 nut tren thanh chinh,
  khong con muc sua nhac nao.
- **Sau**, Soan: thanh phu hien lai voi dung 7 nut sua nhac; Hoan tac/Lam
  lai/Ban phim so tro lai.
- **Sau**, Phat: nhu Xem, cong ban dieu khien phat.
- Che do **toi** + bo cuc **doc**: hang nut chung van sang ro tren go cam.
- **Doi che do qua lai 10 luot** roi chup: khong ket sai trang thai.
- Trinh don tran co du ba muc; bam **May go nhip** mo dung bang.
- Logcat khong co loi nao cua app.

### Con no (viec 4 — CHUA LAM, co y)

**Sinh danh sach phim tat tu cac lenh da dang ky.** Hop thoai
`TGShortcutsHelpDialogController` dang **viet tay** nen luon lac hau sau moi
dot them tinh nang (hien da lac hau so voi T41-T45). Dung bai hoc "danh sach
thu hai la nguon loi cam" cua CLAUDE.md: danh sach do phai **suy ra** tu
`TGActionConfigMap` / `TGActionInstaller` chu khong duoc liet ke tay.

Huong lam cho phien sau: dat ten hien thi + to hop phim ngay canh cho dang ky
lenh (hoac mot bang tra cuu lay `actionId` lam khoa), roi hop thoai chi duyet
danh sach lenh da dang ky ma dung. Chua lam vi het luot dung trong tuan —
**khong lam do dang** la quyet dinh co y, khong phai bo quen.

**Tap tempo that su** (go may cai de ra nhip do) van chua co. Neu lam thi cho
dung la hop thoai Doi nhip do, va nen thay luon cai `Spinner` chon nhip do o
do bang thanh truot (kieu cu, trai voi nguyen tac giao dien trong CLAUDE.md).

## T57b — nút nhịp trên thanh công cụ mở MÁY GÕ NHỊP RIÊNG (24/11) — XONG

Chủ dự án nói lại cho rõ sau T57: **hiểu sai ý ở chỗ máy gõ nhịp.**

- Bật/tắt tiếng gõ nhịp **chạy theo bài** đã có nút riêng trong bảng điều khiển
  chế độ Phát rồi, và như thế là đủ.
- Cái người dùng cần ở thanh công cụ là **máy gõ nhịp RIÊNG**: "người dùng đôi
  khi chỉ muốn bật máy gõ nhịp để tập luyện một cái gì đó, không phải gõ theo
  sheet nhạc đang mở".

Tức là hai chức năng nhét vào một nút trước đây thì **cái phải giữ lại là cái
nhấn giữ** (mở bảng Máy gõ nhịp), chứ không phải cái bấm một chạm (bật/tắt theo
bài). T57 đã giữ nhầm cái kia.

### Đã sửa
- `TGMetronomeManager`: một chạm mở thẳng `TGMetronomeDialogController`. Không
  còn gọi `TGTransportMetronomeAction`, không còn Toast báo bật/tắt.
- Biểu tượng **không đổi theo trạng thái** nữa. Nút không bật/tắt gì cả; biểu
  tượng sáng/tắt sẽ nói dối rằng bấm vào là bật, mà lại nói dối theo trạng thái
  của một thứ khác (tiếng gõ nhịp của bài) mà nút này không điều khiển.
- Bỏ mục "Máy gõ nhịp" khỏi trình đơn tràn (T57 vừa thêm): nay nút trên thanh
  mở thẳng bảng đó bằng một chạm, để thêm một mục nữa là hai đường vào cho cùng
  một thứ.
- Giữ nút mở Máy gõ nhịp trong hộp thoại Đổi nhịp độ — chỗ đó là ngữ cảnh khác
  (đang chỉnh nhịp độ của bài), không phải đường vào trùng.

### Đã kiểm trên máy (Galaxy Tab, ảnh đã tự xem)
Chế độ Xem, một chạm vào nút nhịp trên thanh → bảng **Máy gõ nhịp** hiện đủ:
4/4, 120 BPM, nút phát, thanh trượt nhịp độ, bốn đèn phách, âm lượng, chọn tiếng
Side Stick. Máy trả nguyên trạng, tệp của chủ dự án không đụng.

### Còn nợ
- Hộp Máy gõ nhịp còn dùng `Spinner` chọn số chỉ nhịp — kiểu desktop cũ mà
  `CLAUDE.md` bảo thay bằng cách chạm.
- Chuỗi `metronome_status*` trong strings.xml nay không còn chỗ gọi; để lại,
  dọn chung với đợt dọn chuỗi sau.

## T58 — Soi not cac anh bitmap con lai

Con 9 anh PNG dang duoc dung that. Logo (tiktok, youtube, con ga) dung de la
bitmap. Nhung vai cai la BIEU TUONG dang le phai la vector: tunning_image,
string_count_image, sample_song, privacy_policy, bass_guitar_image,
metronome_image_on da xoa... Chung KHONG DOI MAU theo che do duoc, nen se lo ra
o che do toi dung nhu nut hop am vua roi.

BAI HOC (da tra gia hai lan): doi anh bitmap thanh vector thi PHAI them luon
`android:tint` nhu cac vector anh em - moi thuoc tinh to mau cua hang xom deu da
bo qua cai nut do tu truoc.

**Thêm ở T59 (23/11):** không gặp ảnh bitmap nào trên đường đổi chế độ — hai
thanh công cụ và bàn phím số đều là vector có `tint`, nên không có nút nào mất
màu. Nhưng bắt được **một chỗ tương phản sai, không phải bitmap**: thanh tab của
ngăn kéo ở chế độ tối là **chữ trắng trên nền hổ phách `#FFB300`** (`Tập tin` /
`Tài khoản`), đo được ~2,1:1 — dưới chuẩn 4,5:1. Đã đối chiếu pixel: y hệt khi
mở app sạch ở chế độ tối, nên là nợ có sẵn. Chữa đúng cách là lấy `onPrimary`
(`#241A12` ở chế độ tối) làm màu chữ cho thanh tab đó, đừng ghi cứng trắng.

## T47 — kính hộp thoại + chữ đi theo chế độ sáng/tối (28/11) — XONG phần chính, CÒN MỘT LỖ

Thi hành QĐ1. **Gốc của lỗi:** tấm kính hộp thoại trong suốt, nên thứ nằm sau
chữ chính là tờ nhạc; T45a đổi tờ nhạc sang kem `#FFFBF5` mà `text_color_white`
/ `title_text_color_white` là trắng tuyệt đối và không có bản `values-night`.
Chế độ sáng đo được **1,03:1**. Chế độ tối không bị.

**Đã làm (4 commit, không sửa tệp layout nào — đúng cách đã chốt ở QĐ1):**

| Commit | Việc |
|---|---|
| `bde1ccb` | `text_color_white` / `title_text_color_white` → `#241A12` ở `values/`, thêm bản `values-night` giữ `#FFFFFF`. Kèm `dark_orange` `#A85C00` → `#944B00` |
| `8986611` | 7 tệp `drawable-night/` **sao y bit** hiện trạng (đã kiểm bằng `cmp`) |
| `0106d2b` | 7 tệp `drawable/` bản chế độ sáng |

**Đo được (WCAG 2.1, dán lớp alpha lên tờ nhạc rồi tính):**

| Tấm kính | Nền thật (sáng) | Chữ (sáng) | Chữ (tối) |
|---|---|---|---|
| `_20per` | rgb(245,236,219) | **14,56:1** | 11,51:1 |
| `_50per` | rgb(245,236,219) | **14,52:1** | 8,94:1 |
| `_80per` | rgb(238,229,214) | **13,69:1** | 10,12:1 |
| `_deep` | rgb(244,236,218) | **14,46:1** | 14,25:1 |
| `rounded_icon_bg_2` | rgb(247,239,224) | **14,92:1** | 8,62:1 |

**Hai thứ brief giao việc không nói, đã tự đo ra:**

1. `dark_orange` (chữ nút OK/Huỷ, **29 tệp**) đạt 4,85:1 trên tờ giấy nhưng chỉ
   **4,02–4,38:1** trên tấm kính kem mới — tức chính T47 làm nó trượt. Hạ xuống
   `#944B00` (= `secondary`, sắc độ **đã có** trong bảng màu, không sinh sắc độ
   thứ ba) → 5,16–5,63:1.
2. Viền brief đề nghị (`#24`/`#2E`) chỉ đo 1,32–1,43:1 trong khi viền của chính
   bản chế độ tối đo 2,24–3,55:1. Đã dùng `#5C`/`#66`/`#80` để khớp từng cặp.

**Rủi ro QĐ1 mục 3 KHÔNG xảy ra.** Số trên phím bàn phím lấy
`app:tint="?attr/colorOnSurface"` và T59 chữa bằng cách **thổi lại cả bàn phím**
(`reloadThemeColors`), **không nhuộm cứng** — nên phím sáng + số mực go = 14,56:1.
Đã xem ảnh chụp cả hai chế độ. Lỗi "phím không có ranh giới ở chế độ sáng"
(QĐ1 mục 2) đã hết: phím nay có nền kem + viền mực gỗ 2,42:1.

### Hộp Máy gõ nhịp — ĐÃ CHỮA XONG (28/11, xem BẪY 50)

`dialog_metronome_select.xml` ghi cứng **8 chỗ `@android:color/white`** + 2 chỗ
`@android:color/darker_gray`. Tấm kính dưới nó nay là kem, nên ở **chế độ sáng**
số BPM "120", nhãn "Nhịp", chữ "4/4", viền ô 4/4, hai nút −/+, "Âm lượng:" và
"100%" đều gần như **vô hình (1,17–1,25:1)**. **Đã nhìn thấy trên ảnh chụp máy
thật**, không phải suy từ mã. Chế độ tối **không bị**.

**Đã chữa:** chủ dự án cho phép sửa layout cho riêng việc này; 10 chỗ ghi cứng
nay trỏ `@color/text_color_white`, **trừ** `btn_save_metronome` (chữ trắng ở đó
nằm trên nền `dark_orange` đặc). Đo sau khi sửa: **13,69:1** (sáng) /
**10,12:1** (tối). Đã xem ảnh chụp máy thật cả hai chế độ, và chụp lại Đổi nhịp
độ + Tuỳ chọn hiển thị ở cả hai chế độ để chắc không hỏng chỗ khác.

**Hai chỗ `darker_gray` đi về `text_color_white` chứ KHÔNG về `dim_gray`** (đề
xuất ban đầu của Agent, đã bác sau khi đo): `dim_gray` chữa được chế độ sáng
(4,77:1) nhưng kéo chế độ **tối** từ 4,36:1 xuống **3,53:1** — phạm ràng buộc
"chế độ tối không được xấu đi". `text_color_white` không làm chỗ nào xấu đi.
Giá phải trả: "BPM"/"Nhịp" mất sắc mờ, thứ bậc nay dựa vào cỡ chữ.

### Việc dọn riêng, cố ý hoãn

- **Nút OK của hộp Máy gõ nhịp ở chế độ tối: chữ trắng trên `#FFB300` = 1,79:1**
  (BẪY 52). **Nợ có sẵn từ T45a, KHÔNG phải T47 gây ra** — `dark_orange` ở
  `values-night` đã là `#FFB300` từ trước. Đã nhìn thấy trên ảnh chụp.
  Chữa bằng **một token**: `btn_save_metronome` đổi `@android:color/white` →
  `@color/onPrimary` (vai trò Material "chữ trên màu chủ đạo", đã có sẵn
  `#FFFFFF` ở sáng / `#241A12` ở tối) → đo **6,43:1** và **9,50:1**, cả hai đạt.
  **Đừng** dùng `@color/wood`/`@color/ebony`: đúng ở tối (8,77:1) nhưng hỏng ở
  sáng (2,65:1). Hoãn vì ngoài phạm vi T47 và chỉ 1 tệp dùng kiểu nền này.
- Đổi tên `rounded_dialog_bg_16dp_*` cho đúng bản chất (44 chỗ trỏ) — QĐ1 mục 4.
- Thanh tab ngăn kéo ở chế độ tối: trắng trên `#FFB300` ~2,1:1 (nợ có sẵn từ
  trước T47, T59 đã ghi). Không phải T47 gây ra, và nó không nằm trên tấm kính nào.

## T72 - go lai con so 8 duoi khoa Sol (29/11/2026)

Chu du an quyet dinh: **giu nguyen nhu cu, bo con so 8 di**.

Ly do ho neu thang: *toi cu neu cai gi la ban khong kiem chung ma lam luon, sai
nhac ly het*. Dung. Con so 8 do khong phai do toi suy ra tu nhac ly roi de xuat
- no den tu mot cau phong doan cua chu du an, va toi lam theo ngay.

**An toan:** viec go nay **khong doi mot cao do nao**. T70 chi them hinh ve; no
khong dich not, khong doi so hieu khoa luu trong tep, khong dung tang doc/ghi.
Da kiem: ma ve dung **tung ky tu** nhu truoc T70, khong con tham chieu
paintTrebleOctaveDown / TREBLE_OCTAVE_DIGIT o bat ky dau, dung lai exit 0.

**Dieu phai nho:** app **da ve dung quy uoc guitar tu truoc** (bac 0 = khe tren
cung; day 1 buong doc thanh Mi quang 5 trong khi tieng that la Mi quang 4).
Ket luan do van dung. Go so 8 chi la bo mot dau hieu nhin thay, khong phai sua
nhac ly. Dung ket luan nguoc lai o phien sau.

**Mon no da dong luon:** "khoa Fa cung thieu so 8" - khong con la no nua.

## Chu du an test tren may that - 8 phat hien moi (29/11/2026)

### Che do PHAT

**P1 - khong phong to/thu nho duoc ban nhac.** Chu du an hoi co nen cho tu
phong khong. *Da tra ma: `TGSongViewGestureDetector:119` goi
`songViewScaleGestureDetector.processTouchEvent(event)` NGOAI moi cong chan -
tuc phong hai ngon LE RA van chay o che do Phat.* Phai thu lai tren may that
truoc khi sua bat cu gi: co the dong chu "Da khoa cham vao ban nhac" lam nguoi
dung tuong la khoa het nen khong thu phong. Neu dung vay thi day la loi CHU,
khong phai loi ma.

**P2 - so do hop am bi day len tren, che khuat (anh 2).** Loi that, nhin thay ro.

**P3 - may go nhip can nhap nhay theo phach,** mau khac nhau giua phach manh va
phach nhe. Luu y khi lam: phai lay nhip tu dong ho phat nhac, KHONG dung bo dem
rieng cua giao dien - neu khong se troi dan. Dinh toi mon no co san:
`TGTransportCache.getPlayBeat()` dang co tranh chap luong.

**P4 - keo A/B thi ban nhac khong nhay toi do,** nguoi dung khong biet minh da
chon dung o nhip chua. Can: cuon toi + lam noi o nhip dang chon.

### Che do SOAN

**S1 - ban phim so la CAN THIET, ban phim dieu huong la KHONG** (cham thang len
dong ke TAB la xong). Hien dang dinh cung o day man hinh.

**S2 - de xuat cua chu du an:** cua so cong cu **di chuyen duoc khap man hinh**,
**an/hien duoc**, va **doi duoc giua nhieu kieu** - trong do co kieu **mo phong
can dan** (nhu so do hop am dang co) de soan truc tiep tren can dan.

**S3 - nhom nut ben phai bi cat mat ngoai mep man hinh (anh 3).** Loi bo cuc.

### Hai thu toi tu tim thay trong anh, chu du an chua neu

**X1 - DONG KE KHUONG NHAC BI NGHIENG: KHONG PHAI LOI.** Do la **phoi canh**,
tinh nang co y. `TGModeManager.isPerspectiveAllowed()` tra true cho moi che do
TRU Soan, nen o Phat va Xem khuong nhac nghieng la dung thiet ke. **Dong mon no
"dong ke bi nghieng" lai, dung mo lai nua.**

**X2 - LOI DAU TIENG VIET, NANG.** Trong anh 2, loi bai hat mat chu:
"cun theo c" / "mt" / "tri" / "thng" / "nh." Doc ky thi thay quy luat:
- `la` (chi co dau thanh) -> HIEN DUOC.
- `theo` (khong dau) -> HIEN DUOC.
- `cuon`/`mot`/`troi` (nguyen am vua co dau mu/moc VUA co dau thanh) -> MAT HAN.

Tuc la **nguyen am mang HAI dau bi nuot**, con mot dau thi khong sao. Khop voi
mon no da ngo tu truoc ("nghi ngo mat chu hai dau khi nhap .gp5") - nhung day
la lan dau NHIN THAY no tren man hinh, va no khong chi o duong nhap tep.
**Day la loi nang nhat trong ca dot test nay**: app ngon ngu uu tien Tieng Viet
ma hien sai chinh tieng Viet.

*Canh bao: X2 la suy luan cua toi tu doc anh, CHUA kiem tren may that.* Phai
dung mot bai co dau du kieu de thu truoc khi ket luan.

## Cua so soan nhac - da chot voi chu du an (29/11/2026)

Ban xem thu da dung va chu du an da bam thu:
https://claude.ai/artifact/9oTjptPEme6QcLhFCNHbcA

**Da chot:**
1. **Keo bang THANH TAY CAM o mep tren**, khong keo ca than. Ly do: soan nhac
   la bam nhieu / doi cua so it, nen phai bao ve cai lam nhieu. Thanh tay cam
   phai **cao gap doi** ban mau dau tien.
2. **Bo han VONG CHON NOT nua hinh tron.** Nhung viec cua no KHONG duoc bo
   theo: **hang truong do thanh mot hang LUON HIEN tren noc cua so** (tron,
   trang, den, moc don, moc kep, cham doi, dau lang). Giau sau mot the la bat
   nguoi dung bam hai lan cho moi not.
3. **Bo vien bao icon** cho do chiem cho - nhung **vung cham giu nguyen be
   cao**. Mat vien chu khong mat cho bam. Nen chi sang len luc cham.
4. **Cong cu chia ba nhom theo VIEC**: sua not dang chon / them vao ban nhac /
   o nhip. Khong do ~50 nut thanh mot dong.
5. **Con ba the**: So · Can dan · Cong cu.
6. **ICON LA CHINH, chu an di. Nhan giu mot icon thi hien ten no.** Co cong
   tac "Hien chu duoi icon" cho nguoi moi bat thuong truc.
   *Luu y: nhan giu o day la tren NUT CONG CU, khong phai tren ban nhac - nen
   khong dung gi toi cu chi soan nhac.*
7. **Ep man hinh ngang CHI o che do Soan.** Xem va Phat de tu do. Toi da phan
   bien de xuat "ep ca app" va chu du an dong y. Ly do manh nhat: may dang
   **khoa xoay** ma app tu lat ngang thi nguoi dung tuong app loi.
8. Luoi cong cu da co the rieng -> **bo han cu chi NHAN GIU tren ban nhac**.
   Mon no "tim cach khac mo luoi" **dong lai**, khong con la van de.

**Thu tu lam:** khung cua so -> ban phim so -> can dan -> cham giu keo buong ->
but cam ung (cuoi cung, phuc tap).

## T76 - Huong dan nguoi moi dung app (viec moi, chu du an neu 29/11/2026)

Chu du an: *"sau nay con lam task huong dan cho nguoi moi dung app nua nen
note giup toi"*.

Chua lam bay gio, nhung **phai thiet ke sao cho sau nay lam duoc re**:
- Co che **nhan giu de hien ten icon** (muc 6 tren) chinh la vien gach dau
  tien - bai huong dan dung lai no, khong viet moi.
- Cong tac "Hien chu duoi icon" nen **bat san** cho nguoi dung lan dau, tat di
  khi ho da quen.
- Moi nut cong cu phai co san mot cau giai thich ngan **bang tieng Viet** ngay
  tu luc tao - dung de sau roi di dien nguoc.

## T78 - Danh bong cua so soan nhac (30/11/2026)

Sau khi chu du an test T77, 6 muc. Da lam 5, muc 4 la cau hoi nen tra loi.

1. **Bo "co dien / hien dai" cho sach ma** -> da sach tu T77. Chi con MOT dong
   chu thich trong `TGComposeWindowController` nhac den ten lop cu. (Con ban
   chep trong `.idea/copilotDiffState.xml` - do la trang thai Android Studio,
   khong bien dich, khong dung vao.)

2. **Ep man hinh ngang KHONG CHAY** - chu du an dung, toi sai.
   **Nguyen nhan:** Android 16 + app nham `targetSdk 36`, may 822dp (>= 600dp)
   -> he dieu hanh **bo qua moi rang buoc huong man hinh**, ke ca
   `setRequestedOrientation`. Khong phai loi ma; ma T77 viet dung nhung bi phot lo.
   Tai lieu: developer.android.com/develop/adaptive-apps/guides/app-orientation-aspect-ratio-resizability
   **Quyet dinh:** KHONG dung duong lach `PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY`
   (tam thoi, mat o API 37, lai ep ca app vao che do tuong thich). Thay vao do
   **go han ep xoay** va lam cua so dung duoc ca doc lan ngang.
   -> Muc 2 cua so no T77 ("ep ca app xoay ngang") **dong lai, khong lam duoc**.
   **GIU** `configChanges="orientation|screenSize"`: no doc lap voi viec ep, va
   no la cai chan khong cho xoay may day nguoi dung ra khoi che do Soan.

3. **"Hien chu" thuong truc** - bo cong tac, bo `KEY_SHOW_LABELS`, chu luon hien
   (10sp, mot dong). Nhan giu VAN hien ten day du - giu co y cho T76.
   -> Gach dau dong "cong tac nen bat san" trong T76 **het hieu luc**.

4. **Cac kieu soan khac** (can dan / cham keo / but) - **chua trien khai, khong
   phai miss**. T77 co y khong dung dai the khi moi co mot the.
   T79 = the Can dan (dung lai `FretboardView`), T80 = the Cong cu.

5. **Bo icon xoa not thua** tren thanh cong cu -> da go `ImageButton
   action_delete_note_or_rest` khoi `activity_tg.xml`. Id va drawable VAN con:
   trinh don ngu canh (`menu_beat`, `menu_selected_beat`), hop Gioi thieu, va
   nut Xoa not trong chinh cua so soan nhac.

6. **Thu gon xau** - dung, da xem anh. Truoc: mot tam chu nhat rong ngang trong
   ruong. Gio: mot **vien thuoc 64x48dp** bo tron het, giua la mui ten len, cham
   vao chinh no la mo lai, van keo di duoc.

**Toi tu kiem lai tren may** (khong chi tin bao cao Agent): dung ngang -> the
Soan, toolbar da het icon xoa not, chu hien duoi icon; thu gon -> vien thuoc;
cham vien thuoc -> mo lai; xoay sang DOC -> **van o che do Soan**, cua so co lai
vua man hinh, khong che ban nhac. Da tra may ve nguyen trang (tu xoay = bat).

**Chua kiem duoc:** khong bam phim so nao vi ban nhac dang mo la viec dang lam
do cua chu du an - bam la sua that. Chi bam Lui/Tien con tro roi dua lai cho cu.

**No moi ghi so:** chuoi `action_delete_note_or_rest` chua dich tieng Viet
(`values-b+vi` dang de trong) - trinh don ngu canh hien chu Anh. Trai uu tien
Viet > Anh > Trung. Chua sua o T78 vi ngoai pham vi.

## T79 - The "Can dan" trong cua so soan nhac (30/11/2026)

**Da lam:** co che the (hai the **So** / **Can dan**) + can dan NAM NGANG ve bang
Canvas + tuy chon hien TEN NOT tren can dan + doi icon vien thuoc sang cay viet.

### Quyet dinh cua chu du an trong dot nay

1. **Can dan NAM NGANG**, khong dung lai `FretboardView` cua hop hop am. Chu du an
   xem hai ban mau roi chon. Ly do: nam ngang trung chieu 6 dong tab tren ban nhac
   va chi cao ~170dp nen con thay ban nhac; ban nam doc cao 330dp che gan het.
2. **Hang the GOP VAO THANH TAY CAM**, khong co hang rieng. Chu du an bac ban dau:
   *"may cai 'so' 'can dan' nay no la nut bam it thao tac nhat nen thu hep de cho
   cac thu can thiet hon the hien. va button hinh nhu dang tan dung lai nhi khong
   phu hop."* Hai the gio chi-la-chu 13sp, the dang mo = chu dam + `colorPrimary`
   + gach duoi 2dp. **Khong con nut nen dac.**
3. **Ten not tren can dan**: bat/tat duoc, **mac dinh TAT**. CHI not tu nhien -
   ngan thang/giang **de trong** (chu du an: *"khong thiet ke cho hop am #, giang"*).
   Toi da noi ro he qua: cu 12 ngan thi 5 ngan khong co chu. Chu du an van chon vay.
   Ngan trong **van bam duoc** binh thuong.
4. **Hai cach viet ten not**, chon trong Tuy chon hien thi: `C D E F G A B` (mac
   dinh) hoac `Do Re Mi Pha Son La Si`.
5. **Icon vien thuoc luc thu gon doi sang `cg_pen`** - dung icon cua
   `action_tab_keyboard_toggle` (`menu_main.xml`), chinh la nut mo/dong cua so nay.
   Chu du an neu, toi kiem: dung.
6. **Ten HOP AM cua phach dang dung**: chu du an KHONG chon, de sau. Chua lam.

### Toi tu kiem gi tren may (R52Y509V2CY), anh o `_verify-T79/`

- `v3_mo.png` - cham vien thuoc cay viet -> mo lai cua so; hang the dung dac ta.
- `v4_candan.png` - can dan ngang: day E-B-G-D-A-E tu tren xuong (**day 1 o tren**,
  trung chieu dong tab), co cot ngan 0, cham dinh vi o ngan 3 va 5.
- `v5_dat_not.png` - cham day 2 ngan 3 -> so **3** len dung dong tab day 2.
- `v8_bat_ten_not.png` - **toi tu soat nhac ly ca 36 o**, dung het:
  E: E F _ G _ A | B: B C _ D _ E | G: G _ A _ B C |
  D: D _ E F _ G | A: A _ B C _ D | E: E F _ G _ A
- `v10_viet.png` - kieu Viet: Mi Pha Son La / Si Do Re Mi / ... chu lot nguyen o
  336dp, khong bi cat.
- `v11_doc.png` - man hinh DOC: cua so co lai, khong tran, "Can dan" khong bi cat,
  nut thu gon con nguyen cho.
- `v12_undo.png` - **hoan tac xoa dung not vua dat** (Agent nghi ngo cho nay, toi
  kiem thi hoan tac chay dung tren duong `TGDropNoteAction`).

### Toi tu sua them mot loi trong diff cua Agent

`reloadNeckOptions()` bi chen vao GIUA khoi javadoc cua `reloadThemeColors()` va
chinh ham do, nen doan chu thich dai ve BAY 41 gan nham ham. Da doi cho hai ham.

### Agent bat duoc tien de SAI cua toi

**`reloadThemeColors()` la MA CHET o CA HAI cho** - `TGComposeWindowView:712` va
`TGDrawerManager:161`, **khong ai goi**. Brief cua toi viet "duong da co... hang
the moi phai di qua duong do". Bay 41 la that (`AndroidManifest.xml:56` co
`uiMode`), nhung con duong do chua noi vao dau. Tren may che do toi **van dung**,
nghia la co duong khac dang lo (nhieu kha nang Activity van bi dung lai). **No
co san tu truoc T79, khong phai do T79.**

### Chua kiem duoc - noi thang

- **Track khong-6-day** (bass 4-5 day, guitar 7 day) va **len day lech (drop D)**:
  chi kiem bang ma, **chua tao track bass tren may de nhin tan mat**. Day la cho
  dang soi nhat.
- **Man hinh hep THAT**: chi gia lap bang `wm size/density`, khong co dien thoai
  hep that. Kieu Viet o man hep (duong thu chu, san 7.5sp) chua ai nhin tan mat.
- **Rung nhe khi cham** va **vet nhay 180ms**: khong chup anh duoc.
- **Do muot khi vuot**: nhin ket qua cuoi thi dung (truot ve ngan chan), nhung
  **chua do khung hinh/jank**.

### No moi / no con

- **`reloadThemeColors()` chet o hai cho** - can mot viec rieng: noi day hoac bo.
- `action_delete_note_or_rest` **van chua co ban Viet** (`values-b+vi:123`).
- **Vung cham theo chieu DOC chi ~25dp/day**, duoi luat 48dp cua du an. Khong co
  cach nao khac trong 170dp chu du an da chot. Bu bang: chia het khong co ke (moi
  diem deu thuoc mot day), moi NGAN >= 48dp theo be ngang (so ngan tu co 5->4->3),
  va nhay o + rung nhe khi cham. **Phai theo doi khi co nguoi dung that.**
- **The "Cong cu" (T80) chua lam** - va cu chi nhan giu tren ban nhac van giu den
  luc do.

## T80 — Thẻ "Công cụ" trong cửa sổ soạn nhạc (30/11/2026)

**Chủ dự án yêu cầu:** *"thẻ công cụ, đa số công cụ đã có ở ngoài và trong đó đang
lặp lại, nên cái nào chưa có ở ngoài thì giữ."* Bố cục: ba hàng vuốt ngang (chủ dự
án chọn).

**Kết quả:** ba hàng vuốt ngang, 62 ô, không vẽ icon mới nào.
- Hàng 1 "Sửa nốt đang chọn" (37 ô), hàng 2 "Thêm vào bản nhạc" (7), hàng 3 "Ô nhịp
  và bản nhạc" (18).
- 15/67 mục của lưới nhấn-giữ bị bỏ vì đã có đường vào khác người dùng thấy được.

**Hai tiền đề SAI trong brief của tôi, Agent bắt được (lần thứ 6):**
1. Brief lấy nguồn lệnh từ `res/menu/*.xml`. Các trình đơn đó là **mã chết**:
   `TGMainDrawer.java:62` tạo `toolsListAdapter` nhưng `fillListView` chỉ được gọi
   một lần (dòng 462) cho `main_drawer_file_items`; `main_drawer_tools_tab` đã bị
   trưng dụng làm bảng tài khoản. Nguồn thật là bảng 67 mục trong
   `TGContextGridDialogController.initItems()`. **Tôi đã kiểm lại bằng grep: đúng.**
2. Brief nói "25 lệnh phải vẽ icon mới" → **sai, số đó là 0**: cả 67 mục đã có sẵn
   `R.drawable.*` + `R.string.ctxgrid_*` có bản tiếng Việt. Món nợ "25 icon" ghi ở
   T79 **không tồn tại**, xoá khỏi sổ nợ.
3. Tôi đếm 4 chỗ trùng, Agent đếm **15**. Tôi đã tự xác minh mẫu (`action_copy` /
   `action_paste` ở `activity_tg.xml`, `action_song_info`): Agent đúng. Nhưng **vẫn
   không phải "đa số"** như chủ dự án tưởng — 15/67.

**Tôi tự kiểm trên máy thật R52Y509V2CY** (ảnh ở `_verify-T80/mgr/`, không commit):
- Dựng lại từ đầu, exit 0; cài bản debug; ba thẻ Số / Cần đàn / Công cụ hiện đủ.
- Ba hàng cuộn ngang độc lập, có đà.
- **Nhíu dây** (ô mở hộp thoại, hàng 1): hộp thoại tiếng Việt mở đúng. Lần đầu bấm
  không mở — vì **chưa chọn nốt**, đúng hành vi của lưới nhấn-giữ cũ.
- **Tăng nửa cung** (hàng 1): ngăn 3 → ngăn 4, khuông nhạc hiện dấu thăng. Đúng nhạc
  lý (dây 1 ngăn 3 = Son, ngăn 4 = Son thăng).
- **Thêm ô nhịp** (hàng 3): hộp thoại tiếng Việt → OK → ô nhịp 2 xuất hiện.
- **Ô sau** (ô CHỮ, hàng 3): con trỏ nhảy từ ô nhịp 1 sang ô nhịp 2.
- Hoàn tác sạch, máy trả nguyên trạng, 13 tệp `.cg` của chủ dự án không bị chạm.

**CHƯA kiểm được, nói thẳng:**
- **8 ô cường độ (ppp…fff) không kiểm được bằng mắt**: app **không vẽ cường độ lên
  bản nhạc ở bất cứ đâu**. Tôi chỉ chứng minh được bằng mã:
  `TGActionProcessor.fillActionContext:56-59` đổ `this.attributes` **sau** ngữ cảnh
  mặc định nên ghi đè được `ATTRIBUTE_VELOCITY` của con trỏ (BẪY 29). Bấm không gây
  lỗi. Đây là chỗ đáng soi nhất nếu sau này thấy sai.
- Chỉ bấm thật 9 trong 62 ô (5 của Agent + 4 của tôi).
- Chưa làm mờ lệnh không dùng được — lưới nhấn-giữ cũ cũng không làm, nên không tệ
  hơn, nhưng vẫn là nợ.
- Chưa đo khung hình khi vuốt. Chưa thử trên điện thoại hẹp thật.

**KHÔNG gỡ nhấn-giữ — có lý do thật:** hàng "Gần đây" (`MAX_RECENT = 15`) trên máy
chủ dự án **đang có dữ liệu thật**, thẻ Công cụ không có cơ chế đó. Gỡ là mất trắng.
Cần chủ dự án quyết có bê "Gần đây" thành hàng thứ tư không.

**Lỗi sẵn có phát hiện, không sửa vì ngoài phạm vi:** `TGBeatMenu.java:64` nối
`R.id.add_chord` với `TGTextDialogController()` — hợp âm mở hộp chèn chữ. Trình đơn
đó đang chết nên chưa ai gặp.

## T82, T83 — ĐANG XẾP HÀNG, CHƯA LÀM (chủ dự án giao 30/11/2026)

Chủ dự án nêu hai việc rồi chốt: *"chưa cần thực hiện bây giờ, tập trung hoàn thành
các nhiệm vụ cũ"*. Ghi lại để khỏi rơi, **không triển khai** cho tới khi hàng đợi
hiện tại xong.

### T82 — Hộp thoại chưa tối ưu cho nhỏ gọn
> *"các cửa sổ như copy, paste, etc... hiện tôi thấy cỡ chữ và size cửa sổ chưa được
> tối ưu cho nhỏ gọn, thiết kế chuẩn cũ không còn phù hợp"*

Số đo tôi đã lấy trước khi dừng:
- **43 bố cục hộp thoại** trong `res/layout/`.
- `TGDialogTitle` (`styles.xml:157`): **18sp đậm + padding 12dp** mọi phía.
- Thân hộp thường thêm `padding 12dp` nữa; chữ thân mặc định ~16sp.
- Hàng nút lệch: `paddingEnd=30dp` so với `paddingStart=4dp` (xem
  `view_bend_dialog.xml`) — không cân, không có lý do nào thấy được.
- `view_bend_dialog.xml` còn `minWidth=280dp` và khung vẽ cứng `200dp`.

Hướng đề nghị (chưa chốt): tiêu đề 15sp, đệm 9dp, thân 14sp, hàng nút cân hai bên
nhưng **giữ chiều cao chạm 40–48dp** — cắt khoảng trống thừa và chữ lặp, **không**
cắt vùng chạm. Đã dựng sẵn bản mẫu so sánh hai kiểu, chưa đưa chủ dự án xem.

### T83 — Biểu đồ níu dây (bend) nhìn thô
> *"các cửa sổ hiệu ứng như bend các chart vẽ bằng các grid nhìn thô, không mềm.
> có ý tưởng nào mới mẻ hơn không?"*

Nguyên nhân thật, đọc từ `TGBendEditor.java`:
- Lưới **13×13** (`MAX_POSITION_LENGTH=12`, `MAX_VALUE_LENGTH=12`).
- Màu **viết cứng tuyệt đối**: đen `0,0,0`, xanh `0,0,0xff`, đỏ `0xff,0,0`, xám
  `0x99`. **Không theo chế độ sáng/tối** — đây là BẪY 41 ở dạng nặng nhất.
- `painter.setAntialias(false)` **đặt tay** cho mọi nét lưới và cho cả điểm kéo →
  đúng là lý do "nhìn thô", không phải cảm giác.
- Điểm kéo là **hình vuông 5 pixel** (≈1.8dp ở mật độ 280). Luật dự án là 48dp.
  Đây không phải chuyện thẩm mỹ mà là **không bấm trúng**.
- Trục dọc tới **12 nửa cung = 1 quãng tám**. Guitar thật căng tối đa ~2 cung, nên
  **hơn 2/3 khung vẽ là vùng chết**.

Ba hướng đã dựng mẫu bấm được (chưa đưa chủ dự án xem):
- **A · đường cong mềm** — vẫn vẽ tay, chỉ còn vạch có nghĩa (½, 1, 1½, 2 cung), nét
  bezier mượt, nút kéo 11dp bán kính.
- **B · chọn mẫu rồi chỉnh** — bốn kiểu níu dây hay dùng hiện thành hình, một chạm
  là xong; "chỉnh tay" mở A ở lớp sau.
- **C · ba thanh trượt** — bỏ hẳn ô vẽ: căng mấy cung / căng ở đâu trong phách / có
  nhả về không.

Khuyến nghị của tôi: **B trước, A nằm sau nút "chỉnh tay"**. Ba cách không loại nhau.
Bản mẫu HTML nằm ở scratchpad của phiên, phải dựng lại nếu phiên bị xoá.

## Quyết định 30/11/2026 — BỎ hàng "Gần đây", mở đường gỡ nhấn-giữ

Chủ dự án trả lời câu tôi hỏi sau T80: **"không cần hàng 'gần đây'"**.

Đây là chỗ chặn **duy nhất** mà Agent T80 nêu khi từ chối gỡ cử chỉ nhấn-giữ: lưới
nhấn-giữ có hàng 15 lệnh dùng gần nhất (`RECENT_ACTIONS`, `MAX_RECENT = 15`) và trên
máy chủ dự án hàng đó đang có dữ liệu thật, mà thẻ Công cụ không có cơ chế này.

Chốt: **không bê sang, và chấp nhận mất hàng đó.**

Chỗ chặn thứ hai của Agent T80 — *"chủ dự án chưa nhìn thấy các đường vào mới lần
nào"* — nay cũng hết: họ đã dùng thẻ Công cụ trên máy và góp ý về nó (ô cường độ).

**Việc tiếp theo (chưa mở):** gỡ `TGSongViewGestureDetector.onLongPress` (~dòng 171)
và toàn bộ `TGContextGridDialogController`. Điều kiện trước khi gỡ, phải kiểm lại
bằng mã chứ không tin con số cũ:
- T80 đối chiếu 52 ô vào thẻ Công cụ + 15 đường vào khác = **67/67**, không lệnh nào
  mất đường. T81 đưa thêm 6 lệnh vào thẻ → phải **đếm lại từ đầu**, đừng cộng dồn.
- `pickstroke` và `fix_voice` vẫn **chưa có đường vào nào** (T80 để ngoài vì không
  chạy được bằng `bindKey`). Gỡ lưới là hai lệnh này mất hẳn → phải giải quyết
  trước, hoặc chấp nhận mất và nói rõ với chủ dự án.
- Xoá hẳn mã lưới, không để lại mã chết — luật dự án.

## T84 — MARKETING: chiến lược đặt quảng cáo (chưa mở)

Chủ dự án 30/11/2026: *"có một task marketing thảo luận chiến lược đặt quảng cáo
cho app như thế nào nên nếu đang bị mất thì cứ bỏ qua, làm ở task marketing sau."*

**Món nợ chuyển vào đây:** T81 gỡ thanh phụ `toolbar_edit_actions`. Ba nút của nó
(*lời nhạc*, *thông tin bài*, *hợp âm*) trước đây chạy quảng cáo xen kẽ qua
`adManager.showInterstitialIfAvailable`. Ô thay thế trong thẻ Công cụ **không có**,
vì cả thẻ Công cụ xưa nay không gài quảng cáo. Chủ dự án đã biết và **chấp nhận mất
ba điểm chạm quảng cáo này**, để bàn chung trong T84 thay vì vá lẻ.

Khi mở T84, những chỗ hiện đang gài quảng cáo cần rà lại cho nhất quán — hiện tại
việc gài là **tuỳ hứng theo từng nút** chứ không theo luật nào:
- `TGActivity.kt`: thông tin bài, tuỳ chọn hiển thị, danh sách bè.
- Lưới nhấn-giữ có gài ở Tempo.
- Thẻ Công cụ (nay 50+ ô): không có ô nào.

Nhắc khi bàn: **"Không quảng cáo thật trên máy dev"** là luật đang có hiệu lực.

## T81 — Dọn thanh phụ vào thẻ Công cụ + xếp icon lên đầu hàng (30/11/2026)

**Chủ dự án yêu cầu, nguyên văn:**
> *"trong thẻ công cụ các công cụ có icon đưa lên đầu hàng"*
> *"thanh subtoolbar (có: icon copy, paste, chord, lyric,...) đựa vào thẻ công cụ
> luôn dọn thanh đó cho rộng mành hình."*
> *"mf, fff mấy cái đó chắc không cần text dưới đâu, cần icon hiện tại là được. Vì
> nó trùng lặp về biểu tượng á."*

### Đã làm
- `orderByIcon()` xếp **ổn định** ô có icon lên đầu mỗi hàng, làm LÚC DỰNG chứ không
  xếp tay trong bảng — người thêm ô sau không phải nhớ luật.
- Gỡ hẳn `toolbar_edit_actions`; 6 lệnh của nó vào thẻ Công cụ: **hợp âm, lời nhạc,
  văn bản** (hàng 2); **sao chép, dán, thông tin bài** (hàng 3).
- 8 ô cường độ `ppp…fff` **chỉ còn icon**, bỏ nhãn chữ, icon phóng 16dp → 24dp.
  Dựng bằng `ImageView` chứ không phải `TextView` rỗng chữ.
- Dọn tài nguyên chết: `toolbar_icon_chip.xml`, style `ModernToolbarIcon`, 5 màu
  `toolbar_edit_*`/`toolbar_icon_chip_*` ở cả `values` lẫn `values-night`, và các
  chú thích mô tả chúng.

### Tôi tự kiểm trên máy R52Y509V2CY (ảnh `_verify-T81/mgr/`, không commit)
- **Lấy lại đúng 48dp**: tôi quét cột điểm ảnh — khuông nhạc ở **Soạn** nay nằm
  y=151→392, bằng đúng ở **Xem** (151→391). Trước T81 Soạn thấp hơn 48dp.
  **Cả ba chế độ nay cao bằng nhau.**
- **Hợp âm chạy thật**: mở đúng hộp "Tên hợp âm" (không phải hộp chèn chữ), chọn C
  → **Áp dụng** → sơ đồ thế bấm hiện trên khuông và các nốt 0-1-0-2-3 vào tab. Tức
  là ngữ cảnh track/ô nhịp/phách/bè được điền đủ.
- **Chế độ tối**: mọi icon và nhãn mới đều sáng, đọc được (BẪY 41).

### Một lỗi tôi bắt được và bắt sửa — và thước đo của tôi cũng sai
Ô chỉ-có-icon ban đầu **lệch lên trên**. Tôi đo được 16px bằng cách so *tâm vệt mực*
giữa ô chỉ-icon và ô có nhãn. **Thước đó sai**: tâm vệt mực của chính các ô có nhãn
đã lệch nhau 2–6,5px chỉ vì nét chữ khác nhau. Agent tìm mép vạch ngăn (y=550) để
lấy **tâm ô thật** (hàng 1 = 466..550, tâm 508) — thước đúng. Theo thước đó:

| | tâm vệt mực | lệch so với tâm ô |
|---|---|---|
| trước khi sửa | 490,0 | **−18,0 px** |
| sau khi sửa (tôi tự đo lại 5 ô) | 506,5–507,5 | **−0,5 … −1,5 px** |

Nguyên nhân: `TextView` dù không có chữ **vẫn chừa chỗ cho một dòng chữ** bên dưới
hình vẽ, `gravity=center` căn giữa cả cụm nên riêng hình vẽ bị đẩy lên. Sửa bằng
`ImageView`, **không** vá bằng `paddingBottom` — con số đó phụ thuộc cỡ chữ và mật
độ máy, đổi phông là lệch lại.

### TIỀN ĐỀ SAI CỦA TÔI — lần này suýt gây hại thật
Tôi báo với chủ dự án rằng *"Hợp âm mở nhầm hộp chèn chữ"* là **lỗi sống**, dẫn
`TGSelectedBeatMenu:41` và `TGSelectedNoteMenu:81`. Chủ dự án đã quyết "gộp vào sửa
luôn" **dựa trên lời tôi**. Agent dừng lại và kiểm XML — **lỗi đó không tồn tại**:

```xml
<item android:id="@+id/add_chord"
      android:title="@string/action_change_text"      <!-- "Chèn văn bản" -->
      android:icon="@drawable/ic_text_white_24dp"/>   <!-- icon CHỮ -->
```

Người dùng thấy mục ghi **"Chèn văn bản"**, icon chữ, bấm ra hộp chèn chữ. Nhãn,
icon và hành vi **khớp hoàn toàn**. Thứ duy nhất sai là **tên id** `add_chord` —
rác sót từ thời còn nút trên thanh, mà tên id thì người dùng không nhìn thấy.

Cả ba chúng tôi đều chỉ nhìn phía Java (`R.id.add_chord` + `TGTextDialogController`)
mà **không mở tệp XML đọc `android:title`**. Nếu sửa theo quyết định đó sẽ tạo ra
**hai lỗi thật**: biến mục "Chèn văn bản" thành thứ mở hộp hợp âm, và **cắt mất
đường chèn chữ duy nhất** của cả ba trình đơn (đã đếm: không trình đơn nào có mục
chữ nào khác).

**BÀI HỌC — ghi để đừng lặp:** khi mã Java nối một `R.id.*` với thứ "có vẻ sai tên",
**phải mở tệp menu XML đọc `android:title` và `android:icon` trước khi gọi đó là
lỗi.** Tên id là thứ người dùng không bao giờ thấy; nhãn mới là thứ họ thấy.

### Nợ còn lại
- Tên id `add_chord` vẫn là rác (6 chỗ: 3 menu XML + 3 lớp Java). Sau T81 không còn
  ai dùng ngoài 6 chỗ đó nên đổi tên là an toàn, kiểm được bằng grep. **Thuần đổi
  tên, không đổi hành vi** — chưa làm, chờ chủ dự án.
- 3 lệnh mất quảng cáo xen kẽ → đã chuyển sang **T84 marketing**.
- Không quan sát được `TGSelectedBeatMenu`/`TGSelectedNoteMenu` trên máy thật: chạm
  phách không ra, nhấn giữ ra lưới công cụ. Khẳng định "mã sống" mới chỉ là đọc
  đường gọi trong mã, **chưa thấy tận mắt**. Cần biết trước khi gỡ nhấn-giữ.

## T85 — Gỡ lưới công cụ nhấn-giữ, trả lại cử chỉ nhấn-giữ (30/11/2026)

**Vì sao làm:** không phải dọn dẹp. Cử chỉ **nhấn giữ → kéo → thả để đặt nốt** (việc
chủ dự án mong nhất) cần đúng ô nhấn-giữ mà lưới công cụ đang chiếm. Đây là bước bắt
buộc trước tính năng đó.

**Chủ dự án chốt:** *"không cần hàng 'gần đây'"* (hết chỗ chặn của T80), và
*"bỏ hẳn hai lệnh đó"* (gảy lên/xuống, sửa bè chồng nhau).

### Đã làm
- Gỡ `TGContextGridDialogController` + bố cục + `grid_menu_item.xml`.
- `TGSongViewGestureDetector.onLongPress`: **để trống có chủ ý**, javadoc ghi rõ đang
  giữ chỗ, và cảnh báo **nửa việc còn lại** là dọn quét chọn (T35) đi đâu — không
  được tự làm. Xoá luôn khối `onLongPress` bị chú thích ở dòng 166-169.
- Bỏ đường vào của `pickstroke` và `fix_voice` ở `menu_beat.xml` / `menu_measure.xml`
  và hai lớp trình đơn tương ứng.
- Xoá 10 chuỗi `ctxgrid_*` mà thẻ Công cụ không dùng (có đường vào khác).

### RANH GIỚI SỐNG CÒN tôi đặt ra và đã giữ
"Gảy lên/gảy xuống" **không chỉ là một nút**: `TGPickStroke` nằm trong mô hình bản
nhạc, trong **định dạng tệp `.cg`** (`TGSongReaderImpl`/`TGSongWriterImpl`/`TGStream`),
trong đọc/ghi Guitar Pro (GP4/GP5/GPX) và trong bộ vẽ (`TGBeatImpl`).
**Luật: không chạm một dòng nào dưới `common/`.** Đã kiểm: diff không có tệp nào
dưới `common/`. Bài đã có dấu gảy vẫn vẽ đúng, vẫn lưu đúng — chỉ mất chỗ đặt dấu mới.

### HAI TIỀN ĐỀ SAI CỦA TÔI (lần thứ 9 và 10)
1. Brief viết *"gỡ lưới sẽ làm mất `pickstroke` và `fix_voice`"*. **Sai** — hai lệnh
   đó **chưa bao giờ nằm trong lưới**. Chúng ở `TGBeatMenu`/`TGMeasureMenu`, mở qua
   `TGMainDrawerToolsListAdapter`, mà adapter đó **không bao giờ được gắn vào
   ListView nào**. Tức là **hai tính năng này đã rụng khỏi app từ trước, không ai
   ghi nhận**. Tôi đã tự grep xác minh.
2. Brief **không biết lưới còn đường vào thứ hai: phím `Shift+O`**
   (`TGShortcutManager.kt`). Chỉ gỡ cử chỉ là gỡ nửa vời. Đã bỏ luôn; phím đó chưa
   từng có trong bảng phím tắt nên không hứa gì với người dùng.

Agent còn sửa một chú thích **sai từ lúc viết**: `rounded_icon_bg_2.xml` ghi rằng
`grid_menu_item.xml` là "chỗ duy nhất dùng tệp này" — thực tế `styles.xml:232,242`
vẫn dùng. Tin chú thích đó mà xoá là hỏng giao diện chỗ khác.

### Tôi tự kiểm trên máy R52Y509V2CY — có cả PHÉP ĐỐI CHỨNG
Thử trực tiếp trên bài **CHÂN TÌNH** của chủ dự án, **không lưu**, đối chiếu điểm ảnh:
- **Nhấn giữ**: so ảnh trước/sau (bỏ vùng đồng hồ) → **khác nhau = None**. Không lưới,
  không nhảy con trỏ, không đặt nốt.
- **Kéo một ngón**: quét chọn vẫn chạy, vệt chọn hiện, 3 nốt được tô (T35 nguyên vẹn).
- **Chạm một phát**: ở vị trí thử, con trỏ dời nhưng **không đặt nốt**. Tôi **không
  đoán**: `git stash`, dựng lại **bản HEAD trước T85**, chạm **đúng toạ độ đó** →
  **kết quả y hệt**. Vậy đây là hành vi vốn có (chỗ đó đã có dấu lặng chiếm),
  **T85 không làm hỏng T69**. Đã `stash pop`, đối chiếu `git status` trước/sau:
  giống hệt, không mất gì.
- Máy trả nguyên trạng. **Phát hiện và sửa một vết Agent để lại khi chết giữa chừng:
  máy bị ép mật độ hiển thị 240** (gốc 280, không ép) — đã `wm density reset`.
- 13 tệp `.cg` nguyên vẹn, ngày tháng không đổi.

### CHƯA kiểm được — nói thẳng
- **Cử chỉ hai ngón (cuộn + phóng to, T37) chưa thử bằng tay**: `adb input` không
  giả lập được đa chạm. Nhưng diff của `TGSongViewGestureDetector` **chỉ động vào
  phần import và `onLongPress`** — `processTouchEvent`, `panByFocus` và `onScroll`
  **không đổi một ký tự**, và đường hai ngón chưa bao giờ đi qua `onLongPress`.
  Nên rủi ro gần bằng không, nhưng **chưa có bằng chứng tận mắt**. Cần chủ dự án
  xoè hai ngón thử một lần.
- Chưa thử chế độ Xem / Phát sau khi gỡ.
- Phép thử lưu-rồi-mở-lại: **không làm**, vì không có sửa đổi nào để lưu và tôi không
  muốn tiêu một lượt trong giới hạn 3 lần lưu/ngày của chủ dự án.

### Nợ để lại
- `TGMainDrawerToolsListAdapter` + 10 trình đơn ngữ cảnh + 4 trình đơn thông minh +
  `TGShowSmartMenuAction` là **mã chết**. Không xoá trong T85 (ngoài phạm vi, và to).
- Hộp thoại gảy lên/xuống (`TGPickStrokeDialog*`, `view_pickstroke_dialog.xml`) vẫn
  còn tệp vì hai trình đơn thông minh đã chết vẫn trỏ tới. Dọn chung khi mở việc xoá
  mã chết.
- `TGChangePickStrokeUpAction`/`DownAction` ở `common/`: giữ nguyên, không ai gọi.

**Bổ sung T85 (chủ dự án xác nhận):** cử chỉ **hai ngón** (cuộn + phóng to, T37) đã
được chủ dự án thử tay trên máy — *"tôi test thử 2 ngón bình thường"*. Chỗ "chưa
kiểm được" của T85 nay đã đóng. T85 không còn lỗ hổng kiểm chứng nào.

## T86 — Nhấn giữ → kéo ngang chọn ngăn → nhấc ngón đặt nốt (01/12/2026)

**Tính năng chủ dự án mong nhất từ đầu dự án.** T85 đã dọn sẵn chỗ nhấn-giữ cho nó.

**Chủ dự án chọn cử chỉ** (xem ba kiểu kèm hình phác rồi chốt): đặt ngón đúng dây →
giữ → **kéo ngang** chạy số ngăn → nhấc ngón là đặt nốt. **Kéo dọc không ăn gì.**
Lý do họ chọn: dây chọn bằng chỗ đặt ngón nên nhìn là thấy, và chỉ một hướng có tác
dụng nên khó bấm nhầm.

### Phát hiện quan trọng nhất: bộ máy đã có sẵn
`TGNoteDragController` viết cho một "bảng mẫu nốt" (T11) nay không còn —
`startDrag`/`updateDrag`/`endDrag` **không ai gọi**. Nhưng nó đã có: vẽ nốt mờ bám
ngón, gợi ý ngăn đúng tông, thả qua `TGDropNoteAction`, và đã được
`TGSongView`/`TGModeManager`/hộp Tuỳ chọn nối sẵn.

→ T86 **nối** bộ có sẵn vào cử chỉ, thêm đúng 2 hàm (`startFretDrag`,
`updateFretDrag`) + 1 hàm vẽ, **không sửa đè đường cũ**. Không đụng `common/`.

### Quét chọn KHÔNG phải nhường chỗ
Android chỉ bắn `onLongPress` khi ngón **đứng yên**; nhúc nhích trước đó là không
bắn. Nên kéo ngay = quét chọn (nguyên như cũ), giữ yên rồi kéo = đặt nốt. Chỉ cần
**một lệnh** `marquee.cancel()` (không phải `clearSelection()` — cái đó xoá oan vùng
chọn cũ của người dùng).

### Bốn quyết định
- **28dp mỗi ngăn.** 16dp thì run tay nhảy hai ngăn; 40dp thì tầm 0–24 vượt bề rộng
  màn hình. 28dp cho 0→24 trong 672dp (màn 823dp) — đi trọn một lần kéo.
- **Bắt đầu từ ngăn gợi ý theo tông** (dùng lại `TGKeyScaleUtil` như T69), để
  chạm-một-phát và nhấn-giữ cho **cùng kết quả ở cùng một chỗ**.
- **Kéo trái xuống ngăn thấp hơn**, kẹp `0..track.getMaxFret()` (không chốt cứng 24).
- **Dưới ngón đã có nốt → ĐỔI NGĂN nốt đó, không đặt chồng.** Theo đúng mô hình thao
  tác chủ dự án đã chốt, ghi trong javadoc `TGMarqueeController` dòng 33-38:
  *"Kéo từ trên một nốt = dành cho việc di chuyển/sửa nốt đó"*.

### Tôi tự kiểm trên máy R52Y509V2CY (ảnh `_verify-T86/mgr/`)
Dùng `input motionevent` (giữ — kéo — nhả) chứ không `input swipe`, vì vuốt thường
không sinh ra `onLongPress`.
- **Giữ rồi kéo ngang**: nốt mờ + **số ngăn hiện ngay cạnh ngón** + vạch dóng + gợi
  ý ở các dây khác. Kéo 160px → đúng ngăn 3. Nhả tay → **nốt thật ra đúng dây, đúng
  ngăn**, khuông nhạc trên cũng hiện nốt tương ứng.
- **Kéo dọc**: ngón đi lên hơn 4 dây, **nốt mờ đứng im trên đúng dây cũ**.
- **Kéo ngay (không giữ)**: quét chọn vẫn chạy, vệt chọn hiện, 3 nốt được tô.
- **Chế độ Xem**: giữ + kéo → so điểm ảnh vùng bản nhạc, **khác nhau = None**.
- **Hoàn tác**: so với ảnh lúc tôi bắt đầu, **khác nhau = None**.
- Máy nguyên trạng, 13 tệp `.cg`, `save_limit` không đụng (`today_count=3`,
  `last_date=20261122`).

### Số đo mượt THẬT (`dumpsys gfxinfo`, cùng kịch bản 40 bước)
| Cử chỉ | 50% | 90% | 99% |
|---|---|---|---|
| T86 nhấn giữ + kéo | 23ms | 28ms | 42ms |
| Quét chọn T35 (đối chứng) | 20ms | 26ms | 30ms |
| Cuộn một ngón (đối chứng) | 21ms | 27ms | 42ms |

**T86 không chậm hơn cái đang có** (chênh 2–3ms là phần vẽ nốt mờ). Nhưng **nền 20ms
là nợ có sẵn, không cử chỉ nào mượt cả.**

### MỘT TIỀN ĐỀ SAI CỦA TÔI (lần thứ 11)
Brief tôi chép javadoc rằng kéo chỉ tốn **~2,3ms** mỗi khung. **Sai.** Con số đó chỉ
là một dòng `drawImage` bên trong `TGSongViewLayoutPainter.paint`. Nó bỏ qua
`TGSongView.onDraw` gọi `paintBuffer` **vô điều kiện mọi khung** — vẽ lại ảnh đệm
ARGB_8888 1440×2304 rồi nạp GPU. Thật là **~20ms, ở MỌI cử chỉ**.

### Nợ
1. **Javadoc `TGNoteDragController` nói sai hiệu năng** (2,3ms vs ~20ms). Ai tin nó
   sẽ đi tìm nhầm chỗ khi tối ưu.
2. **Tuỳ chọn "gợi ý ngăn" không được nạp lại khi mở app.**
   `TGViewOptionsDialogController:300-301` ghi prefs VÀ đặt cờ trên controller, nhưng
   **không ai đọc prefs về cờ đó lúc khởi động**. Nên sau khi tắt mở app, gợi ý luôn
   coi như BẬT dù prefs lưu `false`, và ô tích hiện sai. Làm `TGTapNoteController`
   (đọc thẳng prefs) và `TGNoteDragController` (đọc cờ) **lệch nhau**.
3. Chuyển phần vẽ nốt mờ sang tầng Canvas phần cứng (như `TGMarqueeController.draw`)
   sẽ cắt ~3ms — không cắt được 20ms nền.

### CHƯA kiểm được
- **Rung tay**: adb không đọc được mô-tơ rung. Mã có gọi đủ ba chỗ (bắt đầu cử chỉ,
  mỗi nấc ngăn). **Chủ dự án phải tự cầm máy xác nhận.**
- Chế độ Phát (`TGSongView.onTouchEvent` chặn từ đầu, về mã là không lọt).
- Bè bộ gõ / bass / ukulele — mới thử guitar 6 dây.
- Nhấn giữ trong vùng chọn đã chốt (mã chủ động nhường cho T36a, chưa bấm thử riêng).

### CẦN CHỦ DỰ ÁN QUYẾT
**Công tắc DẤU LẶNG không được hỏi trong cử chỉ này** — cử chỉ chỉ làm một việc là
chọn số ngăn, mà dấu lặng không có ngăn. Trên máy chủ dự án khoá `radial_rest` đang
**BẬT**, nên hiện tại: chạm-một-phát ra **dấu lặng**, nhấn-giữ-kéo ra **nốt**. Hai
đường nhập liệu cho kết quả khác nhau. Có chấp nhận không, hay muốn khác?

## T88 — Bang dieu khien Phat: thu gon thanh vien thuoc nhu cua so Soan (XEP HANG, CHUA LAM)

Chu du an 01/12/2026, nguyen van:

> "cai cua so dieu khien cung cho tuy chon phong to thu nho lai thanh icon nhu o
> edit minh lam cho cua so cong cu vay, nguoi dung se linh dong su dung. nhung co
> ve usage khong du nen ban sap xep cho lam cung duoc."

**Khach thay gi khac:** o che do Phat, bang dieu khien co mot tay cam bam duoc;
bam mot cai thi ca bang bop lai thanh mot vien thuoc nho, tra lai gan het man
hinh cho ban nhac; bam lai thi mo ra. Dong/mo duoc nho qua lan mo app sau.

**Kiem the nao:** vao Phat, bam thu gon -> bang con lai dung mot vien thuoc
64x48dp, ban nhac nhin thay nhieu hon han; thoat app mo lai -> van thu gon;
bam mo -> bang tro lai day du, moi nut van bam duoc.

**Da co san duong di - DUNG VIET LAI:** `TGComposeWindowView` (cua so Soan) da
lam dung viec nay o T78: hang so `KEY_COLLAPSED` luu qua `TGViewOptionsPrefs`,
`toggle` -> `applyCollapsed(animate)`, luc thu gon **bop ca cua so** xuong vien
thuoc 64dp x 48dp (khong phai chi an than, de lai thanh tay cam rong ngang -
T78 da sua chinh cai do vi no "trong nhu mot manh giao dien bi hong").
`TGPlayDeckView` **chua co gi tuong tu**: thu "thu nho" o do chi la he so
`metricScale` tu co lai cho man hinh hep (xem `onMeasure`), khac han.

**KHONG thuoc viec nay:** khong doi nut nao cua bang dieu khien, khong dong vao
T87 (nut khoa cham), khong dong vao `metricScale`.

**Khong duoc cham:** `common/`, SaveLimitManager, tep `.cg`.

**Vi sao chua lam ngay:** chu du an bao usage tuan nay con it, tu sap xep. T87
dang chay truoc.

**Bo sung T88 (chu du an 01/12):** *"bam thu nho thi thanh hinh tam giac phat
nhac mau xanh dang co san tren cua so a"* -> luc thu gon, vien thuoc KHONG phai
mot tay cam trong tron nhu cua so Soan, ma mang **dung cai nut Phat tam giac
xanh** dang nam giua bang dieu khien. Tuc la thu gon xong van bam phat duoc
ngay, khong phai mo ra truoc. Day la khac biet co y voi T78 - dung bat chuoc
may moc.

## T87 — Che do Phat: nut mo khoa + cham dung o nhip (DANG DO, CHO USAGE RESET)

Chu du an 01/12/2026: *"thoi sap xep dung di, cho reset usage roi lam"*.
**Khong co ma nao dang treo. Cay git sach. May nguyen trang, 13 tep .cg.**

### Chu du an muon gi (nguyen van)

> "khi nguoi dung bam mo khoa de dieu khien thi: co the zoom, co the vuot 1 ngon
> de tim den measure can xem hoac can bat dau (A) va chon A. do la dieu toi muon
> no can linh dong nhu vay"

Tuc la dong chu "Da khoa cham vao ban nhac" tren bang dieu khien Phat phai thanh
mot **nut khoa dong/mo**. Mo khoa -> cu chi kieu **Xem** (cuon mot ngon, phong
hai ngon, cham chon o nhip), de tu tim toi o nhip roi bam **A**.

### Agent da dieu tra xong, day la nhung gi DA BIET CHAC

1. **Cham chon o nhip dang KHOA SAN, ke ca o Xem.** Bang chung may that:
   `_verify-T87/10-view-tap-caret.png` - cham o nhip 2, con tro dung im o o 1.
   `TGModeManager.canPointAtScore()`: PLAY -> false vo dieu kien; EDIT -> true;
   VIEW -> `!isPerspectiveActive()`. May chu du an dang BAT phoi canh nen cua
   dong. **Ly do dong la that**: anh bi bop meo luc dan len man hinh, con lop do
   toa do tinh theo toa do CHUA bop -> cang ra mep phai cham cang lech.
2. **Nut A khong dung con tro khi dang phat nhac.**
   `TGTransportSetLoopSHeaderAction` -> `TGTransport.getFocusMeasureNumber()`:
   `MidiPlayer.isRunning()` thi lay **o nhip dang phat**, dung roi moi lay con
   tro. Nen "dang phat -> mo khoa -> keo toi o 30 -> bam A" se chot nham.
3. **Phong to bi khoa san trong luc nhac chay.**
   `TGSongViewController.isScaleActionAvailable()` = `!editorLocked &&
   !MidiPlayer.isRunning()`. Luat cho MOI che do, khong phai loi cua Phat.
4. **TIN TOT - T86 khong the lot vao Phat** du mo khoa het cu chi:
   `onLongPress` -> `TGNoteDragController.startFretDrag` tu hoi `canEdit()` =
   `mode.isEditable()` -> false o Xem/Phat. Quet chon cung vay.
5. **TIN TOT - tu cuon theo nhac tach duoc gon.** Toan bo duong bam-theo-nhac
   nam trong dung mot ham `TGSongView.paintTablaturePlayMode` (~dong 286), chi
   chay khi `MidiPlayer.isRunning()`, chi hai loi goi `moveScrollToCenter` /
   `moveScrollTo`. Them dieu kien "dang mo khoa" o do la du. Khoa lai thi tu
   quay ve cho dang phat, khong phai viet gi them (`easeTowards` lo truot muot).
6. **Nut khoa 48dp:** hang khoa hien cao `dp(34)` (`lockRowHeight()`). Lam vung
   cham 48dp phai lan vao padding hoac doi bang cao them ~14dp - **va voi T88**.

### Chu du an da quyet (01/12)

Ba loi di cho van de phoi canh, chu du an chon: **sua han phep do cho khop phoi
canh** (khong tat phoi canh, khong bo cham-chon). Day la cach dat nhat trong ba,
ho biet va van chon, vi no go luon mon no "Xem cung khong cham chon duoc".

### Toi quyet (chu du an chua bac)

- **Mo khoa thi TAT tu cuon theo nhac.** Khong tat thi keo toi o 30 se bi nhac
  loi ve cho dang phat. Khoa lai thi bam theo nhac tro lai.
- **Mo khoa thi A/B lay o nhip CON TRO**, khong lay o dang phat (go diem 2).
- **Phong to luc nhac dang chay: GIU NGUYEN khoa.** Muon phong thi tam dung.
  Dung vao cho nay luc ban nhac vua ve vua chay la rui ro khong dang. De danh
  mot viec rieng neu chu du an thay vuong that.

### Chia doi, lam theo thu tu

- **T87a — cham dung o nhip khi ban nhac nghieng.** Chi can che do **Xem** cham
  dung la xong. Brief da viet san (xem duoi). Gia thuyet chinh, PHAI KIEM LAI:
  `TGDepthRenderer.compose` (~dong 72) dung phep bop **bon diem nguon -> bon
  diem dich** (`Matrix.setPolyToPoly`), ma tran nhu vay **nghich dao duoc**
  (`Matrix.invert`) -> chay diem cham qua ma tran nghich dao roi moi hoi o nhip.
  Hai cho phai khop tuyet doi: cap `pointY = -getPaintableScrollY()` + `rightScale`
  cua **dung khung hinh dang hien**, va truc bop tinh trong `findContentCenterY`.
  Cach sach: cho `TGDepthRenderer` nho ma tran khung vua ve va mo mot ham
  `mapTouchToScore(x, y)`; dung rai phep tinh phoi canh ra nhieu noi.
  Xong thi mo cua `canPointAtScore()` cho VIEW (PLAY van false).
- **T87b — nut mo khoa tren bang dieu khien Phat.** Lam sau khi T87a xanh.
  Nho sua chuoi `app_mode_play_hint` ("Che do Phat: khoa het tru nut dieu khien
  phat") o **ca hai** tep strings - no se sai khi co nut mo khoa.

### Brief da viet san, dung viet lai

`...\scratchpad\brief-T87a.md` (co the mat khi don may - noi dung chinh da chep
vao muc tren). Ban va cua huong cu (chi he cu chi phong to, **da bo**) con o
`_verify-T87\T87-pham-vi-cu-chi-phong-to.patch`, trong do hai manh con dung duoc:
`processZoomOnlyTouchEvent()` (duong vao chi-phong, chan bang "khong co ma chay"
chu khong rai co che-do khap cac nhanh) va cach cho dong chu khoa sang **luc nha
tay** kem co "cu cham nay da tung co hai ngon", de cu chi hop le khong bi nhay
chu bao loi. Mau do that: chu xam `(183,190,197)`, sang len la `(224,188,95)`.

## T89 — MOT BANG CU CHI DUY NHAT CHO MOI CHE DO (lam TRUOC T87b)

Chu du an 01/12/2026, khi toi noi "T86 khong the lot vao che do Phat":

> "nhung chung ta dang o che do phat ma? neu che do khac nhau thi cac cu chi
> cung tra lai chu? chu tao ra cac mode de lam gi?"

Ho dung. **Ban do cu chi hien khong nam o dau ca** - no rai ra bon noi, moi noi
chan theo mot tieu chi khac nhau:

| Ai chan | Chan theo gi |
|---|---|
| `TGSongView.onTouchEvent` | khoa sach neu dang o Phat |
| `TGModeManager.canPointAtScore` | che do VA phoi canh co dang bat khong |
| `TGNoteDragController.canEdit` | `mode.isEditable()` |
| `TGSongViewController.isScaleActionAvailable` | **`MidiPlayer.isRunning()`** - khong lien quan che do |

Bon cho nay khong ai biet ai. Cau hoi "o che do Phat thi cu chi nao song?" hom
nay **khong tra loi duoc bang cach doc mot cho**. Hau qua da thay that: toi ghi
so sai ("phong hai ngon van chay o Phat"), va agent phai do ca bon noi moi dam
ket luan. Day la nguon goc cua phan lon tien de sai trong dot T85-T87.

**Khach thay gi khac:** truoc mat khong thay gi - day la viec don nen mong.
Nhung sau no, moi cau hoi "che do nay lam duoc gi" deu tra loi duoc chac chan,
va **T87b gan nhu bien mat**: "mo khoa" = *che do Phat muon tam hang cu chi cua
che do Xem*, mot dong, thay vi rai co "dang mo khoa" vao bon cho.

**Kiem the nao:** doc dung mot tep la biet duoc moi che do cho cu chi nao; va
tren may that, ca ba che do hanh xu **y nguyen nhu truoc** (day la refactor,
khong duoc doi mot hanh vi nao).

**KHONG thuoc viec nay:** khong them cu chi moi, khong bo cu chi nao, khong lam
nut mo khoa (T87b), khong dong `common/`.

**Thu tu:** T87a (cham dung o nhip khi nghieng) -> T89 (bang cu chi) -> T87b
(nut mo khoa) -> T88 (thu gon bang dieu khien Phat).

## T86b — Keo chon ngan: khuong nhac phai hien not theo THOI GIAN THUC

Chu du an tu test tren may 01/12/2026, ngay sau khi nhan T86:

> "toi vua test soan nhac cham giu chi hien so duoi tab ma score khong hien not
> theo, lan toi them not real time di chuyen theo tren score nua."

**Hien tai:** trong luc nhan-giu-keo-ngang, chi **hang TAB** co not mo + so ngan
chay theo ngon. **Khuong nhac (score) khong ve gi** cho toi luc nha tay moi thay
not that xuat hien.

**Khach thay gi khac:** keo ngang chon ngan thi **ca hai** cung chay: so ngan
tren TAB, va **dau not truot len/xuong dong ke tren khuong nhac theo tung nac**
- vi doi ngan la doi cao do. Nguoi soan nhin khuong nhac se biet minh dang o not
nao truoc khi nha tay, khong phai nha ra roi moi biet.

**Vi sao dang nhac ly:** mot ngan tren TAB = mot nua cung. Keo qua 2 ngan la len
mot cung, phai thay dau not nhich tren khuong. Keo ma khuong dung im la app dang
noi doi ve cao do.

**Kiem the nao:** o Soan, giu tren day 3 roi keo ngang; chup anh giua chung -
khuong nhac phai co dau not mo dung cao do ung voi so ngan dang hien; keo tiep
vai nac, dau not phai **doi vi tri tren dong ke**; nha tay -> not that trung
khop voi not mo vua thay.

**Noi bat dau:** `TGNoteDragController.paintFretReadout()` / `paint()` - T86 chi
ve not mo tren TAB. Phai tim xem lop ve khuong nhac co duong nao ve not tam
khong, hay phai them.

**Can nho (no T86):** `TGSongView.onDraw` goi `paintBuffer` **moi khung** ->
~20ms/khung o moi cu chi, la no co san. Them not mo tren khuong **khong duoc**
di qua `refreshLayoutPainter()` (20-25ms). Do bang `dumpsys gfxinfo`, co so
sanh truoc/sau. Muot la yeu cau cot loi cua du an.

**KHONG thuoc viec nay:** khong doi cu chi T86, khong doi so ngan/trong do,
khong dong `common/`.

### T86b XONG 06/12/2026 - commit `45e8a25`, da day

**Goc van de khac han brief cua toi.** Lop da co san `paintScoreGhost` ve not mo
tren khuong nhac day du. No khong chay vi `paint()` la **hoac/hoac**:
`if (hit.getRegion() == REGION_TABLATURE) { ...tab... } else { paintScoreGhost }`.
Cu chi T86 chot ngon tren hang TAB nen vung luon la TABLATURE -> nhanh `else`
khong bao gio chay. Khong phai "thieu duong ve".

Cung khong **dung lai** duoc `paintScoreGhost`: no ve tai `hit.getSnapY()`, ma
trong T86 `snapY` la toa do **mot day dan**, khong phai mot bac nhac. Agent viet
ham rieng `paintFretScoreGhost`, khong dung ham cu.

**Phep tinh cao do: tai su dung engine, khong tu tinh.**
`string.getValue() + fret` (nhu `TGMeasureManager.getRealNoteValue`) ->
`TGHitTester.toScorePosition(clef, keySignature, midi)` (phep nghich cua
`TGNotation.computePosition`, co kiem thu vong tron trong `TGHitTesterCheck`).

**Dau hoa - thu brief khong nhac den, va la cho suyt hong.** Ban dau khong co
dau hoa thi keo **ngan 5 -> ngan 6** (Do -> Do thang) cho ra anh khuong nhac
**giong het nhau tung diem anh**, vi hai cao do do cung mot bac. Da them bang
`TGMusicKeyUtils.noteAccidental()` + `TGKeySignaturePainter`.
**BAY: KHONG goi `TGMeasureImpl.getNoteAccidental()`** du no dung hon - ham do
co **tac dung phu**, ghi vao bang `registeredAccidentals` cua o nhip; goi moi
khung hinh trong luc keo se bam nat so sach dau hoa.

**Hieu nang:** truoc 50%=21-22ms / 90%=24-25ms; sau 50%=21-23ms / 90%=25-26ms.
Chenh nam trong nhieu do. 50th = 21ms o **ca hai** ben - do la no `paintBuffer`
san co.

**Hai tien de cua toi bi bac, ghi lai keo lap lai:**
- Toi ghi so T86 do duoc "50%=23 / 90%=28 / 99%=42". Do lai tren chinh HEAD:
  **21-22 / 24-25 / 25-31**. So cu nang hon thuc te.
- Toi ghi "anh 2304x1440 hien thi o 2000x1250 -> nhan 1.15". Khong phai luc nao
  cung the: anh agent chup ve la **1:1**. Phai kiem tung phien, dung nhan bua.

#### No moi cua T86b

1. **Dau not mo rong hon not that 3px.** Not that ve dau voi co
   `scoreLineSpacing - scale/10` va lech x `0.6*scale/10`; not mo dung thang
   `scoreLineSpacing`. Truc doc (= cao do) trung khit, chi mep phai thua ra.
2. **DUOI NOT MO NGUOC HUONG voi not that** - toi tu phat hien khi soi anh
   phong to, agent khong bao: not mo duoi quay LEN, not that duoi quay XUONG
   (cung mot not o dong giua). Chi la hinh thuc, nhung mat nhat quan.
3. **Dau hoa cua not mo co the thua.** `noteAccidental` khong biet o nhip da
   hien dau cung loai o truoc chua. Sua dung phai doc `registeredAccidentals`
   **khong ghi** -> dung `common/`, dang bi cam.
4. **Dong ke phu chua chay lan nao tren may.** Bai thu la day 3, bac roi vao
   1..5 nen nhanh `paintLedgerLines` khong duoc kich hoat. Phai thu day 6 ngan
   thap hoac day 1 ngan cao.
5. Chua thu: bai co san not, hoa bieu co thang/giang, bass/ukulele, tat hien
   thi khuong nhac trong Tuy chon.
6. **Nghi van duong T11** (`TGHitTester.findScorePosition` + `paintScoreGhost`
   lech nua bac/nua khoang dong). Duong do hien chua ai goi. Ghi so, chua sua.
7. Cu chi chua co phan hoi **am thanh** khi doi ngan - y tuong, khong phai loi.

**Dinh chinh no so 2 cua T86b (chu du an 06/12):** *"chuyen huong duoi not la app
tu xoay theo vi tri khuon nhac de toi uu khong anh huong nhac ly."* Dung - do la
quy uoc khac nhac: not cao thi duoi quay xuong, not thap thi quay len. **Khong
phai loi, ha xuong muc "co the bo qua".** Chi con mot ghi chu nho: o **dong
giua** (cho ca hai huong deu hop le) not mo chon LEN con not that chon XUONG,
nen vua nha tay thay duoi lat mot cai. Thuan tham my, sua khi nao tien tay.

### T87a XONG 06/12/2026 - commit `cc60170`, da day

Phoi canh la **phep bop 4 diem** (`Matrix.setPolyToPoly`) ap len anh dem; lop do
toa do tinh theo toa do **chua bop**. `TGDepthRenderer` nay **nho nghich dao**
cua ma tran vua dan va mo mot cong duy nhat `mapTouchToScore()`.
`canPointAtScore()` rut gon con `mode != PLAY`.

**Sai so con lai: <= 1 diem anh** o ca trai / giua / sat mep phai (1 diem anh la
san do, vi `input tap` chi nhan so nguyen). Neu KHONG nghich dao thi lech
**215px** o trai, **246px** o giua, **74px** o mep phai. May chu du an dang de
phoi canh **manh nhat** (`rightScale ~ 0.644`, = `MIN_RIGHT_SCALE`).

**Mot bay that da ne duoc:** phai **bo** lenh chan som `rightScale >= 0.999f`
trong `TGSongView.paintPerspective`. Chan som thi cu cham **dau tien** ngay sau
khi nguoi dung TAT phoi canh van bi doi toa do theo ma tran cu - loi im lang.
Ai dua lenh chan do lai la bay quay lai ngay. Javadoc da ghi canh bao tai cho.

**Tien de cua toi bi bac:** toi canh bao "nghi van lech nua bac se gay hai khi
mo cua cham". **Sai** - duong con tro o Xem di qua `TGSongViewAxisSelector`,
chi dung `measure.getPosX()`/`beat.getPosX()`, **khong goi** `TGHitTester`.
Ba cho goi `TGHitTester` deu bi `canEdit()` chan -> chi song o Soan, noi phoi
canh von tat. Duong T11 va nghi van nua bac **van ngu yen**.

**Toi tu kiem lai (ban dung tu cay nay, khong dung ban agent cai):** Xem +
phoi canh bat, cham phach 1/5/8 -> con tro nhay dung ca ba; Soan T86 van chay,
hoan tac diff = None; Phat cham van tro, diff = None. 13 tep `.cg` nguyen.

#### No moi

1. **"Them o nhip" KHONG hoan tac duoc qua phien app.** Them o nhip, app khoi
   dong lai, bam "Huy buoc" 8 lan khong go duoc - phai dung "Bo o nhip". Ngan
   xep hoan tac khong song qua lan khoi dong, **nhung ban nhap tu luu thi CO**.
   Tuc la: nguoi dung sua bai -> app chet -> mo lai -> **bai da doi ma khong
   hoan tac duoc**. Dang lo, khong thuoc T87a.
2. **T69 (cham-mot-phat ra not) khong chay bang `input tap`** - ca ban cu lan
   ban moi, giong nhau tung diem anh, nen **khong phai loi moi**. Co the do
   `input tap` qua ngan so voi tay nguoi that. **Chu du an cham thu bang tay
   mot cai de phan dinh.**
3. **Chum hai ngon that chua thu duoc** (may khong root, `sendevent` bi tu
   choi). Da thay bang doi muc phong qua chinh `TGSetLayoutScaleAction`.
   Chu du an nen tu chum tay thu mot cai.

## T90 - BO HAN LAM MO NEN SAU HOP THOAI (chu du an 06/12: *"bo lam mo nhe"*)

Chu du an mo mot hop thoai trong luc agent chay va thay **van con lam mo nen**,
trong khi ho da chot bo tu T60. Toi tra ma, ra **hai chuyen khac nhau**:

**A. Nam hop CO Y giu lam mo** - `TGGlassWindow.applyBlocking()`: go thiet bi,
dang xuat, **don o nhip**, **bo o nhip**, hop goi thue bao. Agent vua mo "Bo o
nhip" de don ban thu, **rat co the day la cai chu du an thay**. T60 giu lai
chung co chu y (viec kho dao nguoc / dinh tien).
**Chu du an 06/12 noi "bo lam mo nhe" SAU KHI nghe giai thich ca hai truong
hop** -> hieu la bo het, ke ca nam hop nay. Neu agent thay cach hieu nay sai
thi DUNG va hoi, dung tu quyet.

**B. RO RI THAT - ba hop khong di qua cong nao.** Chan lam mo co hai cong:
bo chu de (`TGDialog.Alert` dat `android:backgroundDimEnabled=false`) va
`TGDialogUIUtils.applyStandardSize -> TGGlassWindow.applyPlain()`.
Ba hop nay khong qua cong nao: `TGConfirmDialog` (thoat app, xin quyen, nhieu
trinh don), `TGChooserDialog`, `TGBrowserSettingsMountPointDialog`.

**Goc re - BAY TEN THUOC TINH, dung loai bay da can du an nay truoc day:**
`AppBaseTheme` (styles.xml:17) khai bao **`android:alertDialogTheme`** - ban cua
**he thong**. Ba hop do dung `androidx.appcompat.app.AlertDialog.Builder`, ma
AppCompat chi doc **`alertDialogTheme`** (KHONG co tien to `android:`). Hai ten
khac dung tam ky tu, Android **khong bao loi**, no lang le roi ve chu de mac
dinh cua thu vien - noi lam mo dang BAT.

**Kiem the nao:** mo tung hop thoai tren may that, nen phia sau **ro nguyen**,
khong toi di. Phai mo du: hop xac nhan thoat app, hop chon, bo o nhip, don o
nhip, dang xuat. Chup anh tung cai.

**KHONG thuoc viec nay:** khong doi noi dung hop thoai nao, khong doi co chu
(T82 la viec rieng), khong dong `common/`.

### T90 XONG 06/12/2026 - commit `c3d9457`, da day

**Khong phai 3 hop ro ri - la 9.** Agent ra them 6 cho nua dung AppCompat
khong truyen theme, khong qua `applyStandardSize`: `TGOpenDocumentAction:35`,
`TGSaveDocumentAction:38`, `TGSaveDocumentAsAction:36`,
`TGPickStrokeDialogController:56`, `TGMainDrawer:391`, `LoginActivity.kt:77`.

**Bay ten da xac minh tan goc:** agent mo `material-1.12.0.aar` ra doi chieu -
`Base.V14.Theme.Material3.Light` dat `alertDialogTheme =
ThemeOverlay.Material3.Dialog.Alert`, va `Base.ThemeOverlay.Material3.Dialog`
dat `android:backgroundDimAmount` -> phu toi BAT.

**Agent lam KHAC cach toi nghieng ve, va dung hon toi.** Toi de xuat tro
`alertDialogTheme` vao `MyCustomAlertDialogTheme`. Lam vay se doi luon bo goc,
co nut, mau nhan, be rong toi thieu cua ca 9 hop - tuc **doi bo cuc**, dung thu
brief cam (do la T82). Agent tao lop moi `TGDialog.AppCompatAlert` ke thua dung
cai Material van tra ve, **chi ghi de mot thuoc tinh**.

**Xoa 291 dong mach chet** trong `TGGlassWindow` (332 -> 69 dong).

**Toi tu kiem (ban dung tu cay nay):** hop **Quat day** (`TGPickStrokeDialog`,
di qua CONG MOI - day la bang chung agent con thieu) nen **lech 0** o ca 9 diem
do; hop **Xoa o nhip** (vua go applyBlocking) lech 0; hop **Them o nhip** lech 0.

## T91 - NHAN VA LENH LECH NHAU TRONG BANG CONG CU (NGUY HIEM, uu tien cao)

Toi tu phat hien khi don bai nhap sau T90, **tai hien chac chan**:

| Bam vao o co nhan | Hop thoai mo ra |
|---|---|
| "Them o nhip" (x=1656) | **Them o nhip** - DUNG |
| "Lam sach" (x=1768) | **Xoa o nhip** - SAI |
| "Xoa o nhip" (x=1880) | **Bo o nhip** - SAI |

Hang "O nhip va ban nhac": **o dau tien dung, tu o thu hai tro di lech mot o**.
Agent T90 cung gap doc lap (ho ghi la "lech diem cham ~1 o", nhung o dau tien
dung nen **khong phai lech diem cham** - nhieu kha nang la **sai noi day**).

**Vi sao nguy hiem:** nguoi dung bam "Lam sach" (chi muon xoa not trong o nhip)
lai duoc hop **xoa o nhip**, chi con mot cu bam OK la mat o nhip that.

**Nghi dau tien, phai kiem:** `TGToolsPaneView.orderByIcon()` (T81) sap xep lai
**thu tu hien thi** cac o; neu cho gan lenh van dung **chi so goc** thi lech
dung kieu nay. Nhung o dau tien lai dung, nen co the con thu khac - **dung tin
suy doan nay, kiem bang ma**.

**KHONG thuoc viec nay:** khong doi nhan, khong doi thu tu o, khong dong T82.

## No moi tu T87a/T90 - BAI NHAP CUA CHU DU AN DANG CO 2 NOT LA

Bai nhap "Chua co ten." hien co **not ngan 9 va ngan 20** o o nhip 1, do agent
thu nghiem de lai. **Toi KHONG don duoc va da dung lai co y:**
- Bam Hoan tac 4 lan: **khong an gi** - ngan xep hoan tac khong song qua lan
  khoi dong app, nhung ban nhap **tu luu thi co** (dung mon no da ghi o T87a).
- Hai o canh "Lam sach" trong bang Cong cu deu la lenh **xoa o nhip** (T91),
  bam nham mot cai la mat o nhip duy nhat cua bai. Khong dang lieu voi bai cua
  chu du an.

Day la **bai nhap khong ten, chua luu, khong phai tep `.cg`** - 13 tep `.cg`
van nguyen ven, da dem lai. Chu du an tu xoa hai not do bang tay la nhanh nhat.

## No moi - hop Quat day CHUA DICH

Tieu de hien **"Up/Downstroke (brush)"** va nhan **"Direction:"** - tieng Anh.
Uu tien ngon ngu cua du an la Viet > Anh > Trung. Them vao viec dich chung.

## T91 — XONG 06/12, nhưng KHÔNG phải lỗi tôi tưởng

**Tiền đề brief của tôi SAI.** Tôi nghĩ nhãn ô nối sai lệnh (mis-wiring) và xếp mức
"nguy hiểm, cách một cú bấm OK là mất ô nhịp". Agent bác, tôi tự kiểm lại và Agent đúng:

- **Không có ô nào nối sai.** 60/60 ô gọi đúng lệnh của nhãn mình. `buildRow` duyệt thẳng
  đối tượng `GridMenuItem`, nhãn và lệnh lấy từ cùng một đối tượng → lệch là bất khả thi.
  Giả thuyết `orderByIcon` (T81) của tôi: vô can.
- **Không có lỗi mất dữ liệu.** Ô "Làm sạch" chạy `TGCleanMeasureListAction` (xoá nốt
  trong ô nhịp) — đúng nhãn. Không có đường nào dẫn tới xoá ô nhịp.
- **Giả thuyết "lệch điểm chạm" của Agent T90 cũng sai**, bác bằng phép thử màn hình dọc:
  toạ độ đổi hẳn mà hành vi y hệt.

**Gốc thật: dịch sai một chuỗi.** `measure_clean_dlg_title` = "Clean Measure" bị dịch
thành **"Xoá ô nhịp"** — nghĩa *xoá*, và trùng từng chữ với nhãn ô bên cạnh
(`ctxgrid_measure_remove`). Đọc dọc xuống thành ra giống trượt một ô. Ô đầu tiên trông
đúng chỉ vì nhãn và tiêu đề của nó tình cờ dùng chung một cụm từ.

**Đã sửa (10 chuỗi, chỉ `values-b+vi/strings.xml`):**

| Khoá | Trước | Sau |
|---|---|---|
| measure_clean_dlg_title | Xoá ô nhịp | **Làm sạch ô nhịp** |
| measure_remove_dlg_title | Bỏ ô nhịp | **Xoá ô nhịp** (khớp nhãn ô) |
| stroke_dlg_title | *(bị comment)* | Quạt dây lên/xuống |
| stroke_dlg_direction_label/up/down | *(bị comment)* | Hướng: / Quạt lên / Quạt xuống |
| pickstroke_dlg_title | *(bị comment)* | Hướng móc dây lên/xuống |
| pickstroke_dlg_direction_label/up/down | *(bị comment)* | Hướng: / Móc lên / Móc xuống |

**Tôi tự kiểm trên máy thật** (bản debug mới dựng, landscape 2304x1440, 1:1):
Thêm ô nhịp→"Thêm ô nhịp" · Làm sạch→"Làm sạch ô nhịp" · Xoá ô nhịp→"Xoá ô nhịp" ·
Quạt dây→"Quạt dây lên/xuống" + "Hướng:". Mọi hộp **huỷ bằng Back, không bấm OK lần nào**
(máy đang mở bài thật "HOA N. KHÔNG MÀU" 35 ô nhịp, không phải bài nháp như brief tưởng).
13 tệp `.cg` nguyên vẹn, máy trả về nguyên trạng.

### Nợ mới từ T91

1. **T92 — 105 chuỗi tiếng Việt còn bị comment** trong `values-b+vi/strings.xml`
   (718 chuỗi vi / 732 chuỗi en). Mỗi chuỗi là một chỗ hiện tiếng Anh. Trái luật
   ngôn ngữ Việt > Anh > Trung.
2. **Tiêu đề chết cứng trong layout**: `view_division_type_dialog.xml` ghi thẳng
   `android:text="Chọn liên âm (Tuplet)"` thay vì `@string/...` → không dịch được sang
   ngôn ngữ nào, và từ dùng khác nhãn ô ("Chùm ba").
3. **Lệch từ vựng nhãn↔tiêu đề** (vô hại, chỉ thiếu nhất quán): Thông tin→"Thuộc tính",
   Hoá biểu→"Đổi ký hiệu khoá", Lặp thay thế→"Lặp khác đi", Văn bản→"Chèn văn bản".
4. **Mã chết**: `TGMeasureCleanDialog.java` / `TGMeasureRemoveDialog.java` (`TGModalFragment`)
   không còn được dùng — luồng thật đi qua `...DialogController`. Dễ đánh lừa người đọc sau.
5. **Unicode lẫn kiểu** → xem BẪY 59. Manh mối cho nợ X2.

## T89 — XONG 06/12, mot bang cu chi duy nhat cho moi che do

Chu du an phan bien: *"neu che do khac nhau thi cac cu chi cung tra lai chu?
chu tao ra cac mode de lam gi?"* Day la cau tra loi.

**Tien de brief cua toi sai: toi dem 4 cong chan, thuc te co 8.** Chinh viec
toi dem thieu mot nua la trieu chung cua can benh T89 chua. Bon noi toi bo sot:
`TGMarqueeController.canSelect` (goi o 10 diem), `TGTapNoteController.tap`,
`TGSongViewScaleGestureDetector`, `TGSongViewGestureDetector.onScroll/panByFocus`.
Va `TGNoteDragController` goi `canEdit()` o **hai** cho khac nhau (keo tu vong
chon not, va nhan giu T86) chu khong phai mot.

**Bang moi:** `mode/TGGesture.java` (8 cu chi = 8 hang) + `mode/TGGestureTable.java`.

```
                           Xem    Soan   Phat
 cham dat con tro           CO     CO    khong
 cham mot phat ra not      khong   CO    khong
 nhan giu -> keo ngan      khong   CO    khong
 keo tu vong chon not      khong   CO    khong
 quet chon / keo vung chon khong   CO    khong
 cuon mot ngon              CO     CO    khong
 cuon hai ngon              CO     CO    khong
 phong hai ngon             CO     CO    khong
```

`canPointAtScore()` bien mat (thanh hang TAP_MOVE_CARET). `canEdit()` giu lai
nhung chi cho lenh menu / nut bam, khong cho cu chi.

**Quyet dinh ve `MidiPlayer.isRunning()`: giu lam TRUC RIENG, hoi SAU bang.**
Nhac co the chay hoac khong trong cung mot che do → hai truc khac nhau, ep vao
mot bang la doi hanh vi that.

**Cho san cho T87b:** mo khoa o Phat = hang PLAY muon hang VIEW, sua dung mot cho.
`TGSongView.onTouchEvent` nay hoi `allowsAnyGesture()` nen cong chan som tu nhuong
duong, khong con cho thu hai phai nho sua.

### Toi tu kiem

- Thu tu enum `TGAppMode` = VIEW, EDIT, PLAY, **khop dung thu tu cot cua bang**.
  Day la rui ro lon nhat: khoi `static` chi bat thieu cot, khong bat sai thu tu.
- Tung cho noi hoi dung cu chi cua minh (doc tung dong diff), moi cong cu deu
  cho ra gia tri y het cong cu.
- Dung bang debug, cai len may, che do Phat van khoa cham, dong "Da khoa cham
  vao ban nhac" van sang. 13 tep `.cg` nguyen ven.
- Agent chay A/B 26 buoc: **25/26 anh diff = 0 diem anh**. Anh lech duy nhat la
  dong chu khoa dang nhap nhay; da do nhieu cua chinh ban moi 3 lan (434/2002/2198
  px, cung bbox) → lech pha hoat anh, khong phai doi hanh vi.

### No moi

1. **Cuon/phong hai ngon chua thu duoc tren may** — may khong root, `sendevent`
   bi tu choi. Chi bao dam bang doc ma.
2. **Cuon mot ngon chua chung minh duoc la con song** — tai lieu thu chi co mot
   o nhip trong, khong co gi de cuon. Can mo mot bai nhieu o nhip.
3. `TGSongViewScaleGestureDetector.isInProgress()` **la ma chet** tu T37. Chua xoa.
4. Bang moi chua co test tu dong. Khoi `static` khong bat duoc ai ghi sai mot o.

## T93 — LƯU KHÔNG GÕ ĐUÔI thì app KHÔNG MỞ LẠI ĐƯỢC (chủ dự án phát hiện 06/12)

> *"người dùng soạn tên cần lưu mà không .cg thì sẽ thành tệp không đuôi. vậy tệp
> không đuôi là lỗi? bắt người dùng phải gõ đầy đủ đuôi sao? vô lý"*

**Chủ dự án đúng. Đây là lỗi mất việc, không phải lỗi thẩm mỹ.** Chính họ đã vấp
phải: tệp `/sdcard/ChickenGuitar-Test/HOA NỞ KHÔNG MÀU` (không đuôi, 4976 byte,
nội dung giống hệt bản `.cg`) sinh ra đúng theo đường này.

### Chuỗi gây lỗi (đã truy trên mã, không phải suy đoán)

1. `TGSafProvider.MIME_TYPE = "*/*"` (dòng 23), dùng cho `ACTION_CREATE_DOCUMENT`
   ở `saveDocumentAs(TGFileFormat)` (dòng 53). Android chỉ tự thêm đuôi khi suy
   được đuôi từ kiểu MIME; `*/*` thì **không suy được gì**.
2. App có điền sẵn `EXTRA_TITLE = "Untitled.cg"` (`createDefaultFileName`), nhưng
   người dùng gõ đè tên mình lên là mất đuôi.
3. Lúc MỞ: `TGUriReadAction:43` lấy định dạng bằng
   `TGFileFormatUtils.getFileFormatCode(uri.getLastPathSegment())`, mà hàm đó
   (`TGFileFormatUtils:42`) chỉ **cắt đuôi tên tệp**; không đuôi → trả `null`.
4. → App không biết đọc tệp bằng bộ đọc nào. **Người dùng lưu xong không mở lại
   được bài của chính mình.** Và lúc lưu không có một lời cảnh báo nào.

### Phải làm

**(A) Chặn sinh thêm tệp hỏng — việc chính.** Sau khi hộp lưu của Android trả về
Uri, đọc tên hiển thị thật; nếu thiếu đuôi của định dạng đang lưu thì **tự đổi tên**
(`DocumentsContract.renameDocument`) rồi mới ghi. Không bắt người dùng gõ gì thêm.
Nhà cung cấp nào không cho đổi tên thì vẫn ghi, nhưng **phải báo rõ** chứ không im.

**(B) Cứu các tệp đã lỡ sinh ra.** Lúc mở, nếu tên tệp không có đuôi thì **đừng bỏ
cuộc im lặng**: nhận dạng bằng nội dung. `.cg` là tệp ZIP chứa `content.xml` +
`version.txt` — dấu hiệu đủ chắc. Đã kiểm tận tay trên tệp thật của chủ dự án.

### KHÔNG thuộc việc này

- Không đổi `MIME_TYPE` thành kiểu cụ thể rồi coi là xong — `.cg` không phải kiểu
  MIME Android biết, nên nó **sẽ không tự thêm đuôi**. Đừng sửa theo hướng đó rồi
  báo xong mà chưa thử trên máy thật.
- Không đụng `SaveLimitManager`, không đụng định dạng tệp.
- Không đoán định dạng cho tệp có đuôi lạ — chỉ xử lý trường hợp **không có đuôi**.

### Kiểm thế nào

Trên máy thật: Lưu thành → xoá sạch tên gợi ý → gõ `thu khong duoi` → Lưu.
Tệp sinh ra **phải** là `thu khong duoi.cg`. Rồi đóng bài, mở lại tệp đó, phải ra
đúng bài. Thử thêm với tệp không đuôi đã có sẵn trên máy.

### T93 — XONG 06/12, nhưng phần (B) của brief tôi là THỪA

**Tiền đề số 4 trong brief của tôi SAI** ("app không mở lại được tệp vừa lưu").
Agent bác, tôi tự kiểm lại và Agent đúng: app **đã** nhận dạng `.cg` bằng
**nội dung** từ trước, không phụ thuộc đuôi tên.

- `common/.../io/base/TGSongReaderHelper.java:20-22` — `handle.getFormat()` null
  thì gọi `detectFileFormat()`, chạy **các bộ dò nội dung TRƯỚC** đuôi tên.
- `common/.../io/tg/TGFileFormatDetectorImpl.java` — giải nén `version.txt` trong
  ZIP, đọc `ChickenGuitar_file_format 2.x.x` → trả `TG_FORMAT`.

Nên **không sửa gì cho (B)**, và **không đụng `common/`**. Thêm bộ dò nữa là mã chết.

**Thiệt hại thật của lỗi** không phải "ChickenGuitar không mở được", mà là:
tệp vô danh với mọi app khác và với chính bộ lọc intent của app (manifest khớp
theo đuôi `.cg`/`.tg`); và **với định dạng xuất không phải `.cg`/`.tg` thì mất
hẳn** — chỉ `.cg`/`.tg` có bộ dò nội dung, `.gp5`/`.gp4`/`.gp3` thì không.

**Đã sửa (A): tự thêm đuôi, phía Android, không đụng `common/`.**
Mới `storage/saf/TGSafDocumentName.java`; sửa `TGSafSaveHandler` (đổi tên TRƯỚC
khi ghi), `TGSafActionHandler.callMessageDialog` (hộp thoại sẵn có, không Toast),
2 chuỗi mới ở cả `values/` và `values-b+vi/`.

Đặt ở `TGSafSaveHandler` vì nó nằm **dưới** chỗ rẽ nhánh của
`saveDocumentAs()` — **cả hai lối vào** (có hộp chọn, và `options.size()==1` gọi
thẳng) đều đi qua một chỗ sửa duy nhất.

**Chỗ đáng nói, do chủ dự án chỉ ra:** app hỏi người dùng muốn lưu định dạng nào
rồi **vứt câu trả lời đó đi** lúc đặt tên tệp. Nó không thiếu thông tin — nó có
mà không dùng. Bản sửa chỉ là dùng lại.

### Tôi tự kiểm trên máy (bản tôi tự dựng, không dùng APK của Agent)

| Phép thử | Kết quả |
|---|---|
| Lưu dạng → ChickenGuitar 2.0 → gõ `mgr-thu-khong-duoi` | ra **`mgr-thu-khong-duoi.cg`** |
| Đối chứng: gõ sẵn `mgr-co-duoi.cg` | ra **`mgr-co-duoi.cg`**, KHÔNG `.cg.cg` |
| Tệp sinh ra có hợp lệ không | ZIP đúng cấu trúc: `version.txt` + `content.xml` |
| Trường tên gợi ý | đúng là `Vô đề.cg` như chủ dự án mô tả |

Hai tệp thử của tôi đã xoá. 13 tệp `.cg` ở Download nguyên vẹn, máy trả nguyên trạng.

### Nợ mới từ T93

1. **`error.unsupported-format` hiện nguyên khoá kỹ thuật cho người dùng** khi mở
   tệp app không đọc được. Không dịch, không giải thích. Lỗi nhìn thấy được.
2. **Tiêu đề hộp chọn định dạng còn tiếng Anh**: "Select a File Format"
   (`storage_saf_file_format_chooser_title`). Gộp vào T92.
3. **Định dạng không phải `.cg`/`.tg` không có bộ dò nội dung** — tệp gp5 đã lỡ
   lưu thiếu đuôi thì không cứu được. Bản sửa chỉ chặn sinh thêm.
4. **Bộ lọc intent trong manifest khớp theo đuôi tệp** — tệp không đuôi thì trình
   quản lý tệp không mời ChickenGuitar mở.
5. **Chưa thử được**: nhánh `options.size()==1` (bản này có 9 định dạng ghi nên
   không chạm tới được); nhà cung cấp không cho đổi tên (Drive) nên đường cảnh
   báo chưa chạy lần nào; lưu đè lên tệp cùng tên.
6. Bản sửa chưa có test tự động.

## T87b — XONG 06/12, nút mở khoá ở chế độ Phát

> *"khi người dùng bấm mở khoá để điều khiển thì: có thể zoom, có thể vuốt 1 ngón
> để tìm đến measure cần xem hoặc cần bắt đầu (A) và chọn A."*

**T89 trả công ngay tại đây.** Mở khoá **không thêm một ô nào** vào bảng cử chỉ —
nó chỉ đổi **hàng được tra cứu** từ PLAY sang VIEW. Nhờ vậy câu "mở khoá không
phải là cho sửa" **tự đúng về mặt cấu trúc**: hàng VIEW vốn đã KHÔNG cho cả bốn
cử chỉ sửa, nên mượn nguyên hàng đó thì không thể lọt cử chỉ sửa nào vào Phát.
Chỗ sửa của việc mở khoá: **đúng một hàm** `TGGestureTable.allows(mode, gesture, playUnlocked)`.

### Đã làm (6 tệp)

- `mode/TGGestureTable.java` — bản có kể trạng thái mở khoá; `lookupMode()` đổi hàng.
- `mode/TGModeManager.java` — cờ `playUnlocked`, **xoá mỗi lần đổi chế độ**.
- `view/play/TGPlayDeckView.java` — hàng khoá bấm được, hai dạng ổ khoá, vết nhấn.
- `view/tablature/TGSongView.java` — tự cuộn theo nốt đang phát **nhường đường**
  khi mở khoá (chỉ tắt phần CUỘN; vùng sáng và nốt đỏ vẫn chạy).
- Hai tệp chuỗi.

### Tiền đề brief tôi sai / thiếu

- **Vùng chạm thiếu thật:** `lockRowHeight()` 20dp → vùng chạm chỉ **42dp**. Đã nới
  hàng lên 26dp cho đủ 48dp, **không phóng to hình vẽ hay chữ**.
- `allowsAnyGesture()` **không tự nhường đường**; vẫn phải truyền cờ xuống. Một
  chỗ sửa, nhưng không phải "không đụng gì" như tôi viết.
- Bài test **36 ô nhịp**, không phải 35.
- **(C) A/B không phải sửa gì** — `TGTransport.getFocusMeasureNumber()` khi không
  phát đã lấy thẳng `caret.getMeasure()` từ T31.

### Chủ dự án chốt chữ trên nút (06/12)

Chỉ "Khoá" / "Mở khoá", không câu dài. `app_mode_play_locked` **xoá hẳn**; thay
bằng `play_deck_lock_on` / `play_deck_lock_off`. Câu dài giữ ở `app_mode_play_hint`,
đã sửa cho đúng sự thật mới. Cả hai tệp chuỗi, giá trị tiếng Việt dạng NFC (BẪY 59).

### Tôi tự kiểm trên máy (bản tôi tự dựng, bài test 36 ô)

| Phép thử | Kết quả |
|---|---|
| Bấm hàng khoá | ổ khoá xám-đóng → **xanh-bật quai**, chữ "Khoá" → "Mở khoá" |
| **Mở khoá: nhấn giữ 1,3s rồi kéo** | **0 điểm ảnh đổi** — KHÔNG ra nốt |
| Đối chứng: vuốt một ngón khi mở khoá | **116.363 điểm ảnh** — cuộn thật, sự kiện CÓ tới view |
| Mở khoá: chạm ô nhịp | con trỏ nhảy, bảng ghi "Bắt đầu từ ô 4" |
| Mở khoá: bấm A | **"Lặp ô 4–36"** — đúng ô con trỏ |
| Khoá lại: vuốt | **0 điểm ảnh** — trở về y hệt |
| Rời Phát → Xem → về Phát | **khoá trở lại**, không nhớ trạng thái |

Mốc lặp A đã trả về "Cả bài · 36 ô". 13 tệp `.cg` nguyên vẹn, thư mục test nguyên
si, máy trả nguyên trạng, không lưu bài.

### CẦN CHỦ DỰ ÁN XÁC NHẬN BẰNG TAY

**Phóng hai ngón** — không mô phỏng được bằng adb (máy không root, `sendevent` bị
từ chối). Bảo đảm bằng đọc mã.

### Nợ mới

1. ~~Phóng to không chạy khi đang phát~~ → **ĐÓNG 06/12: chủ dự án chốt GIỮ NGUYÊN.**
   *"không chạy được khi đang phát, hiện tại tôi thấy đang đúng rồi."*
   Đừng ai đem ra bàn lại. Chi tiết kỹ thuật giữ lại dưới đây để biết vì sao.

   **Phóng to KHÔNG chạy trong lúc nhạc đang phát, kể cả đã mở khoá.**
   `isScaleActionAvailable()` = `!editorLocked && !MidiPlayer.isRunning()` — đó là
   **trục thứ hai** mà T89 cố ý tách khỏi bảng, nên không tự sửa. Hệ quả: mở khoá
   mà **đã dừng nhạc** thì phóng được; **đang phát** thì không. Câu của chủ dự án
   không nói rõ trường hợp nào. **Cần chủ dự án quyết.**
2. Vùng chạm 48dp đúng ở máy này; màn 360dp bảng thu nhỏ còn ~44dp (cùng mức
   nhượng bộ T31b đã chấp nhận).


## T87b — CHỦ DỰ ÁN ĐÃ XÁC NHẬN TRÊN MÁY (06/12)

*"tôi đã kiểm tra hoạt động OK"* — gồm cả **phóng hai ngón**, thứ duy nhất tôi
không tự thử được (máy không root). Nợ “chưa kiểm được” của T87b **đóng**.


## T97 — NGHI VẤN "MẤT CHỮ VIỆT HAI DẤU KHI NHẬP .gp5": ĐÃ ĐO, KHÔNG PHẢI LỖI CỦA APP (06/12)

Chủ dự án báo hôm 28/11: mở `Anh còn nợ em.gp5` thì tên bài ra **"ANH CÒN N EM"**
(mất Ợ), tác giả **"Anh Bng"** (mất ằ), còn chữ một dấu (Ò) bình thường. Món này
nằm trong sổ nợ mức Cao suốt tám ngày với trạng thái "chưa dựng lại được".

### Cách đo

Tệp `.gp5` gốc của chủ dự án **không còn trên máy**, nên tôi dựng lại điều kiện:

1. Dịch hai module `ChickenGuitar-lib` + `ChickenGuitar-gtp` bằng `javac` trên PC
   (phải thêm `gm-utils`, `midi`, `compat`, hai jar `commons-compress 1.26.0` và
   `commons-io 2.16.1`, và một lớp giả cho `TGTransportProperties`).
2. Đọc tệp thử `hoa nở không màu.cg` → ghi ra `.gp5` bằng **chính** `GP5OutputStream`.
3. Lấy tệp đó, **đổi riêng trường tên bài sang bảng mã một byte** (cp1252), tính lại
   hai trường độ dài — tức là dựng ra đúng một "tệp Guitar Pro cũ".
4. Mở tệp đó trên **máy thật**, chụp ảnh thanh tiêu đề.

### Kết quả

| Đo gì | Kết quả |
|---|---|
| Byte thứ 10 của trường tên bài trong tệp cũ | **63** = dấu `?` |
| Vòng tròn `.cg → .gp5 → đọc lại` (UTF-8) | Nguyên vẹn, kể cả Ở (U+1EDE) |
| Mở tệp bảng mã cũ trên máy thật | **"HOA N? KHÔNG MÀU"** — Ô và À đúng, chỉ mất chữ hai dấu |
| Bảng mã thật mà nhánh "tệp cũ" đang dùng | **ISO-8859-15** (đo bằng nhật ký tạm trong máy) |

**Hai kết luận tách bạch:**

1. **Chữ hai dấu mất ngay tại tệp gốc.** Bảng mã một byte không chứa Ợ, nên chính
   Guitar Pro đã ghi `?` vào tệp. Byte đó là `63`, không phải byte hỏng — không có
   cách nào đoán lại. **Không phải lỗi của app, và không sửa được.**
2. **Nhánh đọc tệp cũ đang chạy đúng.** Chữ một dấu còn nguyên, như chủ dự án đã
   nhận xét. Phần ghi (T74) cũng đúng: tệp do app ghi ra là UTF-8, không mất gì.

### Tôi đã đi sai một nhánh, ghi lại để không lặp

Đọc mã xong tôi **kết luận có lỗi sống**: `GTPSettings.DEFAULT_CHARSET = "UTF-8"` và
`GTPSettingsManager` lấy `System.getProperty("file.encoding")` (trên Android là UTF-8),
nên nhánh "tệp cũ" có vẻ giải mã UTF-8 **lần thứ hai** và biến mọi byte lạ thành `U+FFFD`.
Tôi dựng được phép thử trên PC cho ra đúng triệu chứng đó, đã sửa mã và đã tự khen là
"chứng minh bằng hoàn nguyên".

**Máy thật bác bỏ.** Bản *chưa sửa* vẫn hiện "KHÔNG MÀU" đúng dấu. Lý do: tệp cấu hình
đi kèm app, `common/ChickenGuitar-gtp/share/chickenguitar-gtp.cfg`, ghi sẵn
`charset=ISO-8859-15` và **đè lên** giá trị mặc định trong mã Java. Phép thử trên PC
của tôi ra lỗi chỉ vì tôi **tự ép** `-Dfile.encoding=UTF-8` — tôi đã tạo ra điều kiện
hỏng rồi tưởng mình tìm ra nó.

Toàn bộ bản sửa đã **gỡ bỏ** (`git checkout`), không commit dòng nào.

### Nợ mới phát hiện trong lúc đo

| Món | Chỗ | Vì sao đáng ghi |
|---|---|---|
| `MidiPlayer` nằm trong module dùng chung lại `import app.chickenguitar.android.transport.TGTransportProperties` | `common/ChickenGuitar-lib/.../player/base/MidiPlayer.java:9` | Thư viện gọi ngược lên tầng Android. Vì nó mà không dịch nổi module dùng chung nếu không có lớp giả |
| Nhánh "tệp cũ" dùng **ISO-8859-15**, nhưng Guitar Pro trên Windows ghi **cp1252** | `share/chickenguitar-gtp.cfg` | Hai bảng mã khác nhau ở dải 0x80–0x9F. Tệp cũ có dấu nháy cong `’` (0x92) sẽ ra ký tự điều khiển. **Chưa có ca hỏng thật** — chỉ là ứng viên, không sửa khi chưa có bằng chứng |
| Trang Cài đặt không có đường vào → không ai đổi được `KEY_CHARSET` | đã có trong sổ nợ mức Vừa | Nay biết thêm: giá trị thật đến từ tệp `.cfg` đóng gói, không phải từ `file.encoding` |


## T95 — XONG 07/12: gỡ chuỗi viết cứng, bản tiếng Anh thôi hiện tiếng Việt

Ba commit: `41699d2` (layout) · `934c9cf` (Java + từ điển) · `e5533a7` (sửa lỗi khoảng trắng).

### Con số trong sổ đã sai

Sổ ghi "45 chuỗi". Đo lại: **65 chuỗi** trong **11 tệp** layout. Nhưng phần lớn
**không được dịch**, và đó mới là phần quan trọng của việc này:

| Nhóm | Số lượng | Xử lý |
|---|---|---|
| Tiếng Việt viết cứng | 8 | → `@string/`, thêm bản Anh |
| `contentDescription` tiếng Anh (thanh công cụ chính) | 5 | → `@string/`, thêm bản Việt. Sửa luôn lỗi chính tả `Metronom` |
| Chữ chờ tiếng Anh trong hộp thoại gói trả phí | 4 | → `@string/` dùng chung 2 khoá |
| Chữ mẫu `Email: user@example.com` | 1 | → `tools:text` (mã đã gán lại lúc chạy, không cần khoá dịch) |
| **Số, URL, tên phím tắt, tên thương hiệu** | 47 | **Cố ý không chạm** — dịch `Ctrl + S` hay `120` là sai |

### Phạm vi brief của tôi thiếu — Agent tìm ra

Khoanh ở layout là **chưa đủ**: nửa nặng hơn nằm trong Java, và nó hiện ra ở
**trạng thái bình thường**, không phải lúc chờ.

| Chỗ | Trước | Hậu quả |
|---|---|---|
| `SubscriptionDialogController.java` ×4 | ghép thẳng `" / month"`, `" / 3 months"`, `" / 6 months"` | Người Việt thấy **"/ month"** sau khi giá tải xong |
| `TGChordDialogController.java:195` | ghép thẳng `"Ngăn " + số` **và** đuôi `"vuốt thanh bên phải để đi dọc cần đàn"` | Bản tiếng Anh vẫn hiện tiếng Việt |

Cả hai nay dùng chuỗi **có tham số** (`%1$s`, `%1$d`), phần tiền và số do mã sinh
ra được truyền vào chứ không bị dịch.

### Từ điển thắng: "Nhịp" → "Số chỉ nhịp"

Agent đối chiếu `docs/TU-NGU.md` mục 2 và hỏi lại trước khi tự đổi. Từ điển ghi rõ
**"Số chỉ nhịp"** cho 4/4, 3/4, và dặn tránh chữ "nhịp" trần vì lẫn với nhịp độ và
ô nhịp. Đã đổi. Trên máy thật nhãn hiện đủ, **không bị cắt chữ**.

### Một lỗi chỉ sản phẩm đã dựng mới lộ ra

Agent báo đủ ba số đo và đều đạt — nhưng cả ba đều nhìn vào **tệp nguồn**. Tôi dựng
APK rồi đọc ngược tài nguyên bằng `aapt2 dump resources`, so byte‑đúng 14 chuỗi
tiếng Việt: **13/14**. Chuỗi còn lại:

```
nguồn:  Ngăn %1$d–%2$d   •   vuốt thanh bên phải...
APK:    Ngăn %1$d–%2$d • vuốt thanh bên phải...
```

Trình dựng tài nguyên Android **gộp khoảng trắng liên tiếp** trong giá trị chuỗi.
Bản cũ là chuỗi Java thật nên giữ nguyên ba dấu cách. Chữa bằng cách **bọc cả giá
trị trong dấu nháy kép**. Sau khi chữa: **14/14 khớp byte‑đúng**.

> **Luật rút ra:** chuỗi tiếng Việt chuyển từ Java sang `strings.xml` mà có **hai
> dấu cách liên tiếp** thì phải bọc nháy kép, nếu không hình thức bị đổi âm thầm.

### Đã kiểm trên máy thật (Galaxy Tab R52Y509V2CY, 07/12)

| Màn hình | Kết quả |
|---|---|
| Hộp **Máy gõ nhịp** | Nhãn **"Số chỉ nhịp"** hiện đủ phía trên ô `4/4`, không cắt chữ |
| Hộp **Hợp âm** | `Tên hợp âm` · `Thư viện thế bấm — chạm để chọn, giữ lâu để xoá` · `Ngăn 1–5  •  vuốt thanh bên phải để đi dọc cần đàn` · `Lưu vào thư viện` — đủ chữ, đúng khoảng cách quanh `•`, không tràn |
| APK | 14/14 chuỗi tiếng Việt khớp byte‑đúng (chuẩn hoá NFC) |

Máy trả nguyên trạng: 13 tệp `.cg`, thư mục thử 3 mục, bộ đếm lưu không đổi.

### Nợ mới — CHƯA MỞ, cần chủ dự án quyết phạm vi

**~20 chuỗi hiển thị viết cứng còn lại trong `src/`:**

| Tệp | Chuỗi |
|---|---|
| `TGChordDialogController.java` | `ÁP DỤNG` · `ĐÓNG` · `Thế bấm có sẵn, không xoá được` · `Xoá khỏi thư viện?` + nội dung + `Thôi`/`Xoá` · `Đã xoá ` · `Đặt tên cho thế bấm trước khi lưu` · `Chưa chọn thế bấm nào trên cần đàn` · `Đã lưu ... vào thư viện` |
| `TGAboutDialog.java` / `TGAboutDialogController.java` | `"Version " + version` (Anh) · `Vui lòng nhập nội dung góp ý` (đã có khoá `feedback_empty_message` cùng nghĩa!) · `Cảm ơn bạn đã góp ý!` · `"Lỗi: " + e.getMessage()` |
| `TGChordPlaybackOverlayPanel.java` | `Hợp âm` · `Kế:` |
| `TGActionProcessingView.java` | `Processing` (Anh) |
| `SubscriptionDialogController.java` | `Contact support` ×4 · `Not available` ×2 (Anh) |

Agent lưu ý danh sách này **có thể chưa đủ** — nó grep theo `setText`/`setTitle`/
`setMessage`/`Toast` nên bỏ sót cách ghép qua biến trung gian hoặc `String.format`.

**Hai món khác thấy trong lúc làm:**

| Món | Ghi chú |
|---|---|
| Cùng một thứ, app gọi **hai tên**: nút thanh công cụ `action_transport_metronome` = "Dậm nhịp", bảng nó mở ra `metronome_dialog_title` = "Máy gõ nhịp" | Từ điển dùng "máy gõ nhịp". Đổi là đổi nhãn chủ dự án nhìn hằng ngày → **để chủ dự án chọn**, không tự đổi |
| `play_deck_speed` = `%1$d%%  ♩=%2$d` có **hai dấu cách**, đang bị gộp thành một trong APK | Có sẵn từ trước T95, chỉ là hình thức. Chữa bằng nháy kép như trên |


## T95d — XONG 07/12: gỡ nốt chuỗi hiển thị viết cứng trong mã Java

Commit `08aad6e`. Chủ dự án bảo *"sửa luôn"* sau khi xem danh sách nợ của T95.

**17 khoá mới + 4 khoá dùng lại**, trong 6 tệp Java: hộp thoại hợp âm (nhãn nút và
toàn bộ thông báo xoá/lưu), màn Giới thiệu, bảng hợp âm khi phát, màn đang xử lý,
hộp gói trả phí.

| Nhóm | Trước | Sau |
|---|---|---|
| Nhãn nút hộp hợp âm | `ÁP DỤNG` `ĐÓNG` `XÓA` viết cứng | `@string`, bản Anh `APPLY` `CLOSE` `DELETE` |
| 8 thông báo/toast hợp âm | tiếng Việt viết cứng, ghép bằng `+` | chuỗi có tham số `%1$s` |
| `"Version " + version` ×2 | tiếng Anh viết cứng | dùng lại `about_version` → **"Phiên bản 1.0.…"** |
| 3 toast góp ý | viết cứng, **trùng nội dung** với khoá đã có | dùng lại `feedback_*` |
| `Hợp âm` · `Kế:` (bảng hợp âm khi phát) | tiếng Việt viết cứng | `@string`, bản Anh `Chord` · `Next:` |
| `Processing` | tiếng Anh viết cứng | → **"Đang xử lý"** |
| `Contact support` ×4 · `Not available` ×2 | tiếng Anh viết cứng | → "Liên hệ hỗ trợ" · "Không khả dụng" |

### Đóng luôn món nợ chính tả "Xóa"/"Xoá"

`values-b+vi/strings.xml` dùng **`Xoá`** ở cả 4 chỗ, không chỗ nào `Xóa`; nhưng mã
viết cứng là `XÓA`. Đây là chỗ **duy nhất** được phép đổi mặt chữ trong việc này,
và đã đổi thành `XOÁ` — đã nhìn trên máy.

### Agent đính chính brief của tôi (đúng)

Tôi định cho tạo khoá mới cho `Version`, `Cảm ơn bạn đã góp ý!` và `Lỗi: …`.
Agent tìm ra **đã có sẵn** `about_version`, `feedback_thank_you`, `feedback_error_prefix`
đúng y nghĩa ở cả hai ngôn ngữ, nên dùng lại. Nó mô tả chúng là "chưa ai dùng" —
**không chính xác**: `TGAboutDialog.java` đã dùng hai khoá `feedback_*` từ trước, còn
`TGAboutDialogController.java` viết cứng bản sao. Việc dùng lại vẫn **đúng**, và nay
hai tệp nhất quán.

Nó cũng **từ chối** dùng lại `chord_saved_to_library` / `chord_enter_name_to_save` vì
chữ khác với chữ đang hiện — đúng luật "không đổi cách trình bày".

### Đã kiểm (07/12)

| Phép đo | Kết quả |
|---|---|
| 20 chuỗi tiếng Việt trong APK, so byte‑đúng (NFC) | **20/20** |
| Hàng nút hộp hợp âm trên máy thật | `XOÁ` · `ĐÓNG` · `ÁP DỤNG` — đủ chữ, không cắt |
| Toast "Đặt tên cho thế bấm trước khi lưu" | hiện đúng, lấy từ tài nguyên |
| Màn Giới thiệu | **"Phiên bản 1.0.261207.0748"** (trước là "Version …") |

Máy trả nguyên trạng: 13 tệp `.cg`, thư mục thử 3 mục, bộ đếm lưu không đổi.

### Chưa kiểm được

- Bản **tiếng Anh** chưa xem trên máy (máy đang đặt `vi-VN`). Rủi ro còn lại:
  `DELETE` (6 chữ) dài hơn `XOÁ` (3 chữ) trong hàng nút hộp hợp âm — Agent nêu, tôi
  chưa dựng lại được vì **không có đường đổi ngôn ngữ trong app** (món nợ có sẵn).
- Hai nhãn `Liên hệ hỗ trợ` / `Không khả dụng` chỉ hiện khi RevenueCat không trả gói —
  chưa ép được tình huống đó.
- Màn "Đang xử lý" chưa bắt được lúc nó hiện.

### Nợ mới

| Món | Ghi chú |
|---|---|
| **Hai bản màn Giới thiệu song song**: `TGAboutDialog.java` và `TGAboutDialogController.java` cùng vẽ một màn, cùng gán số phiên bản và cùng xử lý góp ý | Một trong hai nhiều khả năng là mã chết. Phải tra ai gọi cái nào rồi **xoá bản thừa** — đúng luật "mã không có đường vào thì không giữ" |


## T98 — XONG 07/12: xoá bản màn Giới thiệu thừa

Commit `7847db1`. Chủ dự án bảo *"kiểm tra xoá bản thừa đi"*.

`TGAboutDialog.java` (115 dòng) là **mã chết**: không tệp `.java`/`.kt`/`.xml` nào
tham chiếu, `share/META-INF` không có, không phản chiếu. Bản đang chạy thật là
`TGAboutDialogController`, gọi từ `TGMainMenu.java`. Đã xoá hẳn, kèm một `import`
thừa trong `TGActivity.kt`. **−116 dòng.**

Không chuỗi tài nguyên nào thành chuỗi chết: mọi khoá tệp đó dùng đều còn chỗ dùng
khác (đã kiểm từng khoá).

**Đã kiểm trên máy thật:** dựng lại, cài, mở menu → Giới thiệu — màn hình vẫn mở
bình thường, hiện "Phiên bản 1.0.261207.0806".

Nợ kèm: `docs/audit/CODE-HEALTH.md` còn liệt kê tệp đã xoá, cần cập nhật.

## T99 — Viết lại nội dung màn Giới thiệu cho khớp app (XONG 07/12, đã xem trên máy)

Đo bằng cách đối chiếu 22 chuỗi `about_*` với `activity_tg.xml` và `docs/TU-NGU.md`.

### Mục "1. THANH CÔNG CỤ NHANH" mô tả một thanh công cụ không còn tồn tại

Thanh công cụ hôm nay có **6 nút** (`activity_tg.xml`): đổi bố cục · Xem · **Dải** ·
Trình phát · Máy gõ nhịp · Lưu nhanh.

Màn Giới thiệu liệt kê **11 mục**, trong đó có Chèn thông tin bài hát · Lời bài hát ·
Tắt tiếng · Sao chép & Dán · Xoá · Chèn văn bản — những thứ nay nằm trong **bảng công
cụ của chế độ Soạn**, không phải trên thanh công cụ.

### Không hề nhắc tới những thứ lớn nhất của đợt cải biên này

| Thứ có trong app | Màn Giới thiệu |
|---|---|
| Ba chế độ **Xem / Soạn / Phát** | không nhắc |
| Nút **Dải** | không nhắc |
| **Bảng công cụ** soạn nhạc | không nhắc |
| **Thư viện thế bấm** hợp âm | không nhắc |
| **Xuất PDF** | không nhắc |
| **Giới hạn 3 lần lưu/ngày** | không nhắc |
| Đĩa nhạc đập theo nhịp (T88) | không nhắc |

### Từ ngữ lệch từ điển

| Đang dùng | `docs/TU-NGU.md` |
|---|---|
| `Track` | **Dải** |
| `Tempo` | **Nhịp độ** |
| `Xóa` | **Xoá** |
| `View` | **Xem** |

### Chủ dự án đã quyết (07/12)

| Câu hỏi | Quyết |
|---|---|
| Ba liên kết ngoài còn đúng không | **Có cái hỏng, sẽ gửi lại sau.** Giữ nguyên cả ba URL, không chạm. Khi biết cái nào hỏng thì đổi một dòng |
| Nói thẳng giới hạn 3 lần lưu/ngày | **Để bàn sau, cùng việc thương mại.** Màn Giới thiệu không nhắc |
| Số điện thoại `0962.953.260` | **Bỏ hẳn, không thay bằng email.** Chủ dự án hỏi tôi tạo hộp thư hỗ trợ — tôi không tạo được tài khoản thay họ, và hộp thư ít dùng thì bị treo, lúc đó app ghi một địa chỉ chết còn tệ hơn. Mục Hỗ trợ kỹ thuật nay chỉ xuống ô Gửi phản hồi ngay bên dưới |

**Vì sao bỏ được liên hệ mà không mất đường nhận phản hồi:** ô Gửi phản hồi trong chính
màn này ghi thẳng vào Firestore (`collection "feedbacks"`, kèm `uid`, `content`,
`timestamp`) — xem `TGAboutDialogController.sendFeedbackToFirestore`. Chủ dự án đọc trên
Firebase Console. **Google Play vẫn bắt buộc email liên hệ ở trang bán hàng trên store** —
chỗ đó nằm ngoài app, không bỏ được, và không đụng tới trong nhiệm vụ này.

### Đã làm

Hai commit: `c8ba853` (chuỗi, cả hai ngôn ngữ) và `ceaa586` (layout).

| | trước | sau |
|---|---|---|
| `<string>` tiếng Anh | 769 | 776 |
| `<string>` tiếng Việt | 757 | 764 |

−6 khoá chết (`about_lyrics`, `about_mute`, `about_copy_paste`, `about_delete`,
`about_insert_text`, `about_loop`), +13 khoá mới, 12 khoá đổi giá trị.

Mục mới trong màn hình: **1. BA CHẾ ĐỘ: XEM · SOẠN · PHÁT** (3 hàng) · **2. THANH CÔNG CỤ**
(rút từ 11 mục bịa xuống **6 nút thật**, icon lấy đúng từ `activity_tg.xml`) ·
**3. SOẠN NHẠC** (bàn phím soạn nhạc, thông tin bài hát, hoàn tác/làm lại, phím tắt,
thư viện thế bấm, xuất PDF). Bốn mục cũ lùi số thành 4·5·6.

Hai URL viết cứng trong layout đã chuyển sang `@string/about_sample_songs_url` và
`@string/about_privacy_url` (cùng họ với T95).

### Tôi đã kiểm chứng thế nào

1. `git show --stat` hai commit — khớp.
2. Tự đếm lại `<string>` ở cả hai tệp — khớp báo cáo của Agent.
3. **`aapt2 dump resources`** trên APK: 34/34 khoá `about_*` một dòng khớp **từng byte**
   sau khi chuẩn hoá NFC; ba chuỗi nhiều dòng (`about_why_desc`, `about_tips_desc`,
   `about_support_desc`) kiểm riêng bằng mắt trên bản dump — đúng.
4. Dựng, cài bản **debug**, mở menu ⋮ → Giới thiệu trên máy thật, cuộn hết màn hình,
   chụp 6 ảnh. Mục 2 đúng 6 hàng, icon trùng khít thanh công cụ thật trong cùng ảnh.
   Số điện thoại đã biến mất.
5. Đếm `.cg` trong `/sdcard/Download/` trước và sau: **13 → 13**. Đã `force-stop` app.

### Hai chỗ tôi tự bắt được trước khi viết vào brief

- **Nhãn nút nhịp KHÔNG sai.** Tôi định báo là sai. Đo lại: nút trên thanh công cụ dùng
  `android:contentDescription="@string/metronome_dialog_title"` = "Máy gõ nhịp" (T95 đã
  sửa), còn `action_transport_metronome` = "Dậm nhịp" là nhãn của mục trong **menu trình
  phát** — chỗ bật tiếng gõ chạy theo bài. Đúng cả hai, đúng y định nghĩa chủ dự án đưa.
- **App CÓ xuất PDF.** Tôi định ghi là không có, vì chỉ grep trong
  `android/ChickenGuitar-android/src`. Thật ra nó nằm ở `common/ChickenGuitar-pdf/`
  (dùng `android.graphics.pdf.PdfDocument`) và có trong `apk/build.gradle`. T96 ngày
  06/12 đã mở tệp PDF ra xem. → thêm hàng xuất PDF vào mục 3.

**Bài học, lặp lại lần thứ tư trong dự án này:** grep một module rồi kết luận cho cả dự
án là sai. Dự án có `android/` và `common/` — luôn grep cả hai.

### Còn nợ, không thuộc T99

- Ba liên kết ngoài chưa ai thử bấm. Chờ chủ dự án.
- Đĩa nhạc đập theo nhịp (T88) và giới hạn 3 lần lưu/ngày vẫn không được nhắc — cái sau
  là cố ý, theo quyết định ở trên.
- Chưa xem màn này ở bản **tiếng Anh**: máy đang `vi-VN` và app **không có nút đổi ngôn
  ngữ trong app**. Rủi ro: vài chuỗi Anh mới dài hơn bản Việt.

---

## T100 — Máy gõ nhịp câm trước lần phát đầu tiên (XONG 07/12, đã đo trên máy)

**Chủ dự án phát hiện, nguyên văn:** *"tôi phát hiện khi mới mở app (chưa run sheet nhạc)
mà mở cửa sổ metronome bấm phát thì metronome không phát âm thanh, chỉ khi phát sheet
nhạc một lần rồi quay lại cửa sổ phát lại metronome mới nghe thấy âm thanh."*

### Gốc

Lúc khởi động cổng âm thanh chưa mở được nên **không kênh MIDI nào được nối vào router**;
nốt gửi đi bị `MidiChannelRouter` bỏ qua trong im lặng. Chi tiết đầy đủ kèm số đo:
**BẪY 65** trong `docs/ORIENT.md`.

### Sửa

`995798d` — `MidiPlayer.loadOutputPort()`: gọi `updateChannels()` ngay sau
`setMidiSynthesizer(...)`, bọc `try/catch` riêng. **Một tệp, 8 dòng thêm.**

### Nghiệm thu (cùng phép đo đã bắt được lỗi)

Khởi động nguội, chưa phát bản nhạc lần nào:

| | trước | sau |
|---|---|---|
| `routed` | `false` | `true` |
| `routerIds` | `[]` | `[1, 2]` |

Dựng bản sạch (đã gỡ log), cài, mở hộp Máy gõ nhịp bấm phát: chạy, thanh nhịp nhảy,
không lỗi `FATAL`/`AndroidRuntime`. `.cg` trong `/sdcard/Download/`: **13 → 13**.

**Chưa kiểm được bằng tai** — tôi không nghe được máy. Đã nhờ chủ dự án xác nhận.

### Quy trình đã dùng (đáng giữ)

Ba vòng Agent: **đặt máy đo → (tôi đo trên máy) → sửa → (tôi nghiệm thu) → gỡ máy đo**.
Hai giả thuyết đầu của tôi bị chính số đo bác bỏ. Nếu sửa theo giả thuyết thì đã có thêm
một lần "sửa rồi hoàn nguyên" — đúng cái chủ dự án đã phàn nàn ba lần.

Log tạm gỡ bằng `git revert --no-commit` hai commit log rồi gộp (`3b1e22f`) — sạch hơn
sửa tay, không sót dòng nào. `git grep CGMETRO` không còn kết quả.

### Còn nợ từ việc này

- `MidiPlayerCountDown` (đếm nhịp vào bài) và tiếng thử khi chạm nốt lúc soạn nhạc **cũng
  câm** trước lần phát đầu vì cùng gốc. Bản sửa lẽ ra chữa luôn cả hai, nhưng **tôi chưa
  kiểm chứng riêng** từng cái. Việc nhỏ, nên làm.
- `MidiChannelRouter.sendNoteOn` bỏ qua im lặng. Nên có một dòng log mức `warn` ở đó để
  lần sau lỗi loại này tự lộ ra. Chưa làm, chưa giao.

---

## T100b — Liên kết kênh YouTube (XONG 07/12)

`f4cae09` — chủ dự án gửi `https://www.youtube.com/@ChickenGuitar-j2u`. Trước đó hàng
YouTube trong màn Giới thiệu chỉ có chữ "Kênh youtube." và **không có địa chỉ nào cả** —
người dùng không có đường nào tới kênh. Nay hiện thẳng địa chỉ, giống hàng Drive và hàng
chính sách quyền riêng tư.

**Hàng TikTok vẫn là chữ "Kênh tiktok."** — chủ dự án chưa gửi địa chỉ. Khi có thì sửa
đúng một dòng.

Chưa ai bấm thử ba liên kết này trên máy. Và chúng **không bấm được** — chỉ là chữ.
Biến thành liên kết bấm được là việc riêng, chưa giao.

---

## T101 — Đổi ngôn ngữ trong app (ĐÃ NGHIỆM THU TRÊN MÁY 07/12)

Chủ dự án chốt: nút nằm trong trình đơn ba chấm, chỉ **Tiếng Việt** và **English**.

| Commit | Làm gì |
|---|---|
| `9f5c848` | Nền tảng: `locales_config.xml`, `android:localeConfig`, `AppLocalesMetadataHolderService` ở **cả hai** manifest |
| `bdc982d` | Mục "Ngôn ngữ" trong trình đơn + hộp chọn `TGLanguageDialogController` |
| `3c76855` | **Việc A** — hết mất bản nhạc khi đổi ngôn ngữ |
| `0df8993` | **Việc B** — ba liên kết màn Giới thiệu bấm được |

### Việc A — gốc của lỗi mất bản nhạc

Đổi ngôn ngữ là một lần **dựng lại Activity**. `TGActivity.onCreate` khoá
`restorePendingSession()` sau điều kiện `savedInstanceState == null`, mà lần dựng lại này
`savedInstanceState != null` → không khôi phục → tờ nhạc trắng.

Sửa: một cờ trong `SharedPreferences` (`t101_language_change_pending`), ghi bằng
`commit()` chứ không `apply()` — vì từ API 33 tiến trình có thể chết ngay sau
`setApplicationLocales`, `apply()` ghi không kịp. Cờ được **xoá trước** khi thử khôi
phục, bằng một lệnh gán đứng riêng (không nằm trong chuỗi `&&`, nếu không đường
`ACTION_VIEW` sẽ bỏ qua và cờ kẹt lại).

### Đã tự kiểm trên máy thật (Galaxy Tab S10 FE, 07/12/2026)

| Phép thử | Kết quả |
|---|---|
| Gõ nốt `7` ở ô nhịp 3 → đổi Anh→Việt | **Nốt còn nguyên**, không có thông báo nào |
| Cờ `t101_language_change_pending` sau khi đổi | **đã bị xoá khỏi `app_prefs.xml`** |
| Giết app rồi mở lại | Hiện đúng "Đã khôi phục bài đang soạn dở…", nốt `7` còn |
| Ba liên kết (YouTube · Drive · chính sách) | Mở đúng app ngoài: YouTube, Drive, Edge |
| Hàng TikTok | **Trơ, bấm không ra gì** — đúng chốt chặn trong `bindLink` |
| Chế độ sáng và tối | Liên kết gạch chân, màu hổ phách, đọc rõ cả hai |

Máy đã trả về nguyên trạng: 13 tệp `.cg`, chế độ màu `auto`, ngôn ngữ `vi`.

### Hai điều còn chưa hoàn hảo (chưa sửa, cần quyết)

1. **Đổi ngôn ngữ xong thì chế độ nhảy từ Soạn về Xem**, con trỏ về ô nhịp 1. Bản nhạc
   không mất, nhưng người đang soạn phải bấm lại "Soạn". Chưa thuộc phạm vi Việc A.
2. **Lịch sử Hoàn tác mất sạch sau khi đổi ngôn ngữ.** Bấm Hoàn tác không gỡ được nốt
   vừa gõ trước lúc đổi. Hợp lý về kỹ thuật (bài được nạp lại từ tệp khôi phục) nhưng
   người dùng không đoán được.
3. **Hàng YouTube chỉ cao 24dp**, mỏng bằng nửa ngưỡng 48dp của `app-ui-touch`.
   Chữa một dòng: `android:minHeight="48dp"` vào `about_youtube_row`.

Bẫy mới rút ra: **BẪY 66** trong `docs/ORIENT.md`.

---

## T102 — Giữ nguyên chế độ Soạn khi đổi ngôn ngữ

**Chủ dự án thấy gì khác:** đang soạn nhạc mà đổi ngôn ngữ thì app quay lại
đúng chế độ Soạn, không bị đẩy về Xem như trước.

**Gốc của lỗi:** `TGActivity.onCreate` gọi `TGModeManager.reset()` vô điều kiện
(luật T24 — app LUÔN mở ở Xem). Lần tạo lại do đổi ngôn ngữ cũng đi qua đúng
đường đó, nên chế độ bị xoá.

**Cách chữa:** `prepareLanguageChange()` ghi tên chế độ hiện tại vào `app_prefs`
trong **cùng một** `edit().commit()` với cờ `t102_language_change_pending`.
`onCreate` đọc-và-xoá cặp khoá này **trước** khi gọi `reset()`, rồi đặt lại chế
độ. Mọi đường khác (mở app bình thường, mở lại sau khi bị giết, xoay màn hình,
Intent VIEW) không có cờ nên **vẫn về Xem** — T24 còn nguyên.

Dùng `commit()` chứ không `apply()`: từ API 33 tiến trình có thể chết ngay sau
`setApplicationLocales`, `apply()` chưa kịp xuống đĩa.

**Commit:** `98f052e` — một tệp duy nhất, `TGActivity.kt`.

### Đã tự kiểm trên máy thật (Galaxy Tab S10 FE, 07/12/2026)

| Phép thử | Kết quả |
|---|---|
| Mở app bình thường → chế độ nào? | **Xem** ✓ (T24 còn nguyên) |
| Vào Soạn → đổi sang English → chế độ nào? | **Edit** ✓ |
| Bài nhạc sau khi đổi ngôn ngữ | nguyên vẹn ✓ |
| `t102_*` trong `app_prefs.xml` sau khi đổi | đã xoá sạch ✓ |
| Giết app → mở lại → chế độ nào? | **Xem** ✓ |
| Đổi ngược English → Tiếng Việt | ngôn ngữ `vi`, chế độ giữ đúng ✓ |

Chủ dự án cũng đã tự thử và xác nhận giữ nguyên chế độ Soạn.

Đã đọc `TGModeManager.setMode` (dòng 183–213) để chắc việc khôi phục chế độ
**không vòng qua cổng quyền nào**: hàm này là đúng đường mà nút chuyển chế độ
trên màn hình vẫn đi, và nó đặt `playUnlocked = false` mỗi lần đổi. Nên khôi
phục cả chế độ Phát cũng an toàn.

**Máy đã trả về nguyên trạng:** 13 tệp `.cg` trong `/sdcard/Download/`, chế độ
tối `auto`, ngôn ngữ app `vi`, không còn nốt lạc trong phiên khôi phục.

### Còn nợ (chủ dự án chưa chọn làm)

- Lịch sử hoàn tác vẫn mất khi đổi ngôn ngữ.
- Con trỏ vẫn nhảy về ô nhịp 1 (có thể đi nhờ cùng cặp khoá T102).
- Hàng YouTube trong Giới thiệu vẫn cao 24dp.

---

## T103 — Ba việc nhỏ còn lại của T101

Chủ dự án chọn: **không** làm phần lưu lịch sử hoàn tác (quá nặng — xem BẪY 67),
thay vào đó **báo trước cho người dùng** rồi để họ tự quyết.

| Phần | Việc | Commit |
|---|---|---|
| 1 | Hàng YouTube trong Giới thiệu đủ cao để bấm | `3c7685d` |
| 2 | Hỏi xác nhận trước khi đổi ngôn ngữ | `d095139` |
| 3 | Giữ vị trí con trỏ khi đổi ngôn ngữ | `05cfd93` |

### Đã tự kiểm trên máy thật (Galaxy Tab S10 FE, 07/12/2026)

| Phép thử | Kết quả |
|---|---|
| Chiều cao hàng YouTube, đo bằng `uiautomator` | 84 px ÷ 1,75 = **đúng 48dp** ✓ |
| Bấm lại đúng ngôn ngữ đang dùng | app **không** khởi động lại (pid không đổi) ✓ |
| Chọn ngôn ngữ khác | hộp xác nhận hiện ra, lời Việt tự nhiên ✓ |
| Bấm "Thôi" | không đổi gì: pid, ngôn ngữ, chế độ, con trỏ đều nguyên ✓ |
| Bấm "Đổi ngôn ngữ" | đổi đúng, **chế độ Soạn và con trỏ ở ô nhịp 3 đều giữ nguyên** ✓ (3 lần) |
| Tương phản chế độ sáng | tiêu đề 6,33:1 · thân 16,60:1 · nút 4,90:1 — đều đạt ✓ |
| Tương phản chế độ tối | tiêu đề 8,75:1 · thân 13,61:1 · nút 8,75:1 ✓ |
| Hộp chọn ngôn ngữ ở chế độ tối | tiêu đề 8,75:1 · hai dòng chọn 15,83:1 ✓ |
| Mở app lúc sáng rồi bật tối giữa chừng, mới mở hộp thoại | vẫn đúng màu ✓ |

Tương phản đo bằng cách **lấy pixel thật từ ảnh chụp máy** rồi tính theo công thức
WCAG, không tra bảng chú thích — đúng luật BẪY 66.

### Một chuyện quan sát được, CHƯA sửa

Khi `setApplicationLocales` làm chết tiến trình (BẪY 67), app khởi động lại **ở nền**
và người dùng bị bỏ lại ở màn hình chính. Chuyện này **có từ trước T103** — đã gặp
đúng triệu chứng đó trong lúc kiểm T102, trước khi có hộp xác nhận. Không phải lỗi
mới sinh ra, nhưng là một việc đáng làm: T104.

Khi tiến trình sống thì app ở lại màn hình bình thường (đã thấy 3/5 lần).

### Việc còn lại, chưa làm

- **Khung nhìn không cuộn theo con trỏ.** Con trỏ đặt đúng ô nhịp 10 vẫn nằm ngoài
  màn hình vì `SONG_LOADED` cuộn về đầu bài. Dự án chưa có hàm "cuộn đến con trỏ",
  và tự viết sẽ đâm vào đường neo khung nhìn T38 — phải bàn riêng.
- Lịch sử hoàn tác vẫn mất (cố ý, theo quyết định của chủ dự án).

---

## T104 — Trình đơn ba chấm không đọc được ở chế độ tối

**Chủ dự án phát hiện bằng mắt**, sau khi tôi đã báo "chế độ tối đều đạt". Lỗi
**có từ trước**, không phải do T101–T103 sinh ra; nó nằm im vì chưa ai mở trình
đơn đó trong lúc máy đang ở chế độ tối.

**Gốc:** `res/layout/activity_tg.xml` dòng 26 ghi cứng
`app:popupTheme="@style/ThemeOverlay.AppCompat.Light"`. Thuộc tính này chỉ quyết
định màu **chữ**, còn **nền** cửa sổ trình đơn vẫn do hệ thống vẽ theo chế độ
sáng/tối. Ở chế độ tối thành ra chữ tối trên nền tối. Xem BẪY 68.

**Cách chữa:** một tên style `TGToolbarPopupTheme`, hai parent — bản Light trong
`res/values/styles.xml`, bản Dark trong `res/values-night/styles.xml` (tệp mới).
Android tự chọn theo thư mục. Không tự đặt `android:textColor`.

**Commit:** `2534d6a` — ba tệp, 40 dòng thêm, 1 dòng đổi.

### Đã tự đo trên máy thật (07/12/2026)

| Trình đơn ba chấm | Trước | Sau |
|---|---|---|
| Chế độ **tối** | nền `#211F25`, chữ `#000000` — **1,26:1 hỏng** | nền `#211F25`, chữ `#FFFFFF` — **16,31:1 đạt** |
| Chế độ **sáng** | 14,29:1 đạt | 14,29:1 — không đổi ✓ |

Cả ba mục (Phím tắt, Ngôn ngữ, Giới thiệu) đều đo riêng, đều cùng kết quả.

**Máy đã trả nguyên trạng:** 13 tệp `.cg`, Tiếng Việt, chế độ tối `auto`.

---

# T105 / T106 / T107 — Quét toàn bộ app ở chế độ tối

Yêu cầu gốc của chủ dự án: *"Quét toàn bộ app ở chế độ tối"* (sau khi tự mắt thấy hai lỗi
mà phép đo của tôi đã giấu mất: chữ hộp đổi ngôn ngữ tối, và icon không đổi màu).

**Cách đo:** `uiautomator dump` lấy toạ độ chính xác từng thành phần, rồi lấy mẫu điểm ảnh
từ ảnh chụp và tính độ sáng tương đối theo WCAG. Nền = màu xuất hiện nhiều nhất trong ô;
chữ = điểm ảnh **xa nền nhất về độ sáng** (không phải "sáng nhất" — xem BẪY 68). Chỗ nào
số nghe lạ thì in thẳng dải điểm ảnh ra nhìn.

Máy: Galaxy Tab S10 FE, Android 16, ngang 2304×1440, mật độ 280, tiếng Việt.

## Đã đo — ĐẠT

| Màn hình | Kết quả |
|---|---|
| Màn hình chính (tên bài, icon thanh công cụ, nút Xem/Soạn, khuông nhạc) | 8,75 – 13,61:1 ✓ |
| Màn hình đăng ký (tiêu đề, 3 ô nhập, nút, liên kết) | 8,75 – 9,48:1 ✓ |
| Màn hình đăng nhập (tên app, 2 ô nhập, nút, 3 liên kết) | 5,66 – 6,21:1 ✓ |
| Ngăn trượt — 4 mục trong danh sách | 8,75:1 ✓ |
| Hộp Giới thiệu — tiêu đề | 13,48:1 ✓ |

Hai dự đoán tĩnh của tôi ở đây **sai**: tôi đã đoán màn hình đăng nhập và đăng ký trượt vì
chữ ghi cứng `#1C1B1F`. Thực tế ô nhập ở đó có nền trắng cố định (`LoginEditTextStyle`
đặt `boxBackgroundColor` = `#FFFFFF`) nên chữ tối vẫn đọc tốt. Bài học: không kết luận
từ mã, ra máy đo.

## Đã đo — KHÔNG ĐẠT, đã giao T107

| Chỗ | Chế độ tối | Chế độ sáng | Gốc |
|---|---|---|---|
| Ô nhập góp ý — chữ gõ vào | **1,16:1** | ok | nền `@android:drawable/editbox_background` là nine-patch TRẮNG CỐ ĐỊNH của hệ thống, không theo chế độ tối; chữ `#F5EDE1` |
| Ô nhập góp ý — chữ gợi ý | 2,85:1 | 2,76:1 | `#999999` ghi cứng |
| Dòng ghi công (`about_credits`) | 3,53:1 | 4,34:1 | `#777777` ghi cứng |
| Dòng số phiên bản | 4,47:1 | 3,43:1 | `#888888` ghi cứng |
| Dòng chân trang | 4,47:1 | 3,43:1 | `#888888` ghi cứng |
| Icon trình đơn ba chấm (sau T105+T106) | 14,03:1 ✓ | **1,01:1** | `?attr/colorOnSurface` — xem BẪY 70 |

Riêng ô nhập góp ý là nặng nhất: gõ chữ vào **không nhìn thấy gì**. Đã xác nhận bằng cách
gõ thật trên máy rồi đo, không suy từ mã. (Chữ đã xoá sạch sau khi đo.)

## Đã đo — KHÔNG ĐẠT, cố ý KHÔNG sửa

| Chỗ | Số đo | Vì sao không sửa |
|---|---|---|
| Nút "Đăng nhập bằng Google" | 3,64:1 | Đó là `com.google.android.gms.common.SignInButton` — widget do Play Services tự vẽ. Màu chữ xám là của Google, không phải của ta. Đổi là phá thương hiệu của họ. |

## Chưa đo được

| Chỗ | Vì sao |
|---|---|
| Hộp thoại gói Premium (`view_subscription_dialog.xml`) | `PremiumFeatureManager.launchPremiumUpgrade` chặn khi chưa đăng nhập Firebase. Tôi không đăng nhập bằng tài khoản của chủ dự án. Soi mã thấy `@android:color/darker_gray` (`#AAAAAA`) và `#555555` ghi cứng — **nghi** trượt ở chế độ tối nhưng CHƯA CÓ SỐ. Gắn vào T30 (đường Premium khi đã đăng nhập). |

## Lỗi riêng, không phải chuyện màu — ngăn trượt bị thanh trạng thái đè

Thanh tab "Tập tin / Tài khoản" của ngăn trượt được vẽ **chui lên dưới thanh trạng thái**:
đồng hồ, ngày tháng và icon thông báo của hệ thống đè chồng lên chữ.

Có ở **CẢ HAI** chế độ → đây là lỗi cũ về inset/edge-to-edge, **không phải** lỗi chế độ tối.
Thêm vào đó, riêng ở chế độ tối nền tab sáng lên thành `#F4B63F`, chữ trắng trên đó chỉ
**1,81:1** (chế độ sáng nền `#9E6020`, đạt 5,06:1).

Hai việc tách rời:
- màu tab ở chế độ tối → thuộc nhóm T107, nhưng CHƯA giao (xem phần nợ dưới);
- chui dưới thanh trạng thái → việc riêng, cần `WindowInsets`, chưa mở nhiệm vụ.

## Nợ còn lại sau T107

- [ ] Màu tab ngăn trượt ở chế độ tối (1,81:1) — `view_main_drawer.xml`
- [ ] Ngăn trượt chui dưới thanh trạng thái (cả hai chế độ)
- [ ] `view_main_drawer.xml` còn `#444444` (3 chỗ) và `#CCCCCC` (2 chỗ) ghi cứng — chưa đo
- [ ] `view_compose_window_content.xml` còn `#33888888` — chưa đo
- [ ] Hộp thoại gói Premium — chưa đo được, cần đăng nhập

## T105 và T106 — vì sao CHƯA đẩy lên

T105 (`7c5f327`) đặt `app:iconTint`, nhưng `TGMainMenu.forceShowIcons` xoá sạch (BẪY 69) →
không có tác dụng nào.
T106 (`bf229a1`, `9f92671`) mở ngoại lệ cho ba mục tràn → chế độ tối lên 14,03:1, **nhưng
chế độ sáng tụt xuống 1,01:1** (BẪY 70).

Ba commit đó một mình là đổi một lỗi lấy một lỗi, nên tôi giữ lại trên máy, không đẩy.
T107 chữa đúng gốc; đẩy cả chuỗi sau khi T107 được nghiệm thu trên máy.

## T107 / T108 — đã nghiệm thu trên máy thật

Bản dựng `ChickenGuitar-1.0.261207.1826-debug.apk`, Galaxy Tab S10 FE, Android 16.

### Icon trình đơn ba chấm

| Tình huống | Trước | Sau |
|---|---|---|
| Chế độ sáng, mở app sạch | 1,01:1 ✗ | **14,87:1** ✓ |
| Chế độ tối, mở app sạch | 14,03:1 ✓ | 14,03:1 ✓ |
| Đang chạy, đổi tối → sáng | 1,01:1 ✗ | **14,87:1** ✓ |
| Đang chạy, đổi sáng → tối | 1,01:1 ✗ | **14,03:1** ✓ |
| Icon thanh công cụ (phải y nguyên) | 10,28 / 11,85:1 | 10,28 / 11,85:1 ✓ |

### Hộp thoại Giới thiệu

| Chỗ | Chế độ | Trước | Sau |
|---|---|---|---|
| Chữ gõ vào ô góp ý | tối | **1,16:1** | **10,96:1** ✓ |
| Chữ gõ vào ô góp ý | sáng | 17,05:1 | 17,14:1 ✓ |
| Dòng ghi công | tối | 3,53:1 | **7,15:1** ✓ |
| Dòng ghi công | sáng | 4,34:1 | **6,32:1** ✓ |

### Không vỡ chỗ khác

- Đang ở chế độ **Soạn** rồi đổi sáng/tối → **vẫn ở Soạn**, bàn phím soạn nhạc còn nguyên.
  (`invalidateOptionsMenu()` thổi lại trình đơn nhưng `TGMainMenu.inflate` gọi `applyMode`
  nên chế độ được áp lại đúng.)
- **T24 còn nguyên**: mở app sạch vẫn vào chế độ **Xem**.
- Thanh công cụ vẫn là nền gỗ tối ở cả hai chế độ, icon trắng — không đổi.

### T108 — lỗi tìm được nhờ không tin con số đầu tiên

Lần đo đầu sau T107 ra 1,05:1 ở chế độ tối. Thay vì kết luận T107 hỏng, tôi khởi động lại
app rồi đo lại → 14,03:1. Hoá ra trình đơn cũ còn sót. Nhưng chính chỗ đó mới là lỗi thật:
`AndroidManifest.xml` khai `configChanges="...|uiMode"` nên Activity không dựng lại khi đổi
chế độ, mà trình đơn thì chỉ được thổi phồng **một lần** — nên ba icon giữ màu của chế độ cũ
cho tới khi mở lại app. Tình huống đời thật: máy tự chuyển sang tối lúc chạng vạng trong khi
app đang mở.

Mọi thứ khác trong app **đã** đổi theo ngay (T45a/T59 lo việc đó), chỉ trình đơn là sót.
T108 thêm `invalidateOptionsMenu()` vào đúng khối đó.

### Thiết bị đã trả về nguyên trạng
Chế độ đêm → `auto`; ngôn ngữ app → `vi`; 13 tệp `.cg` trong `/sdcard/Download/` còn đủ;
đã xoá 19 tệp `ui*.xml` tạm mà tôi để lại trên máy từ các phiên trước.
