# Rà soát UI/UX — ChickenGuitar (Android Views + XML)

Ngày rà soát: 2026-11-14
Người rà soát: Claude (chuyên gia UI/UX Android) — **chỉ đọc code, không sửa bất kỳ file nào**

## Phạm vi đã đọc

| Nơi | Đã đọc |
|---|---|
| `res/layout/` | 64 file layout — đọc chi tiết 20 file chính, quét toàn bộ 64 file bằng grep có kiểm chứng |
| `res/values/` | `styles.xml`, `colors.xml`, `dimens.xml`, `attrs.xml`, `bool.xml`, `refs.xml`, `values-night/colors.xml`, `values-w820dp/dimens.xml`, `values-v19/bool.xml`, `values-small/` |
| `res/drawable/`, `res/drawable-night/` | Danh sách đầy đủ + nội dung các drawable nền và icon tiêu biểu |
| `res/menu/`, `res/xml/`, `res/color/` | `menu_main.xml`, `preferences_main.xml`, danh sách còn lại |
| `src/.../activity/` | `TGActivity.kt` (605 dòng), `LoginActivity.kt`, `SplashActivity.kt` |
| `src/.../view/` | `TGTabKeyboard.java`, `TGDialogUIUtils.java`, `TGViewOptionsDialogController.java`, `TGSongViewGestureDetector.java`, quét toàn bộ 35 dialog controller |
| `src/.../drawer/` | `TGDrawerManager.java`, `TGSingleFragmentLayout.java`, danh sách `drawer/main/` |
| Build | `AndroidManifest.xml`, `build.gradle` |

Những chỗ tôi **chưa kiểm chứng được** (không chạy app, không có ảnh chụp màn hình thật) đều được ghi rõ bằng dòng *“Chưa kiểm chứng”*.

---

## Tóm tắt một câu

Nền móng kỹ thuật đã hiện đại hơn mức trung bình (theme kế thừa **Material 3 DayNight**, có `values-night`, có ViewBinding, targetSdk 36), nhưng **lớp sơn bên trên bị vẽ tay bằng mã màu cứng và nền trong suốt**, nên: chế độ Sáng gần như không dùng được ở 33 hộp thoại, bảng màu đã viết sẵn chưa được nối vào theme, mọi vùng chạm đều dưới 48dp, và **không có một dòng layout nào dành riêng cho máy tính bảng** — tức người dùng chính của app đang dùng đúng cái layout của điện thoại bị kéo giãn.

---

# A. MỨC NẶNG

## A1. Chữ trắng trên nền sáng — 33 hộp thoại không đọc được ở chế độ Sáng

**Hiện trạng**

Toàn bộ hộp thoại dùng chung một công thức “kính mờ” tự vẽ:

- `res/drawable/rounded_dialog_bg_16dp_80per.xml:4` — nền là xanh dương **trong suốt 30%** `#4D2196F3`
- `res/drawable/rounded_dialog_bg_16dp_20per.xml:3` — nền là trắng **trong suốt 10%** `#1AFFFFFF`
- `res/drawable/rounded_top_bg.xml` và `rounded_bottom_bg.xml` — **không có `<solid>`**, chỉ có viền; dòng `<solid android:color="?attr/colorSurface" />` đã bị comment
- Chữ bên trong luôn trắng cứng: `@color/text_color_white` = `#FFFFFF` (`res/values/colors.xml:51`), `@color/title_text_color_white` = `#FFFFFF` (`colors.xml:53`) — **hai màu này không có bản `values-night`, tức luôn trắng ở cả hai chế độ**

Dùng ở 33 file. Ví dụ kiểm chứng được:

- `res/layout/dialog_view_options.xml:4` (nền 30% xanh), `:15` (tiêu đề trắng), `:57,65,73` (3 nhãn checkbox dùng `@color/text_color_white`) — nhưng `:81,90` lại dùng `?attr/colorOnSurface`. **Cùng một danh sách checkbox, một nửa chữ trắng cứng, một nửa chữ theo theme.**
- `res/layout/view_shortcuts_help_dialog.xml:4,16` và 23 `TableRow` ở `:32–54` — toàn bộ bảng phím tắt là chữ trắng
- `res/layout/view_about_dialog.xml:5,15`
- `res/layout/dialog_context_grid.xml:5,18` + `res/layout/grid_menu_item.xml:26`
- `res/layout/dialog_metronome_select.xml:10,17,43,51,63`
- `res/layout/item_track_manager.xml:15`

Nền phía sau là gì? Hai đường, cả hai đều sáng ở chế độ Sáng:

1. `res/values/styles.xml:331–335` → `TGDialog.Alert` đặt `android:windowBackground = @drawable/rounded_dialog_bg_solid`, mà file đó là `?attr/colorSurface` (`res/drawable/rounded_dialog_bg_solid.xml:2`) → gần trắng ở chế độ Sáng. 35 dialog controller dùng theme này (ví dụ `src/.../view/dialog/info/TGAboutDialogController.java:44`, `.../measure/TGMeasureAddDialogController.java:67`).
2. `src/.../view/dialog/viewoptions/TGViewOptionsDialogController.java:82` — `window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT))`, tức panel kính nổi **trực tiếp trên khuông nhạc**, mà khuông nhạc vẽ trên nền sáng.

**Vì sao là vấn đề**

Chữ trắng trên nền trắng là tỉ lệ tương phản ~1.0:1 (chuẩn WCAG AA là 4.5:1). Người dùng mở hộp “Tuỳ chọn hiển thị” ở chế độ Sáng sẽ thấy 3 ô vuông không có chữ. Đây không phải chuyện thẩm mỹ — đây là mất chức năng. Và vì app theo chế độ hệ thống (không có công tắc trong app, xem A7), người dùng không có cách nào tự thoát khỏi tình trạng này ngoài việc đổi cả hệ thống sang Tối.

**Đề xuất sửa**

1. Đổi `rounded_dialog_bg_16dp_80per.xml` và `..._20per.xml` thành `<solid android:color="?attr/colorSurfaceContainerHigh" />` (hoặc `?attr/colorSurface`) — nền đặc, đổi theo chế độ Sáng/Tối. Giữ `corners` và `stroke` để vẫn đẹp.
2. Thêm `<solid android:color="?attr/colorSurface" />` lại cho `rounded_top_bg.xml` / `rounded_bottom_bg.xml` (bỏ comment).
3. Thay mọi `@color/text_color_white` → `?attr/colorOnSurface`, `@color/title_text_color_white` → `?attr/colorOnSurface` (hoặc `?attr/colorOnPrimary` nếu thanh tiêu đề có nền primary đặc).
4. Xoá `setBackgroundDrawable(TRANSPARENT)` ở `TGViewOptionsDialogController.java:82`.
5. Nếu vẫn muốn hiệu ứng kính: Android không làm mờ nền phía sau cho `Dialog` một cách đáng tin cậy trước API 31; hiệu ứng “kính” mà không có blur chỉ tạo ra chữ nằm trên nội dung lộn xộn. Khuyến nghị bỏ hẳn, dùng `MaterialAlertDialog` + `surfaceContainerHigh`.

---

## A2. Theme chỉ nối đúng 1 trong ~25 vai màu của Material 3 — bảng màu tự viết gần như vô dụng

**Hiện trạng**

`res/values/styles.xml:7–10`:

```
<style name="AppBaseTheme" parent="Theme.Material3.DayNight.NoActionBar">
    <item name="android:alertDialogTheme">@style/MyCustomAlertDialogTheme</item>
    <item name="colorPrimary">@color/colorPrimary</item>
</style>
```

Đó là **toàn bộ** phần nối màu. Trong khi `res/values/colors.xml` định nghĩa rất cẩn thận 20+ màu: `surface`, `onSurface`, `surfaceVariant`, `onSurfaceVariant`, `secondary`, `onSecondary`, `background`, `onBackground`, `error`, `onError`, `primaryContainer`, `onPrimaryContainer` (`colors.xml:5–37`), và `res/values-night/colors.xml` có bản Tối tương ứng.

Không có `<item name="colorSurface">`, `colorSecondary`, `colorOnSurface`, `colorPrimaryContainer`, `colorError`… ở bất kỳ đâu (đã grep toàn bộ `styles.xml`).

**Vì sao là vấn đề**

Layout dùng `?attr/...` rất nhiều — đếm được trong `res/layout/`:

| Thuộc tính theme | Số lần dùng | Giá trị thực tế hiện nay |
|---|---|---|
| `?attr/colorOnSurface` | 152 | màu mặc định M3 baseline, **không phải** `@color/onSurface` đã viết |
| `?attr/colorOnSecondary` | 15 | baseline |
| `?attr/colorSecondary` | 12 | **baseline tím/xám tím của M3**, không phải `#944B00` nâu cam đã viết |
| `?attr/colorPrimary` | 12 | đúng (màu duy nhất được nối) |
| `?attr/colorSecondaryContainer`, `colorPrimaryContainer` | 2 | baseline tím nhạt |

Hệ quả cụ thể thấy được: bàn phím số tint các phím bằng `?attr/colorSecondary` (`res/layout/view_tab_keyboard_classic.xml:26,40,48,56,71`, `view_tab_keyboard_modern.xml:43,79,91,103,139`) → những phím đó đang lấy màu **tím mặc định của M3**, trộn với màu hổ phách `#FF8F00` của thương hiệu. Đồng thời `res/values-night/colors.xml` (48 dòng viết tay) hầu như không có tác dụng gì ngoài vài chỗ gọi trực tiếp `@color/...`.

**Đề xuất sửa**

Thêm vào `AppBaseTheme` đầy đủ các vai màu, đây là việc ít rủi ro nhất trong cả báo cáo vì chỉ thêm, không xoá:

```xml
<item name="colorPrimary">@color/colorPrimary</item>
<item name="colorPrimaryContainer">@color/primaryContainer</item>
<item name="colorOnPrimaryContainer">@color/onPrimaryContainer</item>
<item name="colorSecondary">@color/secondary</item>
<item name="colorOnSecondary">@color/onSecondary</item>
<item name="colorSurface">@color/surface</item>
<item name="colorOnSurface">@color/onSurface</item>
<item name="colorSurfaceVariant">@color/surfaceVariant</item>
<item name="colorOnSurfaceVariant">@color/onSurfaceVariant</item>
<item name="android:colorBackground">@color/background</item>
<item name="colorError">@color/error</item>
<item name="colorOnError">@color/onError</item>
```

Lưu ý: phải thử lại cả hai chế độ sau khi thêm, vì 152 chỗ `?attr/colorOnSurface` sẽ đổi màu cùng lúc.

---

## A3. Mọi vùng chạm đều nhỏ hơn 48dp — kể cả thanh công cụ chính và bàn phím số

**Hiện trạng** (Material/Android yêu cầu tối thiểu 48dp × 48dp)

| Chỗ | Kích thước | File:dòng |
|---|---|---|
| 15 icon thanh công cụ xanh ngọc | **40dp** | `res/layout/activity_tg.xml:47–48, 63–64, 77–78, 98–99, 111–112, 124–125, 144–145, 157–158, 170–171, 189–190, 202–203, 216–217, 235–236, 248–249, 262–263` |
| Style dùng cho các icon đó | **40dp** | `res/values/styles.xml:252–253` (`ModernToolbarIcon`) |
| 22 phím bàn phím số | **42dp**, lề 2dp | `res/values/styles.xml:190–192` (`TGKeyBoard.Button`) |
| Nút ảnh dùng chung | **32dp** | `res/values/styles.xml:163–164` (`TGImageButton`) |
| Nút tắt tiếng từng track | **32dp** | `res/layout/item_track_manager.xml:25–26` |
| Nút kênh trong mixer | **42dp** | `res/values/styles.xml:305–306` |
| Icon “chú gà” trong About | **32dp** | `res/values/styles.xml:153–154` |

**Vì sao là vấn đề**

Đây là app soạn nhạc — người dùng bấm phím số liên tục hàng trăm lần một bản. 42dp với lề 2dp nghĩa là tâm hai phím cách nhau 46dp và vùng chạm thật chỉ 42dp: tỉ lệ bấm nhầm phím bên cạnh cao, đặc biệt khi cầm tablet bằng hai tay ở chế độ ngang. Nút tắt tiếng 32dp trong danh sách track là nhỏ nhất, và nó nằm cạnh một vùng chạm khác (tên track) nên bấm nhầm sẽ chọn track thay vì tắt tiếng.

**Đề xuất sửa**

- Cách ít rủi ro nhất, **không đụng layout**: giữ icon 40dp/42dp nhưng tăng vùng chạm bằng `android:minWidth`/`minHeight` = `48dp` trong các style `ModernToolbarIcon`, `TGKeyBoard.Button`, `TGImageButton`, hoặc dùng `TouchDelegate`.
- Cách đúng hơn: đổi 3 style đó sang 48dp và đưa con số vào `dimens.xml` (xem B1) để sau này có bản `values-sw600dp` 56dp cho tablet.
- Nút tắt tiếng track: 32dp → 48dp, và thêm khoảng cách tối thiểu 8dp với vùng chạm tên track.

---

## A4. Bảng công cụ soạn nhạc chính chỉ mở được bằng cách nhấn giữ — không có nút, không có hướng dẫn

**Hiện trạng**

`dialog_context_grid.xml` là bảng chức năng lớn nhất của app: 8 nhóm — Gần đây, Composition, Track, Measure, Beat, Duration, Dynamic, Effect (`res/layout/dialog_context_grid.xml:37, 67, 89, 110, 132, 154, 176, 198`).

Chỉ có hai đường vào, đã grep toàn bộ `src/`:

1. Nhấn giữ lên khuông nhạc — `src/.../view/tablature/TGSongViewGestureDetector.java:38–42`
2. `Shift + O` trên bàn phím cứng — `src/.../manager/shortcut/TGShortcutManager.kt:72–74`

Trong 15 icon trên thanh công cụ (`activity_tg.xml:45–270`) **không có icon nào mở bảng này**. Và bảng phím tắt hiển thị cho người dùng (`view_shortcuts_help_dialog.xml:32–54`, 23 dòng) **không liệt kê `Shift + O`**.

**Vì sao là vấn đề**

Nhấn giữ là cử chỉ ẩn, không có dấu hiệu nào trên màn hình. Một người mới cài app, muốn đổi dấu lặng, thêm hiệu ứng rung (vibrato), đổi độ mạnh nhẹ (dynamic) — sẽ không tìm thấy. Người dùng tablet càng khó đoán vì tablet ít dùng nhấn giữ hơn chuột phải trên desktop. Đây là loại lỗi làm app bị đánh giá “thiếu chức năng” trên CH Play dù chức năng có đủ.

**Đề xuất sửa**

1. Thêm 1 icon vào thanh công cụ (ví dụ icon `cg_magic_wand` hoặc `cg_stack` đã có sẵn trong `drawable/`) mở `TGContextGridDialogController` — đặt ở đầu thanh, vì đây là chức năng dùng nhiều nhất.
2. Thêm dòng `Shift + O` vào `view_shortcuts_help_dialog.xml`.
3. Lần mở app đầu tiên, hiện một gợi ý một lần (`Snackbar` hoặc tooltip) “Nhấn giữ lên khuông nhạc để mở bảng công cụ”.

---

## A5. Icon nói sai chức năng và trùng nghĩa trên bàn phím số

**Hiện trạng**

a) **Hai cặp icon giống nhau hoàn toàn, bốn chức năng khác nhau** — `res/values/styles.xml:211–219`:

```
TGKeyBoard.Button.Insert  → ic_keyboard_arrow_right_gray_24dp
TGKeyBoard.Button.Right   → ic_keyboard_arrow_right_gray_24dp   ← trùng
TGKeyBoard.Button.Delete  → ic_keyboard_arrow_left_gray_24dp
TGKeyBoard.Button.Left    → ic_keyboard_arrow_left_gray_24dp    ← trùng
```

Chức năng thực tế rất khác nhau: Insert = chèn dấu lặng (`TGInsertRestBeatAction`), Right = di chuyển con trỏ; Delete = **xoá nốt** (`TGDeleteNoteOrRestAction`), Left = di chuyển con trỏ (`src/.../view/keyboard/TGTabKeyboard.java:120–142`). Ở layout “modern” chúng chỉ được phân biệt bằng màu tint (`view_tab_keyboard_modern.xml:66` primary vs `:114` error); ở layout “classic” **không phân biệt gì cả** (`view_tab_keyboard_classic.xml:84, 91, 148, 159` đều `?attr/colorOnSurface`).

b) **Nút mang icon logo app thực ra đổi kiểu bàn phím** — `TGTabKeyboard.java:152–162` gán `switchLayout()` cho `tab_kb_button_set_duration`, nút này mang `android:src="@drawable/ic_app_logo"` và `contentDescription="Measure"` (`view_tab_keyboard_classic.xml:120,124`) — tức là nhãn trợ năng nói “Measure”, icon là con gà, chức năng thật là đổi bố cục bàn phím. Bản modern ghi `contentDescription="Switch Keyboard Style"` (`view_tab_keyboard_modern.xml:189`) — **hai bản mô tả hai thứ khác nhau cho cùng một nút**.

c) **Nút icon “select” thực ra là Play** — `TGTabKeyboard.java:164–166` gán `TGTransportPlayAction` cho `tab_kb_button_select`, icon là `ic_keyboard_select_gray_24dp` (`styles.xml:220`), và icon **không đổi thành Pause** khi đang phát (không tìm thấy chỗ nào đổi `src` của nút này).

d) Trong thanh công cụ: `action_menu_view` dùng icon `cg_desktop` (hình màn hình máy tính) cho “Tuỳ chọn hiển thị” (`activity_tg.xml:120`), `action_song_info` dùng `cg_user_list` (hình danh sách người) cho “Thông tin bài hát” (`activity_tg.xml:107`), `action_transport_player` dùng `cg_infinity` (vô cực) cho “Tuỳ chọn phát lại” (`activity_tg.xml:153`). Ba icon này không gợi được chức năng.

e) Menu trên thanh tiêu đề: `action_tab_keyboard_toggle` dùng icon cây bút `cg_pen` cho “ẩn/hiện bàn phím” (`res/menu/menu_main.xml:21`).

**Vì sao là vấn đề**

Hai icon giống nhau cạnh nhau với một cái xoá nốt là lỗi gây mất dữ liệu: người dùng muốn lùi con trỏ sang trái, bấm phải mũi tên trái kia, nốt bị xoá. Và chức năng “đổi kiểu bàn phím” hoàn toàn ẩn — không ai đoán được bấm vào con gà sẽ đổi bố cục.

**Đề xuất sửa**

1. Đổi icon Insert → icon chèn (ví dụ `cg_plus_circle` đã có), Delete → `cg_trash` hoặc `ic_delete_note_24dp` (đã có), giữ mũi tên chỉ cho điều hướng.
2. Nút đổi kiểu bàn phím: đổi icon sang `cg_toggle_left`/`cg_toggle_right` (đã có), `contentDescription` thống nhất về một chuỗi trong `strings.xml`, và đưa thêm vào màn Cài đặt để không chỉ ẩn trong bàn phím.
3. Nút Play trên bàn phím: dùng `cg_play` / `cg_pause` (đã có cả hai), đổi icon theo trạng thái — `TGMetronomeDialogController.java:312,326` đã làm đúng việc này, có thể bắt chước.
4. Icon thanh công cụ: `cg_desktop` → `cg_eye`, `cg_user_list` → `cg_info`, `cg_infinity` → giữ nếu là “lặp vô hạn” nhưng thêm tooltip.
5. Thêm `android:tooltipText` cho cả 15 nút — nhấn giữ sẽ hiện tên chức năng, đây là cách rẻ nhất để chữa cả nhóm vấn đề này.

---

## A6. Không có một dòng layout nào cho máy tính bảng hoặc màn ngang

**Hiện trạng**

Đã tìm toàn repo: **không có** `res/layout-sw600dp/`, `res/layout-land/`, `res/values-sw600dp/`, `res/values-land/`. (Các thư mục tên đó xuất hiện trong `android/build-scripts/.../build/intermediates/` chỉ là tài nguyên của AppCompat/Material được trộn vào khi build, không phải của dự án.)

Thứ duy nhất có là `res/values-w820dp/dimens.xml:8` — một `activity_horizontal_margin` = 64dp, và **không layout nào dùng dimen đó** (đã grep: `activity_horizontal_margin` không xuất hiện trong `res/layout/`). Thư mục `res/values-small/` rỗng.

Những chỗ đo cứng sẽ sai trên Tab S10 FE (1440×2304, dùng ngang → khoảng 1152×720dp):

- Ngăn kéo rộng cố định **300dp** (`res/layout/activity_tg.xml:287`) — trên màn ngang 1152dp thì ngăn kéo chiếm 26%, nội dung còn lại bị đè hoàn toàn khi mở, dù còn thừa rất nhiều chỗ để hiển thị song song (Material khuyến nghị ngăn kéo cố định `permanent navigation drawer` cho màn ≥ 1240dp).
- Bàn phím số kéo hết chiều rộng `match_parent` (`res/layout/view_tab_keyboard.xml:5`) với các phím cố định 42dp → trên màn ngang, các phím dồn về hai mép, giữa là một khoảng trống lớn vô dụng, ngón tay phải vươn xa.
- Thanh công cụ 15 icon: tổng chiều rộng ≈ 15×48 + 4 dải phân cách×25 + lề = **khoảng 835dp**. Vì nằm trong `HorizontalScrollView` (`activity_tg.xml:31`) nên **không bị cắt mất chức năng**, nhưng:
  - Trên điện thoại dọc (~360–410dp) chỉ thấy khoảng 7 icon, **hơn một nửa chức năng nằm ngoài màn hình**.
  - `android:scrollbars="none"` (`activity_tg.xml:35`) → không có vạch cuộn, không có bóng mờ ở mép, **người dùng không biết là còn icon bên phải**. Đây là phần “cắt” thật sự: không cắt về mặt kỹ thuật nhưng cắt về mặt nhận thức.
  - Trên tablet ngang thì ngược lại: 835dp < 1152dp nên tất cả hiện ra, còn thừa chỗ — tức là trên tablet đang bỏ không mất ~300dp có thể dùng cho nhãn chữ dưới icon.
- Hộp thoại: `TGDialogUIUtils.applyStandardSize()` có xử lý màn lớn — ≥600dp thì khoá rộng 540dp, cao tối đa 70% màn (`src/.../view/util/TGDialogUIUtils.java:35–49`). Đây là điểm **làm đúng** duy nhất cho tablet trong cả dự án.
- Màn splash: ảnh cố định **284×417dp** (`res/layout/activity_splash.xml:10–11`) trong `RelativeLayout` không cuộn → trên điện thoại nằm ngang (cao ~360dp) ảnh cao hơn màn hình và `ProgressBar` bên dưới bị đẩy ra ngoài.

**Vì sao là vấn đề**

Người dùng chính dùng tablet ngang. Hiện tại họ nhận đúng layout điện thoại bị kéo giãn: phím nhỏ, dồn hai bên, ngăn kéo che hết, thanh công cụ thừa chỗ mà vẫn chỉ có icon trần.

**Đề xuất sửa** (theo thứ tự lợi ích/công sức)

1. **`res/layout-sw600dp/view_tab_keyboard_modern.xml`**: tăng phím lên 56dp, dồn bàn phím số về một bên (bên phải, nơi tay phải giữ máy) thay vì căng ngang, hoặc thu bàn phím vào một cột rộng tối đa 480dp căn giữa.
2. **`res/values-sw600dp/dimens.xml`**: `keyboard_key_size` 56dp, `toolbar_icon_size` 48dp, `drawer_width` 360dp — kèm việc đưa các số cứng vào `dimens.xml` (xem B1).
3. Thanh công cụ trên `sw600dp`: thêm nhãn chữ nhỏ dưới icon (có đủ chỗ), bỏ `HorizontalScrollView` vì không cần cuộn nữa.
4. Ngăn kéo: trên `sw720dp` dùng ngăn kéo cố định cạnh nội dung (`DrawerLayout` → `LOCK_MODE_LOCKED_OPEN` hoặc đổi sang bố cục 2 cột) — trên tablet ngang không có lý do gì phải che khuông nhạc để xem danh sách track.
5. Splash: `ImageView` đổi sang `0dp` + `layout_constraintDimensionRatio`, hoặc `layout_width="match_parent"`, `maxHeight="40%"`, `scaleType="fitCenter"`.
6. Thanh công cụ trên màn hẹp: bật `android:scrollbars="horizontal"` + `fadingEdge`, hoặc chuyển sang `HorizontalScrollView` có nút “≫” ở mép.

---

## A7. Chế độ Tối chỉ có một nửa, không có công tắc trong app, 65 mã màu cứng phá vỡ cả hai chế độ

**Hiện trạng**

- Có `res/values-night/colors.xml` (48 dòng, viết cẩn thận) — nhưng xem A2: phần lớn không được nối vào theme.
- `res/drawable-night/` chỉ có **1 file**: `ic_app_logo.xml`. Toàn bộ 200+ drawable còn lại là một bản dùng cho cả hai chế độ.
- Màu cứng trong vector icon: `res/drawable/cg_save.xml:8` → `fillColor="#000000"`; `res/drawable/ic_keyboard_key_0_gray_24dp.xml:8` → `fillColor="#232629"` (toàn bộ 10 phím số và các phím mũi tên đều vậy).
- **65 mã màu hex** nằm rải rác trong 10 file layout, nhiều nhất: `view_chord_dialog.xml` (21), `view_about_dialog.xml` (13), `view_main_drawer.xml` (7), `activity_tg.xml` (6), `dialog_metronome_select.xml` (5).
- **Không có mục chọn Sáng/Tối trong app**: `res/xml/preferences_main.xml` chỉ có 2 mục (cổng MIDI, dùng SAF). Grep `setDefaultNightMode` / `MODE_NIGHT` trong toàn bộ `src/` → **không có kết quả**. Tức app chạy theo chế độ hệ thống, người dùng không can thiệp được.
- Chữ xám nhạt trên nền trắng ở ngăn kéo: `#CCCCCC` tại `res/layout/view_main_drawer.xml:152` (mô tả nâng cấp Premium) và `:182` (số thiết bị) — nền ngăn kéo là `?attr/darkestColor` = `@color/darkestColor` = **`#FFFFFF`** ở chế độ Sáng (`colors.xml:28`). Tương phản `#CCCCCC` trên `#FFFFFF` ≈ **1.6:1**, chuẩn cần 4.5:1.
- `res/layout/view_drawer_group.xml:12–13` — chữ `#ffffff` trên nền `#6a6a6a` ≈ **3.4:1**, không đạt cho chữ 16sp.

**Vì sao là vấn đề**

Chế độ Tối hiện “có mà như không”: nền đổi (qua M3 baseline) nhưng icon bàn phím `#232629` nằm trên nền phím tối → gần như vô hình; icon thanh công cụ `#000000` nằm trên nền xanh ngọc `#4db6ac` thì còn đọc được nhưng không bao giờ đổi được màu. Và vì A1, chế độ Sáng lại là chế độ tệ hơn. Không có công tắc trong app nghĩa là người dùng không có đường thoát.

**Đề xuất sửa**

1. Mọi vector icon: đổi `fillColor` cứng → `android:fillColor="?attr/colorOnSurface"` (từ API 21 vector hỗ trợ theme attr) hoặc để `#FFFFFF` rồi tint từ bên ngoài. Bắt buộc với 10 icon phím số + 4 mũi tên + 15 icon thanh công cụ.
2. Thay 65 mã hex trong layout bằng `?attr/...` hoặc `@color/...` có bản `values-night`.
3. `#CCCCCC` → `?attr/colorOnSurfaceVariant`; `view_drawer_group` → `?attr/colorSurfaceVariant` + `?attr/colorOnSurfaceVariant`.
4. Thêm mục “Giao diện: Theo hệ thống / Sáng / Tối” vào `preferences_main.xml`, lưu bằng `AppCompatDelegate.setDefaultNightMode()`.

---

## A8. Chữ hardcode trong app có 25 ngôn ngữ — không dịch được, có cả tiếng Việt lẫn tiếng Anh lẫn lộn

**Hiện trạng**

Dự án có 25 thư mục `values-b+xx/strings.xml`. `res/values/strings.xml` có 618 chuỗi, `values-b+vi/strings.xml` có 562 → **56 khoá chưa dịch tiếng Việt**. Nhưng vấn đề nặng hơn là những chữ không nằm trong `strings.xml` nên không bao giờ dịch được:

| Nội dung | File:dòng |
|---|---|
| `contentDescription` tiếng Anh cho cả 15 nút thanh công cụ: "Save", "Copy", "Paste", "Properties", "View", "Toggle Layout", "Loop Options", "Track", **"Metronom"** (sai chính tả), **"Delete_note_or_rest"** (tên biến, không phải câu), "Lyric", "Text", "Chord", "Shortcuts", "About" | `res/layout/activity_tg.xml:52, 68, 82, 102, 116, 128, 148, 161, 174, 193, 206, 220, 239, 252, 265` |
| `"CHICKEN GUITAR"` | `res/layout/activity_login.xml:37` |
| `"Quên mật khẩu?"` (tiếng Việt cứng trong app đa ngôn ngữ) | `res/layout/activity_login.xml:138` |
| `"Đổi mật khẩu"` | `res/layout/view_main_drawer.xml:195` |
| `"Email: user@example.com"` — chuỗi mẫu bị để lại, sẽ hiện ra trước khi dữ liệu thật về | `res/layout/view_main_drawer.xml:95` |
| `"Chưa có tên."` — tên bài hát mặc định | `src/.../activity/TGActivity.kt:485` |
| `"Chức năng này đang được phát triển!"` (Toast) | `src/.../activity/TGActivity.kt:280` |
| `"Nhịp"` (hint ô chọn nhịp) | `res/layout/dialog_metronome_select.xml:41` |
| `"Ngăn đầu:"`, `"Lưu thư viện"` | `res/layout/view_chord_dialog.xml:130, 139` |
| `"Chọn liên âm (Tuplet)"` | `res/layout/view_division_type_dialog.xml:14` |
| `"Loading..."`, `"~Loading / month"` — hiện mãi nếu lấy giá thất bại | `res/layout/view_subscription_dialog.xml:42, 53, 117, 128` |
| `"Measure"` / `"Switch Keyboard Style"` — hai mô tả khác nhau cho cùng nút | `view_tab_keyboard_classic.xml:120` / `view_tab_keyboard_modern.xml:189` |
| URL in nguyên văn thay vì nút bấm | `res/layout/view_about_dialog.xml:188, 222` |

**Vì sao là vấn đề**

App đã bán ở 25 thị trường. Người Nhật mở ngăn kéo thấy nút “Đổi mật khẩu”; người Việt mở trình đọc màn hình nghe “Delete underscore note underscore or underscore rest”. Và `"Email: user@example.com"` là chuỗi mẫu lọt ra bản phát hành — người dùng có thể thấy nó nhoáng lên mỗi lần mở ngăn kéo.

**Đề xuất sửa**

1. Đưa toàn bộ bảng trên vào `res/values/strings.xml`, dịch ít nhất `vi` và `en`.
2. `contentDescription` đổi thành `@string/...` — dùng lại các khoá đã có: `action_undo`, `action_redo`, `action_transport_play`, `action_tab_keyboard_toggle` (`strings.xml:7, 52, 53, 67`) đã tồn tại và đã dịch.
3. Sửa `"Metronom"` → `@string/...` đúng chính tả, `"Delete_note_or_rest"` → “Xoá nốt hoặc dấu lặng”.
4. `view_main_drawer.xml:95` đổi `android:text` → `tools:text` để chuỗi mẫu không vào bản build.
5. Subscription: thêm trạng thái lỗi (“Không lấy được giá, thử lại”) thay vì để “Loading…” vĩnh viễn.

---

# B. MỨC VỪA

## B1. Không có hệ thống khoảng cách / cỡ chữ / bo góc — mỗi layout một kiểu

**Hiện trạng**

`res/values/dimens.xml` có **đúng 2 giá trị**, cả hai đều không được layout nào dùng:

```
activity_horizontal_margin = 16dp
activity_vertical_margin   = 16dp
```

Thực tế trong code:

- **Cỡ chữ**: 12 giá trị khác nhau — `9sp` (×1), `10sp`, `11sp`, `12sp` (×7), `13sp`, `14sp` (×70), `16sp` (×9), `18sp` (×4), `20sp` (×3), `24sp`, `28sp` (×2), `44sp`. `14sp` chiếm áp đảo nhưng Material 3 body mặc định là 16sp/14sp theo vai, còn `9sp` (`grid_menu_item.xml:25`) là **dưới mức đọc được**.
- **Bo góc**: 7 giá trị — 6dp, 8dp, 10dp, 12dp, 16dp, 30dp, 35dp. Cùng một app: thẻ Premium 8dp (`subscription_card_bg.xml`), hộp thoại 16dp, nút 30dp (`modern_button_bg.xml`), nút khác 6dp (`button_primary_bg.xml`).
- **Khoảng cách**: 4dp, 8dp, 10dp, 12dp, 14dp, 16dp, 18dp, 20dp, 24dp, 25dp, 26dp, 32dp, 44dp đều xuất hiện, không theo thang 4dp nhất quán (có 25dp, 26dp).
- **Padding sai đơn vị**: `android:padding="8sp"` ở `res/values/styles.xml:236` (`TGDrawer.ListItem`) và `:282` (`TGBrowser.ElementName`) — `sp` co giãn theo cỡ chữ hệ thống, dùng cho padding sẽ làm hàng danh sách phình ra khi người dùng bật chữ to.

**Vì sao là vấn đề**

Không có token nghĩa là không thể làm bản tablet (A6) mà không sửa tay 64 file, và không thể giữ app nhất quán khi thêm màn hình mới.

**Đề xuất sửa**

Tạo `res/values/dimens.xml` đầy đủ: `space_xs/s/m/l/xl` = 4/8/16/24/32dp; `radius_s/m/l` = 8/16/28dp; `touch_min` = 48dp; `key_size` = 48dp; `toolbar_icon` = 48dp; `drawer_width` = 320dp. Rồi tạo bản `values-sw600dp` ghi đè. Việc này làm trước A3 và A6 sẽ tiết kiệm công.

---

## B2. Ba tầng màu xung đột trên màn hình chính, hai trong ba không đổi theo chế độ

**Hiện trạng** — `res/layout/activity_tg.xml`:

| Dòng | Thành phần | Màu |
|---|---|---|
| `:18` | `AppBarLayout` | `?attr/colorSurface` → trắng ở Sáng, tối ở Tối |
| `:25` | `Toolbar` tiêu đề | **`#2C2C2C` cứng** → luôn xám đen |
| `:34` | Thanh công cụ phụ | **`#4db6ac` cứng** (xanh ngọc) — màu này **không có trong `colors.xml`**, không thuộc bảng màu nào của app |
| `:94, 140, 185, 231` | 4 dải phân cách | **`#555555` cứng** |
| `:6` | Nền root | `@drawable/rounded_dialog_bg_16dp_20per` — nền **hộp thoại bo góc 16dp** dùng cho activity toàn màn hình |
| `:28` | Màu chữ tiêu đề | `?attr/colorPrimary` (hổ phách) trên nền `#2C2C2C` |

Màu thương hiệu là hổ phách `#FF8F00` (`colors.xml:5`). Xanh ngọc `#4db6ac` là màu Teal 300 của Material 2 — không liên quan gì đến bảng màu đang có.

**Vì sao là vấn đề**

Ở chế độ Sáng, màn hình chính có: `AppBarLayout` trắng → `Toolbar` xám đen → thanh công cụ xanh ngọc → khuông nhạc trắng. Bốn màu không họ hàng xếp dọc. Ở chế độ Tối thì hai dải giữa không đổi gì, nên tương quan sáng/tối bị đảo lộn. Nền bo góc 16dp trên activity toàn màn hình còn tạo ra một đường viền `#4DFFFFFF` 1dp lạ ở sát mép màn hình (`rounded_dialog_bg_16dp_20per.xml:4`).

**Đề xuất sửa**

- `Toolbar` → `?attr/colorSurface` + `app:titleTextColor="?attr/colorOnSurface"`, và đổi sang `com.google.android.material.appbar.MaterialToolbar`.
- Thanh công cụ phụ → `?attr/colorSurfaceContainer` (hoặc nếu muốn giữ màu nhấn thì đưa `#4db6ac` vào `colors.xml` làm `colorTertiary` chính thức, có bản `values-night`).
- Dải phân cách → `?attr/colorOutlineVariant`.
- Nền root `activity_tg.xml:6` → bỏ, hoặc `?attr/colorSurface`.
- Bỏ `app:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar"` (`:27`) — đây là di sản Material 2, mâu thuẫn với theme M3 DayNight.

---

## B3. `app:iconTint` dùng sai chỗ 15 lần — không có tác dụng gì

**Hiện trạng**

Cả 15 nút thanh công cụ đều có `app:iconTint="?attr/colorOnSecondary"` (`res/layout/activity_tg.xml:56, 72, 86, 106, 119, 132, 152, 165, 177, 197, 210, 224, 243, 256, 269`). Nhưng `iconTint` là thuộc tính của `MaterialButton`, **không phải của `ImageButton`**. Trên `ImageButton` nó bị bỏ qua hoàn toàn.

Kết quả: màu icon thực tế = `fillColor` cứng trong file vector (xem A7), tức `#000000`. `ModernToolbarIcon` (`styles.xml:251–258`) cũng không đặt tint nào.

**Đề xuất sửa**

Đổi `app:iconTint` → `app:tint` (dùng được trên `AppCompatImageButton`, bản bàn phím đã dùng đúng: `view_tab_keyboard_classic.xml:17`), hoặc thêm `<item name="android:tint">?attr/colorOnSurface</item>` vào `ModernToolbarIcon` và xoá 15 dòng `iconTint`.

---

## B4. Bàn phím số: phím không có ranh giới nhìn thấy, nền bàn phím trong suốt

**Hiện trạng**

- Nền mỗi phím là `@drawable/rounded_dialog_bg_16dp_20per` = **trắng trong suốt 10%** (`view_tab_keyboard_classic.xml:18, 23, 30, 37...` và `view_tab_keyboard_modern.xml:29, 41, 53...` — tất cả 22 phím).
- `res/layout/view_tab_keyboard.xml:7` đặt `android:background="@drawable/rounded_keyboard_bg"` mà file đó **không có `<solid>`** — chỉ có `corners` + `stroke` (`rounded_keyboard_bg.xml`, dòng `<solid>` bị comment).
- Style `TGKeyBoard.Container` (`styles.xml:180–183`) có `android:background="?attr/darkColor"` — nhưng `view_tab_keyboard.xml` **không khai `style="?attr/tabKeyBoardStyle"`**, nên style này không bao giờ được áp dụng.

**Vì sao là vấn đề**

Toàn bộ khu bàn phím trong suốt, mỗi phím là một ô trắng-10% trên nền trong suốt → ở chế độ Sáng, phím và nền gần như cùng màu, không thấy ranh giới phím; ở chế độ Tối thì thấy mờ mờ. Cộng với icon số `#232629` cứng (A7), phím số ở chế độ Tối gần như vô hình.

**Đề xuất sửa**

1. `view_tab_keyboard.xml` thêm `style="?attr/tabKeyBoardStyle"` (style đã viết sẵn, chỉ chưa dùng) hoặc đặt `android:background="?attr/colorSurfaceContainer"`.
2. Nền phím: đổi sang một drawable riêng `key_bg.xml` với `<solid android:color="?attr/colorSurfaceContainerHighest" />` + `ripple`.
3. Hiện phím cũng không có `ripple`/`selectableItemBackground`, chỉ có hiệu ứng scale bằng code (`ViewExtensionsKt.addClickEffect`) — nên thêm ripple để phản hồi chạm rõ hơn.

---

## B5. Màu phím số lộn xộn, trông như có ý nghĩa nhưng không

**Hiện trạng** — `res/layout/view_tab_keyboard_classic.xml`:

| Phím | Tint | Dòng |
|---|---|---|
| 7, 9, 1, 3, 0 | `?attr/colorOnSurface` | `:17, 31, 61, 76, 99` |
| 8, 4, 5, 6, 2 | `?attr/colorSecondary` | `:26, 40, 48, 56, 71` |

Không có quy luật nào (không phải chẵn/lẻ, không phải hàng, không phải ngăn đàn). Bản modern cũng vậy (`view_tab_keyboard_modern.xml:28, 43, 54, 79, 91, 103, 126, 139, 150, 162`).

**Vì sao là vấn đề**

Người dùng sẽ cố tìm ý nghĩa trong sự khác màu (ngăn đàn nào? dây nào?) rồi không tìm được. Hai màu lẫn lộn trên một bàn phím số làm nó trông lỗi hơn là có chủ đích.

**Đề xuất sửa** — tất cả 10 phím số cùng một màu `?attr/colorOnSurface`; dùng màu nhấn **chỉ** cho các nút có ý nghĩa đặc biệt: xoá (`colorError`), chèn (`colorPrimary`), phát (`colorPrimary`). Bản modern đã làm đúng cho 3 nút đó rồi (`:66, 114, 174`).

---

## B6. Hộp “Tuỳ chọn hiển thị”: hai ô bị khoá mà không giải thích, thiếu nút đóng, một ô bị xoá khỏi UI

**Hiện trạng**

- `src/.../view/dialog/viewoptions/TGViewOptionsDialogController.java:52, 55` — `chkChordName.setEnabled(false)` và `chkChordDiagram.setEnabled(false)`, kèm `android:alpha="0.5"` trong layout (`dialog_view_options.xml:83, 91`). **Không có nhãn nào nói “đang phát triển” hay “cần Premium”.**
- `dialog_view_options.xml:43–50` — ô “Hiện khuông nhạc” (`option_show_score`) bị comment toàn bộ, và `TGViewOptionsDialogController.java:39, 47–48` cũng comment theo. Tức người dùng **không tắt được khuông nhạc**, dù thanh công cụ có nút `action_toggle_layout` liên quan.
- Hộp thoại không có nút OK/Đóng: dưới cùng chỉ là `<View android:layout_height="30dp">` rỗng (`dialog_view_options.xml:96–99`). Phải bấm ra ngoài để đóng.
- Có banner quảng cáo chèn ngay dưới tiêu đề, trên nội dung (`dialog_view_options.xml:21–31` + controller `:63–75`) — vị trí này đẩy nội dung xuống và dễ bấm nhầm khi hộp thoại đang mở.

**Đề xuất sửa**

1. Hai ô khoá: thêm chữ giải thích bên dưới (“Sắp có”) hoặc ẩn hẳn. Ô mờ không giải thích luôn bị hiểu là lỗi app.
2. Thêm nút “Đóng” — hộp thoại không có nút đóng là lỗi khả dụng cơ bản, nhất là trên tablet nơi vùng ngoài hộp thoại rất rộng và dễ bấm nhầm.
3. Nếu khuông nhạc đã quyết định luôn bật thì xoá hẳn phần comment; nếu định mở lại thì ghi vào `TASKS.md`.
4. Banner nên xuống dưới cùng, cách nút bấm ≥ 8dp.

---

## B7. Menu ngữ cảnh: 8 dải cuộn ngang không có vạch cuộn, nhãn 9sp bị cắt

**Hiện trạng** — `res/layout/dialog_context_grid.xml`

8 nhóm, mỗi nhóm là một `HorizontalScrollView` với `android:scrollbars="none"` và `GridLayout app:rowCount="1"` (`:43–54, 72–83, 94–104, 115–126, 137–148, 159–170, 181–192, 203–214`).

Nhãn mỗi mục: `res/layout/grid_menu_item.xml:21–30` — `textSize="9sp"`, `layout_width="60dp"` cố định, `maxLines="2"`, `ellipsize="end"`, màu `@color/text_color_white`.

**Vì sao là vấn đề**

- 9sp nhỏ hơn mọi khuyến nghị (Material tối thiểu `labelSmall` = 11sp); với người trên 40 tuổi là không đọc được.
- 60dp × 2 dòng × 9sp chứa được khoảng 16–20 ký tự. Tiếng Đức/Nga/Việt dài hơn tiếng Anh 30–40% → nhãn bị cắt bằng “…”, và vì chỉ còn icon + chữ cắt dở, không đoán được chức năng.
- 8 dải cuộn không vạch cuộn trong một hộp thoại cũng đang cuộn dọc: người dùng không biết mỗi hàng còn mục bên phải, và cuộn ngang trong vùng cuộn dọc rất dễ bị bắt sai hướng.

**Đề xuất sửa**

1. Nhãn: 11–12sp, `layout_width="wrap_content"` với `minWidth="64dp"`, `maxLines="2"`, bỏ chiều rộng cố định.
2. Thay 8 `HorizontalScrollView` bằng `GridLayout`/`FlexboxLayout` nhiều hàng tự xuống dòng — trên tablet hiện được cả nhóm một lần, không cần cuộn ngang gì cả. Đây cũng là chỗ tận dụng màn lớn tốt nhất.
3. Nếu giữ cuộn ngang: `scrollbars="horizontal"` + `requiresFadingEdge="horizontal"`.

---

## B8. Một nút trên thanh công cụ chính chỉ hiện Toast “đang phát triển”

**Hiện trạng**

`res/layout/activity_tg.xml:233–244` — nút `add_chord` với icon `chord_image`, trông hoàn toàn như 14 nút thật bên cạnh.
`src/.../activity/TGActivity.kt:279–281` — bấm vào chỉ hiện `Toast "Chức năng này đang được phát triển!"`, phần gọi dialog thật bị comment (`:282–285`).

**Vì sao là vấn đề**

Hợp âm là chức năng người dùng guitar mong đợi nhất. Để nút ở vị trí đắt giá nhất của app rồi trả về Toast là cách chắc chắn tạo đánh giá 1 sao. Thanh công cụ chỉ nhìn thấy ~7 nút trên điện thoại (A6), nên một trong ~7 ô quý giá đó đang là nút rỗng.

**Đề xuất sửa**

Ẩn nút (`visibility="gone"`) cho đến khi làm xong, hoặc nếu muốn giữ để đo nhu cầu thì đổi thành hộp thoại “Sắp có — bạn muốn nhận thông báo khi xong?” thay vì Toast. Đồng thời xem lại `res/layout/view_chord_dialog.xml` (đã tồn tại, 21 mã màu cứng, chữ tiếng Việt cứng ở `:130, 139`) — có vẻ layout đã làm gần xong nhưng chưa nối.

---

## B9. Tràn viền (edge-to-edge) làm nửa vời, 3 trong 4 activity không xử lý

**Hiện trạng**

- `android/ChickenGuitar-android/build.gradle:27` — `targetSdkVersion 36`. Từ Android 15 (API 35) trở lên, hệ thống **bắt buộc** tràn viền, không còn tuỳ chọn.
- `src/.../activity/TGActivity.kt:165` — `// enableEdgeToEdge()` **bị comment**.
- `TGActivity.kt:174–188` — có `setOnApplyWindowInsetsListener`, nhưng chỉ xử lý: `systemBars.top` cho `AppBarLayout`, `systemBars.left/right/bottom` cho `content_frame`. **Không xử lý** `displayCutout` (tai thỏ) và không xử lý `ime` (bàn phím hệ thống khi nhập lời bài hát).
- `LoginActivity.kt`, `RegisterActivity.kt`, `SplashActivity.kt`: grep toàn bộ `src/` cho `WindowInsets|fitsSystemWindows|enableEdgeToEdge` → **chỉ `TGActivity.kt` xuất hiện**. Ba activity kia không xử lý insets gì cả.
- `res/layout/activity_login.xml:166–172` — `adContainer` neo `layout_constraintBottom_toBottomOf="parent"`, tức banner quảng cáo nằm sát đáy, **nơi thanh điều hướng hệ thống sẽ đè lên** trên Android 15+.

**Vì sao là vấn đề**

Chưa kiểm chứng trên máy thật, nhưng theo quy tắc của API 35+: màn đăng nhập sẽ có logo/tiêu đề bị thanh trạng thái che ở trên và banner bị thanh điều hướng che ở dưới. Banner bị che một phần còn là vấn đề chính sách AdMob (quảng cáo phải hiển thị đầy đủ).

**Đề xuất sửa**

1. Bỏ comment `enableEdgeToEdge()` ở `TGActivity.kt:165` (gọi **trước** `super.onCreate`).
2. Thêm `enableEdgeToEdge()` + listener insets cho `LoginActivity`, `RegisterActivity`, `SplashActivity` — hoặc đơn giản hơn: `android:fitsSystemWindows="true"` trên layout gốc của 3 màn đó.
3. `TGActivity`: đổi `Type.systemBars()` → `Type.systemBars() or Type.displayCutout()`, và thêm `Type.ime()` cho `content_frame` để bàn phím hệ thống không che ô nhập.
4. Kiểm tra thật trên Tab S10 FE ngang — tablet Samsung có thanh điều hướng ở cạnh phải khi quay ngang.

---

## B10. Material Components 1.9.0 (cũ) và trộn lẫn widget Material 2 / Material 3 / AppCompat

**Hiện trạng**

- `build.gradle:62` — `com.google.android.material:material:1.9.0` (phát hành 2023; dòng 1.12.x đã ra lâu).
- `build.gradle:57` — `appcompat:1.6.1`.
- Theme gốc: `Theme.Material3.DayNight.NoActionBar` (`styles.xml:7`) — **đúng hướng M3**.
- Nhưng widget dùng lẫn 3 thế hệ:
  - M3: `Widget.Material3.TextInputLayout.OutlinedBox` (`styles.xml:75, 110`), `Widget.Material3.Button.IconButton.Filled` (`dialog_metronome_select.xml:79`)
  - M2: `Widget.MaterialComponents.Button.TextButton` (`view_main_drawer.xml:189, 198, 212`), `Widget.MaterialComponents.TextInputLayout.OutlinedBox.ExposedDropdownMenu` (`dialog_metronome_select.xml:37`)
  - AppCompat: `Widget.AppCompat.Button` (`styles.xml:96`), `Widget.AppCompat.Spinner.Underlined` (`styles.xml:11`), `Widget.AppCompat.ImageButton` (`styles.xml:251`), `android:Widget.ImageButton` (`styles.xml:152, 162`), `ThemeOverlay.AppCompat.Dark.ActionBar` (`activity_tg.xml:27`)
  - `androidx.appcompat.widget.Toolbar` thay vì `MaterialToolbar` (`activity_tg.xml:21`)
- Không dùng **dynamic color** (Material You) — không có `DynamicColors.applyToActivitiesIfAvailable()` trong `src/`.
- `Button` trần (không phải `MaterialButton`) ở `view_main_drawer.xml:156`, `view_subscription_dialog.xml:58`, `view_shortcuts_help_dialog.xml:66`.

**Vì sao là vấn đề**

Ba thế hệ widget có bán kính góc, chiều cao, cách tính màu và hiệu ứng chạm khác nhau → nút trong ngăn kéo trông khác nút trong hộp thoại trông khác nút trong màn đăng nhập. Đây là nguyên nhân trực tiếp của cảm giác “mỗi chỗ một kiểu”.

**Đề xuất sửa**

1. Nâng `material` lên 1.12.0 (tương thích ngược tốt, chủ yếu thêm style M3).
2. Đổi dần `Widget.MaterialComponents.*` → `Widget.Material3.*`, `Widget.AppCompat.Button` → `Widget.Material3.Button.TextButton`, `androidx...Toolbar` → `MaterialToolbar`.
3. Cân nhắc `DynamicColors` — nhưng **không nên** với app này vì bảng màu hổ phách là một phần nhận diện thương hiệu; nếu làm thì chỉ bật cho `surface`, giữ `primary` cố định.

---

## B11. Ngăn kéo: nhãn một dòng bị cắt, hàng cao ~40dp, padding sai đơn vị

**Hiện trạng**

- `res/layout/view_main_drawer_text_item.xml:5` và `view_main_drawer_check_item.xml:6` — `android:singleLine="true"` → nhãn dài bị cắt cứng, không xuống dòng. Với 25 ngôn ngữ, tên chức năng tiếng Đức/Nga chắc chắn bị cắt.
- `res/values/styles.xml:232–238` (`TGDrawer.ListItem`): `textSize="16sp"`, `padding="8sp"` (**sai đơn vị**, phải là `dp`), `layout_height="wrap_content"` → chiều cao hàng ≈ 16sp×1.3 + 16 ≈ **40dp**, dưới 48dp.
- `styles.xml:237` — `android:textColor="@color/mediumColor"` = `#FF8F00` hổ phách. Nền ngăn kéo là `?attr/darkestColor` = `#FFFFFF` ở Sáng. Hổ phách `#FF8F00` trên trắng ≈ **2.3:1** — không đạt 4.5:1. **Tức toàn bộ danh sách mục trong ngăn kéo là chữ cam nhạt trên trắng.**
- Hai chỗ chữ `#CCCCCC` (xem A7).
- Phần “Công cụ” của ngăn kéo (`view_main_drawer.xml:67–216`) có 4 nút text (`:156, 183, 191, 206`), 3 dải `#444444`, 1 container cảm ơn — bố cục dọc dài, trên tablet ngang 720dp cao thì phải cuộn.

**Đề xuất sửa**

- `singleLine` → `maxLines="2"` + `ellipsize="end"`.
- `padding="8sp"` → `"8dp"`, thêm `minHeight="48dp"`.
- `textColor` → `?attr/colorOnSurface`; nếu muốn mục đang chọn màu hổ phách thì dùng `color/` selector, chỉ cho trạng thái `state_activated`.

---

## B12. Màn đăng nhập ép nền trắng, không theo chế độ Tối

**Hiện trạng**

- `res/values/styles.xml:110–115` (`LoginEditTextStyle`): `boxBackgroundColor="#FFFFFF"`, `android:textColorHint="#49454F"` — cứng.
- `res/layout/activity_login.xml:63, 84` — `android:textColor="#1C1B1F"` cứng cho cả hai ô nhập.
- `activity_login.xml:23–31` — logo không có `contentDescription` cũng không có `importantForAccessibility="no"`.
- `activity_login.xml:134–146` — “Quên mật khẩu?” là `TextView` có `padding="8dp"`, chiều cao thực ≈ 16+21+16 = 37dp < 48dp, và là `TextView` nên trình đọc màn hình không biết đó là nút (thiếu `android:focusable="true"` + role). Tương tự `goToRegisterTextView` (`:149–160`).
- `styles.xml:96–108` (`ModernButton`): `textColor="?attr/colorOnPrimary"` (trắng) trên nền `modern_button_bg` = `#CCE6F2FF` (xanh rất nhạt, `modern_button_bg.xml:5`) → **trắng trên gần-trắng**. Style này đang dùng ở `view_about_dialog.xml:282`.

**Đề xuất sửa**

- Ô nhập → `?attr/colorSurfaceContainerHighest` / `?attr/colorOnSurface`.
- “Quên mật khẩu?” / “Đăng ký ngay” → `MaterialButton` style `TextButton` (tự có 48dp + role đúng).
- `ModernButton` → `textColor="?attr/colorOnPrimaryContainer"` hoặc đổi nền sang `?attr/colorPrimary`.
- Logo → `importantForAccessibility="no"`.

---

## B13. Trạng thái giao diện không được nhớ (một phần)

**Hiện trạng**

| Trạng thái | Có nhớ? | Bằng chứng |
|---|---|---|
| Kiểu bàn phím (classic/modern) | **Có** — `SharedPreferences "tg_keyboard_prefs"` | `src/.../view/keyboard/TGTabKeyboard.java:57–76` |
| Bàn phím đang ẩn hay hiện | **Không** | `TGTabKeyboard.java:176–195` chỉ đổi `visibility` + animation, không ghi pref. Mỗi lần mở app phải ẩn lại bằng tay. |
| Chế độ Sáng/Tối | Không có tuỳ chọn | `res/xml/preferences_main.xml` chỉ 2 mục; không có `setDefaultNightMode` trong `src/` |
| Cỡ chữ / mức thu phóng khuông nhạc | Chưa kiểm chứng — có `TGSongViewScaleGestureDetector` nhưng tôi chưa đọc phần lưu |
| Tab đang chọn trong ngăn kéo | Chưa kiểm chứng |

**Đề xuất sửa** — lưu `keyboard_visible` vào cùng `SharedPreferences` đã có; thêm mục “Giao diện” vào `preferences_main.xml`.

---

# C. MỨC NHẸ

## C1. Rác cú pháp lẫn trong file tài nguyên

- `res/values/styles.xml:74` — `////// dành co phần Login/Register.`
- `styles.xml:151` — `///chú gà cool`
- `styles.xml:161` — `///////`
- `styles.xml:329, 339` — `////////`, `/////////`
- `res/values/colors.xml:48` — `<color name="dark_orange">#CC7000</color> ``` ` ← ba dấu backtick của Markdown lọt vào
- `res/values-night/colors.xml:48` — cùng lỗi backtick

Đây là văn bản tự do nằm trực tiếp trong `<resources>`. aapt2 hiện bỏ qua nên build vẫn chạy, nhưng đó là may mắn chứ không phải hợp lệ — `//` không phải cú pháp comment của XML (phải là `<!-- -->`). **Đề xuất**: đổi hết sang `<!-- -->` và xoá backtick.

## C2. Tên màu ngược nghĩa, gây hiểu sai khi đọc code

`res/values/colors.xml:28–32`:

```
darkestColor  = #FFFFFF   ← "tối nhất" = TRẮNG
darkColor     = #F5F5F5
lightColor    = #291800   ← "sáng" = gần ĐEN
lightestColor = #FFECB3
```

Tên có từ thời bản Tối của TuxGuitar, sau khi đảo sang nền sáng thì nghĩa bị lộn. Ai sửa code sau sẽ đặt `darkestColor` cho nền tối rồi được màu trắng. **Đề xuất**: giữ tên cũ làm bí danh (alias) và thêm tên mới đúng nghĩa (`surfaceColor`, `onSurfaceColor`…), chuyển dần.

## C3. Style và tài nguyên chết

Đã grep toàn bộ `res/` và `src/`, các style sau **không được dùng ở đâu**:

- `ModernEditText` (`styles.xml:84–93`)
- `ModernInputContainer` (`styles.xml:134–141`)
- `DialogShortCutText` (`styles.xml:129–131`) — còn đặt `textColor="#000000"` cứng
- `Material3OutlinedEditText` (`styles.xml:75–81`)
- `MainToolbarStyle` (`styles.xml:358–360`)
- `TGDialog.Alert.Secondary`, `TGDialog.Alert.Teal` (`styles.xml:341, 343`) — rỗng; `MyCustomAlertDialogTheme_2`/`_3` chỉ `_3` được dùng (`TGChordDialogController.java:76`)
- `res/values/refs.xml` — chỉ còn 1 comment + 1 TODO
- `res/values-small/` — thư mục rỗng
- `res/values-w820dp/dimens.xml` — dimen không ai dùng
- `attrs.xml` khai 12 attr không được map trong theme: `dialogImageButtonStyle`, `dialogImageButtonSettingsStyle`, `mainFloatingButtonAddStyle`, `mainDrawerImageButtonStyle`, `mainDrawerImageButtonMixerStyle`, `mainDrawerImageButtonInfoStyle`, `browserSaveImageButtonStyle`, `browserElementIcon*Style`, `browserCollectionsDlg*Style`, `channelList*Style`

**Lưu ý theo CLAUDE.md**: trước khi xoá phải grep cả tên chuỗi, build lại và chạy thử trên máy thật. Riêng nhóm `attrs.xml` nên giữ nếu `styles.xml` có thể còn được bổ sung.

## C4. Thuộc tính khai trùng giữa style và inline

Cả 15 nút thanh công cụ khai `layout_width`, `layout_height`, `padding`, `scaleType`, `background` **cả trong `style="@style/ModernToolbarIcon"` lẫn inline** (`activity_tg.xml:47–59` và 14 khối tương tự). Inline thắng, nên style chỉ còn tác dụng ở `layout_marginLeft` và `background` của nó bị ghi đè. Hệ quả thực tế: sửa `ModernToolbarIcon` để tăng vùng chạm **sẽ không có hiệu lực** — phải sửa cả 15 chỗ inline. **Đề xuất**: xoá các thuộc tính inline trùng, giữ một nguồn duy nhất là style.

## C5. Các điểm trợ năng nhỏ còn lại

- `res/layout/view_about_dialog.xml` — 20 `ImageView`/`Button`, **0 `contentDescription`**.
- `res/layout/activity_login.xml`, `activity_register.xml`, `activity_splash.xml`, `dialog_metronome_select.xml` (4 nút), `dialog_transport_options.xml` (2), `view_bend_dialog.xml`, `view_grace_dialog.xml`, `view_harmonic_dialog.xml`, `view_tremolo_*`, `view_trill_dialog.xml`, `view_text_dialog.xml` — đều có nút ảnh không `contentDescription`. Tổng cộng khoảng **40 nút ảnh không có nhãn** trên toàn app.
- Bàn phím số: **22 phím, chỉ 1 phím có `contentDescription`** (và nhãn đó lại sai, xem A5b).
- Tiêu đề bài hát chạy chữ (marquee) — `TGActivity.kt:491–493`. Chữ chuyển động gây khó cho người đọc chậm và cho `TalkBack`. Nên dùng `ellipsize="end"` + cho bấm vào để xem tên đầy đủ.
- Cỡ chữ: toàn bộ dùng `sp` (tốt, co giãn theo cài đặt hệ thống) — **trừ** `padding="8sp"` ở `styles.xml:236, 282` (ngược lại, padding không nên co giãn). Nhưng vì nhiều `TextView` có `layout_width` cố định (`grid_menu_item.xml:23` 60dp) và `singleLine` (`view_main_drawer_text_item.xml:5`), khi người dùng bật chữ to 130–200% thì chữ sẽ bị cắt thay vì xuống dòng. **Chưa kiểm chứng trên máy thật** nhưng theo cấu trúc layout là chắc chắn.
- `TGDialogUIUtils.java:25–27` dùng `getDefaultDisplay()` + `getSize()` đã bị đánh dấu lạc hậu (deprecated) từ API 30, trả về số không tính insets; nên đổi sang `WindowMetricsCalculator`.

## C6. Thiếu dịch

`res/values/strings.xml` có 618 chuỗi, `res/values-b+vi/strings.xml` có 562 → **56 khoá thiếu bản tiếng Việt** (chưa kiểm chứng từng khoá nào). Cộng với nhóm chữ hardcode ở A8.

## C7. Nền bo góc dùng cho activity toàn màn hình

`res/layout/activity_tg.xml:6` — `android:background="@drawable/rounded_dialog_bg_16dp_20per"`, tức một nền hộp thoại bo góc 16dp + viền trắng-30% 1dp được dùng cho activity phủ kín màn hình. Góc bo và viền sẽ rơi ra ngoài vùng nhìn thấy hoặc tạo một đường sáng 1dp sát mép màn hình. **Đề xuất**: đổi thành `?attr/colorSurface` hoặc bỏ.

---

# D. Trả lời gọn 5 câu hỏi đã đặt

**1. Khả dụng** — Vấn đề nặng nhất không phải thẩm mỹ mà là **tìm không ra chức năng**: bảng công cụ soạn nhạc chính chỉ mở bằng nhấn giữ (A4); đổi kiểu bàn phím ẩn sau nút hình con gà (A5b); hơn một nửa trong 15 icon nằm ngoài màn hình điện thoại mà không có vạch cuộn (A6); hai cặp icon trùng nhau trong đó một cái xoá nốt (A5a); ~40 nút ảnh không có nhãn (C5); một nút chỉ hiện Toast “đang phát triển” (B8); hai ô tuỳ chọn bị khoá không giải thích (B6). Vùng chạm: **không có chỗ nào đạt 48dp** (A3). Chữ tràn/cắt: nhãn 9sp rộng cố định 60dp (B7) và `singleLine` trong ngăn kéo (B11). Trạng thái không nhớ: ẩn/hiện bàn phím (B13).

**2. Nhất quán** — Có khung sườn (`attrs.xml` + `styles.xml` theo nhóm, 9 SECTION, đặt tên `TGxxx.yyy` khá tốt) nhưng **không có token**: `dimens.xml` chỉ 2 dòng và không ai dùng (B1); 65 mã màu hex rải rác 10 layout; 7 giá trị bo góc; 12 cỡ chữ; 3 thế hệ widget trộn lẫn (B10); thuộc tính khai trùng style/inline làm style mất hiệu lực (C4). Màu `#4db6ac` của thanh công cụ chính **không có trong bảng màu nào** (B2).

**3. Mức độ hiện đại** — `com.google.android.material:material:1.9.0` (cũ ~2 năm), theme kế thừa `Theme.Material3.DayNight.NoActionBar` (**đúng hướng**), có `values-night` (nhưng gần như không được nối vào theme — A2), `drawable-night` chỉ 1 file. Tràn viền: có listener insets ở `TGActivity` nhưng `enableEdgeToEdge()` bị comment và 3 activity còn lại không xử lý gì, trong khi `targetSdk 36` bắt buộc tràn viền (B9). Không dynamic color. Không Compose (đúng như mô tả). Điểm cộng: ViewBinding đã bật, `TGDialogUIUtils` đã có xử lý màn lớn, `preferences` dùng `androidx.preference`.

**4. Bố cục trên máy tính bảng** — **Không có bất kỳ `layout-sw600dp` hay `layout-land` nào** (A6). Chỉ có `values-w820dp/dimens.xml` với 1 dimen chết. Tức đúng là “phóng to layout điện thoại”. Thanh công cụ 15 icon ≈ 835dp: **không bị cắt mất chức năng** (nằm trong `HorizontalScrollView`) nhưng trên điện thoại dọc chỉ thấy ~7 icon và không có vạch cuộn nên coi như bị ẩn; trên tablet ngang thì thừa ~300dp bỏ không. Ngăn kéo cố định 300dp che hết nội dung dù màn ngang rộng 1152dp.

**5. Khả năng tiếp cận** — `contentDescription`: chỉ `activity_tg.xml` phủ đủ (15/15) nhưng toàn bộ bằng tiếng Anh hardcode, có cái sai chính tả (“Metronom”) và có cái là tên biến (“Delete_note_or_rest”); khoảng 40 nút ảnh khác không có nhãn; bàn phím 22 phím chỉ 1 nhãn và nhãn đó sai. Tương phản: ít nhất 5 tổ hợp dưới chuẩn — trắng/trắng ở 33 hộp thoại (A1, ~1:1), `#CCCCCC` trên trắng (1.6:1), `#FF8F00` trên trắng cho mục ngăn kéo (2.3:1), trắng trên `#6a6a6a` (3.4:1), trắng trên `#CCE6F2FF` của `ModernButton`. Cỡ chữ: dùng `sp` đúng cách nên **co giãn được**, nhưng bị `singleLine` và chiều rộng cố định làm cắt chữ khi người dùng bật chữ to; `9sp` ở `grid_menu_item.xml:25` quá nhỏ ngay cả ở mức 100%. Hai chỗ `padding="8sp"` là sai đơn vị theo hướng ngược lại.

---

# E. Lộ trình hiện đại hoá — 3 đợt

## Đợt 1 — Ít rủi ro, làm được ngay (1–2 ngày, không đổi cấu trúc)

Mục tiêu: chữa những chỗ **mất chức năng** và sửa nền móng màu, chỉ sửa file tài nguyên, gần như không chạm logic.

1. **Nối đủ vai màu M3 vào `AppBaseTheme`** (A2) — chỉ thêm ~12 dòng vào `styles.xml`. Đây là việc đòn đẩy lớn nhất: làm xong thì `values-night` và `colors.xml` mới thực sự hoạt động.
2. **Chữa nền hộp thoại + chữ trắng** (A1) — sửa 4 drawable (`rounded_dialog_bg_16dp_80per`, `..._20per`, `rounded_top_bg`, `rounded_bottom_bg`) cho có `<solid>` theo theme; đổi `@color/text_color_white`/`title_text_color_white` sang `?attr/colorOnSurface`. Một thao tác tìm-thay trên 33 file. **Chữa luôn 33 hộp thoại cùng lúc.**
3. **Tăng vùng chạm bằng `minWidth`/`minHeight` = 48dp** trong 4 style (`ModernToolbarIcon`, `TGKeyBoard.Button`, `TGImageButton`, `TGChannel.ListItemButton`) + xoá các thuộc tính inline trùng ở `activity_tg.xml` (A3, C4).
4. **Thêm `android:tooltipText` cho 15 nút thanh công cụ** và đưa `contentDescription` về `@string/...` (A8, A5d) — chữa phần lớn vấn đề “icon khó hiểu” mà không cần vẽ lại icon nào.
5. **Đổi 2 cặp icon trùng nghĩa trên bàn phím** (A5a) — chỉ sửa 4 dòng `android:src` trong `styles.xml:211–219`, dùng icon đã có sẵn.
6. **Thêm 1 nút mở bảng công cụ ngữ cảnh vào thanh công cụ** + thêm `Shift+O` vào bảng phím tắt (A4).
7. **Ẩn nút `add_chord`** hoặc đổi Toast thành thông báo tử tế (B8).
8. **Sửa `padding="8sp"` → `8dp`**, `textColor` ngăn kéo → `?attr/colorOnSurface`, `#CCCCCC` → `?attr/colorOnSurfaceVariant`, nhãn `9sp` → `12sp`, `singleLine` → `maxLines=2` (B11, B7, C5).
9. **Dọn rác cú pháp** trong `styles.xml`/`colors.xml` (C1) và đổi `android:text` chuỗi mẫu `"Email: user@example.com"` thành `tools:text` (A8).
10. **Tạo `res/values/dimens.xml` đầy đủ** (B1) — chưa cần dùng ngay, nhưng là nền để Đợt 2 làm bản tablet.

Sau Đợt 1: build `assembleDebug`, cài bản debug, **thử cả chế độ Sáng và Tối** (đây là điểm dễ hỏng nhất vì 152 chỗ `?attr/colorOnSurface` đổi màu cùng lúc), kiểm tra `META-INF/services` theo cảnh báo trong `CLAUDE.md`.

## Đợt 2 — Tablet và thống nhất màu/icon (3–5 ngày)

1. **Icon theo theme**: đổi `fillColor` cứng → `?attr/colorOnSurface` cho 10 icon phím số, 4 mũi tên, 15 icon thanh công cụ; đổi 15 `app:iconTint` → `app:tint` (A7, B3).
2. **Thống nhất màu màn hình chính** (B2): `Toolbar` → `MaterialToolbar` + `?attr/colorSurface`; thanh công cụ phụ → `?attr/colorSurfaceContainer` (hoặc chính thức hoá `#4db6ac` thành `colorTertiary` có bản night); dải phân cách → `?attr/colorOutlineVariant`; bỏ `ThemeOverlay.AppCompat.Dark.ActionBar`; bỏ nền bo góc trên activity (C7).
3. **Bàn phím**: nền phím đặc + ripple, áp `tabKeyBoardStyle` cho container, màu phím số về một màu (B4, B5).
4. **`res/values-sw600dp/dimens.xml` + `res/layout-sw600dp/`** cho `view_tab_keyboard_modern.xml` (phím 56dp, không căng ngang), thanh công cụ có nhãn chữ, ngăn kéo 360dp (A6).
5. **Menu ngữ cảnh**: bỏ 8 dải cuộn ngang, đổi sang lưới nhiều hàng tự xuống dòng (B7) — đây là chỗ tận dụng màn tablet tốt nhất.
6. **Tràn viền**: bật `enableEdgeToEdge()`, thêm insets cho Login/Register/Splash, thêm `displayCutout` + `ime` (B9).
7. **Splash co giãn được** (A6), **màn đăng nhập theo chế độ Tối** (B12).
8. **Dịch**: đưa toàn bộ chữ hardcode vào `strings.xml`, bù 56 khoá thiếu tiếng Việt (A8, C6).
9. Thêm mục **“Giao diện: Theo hệ thống / Sáng / Tối”** và **nhớ trạng thái ẩn/hiện bàn phím** (A7, B13).

## Đợt 3 — Chuẩn hoá Material 3 và dọn nhà (5–10 ngày, làm dần)

1. Nâng `material` 1.9.0 → 1.12.0; đổi hết `Widget.MaterialComponents.*` và `Widget.AppCompat.*` sang `Widget.Material3.*`; `Button` trần → `MaterialButton` (B10).
2. Thay `AlertDialog.Builder` ở 35 controller bằng `MaterialAlertDialogBuilder` + `ShapeAppearanceOverlay.App.Dialog.Rounded` (style này **đã viết sẵn** ở `styles.xml:13–16` mà chưa dùng); bỏ `TGDialogUIUtils` tự tính kích thước, hoặc đổi sang `WindowMetricsCalculator` (C5).
3. Bố cục 2 cột thật cho tablet ngang: ngăn kéo cố định + khuông nhạc + bàn phím ở cột phải, thay vì ngăn kéo che màn hình (A6).
4. Hoàn thiện hoặc bỏ hẳn những chỗ nửa vời: hộp thoại hợp âm (`view_chord_dialog.xml` — 21 mã màu cứng, chữ Việt cứng), ô “hiện khuông nhạc” bị comment, 2 ô tuỳ chọn bị khoá (B6, B8).
5. Dọn style/attr/tài nguyên chết (C3) — **theo đúng quy trình trong `CLAUDE.md`**: grep cả tên class lẫn chuỗi tên action, build, cài máy thật, xoá theo từng commit nhỏ.
6. Đổi tên màu ngược nghĩa `darkestColor`/`lightColor` sang tên theo vai (C2) — làm cuối cùng vì đụng nhiều chỗ.
7. Rà lại trợ năng bằng **Accessibility Scanner** trên máy thật: kiểm tra 48dp, tương phản, nhãn; và thử ở cỡ chữ hệ thống 130% / 200% để tìm chỗ cắt chữ còn lại.

---

## Ghi chú về giới hạn của bản rà soát này

- Tôi **chỉ đọc code**, không chạy app và không có ảnh chụp màn hình thật. Các kết luận về màu và tương phản được suy ra từ giá trị màu trong file và chuỗi kế thừa theme — tôi đã lần theo từng bước (`@color` → `?attr` → theme → M3 baseline) nhưng **giá trị cuối của các vai màu M3 baseline** (`colorOnSurface`, `colorSecondary`…) thì phụ thuộc vào Material 1.9.0, tôi chưa đọc bên trong thư viện.
- Những chỗ tôi ghi *“chưa kiểm chứng”*: hành vi tràn viền thực tế trên Android 15+, cỡ chữ hệ thống 200%, việc lưu mức thu phóng khuông nhạc, tab đang chọn trong ngăn kéo, và 56 khoá dịch cụ thể nào đang thiếu.
- Tôi **không sửa file nào**. File duy nhất được tạo là báo cáo này.
