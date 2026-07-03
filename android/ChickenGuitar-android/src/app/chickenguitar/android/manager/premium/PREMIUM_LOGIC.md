# Premium Feature Logic – ChickenGuitar Android

> Cập nhật: 2026-07-03  
> Mục đích: Tài liệu hoá toàn bộ luồng premium, các lỗi đã fix và cách kiểm tra.

---

## 1. Kiến trúc tổng thể

```
Google Play ──→ RevenueCat SDK ──→ RevenueCatManager ──→ Firestore (premiumExpiry)
                                                               │
                                          PremiumStatusRepository ←────┘
                                                    │
                              ┌─────────────────────┼─────────────────────┐
                              ▼                     ▼                     ▼
                          AdManager          TGMainDrawer          SaveLimitManager
                        (ẩn/hiện ads)    (hiển thị trạng thái)   (giới hạn lưu file)
```

### Nguồn sự thật (Source of Truth)
`Firestore` → trường `users/{uid}/premiumExpiry` (kiểu `Timestamp`)

---

## 2. Luồng mua Premium (Happy Path)

```
User nhấn "Nâng cấp Premium"
        │
        ▼
PremiumFeatureManager.launchPremiumUpgrade()
        │
        ▼
SubscriptionDialogController.showDialog()   ← Dialog chọn gói 3 tháng / 6 tháng
        │
        ▼ (user chọn gói)
RevenueCatManager.launchSubscriptionFlow()
        │
        ▼
Google Play Native Billing Sheet (RevenueCat handle)
        │
        ▼ (user xác nhận thanh toán)
RevenueCatManager.onCompleted(customerInfo)
        │
        ├── 1. syncPremiumExpiryToFirestore(customerInfo, productId)
        │       ├── Lấy expiryDate từ customerInfo.entitlements.active["premium_entitlement"]
        │       ├── Ghi premiumExpiry vào Firestore (SetOptions.merge)
        │       └── Gọi PremiumStatusRepository.forceRefresh()
        │
        └── 2. callback.onPurchaseSuccess(productId)
                └── Toast "Chào mừng Premium!"
                
        ▼ (sau forceRefresh)
PremiumStatusRepository.refreshFromFirestore()
        ├── Đọc premiumExpiry từ Firestore
        ├── Fallback: checkRevenueCatEntitlement() nếu Firestore chưa kịp cập nhật
        └── _isPremium.value = true
        
        ▼ (StateFlow emit)
AdManager.startObservingPremiumStatus()
        └── isPremium=true → hideBanner(), container GONE, interstitialAd=null
        
        ▼ (Firestore Snapshot Listener trong TGMainDrawer)
TGMainDrawer.displayAccountInfo()
        ├── isPremium=true, daysLeft > 7 → hiển thị "Premium X ngày"
        ├── refreshDrawerBannerVisibility(true) → ẩn banner trong drawer
        └── forceRefresh() → đồng bộ lại local cache
```

---

## 3. Các lỗi đã fix (07/2026)

### Bug #1 – CRITICAL: RevenueCatManager không ghi Firestore sau purchase
**File**: `RevenueCatManager.kt`  
**Triệu chứng**: User mua thành công trên Google Play Console, app thông báo OK, nhưng:
- Ads vẫn hiện
- Drawer vẫn "tài khoản thường"
- Tính năng premium không hoạt động

**Nguyên nhân**: Sau `onCompleted`, chỉ gọi `PremiumStatusRepository.forceRefresh()` (đọc từ Firestore), nhưng `premiumExpiry` trong Firestore **chưa bao giờ được ghi**.

**Fix**: Thêm `syncPremiumExpiryToFirestore(customerInfo, productId)`:
```kotlin
// Lấy expiry chính xác từ RevenueCat CustomerInfo
val entitlement = customerInfo.entitlements.active[Constants.ENTITLEMENT_PREMIUM]
val newExpiry = Timestamp(entitlement.expirationDate)
// Ghi lên Firestore
FirebaseFirestore.getInstance()
    .collection("users").document(user.uid)
    .set(mapOf("premiumExpiry" to newExpiry), SetOptions.merge())
    .await()
// Sau đó mới forceRefresh
PremiumStatusRepository.getInstance(context).forceRefresh()
```

---

### Bug #2 – PremiumStatusRepository chỉ đọc Firestore, không fallback RevenueCat
**File**: `PremiumStatusRepository.kt`  
**Triệu chứng**: Nếu Firestore chưa cập nhật (mạng chậm, race condition), `isPremium` vẫn false dù user đã mua.

**Fix**: Thêm `checkRevenueCatEntitlement()` suspend function:
```kotlin
val firestorePremium = expiry != null && expiry > now
val revenueCatPremium = checkRevenueCatEntitlement()  // fallback
val premium = firestorePremium || revenueCatPremium

// Nếu RC=premium nhưng Firestore chưa có → tự ghi lại
if (revenueCatPremium && !firestorePremium) {
    syncRevenueCatExpiryToFirestore(user.uid)
}
```

---

### Bug #3 – Drawer banner không ẩn khi premium thay đổi
**File**: `TGMainDrawer.java`  
**Triệu chứng**: Sau khi mua premium, banner quảng cáo trong drawer vẫn hiển thị dù `adContainer` (main) đã ẩn.

**Nguyên nhân**: `setupDrawerBanner()` chỉ chạy một lần trong `onFinishInflate()`, không reactive.

**Fix**: Thêm `refreshDrawerBannerVisibility(boolean isPremium)` và gọi từ `displayAccountInfo()`:
```java
private void refreshDrawerBannerVisibility(boolean isPremium) {
    FrameLayout bannerContainer = findViewById(R.id.adContainerDrawer);
    if (isPremium) {
        bannerContainer.setVisibility(View.GONE);
        if (drawerBannerAdView != null) { drawerBannerAdView.destroy(); }
        bannerContainer.removeAllViews();
    } else {
        if (drawerBannerAdView == null) setupDrawerBanner();
    }
}
```

---

### Bug #4 – launchPremiumUpgrade() gọi callback ngay, không phải sau purchase
**File**: `PremiumFeatureManager.kt`  
**Triệu chứng**: `onSuccessUpdateUI` (tức `TGMainDrawer::updateUserInfo`) được gọi ngay khi dialog mở, trước khi user mua xong.

**Fix**: Loại bỏ callback tức thì, thay bằng delay 3s + forceRefresh:
```kotlin
fun launchPremiumUpgrade(onSuccessUpdateUI: Runnable? = null) {
    (activity as TGActivity).openDialog(SubscriptionDialogController())
    // Callback sau 3s để đảm bảo purchase đã được xử lý
    if (onSuccessUpdateUI != null) {
        Handler(Looper.getMainLooper()).postDelayed({
            PremiumStatusRepository.getInstance(activity).forceRefresh()
            Handler(Looper.getMainLooper()).postDelayed({ onSuccessUpdateUI.run() }, 1500)
        }, 3000)
    }
}
```

---

## 4. Trạng thái tài khoản trong TGMainDrawer

| Điều kiện | Hiển thị | Màu | Hành động |
|---|---|---|---|
| `premiumExpiry` null hoặc đã hết | "Tài khoản thường" | Đỏ `#F44336` | Hiện nút nâng cấp (nhấp nháy) |
| `isPremium && daysLeft <= 7` | "Dùng thử: X ngày còn lại" | Xanh `#2196F3` | Hiện nút nâng cấp + mô tả |
| `isPremium && daysLeft > 7` | "Premium: X ngày còn lại" | Cam `#FF9800` | Hiện "Cảm ơn" + nút nhỏ hơn |

> `PREMIUM_TRIAL_DAYS = 7` (trong `Constants.kt`) – dùng để phân biệt trial và premium đã mua.

---

## 5. Tính năng theo trạng thái Premium

| Tính năng | Thường | Dùng thử | Premium |
|---|---|---|---|
| Ads banner (main) | ✅ Hiển thị | ❌ Ẩn | ❌ Ẩn |
| Ads banner (drawer) | ✅ Hiển thị | ❌ Ẩn | ❌ Ẩn |
| Interstitial Ad (sau lưu) | ✅ Hiển thị | ❌ Ẩn | ❌ Ẩn |
| Lưu file | Max 3 lần/ngày | Không giới hạn | Không giới hạn |
| Tính năng Premium khác | ❌ Block + prompt | ✅ Cho phép | ✅ Cho phép |

---

## 6. Chuỗi kiểm tra khi debug premium

### Cách force test premium (không mua thật):
```kotlin
// PremiumStatusRepository.kt – line 22
// private val _isPremium = MutableStateFlow(false) // ← production
private val _isPremium = MutableStateFlow(true) // ← test premium
```

### Cách kiểm tra trạng thái qua adb logcat:
```bash
adb logcat -s RevenueCatManager PremiumStatusRepo AdManager TGMainDrawer
```

Kỳ vọng log sau khi mua thành công:
```
RevenueCatManager: Purchase successful for: goithuebao_3_thang:premium-3m-auto
RevenueCatManager: ✅ premiumExpiry written to Firestore: ...
PremiumStatusRepo: refreshFromFirestore: firestorePremium=true, rcPremium=true → premium=true
AdManager: isPremium=true → hiding all ads
```

### Cách kiểm tra Firestore:
Vào Firebase Console → Firestore → `users/{uid}` → kiểm tra field `premiumExpiry`.

---

## 7. Cấu trúc Firestore

```
users/
  {uid}/
    email: "user@example.com"
    premiumExpiry: Timestamp   ← Trường quan trọng nhất
    devices: [...]
    
device_trials/
  {androidId}/               ← Ngăn lạm dụng trial
    createdAt: Timestamp
```

---

## 8. RevenueCat Setup

| Thứ | Giá trị |
|---|---|
| API Key | Lấy từ `R.string.revenuecat_api_key` |
| Entitlement ID | `"premium_entitlement"` (Constants.ENTITLEMENT_PREMIUM) |
| Product 3 tháng | `"goithuebao_3_thang:premium-3m-auto"` |
| Product 6 tháng | `"goithuebao_6_thang:premium-6m-auto"` |

> **Lưu ý**: RevenueCat Package Identifier (`$rc_three_month`) ≠ Google Play Product ID (`goithuebao_3_thang`).  
> Luôn match bằng `pkg.product.id` (Google Play ID), không dùng `offering.getPackage(id)`.

---

## 9. Khuyến nghị tương lai

1. **Cloud Function** (tốt nhất): Setup RevenueCat Webhook → Firebase Cloud Function → cập nhật Firestore server-side. Điều này loại bỏ phụ thuộc vào client để ghi Firestore, an toàn hơn trước cheating.

2. **RevenueCat → Firebase Extension**: RevenueCat có official Firebase extension có thể tự đồng bộ entitlement vào Firestore.

3. **Xoá BillingManager.kt**: App đang có 2 billing system (BillingManager dùng Google Play Billing trực tiếp + RevenueCat). Chỉ nên dùng 1. Hiện tại RevenueCat là primary, `BillingManager` là legacy và có thể gây conflict.

