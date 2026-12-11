# Từ ngữ dùng chung — ChickenGuitar

Cập nhật: 28/11/2026. Mỗi thứ **một tên duy nhất**, cả chủ dự án và Claude dùng
đúng tên đó. Cột cuối là để **dập những tên đã từng dùng lẫn** — đó chính là chỗ
gây hiểu sai.

**Dấu ✱ = đã có sự cố thật, ghi trong sổ, gọi lệch tên nên sửa sai chỗ hoặc phải
làm lại.** Dòng không có dấu là Claude thêm để phòng, vì hai thứ đó dễ lẫn nhưng
chưa gây thiệt hại.

Cách dùng file này: chủ dự án **không phải** học cột giữa. Cột giữa để Claude và
Agent khỏi đi tìm sai chỗ. Chủ dự án chỉ cần cột đầu và cột cuối.

---

## 1. Hai thanh nút và bảng điều khiển — nguồn sự cố số một

| Tôi gọi là | Trong mã tên là | ĐỪNG gọi là |
|---|---|---|
| ✱ **Bảng điều khiển phát** — bảng trượt lên từ mép dưới khi vào chế độ Phát: thanh tốc độ, hai đầu A–B, 5 nút phát/dừng | `TGPlayDeckView` (`view/play/`) | thanh công cụ · toolbar · bảng nút |
| ✱ **Thanh công cụ chính** — hàng nút trên cùng, **luôn có ở cả ba chế độ**: bố cục ngang/dọc, tuỳ chọn hiển thị, bè, lặp A–B, nhịp, lưu | `toolbar_global_actions`, nằm trong `<Toolbar>` của `activity_tg.xml` | bảng điều khiển · thanh trên |
| ✱ **Thanh sửa nhạc** — hàng nút thứ hai cao 48dp, **chỉ hiện ở chế độ Soạn**: copy, dán, xoá nốt, hợp âm, lời, chữ, thông tin bài | `toolbar_edit_actions` | thanh công cụ (nói trần như vậy là không rõ thanh nào) |
| **Trình đơn tràn** — ba chấm ở góc: phím tắt, giới thiệu | `menu_main.xml`, `TGMainMenu` | menu · cài đặt |

**Sự cố ✱ (T57 → T57b, 24/11):** chủ dự án nói "nút nhịp trên **thanh công cụ**
làm hai việc". Claude hiểu là bảng điều khiển phát, và giữ lại **nửa sai** của
nút — giữ cái bật/tắt tiếng gõ nhịp theo bài, bỏ cái mở Máy gõ nhịp riêng. Thực
ra chủ dự án muốn ngược lại: *"người dùng đôi khi chỉ muốn bật máy gõ nhịp để tập
luyện một cái gì đó, không phải gõ theo sheet nhạc đang mở."* Phải làm lại cả
nhiệm vụ.

## 2. Nhịp và máy gõ nhịp — hai thứ khác nhau, cùng chữ "nhịp"

| Tôi gọi là | Trong mã tên là | ĐỪNG gọi là |
|---|---|---|
| ✱ **Máy gõ nhịp** — bảng **độc lập**, không theo bài đang mở: nhịp độ riêng, số chỉ nhịp, đèn báo phách, chọn tiếng gõ, âm lượng | `TGMetronomeDialogController` | nhịp · metronome · tap tempo |
| ✱ **Tiếng gõ nhịp của bài** — gõ theo đúng bài đang phát, bật/tắt trong bảng điều khiển phát. **Trên màn hình ghi là "Dậm nhịp"** (`action_transport_metronome`) | `TGTransportMetronomeAction` | máy gõ nhịp |
| **Nhịp độ** — nhanh chậm, tính bằng BPM | `tempo`, `TGTempoDialog` | nhịp · tốc độ (tốc độ là cái %) |
| **Tốc độ phát** — phần trăm so với nhịp độ gốc, để tập chậm lại | `simplePercent` trong `MidiPlayerMode` | nhịp độ · tempo |
| **Số chỉ nhịp** — 4/4, 3/4 | `TGTimeSignature` | nhịp · ô nhịp |

**⚠ Bẫy đã lừa người đọc mã (07/12/2026).** Nút máy gõ nhịp trên thanh công cụ
mang `id` là `action_transport_metronome` — **trùng tên với chức năng kia**. Nhưng
`TGMetronomeManager.kt` cho thấy nút đó **không bật/tắt gì cả, nó mở bảng Máy gõ
nhịp**. Cái `id` là tàn dư từ thời nút này còn là công tắc.

Tôi đã suy từ cái `id` đó mà báo với chủ dự án rằng "app gọi một thứ bằng hai tên".
**Sai.** Chủ dự án đính chính ngay: *"dậm nhịp là dùng cho phát nhịp theo sheet
nhạc, máy gõ nhịp là khi mở hộp thoại metronome để phát không theo sheet"* — đúng
y những gì bảng trên đã ghi sẵn. Hai chức năng khác nhau, hai tên khác nhau, cả
hai đang đúng.

**Luật:** `id` và tên hằng số **không** nói lên chức năng. Phải đọc chỗ gán sự kiện
mới biết nút làm gì. Và tra bảng này trước khi kết luận app dùng từ sai.

**⚠ Trong dự án KHÔNG CÓ "tap tempo"** (gõ tay vài nhịp để app đo ra BPM). Tài
liệu cũ từng ghi có — **ghi sai**. Đừng đi tìm, và đừng hứa với người dùng.
Sự cố ✱ ở T57: brief viết nhãn nút là *"gõ nhịp (tap tempo)"*, grep cả dự án
không có gì.

## 3. Nốt mờ, nốt ghost, bóng mờ — ba thứ, dễ lẫn nhất

| Tôi gọi là | Trong mã tên là | ĐỪNG gọi là |
|---|---|---|
| ✱ **Nốt mờ** — hình nốt bán trong suốt bay theo ngón tay lúc **đang kéo** để đặt nốt | `TGNoteDragController` (hình vẽ tạm, không nằm trong bài) | nốt ghost · nốt ma |
| ✱ **Nốt ghost** — **hiệu ứng nhạc thật**, nốt gảy nhẹ cho tiếng lép, có trong bài, xuất ra PDF và MIDI | `TGNoteEffect.ghostNote` | nốt mờ |
| **Bóng mờ nét đứt** — khung nét đứt hiện ở chỗ vùng chọn **sẽ** được nhân bản / di chuyển tới, trước khi bấm ✓ | `destination` trong `TGMarqueeController` | nốt mờ · vùng chọn |

Gọi lẫn ba thứ này thì sửa một cái làm hỏng hai cái kia: cái thứ nhất chỉ là hình
vẽ tạm, cái thứ hai **là nhạc** (sai là sai bản nhạc người dùng), cái thứ ba chưa
ghi gì vào bài nên huỷ không cần hoàn tác.

## 4. Chiều sâu, nhoè, đèn rọi — ba hiệu ứng riêng biệt

| Tôi gọi là | Trong mã tên là | ĐỪNG gọi là |
|---|---|---|
| **Phối cảnh** — bản nhạc bóp thành hình thang, như nhìn tờ giấy đặt nghiêng. Chỉ vẽ ở **Xem và Phát** | `TGDepthRenderer`, `TGDepthPrefs` | 3D · chiều sâu · đèn rọi |
| **Đèn rọi** — làm **tối dần** ra ngoài chỗ đang phát. Là **tuỳ chọn, mặc định TẮT** | `TGViewOptionsPrefs.KEY_PLAY_SPOTLIGHT` | phối cảnh · làm mờ · nhoè |
| **Nhoè kiểu ống kính** — chỗ ngoài vùng tập trung mất nét thật | `RenderEffect.createBlurEffect` | loang sáng · làm sáng |
| ✱ **Lớp kính** — tấm nền bán trong suốt bo góc của các hộp thoại. **Là chủ ý, không phải lỗi** | `rounded_dialog_bg_16dp_*` | nền trong suốt bị hỏng |

**Sự cố ✱:** một báo cáo rà soát giao diện hiểu lớp kính là **lỗi** và đề xuất bỏ
nền trong suốt đi. Chủ dự án nói rõ 14/11: đó là chủ ý, muốn phong cách hiện đại
kiểu iOS. Hướng đúng là **làm cho nó hoạt động đúng** (nền mờ thật, chữ đủ tương
phản ở cả Sáng và Tối), không phải gỡ bỏ.

**Và "nhoè" khác "loang sáng":** dán chồng ảnh nhiều lớp với độ mờ khác nhau cho
ra **loang trắng** như màn hình chói — chủ dự án đã bác, nói người dùng sẽ tưởng
app hỏng. "Làm tối dần ra ngoài" thì **ngược chiều** với cái bị bác, không phải
cùng một thứ.

## 5. Đơn vị trong bản nhạc

| Tôi gọi là | Trong mã tên là | ĐỪNG gọi là |
|---|---|---|
| ✱ **Dải** — một nhạc cụ / một dòng nhạc trong bài | `TGTrack` | bè · track · dòng |
| ✱ **Bè** — hai lớp nốt chồng nhau trong cùng một ô nhịp (đuôi lên / đuôi xuống) | `TGVoice` | dải · giọng |
| **Kênh** — cổng âm thanh MIDI mà dải gửi tiếng ra. **Không phải dải**. Trên màn hình đang hiện là "Nhạc cụ" | `TGChannel` | dải |
| **Ô nhịp** — một khoang giữa hai vạch nhịp | `TGMeasure` | khuông · nhịp |
| **Phách** (hay **cụm nốt**) — các nốt vang lên cùng một thời điểm | `TGBeat` | nốt · nhịp |
| **Nốt** — một con số trên tab, nằm trên một dây | `TGNote` | phách |
| **Trường độ** — nốt dài bao lâu (tròn, trắng, đen, đơn, kép) | `TGDuration` | độ dài · nhịp |
| ✱ **Chấm dôi** — **một** chấm, làm nốt dài thêm một nửa | `dotted` | chấm đôi |
| **Chấm dôi kép** — **hai** chấm. Engine có, **chưa có giao diện nào gọi tới** | `doubleDotted` | chấm dôi |
| ✱ **Liên âm** — khái niệm chung: nhét N nốt vào chỗ của M nốt (3:2, 5:4…). Từng cái gọi là **liên hai, liên ba, liên năm…** | `TGDivisionType`, `action_set_duration_division_type_*` | chùm · chùm nốt · chùm ba · tuplet |
| **Không liên âm** — ô 1:1, nghĩa là nốt chạy theo trường độ thường | `TGDivisionType.NORMAL` | bỏ liên âm · tắt chùm |
| **Ngăn** — ô bấm trên cần đàn, đánh số từ 0 | `fret`, và `TGNote.value` | phím · nốt |
| **Dây** | `string` | — |
| **Cường độ** — gảy mạnh hay nhẹ (`ppp`…`fff`), **theo từng nốt** | `velocity` | âm lượng |
| **Âm lượng** — to nhỏ của cả **kênh** | `volume` | cường độ |
| **Khuông nhạc** — năm dòng kẻ, nốt tròn có đuôi | bit `DISPLAY_SCORE` | tab · sheet |
| **Tab** — các con số trên sáu dòng dây | bit `DISPLAY_TABLATURE` | khuông nhạc · sheet |

**Sự cố ✱ (QĐ4, 11/12):** app từng dùng **cả hai** chữ cho cùng một thứ — tiếng Việt ghi "Chùm ba" ở nhãn lệnh nhưng tiêu đề cửa sổ lại ghi "Chọn liên âm (Tuplet)". Chủ dự án chốt **chỉ dùng "liên"**: "liên hai, liên ba, liên năm…", và khái niệm chung là **"liên âm"**. Chữ "chùm" đã bị gỡ khỏi mọi nhãn tiếng Việt. Bản tiếng Anh giữ thuật ngữ Anh (Duplet, Triplet, Quadruplet…).

**Sự cố ✱ (T92):** sổ này từng chốt `TGTrack` = **"Bè"** và cấm gọi "dải", nhưng
app đã hiện **"Dải"** ở hơn 10 nhãn suốt nhiều tháng, đồng thời dùng **"Bè"** cho
`TGVoice`. Tức là sổ và app nói ngược nhau, và chữ "bè" chỉ hai thứ. Ngày 06/12
chủ dự án chốt **giữ nguyên cách app đang chạy** (Dải = `TGTrack`, Bè = `TGVoice`)
và sửa sổ cho khớp app, **không sửa app**. Lý do: không đổi chữ trên màn hình mà
chủ dự án đã quen mặt. Ai muốn đổi lại phải mở việc riêng, đổi cả 10+ nhãn một lượt.

**Sự cố ✱ (T39):** brief gọi nút mới là **"chấm đôi"**. Thuộc tính lệnh thật là
`dotted` = **chấm dôi, một chấm**; `doubleDotted` là thứ khác và chưa ai nối giao
diện vào. Nếu làm theo đúng chữ trong brief thì nối sai thuộc tính.

**⚠ Thứ tự dây bị LẬT khi vẽ, và chủ dự án đã vấp một lần.** Trong mã
`strings[0]` = **dây 1** = Mi **cao**, nhưng lớp vẽ đặt chỉ số 0 ở **cột ngoài
cùng bên PHẢI** (đúng chuẩn sách nhạc: Mi trầm bên trái). Quy đổi: *cột thứ k
tính từ trái* ↔ `strings[5 − k]`. Dựng lưới giao diện mà để cột trái nhất là chỉ
số 0 thì bản nhạc vẽ **ngược hoàn toàn**.

## 6. Chế độ và vùng chọn

| Tôi gọi là | Trong mã tên là | ĐỪNG gọi là |
|---|---|---|
| **Chế độ Xem** — mặc định mỗi lần mở app, không sửa được | `TGAppMode`, `canEdit()` = false | chỉ đọc · xem trước |
| **Chế độ Soạn** — chỗ duy nhất sửa được bản nhạc | `canEdit()` = true | sửa · edit |
| **Chế độ Phát** | — | trình phát · player |
| **Chip chế độ** — ô nhỏ thường trú góc trên phải để đổi chế độ | `TGModeSwitchView`, `R.id.tgModeSwitch` | nút chế độ · tab chế độ |
| **Vùng chọn** — khung chữ nhật quét quanh một nhóm nốt | `TGScoreSelection` | khối · vùng bôi đen |
| **Thanh công cụ vùng chọn** — hàng nút hiện lên khi đã quây vùng chọn | `TGSelectionToolbarView` (ở `view/tablature/`, **không** ở `view/play/`) | thanh sửa nhạc |
| **Vòng chọn nốt** — bảng chọn **nửa hình tròn** ở mép màn hình, để chọn "đặt cái gì" | `view/radial/`, `TGRadialNoteMenuView` | menu tròn · bảng chọn |
| **Lưới công cụ** — bảng ô vuông mở ra khi **nhấn giữ** trên bản nhạc. Chỉ mở ở chế độ Soạn | `TGContextGridDialogController` | vòng chọn · menu nhấn giữ |

## 7. Tiền và tài khoản

| Tôi gọi là | Trong mã tên là | ĐỪNG gọi là |
|---|---|---|
| **Gói** (đã mua gói / chưa mua gói) | `premium_entitlement`, `PremiumStatusRepository` | bản trả phí · bản pro |
| **Dùng thử** — 7 ngày, tính **theo máy** | `PREMIUM_TRIAL_DAYS`, `device_trials` | gói miễn phí |
| **Khách** — chưa đăng nhập | `FirebaseAuth.currentUser == null` | người dùng miễn phí |
| ✱ **Giới hạn lưu** — 3 lần/ngày. **Đường mã RIÊNG, không đi qua "gói"** | `SaveLimitManager` | giới hạn premium |

**Sự cố ✱ — chữ "bị chặn" bị dùng sai, và lan qua hai tài liệu.** Sổ từng ghi
năm hộp thoại (Quản lý bè, Lời bài hát, Chèn chữ, Tuỳ chọn hiển thị, Dán ô nhịp)
**"bị chặn vì chưa mua gói"**. Đọc mã thì **không chỗ nào bị chặn**: cả năm chỉ
hỏi trạng thái gói để quyết định **có nạp dải quảng cáo trong hộp thoại hay
không**. Hộp thoại vẫn mở được bình thường từ trước tới giờ.

Nên từ đây: **"bị chặn"** chỉ dùng khi thật sự có cổng không đi qua được. Chỗ
chỉ khác nhau ở quảng cáo thì gọi là **"có quảng cáo"**. Chỗ thật sự bị chặn
hiện chỉ có một: nạp lại cài đặt từ tài khoản (`TGStorageLoadSettingsAction`).

## 8. Tệp

| Tôi gọi là | Trong mã tên là | ĐỪNG gọi là |
|---|---|---|
| **Tệp `.cg`** — định dạng riêng của app | `TG_FORMAT_CODE = "cg"` trong `TGStream.java` | tệp tg |
| **Tệp `.tg`** — định dạng TuxGuitar thật, app mở được. Tên hiển thị **"TuxGuitar 2.0"** — **giữ đúng, đổi là sai sự thật** | `TGFileFormat("TuxGuitar 2.0", …)` | tệp cg |
| **Khôi phục bài đang soạn** — mở lại app thì bài trở lại chỗ cũ | `TGSessionRecoveryManager` | tự động lưu |

**"Khôi phục" không phải "tự động lưu".** App **không** tự ghi vào tệp của người
dùng. Nó giữ một bản nháp riêng trong thư mục của app; **sự tồn tại của tệp nháp
đó = còn việc chưa lưu**. Lưu thật thì tệp nháp bị xoá, nên mở lại **không** có
thông báo khôi phục — đó là đúng, không phải lỗi.

---

## 9. Mấy chữ có nghĩa chính xác trong dự án này

Không phải chuyện gọi tên, mà là chuyện **chữ này nghĩa hẹp hơn tiếng Việt
thường ngày**. Dùng lỏng là nhận kết quả sai.

| Chữ | Trong dự án này nghĩa là |
|---|---|
| **Mượt** | Dưới **16ms một khung hình** (60 khung/giây) khi đang phát nhạc. Tụt dưới là **lỗi**, không phải "tạm chấp nhận". Thứ gì chỉ cập nhật mỗi nốt một lần — ở nhịp độ 90 là hơn 600ms — là **không mượt**, dù nốt ngắn nhìn có vẻ ổn |
| **Xong** | Đã dựng **và** đã cài lên máy thật **và** đã chạm thử **và** đã tự xem ảnh chụp. "Build thành công" **không** phải xong. "Agent báo xong" **không** phải xong |
| **Đã kiểm chứng** | Có bằng chứng **tươi**, tự tay lấy. Lời trong commit **không** phải bằng chứng — đã có lần commit ghi "mọi kích thước đi qua `dp()`" trong khi cơ chế đó là mã chết |
| **Lỗi câm** | Build xanh, không log gì, chỉ cầm máy bấm hoặc xem ảnh chụp mới thấy. Dự án này dính nhiều lần — nên không được kết luận từ mã nguồn một mình |
| **Đang bàn** | Chủ dự án nêu ý tưởng để **hỏi ý Claude**, chưa giao việc. Claude phải **nói rõ làm hay chưa làm và vì sao**, trước khi mở Agent. "Chưa làm bây giờ" là một quyết định hợp lệ |

---

## Cách bồi thêm vào file này

Hễ chủ dự án và Claude gọi lệch một thứ và **hậu quả là sửa sai chỗ hoặc phải làm
lại**, thêm một dòng ngay, đánh dấu ✱, kèm một câu kể sự cố. Không gộp dòng cũ,
không sửa chữ của dòng cũ — dòng cũ là vật chứng.

Chưa gây thiệt hại mà thấy dễ lẫn thì vẫn thêm được, nhưng **không** đánh dấu ✱.
