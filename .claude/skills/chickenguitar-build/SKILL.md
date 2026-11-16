---
name: chickenguitar-build
description: Dựng, cài và thử ChickenGuitar trên tablet thật. Dùng khi cần build APK, cài lên máy, chụp ảnh màn hình, giả lập cử chỉ chạm/kéo, đo khung hình, hoặc xem log. Bắt buộc dùng thay vì tự gõ lệnh gradle/adb, vì mọi bẫy của môi trường này đã gói sẵn ở đây.
---

# Dựng và thử ChickenGuitar

Mọi lệnh dưới đây chạy bằng **Bash tool** (Git Bash), không phải PowerShell.

## Biến dùng chung — đặt đầu mỗi lệnh

```bash
REPO="D:/01_PROJECTS/ChickenGuitar/app"
BUILD="$REPO/android/build-scripts/chickenguitar-android"
JDK="/c/Program Files/Android/Android Studio/jbr"
ADB="C:/Users/THANH/AppData/Local/Android/Sdk/platform-tools/adb.exe"
DEV="R52Y509V2CY"
```

**Java hệ thống là 8, quá cũ để dựng dự án này.** Không đặt `JAVA_HOME` thì
Gradle báo lỗi khó hiểu về class version. Luôn truyền `JAVA_HOME` ở ngay lệnh.

**Luôn truyền `-s $DEV`.** Có một emulator thứ hai trạng thái `unauthorized`;
thiếu `-s` thì adb đi sai máy hoặc báo `more than one device`.

## Dựng

```bash
cd "$BUILD" && JAVA_HOME="$JDK" ./gradlew :apk:assembleDebug
```

APK ra ở `$BUILD/apk/build/outputs/apk/debug/`.

Dựng lần đầu trong phiên mất vài phút — chạy nền (`run_in_background`) rồi làm
việc khác, đừng ngồi chờ. Lần sau nhanh hơn nhiều.

**Không bao giờ dựng bản release để thử.** Quảng cáo thật chạy trên máy dev =
AdMob tính là lưu lượng gian lận = khoá tài khoản. Bản debug dùng mã test.

## Cài và mở

```bash
"$ADB" -s "$DEV" install -r "$BUILD/apk/build/outputs/apk/debug/"*.apk
"$ADB" -s "$DEV" shell am start -n com.jay.chickenguitar/app.chickenguitar.android.activity.TGActivity
```

**Mở thẳng `TGActivity` bằng `am start`.** Mở từ launcher sẽ vướng màn đăng nhập
(tài khoản chưa xác minh email trên máy này).

Khởi động lại sạch (để thử "app mở lại ở chế độ nào"):

```bash
"$ADB" -s "$DEV" shell am force-stop com.jay.chickenguitar
```

## Ảnh màn hình

```bash
MSYS_NO_PATHCONV=1 "$ADB" -s "$DEV" shell screencap -p /sdcard/s.png
MSYS_NO_PATHCONV=1 "$ADB" -s "$DEV" pull /sdcard/s.png "<thu-muc-scratchpad>/s.png"
```

**Mọi đường dẫn `/sdcard` cần `MSYS_NO_PATHCONV=1`**, nếu không Git Bash đổi nó
thành đường dẫn Windows và adb không tìm thấy.

Rồi **xem ảnh bằng Read tool**. Chụp mà không xem thì không gọi là đã kiểm chứng.

Máy: Galaxy Tab S10 FE, 2304×1440, Android 16. Nếu đang bật Samsung DeX thì cửa
sổ app hẹp hơn màn hình thật và `gfxinfo` vô dụng — chạy toàn màn hình để đo được.

## Cử chỉ chạm — BẪY LỚN NHẤT

**Cả chuỗi DOWN → MOVE → UP phải nằm trong MỘT lệnh `adb shell`.**

Mỗi `adb shell input motionevent` là một tiến trình riêng. Cách nhau 300–600ms
thì hệ thống **huỷ cử chỉ giữa đường** — bạn sẽ thấy "kéo không hoạt động" và
tưởng code sai, trong khi code đúng.

Toạ độ của `input` khớp với `screencap`, **không cần quy đổi**.

Chạm đơn:
```bash
"$ADB" -s "$DEV" shell input tap 1200 600
```

Nhấn giữ (mở lưới công cụ, cần > 1s):
```bash
"$ADB" -s "$DEV" shell 'input motionevent DOWN 1200 600; sleep 1.4; input motionevent UP 1200 600'
```

Kéo thả — **một lệnh, nhiều điểm MOVE**:
```bash
"$ADB" -s "$DEV" shell 'input motionevent DOWN 2100 700; input motionevent MOVE 1900 690; input motionevent MOVE 1600 670; input motionevent MOVE 1300 650; input motionevent MOVE 1100 640; input motionevent UP 1100 640'
```

Vuốt xoay / fling cần **nhiều điểm MOVE liên tiếp** trong cùng một lệnh, nếu
không hệ thống không tính ra được vận tốc và sẽ không có quán tính.

Cuộn thường thì `input swipe x1 y1 x2 y2 <ms>` là đủ.

## Đo mượt

```bash
"$ADB" -s "$DEV" shell dumpsys gfxinfo com.jay.chickenguitar reset
# ... thao tác cần đo ...
"$ADB" -s "$DEV" shell dumpsys gfxinfo com.jay.chickenguitar | head -40
```

Mốc dự án: **16ms/khung**. Đọc phân vị 50 và 90, đừng đọc trung bình.
`gfxinfo` không dùng được dưới Samsung DeX.

Đã biết sẵn (đừng mất công đo lại): cuộn bản nhạc 19–20ms/khung — nợ T7c, gốc là
vẽ lại ảnh đệm cả bản nhạc mỗi bước cuộn. Vòng chọn nốt 1,26–1,91ms với 15 món.
Phối cảnh 2,0ms ở tầng phần cứng.

## Log

```bash
"$ADB" -s "$DEV" logcat -c
"$ADB" -s "$DEV" logcat -d | grep -iE "chickenguitar|AndroidRuntime|FATAL" | tail -60
```

Nhiều lỗi của dự án này là **lỗi câm, không log gì** (lệnh thiếu đăng ký, ảnh đệm
cũ, cử chỉ bị hệ thống ăn). Log im lặng **không** chứng minh là chạy đúng — phải
xem ảnh màn hình.

## Một máy, một Agent

Chỉ **một** Agent được dùng tablet tại một thời điểm. Hai Agent chung máy đã gây
ra: app bị cài lại giữa lúc đang thử, bản nhạc bị đổi, hộp thoại lạ hiện lên, và
hai bên đổ lỗi cho nhau. Nếu nghi có Agent khác đang dùng máy thì **dừng và hỏi**,
đừng cài lại app.
