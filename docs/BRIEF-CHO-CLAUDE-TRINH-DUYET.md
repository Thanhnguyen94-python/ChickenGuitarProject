# Đoạn để dán vào phiên Claude có trình duyệt (Play Console)

Soạn 08/12/2026. Dán nguyên khối dưới đây.

---

Tôi cần bạn **đọc giúp Google Play Console của tôi và báo lại**. Bạn có quyền
mở trình duyệt đã đăng nhập của tôi.

## Luật quan trọng nhất

**CHỈ ĐỌC. KHÔNG ĐỔI BẤT CỨ THỨ GÌ.** Không bấm nút gửi, không lưu, không
phát hành, không sửa khai báo, không tạo bản phát hành mới. Nếu bạn nghĩ phải
đổi một thứ gì đó thì **nói cho tôi biết phải đổi gì**, rồi dừng lại. Tôi tự
bấm.

Lý do: app này đang chạy thật trên Play, có người dùng thật và có gói trả phí.
Một cú bấm sai trong Console có thể gỡ app hoặc làm hỏng bản phát hành.

## App của tôi, nói ngắn

- Tên: **ChickenGuitar** — ứng dụng Android soạn và đọc bản nhạc guitar
- Mã gói: `com.jay.chickenguitar`
- Đã phát hành trên Play, **bản cuối đẩy lên 20/08/2026** (hơn 3 tháng rưỡi trước)
- Tài khoản nhà phát triển: **cá nhân**, không phải công ty
- Trong app có: đăng nhập Firebase (email + Google), quảng cáo AdMob, gói đăng
  ký trả phí qua Google Play + RevenueCat, báo lỗi Crashlytics
- `targetSdk 36`, `minSdk 24`

## Việc tôi đang làm, để bạn hiểu bối cảnh

Tôi đang chuẩn bị một **bản cập nhật** để đưa app lên mức hoàn chỉnh. Đang làm dở:

1. Thêm chức năng **xoá tài khoản ngay trong app** (Play bắt buộc với app cho
   tạo tài khoản — hiện app tôi **chưa có**)
2. Đã gỡ quyền `RECORD_AUDIO` xin thừa mà không dùng
3. Đang viết lại cụm trang web: chính sách bảo mật, điều khoản, **trang xoá tài
   khoản riêng**, trang chủ — tại `chickenguitar-app.web.app`
4. Sẽ phải **khai lại Data Safety**, vì khai hiện tại đang lệch với mã nguồn

## Chuyện gấp nhất — hãy làm việc này trước

Tôi thấy Console **cảnh báo sẽ xoá tài khoản vào tháng 2**. Tôi cần biết chính xác
đó là cảnh báo gì.

Hãy mở Console, tìm cảnh báo đó, và **chép lại nguyên văn** cho tôi, kèm:

- **Hạn chót chính xác** là ngày nào
- Google đòi tôi **làm gì** để giữ tài khoản — liệt kê từng bước
- Cảnh báo đó thuộc loại nào trong hai loại sau:
  - **(a) Tài khoản không hoạt động** — thường do chưa xác minh số điện thoại
    và email liên hệ, hoặc lâu không đẩy bản dựng nào lên. Cách gỡ thường là
    xác minh thông tin liên hệ rồi đẩy một bản lên, kể cả kênh thử nghiệm nội bộ.
  - **(b) Xác minh danh tính nhà phát triển** — Google đang bắt mọi tài khoản
    xác minh danh tính, cần giấy tờ, đẩy bản dựng không giải quyết được.
- Nếu không rơi vào hai loại trên thì nói rõ nó là loại gì.

**Đây là câu hỏi quan trọng nhất**, vì câu trả lời quyết định thứ tự làm việc
của tôi: nếu là loại (a) thì tôi phải đẩy gấp một bản lên kênh thử nghiệm
trước, chứ không chờ làm xong mọi thứ.

## Sau đó, đọc giúp tôi mười thứ này

Mỗi thứ chỉ cần một dòng trả lời:

1. **Trang chủ Console** — còn cảnh báo hay thông báo chính sách nào khác không?
   Chép lại hết, kể cả loại chỉ hiện một dòng nhỏ.
2. **Trạng thái xác minh danh tính** nhà phát triển: đã xác minh, đang chờ, hay
   chưa bắt đầu?
3. **Số điện thoại và email liên hệ** trong *Account details*: đã xác minh chưa?
4. **versionCode của bản đang chạy thật** trên kênh Production là bao nhiêu?
   (để bản mới của tôi phải lớn hơn số đó)
5. **Trang thông tin ứng dụng (Store listing)**: đang có những ngôn ngữ nào?
   Có **tiếng Việt** không, hay chỉ tiếng Anh?
6. **Phân loại độ tuổi (Content rating)**: đã làm chưa, kết quả là gì? Có khai
   "hướng tới trẻ em" không?
7. **Khai có quảng cáo**: đã bật "Ứng dụng của tôi có quảng cáo" chưa?
8. **An toàn dữ liệu (Data safety)**: hiện đang khai những loại dữ liệu nào?
   Đặc biệt nói rõ hai thứ: (i) có khai **"Nhật ký sự cố"** không, (ii) câu hỏi
   *"Ứng dụng của bạn có đưa ra cách nào để người dùng yêu cầu xóa dữ liệu
   của họ không?"* đang trả lời **Có hay Không**, và **URL xoá tài khoản**
   đang trỏ vào địa chỉ nào.
9. **Tài khoản thử nghiệm cho người xét duyệt** (App access / Quyền truy cập
   ứng dụng): đã khai chưa? App của tôi cần đăng nhập mới xem được tính năng
   trả tiền, nên thiếu phần này là người xét duyệt không vào được.
10. **Cảnh báo về mức API đích** hoặc yêu cầu **đăng ký ứng dụng (app
    registration)**: có không?
11. **Người dùng và quyền (Users and permissions)**: có **tài khoản dịch vụ**
    (service account, địa chỉ dạng `...@....iam.gserviceaccount.com`) nào đã
    được mời vào không, và nó có quyền gì? Tôi hỏi vì tôi có sẵn một khoá tài
    khoản dịch vụ của Google Cloud, muốn biết nó đã được cấp quyền dùng Play
    Developer API hay chưa. **Chỉ đọc, đừng mời thêm ai và đừng đổi quyền.**

## Cách báo lại

Viết bằng tiếng Việt. Với mỗi mục, nói rõ **bạn nhìn thấy gì**, đừng suy đoán.
Mục nào không tìm thấy thì nói thẳng là **"không tìm thấy"** chứ đừng đoán, và
nói bạn đã tìm ở đâu.

Nếu có mục nào bạn thấy **sai hoặc nguy hiểm** cho app của tôi, nói ngay ở đầu
báo cáo thay vì để lẫn vào danh sách.
