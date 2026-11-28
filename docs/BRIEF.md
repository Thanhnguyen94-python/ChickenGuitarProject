# ChickenGuitar — chủ dự án muốn gì

Cập nhật: 28/11/2026. **Đây là bản nháp Claude dựng lại sau 6 tháng làm việc**,
từ những gì đã nằm trên đĩa: `CLAUDE.md`, `docs/ORIENT.md`, `docs/TASKS.md`,
mã nguồn, và mô tả app trên CH Play. Chủ dự án soát rồi sửa thẳng vào file.

Chỗ nào Claude **suy đoán** đều ghi rõ `(SUY ĐOÁN)`. Chỗ nào **không biết** thì
ghi `(CHƯA BIẾT)` chứ không đoán bừa — xem mục cuối.

---

## Ai dùng, lúc nào

App đọc và soạn bản nhạc (tab + khuông nhạc) cho điện thoại và máy tính bảng
Android. Đã bán trên CH Play.

Theo chính lời mô tả app chủ dự án viết, có bốn hạng người:

- người **mới bắt đầu học nhạc**;
- người **chơi lâu năm nhưng hay quên mang tập khi đến lớp**;
- người cần **công cụ ký âm mạnh ngay trên điện thoại**, không muốn mở máy tính;
- người thích soạn nhạc, ký âm trên di động.

Câu chủ dự án đặt làm khẩu hiệu: *"Không cần học nhiều, chỉ học thông minh."*

**Dùng lúc nào (SUY ĐOÁN):** hai hoàn cảnh rất khác nhau, và chúng kéo app về
hai hướng ngược nhau —
*(a)* **đang ngồi tập đàn hoặc đứng ở lớp**, cần mở bài ra xem và nghe lại, hai
tay đang giữ đàn nên chạm rất ít;
*(b)* **đang rảnh, ngồi soạn** một bài mới, chạm nhiều, cần đủ chức năng.
Ba chế độ Xem / Soạn / Phát trong app đúng là để chia hai hoàn cảnh này ra.

## Một ngày thành công

**(SUY ĐOÁN — vẫn chưa có lời chủ dự án. Đã viết lại 28/11 cho khớp với việc số
một đã chốt là "đặt một nốt xuống".)**

Người dùng nghe ra một đoạn nhạc và muốn ghi nó lại. Mở app, bài hôm qua **còn
nguyên chỗ đang soạn**, không phải tìm lại. Vào chế độ Soạn, chạm vào chỗ muốn
đặt — **vòng nửa tròn mở ra ngay ở mép màn hình**, kéo ra chọn nốt, thả. Nốt vào
đúng chỗ, **ngón tay không che mất chỗ vừa đặt**. Cứ thế chạy hết một câu nhạc
mà không phải dừng lại tìm nút nào, không phải gõ con số nào.

Soạn xong một đoạn thì bấm phát để nghe lại — bản nhạc **trôi đều, không giật**.
Chỗ nào sai thì sửa ngay tại chỗ rồi lưu.

Không có màn hình nào bắt đăng nhập. Không có quảng cáo chen vào giữa lúc đang
soạn.

## Việc quan trọng nhất, phải nhanh nhất

**CHỦ DỰ ÁN ĐÃ CHỐT (28/11) — không còn là suy đoán.**

> **Đặt một nốt xuống, ít chạm nhất.** Chậm hoặc xấu ở đây là chỗ chủ dự án thấy
> khó chịu nhất.

Nghĩa là: **vòng chọn nốt nửa hình tròn**, số lần chạm để đặt được một nốt, và
chuyện **ngón tay không che chỗ đang đặt**. Đây là thước đo số một. Khi phải chọn
giữa hai phương án, phương án nào **giảm số lần chạm để đặt một nốt** thì thắng.

Hệ quả khi xếp việc:

- Mọi việc về **vòng chọn nốt, lưới công cụ, kéo thả nốt** lên đầu hàng.
- **Bàn phím số** là đường lùi, không phát triển thêm — hướng đã chốt là *"vòng
  chọn đặt CÁI GÌ, bản nhạc chọn ĐẶT Ở ĐÂU"*.
- Mỗi lần thêm một bước chạm vào đường đặt nốt là đi ngược việc số một, dù bước
  đó "chỉ một chạm nữa".

**Claude đã đoán SAI chỗ này trong bản nháp đầu** — đoán việc số một là "mở bài
ra đọc được ngay", rồi mới tới phát lại mượt, rồi mới tới đặt nốt. Giữ lại ghi
chú này để lần sau không ai suy ngược từ sổ nhiệm vụ ra thứ tự ưu tiên: sổ ghi
nhiều về chuyện gì **không** có nghĩa chuyện đó quan trọng nhất.

Ba việc dưới đây **vẫn quan trọng**, chỉ là không phải số một:

- **Phát lại mượt** — chủ dự án nói rõ *"nhạc mượt thì app phải mượt"*, và coi
  tụt dưới 60 khung hình/giây là **lỗi**, không phải "tạm chấp nhận".
- **Mở bài ra đọc được ngay** — chữ vừa mắt, không phải phóng to chỉnh trước.
- **Soạn lời một chạm** — chủ dự án đem lên đầu mô tả app, ghi *"tiết kiệm 90%
  thời gian"*.

## KHÔNG làm — ranh giới đã chốt, đừng bàn lại

Những dòng dưới đây **đã có quyết định rồi**, nằm rải trong sổ. Gom về đây để
không ai mở lại:

- **Không quay lại phần mềm máy tính.** Nhánh desktop của TuxGuitar đã xoá hẳn.
  "Làm giống mã cũ" không phải lý do hợp lệ — mã gốc là giao diện máy tính 20 năm
  trước.
- **Không dựng giao diện kiểu desktop**: bỏ ô nhập số (dùng thanh trượt), bỏ ô
  vuông đánh dấu (dùng công tắc gạt), không nhồi hết dữ liệu lên một màn hình.
- **Không tự ăn mất nhạc của người dùng để làm cho bằng được.** Ở ô nhịp đã đầy,
  kéo dài một nốt thì app **từ chối và nháy đỏ**, giữ bản nhạc y nguyên. Chủ dự
  án chốt 22/11: đây là **đúng ý muốn**, không phải nợ cần chữa. Không ai được tự
  đổi sang "tự động nuốt phách sau" hay "tự động chèn ô nhịp".
- **Không viết bộ tự sinh hợp âm.** Chỉ làm thư viện thế bấm có sẵn + cho người
  dùng tự thêm.
- **Không viết lại mô hình dữ liệu sang kiểu cao độ** bây giờ, dù biết
  tab-là-gốc gây khó cho khuông nhạc.
- **Không thêm đăng nhập ẩn danh.** Uid ẩn danh vẫn được cấp dùng thử 7 ngày —
  đúng cái đang phải chặn.
- **Không bắt đăng nhập mới được dùng app.** Mở từ màn hình chính là vào thẳng
  bản nhạc.
- **Không hiện nhiều bè cùng lúc.** App vẽ một bè một lúc; đừng làm tính năng
  dựa trên giả định ngược lại.
- **Không đổi những dấu vết "TuxGuitar" còn lại**: kiểu tệp
  `application/x-tuxguitar`, tên định dạng khi mở tệp TuxGuitar thật, tệp kiểm
  thử, và chữ TuxGuitar trong tài liệu (phải ghi công dự án gốc).
- **Không làm nền sáng loang lên để giả hiệu ứng nhoè.** Đã thử, chủ dự án bác:
  người dùng sẽ tưởng app hỏng. Máy cũ không làm nhoè thật được thì **quay lại
  phẳng hoàn toàn**.
- **Không áp hiệu ứng nổi/đổ bóng cho nội dung** (lời bài hát, số ngăn đàn, dòng
  kẻ khuông nhạc, số ô nhịp). Chỉ mặt phẳng nổi thật sự mới có: hộp thoại, bảng
  chọn, vùng nốt đang phát.

## Tiền vào bằng đường nào

Ba đường, **đang chạy thật trên bản đã phát hành**:

| Đường | Chi tiết |
|---|---|
| **Gói thuê bao** | Hai gói tự động gia hạn: **3 tháng** và **6 tháng**. Đi qua RevenueCat, không gọi thẳng Google Play Billing |
| **Quảng cáo** | AdMob. Người chưa mua gói: thấy dải quảng cáo trong hộp thoại, và **quảng cáo chen giữa mỗi lần mở tệp** |
| **Dùng thử rồi mua** | **7 ngày** dùng thử, tính **theo máy** (không theo tài khoản) để chặn lập tài khoản mới xin thêm |

Giới hạn đang đặt lên người chưa mua gói:

- **3 lần lưu mỗi ngày** (xuất tệp cũng đi qua đường lưu này, nên cũng bị tính);
- quảng cáo như bảng trên;
- một tài khoản chỉ gắn được **2 máy**.

**(CHƯA BIẾT)** giá từng gói, doanh thu đang bao nhiêu, bao nhiêu người đã mua.
Những số đó nằm ở bảng điều khiển RevenueCat và Play Console, không nằm trong mã.

**Một chỗ lệch cần chủ dự án quyết** *(Claude phát hiện khi dựng file này, chưa
sửa gì)*: mô tả app trên CH Play ghi **"LƯU TRỮ KHÔNG GIỚI HẠN — không giới hạn
số lượng"**, nhưng mã đang chặn **3 lần lưu mỗi ngày** với người chưa mua gói.
Câu trên store nói về *số bài lưu được*, câu trong mã nói về *số lần bấm lưu mỗi
ngày* — đọc kỹ thì không hẳn mâu thuẫn, nhưng người dùng bị chặn ở lần lưu thứ
tư sẽ không phân biệt hai cách đọc đó.

**Trạng thái (28/11): chủ dự án CHƯA QUYẾT — đang chờ xem số liệu** trên
RevenueCat / Play Console (bao nhiêu người mua, có ai phàn nàn chuyện này chưa).
Ba đường đã nêu ra để chọn: *(a)* sửa lời trên store cho rõ là "không giới hạn
**số bài**"; *(b)* bỏ hẳn giới hạn 3 lần/ngày; *(c)* coi hai câu không mâu thuẫn
và giữ nguyên.

**Tới khi có quyết định: không ai được tự đổi `SaveLimitManager`.** Nó đụng tới
tiền.

## Ràng buộc bất di bất dịch

Những thứ này **không được đổi, không được "tối ưu" đi**:

1. **Nhạc lý là gốc.** Khi một quyết định kỹ thuật mâu thuẫn với một quy tắc nhạc
   lý thì **nhạc lý thắng**. Tiện cho người lập trình không phải lý do. Chủ dự án:
   *"làm ra app soạn nhạc mà sai cơ bản về nhạc thì cũng vô dụng. Sau này không
   chỉ là guitar không mà nó là app soạn nhạc cho nhiều nhạc cụ."*
2. **Mượt là yêu cầu cốt lõi, không phải điểm cộng.** Hễ chỗ nào làm mượt hơn
   được thì phải **chủ động đề xuất**, không chờ được yêu cầu.
3. **Đây là app cảm ứng**, không phải phần mềm máy tính. Vùng chạm không nhỏ hơn
   48dp. Chỉ hiện phần đang cần (cần đàn 20 ngăn thì hiện 4–6 ngăn + thanh trượt).
4. **Không bao giờ để quảng cáo thật chạy trên máy lập trình.** AdMob tính là lưu
   lượng gian lận và **khoá tài khoản**. Luôn cài bản `debug`; bản debug đã tự tắt
   hẳn quảng cáo. Muốn xem thì dùng mã quảng cáo **test**.
5. **Không thử mua gói bằng tài khoản thật** — bị trừ tiền thật.
6. **Tệp `.cg` của chủ dự án trong `/sdcard/Download/` là bất khả xâm phạm.**
   Không mở để ghi, không sửa, không xoá, không dùng làm chỗ thử. Cần bài để thử
   thì chép sang thư mục riêng của app.
7. **Chủ dự án không kiểm commit.** An toàn phải đến từ quy trình: Claude là
   người nghiệm thu cuối cùng, và **không được báo "xong" khi chưa cài lên máy
   thật chạy thử**. "Build thành công" không phải bằng chứng.
8. **Một máy thật = một Agent.** Đã vi phạm hai lần và cả hai lần làm một phép
   thử phải bỏ dở.
9. **Vẫn phải dừng lại hỏi** trước việc khó đảo ngược hoặc đụng tới tiền/tài
   khoản: xoá dữ liệu, `push --force`, gỡ app khỏi máy, mua hàng thật, phát hành
   lên CH Play.
10. **Khoá ký — câu cũ ở đây SAI, đã kiểm lại 29/11.** Không còn ký bằng
    `debug.keystore` nữa: từ 23/11 `apk/build.gradle` đọc khoá từ
    `keystore.properties` (ngoài git). **Nhưng tệp đó hiện KHÔNG tồn tại**, nên
    chạy `bundleRelease` bây giờ ra bản **không được ký**, chỉ cảnh báo trong
    log chứ không báo lỗi. Và thứ duy nhất được sao lưu ở `_secrets/` là
    `debug.keystore` — đã kiểm chứng thư: `CN=Android Debug`, tức **khoá gỡ lỗi
    mặc định, không phải khoá phát hành**. Quét `D:\01_PROJECTS` và thư mục nhà
    không thấy `.jks` hay `keystore.properties` nào.
    **Vẫn là nợ mức Cao, và vẫn đúng câu này: mất khoá ký thật là app không bao
    giờ cập nhật được trên CH Play nữa.** Đang chờ chủ dự án trả lời khoá ký 22
    bản đã phát hành nằm ở đâu.

## Máy và môi trường

- Android, tối thiểu bản 7.0 — nên **máy dưới Android 12 phải chạy được**, đó là
  lý do hiệu ứng nhoè buộc phải có đường lùi về phẳng.
- Máy thật để thử: **Galaxy Tab**, serial `R52Y509V2CY`. Có một máy ảo thứ hai ở
  trạng thái không dùng được — lệnh adb **luôn phải nêu rõ serial**, thiếu là đi
  sai máy.
- Phải chạy được cả **điện thoại hẹp** (đo thật ở 360dp) lẫn máy tính bảng, cả
  **ngang và dọc**, cả **chế độ sáng và tối**.
## Ngôn ngữ — thứ tự ưu tiên đã chốt

**CHỦ DỰ ÁN ĐÃ CHỐT (28/11):**

> **Tiếng Việt > English > tiếng Trung. Các ngôn ngữ khác có thể bỏ qua.**

Nghĩa là ba ngôn ngữ đó phải đúng và đẹp; 21 bản dịch còn lại thừa hưởng từ
TuxGuitar, **không phải chăm**, và không được để chúng cản việc gì.

Trạng thái thật trên đĩa *(Claude đếm lại 28/11; `README.md` và `CLAUDE.md` đang
ghi "8 ngôn ngữ" — **số đó sai**, chưa sửa vì lượt này không đụng mã)*:

| | Có gì | So với thứ tự ưu tiên |
|---|---|---|
| **Trong app** (`res/values-b+*`) | 24 bản dịch, **có** tiếng Việt, **có** tiếng Trung (giản thể + phồn thể) | đủ cả ba |
| **Trang giới thiệu CH Play** (`fastlane/`) | chỉ **6**: Đức, Anh, Tây Ban Nha, Pháp, Ý, Ba Lan | **thiếu tiếng Việt và tiếng Trung** — chỉ có English trong ba cái cần |

Mô tả tiếng Việt hiện nằm riêng ở `store/image/mô tả app.txt`, tức là điền tay
vào Play Console chứ không qua `fastlane/`.

**Việc nảy ra từ đây, Claude xếp vào sổ, chưa làm:** thêm trang giới thiệu
**tiếng Việt** và **tiếng Trung** vào `fastlane/`, và cân nhắc bỏ bớt 5 ngôn ngữ
châu Âu không ai chăm. Việc nhỏ, không đụng mã app, nhưng **đụng tới trang bán
hàng nên phải hỏi trước khi đẩy lên Play**.

## Đã có sẵn

Mã nguồn (kho git riêng, nhánh `main` là bản đã phát hành) · app đã phát hành
`com.jay.chickenguitar` · tài khoản CH Play, AdMob, Firebase, RevenueCat ·
khoá ký và service account trong `_secrets/` (ngoài git) · trang chính sách bảo
mật chạy trên Firebase Hosting · ảnh và mô tả store trong `store/`.

## Hai món nợ pháp lý / rủi ro, chưa trả

- **Thư viện xuất PDF (`itextpdf`) mang giấy phép AGPL.** Dùng trong app **có bán
  gói trả phí** mà không mở mã nguồn là rủi ro pháp lý thật. Cần thay thư viện
  khác hoặc mua giấy phép. **(Claude nhắc lại ở đây vì nó đụng tới tiền và chỉ
  chủ dự án quyết được.)**
- **Khoá ký phát hành không tìm thấy ở đâu trong dự án** — xem ràng buộc số 10.
  Đây là nợ mức Cao nhất hiện nay, vì nó là thứ hỏng thì **không sửa lại được**.

## Giả định Claude đang dùng (chủ dự án sửa nếu sai)

1. ~~Người dùng chính là người Việt~~ — **ĐÃ ĐƯỢC TRẢ LỜI 28/11**, xem mục
   *Ngôn ngữ* ở trên: Tiếng Việt > English > tiếng Trung, còn lại bỏ qua.
2. **(SUY ĐOÁN)** Guitar là nhạc cụ số một **bây giờ**, nhưng mọi quyết định nhạc
   lý phải tính trước cho nhiều nhạc cụ — vì chủ dự án đã nói rõ hướng đó.
3. **(SUY ĐOÁN)** Bản nhạc người dùng soạn **chỉ nằm trên máy họ**, app không
   đồng bộ bài hát lên mây. Tài khoản chỉ để quản lý gói đã mua và số máy.
4. **(SUY ĐOÁN)** Không có hạn chót nào. Việc được xếp theo "chỗ nào đang xấu
   nhất khi cầm máy bấm thì sửa trước", không theo lịch.
5. **(SUY ĐOÁN)** Mục tiêu gần không phải tăng doanh thu mà là **làm app đủ tốt
   để không ai bỏ dùng** — vì suốt 6 tháng sổ nhiệm vụ gần như không có việc nào
   về tiền, toàn là việc về cảm giác dùng.

## Những câu Claude KHÔNG trả lời được từ đĩa

Cần chủ dự án nói, vì không có trong mã lẫn tài liệu:

- Giá hai gói thuê bao, và doanh thu / số người mua hiện tại.
- Có bao nhiêu người đang dùng app, họ phàn nàn gì nhất.
- **Giới hạn 3 lần lưu/ngày** — chủ dự án đang xem số liệu rồi quyết (28/11).
  Xem mục *Tiền vào bằng đường nào*.
- Bản tiếp theo định phát hành khi nào, hay cứ xong việc thì phát hành?
- **"Một ngày thành công"** ở đầu file vẫn là Claude tự kể. Đã viết lại cho khớp
  với việc số một ("đặt một nốt xuống"), nhưng chưa có lời chủ dự án — đây là
  chỗ còn đáng sửa nhất cả file.
