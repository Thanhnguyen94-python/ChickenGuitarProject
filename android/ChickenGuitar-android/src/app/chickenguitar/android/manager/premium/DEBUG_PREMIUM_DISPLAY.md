# Debug Guide: Premium Display Issue in Tab "tài khoản"

> Nếu sau khi nâng cấp Premium, drawer Tab "tài khoản" không hiển thị thông tin premium (cảm ơn gà, số ngày còn lại).

---

## 🔍 Kiểm tra Step-by-Step

### Step 1: Kiểm tra Google Play Console
Vào [Google Play Console](https://play.google.com/console) → Tìm app ChickenGuitar:
- ✅ Nâng cấp đã được thanh toán?
- ✅ Trạng thái order là "Completed"?  
- ✅ RevenueCat dashboard có nhận được purchase?

Nếu không, vấn đề không phải ở app mà ở billing system.

---

### Step 2: Kiểm tra Firestore
Vào [Firebase Console](https://console.firebase.google.com/):
1. Chọn project ChickenGuitar
2. Vào **Firestore Database**
3. Tìm collection `users` → document của uid bạn
4. ✅ Có field `premiumExpiry` không?
5. ✅ Giá trị là bao nhiêu (Timestamp)?
6. ✅ Ngày hết hạn có > hôm nay không?

**Nếu KHÔNG có `premiumExpiry` hoặc giá trị sai**: Bug #1 – RevenueCatManager không ghi Firestore.

---

### Step 3: Kiểm tra App Logcat
Khi nâng cấp, mở Terminal / logcat:
```bash
adb logcat -s TGMainDrawer,RevenueCatManager,PremiumStatusRepo,AdManager -v time
```

Sau khi mua, tìm log patterns:

#### ✅ Nếu thấy:
```
TGMainDrawer: 🔹 displayAccountInfo called: isPremium=true, expiry=...
TGMainDrawer: 🔹 Premium detected: daysLeft=90, PREMIUM_TRIAL_DAYS=7
TGMainDrawer: ✅ Showing PREMIUM PURCHASED state
TGMainDrawer: ✅ upgradeContainer visible
TGMainDrawer: ✅ thanksContainer visible
```
→ **Logic đúng**, nhưng UI không render. Kiểm tra Step 4.

#### ❌ Nếu thấy:
```
TGMainDrawer: ❌ Showing NORMAL ACCOUNT state
```
→ **Firestore chưa được ghi hoặc chưa reload**. Kiểm tra Step 2 + Bug #1 fix.

#### ⏱️ Nếu thấy:
```
TGMainDrawer: ⏱️ Showing TRIAL state
```
→ Premium được ghi nhưng `daysLeft ≤ 7`. Kiểm tra ngày hết hạn trong Firestore.

---

### Step 4: Kiểm tra XML Layout Views

Vào `res/layout/view_main_drawer.xml`:
```xml
<LinearLayout
    android:id="@+id/ll_thanks_container"  ← ID phải chính xác
    ...
    android:visibility="gone">              ← Mặc định ẩn (OK)
    
    <ImageView
        android:src="@drawable/chickenguitar_image" />  ← Hình gà
        
    <TextView
        android:id="@+id/tv_thanks_message"
        android:text="@string/main_drawer_thank" />    ← Cảm ơn text
</LinearLayout>

<LinearLayout
    android:id="@+id/ll_upgrade_container"  ← Upgrade container
    ...
    android:visibility="visible" />          ← Mặc định hiến
</LinearLayout>

<TextView
    android:id="@+id/account_type_text"  ← Hiển thị trạng thái premium ở đây
    ... />
```

**✅ Chắc chắn:**
- `ll_thanks_container` ID khớp trong code Java
- `ll_upgrade_container` ID khớp trong code Java
- `account_type_text` ID khớp trong code Java

---

### Step 5: Kiểm tra Constants.PREMIUM_TRIAL_DAYS
Vào `util/constants/TGTrialsConstants.kt`:
```kotlin
object Constants {
    const val PREMIUM_TRIAL_DAYS = 7L  ← Giá trị này
}
```

Logic check:
```java
if (daysLeft > Constants.PREMIUM_TRIAL_DAYS)  // > 7 days = Premium đã mua
    → Hiển thị thanksContainer
else  // ≤ 7 days = Dùng thử
    → Ẩn thanksContainer
```

Nếu `PREMIUM_TRIAL_DAYS` sai, logic sẽ lệch.

---

## 🐛 Các Bug Đã Fix (v2)

### Bug #1: RevenueCatManager không ghi Firestore
**File**: `manager/billing/RevenueCatManager.kt`  
**Triệu chứng**: Nâng cấp thành công nhưng Firestore `premiumExpiry` chưa được tạo.  
**Fix**: Thêm `syncPremiumExpiryToFirestore()` method.

**Kiểm tra**: Xem step 2 – Firestore phải có `premiumExpiry` field.

---

### Bug #2: Firestore listener không trigger
**Triệu chứng**: `displayAccountInfo()` không được gọi khi Firestore thay đổi.  
**Kiểm tra**: Xem logcat, có "🔹 displayAccountInfo called" không?

**Nếu KHÔNG có**: 
- Listener bị remove? Kiểm tra `userDocumentListener`
- Network issue? Kiểm tra internet connection
- Security rules? Vào Firebase Console → Firestore → Rules → kiểm tra `allow read/write`

---

### Bug #3: ThanksContainer / UpgradeContainer không visible
**Triệu chứng**: Log show "✅ thanksContainer visible" nhưng không thấy trên UI.  
**Nguyên nhân**: `thanksContainer` reference bị null = findViewById() fail.

**Kiểm tra**:
```java
if (thanksContainer == null) {
    Log.e("TGMainDrawer", "❌ thanksContainer is NULL - findViewById failed!");
}
```

Thêm check này vào `onFinishInflate()` để chắc chắn.

---

### Bug #4: LaunchPremiumUpgrade callback timing
**File**: `manager/premium/PremiumFeatureManager.kt`  
**Issue**: Callback được gọi quá sớm, trước khi Firestore kịp ghi.  
**Fix**: Delay 4.5 giây trước khi gọi `updateUserInfo()`.

---

## 🎯 Checklist Khi Debug

- [ ] Google Play Console: Thanh toán hoàn thành?
- [ ] Firestore: `premiumExpiry` field tồn tại?
- [ ] Firestore: Ngày hết hạn > hôm nay?
- [ ] Logcat: Có "🔹 displayAccountInfo called" sau khi mua?
- [ ] Logcat: isPremium = true hay false?
- [ ] Logcat: daysLeft bằng bao nhiêu?
- [ ] XML: ID của ll_thanks_container, ll_upgrade_container, account_type_text correcta?
- [ ] RevenueCat Dashboard: Entitlement "premium_entitlement" active?

---

## 💡 Quick Fixes

### Force Test Premium (Development Only)
```kotlin
// PremiumStatusRepository.kt line 22
private val _isPremium = MutableStateFlow(true)  // true để test
```

### Force Refresh dari UI
```java
// Sử dụng Code > Run "Update Drawer" từ debugger
PremiumStatusRepository.getInstance(context).forceRefresh();
updateUserInfo();  // trong TGMainDrawer
```

---

## 📞 Nếu vẫn không hoạt động

1. **Attach logcat output** (sau 10 giây từ khi mua)
   ```bash
   adb logcat -s TGMainDrawer,RevenueCatManager > ~/desktop/logcat.txt
   ```

2. **Screenshot Firestore** document của user với field `premiumExpiry`

3. **Screenshot Google Play Console** showing transaction

4. **Screenshot App** (trạng thái drawer tab trước và sau khi mua)

Gửi tất cả để debug chi tiết hơn.

