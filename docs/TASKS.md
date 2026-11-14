# Sổ nhiệm vụ ChickenGuitar

Cập nhật: 14/11/2026. Chủ dự án bổ sung nhiệm vụ trong quá trình làm việc.
Claude giữ sổ này, giao việc cho tối đa **2 Agent** cùng lúc, và review kết quả
trước khi báo lại.

## Đang làm

| # | Nhiệm vụ | Trạng thái | Ghi chú |
|---|---|---|---|
| T1 | **Sơ đồ hợp âm trên tab sheet** — hiện hình ảnh thế bấm hợp âm trên bản nhạc | Dở dang | Branch `feature/chord-diagram-library`. Đã có `ChordDiagramView`, `TGChordPlaybackOverlayPanel`, `ChordLibraryRepository`. Nhánh này **bật lại** checkbox chord mà commit 32 đã tắt |
| T2 | **Rà soát UI/UX** — giao diện đã tối ưu chưa, đề xuất hiện đại hoá, bố trí lại | Mới | Agent đang khảo sát |
| T3 | **Review code cũ** — code do chủ dự án + Copilot viết, chưa từng chạy lint | Mới | Agent đang khảo sát |
| T4 | **Viết nốt bằng bút cảm ứng** trên máy tính bảng | Mới, chưa khởi động | Tính năng lớn: nhận nét bút, bắt điểm vào khuông/dây, cử chỉ xoá |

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
