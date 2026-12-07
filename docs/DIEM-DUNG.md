# Điểm dừng — phiên 07/12/2026 (sắp cạn hạn mức, chuẩn bị compact)

## Đang làm: T101 — nút đổi ngôn ngữ trong app

Chủ dự án đã chốt: nút nằm **trong trình đơn ba chấm**, chỉ **Tiếng Việt và English**.

### Đã xong và đã đẩy lên
- `9f5c848` — nền tảng: 4 chuỗi mới mỗi tệp, `res/xml/locales_config.xml`, `android:localeConfig` + `AppLocalesMetadataHolderService` ở **cả hai** manifest.
- `bdc982d` — mục "Ngôn ngữ" (icon `cg_translate`) giữa "Phím tắt" và "Giới thiệu" + hộp chọn `TGLanguageDialogController`.
- `3c76855` — **Việc A**: sửa lỗi mất bản nhạc khi đổi ngôn ngữ (`TGActivity.kt` + `TGLanguageDialogController.java`, 101 dòng thêm). **CHƯA NGHIỆM THU TRÊN MÁY.**

- `0df8993` — **Việc B**: ba liên kết (YouTube, Google Drive, chính sách riêng tư) bấm được,
  mở trình duyệt ngoài. Địa chỉ đọc từ chính chữ đang hiện, không viết lại trong mã.
  Màu `?attr/colorSecondary` + gạch chân: tương phản 5,48:1 (sáng) / 9,02:1 (tối) — Agent đo
  trên nền kính thật của hộp thoại, không phải `colorSurface`. Hàng TikTok giữ nguyên chữ thường.
  **CHƯA NGHIỆM THU TRÊN MÁY.** Cả 4 commit T101 đã đẩy lên.

### Hai điều Agent báo lại, chờ tôi quyết
1. **Hàng YouTube cao 24dp** (icon 24dp), mỏng bằng nửa ngưỡng 48dp của `app-ui-touch`.
   Agent không tự sửa vì brief nói "không đổi bố cục". Chữa một dòng:
   `android:minHeight="48dp"` vào `about_youtube_row`. → **nên làm**.
2. Khôi phục do đổi ngôn ngữ **không hiện** Snackbar "Đã khôi phục bản nhạc"
   (tham số `silent` mới). Đường khôi phục thật sau khi app bị giết vẫn hiện như cũ. → hợp lý, giữ.

### Bẫy mới Agent đo được, CHƯA ghi vào ORIENT.md
Con số tương phản trong chú thích `values/colors.xml` tính trên nền giấy `#FFBF5`, **không áp
dụng cho hộp thoại dùng tấm kính 92%**. `?attr/colorPrimary` (`#A85C00`) tụt từ 5,0:1 xuống
**4,27:1** trên nền kính — không đạt. Phải dán kính lên nền thật rồi mới tính.

## Việc PHẢI làm ngay khi mở phiên mới
1. Agent đã xong, không còn gì chưa commit. Bắt đầu thẳng từ bước dựng + nghiệm thu.
2. **Tự dựng và tự kiểm trên máy thật** (chủ dự án không kiểm commit):
   - Dựng: `export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"` rồi
     `cd app/android/build-scripts/chickenguitar-android && ./gradlew :apk:assembleDebug`
     (APK mới nhất: `ls -t *.apk | head -1`; luôn cài bản **debug**).
   - Ba phép thử Việc A: (a) gõ một nốt ở chế độ Soạn → ⋮ (2249,109) → "Ngôn ngữ" (2104,208)
     → English (861,788). **Nốt phải còn trên tờ nhạc, chế độ không được nhảy về Xem.**
   - Bấm thử từng liên kết trong màn Giới thiệu, ở cả chế độ sáng và tối.
   - Xong thì **trả máy về Tiếng Việt** và kiểm `ls //sdcard/Download/*.cg | wc -l` = **13**.
3. Ghi T101 vào `docs/TASKS.md`, commit, đẩy.

## Nợ còn treo (ngoài T101)
- Chưa kiểm riêng xem bản sửa T100 có cứu luôn **đếm nhịp vào bài** (`MidiPlayerCountDown`)
  và **tiếng xem trước nốt** khi soạn nhạc hay không.
- Nên thêm log mức `warn` vào `MidiChannelRouter.sendNoteOn` để lần sau nốt bị bỏ im lặng thì lộ ra.
- Chủ dự án chưa gửi đường liên kết TikTok.
- Màn Giới thiệu bản **tiếng Anh** chưa bao giờ được xem hết trên máy.
- Ý tưởng "công cụ bám trên sheet" đang gác lại — **phải chủ động nhắc chủ dự án bàn lại**.
- Hàng đợi cũ: làm lại luồng soạn nhạc (ưu tiên số 1 của chủ dự án, mới xong bước 1/4),
  `.gp5` mất 4 dòng lời (T12), ba cờ debug trước khi phát hành, T30 Premium khi đã đăng nhập,
  T82 hộp thoại gọn, T83 bảng bend, T84 tiếp thị/quảng cáo, cuộn còn 19–20 ms/khung,
  đua `TGTransportCache`, trang Cài đặt chưa có đường vào, trang store thiếu bản Việt/Trung,
  23 thư mục ngôn ngữ TuxGuitar bỏ lại đóng băng ở 369 chuỗi.
