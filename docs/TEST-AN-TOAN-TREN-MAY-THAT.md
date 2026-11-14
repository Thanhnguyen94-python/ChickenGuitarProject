# Quy trình test trên máy thật mà không bị Google tuýt còi

Áp dụng mỗi lần cắm điện thoại vào máy tính để thử bản build.

## Nguyên tắc 1 câu

**Luôn cài bản `debug`, không bao giờ cài bản `release` lên máy mình.**

Bản debug giờ **tự động** dùng quảng cáo test của Google. Không cần sửa code gì nữa.

## Lệnh build để test

```bash
cd tuxguitar/android/build-scripts/chickenguitar-android
./gradlew :apk:installDebug        # build + cài thẳng vào máy đang cắm USB
```

Bản để phát hành (chỉ dùng khi upload lên Play, **không cài lên máy mình**):

```bash
./gradlew :apk:bundleRelease
```

## Cách tự kiểm tra mình đang chạy quảng cáo nào

Sau khi mở app, xem logcat, lọc chữ `AdManager`:

- `AdMob: dang dung TEST ads` → **an toàn**, bấm thoải mái.
- `AdMob: dang dung QUANG CAO THAT` → **thoát app ngay, gỡ ra**. Bản này không
  được chạy trên máy mình.

Quảng cáo test luôn có chữ **"Test Ad"** in ở giữa banner. Không thấy chữ đó
tức là đang chạy quảng cáo thật.

## Ba điều KHÔNG được làm

1. **Không bấm vào quảng cáo thật.** AdMob tính là "invalid traffic". Hậu quả
   nặng nhất là bị giới hạn phân phối quảng cáo hoặc khoá tài khoản AdMob.
   (Chuyện này ảnh hưởng tài khoản AdMob, **không** làm app bị gỡ khỏi CHplay.)
2. **Không thử mua gói Premium bằng tài khoản thật.** Sẽ bị trừ tiền thật.
   Muốn thử thanh toán thì phải:
   - Play Console → Setup → License testing → thêm Gmail của mình vào danh sách
   - cài app **từ kênh internal testing của Play**, không phải từ máy tính
     (Play Billing không hoạt động với bản tự ký ở máy)
3. **Không nhiều lần tạo/xoá tài khoản** để thử. Mỗi máy chỉ được 1 lần dùng thử,
   ghi trong Firestore `device_trials/<deviceId>`. Nếu đã dùng hết, phải vào
   Firebase Console xoá tay document đó.

## Lưu ý khi cài bản tự build

- Bản tự build và bản tải từ CHplay **ký bằng khoá khác nhau** (CHplay ký lại
  bằng khoá của Google). Android sẽ **từ chối cài** đè lên nhau. Phải gỡ bản
  CHplay trước, rồi cài bản debug. Xong việc thì gỡ bản debug, cài lại từ CHplay.
- Bản debug đăng nhập vào **cùng** project Firebase `chickenguitar-app` với bản
  thật, ghi vào cùng Firestore `users/`, `device_trials/`. Nên dùng **một Gmail
  riêng để test**, đừng dùng Gmail chính đang có gói Premium.

## Khi cần thử giao diện quảng cáo trên bản release đã minify

Mở `AdManager.kt`, đổi `FORCE_TEST_ADS = false` thành `true`, build release,
thử xong **đổi lại `false`** trước khi upload lên Play. Có ghi chú ngay tại dòng đó.

## Kiểm tra lần cuối trước khi upload lên Play

```
AdManager.kt            FORCE_TEST_ADS = false
AdManager.kt            adsEnabled = true
PremiumStatusRepository _isPremium khởi tạo = false  (dòng 31, không phải dòng 32)
```
