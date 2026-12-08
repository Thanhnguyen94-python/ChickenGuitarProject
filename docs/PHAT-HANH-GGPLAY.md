# Chốt bản phát hành Google Play — rà soát và kế hoạch

Ngày rà soát: **08/12/2026**. Người rà soát: Claude (phiên quản lý).
Chính sách Play tham chiếu **tại thời điểm rà soát** — phải tra lại trang chính
thức trước khi gửi, vì Google đổi liên tục.

---

## 0. Điều phải biết trước khi đọc tiếp

App **đã có trên Google Play**: `com.jay.chickenguitar`. Bản AAB cuối cùng đẩy
lên là `ChickenGuitar-1.0.260820.0949-release.aab` — **20/08/2026**, tức đã hơn
ba tháng rưỡi. Vậy đây **không** phải lần gửi đầu, mà là một **bản cập nhật**.

Hệ quả thực tế: không phải làm lại từ đầu, nhưng **mọi thứ đã khai trong Console
từ tháng 8 giờ có thể đã lệch so với mã nguồn hiện tại** — và lệch khai báo là
lý do Play **gỡ app đang chạy**, nặng hơn là từ chối một bản gửi.

Bằng chứng dùng trong tài liệu này đều là đường dẫn tệp + dòng thật, không có
chỗ nào "có vẻ như".

---

## 1. Kết quả rà soát

🔴 Chặn: **1** · 🟠 Cao: **5** · 🟡 Vừa: **3** · 🔵 Thấp: **4** · ℹ️ Tự kiểm: **6**

**Kết luận: chưa gửi được. Phải xong việc 🔴 và 5 việc 🟠 trước.**

### 🔴 Chặn — sửa trước tiên

**1. Khai "không có cách xoá dữ liệu" trong khi app cho tạo tài khoản.**

- `store/data_safety_export (1).csv` → `PSL_SUPPORT_DATA_DELETION_BY_USER,DATA_DELETION_NO,true`
  (nghĩa là đã trả lời Play: *"Không"*)
- cùng tệp đó → `PSL_SUPPORTED_ACCOUNT_CREATION_METHODS,PSL_ACM_USER_ID_PASSWORD,true`
  và `PSL_ACM_OAUTH,true` (có tạo tài khoản bằng email+mật khẩu và bằng Google)
- `android/build-scripts/chickenguitar-android/apk/build.gradle` → `firebase-auth-ktx`,
  `firebase-firestore-ktx`
- grep `deleteUser` / `delete account` trong `android/ChickenGuitar-android/src`:
  **0 kết quả** — app thật sự không có đường xoá tài khoản nào

Chính sách Play về **Xoá dữ liệu tài khoản**: app cho người dùng tạo tài khoản
thì **buộc** có (a) đường xoá tài khoản **ngay trong app**, và (b) **một URL web**
để người đã xoá app vẫn yêu cầu được. Cả hai đều đang thiếu, và lời khai đang
nói thẳng là thiếu.

→ **Sửa:** T109 (xoá tài khoản trong app) + T111 (trang web xoá tài khoản) + T112
(khai lại).

### 🟠 Cao — rất dễ bị từ chối hoặc bị gỡ

**2. Crashlytics thu nhật ký sự cố mà không khai.**
`apk/build.gradle` có `firebase-crashlytics-ktx` và `apply plugin:
'com.google.firebase.crashlytics'`. Nhưng trong `data_safety_export`, toàn bộ
dòng trả lời `true` chỉ gồm: email, mã người dùng, nhật ký mua hàng, vị trí ước
chừng, mã thiết bị. **Không có** "Nhật ký sự cố" / "Thông tin và hiệu suất ứng
dụng". Lệch khai báo kiểu này là lý do Play gỡ app, không chỉ từ chối bản gửi.
→ **Sửa:** thêm nhóm "Thông tin và hiệu suất ứng dụng → Nhật ký sự cố" (T112).

**3. Quyền micro xin mà không dùng.**
`android/ChickenGuitar-android/AndroidManifest.xml:8` và
`android/build-scripts/chickenguitar-android/apk/src/main/AndroidManifest.xml:8`
đều khai `RECORD_AUDIO`. Tìm `AudioRecord`, `MediaRecorder`, `RECORD_AUDIO`
trong toàn bộ mã `.java`/`.kt`: **không có chỗ nào dùng**. Quyền nhạy cảm xin mà
không có chức năng tương ứng là lý do từ chối quen thuộc.
→ **Sửa:** T110 — xoá khỏi cả hai manifest.

**4. Chính sách riêng tư mô tả một tính năng không tồn tại.**
`android/ChickenGuitar-PrivacyManagerment/privacy.html` có hẳn **mục 7 "Quyền
truy cập Micro (RECORD_AUDIO)"** ở cả bản Việt và Anh. App không dùng micro. Nói
quá về việc thu dữ liệu cũng là sai lệch, không chỉ nói thiếu.
→ **Sửa:** bỏ mục đó khi viết lại trang (T111).

**5. Chính sách thiếu hai bên thứ ba thật, lại kể một bên không có.**
Đếm trong `privacy.html`: `Crashlytics` **0** lần, `RevenueCat` **0** lần —
trong khi cả hai đều là phụ thuộc thật (`apk/build.gradle`:
`firebase-crashlytics-ktx`, `com.revenuecat.purchases:purchases:8.0.0`). Ngược
lại `Google Analytics` xuất hiện **2** lần nhưng **không có** SDK Analytics nào
trong phụ thuộc.
→ **Sửa:** viết lại mục "Dịch vụ bên thứ ba" cho khớp mã (T111).

**6. URL xoá tài khoản trỏ vào trang chính sách.**
`data_safety_export` → `PSL_ACCOUNT_DELETION_URL = https://chickenguitar-app.web.app/privacy.html`.
Play muốn một trang **chuyên để yêu cầu xoá**, nói rõ xoá cái gì, giữ lại cái gì
và trong bao lâu. Trỏ vào trang chính sách là đường dễ bị người xét duyệt bắt.
→ **Sửa:** làm `/xoa-tai-khoan.html` (T111), rồi đổi URL trong Console (T112).

### 🟡 Vừa — làm chậm việc gửi

**7. Trang chủ của miền vẫn là trang mẫu của Firebase.**
`android/ChickenGuitar-PrivacyManagerment/index.html` nguyên văn là
*"Firebase Hosting Setup Complete"*. Đây là miền ghi trong trang Play, người xét
duyệt và người dùng đều bấm vào. → T111.

**8. `fastlane/` trong repo là rác thừa hưởng từ TuxGuitar.**
`fastlane/metadata/android/en-US/full_description.txt` viết *"ChickenGuitar is
written in Java and is available under an open source license"* — sai hẳn với
một app có quảng cáo và gói đăng ký. `short_description.txt` là *"Guitar
Tablature Editor"*. Ảnh chụp 720×1280 là ảnh TuxGuitar cũ. Có 7 thư mục ngôn
ngữ (de, es, fr, it, pl, en-US…) và **không có `vi`**. Bộ chữ + ảnh thật nằm ở
`D:\01_PROJECTS\ChickenGuitar\store\`, ngoài repo. Giữ hai bộ song song là đúng
cái bẫy mà `app-intake` gọi là "nửa đường cũ". → T113.

**9. Ảnh chụp store đã cũ sáu tháng.**
`store/image/Screenshots/` và `Screenshots_Tab/` có ngày 16/06/2026. Từ đó tới
nay app đã đổi: chế độ tối (T104–T108), thanh công cụ, bàn phím soạn nhạc, bỏ ép
hướng màn hình (T78). Ảnh không còn giống app. → T114.

### 🔵 Thấp — chưa đúng chuẩn tốt

**10. Ảnh tablet dưới 1080px.** `store/image/Screenshots_Tab/*.jpg` đều
1011×1619. Máy thật là Galaxy Tab S10 FE 2304×1440 — chụp native tốt hơn hẳn.
Ảnh điện thoại thì đạt: 1080×2220, 6 ảnh. → T114.

**11. Icon thích ứng có thể không được dùng.**
`apk/src/main/AndroidManifest.xml:19` đặt `android:icon="@drawable/ic_launcher"`
(có `tools:replace` nên nó **thắng**), trong khi tệp icon thích ứng nằm ở
`android/ChickenGuitar-android/res/mipmap-anydpi-v26/ic_launcher.xml`. Module
apk lại có `drawable-v26/ic_launcher.xml` riêng. Phải mở manifest đã trộn ra xem
cuối cùng icon nào thắng, và icon đơn sắc (themed icon của Android 13+) có tới
được máy không. → gộp vào T116.

**12. `versionCode` sinh từ thời gian.**
`apk/build.gradle`: `(int)(new Date().getTime() / 10000)`. Luôn tăng nên không
va chạm, nhưng **không dựng lại được** một con số cũ — hai lần dựng cùng mã cho
hai versionCode khác nhau. Chấp nhận được cho giai đoạn này; ghi lại để biết.

**13. `google-services.json` bị git theo dõi.**
`git ls-files` →
`android/build-scripts/chickenguitar-android/apk/google-services.json`. Google
coi tệp này là cấu hình công khai, không phải khoá bí mật, nên **không phải lỗi**
— nhưng chỉ an toàn khi **quy tắc Firestore đã chặn đúng**. Cần tự kiểm.

**Đã đúng rồi, không phải sửa:**
- `targetSdkVersion 36`, `compileSdkVersion 36`, `minSdkVersion 24` — vượt mức Play yêu cầu
- `minifyEnabled true` + `shrinkResources true` + `proguard-rules.pro` ở bản release
- `allowBackup="false"`, `fullBackupContent="false"`
- Không có `android:debuggable="true"` ở bản release; `debuggable true` chỉ ở `buildTypes.debug`
- Ký release đọc từ `keystore.properties` **ngoài git** (`.gitignore:36`); không
  có tệp thì bản release **không ký** kèm cảnh báo, thay vì ký bằng khoá debug
- `git ls-files` không thấy keystore, `.jks`, `.env`, `service-account.json`
- Ba cờ debug (quảng cáo, giới hạn lưu, Premium) đều buộc vào `BuildConfig.DEBUG`
  / `FLAG_DEBUGGABLE` chứ không phải cờ bật tay → **không thể quên tắt**
  (`AdManager.kt:45-48`, `SaveLimitManager.kt:23`, `PremiumStatusRepository.kt:57`)
- Ảnh bìa 1024×500 có sẵn: `store/image/Chickenguitar_1024x500.png`
- Icon 512×512 có sẵn: `store/image/LogoAppChickenguitar.png`
- Mô tả tiếng Việt và tiếng Anh đã viết, chất lượng tốt: `store/Mô tả ggplay/`
- `privacy.html` đã song ngữ Việt–Anh, có mục trẻ em dưới 13 tuổi

### ℹ️ Phải tự kiểm trong Play Console — tôi không đọc được từ mã

1. Trang thông tin đã có **tiếng Việt** chưa, hay chỉ tiếng Anh.
2. **Phân loại độ tuổi** đã xét chưa, và có khai "hướng tới trẻ em" không — nếu
   có thì SDK quảng cáo phải tuân COPPA.
3. Đã khai **"ứng dụng có quảng cáo"** chưa (AdMob đang bật thật:
   `ca-app-pub-2982099340663822~2350683358`).
4. Đã khai **mua trong ứng dụng** chưa (RevenueCat + gói đăng ký).
5. `versionCode` của bản **đang live** là bao nhiêu — để chắc bản mới lớn hơn.
6. Có **tài khoản thử nghiệm** cho người xét duyệt chưa. Đường Premium chặn khi
   chưa đăng nhập (`PremiumFeatureManager.launchPremiumUpgrade` →
   `showSignInPromptDialog()`), nên người xét duyệt không đăng nhập được thì
   không xem được tính năng trả tiền.

---

## 2. Kế hoạch

Mười việc, ba đợt. Đợt A phải xong trước khi nói chuyện gửi bản.
Mọi việc sửa mã đều qua Agent; tôi tự kiểm trên máy thật rồi mới commit và đẩy.

### Đợt A — mở đường (bắt buộc, không gửi được nếu thiếu)

**T109 — Xoá tài khoản ngay trong app**
- Chủ dự án thấy gì khác: trong ngăn trượt, thẻ **Tài khoản**, có thêm mục
  *"Xoá tài khoản"*; bấm vào thì hiện hộp cảnh báo nói rõ xoá cái gì, phải gõ
  xác nhận, xong thì tài khoản Firebase và dữ liệu Firestore của người đó bị xoá
  và app trở về trạng thái chưa đăng nhập.
- Kiểm thế nào: tạo một tài khoản thử **của tôi** trên máy thật, xoá, rồi thử
  đăng nhập lại bằng tài khoản đó → phải báo không tồn tại. Kiểm bằng Firebase
  Console là bản ghi Firestore đã mất.
- KHÔNG thuộc việc này: đổi mật khẩu, đổi email, xoá gói đăng ký.
- Không được chạm: `SaveLimitManager`, 13 tệp `.cg` của chủ dự án.
- Lưu ý nhạc lý/nghiệp vụ: gói đăng ký **không** tự hết khi xoá tài khoản —
  phải nói rõ điều đó trong hộp cảnh báo và trong trang web, kẻo người dùng
  tưởng xoá tài khoản là hết bị trừ tiền.

**T110 — Bỏ quyền `RECORD_AUDIO`**
- Chủ dự án thấy gì khác: trang Play bớt một dòng quyền; không đổi gì khi dùng.
- Kiểm thế nào: `aapt dump permissions` trên AAB mới → không còn `RECORD_AUDIO`;
  mở app chạy hết luồng phát nhạc + metronome trên máy thật, không crash.
- KHÔNG thuộc việc này: thêm bộ lên dây đàn bằng micro (nếu muốn có, đó là một
  tính năng mới của bản update sau, và lúc đó mới xin lại quyền).
- Không được chạm: `INTERNET`, `ACCESS_NETWORK_STATE`.

**T112 — Khai lại Data Safety trong Console** *(việc của chủ dự án, tôi soạn sẵn từng ô)*
- Thêm: **Thông tin và hiệu suất ứng dụng → Nhật ký sự cố** (vì Crashlytics).
- Đổi `PSL_SUPPORT_DATA_DELETION_BY_USER` từ **Không** sang **Có**.
- Đổi URL xoá tài khoản sang trang riêng mới.
- Rà lại "vị trí ước chừng" và "mã thiết bị": hai cái này đúng là do AdMob, giữ.
- Kiểm thế nào: xuất lại CSV từ Console, so với mã nguồn theo đúng bảng ở mục 1.
- Chặn bởi: T109, T111.

### Đợt B — bốn trang web, design lại

**T111 — Dựng lại cụm trang `chickenguitar-app.web.app`**

Bốn trang, một bộ design chung:

| Trang | Việc |
|---|---|
| `index.html` | trang chủ thật — tên app, một câu giới thiệu, ảnh, nút tải trên Play, liên hệ. Thay trang mẫu Firebase. |
| `privacy.html` | viết lại: bỏ mục micro, thêm Crashlytics + RevenueCat, bỏ Google Analytics, đổi ngày cập nhật |
| `xoa-tai-khoan.html` | **mới** — trang riêng để yêu cầu xoá tài khoản |
| `dieu-khoan.html` | **mới** — điều khoản sử dụng (bắt buộc với app có gói đăng ký) |

Cách làm, theo skill `ui-preview`: tôi **không hỏi chủ dự án bằng thuật ngữ thiết
kế**. Tôi dựng **một trang mẫu bấm được** với 2–3 kiểu design, cùng nội dung
thật, có nút chuyển sáng/tối, gửi một đường liên kết để mở trên điện thoại rồi
chọn. Chốt xong mới viết bốn trang thật.

- Chủ dự án thấy gì khác: mở `chickenguitar-app.web.app` trên điện thoại thấy một
  trang tử tế, song ngữ, đọc được bằng một ngón.
- Kiểm thế nào: cả bốn trang mở được trên điện thoại và máy tính, chữ ≥16px,
  tương phản ≥4,5:1, không cuộn ngang; mọi liên kết trong app
  (`strings.xml:695`) bấm ra đúng trang.
- KHÔNG thuộc việc này: form gửi yêu cầu xoá tự động (dùng email là đủ, Play
  không bắt phải tự động).
- Không được chạm: `.firebaserc`, quy tắc Firestore.

**T117 — `app-ads.txt`**
Đặt ở **gốc miền** `https://chickenguitar-app.web.app/app-ads.txt`, khai đúng mã
nhà phát hành AdMob. Không bắt buộc để được phát hành, nhưng thiếu thì mất phần
doanh thu từ người mua quảng cáo có kiểm tra. Làm cùng T111 vì cùng một lần triển khai.

### Đợt C — hình ảnh và bài viết

**T113 — Dọn `fastlane/`**
Xoá cả thư mục khỏi repo (không ai dùng nó để đẩy bài), hoặc nếu muốn giữ đường
tự động hoá về sau thì **xoá sạch nội dung TuxGuitar** rồi dựng lại `vi` + `en-US`
từ `store/Mô tả ggplay/`. Tôi khuyên **xoá** — bộ thật đã nằm ngoài repo, giữ hai
bộ là mời người sau dùng nhầm bộ sai.
- Kiểm thế nào: `git ls-files fastlane | wc -l` = 0; `grep -ri "open source" fastlane` không còn.

**T114 — Chụp lại ảnh store trên máy thật**
- 6–8 ảnh điện thoại (dùng máy thật hoặc giả lập 1080×2220) và 6–8 ảnh tablet
  **2304×1440 native** từ Galaxy Tab S10 FE.
- Mỗi ảnh một tính năng, có cả **chế độ tối** (vừa làm xong, là điểm mạnh mới).
- Kiểm thế nào: mỗi ảnh mở ra xem bằng mắt — không có ảnh nào còn mang giao diện
  cũ, không có tệp `.cg` của chủ dự án hiện trong ảnh, không có email cá nhân
  trong ảnh.
- Không được chạm: 13 tệp `.cg` trong `/sdcard/Download/`. Chỉ dùng
  `/sdcard/ChickenGuitar-Test/hoa nở không màu.cg` (BẪY 60).

**T115 — Soạn chữ cho trang Play, đếm ký tự thật**
- Tên app ≤30 · mô tả ngắn ≤80 · mô tả đầy đủ ≤4.000 · "Có gì mới" ≤500.
- **Đã đếm:** mô tả tiếng Việt **3.155** ký tự, tiếng Anh **3.100** — cả hai
  dưới giới hạn 4.000, còn chỗ cho phần "Có gì mới" nếu muốn gộp.
- Viết "Có gì mới" cho bản này: chế độ tối đã đúng toàn app, trình đơn đổi màu
  theo chế độ, xoá tài khoản trong app.
- Kiểm thế nào: `wc -m` từng tệp, so với giới hạn; dán thử vào Console xem có bị cắt.

**T118 — Bài viết giới thiệu — HOÃN**
Hỏi chủ dự án 08/12/2026: *"chưa cần bài viết lúc này"*. Không mở nhiệm vụ.
Khi nào cần thì phải hỏi chỗ đăng trước (Facebook / mô tả YouTube / blog trên
miền web), vì ba chỗ đó khác nhau cả giọng lẫn độ dài.

### Đợt C2 — ba lỗi giao diện chủ dự án quyết kéo vào bản này

Quyết định của chủ dự án **08/12/2026**: cả ba việc dưới đây, trước định đẩy
sang bản update sau, **được kéo vào bản phát hành này** — vì người dùng thấy
ngay và dễ thành đánh giá một sao.

**T119 — Ngăn trượt không chui dưới thanh trạng thái** *(nặng nhất trong ba)*
- Chủ dự án thấy gì khác: mở ngăn trượt, đồng hồ và icon thông báo của máy
  **không** còn đè lên chữ "Tập tin / Tài khoản".
- Kiểm thế nào: chụp ảnh máy thật ở **cả hai** chế độ sáng/tối, **cả hai** hướng
  dọc/ngang, và **mở bằng mắt xem** — không chỉ đo số. Lỗi này từng thoát khỏi
  phép đo tự động của tôi một lần rồi.
- KHÔNG thuộc việc này: thanh điều hướng dưới, tai thỏ, màu thanh trạng thái.
- Rủi ro phải nói trước: đây là việc `WindowInsets`, dễ lan ra chỗ khác. Nếu
  Agent thấy phải sửa ngoài `view_main_drawer.xml` và lớp giữ ngăn trượt thì
  **dừng và báo**, đừng tự mở rộng.

**T120 — Màu tab ngăn trượt ở chế độ tối**
- Chủ dự án thấy gì khác: chữ trên tab "Tập tin / Tài khoản" ở chế độ tối đọc
  rõ, không còn mờ nhoè trên nền vàng.
- Kiểm thế nào: đo trên máy thật **cả hai** chế độ; đạt ≥4,5:1 ở cả hai. Chế độ
  sáng hiện 5,06:1 — **không được tụt xuống**. (BẪY 70: sửa một chế độ không
  phải là xong.)
- KHÔNG thuộc việc này: 5 chỗ màu ghi cứng còn lại trong cùng tệp (`#444444`,
  `#CCCCCC`) — chưa đo, để bản sau.

**T121 — Trang Cài đặt có cửa vào**
- Chủ dự án thấy gì khác: có một mục dẫn tới trang Cài đặt, tìm thấy được mà
  không cần ai chỉ.
- Kiểm thế nào: trên máy thật, từ lúc mở app tới lúc vào được trang Cài đặt —
  đi được bằng mắt, không dùng `adb`. Và trang đó mở ra **không crash**, mọi mục
  trong đó bấm được.
- KHÔNG thuộc việc này: sửa nội dung hay chức năng bên trong trang Cài đặt.
- Phải hỏi trước khi làm: đặt cửa vào ở **đâu** — trình đơn ba chấm, hay trong
  ngăn trượt. Tôi sẽ dựng mẫu cho chủ dự án xem rồi chọn, không tự đoán.

### Đợt D — gửi

**T116 — Dựng `bundleRelease` và thử như người dùng thật**
- [ ] `./gradlew :apk:bundleRelease` chạy sạch (bắt lỗi do R8/proguard — bản
      debug không minify nên lỗi loại này chỉ hiện ở đây)
- [ ] Bản AAB mang **chứng thư release thật** (`CN=Jay`, vân tay `CB:5B:98:95...`),
      không phải khoá debug
- [ ] Cài bản release lên **máy chưa từng có app** → không crash lần mở đầu
- [ ] **Cập nhật từ bản đang live trên Play** → dữ liệu và cài đặt còn nguyên
- [ ] Bật chế độ máy bay → không treo, không mất bài đang soạn
- [ ] Từ chối hết quyền → phần còn lại vẫn dùng được
- [ ] Quảng cáo hiện mã **thật** và tôi **không bấm vào**
- [ ] Giới hạn 3 lần lưu/ngày **có hiệu lực** ở bản release (bản debug bỏ giới hạn)
- [ ] Premium **không** tự mở ở bản release
- [ ] Icon thích ứng + icon đơn sắc hiện đúng trên màn hình chính Android 13+
- [ ] `git status` sạch, không có khoá nào bị theo dõi

Lưu ý: **không cài bản release lên máy của chủ dự án** nếu nó sẽ ghi đè bản debug
đang dùng — phải hỏi trước, vì bản release có giới hạn lưu và không có Premium.

---

## 3. Việc còn lại — đẩy sang bản update sau

Theo đúng quyết định của chủ dự án ngày 08/12/2026: những việc dưới đây
**không** chặn bản phát hành này.

- Làm lại luồng soạn nhạc (ưu tiên số 1 của chủ dự án, xong bước 1/4)
- Ý tưởng công cụ bám trên sheet — còn đang gác lại, bàn cùng lúc với luồng soạn nhạc
- `view_main_drawer.xml` còn 5 chỗ màu ghi cứng chưa đo; `view_compose_window_content.xml` còn `#33888888`
- Hộp thoại gói Premium — chưa đo được tương phản, cần đăng nhập (gộp T30)
- `.gp5` âm thầm mất 4 dòng lời (T12)
- Cuộn 19–20 ms/khung; `TGTransportCache` có tranh chấp
- 23 thư mục ngôn ngữ thừa của TuxGuitar, đóng băng ở 369 chuỗi
- T82 hộp thoại gọn, T83 biểu đồ bend

**Ba việc tôi đã nêu để cân nhắc — chủ dự án quyết KÉO VÀO bản này** (08/12/2026):
ngăn trượt chui dưới thanh trạng thái, màu tab ngăn trượt ở chế độ tối, và cửa
vào trang Cài đặt. Đã thành T119, T120, T121 ở Đợt C2 bên trên, nên ba dòng
tương ứng đã bỏ khỏi danh sách hoãn ở đầu mục này.

---

## 4. Nghiệm thu trên máy thật — T110, T120 (08/12/2026)

Bản dựng `ChickenGuitar-1.0.261208.0755-debug.apk`, Galaxy Tab S10 FE, Android 16,
ngang 2304×1440, mật độ 280.

### T110 — bỏ quyền `RECORD_AUDIO`

Không tin diff, kiểm trên **gói đã cài**:
`adb shell dumpsys package com.jay.chickenguitar` → danh sách quyền còn lại:
`INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `AD_ID`,
`ACCESS_ADSERVICES_*`, `BILLING`, `READ_GSERVICES`, `FOREGROUND_SERVICE`,
`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
**`RECORD_AUDIO` đã biến mất.** ✓

Ghi chú nảy ra từ đây: manifest sau khi trộn mang thêm `AD_ID` và ba quyền
`ACCESS_ADSERVICES_*` do SDK quảng cáo tự thêm. Lời khai Data Safety **đã** có
"mã nhận dạng thiết bị" nên phần này khớp — nhưng phải nhớ khi rà lại T112.

### T120 — màu chữ tab ngăn trượt

| Tình huống | Nền đo được | Chữ đo được | Trước | Sau |
|---|---|---|---|---|
| Chế độ sáng, mở app sạch | `#9E6020` | `#FFFFFF` | 5,06:1 | **5,06:1** ✓ không tụt |
| Chế độ tối, mở app sạch | `#F4B63F` | `#221A13` | **1,81:1** ✗ | **9,48:1** ✓ |
| Đang chạy, đổi sáng→tối, mở lại ngăn trượt | `#F4B63F` | `#221A13` | 1,81:1 | **9,48:1** ✓ |
| Đang chạy, đổi tối→sáng, mở lại ngăn trượt | `#9E6020` | `#FFFFFF` | 5,06:1 | **5,06:1** ✓ |

Tính trước khi sửa là 9,43:1, đo được 9,48:1 — lệch do nền thật sau khi hợp ảnh
là `#F4B63F` chứ không đúng `#FFB300` như trong `values-night/colors.xml`.

**Không dính bẫy T108.** Ngăn trượt **tự đóng** khi đổi chế độ, và khi mở lại thì
được thổi phồng lại nên màu đã đúng ngay, không cần khởi động lại app. Khác với
trình đơn tràn (T108) vốn chỉ thổi phồng một lần.

**Không có mã nào đè lên XML.** Agent nêu đúng một nghi ngờ: có thể có
`setTabTextColors` ở đâu đó (đúng hình dáng BẪY 69). Tôi tự grep:
`TGMainDrawer.java:428` chỉ `findViewById` rồi `addTab`, **không** đặt màu.

### Hai lần phép đo tự động suýt lừa tôi

1. Lần đo đầu ra **4,90:1 / 8,75:1** — nghe hợp lý, nhưng sai: tôi lấy nhầm vùng
   dưới tab (panel nội dung), không phải chữ tab. Nhận ra vì nền ra `#FEFBF6`
   chứ không phải nền vàng.
2. Đo lúc đổi chế độ giữa chừng ra **1,00:1** — nghe như lỗi nặng. Mở ảnh ra
   nhìn: **ngăn trượt đã tự đóng**, tôi đang đo thanh công cụ trống. Mở lại ngăn
   trượt thì ra 9,48:1.

Cả hai lần đều chỉ phát hiện được bằng cách **cắt ảnh ra nhìn**, không phải bằng
cách tin con số. Đây là lần thứ ba quy tắc này cứu một kết luận sai.

### T119 — đã nhìn thấy tận mắt, chưa sửa

Ảnh chụp ở **cả hai** chế độ cho thấy đồng hồ `07:56`, ngày `T.3, 8 Th12` và
icon thông báo Facebook của hệ thống **đè thẳng lên** chữ "Tập tin" và
"Tài khoản". Chữ tab nằm ở `y ≈ 26…58`, tức là hoàn toàn trong vùng thanh trạng
thái. Đây chính là lý do phép đo tự động khó: vùng chữ tab lẫn cả chữ trắng của
hệ thống, phải khoanh tay vào đoạn `x 345…420` của chữ "khoản" mới đo sạch được.

Ảnh bằng chứng: `D:\01_PROJECTS\ChickenGuitar\_verify-T120\`.

### Thiết bị đã trả về nguyên trạng
Chế độ đêm → `auto`; 13 tệp `.cg` trong `/sdcard/Download/` còn đủ; đã xoá tệp
tạm `u_t120.xml`, không còn tệp `u*.xml` nào trên máy.

## 5. Nghiệm thu T119 trên máy thật (08/12/2026)

Bản dựng `ChickenGuitar-1.0.261208.0823-debug.apk`. Commit `59dc322`.

**Đã hết đè, ở cả hai chế độ.** Thanh tab "Tập tin / Tài khoản" giờ bắt đầu
**dưới** thanh trạng thái; đồng hồ `08:24`, ngày `T.3, 8 Th12` và các icon thông
báo nằm trong dải riêng của chúng, không chạm vào chữ tab nữa. Xem ảnh
`D:\01_PROJECTS\ChickenGuitar\_verify-T119\sang_c.png` và `toi_c.png`.

Kiểm thêm: ngăn trượt không bị bóp méo, bốn mục "Mới / Mở / Lưu / Lưu dạng"
hiện đủ, panel dưới đáy không chui xuống dưới thanh điều hướng.

### Agent bắt được một lỗi trong brief của tôi

Tôi viết trong brief rằng tấm ngăn trượt "được thổi phồng muộn, lúc chạy, ở
`TGSingleFragmentLayout.onOpenFragment`", và dựng cả một mục "Vấn đề thứ tự"
quanh giả định đó. **Sai.** Tấm ngăn trượt là `R.id.left_drawer`, một
`FrameLayout` **khai sẵn trong `activity_tg.xml`**, đã tồn tại ngay sau
`setContentView`. Cái được thổi phồng muộn chỉ là **nội dung bên trong** nó.

Hệ quả: không cần `requestApplyInsets`, không cần sửa
`TGSingleFragmentLayout.java`. Bản sửa gọn còn **một tệp, 26 dòng thêm, 0 dòng
xoá** — nên hai đoạn đệm `appBarLayout` và `contentFrame` đang chạy đúng thì
không thể bị đụng tới, chứng minh được bằng chính con số 0 dòng xoá.

Đây là lần thứ năm Agent bắt lỗi trong brief của tôi. Giữ nguyên thói quen:
brief phải nói rõ "chỗ nào trong brief của tôi sai" là một mục bắt buộc trong
báo cáo.
