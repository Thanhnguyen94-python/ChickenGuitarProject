# ORIENT — bản đồ địa hình ChickenGuitar

**Đọc file này TRƯỚC khi grep.** Nó tồn tại để một Agent khởi động nguội không
phải dò lại 1.250 file / 150.000 dòng mỗi lần. Nếu bạn vừa tốn 5 lượt grep để
tìm một thứ, thứ đó thiếu ở đây — **thêm vào** trước khi đóng việc.

File này nói **ở đâu** và **bẫy gì**. Nó không nói việc gì cần làm (→ `TASKS.md`)
và không nói luật làm việc (→ `CLAUDE.md`).

---

## 1. Hai nửa của dự án

| | Đường dẫn | Nội dung |
|---|---|---|
**Lõi** | `common/ChickenGuitar-lib/src/main/java/app/chickenguitar/` | Mô hình nhạc, bố cục, vẽ bản nhạc, hệ lệnh. Thuần Java, **không** biết gì về Android |
**Vỏ Android** | `android/ChickenGuitar-android/src/app/chickenguitar/android/` | View, cử chỉ, hộp thoại, chế độ, đăng ký lệnh |

Các module còn lại là bộ đọc/ghi định dạng (`gtp`, `gpx`, `ptb`, `ascii`,
`lilypond`, `pdf`) và âm thanh (`midi`, `gervill`). Ít khi phải đụng.

**Quy tắc:** logic thuần (nhạc lý, toạ độ, dò điểm chạm) thuộc `lib` để test
được và để dùng lại khi có nền tảng khác. Mọi thứ cần `Context` hay `Canvas`
thuộc Android.

## 2. Hệ lệnh — xương sống của app

207 lệnh. **Mọi** thay đổi lên bản nhạc đi qua đây, không có đường nào khác.

- `common/.../action/TGActionManager.java` — `execute(id, context)`
- `android/.../action/installer/TGActionInstaller.java` — `installAction()`
- `android/.../action/installer/TGActionConfigMap.java` — `map()` + các cờ

**BẪY 1 — phải đăng ký ở CẢ HAI chỗ.** Thiếu `TGActionConfigMap` thì lệnh chạy
nhưng không có hoàn tác, không cập nhật giao diện, **không bị chặn theo chế độ**.
Thiếu `TGActionInstaller` thì im lặng không làm gì. Lỗi câm, không log.

**BẪY 2 — `TGActionProcessor.process()` chạy KHÔNG đồng bộ.** Việc làm sau phải
đặt trong `setOnFinish()`. Viết thẳng dòng dưới là đọc phải trạng thái cũ.

**BẪY 3 — chuỗi uỷ quyền.** Rất nhiều lệnh không tự sửa mô hình mà gọi tiếp lệnh
khác: `TGSetQuarterDurationAction` → `TGSetDurationAction`,
`TGCleanMeasureListAction` → `TGCleanMeasureAction`, `TGSetTrackNameAction` →
`TGSetTrackInfoAction`, `TGSetNoteFretNumberAction` → `TGChangeNoteAction`.
**Lệnh ngoài thường KHÔNG mang cờ, lệnh trong mới mang.** Đừng kết luận "lệnh
này lọt cổng" khi mới xem lớp ngoài.

### Các cờ trong TGActionConfigMap

| Cờ | Nghĩa |
|---|---|
`LOCKABLE` | Khoá khi đang có việc khác chạy
`DISABLE_ON_PLAY` | Tắt khi đang phát nhạc
`SYNC_THREAD` | Phải chạy trên luồng giao diện
`EDITS_SONG` | Sửa bản nhạc nhưng **không** tự gắn bộ hoàn tác (Undo/Redo, Clear, DropNote)
`READ_ONLY_SAFE` | **Cố ý** cho phép ở chế độ chỉ đọc (tắt tiếng / solo bè — đó là thao tác tập đàn)

**BẪY 21 — `UNDOABLE_MEASURE_GENERIC` chỉ chụp ĐÚNG MỘT ô nhịp**, cái ở
`ATTRIBUTE_MEASURE`. Lệnh nào sửa nhiều ô nhịp cùng lúc (vùng chọn của T35/T36,
một `TGNoteRange` vắt qua nhiều ô) mà mang cờ này thì hoàn tác **trả lại thiếu**
— không báo lỗi, chỉ mất nhạc. Dùng `UNDOABLE_SONG_GENERIC` (sao cả bài, đúng
cái lệnh dán ô nhịp đang dùng) hoặc `TGUndoableNoteRangeController`.
Hệ quả thứ hai: **đừng gọi lồng** một lệnh đã có bộ hoàn tác vào trong một lệnh
khác cũng có bộ hoàn tác — một thao tác sẽ sinh hai bước hoàn tác.

`documentModifier` = `!READ_ONLY_SAFE && (có bộ hoàn tác || EDITS_SONG)`.
Đây là thứ sinh ra danh sách chặn của chế độ. **Không có danh sách liệt kê nào.**

## 3. Chế độ — cổng quyết định quyền sửa

`android/.../mode/` — `TGAppMode`, `TGModeManager`, `TGModeSwitchView`,
`TGModeListener`. Cổng chặn: `android/.../action/listener/mode/TGModeEditGateInterceptor.java`

Ba chế độ: **Xem** (mặc định mọi lần mở app, không nhớ chế độ cũ) · **Soạn** · **Phát**.

Ba chế độ **nhìn khác hẳn nhau** từ T24b: Phát ẩn hẳn thanh công cụ sửa
(`R.id.toolbar_edit_actions`), hiện `view/play/TGPlayDeckView` (từ T31: dòng khoá +
dòng vị trí, thanh trượt tốc độ, 5 nút **A · Dừng · Phát · B · Nhịp**),
và **khoá hết cử chỉ trên bản nhạc** (`TGSongView.onTouchEvent` trả về sớm).
Đèn rọi (làm tối ngoài chỗ đang phát) **nay là tuỳ chọn, mặc định TẮT**
(`TGViewOptionsPrefs.KEY_PLAY_SPOTLIGHT`).
Bấm phát ở chế độ Xem thì **tự vào Phát** (`TGTransport.play()`); ở Soạn thì không.

**Chú ý khi ngắm toạ độ bằng adb:** chip chế độ nằm **cao hơn 48dp (~84px)** khi ở
chế độ Phát, vì thanh công cụ sửa đã ẩn. Chụp lại trước mỗi lần chạm.

`TGModeManager` là **chỗ duy nhất** trả lời "có được sửa không":

| Hàm | Trả lời |
|---|---|
`canEdit()` | Chỉ Soạn
`canPointAtScore()` | Chạm đưa con trỏ — không ở Phát, không khi bật phối cảnh
`isPerspectiveAllowed()` | Xem **và Phát** — chỉ Soạn mới ép phẳng (T31 sửa lại T24)
`requireEditable(ctx)` | false **và đã báo cho người dùng** (chip nháy)
`reset()` | Gọi từ `TGActivity.onCreate`

Chặn hai lớp: interceptor ở tầng lệnh (không đi vòng được) + từng cử chỉ hỏi
trước để dừng sớm. Thêm cử chỉ sửa mới thì **hỏi `TGModeManager` trước**.

**Đã biết còn hở:** nhóm `TGOpen*DialogAction` không bị chặn → ở Xem vẫn mở được
hộp thoại sửa, điền xong bấm OK mới bị từ chối. Đường cùng vô ích.

## 4. Tầng vẽ — chỗ dễ giết hiệu năng nhất

```
TGSongView.onDraw          ← TĂNG TỐC PHẦN CỨNG. Biến đổi toàn màn ĐẶT Ở ĐÂY
  └ TGSongViewLayoutPainter ← Canvas PHẦN MỀM, giữ ảnh đệm cả bản nhạc
      └ TGLayout (lib)       ← bố cục + vẽ nốt
```

**BẪY 4 — đặt sai tầng thì chậm 20 lần.** Phối cảnh đặt ở tầng ảnh đệm: **40,5ms**
mỗi khung. Chuyển lên `TGSongView.onDraw`: **2,0ms**. Đo thật, không phỏng đoán.

**BẪY 5 — `redraw()` vẽ lại từ ảnh đệm CŨ.** Đổi nội dung xong phải
`refreshLayoutPainter()` / `refreshBuffer()`. Bộ cập nhật `UPDATE_MEASURE_CTL`
gọi `updateMeasures()` nhưng **không** dọn ảnh đệm.

**BẪY 6 — ngược lại, đừng `refreshBuffer` trong `setOnFinish` của nhánh mở hộp
thoại.** Hộp thoại lõi tự vẽ lại sau khi OK; lời gọi của bạn chạy trước nên vẽ
lại trạng thái cũ.

**BẪY 4b — `PATH_FILL` tô bằng màu NỀN, không phải màu VIỀN.**
`TGPainterImpl.closePath()`: nhánh `PATH_DRAW` dùng `foreground`, nhánh
`PATH_FILL` dùng `background`. Chỉ gọi `setForeground` rồi tô đặc là **vẽ ra
màu trắng của nền bản nhạc — vô hình**, build vẫn chạy, không log gì. Đã dính
ở nốt mờ kéo thả (T23). Mọi chỗ vẽ của engine đều `setBackground` trước khi tô
đặc; đừng quên.

**BẪY 22 — toạ độ ô nhịp chỉ được tính lại khi ẢNH ĐỆM được vẽ lại.**
`measure.setPosX/setPosY` chỉ chạy trong `TGLayout*.paintMeasures`, mà
`TGSongViewLayoutPainter.paint()` **chỉ gọi `paintSong` khi `refreshBuffer`
đang bật**. Hệ quả: `layout.loadStyles(scale)` đổi mức phóng xong thì
`measure.getPosX()` vẫn là toạ độ của **mức phóng CŨ** cho tới khi có ai đó xin
vẽ lại ảnh đệm. Ai tính giá trị cuộn từ `getPosX()` ngay sau khi đổi mức phóng
sẽ trừ nhầm đúng bằng tỷ lệ phóng — đo trên máy ở T38: phóng nhỏ một nửa thì
bản nhạc nhảy đi **đúng hai ô nhịp**, build xanh, không log gì. Phải đợi
`updateTablature()` (gọi `updateSong()`) **và** gọi `refreshBuffer()`.

**Phóng to / cuộn hai ngón giữ nguyên khung nhìn (T38):** trước khi bắn lệnh
`action.view.layout-set-scale`, `TGSongView.captureViewportAnchor()` ghi lại số
bè + số ô nhịp ở mép khung nhìn; `TGSongViewController.scale()` bật cờ
`layoutReloaded`, `updateTablature()` chuyển nó thành `viewportRestorePending`,
và vòng vẽ `consumeViewportRestore()` rồi `scrollToAnchor(measure, area)`
(T41 việc 2 đổi từ `moveScrollTo(…, force=true)` sang đường riêng này, xem BẪY 27).
Lần vẽ đó **nuốt** `caret.hasChanges()` — nếu không thì lệnh phóng (mang cờ
`UPDATE_SONG_CTL` → `TGCaret.moveTo` → `setChanges(true)`) sẽ kéo màn hình về
con trỏ. Cờ chỉ được đặt trong `scale()`, nên con trỏ do người dùng dịch thật
vẫn kéo màn hình chạy theo như cũ.

**BẪY 27 — ĐÃ HẾT (T41 việc 2, 22/11, `5886c06`).** Cái neo khung nhìn của T38
chỉ lưu **số ô nhịp**, nên phục hồi xong nó chỉ đưa **đầu ô nhịp** về mép và **mất
phần đã cuộn VÀO TRONG ô nhịp đó** — sai số tối đa một bề rộng ô nhịp, đo trên máy
là **591 px** trong một cú phóng to. Phóng nhỏ ô nhịp hẹp nên không ai thấy.

Cách chữa đã làm: `captureViewportAnchor()` ghi thêm **TỶ LỆ** `−posX/width` và
`−posY/ts.getSize()` (tỷ lệ không phụ thuộc mức phóng nên sống được qua lần nạp lại
bố cục; **tỷ lệ được phép ÂM** — ở đầu bài ô nhịp 1 bắt đầu tại lề đầu dòng, tỷ lệ
âm đó đưa nó về lại đúng cái lề ấy, kẹp vào `[0;1]` là hỏng). Phục hồi đi **đường
riêng** `TGSongView.scrollToAnchor()`, **không** dùng `moveScrollTo` — tham số `force`
của `moveScrollTo` theo đó thành code chết và đã bị xoá. `scrollToAnchor` **luôn trả
`true`** kể cả khi giá trị cuộn không đổi: vòng vẽ dựa vào đó để nuốt
`caret.hasChanges()` của đúng lần vẽ ấy, trả `false` là bị ném về con trỏ.

**BẪY 28 — ĐÃ HẾT (T41 việc 4, 22/11, `05b8b33`).** "Ô vuông đen nhỏ ở mép trên
khi đang phát" không phải rác ảnh đệm: đó là **dấu đoạn lặp A/B**.
`TGMeasureImpl.paintLoopMarker` tô một hình vuông đặc ở
`TGTrackSpacing.POSITION_LOOP_MARKER` (sát mép trên ô nhịp), màu lấy từ
`TGSongViewStyles.kt` nơi `loopSMarkerColor = loopEMarkerColor = (0,0,0)` — đen,
thừa kế từ TuxGuitar máy tính. Nay đầu A là **xanh (102,187,106)** và đầu B là
**cam (255,179,0)**, hai màu khác nhau nên đọc ra được đâu là chỗ mở đoạn lặp,
đâu là chỗ đóng.

Dấu này **chỉ hiện khi `pm.isLoop()`** (sau khi người dùng kéo thanh A/B của
T31b) và **không phụ thuộc chế độ** — đổi sang chế độ Xem mà nó vẫn còn thì đúng
là nó. Đó vẫn là cách phân biệt chắc chắn nó với mọi thứ của chế độ Phát.

**BẪY 29 — ĐÃ HẾT (T41 việc 3, 22/11, `9e2b244`).** Lưới công cụ nhấn-giữ chạy
lệnh bằng `TGActionManager.execute(name)`, **không truyền thuộc tính nào**. Mà
`TGActionContextFactoryImpl` đã điền sẵn mọi thuộc tính theo **con trỏ hiện tại**
(kể cả `ATTRIBUTE_VELOCITY = caret.getVelocity()`). Nên mọi ô của lưới cần một
**giá trị** mới có nghĩa thì đang **đặt lại đúng giá trị cũ — tức không làm gì,
im lặng**. Đã dính cả 8 ô cường độ `ppp…fff`.

Nay `GridMenuItem` mang thêm một **túi thuộc tính** và một **khoá riêng** cho mục
"Gần đây"; `performActualAction` dựng `createActionContext()`, đổ thuộc tính vào
rồi `execute(name, context)`. **Thêm ô mới cần một giá trị thì dùng
`GridMenuItem.withAttribute(...)`**, đừng thêm `new GridMenuItem(...)` trơn rồi
tưởng lệnh tự biết giá trị. Đã soi hết lưới: **không còn ô nào khác cùng bệnh** —
các lệnh khác chỉ đọc thuộc tính kiểu "đối tượng đang trỏ tới" hoặc tự mang hằng
số `VALUE` của mình.

**BẪY 31 — mười mục công cụ của NGĂN KÉO là code chết, không có đường vào.**
`TGMainDrawerToolsListAdapter` dựng đủ mười mục (Sửa · Xem · Bài nhạc · Bè ·
Ô nhịp · Phách · Trường độ · **Cường độ** · Hiệu ứng · Điều khiển) và
`TGMainDrawer.attachListeners()` có gọi `attachListeners()` cho nó, **nhưng
không ai gọi `fillListView` cho nó** — `fillListView` chỉ được gọi cho danh sách
tệp. Tab `R.id.main_drawer_tools_tab` trong `view_main_drawer.xml` đã bị thay
bằng trang **quản lý tài khoản** ("Tài khoản"). Nên `TGVelocityMenu`,
`TGEditMenu`, `TGViewMenu`, `TGCompositionMenu`, `TGTrackMenu`, `TGMeasureMenu`,
`TGBeatMenu`, `TGDurationMenu`, `TGEffectMenu`, `TGTransportMenu` **không mở
được từ giao diện**. Hậu quả đắt nhất: `TGVelocityMenu` là **chỗ duy nhất của
app hiển thị cường độ đang chọn**, nên cường độ hiện là giá trị đặt được mà
không đọc lại được. Đừng viết phép thử nào dựa vào "mở Ngăn kéo → mục cường độ";
sổ nhiệm vụ đã từng chỉ sai đường đó.

**Hết MỘT PHẦN từ T43 (23/11):** ba thứ thuộc về **bè** đã có cửa vào mới, nằm
trong **hộp thoại Quản lý bè** chứ không dựng lại tab cũ — chạm vào một hàng bè
mở ra trang "Cài đặt bè" (Nhạc cụ · Lên dây hoặc Số dòng · Tên · Nhân đôi bè),
và hàng bè có thêm nút **Solo**. Mười `TG*Menu` **vẫn là mã chết**, và
`TGVelocityMenu` vẫn là chỗ duy nhất hiện cường độ đang chọn — **phần đó chưa
sửa**.

**BẪY 32 — chạm vào CON SỐ trên tab dễ trượt lên một dây, và khi đó mọi lệnh
làm việc trên nốt ÂM THẦM không làm gì.** Khoảng cách dây ở mức phóng mặc định
trên Galaxy Tab là ~31px; chạm cao hơn tâm con số chừng 18px là con trỏ nhảy lên
dây trên. Lúc đó `TGCaret.getSelectedNote()` trả **null** → `createActionContext`
đặt `ATTRIBUTE_NOTE_RANGE = TGNoteRange.empty()` → mọi lệnh đọc `NOTE_RANGE`
(cường độ, rung dây, thăng/giáng nửa cung, luyến, ngắt tiếng…) **thoát ra mà
không làm gì, không báo gì**. Nhìn từ ngoài y hệt "lệnh hỏng". Đã mất một lượt
dài ở T41 việc 3 vì nó: ba ô cường độ được bấm đúng mà bản xuất MIDI vẫn ra
velocity cũ, chỉ vì con trỏ đang ở dây 3 trong khi nốt nằm ở dây 4.
Cách đo lại cho chắc: chạm **hơi THẤP hơn** tâm con số một chút, và nếu nghi ngờ
thì thử vài giá trị y cách nhau ~15px. (Đây cũng là một ví dụ nữa của
"trả lời không làm được cũng phải nhìn thấy được" trong `CLAUDE.md`.)

**BẪY 33 — bản DEBUG không còn chặn "3 lần lưu mỗi ngày", nên ĐỪNG dùng bản
debug để kiểm thử chính cái giới hạn đó.** Từ T42, `SaveLimitManager` có một
đường tránh `if (BuildConfig.DEBUG) return true` trong `canSaveNonPremium()` và
một `if (BuildConfig.DEBUG) return` trong `incrementSaveCount()`. Hệ quả cần nhớ:
bấm Lưu bao nhiêu lần trên bản debug cũng **không bao giờ** thấy hộp thoại
"Hết lượt lưu trong ngày", và bộ đếm
`/data/data/com.jay.chickenguitar/shared_prefs/save_limit.xml` **không hề đổi**
(đọc bằng `adb shell run-as com.jay.chickenguitar cat …`). Đó là cố ý, không
phải hỏng. Muốn nhìn thấy hộp thoại thì phải đọc mã hoặc tạm đảo điều kiện tại
chỗ, **đừng dựng bản release để xem**.

Hai điều liên quan, cùng ghi ở đây cho khỏi phải dò lại:

- Cả hai lệnh `action.storage.save-document` và `action.storage.save-document-as`
  (`TGSaveDocumentAction` / `TGSaveDocumentAsAction`) đều hỏi **cùng một**
  `SaveLimitManager`. Sửa ở manager là sửa cả hai; sửa ở một action là lệch.
- Module thư viện `ChickenGuitar-android` **nay đã có `BuildConfig`**
  (`buildFeatures.buildConfig true`, T42) — câu "module library không có
  BuildConfig" trong các ghi chép cũ đã hết đúng. Vì nó là project dependency
  của `:apk`, Gradle lấy đúng biến thể: `:apk` debug kéo thư viện debug
  (`DEBUG=true`), `:apk` release kéo thư viện release (`DEBUG=false`).

**BẪY 34 — một `style="?attr/..."` KHÔNG ĐƯỢC GÁN trong theme thì bằng KHÔNG CÓ,
và nếu layout trông cậy vào nó để lấy `layout_width` thì APP CHẾT.**
`res/values/attrs.xml` khai báo `channelListItemStyle`, `channelListItemTextViewStyle`,
`channelListItemImageButtonStyle`, `channelListItemDividerStyle` — **không theme
nào gán giá trị cho cả bốn**. Ba cái đầu vô hại vì view có kích thước viết thẳng
trong XML; cái thứ tư thì `<View style="?attr/channelListItemDividerStyle">` không
có `layout_width` nào khác →
`UnsupportedOperationException: You must supply a layout_width attribute`
→ **chết app** ngay khi mở trang danh sách kênh. Lỗi nằm im từ lâu vì trang đó
mất đường vào cùng với 10 trình đơn Ngăn kéo (BẪY 31). Đã sửa ở T43 bằng cách
viết thẳng `layout_width`/`layout_height` vào view đó.
Cách bắt lại kiểu lỗi này rẻ: `grep '?attr/' res/layout` ra tên style nào thì
`grep` tên đó trong `res/values*/` xem có dòng **gán** không, không có thì style
đó là rỗng.

**Đã soi hết một lượt ở T54 (23/11).** Mười style là rỗng:
`browserSaveImageButtonStyle` · `browserCollectionsDlgImageButtonSubmitStyle` ·
`browserCollectionsDlgImageButtonDeleteStyle` · `browserElementIconStyle` ·
`browserElementNameStyle` · `channelListStyle` · `channelListItemStyle` ·
`channelListItemTextViewStyle` · `channelListItemDividerStyle` ·
`buttonBarButtonStyle` (cái cuối **không** rỗng thật — AppCompat gán sẵn).
Nhóm `tabKeyBoard*` thì **có** gán, đừng lo.

Trong mười cái đó, chỉ chỗ nào view **không có `layout_width` viết thẳng** mới
chết. Ba chỗ như vậy, và **không chỗ nào ở trang danh sách kênh** —
`view_channel_list_item.xml` nay đã an toàn cả bốn view. Ba chỗ thật là màn
duyệt file trong app: `view_browser.xml` (`browser_save_button`),
`view_browser_collections_dialog.xml` (`browser_collections_dlg_add_button`),
`view_browser_collections_item.xml` (`browser_collections_item_icon`). **Đã chữa
ở T54** bằng cách viết thẳng 48dp + `src` + `tint`. `view_browser_element.xml`
có hai style rỗng không kích thước nhưng **không** chết: cha nó là `TableRow`,
mà `TableRow` tự cấp `LayoutParams` mặc định.

**Hai hậu quả phụ của style rỗng, dễ quên:** (1) style còn là chỗ lẽ ra cấp
`android:src`, nên nút không chỉ sai kích thước mà còn **vô hình**; (2) lỗi này
chết **lúc thổi layout**, không phụ thuộc view có `visibility=GONE` hay không —
nên đừng kết luận "view đó đang ẩn nên không sao".

**BẪY 35 — cửa sổ nổi của Samsung ĂN MẤT cú chạm vào góc trên phải của app.**
Mở app bằng Intent (BẪY 30) thì app ra ở **cửa sổ nổi**; bấm nút phóng to thì nó
chiếm cả màn hình nhưng **vẫn là freeform**, và thanh điều khiển cửa sổ (thu nhỏ ·
khôi phục · đóng) **vô hình mà vẫn nhận chạm** ở dải trên cùng bên phải — đúng
chỗ nút OK / nút cài đặt trên thanh tác vụ của các trang fragment. Đã mất hai lượt
ở T43: `input tap 2171 55` không mở trang danh sách kênh mà **thu nhỏ rồi đóng app**,
mất cả bài đang mở.
Cách chữa đã dùng, chạy được: **đừng phóng to, hãy RESIZE tác vụ** để chừa dải
cho thanh cửa sổ:
```
TID=$(adb -s $DEV shell am stack list | grep chickenguitar | sed -E 's/.*taskId=([0-9]+).*/\1/')
adb -s $DEV shell am task resize $TID 0 110 2304 1440
```
Khi đó thanh cửa sổ nằm **trên** app chứ không đè lên, và thanh tác vụ của app
tụt xuống `y ≈ 235` (thay vì 55). `am start --windowingMode 1`,
`am stack remove`, `am stack move-task … 2 true` đều **không** kéo được tác vụ ra
khỏi freeform — đừng mất thời gian thử lại.

**BẪY 36 — bản DEBUG coi như ĐÃ CÓ PREMIUM, nên đừng dùng nó để kiểm cổng Premium
hay để xem quảng cáo.** Từ T43, `PremiumStatusRepository.isPremium` phát ra một
flow hằng `true` khi `BuildConfig.DEBUG`. Hệ quả: mọi hộp thoại **không còn nạp
banner**, `AdManager` thoát sớm ở mọi đường, và `TGOpenDocumentAction` mở file
thẳng không chèn quảng cáo. Cố ý, không phải hỏng. `isPremiumPurchased` **không**
bị nới (giới hạn lưu đã có đường riêng của T42).

Kèm theo, sửa luôn một hiểu nhầm đã chép qua hai tài liệu: **năm hộp thoại
"bị chặn vì chưa Premium" trong bảng của T42 thật ra KHÔNG bị chặn.**
`TGTrackManagerDialogController`, `TGLyricsDialogController`, `TGTextDialogController`,
`TGViewOptionsDialogController`, `TGMeasurePasteDialogController` chỉ hỏi
`isPremium()` để quyết định **có nạp banner hay không**, không có `return` nào.
Chỗ duy nhất thật sự đi qua cổng Premium là `TGStorageLoadSettingsAction`
(`requirePremiumFeature`), và `TGOpenDocumentAction` thì chỉ chèn quảng cáo
xen giữa (BẪY 11).

**BẪY 16 — `measure.getPosX()/getPosY()` ĐÃ LÀ toạ độ trên MÀN HÌNH**, không phải
toạ độ tuyệt đối trong bản nhạc: lớp vẽ trừ sẵn giá trị cuộn lúc đặt vị trí (xem
`moveScrollTo`, nó so thẳng `mX` với bề rộng khung nhìn). Trừ thêm giá trị cuộn một
lần nữa là hình vẽ lệch đúng bằng giá trị cuộn — ở đầu bài cuộn = 0 nên trông vẫn
đúng, chỉ lộ ra khi bắt đầu phát. Đã dính ở đèn rọi chế độ Phát (T24b).

**BẪY 20 — `TGHitTester.findMeasure()` KHÔNG từ chối theo y.** Nó trả về ô nhịp
*gần nhất*, nên một điểm giữa khoảng trắng trang giấy vẫn cho ra một ô nhịp hợp
lệ. Dùng thẳng nó để trả lời "cú chạm này có trúng bản nhạc không" là nhận
"trúng" ở khắp màn hình. Hỏi `isInsideStaffArea(x, y)` (T35) cho câu hỏi đó.

**BẪY 4c — `UIPainter.addCircle(x, y, w)` nhận TÂM hình tròn**, không phải góc
trái trên. Vài chỗ gọi đang trừ đi nửa kích thước nên hình lệch nửa đường kính.

**Hệ toạ độ khi vẽ chồng lên bản nhạc:** `TGHitTester`, `TGCaret.paintCaret` và
`TGNoteDragController` đều dùng **toạ độ của `TGSongView`** (đã gồm cuộn + phóng).
`TGSongView` nằm trong `main_body`, mà `main_body` bắt đầu **dưới thanh công cụ**
— trên Galaxy Tab là `y_màn_hình − 195px`. Lấy toạ độ từ `screencap` mà quên trừ
là lệch đúng 195px rồi tưởng code sai.

**BẪY 17 — `TGTransportCache.getPlayBeat()` KHÔNG an toàn đa luồng.** Nó **sửa**
trạng thái chung (`playBeat`, `playMeasure`…) và được gọi từ **cả** luồng transport
(`updatePlayMode`) **lẫn** luồng giao diện (mỗi khung hình, trong `paintTablaturePlayMode`).
Thêm một lời gọi nữa từ luồng giao diện là lòi ra ngay:
`NullPointerException: TGBeat.countVoices() on a null object` ở
`TGMeasureManager.getMinimumDuration` → hiện hộp thoại "Error" giữa lúc phát nhạc.
**Đây là lỗi đua nhau CÓ SẴN, chưa sửa.** Ai cần ô nhịp/nốt đang phát lúc vẽ thì
**dùng lại giá trị `paintTablaturePlayMode` vừa lấy**, đừng hỏi lại cache.

**Nợ hiệu năng đã biết:** cuộn bản nhạc tốn **19–20ms/khung** (mốc dự án 16ms).
Gốc: mỗi bước cuộn vẽ lại ảnh đệm cả bản nhạc bằng Canvas phần mềm. Đó là T7c.

### Lời bài hát — ở đâu, và hai bẫy của nó (T56, 23/11)

| Thứ | Ở đâu |
|---|---|
Vẽ lời theo từng nốt | `graphics/control/TGLyricImpl.paintCurrentNoteBeats` |
Cắt lời thành từ | `song/models/TGLyric.getLyricBeats()` (tách theo dấu cách), `TGLyricImpl` **nhớ lại** kết quả |
Gán từ cho ô nhịp | `TGLyricImpl.setCurrentMeasure` (lúc VẼ) và `TGLyricImpl.assignBeatIndexes` (lúc TÍNH BỀ RỘNG) — cả hai dùng chung `countMeaningfulBeats` |
Chừa chỗ cho chữ | `TGMeasureImpl.calculateLyricQuarterSpacing` + `applyLyricWidthsInCompactMode` |
Phông | `lyricFont` trong `TGSongViewStyles.kt` (`sans-serif 8f`), nhân `fontScale` trong `TGResources.initFonts` |

**BẪY 45 — tầng bố cục KHÔNG có `UIPainter`, nên không đo được chữ bằng
`painter.getFMWidth`.** `TGMeasureImpl.create()` (tính bề rộng) chạy từ
`TGLayout.updateMeasures`, hoàn toàn ngoài lúc vẽ; painter chỉ tồn tại bên trong
`paintSong`. Ai cần bề rộng chữ ở tầng bố cục phải đi qua
`UIResourceFactory.getFontWidth(font, text)` (thêm ở T56) — và bản Android của
nó phải dựng `Paint` **y hệt** `TGPainterImpl.setFont`, nếu không con số chừa chỗ
lệch khỏi chữ thật và lỗi quay lại dưới dạng khác. Đây cũng là lý do
`TGChordImpl.updateName` chỉ đo được tên hợp âm **lúc vẽ**, nên bề rộng ô nhịp
cho hợp âm phải tính bằng công thức hình học chứ không đo chữ.

**BẪY 46 — ở chế độ thường, KHÔNG nới được bề rộng của một beat riêng lẻ.**
`TGMeasureImpl.updateComponents` đặt `beat.setPosX` từ
`getDisplayPosition(beat.getStart(), quarterWidth)` — vị trí là một **hàm của
trường độ**, nên `beat.setWidth()` ở đó không dời được gì. Muốn một beat có thêm
chỗ thì phải nâng `quarterSpacing` của **cả ô nhịp** (rồi
`header.notifyQuarterSpacing`). Hợp âm đã làm đúng kiểu đó từ trước; lời bài hát
nay đi cùng đường. Chỉ **chế độ gọn** (`DISPLAY_COMPACT`) mới xếp beat liên tiếp
theo `getMinimumWidth()` và nới thẳng từng beat được.

Hệ quả khi đi kiểm: `quarterSpacing` nằm ở **header của từng ô nhịp**, không phải
một giá trị chung cả bài — nên chỉ ô nhịp nào thật sự mang từ dài mới nở ra, và
bài **không có lời** không đổi một pixel nào (đã đối chiếu pixel ở T56).

**BẪY 47 — một view ĐÈ LÊN mà không chiếm chỗ bố cục thì vùng vẽ vẫn khai là
nó nhìn thấy hết, và mọi phép cuộn sẽ tin lời khai đó.** `TGPlayDeckView` đặt
`layout_gravity=bottom` trong `main_body`, cố ý không ăn chỗ của bản nhạc —
nhưng `TGSongView` vẫn đưa **cả chiều cao view** cho `updateScroll`,
`moveScrollTo`, `moveScrollToCenter`. Hậu quả đo trên máy (T55, 24/11): ở chế độ
Phát bố cục dọc, hệ thống đang phát được ghim vào giữa **cả view** nên nửa dưới
của nó (hàng tab + hàng lời) nằm sau bảng; và vì `maximum` cuộn Y không cộng
phần bị che nên **hệ thống cuối bài không bao giờ kéo lên khỏi bảng được**.

Cách chữa đã làm: `TGSongView.getPlayDeckInset()` hỏi bảng bằng `getTop()` (hai
view là con của cùng `main_body` nên cùng hệ toạ độ — **đúng cơ chế T41 việc 1**,
không phải cơ chế thứ hai), rồi `unobstructedArea(area)` trả về khung nhìn đã
trừ phần bị che và **đưa cho cả `updateScroll`** — một chỗ sửa, cả hai bệnh hết.
Không cộng `translationY` (bảng trượt 260ms lúc vào/ra Phát, cộng vào là giá trị
cuộn giật theo cả cú trượt), và che quá nửa khung nhìn thì **thôi, để nguyên**.

Luật rút ra, áp cho mọi lớp phủ sau này (bàn phím số, thanh công cụ nổi, bảng
chọn): **thứ gì đè lên bản nhạc mà không chiếm chỗ bố cục thì phải tự khai phần
nó che, và mọi phép tính "có nằm trong khung nhìn không" phải hỏi khung nhìn đã
trừ.** Dấu hiệu nhận ra bệnh: nội dung đúng chỗ về mặt bố cục nhưng người dùng
vẫn không thấy, và cuộn hết cỡ cũng không lôi nó ra được.

**Hai bố cục, hai hành vi ngắt dòng, đừng kết luận từ một cái.**
`TGLayoutHorizontal` xếp **tất cả** ô nhịp trên MỘT dòng rồi cuộn ngang — ở đó
không bao giờ thấy ngắt dòng. Chỉ `TGLayoutVertical` mới ngắt dòng
(`getTempLines`). Nút đổi giữa hai cái là `action_toggle_layout` trên thanh công
cụ. Mất một lượt ở T56 vì tưởng đang ở bố cục dọc.

Phối cảnh: `view/tablature/TGDepthRenderer.java` (`Matrix.setPolyToPoly`),
tuỳ chọn ở `view/dialog/viewoptions/TGDepthPrefs.java`. Vẽ ở **Xem và Phát**;
Soạn thì phẳng (toạ độ chạm phải chính xác khi sửa).

**Đã biết, chưa sửa:** bật đèn rọi CÙNG LÚC với phối cảnh thì dải tối lệch khỏi
chỗ đang phát — dải tối tính theo toạ độ CHƯA bóp méo, còn bản nhạc thì đã bóp.
Cả hai mặc định không cùng bật nên chưa ai thấy.

## 4b. Tốc độ và đoạn lặp — ĐÃ CÓ SẴN TRONG ENGINE, đừng viết lại

`MidiPlayerMode` (lib, `player/base/`) giữ **tất cả**: `simplePercent` (tốc độ %),
`loop`, `loopSHeader`, `loopEHeader`, và chế độ "trainer" tăng dần tốc độ mỗi vòng.
`MidiPlayer.addSequence()` dựng chuỗi MIDI theo các giá trị đó.

**BẪY 18 — chuỗi MIDI dựng MỘT LẦN lúc bấm phát.** Đổi tốc độ hay đoạn lặp giữa
chừng thì phải dựng lại chuỗi. **Không được gọi thẳng `MidiPlayer.play()` khi đang
chạy**: nó `stopSequencer()` ngay đầu, vòng lặp phát CŨ thấy sequencer đã dừng mà
`isRunning()` còn true nên hiểu là hết bài và tự `setRunning(false)` — nhạc tắt
hẳn. Đường đúng: `TGTransport.reapplyPlayerMode()` (tạm dừng → chờ 260ms cho vòng
cũ thoát → phát lại).

`TGTransport.getFocusMeasureNumber()` = ô nhịp đang vang lên (hoặc ô nhịp con trỏ
khi dừng), **tính từ tick của trình phát, KHÔNG hỏi `TGTransportCache`** — xem BẪY 17.

## 5. Mô hình nhạc — tab là bản gốc, score là dẫn xuất

`common/.../song/models/`

- `TGNote` giữ **`value` (= ngăn phím) + `string`**. **KHÔNG có trường cao độ.**
- Cao độ = `track.getString(n).getValue() + fret + track.getOffset()`
- `TGTrack`: `offset` (nhạc cụ chuyển điệu), `isPercussion()` (dải cao độ riêng),
  `MIN_STRINGS = 1` … `MAX_STRINGS = 25`
- **Không có 8va/ottava** ở bất kỳ đâu trong lõi (đã grep, rỗng)

**Hệ quả:** soạn trên khuông nhạc bắt buộc phải có bộ chọn cao độ → (dây, ngăn).
`TGHitTester.findStringAndFret()` hiện chọn **ngăn thấp nhất** — sinh thế bấm khó
đánh. Phải đổi sang chọn theo thế tay. Đó là T25.

Hỗ trợ: `common/.../graphics/control/TGHitTester.java` + `TGHitPoint.java` (dò
điểm chạm, logic thuần), `common/.../util/TGKeyScaleUtil.java` (giọng suy từ
`keySignature`; `TGScale` cũ rỗng, đừng dùng).

## 6. Nhập liệu cảm ứng

| Thứ | Đường dẫn |
|---|---|
Cử chỉ trên bản nhạc | `view/tablature/TGSongViewGestureDetector.java` |
Kéo nốt | `view/tablature/TGNoteDragController.java` |
Quét chọn hình chữ nhật | `view/tablature/TGMarqueeController.java` + `lib/.../TGScoreSelection.java` |
Thanh công cụ của vùng chọn | `view/tablature/TGSelectionToolbarView.java` (T36/T37) |
Lệnh làm việc trên vùng chọn | `action/impl/selection/` (di chuyển · xoá · nhân bản · thăng/giáng · trường độ) |
Vòng chọn nốt nửa cung tròn | `view/radial/` (`TGRadialNoteMenuView`, `TGNoteGlyph`, `TGRadialTheme`) |
Bàn phím số (đường lùi) | `view/keyboard/TGTabKeyboard.java` |
Bản điều khiển chế độ Phát | `view/play/TGPlayDeckView.java` |
Lưới công cụ (nhấn giữ) | `TGContextGridDialogController` |
Mọi thứ thuộc về **bè** | `view/dialog/track/` — `TGTrackManagerDialogController` (danh sách bè + nút Solo + trang "Cài đặt bè") và `TGTrackSheet` (khung chung cho Nhạc cụ · Lên dây · Số dòng, T43) |

Hướng đã chốt: **vòng chọn "đặt cái gì", bản nhạc chọn "đặt ở đâu".** Bàn phím
số giữ làm đường lùi, không phát triển thêm.

Hằng số vòng: `HANDLE_DP 30` · `RING_DP 128` · `ITEM_DP 25` · `RING2_DP 190` ·
`handleReach() 56dp` · `CHIP_RESERVE_DP 54`. **Vùng chạm phải khớp vùng loại trừ
cử chỉ hệ thống** — lệch là bị hệ thống ăn mất dải chạm.

**Một cú kéo MỘT NGÓN trên khuôn nhạc có BA kết cục** (T35, quyết định ở
`TGMarqueeController.begin()` — một chỗ duy nhất):

| Điểm đặt ngón | Kết cục |
|---|---|
Ngoài dải vẽ của ô nhịp (dưới bài, phải ô nhịp cuối) | cuộn bản nhạc, như trước T35
Trúng một nốt | cuộn — **chỗ để dành cho "kéo nốt để di chuyển"**, chưa làm
Vùng trống trong khuôn nhạc, ở chế độ **Soạn** | quét chọn hình chữ nhật

**Thanh công cụ vùng chọn có BA hàng nút, cùng một View, đổi tại chỗ** (T39):

| Hàng | Nút |
|---|---|
Chính | `Nhân bản · Di chuyển · Xoá · Thăng · Giáng · Trường độ` (6)
Trường độ | `Tròn · Trắng · Đen · Đơn · Kép · Chấm dôi · Quay lại` (7)
Đặt chỗ | `◀ Lùi · ▶ Tiến · [Chèn ô nhịp ⇄ Ghi đè] · ✓ Xong · ✕ Huỷ` (5)

**Bề rộng thanh tính theo hàng DÀI NHẤT (`MAX_COUNT = 7`) và KHÔNG đổi khi đổi
hàng**; hàng ít nút hơn thì căn giữa. Vì vậy **không còn `requestLayout` nào**
trong lớp đó — thanh không thể nhảy ngang dưới ngón tay đang giữ mũi tên (T37 đã
phải chữa đúng chuyện này). Bề rộng một ô `= min(56dp, (bề_rộng_cha − lề)/7)`,
sàn cứng 48dp; đo trên máy ở 360dp ra 48,57dp. **Thêm nút mới thì phải nâng
`MAX_COUNT` và đo lại ở 360dp**, đừng chỉ thêm vào mảng.

Hàng đặt chỗ **dùng chung cho Nhân bản và Di chuyển**; cờ `placeMove` quyết định
`commitPlacement()` chạy lệnh nào, và nhãn nút ✓ đổi theo (`Nhân bản`/`Di chuyển`)
vì bóng mờ của hai việc giống hệt nhau. Trong lúc đặt chỗ, trạng thái nằm ở
`TGMarqueeController` (`placing` / `placeDelta` / `placeInsert` / `placeMove`),
**chưa ghi gì vào bài hát** — nên Huỷ không phải hoàn tác gì. Bóng mờ nét đứt là
`destination`, dùng chung với bóng mờ của cú kéo di chuyển T36a.

**BẪY 23 — `TGMeasureManager.changeDuration` ÂM THẦM trả lại trường độ cũ.** Nó
gọi `validateDuration`; không vừa ô nhịp thì `copyFrom(oldDuration)` và **không
báo gì cho ai**. Hệ quả: ở một ô nhịp đã đầy, **mọi phép làm nốt DÀI thêm đều
không xảy ra** (làm ngắn lại thì chạy). Lệnh nào gọi hàm này phải **đếm số phách
thật sự đổi được** (so trường độ trước/sau) rồi báo ngược cho giao diện, nếu
không người dùng bấm xong thấy bản nhạc y nguyên mà không hiểu vì sao. Nằm im từ
T36b tới T39.

**QUYẾT ĐỊNH CỦA CHỦ DỰ ÁN (22/11/2026) — ĐỪNG BÀN LẠI.** Việc từ chối là **đúng
ý muốn**, không phải nợ cần chữa. Ở ô nhịp đã đầy, kéo dài một nốt chỉ làm được
nếu **ăn mất các nốt phía sau** — tức xoá nhạc người dùng không yêu cầu xoá. Nên
cách xử lý chính thức là **nháy đỏ từ chối** và giữ bản nhạc y nguyên. Không ai
được tự ý đổi sang "tự động nuốt phách sau" hay "tự động chèn ô nhịp" mà không
hỏi chủ dự án. Cái cần sửa ở BẪY 23 chỉ là **đừng im lặng**, không phải "hãy
làm cho bằng được".

**BẪY 24 — `TGSongManager.addNewMeasure(song, number)` chèn vào TRƯỚC ô nhịp số
`number`, và dời MỌI beat từ đó trở đi** (`moveMeasureHeaders(..., moveComponents
= true)` → `moveAllBeats`). Nên nếu chỗ chèn nằm **trước** cụm nốt đang xử lý thì
`beat.getStart()` của chính cụm đó **đã đổi** sau lời gọi. Mọi phép "nguồn +
độ_dịch" tính trước khi chèn đều sai đúng bằng `số_ô_chèn × độ_dài_ô_nhịp`.
Cách chữa đang dùng (`TGSelectionActionUtil.insertRoom`): đo mốc thời gian
**sống** của cụm nốt trước và sau khi chèn rồi bù lại. Đã dính ở T37 (Nhân bản +
Lùi + Chèn ô nhịp đặt bản sao sai chỗ), sửa ở T39.

**BẪY 25 — `TGMeasureManager.addNote` chỉ tự ghi đè ở ĐÚNG CÙNG TICK VÀ CÙNG
DÂY, và nó ÂM THẦM KHÔNG LÀM GÌ khi trường độ không vừa ô nhịp.** Vòng *"Borro
lo que haya en la misma posicion"* quét mọi voice nhưng chỉ ở `beat.getStart()`
và chỉ đúng dây của nốt mới; nốt cũ ở **mốc thời gian khác** hoặc **dây khác**
trong vùng đến thì còn nguyên — trên tab là hai con số chồng nhau. Đó là lý do
"Ghi đè" của T36b–T39 không ghi đè thật, và là lý do phép thử phải chọn một nốt
cũ **khác dây** mới chứng minh được gì. Nửa thứ hai của bẫy là họ hàng của
BẪY 23: `addNote` gọi `validateDuration`, không vừa thì nó **trả về mà không
làm gì, không báo gì**. Nên **đừng đếm số nốt đặt được bằng số lần gọi
`addNote`** — nốt vừa `clone` ra có `voice == null` (`TGNote.clone` không chép
voice), chỉ khi đặt thật nó mới có voice; hỏi `note.getVoice() != null` mới là
phép đếm đúng.

Từ T40, "Ghi đè" của Nhân bản và Di chuyển **xoá trước** mọi nốt trong
`selection.translated(deltaTick, deltaString)` — đúng cái bóng mờ nét đứt người
dùng đang nhìn — rồi mới đặt. Vùng nguồn giao vùng đích (dịch 1–2 phách) thì
loại cụm nốt đang chuyển bằng phép so sánh **đồng nhất đối tượng** (`==`;
`TGNote` không có `equals`). Đường "Chèn ô nhịp" không xoá gì: ô nhịp vừa chèn
còn rỗng.

**Chỉ MỘT bè được vẽ tại một thời điểm.** `TGLayout.DISPLAY_MULTITRACK` **không
được đặt ở bất cứ đâu** trong nhánh Android — grep chỉ ra các chỗ ĐỌC. Nên
`TGSongViewController.getTrackSelection()` luôn trả về bè của con trỏ và
`paintSong` bỏ qua mọi bè khác. Bài nhiều bè vẫn chỉ hiện một khuông; đổi bè
bằng hộp thoại danh sách bè. Đừng viết tính năng dựa trên giả định "mép trên có
thể rơi vào bè khác" — chưa có đường nào sinh ra tình huống đó.

**Lưới công cụ nhấn-giữ chỉ mở ở chế độ SOẠN** (`TGSongViewGestureDetector.
onLongPress` hỏi `TGModeManager.requireEditable`). Nhấn giữ ở Xem/Phát không ra
gì — đúng thiết kế, đừng tưởng cử chỉ hỏng. Nhãn của lưới nằm ở
`res/values*/strings.xml` dưới tên `ctxgrid_*` (T40), **không** viết cứng trong
`TGContextGridDialogController` nữa.

**Thanh công cụ vùng chọn tự tránh chip chế độ (T41).** Ở 360dp thanh chiếm gần
trọn bề ngang nên không né sang ngang được; `syncTo` hỏi chip
`R.id.tgModeSwitch` bằng `getLeft()/getTop()` (hai view **cùng cha** `main_body`
nên cùng hệ toạ độ với `translation`), giao nhau thì đặt thanh **xuống dưới**
vùng chọn. Bề ngang phải kẹp vào mép màn **trước** khi hỏi, không thì hỏi về
một chỗ thanh không bao giờ nằm. Dưới không đủ chỗ thì để nguyên ở trên. Chỉ
đổi `translationY` — **vẫn không có `requestLayout` nào** trong lớp đó.

**Từ T36, kéo từ BÊN TRONG vùng chọn đã chốt = di chuyển cả vùng chọn** — phép
thử này nằm TRƯỚC phép thử trúng nốt trong `begin()`, và thứ tự đó là bắt buộc:
trong vùng chọn thì phần lớn chỗ có nốt, hỏi nốt trước là di chuyển chỉ chạy ở
các khe trống.

Hai ngón trở lên → huỷ quét, trả về cuộn/phóng. **Chưa kiểm được trên máy**:
`adb shell input` chỉ có một con trỏ, không giả lập được đa chạm.

Vùng chọn lưu bằng **toạ độ nhạc** (bè + khoảng tick + khoảng dây), không phải
con trỏ `TGNote` — bộ hoàn tác thay cả ô nhịp bằng bản sao nên con trỏ sẽ chết.
Đọc ở `TGSongViewController.getMarqueeController().getSelection()`.

**Chỉ có MỘT đường kéo nốt.** `TGRadialNoteMenuView.forwardToDrag()` quy đổi toạ
độ rồi gọi thẳng `TGNoteDragController.updateDrag`. Vòng **không** tự vẽ nốt bay
theo tay. Sửa độ lệch / hình nốt mờ chỉ cần sửa `TGNoteDragController`.

Từ T23, nốt mờ **lệch khỏi đầu ngón tay**: điểm thực sự được dò là
`(ngón tay − 24dp sang bên kia vòng, − 40dp lên trên)`, lật hướng khi chạm chip
chế độ hoặc mép màn hình. Ngắm toạ độ `adb` phải ngắm cho **ĐIỂM DÒ** trúng ô
nhịp, không phải ngón tay.

**BẪY 13 — kéo nốt ra khỏi vòng bằng adb: bước MOVE đầu tiên phải NHẢY XA.**
Nếu điểm MOVE đầu còn nằm trong `HANDLE_DP + 24dp` (≈94px ở density 280) tính từ
tâm vòng thì `onMove` hiểu là **đang kéo chính mẩu handle** (`movingHandle`) — cả
chuỗi còn lại thành "dời vòng dọc mép", và nếu kết thúc ở nửa màn hình bên kia
thì vòng còn **đổi mép**. Nhìn từ ngoài y hệt "kéo nốt không chạy". Nhảy thẳng
tới bán kính vòng 1 (128dp) rồi mới ra tiếp.

**BẪY 14 — ĐÃ HẾT (T24b, 16/11).** Vòng đặt ở mép TRÁI từng bị ngăn kéo ăn mất cú
chạm. Nay ngăn kéo **chỉ mở bằng icon** góc trên trái: `TGDrawerManager` đặt
`LOCK_MODE_LOCKED_CLOSED` khi ngăn kéo đóng và `UNLOCKED` khi đang mở (nên vuốt
để đóng + chạm ra ngoài để đóng vẫn chạy). Đã thử trên máy: vòng mở được ở mép trái.

**BẪY 15 — `ActionBarDrawerToggle.toggle()` TỪ CHỐI mở khi khoá là LOCKED_CLOSED**,
nên icon phải tự mở (mở khoá rồi `openDrawer`). Và **`TGActivity.onOptionsItemSelected`
phải tồn tại**: trước T24b không ai gọi `TGDrawerManager.onOptionsItemSelected` nên
cú chạm icon rơi vào xử lý mặc định của AppCompat — icon không mở được ngăn kéo.

## 7. Giao diện / bố cục

- `android/.../manager/layout/TGLayoutManager.kt` — `initialize()` nạp lại tuỳ chọn
- `TGLayout` giữ các bit `DISPLAY_SCORE` / `DISPLAY_TABLATURE`. **Tắt cả hai thì
  bản nhạc trắng trơn** — `TGViewOptionsPrefs` có chốt chặn, giữ nó.
- `view/dialog/viewoptions/TGViewOptionsPrefs.java` — kho `app_prefs`
- Lõi đã hỗ trợ sẵn ~50 thuộc tính hiển thị (màu nền/nốt/khuông, 7 phông chữ) —
  **chưa có UI nối vào**. Đó là T17/T18.

### Hai thanh công cụ — chia theo BẢN CHẤT, không theo sở thích (T57, 24/11)

| Thứ | Ở đâu | Hiện ở chế độ nào |
|---|---|---|
| Hàng nút chung (bố cục ngang/dọc · tuỳ chọn hiển thị · bè · lặp A-B · nhịp · lưu) | `toolbar_global_actions`, nằm **trong `<Toolbar>`** của `activity_tg.xml` | Cả ba |
| Thanh sửa nhạc (copy · paste · xoá nốt · hợp âm · lời · chữ · thông tin bài) | `toolbar_edit_actions` (48dp) | **Chỉ Soạn** |
| Hoàn tác · Làm lại · Bàn phím số | `menu_main.xml`, `TGMainMenu` | **Chỉ Soạn** |
| Phím tắt · Giới thiệu · Máy gõ nhịp | trình đơn tràn (ba chấm) của `menu_main.xml` | Cả ba |

Chỗ quyết định: `TGActivity.applyModeChrome()` (thanh phụ) và
`TGMainMenu.applyMode()` (ba mục trình đơn). Cả hai chỉ hỏi
`TGAppMode.isEditable()` — **không có danh sách liệt kê nào**.

**BẪY 48 — bớt nút trong một hàng cuộn ngang KHÔNG làm màn hình rộng ra.**
`toolbar_edit_actions` là `HorizontalScrollView` cao **cố định 48dp**: bỏ 8
trong 15 nút thì hàng vẫn cao đúng 48dp, bản nhạc không được thêm một pixel
nào. Muốn thêm chỗ thật thì phải **bỏ cả HÀNG** đi. Vì vậy T57 không
"dọn bớt nút" mà chuyển nhóm nút không-sửa-nhạc **lên thanh chính** (hàng vốn
đã tồn tại, còn trống ở giữa, tốn 0 pixel) rồi cho thanh 48dp biến mất hẳn ở
Xem và Phát. Khi ai đó nói "ẩn bớt cho rộng màn hình", hỏi ngay: *thứ bị ẩn có
đang chiếm chiều cao không?*

**BẪY 49 — `MenuItem` không phải `View`, nên không đặt lại trực tiếp được.**
Đường duy nhất để đổi trạng thái một mục trình đơn lúc chạy là
`invalidateOptionsMenu()` rồi đặt lại trong lần thổi menu kế tiếp
(`TGMainMenu.inflate` → `applyMode`). Đặt `setVisible` một lần lúc `onCreate`
rồi mong nó theo chế độ là không bao giờ chạy. (Cùng họ với BẪY 41 nhưng không
phải chuyện màu.)

**Hàng nút trên thanh chính dùng MÀU TUYỆT ĐỐI.** Thanh chính là `@color/wood`
— tối ở **cả hai** chế độ sáng/tối. Nên hàng nút đó dùng `@color/ivory` và
`@drawable/toolbar_main_icon_chip` (hai màu riêng, **không có bản
`values-night`**), không dùng lại `toolbar_icon_chip` / `toolbar_edit_icon` của
thanh phụ — mấy cái đó lật màu theo chế độ nên ở chế độ sáng sẽ thành mực tối
trên nền tối. Vì là màu tuyệt đối nên `applyThemeColors()` cố ý **không** động
tới hàng này.

**Máy gõ nhịp — KHÔNG còn ở nhấn giữ nút nhịp (T57).** Đường vào **đang chạy
thật** (đo trên máy ở T60) là **nút hình máy gõ nhịp trên thanh công cụ chính**
— một chạm, mở thẳng. Trong dự án **không có tap tempo** — đừng đi tìm, tài
liệu cũ nói sai.

**Hai câu dưới đây từng ghi ở đây và SAI, đã sửa ở T60 sau khi thử trên máy:**
(1) *"đường vào là trình đơn tràn"* — T57b đã bỏ mục đó khỏi `menu_main.xml`
(đọc chính chú thích trong tệp đó); trình đơn tràn nay chỉ còn Phím tắt và Giới
thiệu. (2) *"và nút trong hộp thoại Đổi nhịp độ"* — nút
`tempo_dlg_metronome` **có** gọi `activity.openDialog(new
TGMetronomeDialogController())` nhưng bấm trên máy thì **không mở gì cả**
(chạm có vào, không log, không hộp thoại mới) — nghi là app không mở được hộp
thoại thứ hai khi hộp thứ nhất còn đang mở. **Chưa sửa, chưa tìm ra gốc.**

## 7a. Màu — một bảng, hai sắc độ (T45a, 23/11)

**Quy tắc duy nhất: MỘT màu nhấn, HAI sắc độ, chọn theo NỀN.** Nền tối dùng hổ
phách `#FFB300`, nền sáng dùng hổ phách đậm `#A85C00`. `#FF8F00` và `#FF9800`
**không bao giờ** được làm màu chữ/biểu tượng trên nền sáng (2,29:1 và 2,15:1,
chuẩn tối thiểu 4,5:1).

| Thứ | Ở đâu |
|---|---|
Bảng màu | `res/values/colors.xml` + `res/values-night/colors.xml` |
Màu con trỏ | cùng hai file, `song_caret` / `song_caret_other_voice` (T45b) |
Màu ba chế độ | cùng hai file, `mode_view` `mode_edit` `mode_play` `mode_chip_bg` (T45b) |
Màu hai thanh công cụ | cùng hai file, `toolbar_edit_bg` `toolbar_edit_icon` `toolbar_divider` `toolbar_icon_chip_*` (T45b) |
Tên theo vai trò | `wood` `wood_raised` `pine` `wood_light` `amber_on_dark` `amber_on_light` `ivory` `ebony` `steel` `steel_on_wood` |
Màu tờ nhạc | cùng hai file, tên `song_*` — đọc bởi `TGSongViewStyles.loadColors()` |
Kiểu hộp thoại dùng chung | `TGDialog.Alert` trong `res/values/styles.xml` |
Nối vào Material | `AppBaseTheme` trong `res/values/styles.xml` |
Nạp lại màu khi đổi chế độ giữa lúc chạy | `TGActivity.applyThemeColors()` + `TGDrawerManager.reloadThemeColors()` + `TGTabKeyboard.reloadThemeColors()` (T59) — xem BẪY 40/41 |

**BẪY 37 — khai một `<color name="surface">` KHÔNG làm `?attr/colorSurface` đổi
theo.** Tên trong `colors.xml` và vai trò của Material là hai thứ khác nhau.
Trước T45a chỉ `colorPrimary` được gán trong `AppBaseTheme`, nên
`?attr/colorSurface`, `?attr/colorOnSurface` (**151 chỗ dùng**) và nền cửa sổ
vẫn lấy bảng mặc định tím nhạt của thư viện (`#FFFBFE` / `#1C1B1F`). Đó chính
là "màu xanh/tím lạc vào mà grep không ra": nó **không nằm trong dự án**. Nay
`AppBaseTheme` gán đủ bộ vai trò; thêm màu mới thì nhớ hỏi *"vai trò nào của
Material đang trỏ vào nó?"*

**BẪY 38 — `android:windowBackground` của theme hộp thoại gần như VÔ NGHĨA.**
Khoảng **30 controller** gọi
`dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT))`
ngay sau khi dựng hộp thoại, nên cái nhìn thấy là **tấm kính do chính file
layout vẽ** (`@drawable/rounded_dialog_bg_16dp_20per` / `_50per` / `_80per` /
`_deep`), không phải nền của theme. Muốn đổi "hộp thoại trông thế nào" thì phải
sửa ở layout + mấy drawable đó (T45b/T47), đặt nền ở theme là được hộp này hỏng
hộp kia — đã thử thật ở T45a rồi phải gỡ ra.

**BẪY 39 — TỜ GIẤY của bản nhạc được tô ở HAI chỗ, không phải trong
`TGSongViewStyles`.** `TGSongViewLayoutPainter.paintArea` và
`TGSongView.paintArea` đều tô nền trước khi vẽ nhạc; trước T45a cả hai ghi cứng
`createColor(255,255,255)`. Đổi `backgroundColor` trong styles mà quên hai chỗ
này thì tờ nhạc vẫn trắng. Và vì **phối cảnh** bóp ảnh đệm thành hình thang,
phần canvas **ngoài** hình thang phải được tô riêng trong `TGSongView.onDraw`
(`canvas.drawColor`) — nếu không, ở chế độ tối sẽ có một mảng trắng chênh vênh
bên cạnh bản nhạc. Hồi giấy còn trắng thì không ai thấy lỗi này.

**BẪY 40 — đổi chế độ sáng/tối KHÔNG dựng lại Activity.** Manifest khai
`android:configChanges="…|uiMode"`, nên **không ai nạp lại gì cả** khi người dùng
đổi chế độ giữa lúc chạy. Hai nửa, cả hai đều phải gọi tay, và cả hai **đã được
nối từ T59 (23/11)** trong `TGActivity.onConfigurationChanged`:

| Nửa | Ai nạp lại |
|---|---|
Tờ nhạc (vẽ bằng Canvas, màu nằm trong singleton `TGSongViewController`) | `reloadColors()` — T45a |
Khung giao diện (màu viết trong XML) | `applyThemeColors()` + `TGDrawerManager.reloadThemeColors()` + `TGTabKeyboard.reloadThemeColors()` — T59 |

`reloadColors()` phải làm đủ ba bước: `songStyles.loadColors` →
`layout.loadStyles` (vì `TGResources` giữ bản sao của màu) → `resetLayout`
(BẪY 5: `redraw()` vẽ lại từ ảnh đệm cũ). Thiếu bước nào cũng là "đổi chế độ mà
không thấy gì đổi".

**ĐỪNG bỏ `uiMode` khỏi `configChanges` để "làm cho sạch".** Đã cân nhắc và bác
ở T59: `TGActivity.findContext()` tạo `TGContext` theo **từng Activity**
(`private var context: TGContext? = null`), nên dựng lại Activity là có một
`TGContext` mới → `TGDocumentManager` mới → **mất bài đang soạn ngay tại chỗ**,
cộng thêm mất chế độ đang ở, vị trí cuộn, ô nhịp đang chọn, mức phóng, bàn phím.
`TGSessionRecoveryManager` (T54) chỉ cứu khi **tiến trình** bị giết, nó không
phải lưới an toàn cho một lần `recreate()` trong cùng tiến trình.

**BẪY 41 — màu đặt trong XML chỉ được tra MỘT LẦN lúc thổi layout.** Đây là lý do
gốc của nửa thứ hai ở trên: `getResources()` **đã** trả về giá trị của
`values-night/` ngay sau khi đổi chế độ, nhưng `android:background="@color/…"` /
`android:textColor="@color/…"` / `app:tint="?attr/…"` đã được tra xong từ lúc thổi
layout và không ai tra lại.

**Đã chữa cho màn hình chính ở T59 (23/11).** Cách chữa, theo thứ tự ưu tiên:

1. Màu nào đọc **tại lúc vẽ** (`getResources().getColor(res, null)` trong
   `onDraw`) thì tự đúng ở cả hai chế độ, không cần ai gọi lại —
   `TGModeSwitchView` và `TGSongView.paintFocusMarker` làm đúng kiểu đó.
2. Vài view có id → đặt lại trong `TGActivity.applyThemeColors()`. Hàm đó được
   gọi từ **cả `onCreate`**, cố ý: lệch khỏi XML thì lệch hiện ra ngay lần mở app
   đầu tiên chứ không âm thầm.
3. Cả một cụm view con dùng `?attr/…` → **thổi lại cả cụm**. Ngăn kéo và bàn phím
   số đi đường này, và mỗi cái dùng lại đúng đường thổi lại vốn đã có
   (`TGDrawerManager.onOpenFragment`, `TGTabKeyboard.switchLayout`).

**Còn hở, biết trước:** các **fragment con** chưa được thổi lại, nên ai đang mở
một trang con rồi đổi chế độ sẽ thấy trang đó giữ màu cũ (ít gặp vì phần lớn
đường vào trang con đã mất — BẪY 31).

**Hệ quả khi đi kiểm, VẪN CÒN ĐÚNG cho mọi màn hình chưa được nối:** đổi chế độ
bằng `cmd uimode night` rồi chụp ngay là ra ảnh nửa vời — nhìn y hệt "token night
không có tác dụng". Muốn xem màu XML của một trang chưa nối thì `am force-stop`
rồi mở lại. Đã mất một lượt vì chuyện này.

**Bài học đắt nhất của T59: chỗ hỏng cuối cùng chỉ ẢNH CHỤP mới bắt được.** Sau
khi chữa xong hai thanh công cụ, bàn phím số ở chế độ tối là **12 con số màu mực
đen trên 12 phím gỗ tối** (~1,3:1, gần như vô hình). Suy từ mã thì tưởng nó ổn,
vì **nền** bàn phím *có* đổi — nền đó là tấm kính trong suốt nằm trên nền cửa sổ,
mà nền cửa sổ đã được đặt lại. Nền đúng + chữ sai = đúng loại lỗi câm.

**Xuất PDF KHÔNG đi qua đường này.** `PDFSongWriter` dựng `PDFLayoutStyles`
riêng (đen trên trang trắng) và `TGPrintController` nhận styles từ đó. Nên bản
in không bao giờ ra nền đen dù máy đang ở chế độ tối — và ngược lại, sửa màu
cho PDF thì phải sửa `PDFLayoutStyles`, không phải `TGSongViewStyles`.

## 7b. Năm tấm kính đi theo chế độ (T47, 28/11)

Từ T47, **`rounded_dialog_bg_16dp_20per` / `_50per` / `_80per` / `_deep` /
`rounded_icon_bg_2` / `rounded_top_bg` / `rounded_bottom_bg` đều có hai bản**:
`drawable/` = chế độ sáng (thẻ kem `wood_light`, viền mực gỗ), `drawable-night/`
= chế độ tối (giữ nguyên hình dạng trước T47, không đổi một pixel). Cùng lúc,
`text_color_white` và `title_text_color_white` **nay là mực gỗ `#241A12` ở chế độ
sáng** (bản `values-night` giữ `#FFFFFF`). Tên hai màu đó nói dối — đọc chú thích
trong `values/colors.xml` trước khi dùng chúng ở chỗ mới.

**BẪY 50 — "chữ trắng trên tấm kính" nay là một GIẢ THIẾT SAI, và nó hỏng ÂM
THẦM chỉ ở chế độ sáng.** Trước T47 mọi layout nằm trên năm tấm kính đó đều an
toàn khi ghi cứng `@android:color/white` / `#FFFFFF`, vì tấm kính luôn tối.
Từ T47 tấm kính ở chế độ sáng là **thẻ kem**, nên mọi chỗ ghi cứng màu trắng
thành **vô hình (1,17–1,25:1)** — trong khi chế độ tối vẫn đẹp như cũ, nên mở
app ở chế độ tối mà kiểm là **không thấy gì cả**.

`dialog_metronome_select.xml` (hộp **Máy gõ nhịp**) đã dính đúng lỗi này và
**ĐÃ CHỮA XONG (28/11)**: 10 chỗ ghi cứng (số BPM 120, nhãn "Nhịp", chữ "4/4",
viền ô 4/4, hai nút −/+, "Âm lượng:", "100%" + 2 chỗ `darker_gray`) nay trỏ
`@color/text_color_white`. Đã nhìn trên ảnh chụp máy thật **cả trước lẫn sau**.

**Hai chỗ `darker_gray` cũng đi về `text_color_white`, KHÔNG về `dim_gray` —
đây là chỗ dễ chọn sai.** `dim_gray` nhìn thì hợp vai (chữ phụ, mờ hơn) và nó
chữa được chế độ sáng (4,77:1), nhưng ở chế độ **tối** nó chỉ đo 3,53:1 trong
khi `darker_gray` cũ đã là 4,36:1 — tức chữa chế độ sáng xong thì **làm chế độ
tối tệ đi**. `text_color_white` đo 13,69:1 (sáng) / 10,12:1 (tối), không chỗ nào
xấu đi. Hệ quả chấp nhận: "BPM" và "Nhịp" mất sắc mờ, thứ bậc chữ phụ nay dựa
vào **cỡ chữ** (12sp so với 44sp) thay vì màu. Lưu ý `darker_gray` `#AAAAAA`
vốn **đã** trượt ngưỡng ở cả hai chế độ — đừng dùng nó ở đâu nữa.

**BẪY 52 — nút đặc tô bằng `dark_orange` thì chữ trắng CHỈ đúng ở chế độ sáng.**
`dark_orange` là `#944B00` (sáng) nhưng `#FFB300` (tối) — hổ phách sáng. Nên chữ
trắng trên nó đo **6,43:1 ở chế độ sáng nhưng 1,79:1 ở chế độ tối**. Đang dính:
`btn_save_metronome` (nút OK của hộp Máy gõ nhịp), `android:textColor="@android:color/white"`.
**Nợ CÓ SẴN từ trước T47** — `dark_orange` ở `values-night` đã là `#FFB300` từ
T45a, T47 không đụng tới. Đã nhìn thấy trên ảnh chụp.

Cách chữa đúng, một token: **`@color/onPrimary`** — đó chính là vai trò Material
"chữ nằm trên màu chủ đạo", và nó đã có sẵn đúng hai giá trị cần (`#FFFFFF` ở
sáng, `#241A12` ở tối) → đo **6,43:1** và **9,50:1**, cả hai đều đạt. Đừng ghi
cứng `@color/wood` hay `@color/ebony`: chúng đúng ở chế độ tối (8,77:1) nhưng
**hỏng ở chế độ sáng** (2,65:1 trên `#944B00`). Chưa chữa vì ngoài phạm vi T47
và chỉ 1 tệp dùng kiểu nền này — xem TASKS.md.

Khi thêm chữ lên một tấm kính: dùng `@color/text_color_white` /
`@color/title_text_color_white` (đi theo chế độ). Muốn chữ **luôn sáng** thì chỗ
đó phải là nền tối tuyệt đối (`@color/wood`) và dùng `@color/ivory`.

**BẪY 51 — `_20per` KHÔNG phải "nền hộp thoại", dù tên nó nói vậy.** 36 tệp
tham chiếu, trong đó có `activity_tg.xml` (gốc màn hình), `view_main_drawer.xml`
(ngăn kéo) và **từng phím** của `view_tab_keyboard_modern/classic.xml`. Sửa giá
trị trong tệp đó là sửa cả bốn chỗ cùng lúc. Đây là lý do T47 chọn alpha viền
`#66241A12` (đo 2,42:1) thay vì `#24241A12` (1,32:1): con số phải đủ để làm
**ranh giới giữa hai phím bàn phím số cạnh nhau**, không chỉ để viền hộp thoại
trông mềm. Đổi tên tấm kính này là đụng 44 chỗ trỏ — đã cố ý hoãn (QĐ1 mục 4).

**Mốc đo để dò lại về sau.** Viền của bản tối đo được 2,24 / 2,27 / 2,49 / 3,04 /
3,55:1 (chip · `_50per` · `_20per` · `_80per` · `_deep`). Bản sáng cố ý khớp từng
cặp chứ không chạy theo 3:1 của WCAG 1.4.11 — ngưỡng 4,5:1 là cho **chữ**, và
chữ trên cả năm tấm đã đo 13,69–14,92:1 (sáng) / 8,62–14,25:1 (tối).

**T60 (29/11) đã viết lại toàn bộ bản TỐI của năm tấm.** Mốc đo ở đoạn trên là
của trước T60; số hiện hành nằm trong bảng ở mục **7d — Chuẩn hộp thoại** ngay
dưới. Đọc mục đó trước khi đụng vào bất cứ tấm kính nào.

## 7d. CHUẨN HỘP THOẠI — đọc TRƯỚC khi dựng hay sửa một hộp thoại (T60, 29/11)

Mục này tồn tại vì một nhân quả chủ dự án chỉ ra: nợ "làm hộp thoại cho đồng
nhất" bị chôn dưới đáy sổ nhiệm vụ, nên **mỗi phiên lại đẻ một kiểu kính mới —
tới 28/11 là năm kiểu**, và ở chế độ tối chúng là năm tông màu khác hẳn nhau
(nâu · xám · xanh dương · xanh lục lam · xám). Sơn lại mà không chặn thì vài
phiên nữa có cái thứ sáu.

> **ĐỪNG TẠO TẤM KÍNH THỨ SÁU. Cần một vai trò mới thì thêm vào bảng này
> TRƯỚC, rồi mới tạo tệp.**

### Dùng tấm kính nào cho vai trò nào

Năm tấm, **một tông gỗ duy nhất ở mỗi chế độ**, chỉ khác độ đục. Sáng =
`wood_light #F4EBD9`; tối = `wood_raised #3A2E24`. Tên tệp nói dối (xem BẪY 51),
cột "vai trò" mới là thứ phải theo.

| Tấm kính | Vai trò | Nền thật (sáng / tối) | Chữ `text_color_white` |
|---|---|---|---|
| `_20per` | Mặc định: hộp thoại nằm trên tờ nhạc | rgb(245,236,219) / rgb(57,45,35) | 16,59 / 13,36:1 |
| `_50per` | Như trên, đục hơn một bậc (Quản lý bè, Máy gõ nhịp) | rgb(245,236,219) / rgb(57,45,35) | 15,90 / 13,31:1 |
| `_80per` | Hộp **cần tách rõ** khỏi tờ nhạc (Tuỳ chọn hiển thị, Phím tắt, lưới công cụ) — lệch một bậc khỏi hai tấm trên | rgb(238,229,214) / rgb(67,54,41) | 13,69 / 11,69:1 |
| `_deep` | **Hộp nằm TRÊN một hộp khác** (Cài đặt bè trên Quản lý bè). Đục nhất (97%) để che tờ nhạc, và ở chế độ tối là tấm **sáng nhất** để nổi lên khỏi tấm bên dưới | rgb(244,236,218) / rgb(73,58,44) | 14,46 / 10,88:1 |
| `rounded_icon_bg_2` | **Ô nổi NẰM TRÊN thân hộp thoại** (ô biểu tượng của lưới công cụ) — **đặc**, không trong suốt | rgb(217,202,172) / rgb(94,76,58) | 10,55 / 8,17:1 |
| `rounded_top_bg` / `rounded_bottom_bg` | Chỉ là **vạch viền** trên/dưới, không có `<solid>` | viền 2,75 / 3,56–3,97:1 | — |

**Ô nổi đo so với THÂN HỘP, không so với tờ nhạc.** Đây là chỗ brief T47 tính
sai và lọt qua cả một lượt nghiệm thu: ô `rounded_icon_bg_2` nằm trên hộp
`_80per`, nhưng T47 đo nó so với tờ nhạc rồi kết luận "đạt 14,92:1". Đo đúng
mặt nền thì ô chỉ lệch thân hộp **2–5 đơn vị (1,04:1)** — tức ô gần như biến
mất, đúng điều chủ dự án nhìn ra. T60 đo lại: **1,30:1 (sáng) / 1,43:1 (tối)**,
viền 3,30 / 3,40:1. Luật chung: **hỏi "thứ này nằm trên cái gì?" rồi mới đo.**

### Màu chữ và biểu tượng

| Thứ | Token | Đừng dùng |
|---|---|---|
| Chữ trên tấm kính | `@color/text_color_white` / `@color/title_text_color_white` (đi theo chế độ: mực gỗ `#241A12` ở sáng, trắng ở tối) | `#FFFFFF` ghi cứng (BẪY 50), `darker_gray` (trượt ở cả hai chế độ) |
| Biểu tượng một màu trên tấm kính | `android:tint="@color/text_color_white"` | để nguyên vector `#000000` — ở chế độ tối là 2,2:1, **lỗi câm** |
| Chữ trên nút đặc tô `dark_orange` | `@color/onPrimary` (6,43 / 9,50:1) | `#FFFFFF` (1,79:1 ở tối — BẪY 52), `wood`/`ebony` (2,65:1 ở sáng) |
| Chữ trên nền tối **tuyệt đối** (`@color/wood`) | `@color/ivory` | `text_color_white` (nó lật sang mực gỗ ở chế độ sáng) |

Ngưỡng dự án: **4,5:1 cho chữ** (WCAG 1.4.3), **3:1 cho thành phần giao diện**
(viền, ô, vạch — WCAG 1.4.11). Bộ đo dùng lại được ở
`scratchpad/dothuongphan.py` (`hx` · `over` · `ratio`).

### Khi nào được làm mờ nền — gần như KHÔNG BAO GIỜ

Chủ dự án, 28/11: *"làm mờ nền khi mở hộp thoại là không cần thiết, đôi khi còn
tệ vì mờ sheet nhạc. Có những hộp thoại mở thao tác thì sheet nhạc cũng cập
nhật ngay, vì bị mờ nên người dùng không nhìn thấy sự thay đổi."*

**Mặc định từ T60: không làm mờ, không màn che.** Hai chốt chặn:

1. `TGDialog.Alert` trong `values/styles.xml` đặt `backgroundDimEnabled=false`
   — **đây** mới là chỗ sinh ra màn che cho mọi hộp thoại, không phải
   `TGGlassWindow`. Mọi theme hộp thoại của app đều thừa kế tấm này.
2. `TGDialogUIUtils.applyStandardSize` gọi `TGGlassWindow.applyPlain(dialog)`,
   xoá `FLAG_DIM_BEHIND` tại chỗ.

Hộp **cố ý bắt dừng lại** thì tự xin lại bằng `TGGlassWindow.applyBlocking(...)`
**ngay trong chính controller của nó**. Một câu để quyết:

> *Hộp này có đang bắt người dùng dừng lại trước một việc khó đảo ngược (xoá,
> đăng xuất, gỡ máy) hay trước tiền không?* Không thì đừng gọi gì cả.

Hôm nay có **năm** hộp như vậy: Đăng xuất · Làm sạch ô nhịp · Xoá ô nhịp · Mua
gói · Quản lý thiết bị. **Không có danh sách trung tâm** — lời khai nằm ở chính
hộp thoại, nên hộp viết mới tự động đúng mặc định và không có danh sách thứ hai
để lệch. Đã kiểm và loại ba cách "suy ra từ thuộc tính sẵn có": `setCancelable`
chỉ dùng ở một chỗ không phải hộp thoại; `documentModifier` phân loại **sai**
hộp Đổi nhịp độ; hộp mở/lưu tệp nằm ở module `browser-saf`, không đi qua
`applyStandardSize`.

**Đường làm mờ thật sự đang chạy KHÔNG phải `setBlurBehindRadius`.** Trên máy
chủ dự án `isCrossWindowBlurEnabled()` trả về **false**, nên `TGGlassWindow`
luôn rơi xuống đường 2: chụp màn hình, thu nhỏ 8 lần, dán lại làm lớp nền.
Đừng đi sửa đường 1 rồi tưởng đã đổi được gì.

### Hộp thoại nằm GIỮA màn hình

T21 có phần "đẩy hộp áp dụng tại chỗ ra mép thành bảng bên / bảng dưới" —
**chưa làm, cố ý** (chủ dự án chốt 28/11: "làm gọn trước"). Hộp thoại vẫn nằm
giữa. Đừng tự ý dời.

### Bố cục — cái gì phải ĐỒNG NHẤT, cái gì được phép khác (T62, 29/11)

Chủ dự án nêu 29/11 sau khi xem Agent thao tác, rồi **tự kiểm lại và đính chính
một phần**: *"các hộp thoại không đồng nhất header/footer vì có hộp thoại cần
button có hộp thoại không"*. Đúng — nên mục này nói rõ **ranh giới** giữa cái
phải giống nhau và cái được phép khác. Trước T62 đo được: tiêu đề có **ba cỡ
chữ 14/16/18sp**, và **1 trong 43 hộp căn giữa** còn lại căn trái.

**PHẢI đồng nhất ở cả 43 hộp:**

| Thứ | Luật | Vì sao |
|---|---|---|
| **Tiêu đề** | **căn TRÁI, 18sp, đậm** | 42/43 hộp vốn đã căn trái (sửa ít nhất) · đúng nếp Android · tiêu đề tiếng Việt dài xuống dòng thì căn trái vẫn thẳng, căn giữa thì lệch |
| **Vạch ngăn bên trong** (header–body–footer) | **mờ**: `#17241A12` (sáng) / `#1AFFFFFF` (tối) | Xem luật hai loại đường kẻ ngay dưới |
| **Viền ngoài hộp** | giữ tương phản ≥3:1 | Nó tách hộp khỏi tờ nhạc — đây là ranh giới thật |
| **Công tắc** | nhỏ, cân với chữ 15sp · **chỉ công tắc bấm được, nhãn KHÔNG** · vùng chạm vô hình **48×48dp** | Xem luật công tắc ngay dưới |
| **Hàng mở sang trang khác** | **icon + nhãn + mũi tên `›`**, không phải chữ trơn | Chủ dự án: *"app thì cần có icon mới thể hiện chứ text không nhìn như trên windows"* |

**ĐƯỢC PHÉP khác nhau — đừng ép:** có nút ở chân hay không · có vạch chân hay
không · ruột là danh sách, hàng công tắc hay biểu mẫu. Chủ dự án đã chỉ ra đó là
khác biệt **có lý do**, không phải lộn xộn. Ép giống nhau là làm hỏng chức năng
để lấy vẻ đều.

**Hai loại đường kẻ, đừng lẫn.** Viền **NGOÀI** phải đủ tương phản vì nó là ranh
giới thật giữa hộp và bản nhạc phía sau. Vạch **TRONG** chỉ là trang trí — thứ
bậc đã do cỡ chữ và khoảng trắng gánh rồi — nên để mờ, hộp sẽ trông liền một
khối. Ngưỡng 3:1 của WCAG áp cho **ranh giới mang thông tin**, không áp cho vạch
trang trí dư thừa.

**Công tắc: nhỏ mà vẫn dễ bấm.** Chủ dự án yêu cầu **bỏ chạm-vào-nhãn**, lý do
nêu rõ: *"người dùng cũng sẽ sai lầm như tôi, rồi báo app lỗi"* — một hàng mà
chạm chỗ nào cũng ăn thì không ai đoán được ranh giới. **Nhưng bỏ chạm-vào-nhãn
mà không làm bước thứ hai là đổi một lỗi lấy một lỗi nặng hơn**: vùng chạm co
xuống còn cỡ hình vẽ của công tắc, nhỏ hơn mức **48dp** mà `CLAUDE.md` đặt làm
luật, và người dùng sẽ trượt **nhiều hơn** trước. Nên luôn đi đôi:
**chỉ công tắc là nút + cấp cho nó vùng chạm vô hình 48×48dp** (`TouchDelegate`
hoặc `minWidth`/`minHeight`), và **gợn sóng bó quanh công tắc** để bấm đâu loé đó.

**Icon lấy từ Phosphor**, bộ mà app đã dùng sẵn (`cg_arrow_fat_line_*` chính là
Phosphor, `viewportWidth/Height = 256`). Nguon (da kiem lai bang `cat -v` o T62 - ban truoc bi NUOT mat `\r`,
chuoi `\regular` bien thanh mot ky tu xuong dong): thu muc `regular` cua
`phosphor-icons\SVGs`, nam trong `D:\01_PROJECTS\9.Icon_Lib`. Đặt tên `cg_<ten-phosphor>.xml`, đổi
`stroke="currentColor"` thành `android:strokeColor`, giữ `stroke-width="16"`.
**Đừng tự vẽ icon mới** khi Phosphor đã có — và đừng trộn bộ icon khác vào.

### T62 (29/11) ĐÃ LÀM — số đo thật, và ba chỗ brief đếm sai

**Đã áp xong trên máy thật** (Galaxy Tab `R52Y509V2CY`, đã chụp và tự xem ảnh
ở cả hai chế độ).

**Brief T62 đếm sai ba chỗ — con số thật:**

| Brief nói | Thật |
|---|---|
| 43 hộp thoại | **36** hộp dùng dải tiêu đề `rounded_top_bg`, cộng `dialog_metronome_select` (tiêu đề tự khai) = **37** tiêu đề viết trong layout. Các hộp còn lại lấy tiêu đề từ framework. |
| 1/43 hộp căn giữa | **HAI**: `dialog_view_options.xml` **và** `dialog_song_colors.xml` |
| 9 công tắc, 7 cái mang `android:text` | 9 công tắc, **cả 9** đều mang `android:text` |

Ba cỡ chữ 14/16/18sp thì brief **đúng**: 33×14sp, 2×16sp, 1×18sp (+ metronome
18sp).

**Tiêu đề nay đi qua MỘT style, không khai lại trong từng tệp.**
`@style/TGDialogTitle` trong `values/styles.xml` (căn trái, 18sp, đậm, nền
`rounded_top_bg`, padding 12dp) và biến thể `TGDialogTitle.Plain` (không dải,
không padding) cho hộp tự lo padding. **Đổi cỡ tiêu đề từ nay chỉ sửa một
chỗ** — đó là lý do chọn đường style thay vì sửa tay 37 tệp.

Cùng họ, cũng trong `values/styles.xml`: `TGDialogSwitchRow` ·
`TGDialogSwitchLabel` (15sp) · `TGDialogSwitch` · `TGDialogNavRow`.

**Vạch trong đã mờ:** `#72241A12` → `#17241A12` (sáng), `#72FFFFFF` →
`#1AFFFFFF` (tối), ở `rounded_top_bg` / `rounded_bottom_bg` của cả hai thư mục.
Cơ chế **đã xác minh**, không phải đoán: hai tệp đó là `<shape>` **chỉ có
`<stroke>`**, nên chúng vẽ viền quanh **cả bốn cạnh** của dải tiêu đề / dải
chân. Viền **ngoài** hộp là của `rounded_dialog_bg_16dp_*` (`<stroke>` 1.5dp,
cả chu vi) — nên làm mờ hai tệp kia **không** đụng tới viền ngoài.

> **BẪY 53 — `scaleX`/`scaleY` thu nhỏ CẢ vùng chạm, không chỉ phần vẽ.**
> T62 thu nhỏ công tắc bằng `scaleX/scaleY=0.8` cho cân với nhãn 15sp, vẫn để
> `minWidth`/`minHeight` 48dp, và tưởng thế là xong. Đo bằng
> `adb shell uiautomator dump` trên máy thật: công tắc báo **73 × 68px =
> 41,7 × 38,9dp** — **dưới 48dp**. Lý do: `ViewGroup.dispatchTransformedTouchEvent`
> đưa cú chạm qua **ma trận nghịch đảo** của view, nên vùng chạm co theo đúng
> tỉ lệ 0.8. Chữa: `TGDialogUIUtils.expandSwitchTouchTarget(row, sw)` đặt một
> `TouchDelegate` ≥ 48×48dp lên **hàng**, ô chữ nhật chỉ phủ quanh công tắc nên
> **nhãn vẫn không bấm được**. Gọi trong `row.post()` — trước khi hàng đo xong
> thì `getWidth()` = 0. Sau khi chạm, `uiautomator` báo **91 × 84px = 52,0 ×
> 48,0dp**. **Luật: hễ dùng `scaleX/scaleY` lên thứ bấm được thì phải cấp
> `TouchDelegate` đi kèm, không có ngoại lệ.**
>
> **Bổ sung 29/11 — luật trên đã bị thay bằng luật mạnh hơn, xem BẪY 54.**

> **BẪY 54 — `scaleX`/`scaleY` KHÔNG phải của mình: chạm một cái là nó về 1.0.**
> Chủ dự án báo: "công tắc sau khi bấm thì lớn hơn, bấm trả lại lần 2 vẫn lớn".
> Đo trên máy thật (Samsung, 280dpi) bằng `uiautomator dump` + đếm pixel ảnh
> chụp: lúc mới mở hộp thoại mọi công tắc **73 × 68px**; chạm **một** cái thì
> **riêng cái đó** thành **91 × 84px** và **ở lại như thế mãi** — đúng tỉ lệ
> 1/0.8. Không phải hiệu ứng: nó xảy ra **cả khi cú chạm bị huỷ** (ấn rồi kéo
> ra ngoài, trạng thái bật/tắt không đổi), nên thủ phạm là trạng thái
> **`pressed`**, không phải `setChecked`.
>
> **Đã thử và LOẠI:** `android:stateListAnimator="@null"` — dựng lại, cài lại,
> đo lại: vẫn 73 → 91. Trong dự án không có dòng `setScaleX` nào, và không một
> style công tắc nào của Material mang `stateListAnimator`. Nên kẻ ghi đè nằm
> **ngoài mã của mình** (khung của máy / lớp phủ của hãng).
>
> **Chữa:** bỏ hẳn `scaleX/scaleY`, thu nhỏ bằng cách **ghi đè dimen của thư
> viện Material** trong `res/values/dimens.xml` — `mtrl_switch_track_width`
> 52→42dp, `mtrl_switch_track_height` 32→26dp, `mtrl_switch_thumb_size`
> 32→26dp, `mtrl_switch_thumb_icon_size` 16→13dp. Thư viện vẽ track/thumb từ
> đúng ba dimen này (`mtrl_switch_track.xml`, `mtrl_switch_thumb.xml`), nên
> kích thước ra **y hệt bản đã duyệt** (đo lại: track 74 × 46px, trước là
> 73 × 44px) mà **không ai reset được dimen**.
>
> **Hệ quả tốt:** view không còn bị thu nhỏ nên `uiautomator` báo **84 × 84px
> = 48 × 48dp** — vùng chạm thật đã đủ, `TouchDelegate` của BẪY 53 nay chỉ còn
> là dây bảo hiểm.
>
> **Luật: muốn một widget của thư viện nhỏ đi thì ghi đè DIMEN của nó, đừng
> bao giờ co view bằng `scaleX/scaleY`.** Transform của view là thứ người khác
> ghi đè được; dimen thì không.

> **BẪY 55 — `ScrollView` đặt `wrap_content` trong `LinearLayout` dọc sẽ đẩy
> thanh nút xuống ngoài màn hình.**
> Hộp **Phím tắt** (T65) có 23 dòng; cuộn hết danh sách thì thân hộp cũng hết,
> `btn_close` **không bao giờ nhìn thấy được**. Cơ chế: `LinearLayout` dọc đo
> từng con theo thứ tự; một `ScrollView` `wrap_content` đòi **toàn bộ chiều cao
> nội dung**, ăn hết chỗ còn lại, và con đứng sau nó bị đẩy ra khỏi vùng vẽ —
> không có cảnh báo nào, không crash, chỉ là mất nút.
>
> **Chữa (T66):** `layout_height="0dp"` + `layout_weight="1"` cho `ScrollView`.
> Khi đó các con **không có weight** (tiêu đề, thanh nút) được chia chỗ trước,
> phần thừa mới về vùng cuộn. Đây đúng là cách `dialog_track_manager.xml` đang
> làm (`RecyclerView` `0dp` + `weight=1`) — **chuẩn của dự án, không phải phát
> minh mới**.
>
> **Luật: trong một hộp thoại `match_parent`, vùng cuộn luôn là `0dp` +
> `weight=1`. Thấy `ScrollView` `wrap_content` có anh em đứng sau là một lỗi,
> dù hôm nay danh sách còn ngắn.** Đã rà cả thư mục `res/layout`
> (T66): chỉ còn `dialog_context_grid.xml` có `ScrollView` `wrap_content` dưới
> một gốc `match_parent`, nhưng **không có anh em nào đứng sau nó** nên không
> dính bậy. `dialog_view_options.xml` có gốc `wrap_content`, cũng không dính.

**Hàng "Màu bản nhạc"** nay là `TGDialogNavRow`: `cg_palette` (24dp) + nhãn
15sp + `cg_caret_right` (20dp), cả hai icon `android:tint="@color/text_color_white"`.
Hai icon mới chuyển tay từ Phosphor `regular` theo đường dẫn ngay trên.

**Còn nợ, cố ý không làm:** 18 `CheckBox` ở 10 tệp chưa thành công tắc (việc
riêng — **khi làm phải theo chuẩn công tắc ở trên, kể cả `TouchDelegate`**) ·
hai nhãn trơn trong Tuỳ chọn hiển thị (`option_perspective_strength_label`,
nhãn vòng chọn nốt) vẫn 14sp mặc định chứ chưa về 15sp.

### Hộp thoại phải cập nhật bản nhạc NGAY — đã chữa ở T62

Đúng điều chủ dự án muốn từ 28/11. Trước T62, gạt công tắc trong Tuỳ chọn hiển
thị thì **bản nhạc phía sau không đổi gì** — đã tái hiện trên máy thật.

Gốc: `TGSongViewController.updateTablature()` **chỉ** gọi
`getLayoutPainter().refreshBuffer()` khi cờ `layoutReloaded == true`, tức chỉ
sau khi đổi mức phóng. Lật một bit hiển thị không bật cờ đó, nên `redraw()`
ngay sau dán lại **ảnh đệm cũ** — đúng **BẪY 5**. Mô hình và prefs đã đổi đúng
(mở lại app là thấy), chỉ ảnh trên màn hình là cũ.

Chữa: gọi `refreshLayoutPainter()` **giữa** `updateTablature()` và `redraw()`
ở ba bộ lắng nghe Tab / Lời nhạc / Ghi chú; với Tên hợp âm và Sơ đồ hợp âm thì
chỉ `refreshLayoutPainter()` + `redraw()` (hai action đó **tự** chạy
`updateSong()`; gọi `updateTablature()` lần hai làm `TGNoteImpl.update()` đọc
phải `beatGroup` rỗng → crash).

**Luật rút ra:** hộp thoại nào đổi **nội dung vẽ** của bản nhạc mà muốn thấy
ngay thì `updateTablature()` + `redraw()` là **chưa đủ** — phải chen
`refreshLayoutPainter()` vào giữa.


## 7c. Khôi phục bài đang soạn (T54, 23/11)

| Thứ | Ở đâu |
|---|---|
Bộ lưu/khôi phục | `android/.../manager/recovery/TGSessionRecoveryManager.kt` |
Nơi file nằm | `filesDir/recovery/session.cg` + `session.properties` (xem bằng `adb shell run-as com.jay.chickenguitar ls -l files/recovery/`) |
Đường gọi | `TGActivity.createModules` (tạo + đăng ký listener) · `setupManagers` → `restorePendingSession()` · `onPause` → `flushNow()` · `onDestroy` → gỡ listener |
Thông báo | `TGActivity.showRecoveryNotice()` — Snackbar, chữ `ivory` trên `wood_raised`, nút `amber_on_dark` |

**Luật duy nhất cần nhớ: SỰ TỒN TẠI của file = CÒN VIỆC CHƯA LƯU.** Không so mốc
thời gian, không băm nội dung. Tạo khi có lệnh sửa, xoá khi `action.song.write`
(lưu thật) hoặc `action.song.load` (nạp bài khác). Hệ quả: lưu thật rồi mở lại
thì **không** có thông báo khôi phục — đó là hệ quả tự nhiên, không phải một
nhánh `if` riêng. Khi đi kiểm, `ls files/recovery/` rỗng hay không chính là câu
trả lời, rẻ hơn mọi cách khác.

**BẪY 42 — danh sách "lệnh có sửa bản nhạc" của bộ khôi phục KHÔNG phải một danh
sách.** Nó hỏi thẳng `TGActionAdapterManager.getModeEditGateInterceptor()
.containsActionId(id)` — tức là cờ `isDocumentModifier` trong `TGActionConfigMap`,
cũng là cái sinh ra cổng chặn chế độ. Thêm lệnh sửa nhạc mới vào
`TGActionConfigMap` là **tự động** có lưu tự động. Đừng thêm danh sách thứ hai ở
đây: đó đúng loại lỗi câm mục 2 đã nói.

**BẪY 43 — Uri của SAF KHÔNG sống qua tiến trình, nên đừng đặt lại vào
`TGSafSession` khi khôi phục.** `TGSafOpenHandler`/`TGSafSaveHandler` không gọi
`takePersistableUriPermission`, nên quyền ghi vào Uri đó mất khi app bị giết.
Đặt lại Uri cũ là hẹn sẵn một `SecurityException` đúng lúc người dùng bấm Lưu.
File khôi phục **có** lưu `source.uri` + `source.name` nhưng **chỉ để hiển thị**.
Sau khi khôi phục, bấm Lưu ra hộp "Lưu thành" — đúng và an toàn. Muốn ghi đè lại
file cũ thì phải thêm `takePersistableUriPermission` ở đường mở file trước, đó là
một việc riêng.

**BẪY 44 — tên file SharedPreferences của trang Cài đặt TỪNG chứa versionCode.
ĐÃ CHỮA ở T59b (23/11).** `TGSharedPreferencesUtil.getSharedPreferencesName`
ghép `chickenguitar-<versionCode>.<module>-<resource>`, nên bản mới đọc một file
*khác* và thấy rỗng → mọi tuỳ chọn quay về mặc định sau mỗi lần cập nhật. Nay tên
là `chickenguitar.<module>-<resource>`, và chính hàm lấy tên làm luôn việc
**chuyển dữ liệu** từ các file mang versionCode sang rồi xoá chúng (chạy một lần
mỗi tiến trình). Hệ quả khi đi kiểm: file cần đọc/ghi bằng adb nay là
`shared_prefs/chickenguitar.chickenguitar-settings.xml`, và nó **sống qua**
`install -r`.

**Nhưng đừng xếp BẪY 44 vào nhóm "nợ đang chảy máu":** trang Cài đặt hiện
**không có đường vào** — `TGPreferencesFragmentController` không được ai tham
chiếu (cùng họ với BẪY 31), và trên máy thật `shared_prefs` **không hề có file
settings nào**, tức là chưa ai từng ghi một tuỳ chọn. Bẫy đúng về cơ chế, chưa
gây thiệt hại thật. Sổ nhiệm vụ từng ghi ngược lại.

**`TGStorageProperties.RESOURCE` = `"settings"` và nó KHÔNG có reader riêng.**
`TGPropertiesAdapter` chỉ đăng ký reader cho `TGTransportProperties.RESOURCE` —
mà hằng đó cũng bằng `"settings"`, nên hai lớp dùng chung một đường đọc. Trông
như lỗi, thật ra là cách duy nhất `storage.use.saf.provider` được đọc. Đừng
"dọn" một trong hai hằng đó.

## 7b. Tài khoản, tiền và thiết bị — bản đồ nhỏ nhưng đắt

**Khách = `FirebaseAuth.currentUser == null`.** Không có tài khoản ẩn danh
(anonymous auth) trong dự án, và **đừng thêm**: uid ẩn danh vẫn là uid thật nên
sẽ được cấp trial, đúng cái đang phải chặn.

| Thứ | Đường dẫn | Khi không có tài khoản |
|---|---|---|
Vào app | `activity/SplashActivity.kt` | Vào thẳng `TGActivity`, không còn cổng chặn (T30) |
Đăng nhập | `activity/LoginActivity.kt` + `viewmodel/LoginViewModel.kt` | Có nút "dùng thử không cần tài khoản". Xác minh email vẫn bắt buộc cho ai chọn đăng nhập |
Mời đăng nhập | `manager/premium/PremiumFeatureManager.requireSignedInUser()` | **Cửa duy nhất** cho việc cần danh tính. Mua gói cũng đi qua đây |
Trạng thái premium | `manager/ads/PremiumStatusRepository.kt` | `clearForSignedOutUser()` — khách KHÔNG thừa hưởng cache của tài khoản đã đăng xuất |
Đăng ký thiết bị | `TGActivity.syncSignedInUserSession()` + `manager/device/DeviceManager.kt` | Khách không đăng ký gì |
Ngăn kéo | `drawer/main/TGMainDrawer.java` | Ẩn đổi mật khẩu + số thiết bị, nút cuối thành "Đăng nhập" |

**BẪY 10 — `DeviceManager.registerDeviceForUser` từng từ chối MỌI người ở lần mở
app thứ hai.** Nó hỏi "`device_trials/<deviceId>` có tồn tại không", mà bản ghi
đó sinh ra ngay lúc đăng ký tài khoản. Trước T30 hậu quả là kẹt ở màn đăng nhập
(chính là "BẪY 9" cũ); sau khi gỡ cổng thì sẽ thành **đăng xuất âm thầm và mất
gói đã mua**. Đã sửa: chỉ `status == "disabled"` mới chặn. Chặn lạm dụng trial
nằm ở `RegisterViewModel` và `PremiumFeatureManager.grantTrialIfEligible`, hai
chỗ đó KHÔNG dùng hàm này.

**BẪY 11 — không phải cổng premium nào cũng đi qua `PremiumFeatureManager`.**
`action/impl/storage/TGOpenDocumentAction.java` tự dựng hộp thoại premium riêng
(không premium thì xem quảng cáo xen kẽ rồi vẫn mở được file). Sửa
`PremiumFeatureManager` không đổi được hành vi của nút "Mở".

**BẪY 12 — `TGActivity.loadDefaultSong()` là CODE CHẾT trên đường khởi động.**
Điều kiện gọi nó là `TGDocumentManager.song == null`, mà hàm dựng của
`TGDocumentManager` đã tạo sẵn một bản nhạc rỗng. Đó chính là "trang trắng" người
mới nhìn thấy. T30 thêm một nhánh riêng cho lần mở app đầu tiên
(`TGWelcomeSong`, `app_prefs/t30_first_run_done`) chứ không đảo lại điều kiện cũ
— nó còn đang giữ đường mở file bằng Intent.

**Hai màn duyệt file, không phải một.** `storage.use.saf.provider` (bật sẵn) →
bộ chọn file của Android. Tắt đi → màn duyệt file trong app
(`view/browser/TGBrowserView.java` + `res/layout/view_browser.xml`).

## 8. Dựng, cài, thử

→ Dùng skill `.claude/skills/chickenguitar-build/`. Đừng chép lại câu lệnh bằng tay.

Tóm tắt nếu cần biết: AGP 8.7.3 · Gradle 8.9 · Kotlin 2.0.0 · compile/targetSdk 36
· **minSdk 24** · Java 17. **Java hệ thống là 8, quá cũ — bắt buộc đặt `JAVA_HOME`
về JBR của Android Studio.** Gốc repo git là `app/`, **không** phải thư mục cha.

**BẪY 7 — cử chỉ qua adb.** Cả chuỗi DOWN→MOVE→UP phải nằm trong **MỘT** lệnh
`adb shell`. Mỗi `adb shell input motionevent` là một tiến trình riêng; cách nhau
300–600ms thì hệ thống **huỷ cử chỉ giữa đường**. Toạ độ `adb input` khớp
`screencap`, không cần quy đổi.

**BẪY 19 — ĐÃ HẾT (T37, 22/11). `adb shell input` vẫn không đa chạm, nhưng
`uinput` thì được.** `input motionevent` chỉ nhận `<DOWN|UP|MOVE> x y`, không có
chỉ số ngón. `sendevent` vào `/dev/input/event11` bị chặn (`Permission denied` —
SELinux, không có root). **Đường đi được: lệnh `/system/bin/uinput`**, nó dựng
một màn hình cảm ứng **ảo** và `/dev/uinput` thì user `shell` ghi được (nhóm
`uhid`). Bộ sinh cử chỉ: `misc/testing/gen_multitouch.py` — đã dùng để kiểm
cuộn hai ngón và chụm phóng của T37 trên máy thật.

Hai bẫy con của đường này, đọc kỹ trước khi dùng (chép ở đầu file đó):
- **Toạ độ bị XOAY.** Bảng cảm ứng báo theo khung DỌC: `screenX = rawY`,
  `screenY = 1439 − rawX`. Quên là cú kéo ngang thành cú kéo dọc, và nhìn từ
  ngoài y hệt "hai ngón không chạy".
- **Độ trễ sau `register` chính là độ lệch đồng hồ của sự kiện.** Mọi sự kiện
  bơm vào mang dấu thời gian lúc đăng ký thiết bị, nên để trễ 1500ms là
  `getDownTime()` chậm 1500ms và `GestureDetector` bắn **nhấn-giữ ngay lập tức**
  (nó hẹn giờ theo `downTime + 500ms`, đã qua từ lâu). Giữ độ trễ ở **250ms**.

**BẪY 26 — md5 của ẢNH CHỤP CẢ MÀN HÌNH không bao giờ trùng nhau.** Thanh trạng
thái có **đồng hồ**, nên hai ảnh chụp cách nhau một phút đã khác md5 dù bản nhạc
y hệt. Chứng minh "hoàn tác trả lại đúng từng điểm ảnh" phải **cắt lấy vùng bản
nhạc** rồi mới băm — ở máy này `(0, 250)–(2304, 1000)` là đủ, cắt bằng Pillow
(có sẵn trong Python hệ thống, nhưng **đừng chạy `python -I`**: `-I` bỏ
`site-packages` nên `import PIL` hỏng).

**Mở bài thật bằng Intent: phải chép file vào THƯ MỤC RIÊNG của app.**
`file:///sdcard/Download/...` trả về `EACCES (Permission denied)` (scoped
storage), và `/sdcard/Android/data/com.jay.chickenguitar/` cũng không đọc được
khi file do user `shell` tạo. Đường chạy được, bản debug nên có `run-as`:
`adb shell 'run-as com.jay.chickenguitar sh -c "mkdir -p /data/data/com.jay.chickenguitar/files/t && cat <nguon> > /data/data/com.jay.chickenguitar/files/t/a.cg"'`
rồi `am start -a android.intent.action.VIEW -d 'file:///data/data/com.jay.chickenguitar/files/t/a.cg' -t application/x-tuxguitar`.

**BẪY 30 — `force-stop` rồi bắn lại Intent thì app mở ra BÀI TRỐNG, không phải bài
trong Intent.** Đã mất thời gian vì nó (T41 việc 2): mọi ảnh chụp sau đó là một ô
nhịp rỗng, tempo 120, tên "ChickenGuitar" hay "Chưa có tên." — nhìn từ ngoài y hệt
"bản sửa làm hỏng việc mở file". Ba chi tiết, cả ba đều cần:

- Thêm `-n com.jay.chickenguitar/…TGActivity` vào lệnh VIEW thì Android **đưa tác vụ
  cũ lên trước** (`Activity not started, its current task has been brought to the
  front`) và **bỏ luôn Intent**. Phải bắn `am start -a VIEW -d … -t …` **không có
  `-n`**, và **về màn hình chính trước** (`input keyevent 3`).
- Khi đó hiện **hộp "Mở bằng"**, phải chạm biểu tượng ChickenGuitar rồi "Chỉ một
  lần". Ngay sau một lần `install -r` hoặc `force-stop`, hộp này **không hiện ở lần
  bắn đầu tiên** — bắn lại lần hai thì hiện.
- Mở theo đường này, app ra ở **cửa sổ NỔI** của Samsung (chỉ chiếm góc trái màn
  hình). Phải chạm nút mở rộng toàn màn ở `(533, 88)` trước khi đo bất cứ thứ gì.

**Luôn `screencap` và XEM ảnh để xác nhận đúng bài đã mở trước khi bắt đầu phép thử.**

**HẾT ĐÚNG TỪ T45a (23/11): SỐ Ô NHỊP KHÔNG CÒN MÀU ĐỎ.** Nay nó là sắc thép
(`@color/song_measure_number` = `#4E5F6B` ở chế độ sáng, `#6E7C88` ở chế độ tối).
Thứ duy nhất còn đỏ trên bản nhạc là **nốt đang phát**. Muốn dò số ô nhịp bằng màu
thì lọc theo hai giá trị trên và nhớ chúng đổi theo chế độ; hoặc tạm đặt
`song_measure_number` về đỏ trong lúc đo. Đoạn dưới giữ lại vì lập luận vẫn đúng.

**Đo vị trí cuộn: dùng CHỮ SỐ Ô NHỊP, đừng đếm vạch nhịp.** Số ô nhịp TỪNG là
thứ duy nhất màu đỏ trên bản nhạc (`r>150, g<90, b<90`), nên tìm bằng Pillow chỉ vài
dòng và **không bao giờ bắt nhầm**. Dò vạch nhịp bằng "cột tối liền mạch" thì bắt
nhầm chân nốt và **bỏ sót** vạch thật, đã làm kết luận sai một lượt ở T41 việc 2.
Dãy toạ độ x của các số ô nhịp trước/sau một cú phóng cho ra **ngay** hệ số phóng
(tỉ số khoảng cách) lẫn câu trả lời "chỗ đang xem có giữ nguyên không" (so toạ độ
sau với toạ độ trước nhân hệ số đó).

**Phép đo phải làm ở chế độ Soạn.** Ở Xem và Phát bản nhạc bị **phối cảnh** bóp méo
theo trục x, nên toạ độ trên ảnh chụp không còn tỉ lệ thẳng với toạ độ bố cục.

**Phím Back THOÁT hẳn Activity.** Không có hộp thoại hỏi lại. Đóng hộp thoại thì
chạm ra ngoài, đừng `input keyevent 4`. Câu cũ ở đây là "và **mất bài đang
soạn**" — **từ T54 không còn đúng**: `onPause` ghi file khôi phục nên lần mở sau
bài trở lại (mục 7c). Vẫn nên tránh Back khi đang đo, vì nó làm app mở lại ở chế
độ Xem và cuộn về đầu bài.

**BẪY 8 — luôn truyền `-s R52Y509V2CY`.** Có một emulator thứ hai trạng thái
`unauthorized`; thiếu `-s` là lệnh đi sai máy hoặc báo lỗi mơ hồ.

**BẪY 9 — ĐÃ HẾT (T30, 16/11).** Màn đăng nhập từng chặn mở app từ launcher.
Giờ mở từ launcher là vào thẳng bản nhạc. Gốc rễ xem BẪY 10 ở mục 7b.

## 9. Những thứ nguy hiểm

- `_secrets/` giữ bản sao keystore upload. Bản phát hành đang ký bằng
  `~/.android/debug.keystore` — **mất nó là app không bao giờ cập nhật được
  trên Play nữa.** Đang nợ: chuyển sang keystore đàng hoàng.
- **Không bao giờ để quảng cáo thật chạy trên máy dev.** AdMob tính là lưu lượng
  gian lận → khoá tài khoản. Bản debug dùng mã test hoặc không quảng cáo.
- `google-services.json` còn sót `app.tuxguitar.android` — nợ phải xoá.

## 10. Trạng thái công việc

→ `docs/TASKS.md` (sổ nhiệm vụ) · `docs/worklog/` (điểm dừng của từng nhiệm vụ
đang chạy — **đọc file worklog trước khi tiếp tục một nhiệm vụ dở**).
Thiết kế: canvas 9 bảng, link trong `TASKS.md`.

## BẪY 56 — `adb.exe` là chương trình Windows, đừng đưa nó đường dẫn kiểu MSYS

`export MSYS_NO_PATHCONV=1` chỉ ngăn Git Bash tự dịch đường dẫn; nó **không**
dạy `adb.exe` đọc được `/d/...`. Chạy `adb install /d/01_PROJECTS/.../app-debug.apk`
nhận về `failed to stat ... No such file or directory` — nghe như hỏng APK, thật
ra chỉ sai kiểu đường dẫn.

**Luật: đường dẫn phía MÁY TÍNH đưa cho `adb` luôn viết kiểu Windows
(`D:/01_PROJECTS/...`). Đường dẫn phía ĐIỆN THOẠI (`/sdcard/...`) mới là thứ cần
`MSYS_NO_PATHCONV=1` để khỏi bị dịch.** Một lệnh `adb push` dùng CẢ HAI kiểu
trong cùng một dòng — đó là chỗ dễ nhầm. Gặp lúc làm T69, mất một lượt dựng.

## BẪY 57 — `docs/ORIENT.md` LẪN cả NFC lẫn NFD, đừng tin ghi chú cũ

Trước đây sổ ghi "TASKS.md là NFC, ORIENT.md là NFD". **Nửa sau không còn đúng:**
đo ngày 29/11 thì ORIENT.md không thuần dạng nào cả. Hệ quả: một phép thay chuỗi
tiếng Việt chuẩn hoá về NFD có thể **khớp không ra gì** ở đoạn NFC, và ngược lại —
im lặng, không báo lỗi.

**Luật: trước mỗi lần sửa tiếng Việt trong tài liệu, ĐO dạng của chính tệp đó
ngay lúc ấy, đừng tra ghi chú.** Và luôn `assert` số lần khớp thay vì tin là có.
Nếu chỉ nối thêm vào cuối tệp thì không vướng chuyện này.

## BAY 58 - Noi may qua Wi-Fi: TEN MAY DOI, moi brief cu deu sai

06/12/2026: cap USB cua chu du an hong. Chuyen sang go loi qua Wi-Fi. Ket noi
duoc, nhung **ten dung de goi may da doi**:

- Qua cap:  `adb -s R52Y509V2CY ...`
- Qua Wi-Fi: `adb -s 192.168.120.80:37775 ...`

Ten cu **khong con dung duoc**: `adb -s R52Y509V2CY shell echo` tra ve
`device 'R52Y509V2CY' not found`. Moi brief tu T80 den T89 deu ghi ten cu - phai
sua truoc khi giao viec, neu khong agent se tuong may khong cam.

**Cach noi lai (may nay DA ghep noi tu truoc, khong can ma):**
1. Tren tablet: Cai dat -> Tuy chon nha phat trien -> **bam vao CHU** "Go loi
   qua Wi-Fi" (khong phai nut gat) -> doc dong "Dia chi IP va Cong".
2. `adb connect <IP>:<cong>` roi `adb devices -l` de xac nhan.
3. Doi chieu dung may: `adb -s <IP>:<cong> shell getprop ro.serialno` phai ra
   `R52Y509V2CY`. **Luon lam buoc nay** - dia chi IP khong noi len may nao.

**Cong DOI moi lan tat/bat go loi khong day hoac khoi dong lai may.** Thay
`device not found` giua chung thi hoi lai chu du an so cong moi, dung doan.

**Khong doan cong:** 5555 / 5037 / 39000 deu bi tu choi. "Connection refused"
la tin TOT (hai may thay nhau, sai cong); "timed out" moi la hong mang.

May: Galaxy Tab S10 FE (`SM_X520`, `gts10fewifi`), Android **16**.

## BẪY 59 — strings.xml tiếng Việt lẫn hai kiểu Unicode (NFC + NFD)

`res/values-b+vi/strings.xml` **không thuần kiểu nào**: phần lớn dấu tiếng Việt được
lưu tách rời (NFD: "i" + dấu nặng rời), nhưng ~153 ký tự lại ở dạng liền (NFC).
Đo bằng `unicodedata.normalize`: độ dài file 56750, NFC 53774, NFD 56903.

Hậu quả khi làm việc: **so chuỗi văn bản tiếng Việt với file này sẽ trượt**.
Một lệnh `sed`/`replace` gõ dấu bằng bàn phím (ra NFC) không khớp dòng trong file (NFD),
báo "không tìm thấy" dù mắt nhìn thấy đúng chữ đó.

Cách làm đúng: **khoá theo tên chuỗi (ASCII)**, không khoá theo giá trị tiếng Việt —
`<string name="abc">.*?</string>` rồi thay cả dòng.

KHÔNG liên quan nợ X2. Chủ dự án đã xác nhận 06/12: chữ tiếng Việt hiện
thiếu trong một số bài là do **dữ liệu bài cũ đã sai sẵn**, không phải lỗi mã.
Sửa dữ liệu bài rồi mở lại thì hiển thị bình thường. Các bài trong máy chưa sửa hết,
nên ẢNH CHỤP MỘT BÀI CŨ KHÔNG PHẢI BẰNG CHỨNG LỖI. Đừng nêu lại chuyện này.

## BẪY 58b — địa chỉ wifi đổi theo mạng

06/12 đổi mạng: `192.168.120.80:37775` → `192.168.1.8:39189`.
`adb` không nằm trong PATH mặc định: `export PATH="$PATH:/c/Users/THANH/AppData/Local/Android/Sdk/platform-tools"`.
Git Bash nuốt đường dẫn `/sdcard/...` trong lệnh adb → dùng `//sdcard/...`.
Gói trên máy là `com.jay.chickenguitar` (KHÔNG phải `app.chickenguitar.android.debug`).


## BẪY 62 — `adb install -r` xoá phiên làm việc, app mở lại thành bài trống

Sau khi cài lại APK, ChickenGuitar **không** khôi phục bài đang mở; nó mở một bài
trống tên "Chưa có tên." ở ♩=120. Nhìn thoáng qua rất giống app vẫn đang mở bài cũ.

Ngày 06/12 tôi so hai bản PDF cũ/mới để xem việc gỡ iText có làm hỏng gì không.
Bản "cũ" ra một trang giấy gần trắng, và suýt nữa tôi kết luận "bản cũ hỏng hoàn
toàn" — trong khi thật ra nó xuất đúng **bài trống** đang mở.

**Luật: sau mỗi lần `adb install`, chụp thanh tiêu đề để chứng minh đang mở đúng
bài, TRƯỚC khi đo bất cứ thứ gì.** Đây là cùng một căn bệnh với luật đã ghi ở T88
(phải chụp nút Phát trước và sau mỗi đợt đo nhịp) — chứng minh trạng thái trước,
rồi mới đo.

## BẪY 58d — ƯU TIÊN CÁP USB (chủ dự án chốt 06/12)

> *"tôi vừa kết nối lại bằng cáp, nếu cáp tốt hơn thì bạn có thể chọn cáp, tuỳ bạn."*

**Cắm cáp thì máy hiện thẳng theo số serial, không có cổng để đổi:**

```
adb -s R52Y509V2CY shell ...
```

Vì sao bỏ Wi-Fi làm đường chính: trong **một phiên làm T88**, kết nối không dây đứt
**ba lần** — cổng đổi 39189 → 41553 → 40705, và một lần máy ngủ làm tắt hẳn gỡ lỗi
không dây, phải làm phiền chủ dự án đi đọc số. Một đợt kiểm T88 cần ~40 lượt chụp
liên tục; đứt giữa đợt là mất cả đợt đo.

Chỉ quay về Wi-Fi khi không cắm được cáp — lúc đó dùng BẪY 58c.

## BẪY 58c — ĐỪNG hỏi chủ dự án địa chỉ wifi, tự tìm bằng mDNS

**Cổng gỡ lỗi không dây đổi mỗi lần máy bật/tắt mục đó**, kể cả khi IP không đổi.
06/12 trong cùng một phiên: `39189` → `41553`, IP vẫn `192.168.1.8`.

Trước khi làm phiền chủ dự án đi đọc số trên máy, chạy:

```
adb mdns services
# adb-R52Y509V2CY-MxMLyf  _adb-tls-connect._tcp  192.168.1.8:41553
```

Máy đã ghép đôi (pair) rồi thì nó tự quảng bá địa chỉ hiện tại qua mDNS, lấy xong
`adb connect <ip>:<cong>` là vào. **Luôn xác minh bằng `getprop ro.serialno` phải
ra `R52Y509V2CY`** — kết nối đúng cổng mà sai máy thì mọi kết luận sau đó là rác.

Chỉ hỏi chủ dự án khi `adb mdns services` ra danh sách rỗng (lúc đó máy thật sự
đã tắt gỡ lỗi không dây, hoặc không cùng mạng).

## BẪY 60 — CHỈ ĐƯỢC TEST TRÊN MỘT BÀI DUY NHẤT (chủ dự án chốt 06/12)

> *"bài đó tôi đã sửa lỗi hiển thị Tiếng Việt. bây giờ dùng bài đó làm bài hát
> test. các bài khác chưa sửa thì không được dùng test tránh nhầm lẫn."*

**Bài test duy nhất:**

```
/sdcard/ChickenGuitar-Test/hoa nở không màu.cg
```

Chủ dự án tự tay sửa lỗi hiển thị tiếng Việt cho bài này rồi lưu lại 06/12/2026.
Đã kiểm: tiêu đề `HOA NỞ KHÔNG MÀU` và toàn bộ lời đủ dấu, tệp dạng NFC sạch.
Trong thư mục có sẵn tệp `DOC-TRUOC-KHI-TEST.txt` nhắc lại luật này ngay trên máy.

**CẤM dùng để test:**

| Chỗ | Vì sao |
|---|---|
| `/sdcard/Download/*.cg` (13 tệp) | Tài sản chủ dự án, **bất khả xâm phạm**. Đếm trước và sau mỗi phiên, phải luôn là 13 |
| `/sdcard/Download/Zalo/ChickenGuitar_new/` (**42 tệp**, mới biết 06/12) | **Chưa sửa lỗi tiếng Việt.** Test trên đó sẽ ra kết luận sai |

**Bản `.gp5` gốc của chính bài test** vẫn nằm trong thư mục Zalo đó
(`HOA NỞ KHÔNG MÀU.gp5`, ngày 01/05/2026) — **đừng mở bản đó**. Định dạng `.gp5`
làm mất chữ tiếng Việt hai dấu lúc đọc vào, nên mở nó ra là quay lại đúng dữ liệu
hỏng. Luôn dùng bản `.cg`.

**Vì sao chuyện này quan trọng hơn nó trông:** trước 06/12 các Agent test trên bài
bất kỳ đang mở sẵn, rồi nhìn thấy chữ mất dấu và **tưởng là lỗi mã**. Tôi đã nêu
nhầm đúng chuyện đó với chủ dự án một lần. Chữ mất dấu trên một bài CŨ là **dữ
liệu sai**, không phải bằng chứng lỗi.

**Lưu ý khi cài bản thử:** cài APK là giết tiến trình, và app **không khôi phục
bài đang mở sau khi khởi động lại** (`files/recovery` rỗng). Nên sau mỗi lần cài,
phải **tự mở lại bài test** rồi mới đo — đừng đo trên bài trống "Chưa có tên."
rồi kết luận "cuộn không có gì xảy ra".

## BẪY 61 — kapt hỏng lần đầu sau khi THÊM tệp Java mới

Thêm một tệp `.java` mới vào `ChickenGuitar-android` rồi chạy
`./gradlew :apk:assembleDebug` lần đầu có thể hỏng với:

```
kaptGenerateStubsDebugKotlin: unresolved supertypes: TGActivityResultHandler
```

**Chạy lại ngay, không sửa gì, là BUILD SUCCESSFUL.** Sự cố nhất thời của kapt,
không phải lỗi mã. Nó trông y như lỗi thật nên dễ làm người ta đi sửa nhầm.


## BẪY 63 — giá trị mặc định trong mã Java KHÔNG phải giá trị app đang chạy

Module `ChickenGuitar-gtp` có `GTPSettings.DEFAULT_CHARSET = "UTF-8"` và
`GTPSettingsManager` lấy `System.getProperty("file.encoding")` làm mặc định. Đọc mã
thì tưởng app chạy bằng UTF-8. **Sai.** Tệp cấu hình đóng gói kèm app,
`common/ChickenGuitar-gtp/share/chickenguitar-gtp.cfg`, ghi sẵn:

```
charset=ISO-8859-15
```

và nó **đè lên** mọi mặc định trong mã. Mỗi module trong `common/*/share/*.cfg` đều có
thể làm việc này.

**Luật:** trước khi kết luận "app đang dùng giá trị X" vì đọc thấy trong mã Java,
phải tìm `share/*.cfg` của module đó. Giá trị thật chỉ biết được bằng cách **đo trên
máy chạy**, không phải bằng cách đọc hằng số.

## BẪY 64 — đừng tự tạo ra điều kiện hỏng rồi tưởng mình tìm ra lỗi

Dựng khung thử trên PC để kiểm một nghi vấn là tốt. Nhưng ở T97 tôi chạy khung thử đó
với `-Dfile.encoding=UTF-8` — một tham số **tôi tự thêm vào** vì tôi *tin* Android là
UTF-8. Khung thử ra đúng triệu chứng tôi dự đoán, tôi sửa mã, rồi còn chạy phép hoàn
nguyên và thấy "trước hỏng, sau hết hỏng". Mọi dấu hiệu đều nói tôi đúng.

Máy thật bác bỏ sạch: bản **chưa sửa** vẫn chạy đúng.

**Luật:** mọi tham số môi trường mà tôi tự đặt trong khung thử (`-D...`, biến môi
trường, bảng mã, múi giờ, ngôn ngữ) đều là **giả thiết chưa kiểm**, không phải sự
thật. Trước khi tin kết quả khung thử, phải **đo chính giá trị đó trên thiết bị**.
Và phép hoàn nguyên chỉ có giá trị **trên thiết bị thật** — hoàn nguyên bên trong một
khung thử sai chỉ chứng minh khung thử nhất quán với chính nó.

Cách đo giá trị thật trên máy, không cần sửa app:

```bash
javac -d dex Enc.java && d8 --output dex dex/Enc.class
adb -s <serial> push dex/classes.dex //data/local/tmp/enc.dex
adb -s <serial> shell "CLASSPATH=/data/local/tmp/enc.dex app_process / Enc"
```

Lưu ý: cái này chạy **ngoài** tiến trình app, nên nó cho biết giá trị của hệ điều
hành chứ **không** cho biết giá trị app đang dùng (xem BẪY 63 — tệp `.cfg` đè lên).
Muốn biết app dùng gì thì phải đặt một dòng `System.out.println` tạm rồi đọc `logcat`.

---

## BẪY 65 — âm thanh câm mà KHÔNG lỗi: router kênh MIDI rỗng trước lần phát đầu

**Đã cắn một lần (T100, 07/12), chủ dự án là người phát hiện.**

Triệu chứng: mới mở app, chưa phát bản nhạc lần nào → mở hộp **Máy gõ nhịp**, bấm phát
→ **không có tiếng**. Phát bản nhạc một lần rồi quay lại → kêu bình thường.

### Vì sao khó tìm

`MidiChannelRouter.sendNoteOn` **im lặng bỏ qua** khi không có kênh cho `channelId`.
Không ngoại lệ, không log, không gì cả. Và `AudioTrack` của app **vẫn ở trạng thái
`started`** nên nhìn `dumpsys audio` thì tưởng âm thanh đang chạy tốt.

Thêm một lớp đánh lừa nữa: `playSingleBeat` có câu
`if (percChannel >= 0 && getOutputTransmitter() != null)`. Cả hai vế đều **đúng** lúc
câm — `percChannel=2` hợp lệ, transmitter không bao giờ null (nó tự tạo). Nên đọc mã
thì thấy mọi thứ ổn.

### Gốc thật (đo trên máy, không phải suy luận)

```
loadSettings xong              | outputPort=false | routerIds=[]
loadedSong truoc resetChannels | outputPort=false | routerIds=[]
loadedSong sau ensurePercussion| outputPort=false | routerIds=[] | songChannels=2
```

Lúc khởi động, `TGTransportAdapter.loadSettings()` gọi `openOutputPort(...)` nhưng
**không mở được cổng nào** — plugin `MidiOutputPortProvider` nối vào sau đó. Không cổng
⇒ không bộ phát âm ⇒ `MidiPlayer.updateChannels()` gọi `openChannel()` trả `null` cho
**mọi** kênh ⇒ không kênh nào vào router. Và `loadOutputPort()` lúc mở được cổng thì
**không hề nối lại kênh**.

Sửa: trong `MidiPlayer.loadOutputPort()`, gọi `updateChannels()` ngay sau
`setMidiSynthesizer(...)`, bọc `try/catch` riêng để lỗi nối kênh không làm vứt bỏ một
cổng đang tốt. Đây là **điểm duy nhất** trong dự án mà "bộ phát âm vừa sẵn sàng" xảy ra.

Sau khi sửa, cùng phép đo: `routed=true | routerIds=[1, 2]`.

### Luật rút ra

1. **Không chỉ máy gõ nhịp.** Mọi thứ phát tiếng qua router đều câm trước lần phát đầu:
   `MidiPlayerCountDown` (đếm nhịp vào bài), tiếng thử khi chạm nốt lúc soạn nhạc. Lần
   sau gặp báo lỗi "không có tiếng" nào, **kiểm `getChannelRouter().getMidiChannelIds()`
   TRƯỚC** mọi thứ khác.
2. **`AudioTrack started` KHÔNG chứng minh app đang ra tiếng.** Nó chỉ chứng minh đường
   ống mở. Đừng dùng `dumpsys audio` để kết luận "âm thanh chạy tốt".
3. Hai điều kiện `percChannel >= 0` và `transmitter != null` **không đủ** để nốt tới nơi.
   Thiếu vế thứ ba: router phải có kênh.

### Và luật về cách làm, quan trọng hơn cả lỗi này

Lần này làm **đúng thứ tự: đặt máy đo → đo → mới sửa**. Hai giả thuyết đầu của tôi đều
bị chính số đo bác bỏ:

| Giả thuyết | Số đo bác thế nào |
|---|---|
| "chưa mở bộ tiếng" | `AudioTrack state:started` — đường âm thanh đang sống |
| "sai thứ tự `resetChannels` / `ensurePercussionChannel`" | nếu vậy `routerIds` phải là `[1]`, đo ra `[]` — **không kênh nào** được nối |

Nếu sửa theo giả thuyết thứ hai thì đã đổi thứ tự lệnh trong
`TGUpdateLoadedSongController`, lỗi vẫn còn, và lại thêm một lần "sửa rồi hoàn nguyên".
**Máy đo rẻ hơn một lần hoàn nguyên.** Xem thêm BẪY 64.

---

## BẪY 66 — con số tương phản ghi trong `colors.xml` KHÔNG đúng cho hộp thoại kính

Chú thích ở đầu `res/values/colors.xml` ghi tỉ lệ tương phản của từng màu chữ. Những con
số đó tính trên **nền giấy** `#FFFBF5`. Mọi hộp thoại của app lại dùng nền kính
`rounded_dialog_bg_16dp_20per` — `#EBF4EBD9` (sáng) và `#EB3A2E24` (tối), tức kính **92%
đục**, nên màu nền thật là kính **dán lên** cái gì đang nằm dưới, không phải màu giấy.

Nền thật sau khi dán, đo 07/12/2026:

| Chế độ | Nền kính thật | `colorPrimary` `#A85C00` | `colorSecondary` |
|---|---|---|---|
| Sáng | `#F5ECDB` | **4,27:1 — KHÔNG ĐẠT** (chú thích ghi 5,0:1) | 5,48:1 đạt |
| Tối | `#392D23` | — | 9,02:1 đạt |

**Luật:** sắp đặt màu chữ trong một hộp thoại thì **tự dán kính lên nền thật rồi mới tính
tương phản**, đừng tra bảng chú thích. Lệch tới 0,7 điểm là đủ để rơi từ đạt xuống không đạt.

---

## BẪY 67 — Đổi ngôn ngữ CÓ THỂ giết hẳn tiến trình app, và không đoán trước được

Đo trên Galaxy Tab S10 FE, Android 16, 07/12/2026 — **năm lần, hai kết quả khác nhau**:

| Lần | pid trước | pid sau | Tiến trình |
|---|---|---|---|
| 1 | 16442 | 17452 | **chết** |
| 2 | 20904 | 21626 | **chết** |
| 3 | 21626 | 21626 | sống |
| 4 | 22758 | 22758 | sống |
| 5 | 25537 | 25537 | sống |

Cùng một thao tác, cùng một máy, cùng một bản dựng. Nên **không có cách nào biết trước**
lần này app sẽ sống hay chết, và phải viết mã như thể nó LUÔN chết.

**Hệ quả phải nhớ:**

- Mọi thứ chỉ nằm trong bộ nhớ đều mất. Bản nhạc sống sót **không phải** vì app giữ được
  nó, mà vì T101 đã ép ghi nó ra tệp khôi phục **trước** khi đổi.
- Biến `static` / `companion object` **không** dùng để truyền trạng thái qua lần đổi ngôn
  ngữ được. Phải đi qua `SharedPreferences`, và phải `commit()` chứ không `apply()`.
- Muốn giữ thứ gì qua lần đổi ngôn ngữ thì phải **ghi ra đĩa**, không có đường tắt. Đó là
  lý do T102 (giữ chế độ) rẻ — chỉ một chuỗi — còn giữ **lịch sử hoàn tác** thì đắt: phải
  tuần tự hoá cả chồng hoàn tác.

**Đừng suy từ tài liệu.** Tài liệu Android nói per-app locale làm "Activity recreate"; số đo
trên máy thật nói tiến trình chết. Đo trước, đừng đoán.

**Quyết định của chủ dự án 07/12/2026:** không lưu lịch sử hoàn tác qua lần đổi ngôn ngữ.
Thay vào đó hiện hộp xác nhận báo trước rằng lịch sử hoàn tác sẽ mất (T103 phần 2).

---

## BẪY 68 — Ghi cứng `ThemeOverlay.AppCompat.Light` cho trình đơn tràn

Đo pixel từ ảnh chụp máy thật, 07/12/2026, trình đơn ba chấm trên thanh công cụ chính:

| Chế độ | Nền trình đơn | Chữ | Tương phản |
|---|---|---|---|
| Sáng | `#F2EDF6` | `#1F1F20` | 14,29:1 đạt |
| **Tối** | `#211F25` | `#000000` | **1,29:1 — gần như không đọc được** |

Gốc: `res/layout/activity_tg.xml` ghi cứng `app:popupTheme="@style/ThemeOverlay.AppCompat.Light"`.
Ở chế độ tối, **chữ** vẫn lấy màu tối của bản Light còn **nền** cửa sổ popup lại đi theo
chế độ tối — hai bên lệch nhau, ra chữ đen trên nền đen.

**Luật:** bất cứ `*Theme` / `ThemeOverlay` nào ghi thẳng `.Light` hay `.Dark` vào layout
đều là một chỗ **không** đi theo chế độ sáng/tối. Phải để tài nguyên tự chọn qua thư mục
(`res/values` và `res/values-night`), đừng ghi cứng.

**Và một bài học về cách kiểm:** lần đầu tôi đo chỗ này, tôi giả định "nền tối thì chữ
phải sáng hơn nền" nên lấy pixel sáng nhất làm màu chữ — ra 1,22:1 nhưng với cặp màu
ngược. Chỉ khi in cả một hàng pixel ra xem mới thấy **chữ tối hơn nền**. Đo tương phản
thì **đừng giả định bên nào sáng hơn**: lấy cả dải pixel ra nhìn trước.

Người phát hiện: chủ dự án, bằng mắt, sau khi tôi đã báo "chế độ tối đều đạt".

---

## BẪY 69 — `TGMainMenu.forceShowIcons` xoá sạch màu nhuộm của MỌI icon menu

`src/app/chickenguitar/android/menu/controller/impl/fragment/TGMainMenu.java`, hàm
`forceShowIcons(Menu)`, được gọi ngay sau `inflater.inflate(R.menu.menu_main, menu)`.
Khối thứ hai của nó duyệt **mọi** mục rồi gọi:

```java
item.getIcon().mutate();
item.getIcon().setTintList(null);
```

Nghĩa là **mọi `app:iconTint` đặt trong `res/menu/menu_main.xml` đều bị xoá ngay lập tức.**

Đây là lý do T105 (đặt `app:iconTint` cho ba mục tràn) **không có tác dụng nào trên máy**,
dù mã trông đúng và build thành công. T106 mở ngoại lệ cho đúng ba mục tràn, giữ nguyên
việc xoá cho các mục hiện thẳng trên thanh công cụ (chúng nằm trên nền gỗ tối ở cả hai
chế độ nên phải dùng màu gốc).

**Luật rút ra:** trước khi đặt bất kỳ thuộc tính tạo kiểu nào trong `menu_main.xml`, kiểm
xem `forceShowIcons` có xoá nó không. Và không bao giờ kết luận "đã sửa" từ việc build xong.

---

## BẪY 70 — `?attr/...` trong `menu_main.xml` được giải theo theme THANH CÔNG CỤ, không theo chế độ sáng/tối

`res/layout/activity_tg.xml` dòng 27 đặt `app:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar"`
cho thanh công cụ. Đó là **cố ý** (thanh công cụ luôn là nền gỗ tối ở cả hai chế độ) và
không được đổi.

Hệ quả ít ai ngờ: trình đơn tràn được thổi phồng dưới theme đó, nên một thuộc tính như
`?attr/colorOnSurface` trong `menu_main.xml` **luôn** giải ra bảng màu sáng-trên-tối —
tức màu kem `#F5EDE1` — ở **cả hai** chế độ. Nó không hề đi theo `values-night/`.

Đo được trên máy sau T105+T106:

| Chế độ | Nền popup | Màu icon ra thật | Tương phản |
|---|---|---|---|
| Tối  | `#211F25` | `#F5EDE1` | 14,03:1 ✓ |
| Sáng | `#F2EDF6` | `#F5EDE1` | **1,01:1 ✗** |

Chữa đúng ở T107: tham chiếu thẳng `@color/overflow_icon_tint`, có cặp `values/` +
`values-night/`. Một `@color/...` được giải theo **cấu hình tài nguyên** (ngày/đêm), không
theo theme đang thổi phồng — nên nó thoát khỏi bẫy này.

**Luật rút ra:** trong `res/menu/**` và trong bất kỳ layout nào nằm dưới một
`ThemeOverlay` ghi cứng sáng hoặc tối, **đừng dùng `?attr/`** để lấy màu đi theo chế độ.
Dùng `@color/` có bản `values-night/`.

**Và:** chữa được một chế độ không có nghĩa là xong. Mỗi lần sửa màu, phải đo **cả hai**
chế độ trước khi nói đã xong. T106 nếu đẩy lên một mình thì đã đổi một lỗi lấy một lỗi.
