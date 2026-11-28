# ChickenGuitar — hướng dẫn cho Claude

Ứng dụng đọc/soạn Tablature & Sheet nhạc cho Android, phát triển từ mã nguồn mở
**TuxGuitar**. Đã phát hành trên Google Play: `com.jay.chickenguitar`.
Phần desktop của TuxGuitar đã bị xoá khỏi dự án, chỉ còn nhánh Android.

## ĐỌC TRƯỚC — ba file này, theo đúng thứ tự

Phiên làm việc mới **không nhớ gì** về các phiên trước. Mọi thứ cần biết đều nằm
trên đĩa, không nằm trong trí nhớ ai. Đọc đủ ba file dưới là đứng dậy đi tiếp
được, không cần dò lại 1.250 file mã nguồn.

1. **`docs/ORIENT.md`** — bản đồ địa hình: mốc nào ở đâu, và danh sách bẫy đã
   trả giá (đánh số). **Đọc trước khi grep.** Nếu phải grep 5 lượt mới tìm ra
   một thứ, thứ đó thiếu ở đó — thêm vào trước khi đóng việc.
2. **`docs/TASKS.md`** — sổ nhiệm vụ T1…T34: việc nào xong, việc nào đang dở,
   quyết định nào đã chốt kèm lý do (để không ai bàn lại).
3. **`docs/worklog/`** — điểm dừng của các nhiệm vụ **đang chạy dở**. Có file ở
   đây nghĩa là có việc bỏ giữa chừng: đọc nó trước khi bắt đầu lại việc đó.
   Nhiệm vụ xong thì file bị xoá, nên thư mục rỗng = không có việc treo.

Rồi mới đọc tiếp file này để nắm luật làm việc.

**Mở phiên mới thì mở ngay trong `D:\01_PROJECTS\ChickenGuitar\app`**, đừng mở
ở thư mục cha hay ở home — mở đúng chỗ thì file này tự được nạp, mở sai thì
không, và phiên mới sẽ làm việc mà không biết một luật nào.

**Viết đường dẫn Windows vào file tài liệu thì phải kiểm lại bằng `cat -v`.**
Chính dòng ngay trên đã từng bị hỏng: dãy `\01` bị hiểu thành byte điều khiển
0x01 và `\app` thành 0x07, nên dòng chỉ đường cho phiên mới đọc ra là một
đường dẫn không tồn tại. Đọc file bình thường thì **không thấy** được lỗi này.
Nguyên nhân: `perl -pe 's/.../.../'` và `print "..."` đều hiểu dấu gạch chéo
ngược là mã thoát. Khi cần chèn dấu gạch chéo ngược, dùng `chr(92)` trong perl,
hoặc viết cả đoạn bằng heredoc trích dẫn (`<<'EOF'`) để không ai dịch mã thoát.

Đổi tài khoản Claude **không** làm mất gì: mã nguồn, lịch sử git và ba file trên
nằm trên máy, không nằm trong tài khoản.

## Giao tiếp

- Trả lời bằng **tiếng Việt**, giải thích bằng việc cụ thể, tránh thuật ngữ trần.
- Chủ dự án tự học, đã tự xuất bản app lên CH Play, nhưng không nắm chi tiết kỹ
  thuật sâu. Khi có nhiều phương án: **tự chọn phương án tốt nhất và nói rõ lý do**,
  đừng bắt chọn giữa các lựa chọn khó so sánh.
- Vẫn phải hỏi trước khi làm việc khó đảo ngược hoặc đụng tới tiền/tài khoản:
  xoá dữ liệu, `push --force`, gỡ app khỏi máy, mua hàng thật, upload lên Play.

## Bố cục

Repo này nằm ở `D:\01_PROJECTS\ChickenGuitar\app\`. Bên cạnh nó, **ngoài git**:
`docs/` tài liệu, `store/` ảnh & mô tả CH Play, `_releases/` bản build,
`_secrets/` khoá ký và service account.

| Thư mục trong repo | Nội dung |
|---|---|
| `android/ChickenGuitar-android/` | Module chính: Activity, dialog, action, res |
| `android/ChickenGuitar-android-gervill*/` | Tổng hợp âm thanh + soundbank `.sf2` |
| `android/ChickenGuitar-android-midi*/` | Cổng MIDI |
| `android/ChickenGuitar-android-browser-saf*/` | Mở file qua Storage Access Framework |
| `android/ChickenGuitar-PrivacyManagerment/` | Trang chính sách bảo mật (Firebase Hosting) |
| `android/build-scripts/chickenguitar-android/` | **Gốc Gradle** — mở thư mục NÀY bằng Android Studio |
| `common/` | lib, editor-utils, parser gtp/gpx/ptb, xuất pdf/ascii/lilypond |
| `docs/` | Tài liệu kỹ thuật |
| `fastlane/` | Metadata Google Play (8 ngôn ngữ) |

## Build

Java hệ thống là **bản 8, quá cũ** cho AGP 8.7. Phải dùng JDK kèm Android Studio:

```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
cd android/build-scripts/chickenguitar-android
./gradlew :apk:assembleDebug     # bản để test
./gradlew :apk:bundleRelease     # bản để upload Play
```

Bản build rơi vào `apk/build/outputs/`. Chuyển `.aab` sang `_releases/aab/` sau mỗi
lần build — `.gitignore` đã chặn `*.aab` để `.git` không phình lại (đã từng lên 189 MB).

## Test trên máy thật

Chi tiết: `docs/TEST-AN-TOAN-TREN-MAY-THAT.md`. Tóm tắt:

- **Luôn cài bản `debug`**, không bao giờ cài bản `release` lên máy của chủ dự án.
- Bản debug **tự tắt hẳn quảng cáo** (không gọi `MobileAds.initialize`). Muốn xem
  quảng cáo test thì đổi `SHOW_ADS_IN_DEBUG = true` trong `AdManager.kt` — khi đó
  vẫn dùng Ad Unit ID **test**, không bao giờ dùng ID thật.
- Không bấm vào quảng cáo thật từ máy lập trình: AdMob tính là invalid traffic,
  có thể khoá tài khoản AdMob (không làm app bị gỡ khỏi CH Play — hai hệ thống khác nhau).
- Không thử mua gói Premium bằng tài khoản thật: bị trừ tiền thật. Phải qua
  License testing của Play Console + cài từ kênh internal testing.

## Những thứ TUYỆT ĐỐI không được "dọn"

Đã có người nhầm đây là dấu vết TuxGuitar sót lại. **Không phải.**

| Chỗ | Vì sao giữ |
|---|---|
| `application/x-tuxguitar` trong 2 `AndroidManifest.xml` và `TGStream.java` | MIME type của định dạng file. Đổi là app mất khả năng mở file `.tg` do app khác gửi sang |
| `TGFileFormat("TuxGuitar 2.0", ...)` trong `TGStream.java` | Tên hiển thị khi mở file TuxGuitar thật. Đổi thành ChickenGuitar là sai sự thật |
| `src/test/resources/*.tg` | Dữ liệu kiểm thử |
| Chữ "TuxGuitar" viết hoa trong tài liệu | Tên dự án gốc, phải ghi công |

## Bẫy đã gặp

**Tô mảng đặc bằng `PATH_FILL` thì màu lấy từ `setBackground`, KHÔNG phải
`setForeground`.** Quên là hình vẽ ra bằng màu nền — vô hình, build vẫn xanh,
không log gì. Lỗi này nằm im trong mã vẽ nốt mờ từ T11 tới 16/11: kéo nốt ra
ngoài ô nhịp không thấy gì, nốt mờ trên khuông nhạc chỉ hiện với nốt trắng.
Sửa **tại chỗ gọi**, đừng sửa `TGPainterImpl` — lớp vẽ đó dùng chung cả app,
đổi ở đó là đổi mọi hình được tô trong bản nhạc.


- **Đăng ký plugin im lặng.** `apk/build.gradle` gộp danh sách plugin bằng
  `it.exists() ? it.getText() : ""`. Thiếu file là **bỏ qua không báo lỗi**. Module
  `ChickenGuitar-midi` từng sót tên cũ nên MIDI import/export âm thầm biến mất.
  Sau khi thêm/đổi tên module, phải kiểm tra file sinh ra:
  `apk/build/generated/chickenguitar-android-apk-src/share/META-INF/services/app.chickenguitar.util.plugin.TGPlugin`
- **`main` từng không build được** suốt 3 commit vì `TGActivity.kt` tham chiếu class
  chưa commit. Luôn build thử trước khi coi là xong.
- **Module library `ChickenGuitar-android` NAY ĐÃ CÓ `BuildConfig`** (bật từ T42,
  23/11). Dùng `app.chickenguitar.android.BuildConfig.DEBUG` để biết đang là bản
  debug. Vài chỗ cũ vẫn dùng `ApplicationInfo.FLAG_DEBUGGABLE` lúc chạy — cả hai
  đều đúng, đừng ngạc nhiên khi thấy lẫn lộn.
- **KHOÁ KÝ — câu cũ ở đây SAI, đã kiểm lại 29/11/2026.** Bản release **không**
  ký bằng `debug.keystore`. Khoá thật là **`E:\Key_store\Jay_android_key.jks`**
  (chủ dự án xác nhận; khớp chứng thư `CN=Jay`). Ba điều phải nhớ:
  1. **Khoá đó nằm NGOÀI dự án và KHÔNG được sao lưu ở đâu khác.** Thứ duy nhất
     trong `_secrets/keystore-backup/` là `debug.keystore`, đã kiểm chứng thư:
     `CN=Android Debug` — khoá gỡ lỗi mặc định, **không phải** khoá phát hành.
     **Ổ E hỏng hoặc mất là app không bao giờ cập nhật được trên CH Play nữa.**
  2. **`keystore.properties` hiện KHÔNG tồn tại**, mà `apk/build.gradle` (từ
     23/11) đọc khoá từ đó. Thiếu nó thì `bundleRelease` ra bản **không được
     ký** — chỉ `logger.warn`, **không báo lỗi**, build vẫn xanh. Đúng loại lỗi
     câm dự án hay dính. Trước khi phát hành phải tạo tệp đó ở gốc Gradle
     (`android/build-scripts/chickenguitar-android/`), trỏ `storeFile` sang khoá
     trên ổ E. Tệp đó **đã bị gitignore — không bao giờ commit nó**.
  3. Cạnh khoá có `My_key.PNG`, nhiều khả năng là ảnh chụp mật khẩu. **Đừng mở
     khi không cần.** Để mật khẩu cùng thư mục với khoá nghĩa là mất một là mất
     cả hai — đã nêu với chủ dự án.
- **`setOnFinish` của `TGActionProcessor` chạy trên LUỒNG NỀN**, không phải luồng
  giao diện (`TGPooledThreadHandler`). Vẽ lại thì chịu được, nhưng **`Toast`
  tạo ở đó làm app chết thật** (`Can't toast on a thread that has not called
  Looper.prepare()`). Build vẫn thành công, chỉ lộ ra khi cầm máy bấm. Mọi thứ
  chạm vào giao diện trong `setOnFinish` phải đẩy qua `Handler` của luồng chính.
  Đã dính 16/11 ở `TGRadialNoteMenuView`.

- **Thứ tự dây trong hợp âm bị LẬT khi vẽ.** `TGChord` lưu `strings[0]` = **dây 1**
  = Mi cao. `TGChordImpl.paintDiagram()` vẽ chỉ số 0 ở **CỘT NGOÀI CÙNG BÊN PHẢI**:

  ```java
  float noteX = x + ((getStringSpacing() * (countStrings() - 1)) - (getStringSpacing() * i));
  ```

  Đây là chuẩn sách nhạc (Mi trầm bên trái). Nhưng nếu dựng lưới giao diện mà cột
  trái nhất là chỉ số 0, bản nhạc sẽ vẽ **ngược hoàn toàn**. Quy đổi:
  `cột thứ k tính từ trái` ↔ `strings[5 - k]`.

  Chủ dự án đã vấp lỗi này một lần. Đã kiểm chứng bằng bản xuất PDF: nhập
  `{0,1,0,2,3,-1}` ra đúng hợp âm Đô trưởng `x32010`, dấu ✕ nằm bên trái.

## Nguyên tắc giao diện — chủ động sửa khi gặp

Đây là app cảm ứng trên điện thoại và máy tính bảng, không phải phần mềm desktop
thập niên 2000. Khi gặp các kiểu cũ dưới đây **ở bất cứ đâu trong dự án**, được
phép và nên chủ động thay, không cần hỏi lại:

| Kiểu cũ, cần thay | Thay bằng |
|---|---|
| Ô nhập số để chọn vị trí/khoảng (ví dụ "Ngăn đầu: `[3]`") | Thanh trượt hoặc vuốt trực tiếp trên chính đối tượng đó |
| Ô vuông đánh dấu (checkbox) | Công tắc gạt (toggle / switch) |
| Bắt người dùng tự tính ra con số | Cho họ kéo, thấy kết quả ngay khi kéo |
| Nhồi toàn bộ dữ liệu lên một màn hình | Chỉ hiện phần đang cần, cho trượt tới phần còn lại |
| Vùng chạm nhỏ hơn 48×48dp | Nới ra đủ 48dp |
| Bắt gõ chữ khi có thể chọn | Danh sách chọn, hoặc gợi ý sẵn |

Lý do chủ dự án nêu rõ: người dùng cầm máy bằng tay, ngón tay không gõ số chính
xác được, và màn hình điện thoại không đủ chỗ để hiện hết mọi thứ cùng lúc.

**Thẩm mỹ chủ dự án muốn:** hiện đại, có cảm giác chiều sâu — đổ bóng nhẹ, lớp
nổi, chuyển động có quán tính. Không bắt buộc, nhưng làm được thì nên làm. Không
đánh đổi bằng độ tương phản chữ hay tốc độ khung hình.

**Quy tắc "chỉ hiện phần đang cần".** Cần đàn guitar có hơn 20 ngăn. Hiện hết sẽ
che kín màn hình điện thoại và mỗi ngăn bé tí không bấm trúng. Đúng cách: hiện
**4–6 ngăn**, có thanh trượt để dời cửa sổ nhìn dọc theo cần đàn. Áp dụng tương tự
cho mọi danh sách dài, bàn phím, bảng chọn.

## Mượt là yêu cầu cốt lõi, không phải điểm cộng

Đây là app âm nhạc. Nhạc mượt thì app phải mượt — chủ dự án nêu rõ đây là tính
chất chủ đạo của sản phẩm.

**Quy tắc thường trực: hễ chỗ nào có thể làm mượt hơn thì phải chủ động đề xuất,
không chờ được yêu cầu.** Gồm cả những chỗ "vẫn chạy được":

- Thứ gì nhảy theo từng bước rời rạc mà mắt thấy được → nội suy theo thời gian
  cho nó trôi đều (cuộn khi phát, nốt đang phát, con trỏ, thanh tiến trình).
- Thứ gì đột ngột hiện/biến mất → cho mờ dần hoặc trượt vào.
- Thứ gì phải chờ mới thấy → hiện khung tạm trước, đừng để màn hình trắng.
- Khung hình rơi dưới 60fps khi phát nhạc → coi là lỗi, không phải "chấp nhận được".

Mốc so sánh: mắt người nhận ra giật ở khoảng **trên 16ms một khung hình**. Thứ gì
chỉ cập nhật mỗi nốt một lần — ở tempo 90 là hơn 600ms — sẽ thấy giật rõ với nốt
dài, dù nốt ngắn nhìn có vẻ ổn. Đừng lấy nốt ngắn ra làm bằng chứng là đã mượt.

## Checklist trước khi upload lên Play

```
AdManager.kt             FORCE_TEST_ADS = false
AdManager.kt             adsEnabled -> ban release luon true (khong can sua)
PremiumStatusRepository  _isPremium khởi tạo = false
PremiumStatusRepository  chan Premium con nguyen o ban release
                         (T43 chi noi o debug qua BuildConfig.DEBUG - kiem lai
                          dieu kien do van la BuildConfig.DEBUG, khong phai true)
SaveLimitManager.kt      gioi han 3 lan luu/ngay con nguyen o ban release
                         (T42 chi noi o debug qua BuildConfig.DEBUG — kiem lai
                          dieu kien do van la BuildConfig.DEBUG, khong phai true)
```

Build `bundleRelease`, kiểm tra versionName tăng, rồi upload.

## Dọn code chết — được phép, nhưng cẩn thận

Chủ dự án **cho phép xoá** hàm/file không còn được gọi ở đâu. Dự án clone từ
TuxGuitar rồi viết lại nên còn nhiều file cũ không dùng.

**Nhưng ở dự án này, "không thấy ai gọi" KHÔNG có nghĩa là chết.** Ba cơ chế gọi
gián tiếp không xuất hiện trong kết quả tìm kiếm thông thường:

1. **Plugin nạp qua `META-INF/services`** — class được nạp bằng phản chiếu
   (reflection) theo tên ghi trong file text. Ví dụ `MidiSongReaderPlugin`.
   Kiểm tra: `common/*/share/META-INF/services/app.chickenguitar.util.plugin.TGPlugin`
2. **Action đăng ký theo chuỗi tên** trong `TGActionConfigMap`, gọi qua
   `TGActionProcessor(context, "action.view.xxx")`. Grep tên class sẽ không ra.
3. **Resource gọi từ XML** — layout, drawable, string tham chiếu lẫn nhau và
   tham chiếu từ `R.*`.

Quy trình bắt buộc trước khi xoá bất cứ thứ gì:
- Grep **cả tên class lẫn chuỗi tên action/plugin** trong toàn bộ `src` và `res`.
- Build lại và **cài lên máy thật chạy thử**, không chỉ dựa vào "build thành công".
- Xoá theo từng commit nhỏ, mỗi commit một nhóm, để lùi lại được.

Từng có tiền lệ: module `ChickenGuitar-midi` sót tên cũ, plugin không được đăng ký,
MIDI import/export biến mất âm thầm mà build vẫn thành công.

## Cách làm việc khi chủ dự án không duyệt commit

Chủ dự án đã giao toàn quyền và không kiểm tra từng commit. An toàn phải đến từ
quy trình, không đến từ người duyệt. Đọc `docs/reports/BAI-HOC-2026-11-14.md`
để biết vì sao các quy tắc dưới đây tồn tại.

1. Commit nhỏ, mỗi commit một ý, để lùi được từng bước.
2. Thông điệp commit ghi **vì sao**, không chỉ ghi **cái gì**.
3. Thay đổi có rủi ro → đặt tag trước khi làm.
4. **Không bao giờ báo "xong" nếu chưa cài lên máy thật và chạy thử.**
   "Build thành công" không phải là bằng chứng — xem phần Bẫy đã gặp.
5. Việc không đảo ngược được hoặc đụng tới tiền/tài khoản thì **dừng lại hỏi**,
   bất kể đã được giao toàn quyền: `push --force`, xoá dữ liệu, gỡ app khỏi máy,
   mua hàng thật, upload lên Google Play.
6. Báo cáo của Agent phụ là **đầu vào để thẩm định**, không phải kết luận. Phải
   tự kiểm chứng lại trước khi trình bày với chủ dự án.

Mốc phục hồi và bản sao:
- Tag `clean-verified-2026-11-14` — trạng thái đã kiểm chứng trên máy thật
- `_backup/*.bundle` — toàn bộ lịch sử trong 1 file, khôi phục bằng `git clone`

## Thiết kế là việc phải CHỦ ĐỘNG đề xuất, không đợi chủ dự án tả

Đã xảy ra thật (15/11): Agent dựng một **thanh công cụ nốt nhạc** kiểu cũ. Nó
chạy đúng, có ảnh chụp, không crash — nên lọt qua review. Chủ dự án phải tự nhìn
ra và bác, rồi tự mô tả phương án hiện đại hơn (bảng chọn nửa hình tròn ở mép).
Đó là việc đáng ra Claude phải đề xuất trước.

**Nguyên nhân gốc, phải chặn:**

1. Bảng kiểm review chỉ hỏi *"có chạy đúng không"*, **không có ô nào hỏi
   *"thiết kế này có đáng không"***. Cái cũ mà chạy đúng thì không ai chặn.
2. Dự án gốc là **TuxGuitar — phần mềm máy tính**. Trong code có sẵn thanh công
   cụ, hộp thoại, bảng chọn kiểu desktop. Bám theo cái có sẵn thì nhanh và an
   toàn, và đó chính là cái bẫy.

**Quy định:**

- **"Làm giống code cũ" KHÔNG phải lý do hợp lệ.** Code gốc là giao diện máy
  tính của 20 năm trước. Giống nó là **dấu hiệu cần xem lại**, không phải bằng
  chứng là đúng.
- **Mỗi phần người dùng phải chạm vào: đưa 2 phương án + lựa chọn của Claude +
  lý do, TRƯỚC khi Agent viết code.** Chủ dự án phủ quyết lúc còn là phương án
  thì rẻ; dựng xong mới sửa thì đắt.
- **Thêm vào bảng kiểm review Agent:** ngoài "chạy đúng / đã kiểm chứng", bắt
  buộc hỏi thêm *"cách này có phải kiểu desktop cũ không? có cách nào hợp cảm
  ứng hơn không?"*. Nếu có thì **gỡ ra làm lại**, đừng sửa dần.
- Chủ dự án đã nói rõ: thích **cảm giác 3D hiện đại**, toggle thay checkbox,
  thanh trượt thay số. Xem thêm mục "Nguyên tắc giao diện — chủ động sửa khi gặp".

Sai lầm cần tránh: **có rule rồi vẫn không tự áp lên việc mình đang duyệt.**

## Một thiết bị = một Agent. Không chia sẻ.

Đã xảy ra thật **hai lần** (15/11), gây mất công đo được:

- Lần 1: hai Agent cùng thao tác trên Galaxy Tab. Một bên thấy app tự mở menu,
  tự nạp file nhạc. Nó tra git mới biết bên kia đang dùng chung máy, và **tự
  tuyên bố mọi quan sát "chạm rồi thấy đổi" của mình là không đáng tin** — báo
  lại là không kiểm chứng được phần quan trọng nhất.
- Lần 2: app bị gỡ/cài lại giữa phép thử 2 lần, hộp thoại lỗi của Agent khác
  hiện lên trong phiên của mình, bản nhạc tự đổi bài 2 lần, Gemini tự mở đè lên.
  Một phép thử phải bỏ dở.

**Quy định:**

- **Chỉ MỘT Agent được dùng thiết bị thật tại một thời điểm.** Khi giao việc cho
  2 Agent song song, chỉ một bên được quyền cài APK và chạm máy; bên kia làm
  phần thuần logic, hoặc dùng **bộ thử ngoại tuyến** (biên dịch lib+pdf bằng
  javac, chạy engine dàn trang trên JVM, xuất PDF, rasterise rồi xem).
- Nếu cả hai đều cần máy: **xếp hàng, đừng chạy song song.** Chậm hơn một lượt
  rẻ hơn một báo cáo không đáng tin.
- Trong lời giao việc, phải nói rõ: *"máy này của bạn một mình"* hoặc *"có Agent
  khác đang dùng máy — nếu thấy app tự đổi trạng thái thì báo lại, đừng kết luận
  về hành vi app"*.

Đây là **lỗi điều phối của Claude**, không phải lỗi Agent. Cả hai Agent đều phát
hiện và báo đúng.

## Chiều sâu: NHOÈ như ống kính, không phải CHÓI sáng. Và phải chọn lọc.

Chủ dự án thử bản nháp T16 và bác (15/11). Hai lỗi, cả hai đều **do chỉ thị của
Claude**, không phải Agent làm sai:

**Lỗi 1 — dán chồng ảnh với alpha khác nhau cho ra LOANG TRẮNG, không phải nhoè.**
Claude đã dặn "tuyệt đối không làm nhoè thật, quá đắt, hãy dán ảnh nhiều lần với
alpha khác nhau". Kết quả: bản nhạc **trông như bị chói/lỗi màn hình**, chủ dự án
nói người dùng sẽ tưởng app hỏng.

Cách đúng: **làm nhoè THẬT bằng `RenderEffect.createBlurEffect`, nhưng trên một
lớp ĐÃ LƯU SẴN.** Nhoè ảnh đệm của bản nhạc **một lần** mỗi khi nội dung đổi, giữ
hai bản (nét + nhoè), rồi mỗi khung hình chỉ **dán 2 ảnh** — nét ở vùng đang tập
trung, nhoè ở ngoài. Vừa ra đúng chất ống kính, vừa rẻ. Đừng nhoè lại từng khung.

Máy dưới Android 12 không có `RenderEffect` → **quay lại phẳng hoàn toàn**, đừng
thay bằng loang sáng. Chủ dự án nói rõ: *"nếu không được thì quay lại như cũ sẽ
tốt hơn"*.

**Lỗi 2 — áp hiệu ứng cho TẤT CẢ mà không chọn lọc thì tệ hơn thiết kế phẳng.**
Chủ dự án chỉ ra: dải nền xám nổi lên sau dòng lời bài hát, khung chữ nhật quanh
các con số toạ độ cũng nổi — thừa và mất thẩm mỹ.

**Nguyên tắc (chủ dự án phát biểu, áp cho TOÀN APP):**

| Vai trò | Cách vẽ |
|---|---|
| Đang nổi bật / đang được chú ý | **nét, to, rõ**, có hiệu ứng |
| Làm nền cho thứ nổi bật | **giảm nét, nhoè, mờ** — kiểu ống kính lấy nét |

- Độ nổi/đổ bóng **chỉ dành cho mặt phẳng nổi thật sự**: hộp thoại, bảng chọn
  vòng tròn, vùng nốt đang phát. **KHÔNG** áp cho thành phần nội dung: lời bài
  hát, con số ngăn đàn, dòng kẻ khuông nhạc, số thứ tự ô nhịp.
- Trước khi thêm hiệu ứng ở đâu, hỏi: *"thứ này có đang được chú ý không?"*
  Không thì để yên.

### Điều kiện áp dụng: nhoè được khi nền ĐỨNG YÊN

Cách nhoè đúng (nhoè một lần bằng `RenderEffect` vào một lớp nhớ sẵn, rồi mỗi
khung chỉ dán hai ảnh) **chỉ dùng được khi lớp nền không đổi**. Chỗ nào nội dung
vẽ lại mỗi khung — cuộn liên tục khi phát nhạc — thì ảnh nhoè cũng phải làm lại
mỗi khung, và nó quá đắt.

Ở những chỗ đó dùng **làm TỐI dần ra ngoài** (gradient), đặt ở tầng phần cứng
(`TGSongView.onDraw`). Đo thật: tốn ~1ms/khung. Dựng `LinearGradient` **một
lần** rồi mỗi khung chỉ dịch bằng `setLocalMatrix` — đừng sinh rác 60 lần/giây.

Làm tối dần ra ngoài **không phải** là quay lại cái loang sáng đã bị bác: cái bị
bác là nền **sáng lên** như chói đèn, cái này là xung quanh **tối đi** để chỗ
đang vang lên nổi bật. Ngược chiều nhau.

## Luật phải HẸP đúng bằng lý do sinh ra nó

Claude từng ra luật "phối cảnh chỉ bật ở chế độ Xem". Lý do thật hẹp hơn nhiều:
phối cảnh làm lệch toạ độ chạm **khi sửa nhạc** — tức là chỉ liên quan tới chế
độ Soạn. Luật rộng hơn lý do nên nó **cắt mất tính năng chủ dự án tâm huyết
nhất, ở đúng chỗ tính năng đó chẳng gây hại gì**: lúc đang phát nhạc.

Trước khi viết một luật chặn, hỏi hai câu:
*Lý do này thật sự áp cho những trường hợp nào?* và *Luật tôi sắp viết đang chặn
những trường hợp nào?* Hai tập đó lệch nhau bao nhiêu thì đó là thiệt hại.

## Tính năng không ai thấy thì BẰNG KHÔNG CÓ

Chủ dự án báo "không phát từ chỗ con trỏ được". Kiểm mã nguồn: `TGTransport.play()`
gọi `gotoCaretPosition()` ngay dòng đầu — **nó vốn đã chạy đúng từ lâu**. Nhưng
không chỗ nào trên màn hình nói ra, và ở chế độ Phát lại không đặt được con trỏ.

Nên khi người dùng báo thiếu một tính năng, **đừng vội dựng nó**. Kiểm xem nó đã
có chưa. Nếu có rồi thì việc cần làm là **cho người ta thấy**, rẻ hơn nhiều.

## Nhạc lý là gốc. Sai nhạc lý thì app vô dụng.

Chủ dự án nói rõ (16/11): *"cứ dựa trên nguyên tắc nhạc lý là gốc, nếu làm ra app
soạn nhạc mà sai cơ bản về nhạc thì cũng vô dụng. Sau này không chỉ là guitar
không mà nó là app soạn nhạc cho nhiều nhạc cụ."*

**Hệ quả bắt buộc:** khi một quyết định kỹ thuật và một quy tắc nhạc lý mâu
thuẫn, **nhạc lý thắng**. Tiện cho người lập trình không phải lý do.

Đã có tiền lệ đúng: Agent từ chối "sửa" chỗ `getNoteForTie()` trả null khi có
dấu lặng chen vào, vì dấu nối theo định nghĩa nối với nốt **phát ra ngay trước**
— sửa theo yêu cầu sẽ sinh dấu nối vắt qua dấu lặng, sai nhạc lý. Agent đúng,
sổ nhiệm vụ của Claude sai. **Hãy phản biện kiểu đó.**

### Ba thứ phải đúng, rẻ bây giờ và đắt về sau

1. **Cách viết nốt (thăng/giáng) theo hoá biểu**, không tuỳ tiện. `TGNote.altEnharmonic`
   đã có sẵn, chưa ai dùng.
2. **Nhạc cụ dịch giọng hiển thị NỐT GHI, không phải nốt kêu.** `TGTrack.offset`
   đã có sẵn.
3. **Bộ gõ có khuông riêng**, không ép vào khuông 5 dòng. `TGTrack.isPercussion()`
   đã có và `TGMeasureImpl` đã rẽ nhánh.

## Ý tưởng đang thăm dò: phải QUYẾT, không được âm thầm thi công

Đã xảy ra thật (16/11): chủ dự án nêu ý tưởng "soạn bằng hai tay như chơi game"
và "đặt lệch nốt cho ngón tay khỏi che" — **để tham khảo ý Claude**. Claude lập
tức mở Agent đi thi công. Chủ dự án chặn lại: *"tôi đưa ra ý kiến thảo luận là
bạn thực thi luôn sao? quá nguy hiểm."*

Chủ dự án nói rõ ngay sau đó: **Claude vẫn là người điều khiển và quyết định.**
Những gì ông ấy gọi là "thảo luận" hay ý tưởng mập mờ là **đang hỏi ý Claude**.

**Nên lỗi KHÔNG phải "không xin phép".** Lỗi là Claude **không đưa ra quyết định
nào cả** — chỉ hành động như thể việc đã được chốt sẵn, bỏ qua đúng phần việc
của mình.

**Quy định:**

- **Claude quyết.** Ý tưởng thăm dò đến thì phải cân nhắc rồi **nói rõ: làm hay
  chưa làm, và VÌ SAO** — trước khi mở Agent. Im lặng thi công là bỏ mất bước đó.
- **"Chưa làm bây giờ" là một quyết định hợp lệ** và thường là quyết định đúng
  với ý tưởng còn mới. Nói ra lý do và xếp vào sổ nhiệm vụ.
- **Không gộp thêm việc chưa cân nhắc** vào một lượt giao Agent. Một việc đã
  quyết không kéo theo những thứ đang bàn dở bên cạnh.
- Chỉ **hỏi lại** khi hai hướng cho ra kết quả khác hẳn nhau và Claude không có
  cơ sở để chọn. Hỏi mọi thứ cũng sai như không hỏi gì.
- Lý do chuyện này quan trọng ở đây: **chủ dự án không xem commit.** Lời Claude
  nói ra trước khi làm chính là điểm duy nhất để ông ấy chặn một hướng sai.

## Danh sách thứ hai là nguồn lỗi câm. Hãy SUY RA từ thuộc tính đã có.

Dự án có 207 lệnh. Khi cần biết "lệnh nào thuộc loại X" (bị chặn ở chế độ chỉ
đọc, bị khoá khi đang phát, cần chạy trên luồng giao diện...), **đừng viết một
danh sách liệt kê**. Hãy suy ra từ một thuộc tính đã có sẵn trong
`TGActionConfigMap`.

Ví dụ thật (T24, cổng chặn sửa theo chế độ): danh sách lệnh bị chặn không liệt
kê lệnh nào cả, nó sinh ra từ câu hỏi **"lệnh này có bộ hoàn tác không"**. Lệnh
nào sửa được bản nhạc thì phải hoàn tác được — hai danh sách đó vốn là một.

Vì sao bắt buộc: hai danh sách song song **chắc chắn** lệch nhau sau vài tháng,
và lệch ở đây nghĩa là có lệnh sửa được bản nhạc trong chế độ chỉ đọc mà không
ai biết. Đúng loại lỗi câm dự án đã dính nhiều lần.

**Khi suy ra như vậy, phải kiểm cả chuỗi uỷ quyền.** Rất nhiều lệnh trong dự án
không tự sửa mô hình mà gọi tiếp lệnh khác (`TGSetQuarterDurationAction` →
`TGSetDurationAction`, `TGCleanMeasureListAction` → `TGCleanMeasureAction`,
`TGSetTrackNameAction` → `TGSetTrackInfoAction`). Lệnh ngoài thường KHÔNG mang
cờ; lệnh trong mới mang. Nên đừng kết luận "lệnh này lọt cổng" khi mới xem lớp
ngoài — phải lần xuống tới lệnh thật sự chạm vào mô hình.

## Chế độ hiển thị đụng chế độ thao tác: TẮT cái hiển thị, đừng chặn thao tác

Phối cảnh làm toạ độ chạm lệch, nên từng có `TGDepthGuard` chặn thao tác sửa và
báo bằng toast — chủ dự án tưởng mất hẳn chức năng. Cách đúng là đảo chiều: phối
cảnh **chỉ được vẽ ở chế độ Xem**, sang Soạn thì bản nhạc tự phẳng lại nên không
còn gì phải chặn.

Chặn thì phải giải thích cho người dùng, mà giải thích kiểu gì cũng có người
không đọc. Tắt thì không có gì để giải thích.

## Dừng đột ngột là chuyện BÌNH THƯỜNG. Phải làm việc sao cho mất ít nhất.

Hết lượt dùng Claude, tắt máy, hết phiên — đã xảy ra và sẽ còn xảy ra. Agent
khởi động **nguội**, không nhớ gì về Agent trước. Nên mọi thứ quan trọng phải
nằm **trên đĩa**, không nằm trong ngữ cảnh của ai.

### Bốn việc bắt buộc

**1. Đọc `docs/ORIENT.md` trước khi grep.** Nó là bản đồ địa hình: mốc ở đâu,
bẫy gì. Dự án 1.250 file / 150.000 dòng — dò lại mỗi lần là đốt token vô ích.
Nếu vừa tốn 5 lượt grep để tìm một thứ, **thứ đó thiếu trong ORIENT.md: thêm
vào** trước khi đóng việc. File đó sống được là nhờ ai dùng cũng bồi vào.

**2. Commit từng bước vừa xong, đừng dồn tới cuối.** Nhiệm vụ T24 giữ 13 file
chưa commit suốt cả lượt làm rồi hết lượt dùng giữa đường — việc còn sống là
nhờ may. **Việc trong cây làm việc là mong manh, việc trong git là bền.** Một
commit dở còn hơn hẳn việc chưa commit.

**3. Giữ file điểm dừng `docs/worklog/T<số>.md`.** Cập nhật **TRƯỚC** khi bắt
đầu mỗi bước có rủi ro, không phải sau khi xong — để nếu chết giữa bước thì file
đã ghi sẵn việc tiếp theo là gì. Nội dung: đã xong và đã commit (kèm mã commit) ·
đang làm · **bước tiếp theo** (cụ thể đủ để người khác bắt tay vào) · quyết định
đã chốt kèm lý do (để không ai bàn lại) · đã kiểm chứng gì trên máy · chưa thử gì.
Dưới 50 dòng. Nhiệm vụ xong thì xoá file.

**4. Nợ phải nổi lên ĐẦU `docs/TASKS.md`, không được chôn trong thân tệp.**
Mục `## NỢ ĐANG CHỜ` ở ngay đầu sổ nhiệm vụ là **thứ duy nhất** một phiên mới
đọc để biết còn gì chưa làm. Một nhiệm vụ **chưa được coi là đóng** cho tới khi
mọi dòng "còn nợ / chưa sửa / chưa kiểm" của nó đã có mặt trong danh sách đó.
Chữa xong một món thì **xoá khỏi danh sách** trong cùng commit.

Vì sao có luật này (đo ngày 28/11/2026): `TASKS.md` lúc đó có **53 chỗ** ghi
"còn nợ / chưa sửa / chưa làm" nằm rải khắp 3.409 dòng, trong khi bảng tóm tắt
ở đầu tệp vẫn chỉ nhắc T1–T8, T19, T24 — **đứng yên từ 16/11 trong lúc việc đã
chạy tới T59**. Phiên mới mở ra đọc được bức tranh của hai tuần trước.

Thiệt hại có thật, không phải giả định: **T21** (bỏ làm mờ nền hộp thoại) do
chính chủ dự án nêu ngày 15/11, Claude ghi nhận rồi gộp vào một đợt không bao
giờ chạy — nằm im hai tuần tới khi **chủ dự án phải tự nêu lại**. Hệ quả thứ
hai, đắt hơn: nợ "làm hộp thoại cho đồng nhất" chìm xuống đáy tệp, nên mỗi phiên
sau lại dựng một kiểu kính riêng — tới 28/11 là **5 kiểu nền hộp thoại khác
nhau**. Chủ dự án nhìn ra và nói "nhìn rất rối". **Sổ nhiệm vụ rò thì thiết kế
trôi.**

### Chọn Agent cho đúng việc — token đốt nhanh nhất ở đây

Đo ngày 29/11/2026: `CLAUDE.md` ~10.100 token · `ORIENT.md` ~19.000 ·
`TASKS.md` ~60.600. Một brief viết *"đọc CLAUDE.md rồi ORIENT.md"* là bắt Agent
tiêu **~29.000 token trước khi làm gì**. Ba lượt Agent trong một phiên là
**~87.000 token chỉ để đọc lại cùng mấy tệp**.

**1. Chọn model theo loại việc** (tham số `model` của công cụ Agent):

| Loại việc | Model | Ví dụ thật |
|---|---|---|
| Cơ học, tiêu chí rõ: gom/đếm/đổi tên/dịch chuỗi/viết danh sách | `sonnet` | T61 gom nợ |
| Chỉ đi tìm, không sửa gì | kiểu `Explore` | "lệnh nào mang cờ X" |
| Cần phán đoán, đọc ảnh, nghiệm thu, quyết định thiết kế | mặc định (mạnh nhất) | T47, T60 |

**Nhưng lệch hướng nào đắt hơn thì phải biết:** cho việc cần phán đoán chạy
model rẻ thì nhận về **báo cáo sai mà nghe như đúng** — ở dự án này **không ai
duyệt commit**, nên cái đó đắt hơn token nhiều. **Phân vân thì chọn model
mạnh.** Tiết kiệm token không bao giờ được đổi bằng một báo cáo không đáng tin.

**2. Brief phải trỏ ĐÚNG MỤC, đừng bảo "đọc ORIENT.md".** `ORIENT.md` là bản
đồ để **tra**, không phải sách để đọc tuần tự. Viết *"đọc BẪY 31, 41 và mục 7a"*
thay vì *"đọc ORIENT.md"*. Người giao việc đã biết cần mục nào — bắt Agent tự dò
lại là trả tiền hai lần cho cùng một hiểu biết.

**3. Đừng giao Agent việc mà một lệnh `grep` trả lời được.** Mở một Agent tốn
tối thiểu vài chục nghìn token. Câu hỏi "có bao nhiêu chỗ dùng X" thì tự grep.

**4. Một Agent làm nhiều việc cùng vùng mã, hơn là nhiều Agent mỗi cái một
việc.** Mỗi Agent trả lại từ đầu tiền đọc tài liệu và dò mã. Hai Agent chỉ đáng
khi chúng **không giao nhau về tệp** và **chỉ một bên cần máy thật**.

**5. Hạn mức là của cả tài khoản.** Chạy hai Agent song song đốt gấp đôi tốc độ.
Đã chạm trần 5 giờ ngày 28/11 lúc đang chạy hai Agent, cả hai chết giữa chừng.
Khi gần trần: chạy lần lượt, việc rẻ và bảo vệ được nhiều nhất đi trước.

**6. Bảo Agent commit từng phần.** Nó cũng có thể chết vì hết hạn mức giữa
chừng; phần đã commit thì còn.

### Khi hai Agent cùng chạy

- `git add` **phải nêu rõ đường dẫn**. Không `git add -A`, không `git add .`,
  không `git commit -a` — nó quét cả file dở của Agent khác vào commit của mình.
- Mỗi file chỉ **một** Agent được ghi. `docs/TASKS.md` thuộc Agent đang làm
  nhiệm vụ đó; `docs/worklog/T<số>.md` cũng vậy.
- Một máy thật = một Agent. Luật này đã có ở trên, và nó đã bị vi phạm một lần.

### Đừng chép lại câu lệnh bằng tay

Dựng, cài, chụp ảnh, giả lập cử chỉ, đo khung hình → skill
`.claude/skills/chickenguitar-build/`. Mọi bẫy môi trường (`JAVA_HOME`, `-s`
serial, `MSYS_NO_PATHCONV`, chuỗi cử chỉ một lệnh, `am start` vượt màn đăng
nhập) gói sẵn ở đó. Chép tay là tự mời lại đúng những bẫy đã trả giá.

## Sổ nhiệm vụ và bản thiết kế CÓ THỂ ĐÃ CŨ. Mã nguồn mới là sự thật.

Chuyện đã xảy ra ở T19: brief giao việc ghi "hai vòng chưa xoay được" trong khi
tính năng xoay **đã làm xong và đã nằm trong `main`** từ hôm trước (`b5716a3`,
`14d88a4`). Bảng thiết kế trên canvas cũng ghi câu cũ đó. Agent suýt dựng lại
một thứ đang chạy tốt.

**Trước khi viết dòng code đầu tiên cho một nhiệm vụ, hãy kiểm trạng thái thật**:
`git log` phần liên quan, và nếu được thì chạy thử trên máy. Mất 15 phút, cứu
cả một ngày làm lại.

Điều này áp cho **cả người giao việc**. `TASKS.md` và canvas được viết tại một
thời điểm rồi đứng yên trong khi mã nguồn chạy tiếp. Người viết brief phải đối
chiếu mã nguồn, không được chép lại sổ. Và Agent **phải phản bác** khi thấy
brief sai — báo cáo "brief nói sai, thực tế là X" là báo cáo tốt, không phải
cãi lệnh.

## Thử bằng adb: ngắm trước khi bắn

Toạ độ thả/chạm phải nằm **trong một ô nhịp có thật**. Thả ra ngoài phần bản
nhạc đã có thì `hitPoint.isValid()` trả false — **đúng như thiết kế** — nhưng
nhìn từ ngoài y hệt "kéo thả bị hỏng". Đã mất thời gian vì chuyện này.

Luôn `screencap` và **xem ảnh** để lấy toạ độ, rồi mới gửi cử chỉ.

## Lời nhắn trong commit KHÔNG phải bằng chứng là cơ chế có thật

T31b viết trong commit: "mọi kích thước đi qua `dp()` và `dp()` nhân thêm hệ số
thu nhỏ". Câu đó mô tả **ý định**, không mô tả code. Thật ra `dp()` chỉ nhân
`density`; `metricScale` được tính trong `onMeasure` rồi **không ai đọc**. Cả cơ
chế "bảng tự thu nhỏ cho vừa màn hẹp" là code chết. Build xanh, logcat sạch,
chỉ ảnh chụp ở 360dp mới lòi ra.

Cách bắt, rẻ và chắc: **một biến tính ra thì phải grep xem ai đọc nó.**
`grep -n metricScale` ra đúng ba dòng — khai báo, gán 1, gán giá trị. Không có
dòng nào đọc. Ba mươi giây, không cần dựng, không cần máy.

Luật: khi nghiệm thu một thay đổi nói rằng "X ảnh hưởng tới mọi Y", đừng đọc lời
giải thích — grep tên X và đếm chỗ ĐỌC. Không có chỗ đọc thì X không tồn tại.

## Màn hẹp phải đo bằng máy, không ước lượng

`wm size 1080x2340` + `wm density 480` cho đúng 360dp. Nhưng máy đang nằm ngang
thì đó vẫn là 780dp - phải ép dọc nữa:
`settings put system accelerometer_rotation 0; settings put system user_rotation 0`.
Xong **trả lại hết**: `wm size reset; wm density reset; accelerometer_rotation 1`.

Bị cắt vì tràn trong `FrameLayout` thì cắt **đều hai đầu** (vì `center_horizontal`),
và bo góc biến mất. Thấy bảng chạm sát hai mép màn hình, không còn bo góc, là
tràn chứ không phải "thiết kế sát mép".

## Cử chỉ hai ngón: mọi cú đều kết thúc bằng `onScaleEnd`

`ScaleGestureDetector` bắt đầu ngay khi khoảng cách hai ngón lệch quá `spanSlop`
(≈16dp) — tay người không giữ nổi trong 16dp suốt một cú kéo. Nên **cử chỉ hai
ngón nào cũng gọi `onScaleEnd`**, kể cả một cú kéo song song thuần tuý để cuộn.

Hệ quả đã dính hai lần: (1) `isInProgress()` chặn `onScroll` từ giữa cú kéo →
cuộn hai ngón chết giữa đường; (2) `onScaleEnd` áp mức phóng vô điều kiện →
nạp lại bố cục → **vị trí cuộn mất**, nhìn từ ngoài là "buông tay thì nhảy về
chỗ cũ".

Luật: trong `onScaleEnd` **phải hỏi người dùng có thật sự phóng không** (so với
mức phóng lúc `onScaleBegin`, ngưỡng ~2%), đừng coi "có gọi onScaleEnd" là "đã
phóng". Và đừng dùng `isInProgress()` làm cổng cho đường cuộn.

## Bố cục dựa vào một SỰ TRÙNG HỢP là nợ, không phải là xong

T37 giữ được "thanh công cụ đứng yên khi đổi hàng nút" nhờ hàng chính và hàng
đặt chỗ **tình cờ** cùng có 5 nút — và ghi hẳn điều đó vào tài liệu như một lý
do. Lần sửa kế tiếp (T39) thêm một nút là tính chất đó mất ngay, kéo theo cả cái
bệnh mà T37 đã phải chữa.

Luật: khi một tính chất tốt (không nhảy, không cắt chữ, vừa màn) **phụ thuộc vào
hai con số bằng nhau**, hãy làm cho nó **không còn phụ thuộc** — ở đây là tính bề
rộng theo hàng dài nhất rồi căn giữa, thay vì theo hàng đang hiện. Nếu chưa làm
được thì ít nhất phải viết ra rằng đây là **điều kiện mong manh**, đừng viết như
thể đó là thiết kế.

Dấu hiệu nhận ra: câu giải thích có chữ "đều đúng N nút", "cùng cỡ nên", "vừa
khéo". Đó là chỗ sẽ gãy.

## Trả lời "không làm được" cũng phải nhìn thấy được

Một lệnh từ chối làm mà **không nói gì** thì người dùng chỉ thấy app hỏng. Ở dự
án này engine có sẵn vài chỗ tự lặng lẽ huỷ việc: `changeDuration` trả lại
trường độ cũ khi không vừa ô nhịp (BẪY 23), `copyNotes` bỏ qua nốt rơi ra ngoài
cần đàn. Lệnh gọi chúng phải **đếm số thứ thật sự đổi được** rồi báo ngược về
giao diện — đếm, chứ không tin rằng "gọi xong tức là xong".

Cách báo đã chốt ở dự án: **nút sáng đỏ một nhịp tại chỗ người dùng vừa bấm**.
Không dùng `Toast` (`setOnFinish` chạy ở luồng nền, Toast ở đó làm app chết thật).

## Công cụ thử cũng phải được thử

`misc/testing/gen_multitouch.py` có chú thích ngay đầu file bảo giữ độ trễ sau
`register` ở 250ms, nhưng code để 1500ms — tự dính đúng cái bẫy nó mô tả. Hậu
quả: mọi cú bơm đa chạm đều bật ra lưới công cụ, và người đọc sẽ kết luận sai
rằng tính năng hỏng.

Luật: **chú thích nói một đằng, code làm một nẻo là lỗi**. Khi một file tự ghi
"phải để giá trị X", grep xem giá trị trong code có đúng X không. Và khi một
phép thử cho kết quả lạ, nghi công cụ thử trước khi nghi tính năng.
