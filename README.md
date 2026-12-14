# ChickenGuitar

Trình soạn và đọc tab guitar cho Android. Dự án là **bản rẽ nhánh (fork) của
[TuxGuitar](https://sourceforge.net/projects/tuxguitar/)**.

> **English summary.** ChickenGuitar is an Android guitar-tablature editor and
> player, derived from TuxGuitar. It is distributed under the **GNU Lesser
> General Public License, version 2.1 or later**. This repository is published
> so that users of the app can obtain the complete corresponding source code,
> as the licence requires. See [Licence](#giấy-phép) below.

---

## Giấy phép

**GNU Lesser General Public License, version 2.1 or later (LGPL-2.1-or-later).**

Toàn văn giấy phép nằm trong tệp [`LICENSE.LGPL-2.1`](LICENSE.LGPL-2.1).
Danh sách ghi công và các thư viện bên thứ ba nằm trong [`NOTICE`](NOTICE).

Kho này được công khai để **người dùng app lấy được mã nguồn**, đúng nghĩa vụ
mà LGPL đặt ra. Những thay đổi so với TuxGuitar gốc nằm trong lịch sử git của
chính kho này.

## Bạn được làm gì với mã này

- **Được** sao chép, nghiên cứu, sửa đổi và phân phối lại, theo điều kiện của LGPL-2.1.
- **Được** tạo bản rẽ nhánh (fork) của riêng bạn và sửa thoải mái trong đó.
- **Được** gửi pull request để đề nghị thay đổi. Chủ dự án có toàn quyền nhận hoặc từ chối.
- **Không** ghi thẳng vào kho này — nhánh `main` chỉ chủ dự án mới đẩy được.
- Nếu bạn phân phối bản sửa đổi, bạn **phải** giữ nguyên giấy phép LGPL cho
  phần mã bắt nguồn từ TuxGuitar, và cho người dùng của bạn lấy được mã nguồn.

Tên **ChickenGuitar**, biểu trưng (logo) và ảnh chụp dùng trên cửa hàng **không**
thuộc phạm vi giấy phép mã nguồn. Bản rẽ nhánh của bạn cần dùng tên và biểu
trưng khác trước khi phát hành.

## Cách dựng

Cần **JDK 17** và **Android SDK** (`compileSdk 36`).

```bash
cd android/build-scripts/chickenguitar-android
./gradlew :apk:assembleDebug      # bản thử, cài được ngay
./gradlew :apk:bundleRelease      # bản phát hành (AAB)
```

Bản phát hành chỉ được ký khi có tệp `keystore.properties` đặt cạnh
`settings.gradle`, gồm bốn dòng `storeFile` / `storePassword` / `keyAlias` /
`keyPassword`. Tệp đó **không** nằm trong kho và không bao giờ được đưa vào.
Thiếu tệp thì bản release ra **không ký** kèm cảnh báo rõ ràng — cố ý làm vậy,
vì một bản không ký thì nhận ra ngay, còn một bản ký sai khoá thì nhìn giống thật.

## Về các khoá trong mã nguồn

Trong kho có vài chuỗi trông giống khoá bí mật — khoá Firebase (`AIza…`), khoá
công khai của RevenueCat (`goog_…`), mã đơn vị quảng cáo AdMob (`ca-app-pub-…`).
Đây là **định danh công khai theo thiết kế**: chúng vốn nằm sẵn trong tệp APK
phát hành mà ai cũng giải nén đọc được. An toàn của hệ thống dựa vào luật bảo
mật phía máy chủ, không dựa vào việc giấu các chuỗi này.

**Không có khoá riêng, chứng thư ký, hay tài khoản dịch vụ nào trong kho này.**

## Cấu trúc thư mục

| Thư mục | Nội dung |
|---|---|
| `common/` | Phần lõi không phụ thuộc nền tảng: mô hình bản nhạc, đọc/ghi tệp, bộ phát MIDI |
| `android/ChickenGuitar-android/` | Giao diện Android |
| `android/build-scripts/` | Cấu hình Gradle, module đóng gói APK/AAB |
| `docs/` | Tài liệu nội bộ của dự án (tiếng Việt) |

## Định dạng tệp đọc/ghi được

ChickenGuitar (`.cg`) · TuxGuitar (`.tg`) · Guitar Pro 1–5 (`.gp3`, `.gp4`, `.gp5`) ·
Guitar Pro 6–7 (`.gpx`) · PowerTab (`.ptb`) · MIDI · LilyPond · PDF · ASCII.

## Ghi công

ChickenGuitar tồn tại được là nhờ công sức của những người làm nên **TuxGuitar**.
Xin cảm ơn họ.
