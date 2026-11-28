# Sổ quyết định — ChickenGuitar

Mỗi mục: chọn gì · loại gì · vì sao · hệ quả phải chấp nhận.

**Luật:** sắp đổi một quyết định thì **đọc mục cũ trước**, viết mục mới nói rõ
thay thế mục nào, và **xoá đường cũ trong cùng commit**. Để lại nửa đường cũ
chính là cách rác sinh ra.

File này do Claude (vai điều phối) giữ. Agent làm nhiệm vụ **không ghi vào đây**.

---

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
