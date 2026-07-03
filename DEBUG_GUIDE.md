# 🐛 Debug Guide - Premium Subscription Issues

## 🔍 Quick Diagnosis

### Issue: "Trial (0 days)" appears after purchase

**Step 1: Check Firestore Document**
```json
// users/{uid}
{
  "premiumExpiry": "2025-01-03T14:30:45Z",
  "subscriptionType": "PREMIUM",     // ← Should be this after purchase!
  "isPremium": true,                 // ← Should be true!
  "lastSubscriptionSync": "2024-12-02T14:30:45Z"
}
```

**Step 2: Check Logcat Output**
```bash
adb logcat | grep -E "SYNC COMPLETE|displayAccountInfo|subscriptionType"
```

Expected output after purchase:
```
✅ SYNC COMPLETE - Firestore fields written:
   - premiumExpiry: Fri Jan 03 2025 14:30:45 GMT+0700
   - subscriptionType: PREMIUM
   - isPremium: true
   - daysEstimate: 93 days
```

---

## 🎯 Common Test Scenarios

### Scenario 1: Fresh Purchase (3-month)
```
Expected Logs:
1. 🔹 syncPremiumExpiryToFirestore called
   - entitlementActive: true
   - entitlementExpiryDate: Fri Jan 03 2025 14:30:45

2. ✅ Using RevenueCat expiryDate
   - newExpiry: Fri Jan 03 2025 14:30:45
   - daysLeft: 93
   - subscriptionType: PREMIUM

3. ✅ SYNC COMPLETE
   - subscriptionType: PREMIUM
   - isPremium: true

4. displayAccountInfo called
   - subscriptionType: PREMIUM
   - isPremium: true

5. ✅ Showing PREMIUM PURCHASED state
```

**Result**: UI shows "Premium (93 days)" ✅

---

### Scenario 2: Network Delay (Firestore slow)
```
Expected Logs:
1. RevenueCat confirms purchase → subscriptionType: PREMIUM ✅
2. Firestore write delayed...
3. App checks entitlement: ✅ RevenueCat entitlement ACTIVE
4. 🚨 MISMATCH: RevenueCat=premium nhưng Firestore chưa cập nhật
5. → Tự ghi lại premiumExpiry (auto-sync)
6. ✅ Synced from RevenueCat to Firestore
```

**Result**: UI shows "Premium" after RevenueCat fallback ✅

---

### Scenario 3: Old Data Migration (no subscriptionType field)
```
Expected Logs:
1. 🔹 refreshFromFirestore:
   - premiumExpiry: Fri Jan 03 2025
   - subscriptionType: null              // ← Old user, field missing
   - isPremium field: null               // ← Field missing

2. daysLeft: 93 (calculated from premiumExpiry)

3. Fallback logic: daysLeft > 7 → Show PREMIUM ✅
4. Next sync will populate subscriptionType field
```

**Result**: Still works correctly (backward compatible) ✅

---

## 📋 Field Status Checklist

After purchase, Firestore `users/{uid}` should have:

- [x] `premiumExpiry` - timestamp of expiration
- [x] `subscriptionType` - "PREMIUM", "TRIAL", or "NONE"
- [x] `isPremium` - boolean (true = premium, false = trial/none)
- [x] `lastSubscriptionSync` - when sync occurred

### If fields are missing:
1. Check if purchase callback was triggered
2. Verify network connectivity
3. Check if `syncPremiumExpiryToFirestore()` was called
4. Look for errors in logcat

---

## 🎮 Manual Firestore Testing

### Test: Override to Trial manually
```javascript
// Firestore console - set user to trial
{
  "premiumExpiry": Timestamp.fromDate(new Date(Date.now() + 5*24*60*60*1000)), // 5 days
  "subscriptionType": "TRIAL",
  "isPremium": false
}
```
Expected: UI shows "Trial (5 days)" with blue ✅

### Test: Override to expired
```javascript
// Firestore console - set expired
{
  "premiumExpiry": Timestamp.fromDate(new Date(Date.now() - 1*24*60*60*1000)), // -1 day
  "subscriptionType": "PREMIUM",
  "isPremium": false
}
```
Expected: UI shows "Normal Account" with red ✅

### Test: Override to long premium
```javascript
// Firestore console - set to 6-month
{
  "premiumExpiry": Timestamp.fromDate(new Date(Date.now() + 180*24*60*60*1000)), // 180 days
  "subscriptionType": "PREMIUM",
  "isPremium": true
}
```
Expected: UI shows "Premium (180 days)" with orange ✅

---

## 🔧 Important Constants

| Constant | Value | Purpose |
|----------|-------|---------|
| `PREMIUM_TRIAL_DAYS` | 7 | Days for trial period |
| `PREMIUM_TRIAL_THRESHOLD` | 30 | Threshold to distinguish trial vs premium |
| `SUBSCRIPTION_TYPE_PREMIUM` | "PREMIUM" | Purchased subscription |
| `SUBSCRIPTION_TYPE_TRIAL` | "TRIAL" | Trial subscription |
| `SUBSCRIPTION_TYPE_NONE` | "NONE" | No subscription |

**Key Logic**:
- If `daysLeft > 30` → Definitely PREMIUM (because trial is only 7 days)
- If `daysLeft <= 7` → TRIAL
- If `isPremium == true` → Always show PREMIUM (regardless of days)
- If `subscriptionType == "PREMIUM"` → Always show PREMIUM

---

## 🧪 Test Checklist Before Release

- [ ] New purchase → Shows "Premium (90 days)" ✅
- [ ] Check Firestore has `subscriptionType: "PREMIUM"`
- [ ] Check Firestore has `isPremium: true`
- [ ] Trial period → Shows blue "Trial" text
- [ ] Expiration → Shows "Normal Account" in red
- [ ] Ad banner hidden for Premium users
- [ ] Ad banner shown for Trial/Free users
- [ ] Logs show correct flow (no errors)
- [ ] Network delay handled (RevenueCat fallback)
- [ ] Old user migration works

---

## 🚨 Troubleshooting

### Problem: Still shows "Trial (0 days)" after purchase

**Diagnosis**:
```bash
adb logcat | grep "subscriptionType: TRIAL"
```

**Solution**:
1. Check if `daysLeft` is calculated correctly
   ```bash
   adb logcat | grep "daysLeft"
   # Should show > 30 for purchased, <= 7 for trial
   ```

2. Check if `entitlementExpiryDate` is available
   ```bash
   adb logcat | grep "entitlementExpiryDate"
   # Should show a valid date, not null
   ```

3. Force refresh in app:
   - Go to `PremiumStatusRepository.forceRefresh()`
   - UI should update within 5 seconds

---

### Problem: `entitlementExpiryDate` is null

**Possible causes**:
1. RevenueCat entitlement not configured
2. Subscription not linked to entitlement
3. RevenueCat SDK not initialized
4. Product ID mismatch

**Check**:
```bash
adb logcat | grep "entitlementActive: false"
# If this appears, RevenueCat entitlement is not active
```

---

### Problem: Firestore sync failed but shows Premium anyway

**This is OK!** The fallback logic handles this:
```
RevenueCat shows premium (local entitlement) ✅
→ PremiumStatusRepository.checkRevenueCatEntitlement() returns true
→ UI shows premium even if Firestore sync failed
→ Next sync attempt will update Firestore fields
```

---

## 📊 Logging Quick Reference

### Purchase Flow Logs
```
RevenueCatManager:
  🔹 syncPremiumExpiryToFirestore called
  ✅ Using RevenueCat expiryDate
  ✅ SYNC COMPLETE

TGMainDrawer:
  🔹 displayAccountInfo called
  ✅ Showing PREMIUM PURCHASED state
```

### Recovery Logs
```
PremiumStatusRepository:
  🚨 MISMATCH: RevenueCat=premium but Firestore not updated
  → Tự ghi lại premiumExpiry (auto-sync)
  ✅ Synced from RevenueCat to Firestore
```

### Error Logs
```
❌ No RevenueCat entitlement
🚨 Error checking entitlement
⚠️ No RevenueCat expiryDate, using fallback
```

---

## 🎯 Final Verification

After making these changes, run this in adb:

```bash
# Watch purchase flow
adb logcat | grep -E "RevenueCatManager|syncPremium|SYNC COMPLETE"

# Then make a purchase and verify:
# 1. Logs show "✅ SYNC COMPLETE"
# 2. Logs show "subscriptionType: PREMIUM"
# 3. UI updates within 5 seconds
# 4. Shows "Premium (90 days)" or similar
```

✅ All checks pass = Bug is FIXED!


