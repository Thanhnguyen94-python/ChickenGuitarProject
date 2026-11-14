# 📊 Firestore Schema Update - Premium Subscription Fields

## New User Document Structure

After this fix, each user document in Firestore should have these fields:

```json
{
  "uid": "user123",
  "email": "user@example.com",
  
  // ✅ Premium Subscription Fields (NEW/UPDATED)
  "premiumExpiry": Timestamp("2025-01-03T14:30:45Z"),
  "subscriptionType": "PREMIUM",                        // NEW!
  "isPremium": true,                                    // NEW!
  "lastSubscriptionSync": Timestamp("2024-12-02T14:30:45Z"),  // NEW!
  
  // Existing fields
  "devices": [...],
  "createdAt": Timestamp,
  "lastLogin": Timestamp,
  // ... other user data
}
```

---

## Field Definitions

### `premiumExpiry` (Timestamp)
- **Type**: Firebase Timestamp
- **Description**: When the subscription expires (from RevenueCat)
- **Set by**: `RevenueCatManager.syncPremiumExpiryToFirestore()`
- **Priority**: Highest - always from RevenueCat if available
- **Examples**:
  ```
  3-month purchase: 2025-01-03 14:30:45
  6-month purchase: 2025-03-03 14:30:45
  Trial (7-day): 2024-12-09 14:30:45
  ```

### `subscriptionType` (String) ⭐ NEW
- **Type**: String Enum
- **Allowed values**:
  - `"PREMIUM"` - Paid subscription (3 or 6 months)
  - `"TRIAL"` - Trial subscription (7 days)
  - `"NONE"` - No active subscription (optional, can omit)
  - Blank/null - Migrated old users
- **Set by**: `RevenueCatManager` and `PremiumStatusRepository`
- **Logic**:
  ```kotlin
  if (daysLeft > 30) {  // > 30 days = definitely premium
      "PREMIUM"
  } else if (daysLeft <= 7) {
      "TRIAL"
  }
  ```
- **UI Impact**: Determines if user sees "Premium" or "Trial" tag

### `isPremium` (Boolean) ⭐ NEW
- **Type**: Boolean
- **Allowed values**:
  - `true` - Active premium/paid subscription
  - `false` - Trial, expired, or no subscription
  - Null/missing - Use fallback logic
- **Set by**: `RevenueCatManager` and `PremiumStatusRepository`
- **Formula**: `isPremium = (subscriptionType == "PREMIUM") && (premiumExpiry > now)`
- **Usage**: Quick flag for UI checks
- **Example**:
  ```kotlin
  if (isPremium == true) {
      showPremiumUI()  // Fastest check
  }
  ```

### `lastSubscriptionSync` (Timestamp) ⭐ NEW
- **Type**: Firebase Timestamp
- **Description**: When the subscription was last synced from RevenueCat
- **Set by**: Both `RevenueCatManager` and `PremiumStatusRepository`
- **Purpose**: Audit trail and debugging
- **Example**:
  ```
  Sync on purchase: 2024-12-02 14:30:45
  Auto-sync after network: 2024-12-02 14:35:20
  ```

---

## Data Flow & Updates

### ✅ When Purchase Succeeds

```
1. User completes payment in Google Play
                    ↓
2. RevenueCat.purchase() callback is triggered
                    ↓
3. syncPremiumExpiryToFirestore(customerInfo, productId)
                    ↓
4. Extract entitlement.expirationDate from RevenueCat
                    ↓
5. Calculate daysLeft = (expiringDate - now) / 86400000
                    ↓
6. Determine subscriptionType:
   - if daysLeft > 30: "PREMIUM"
   - else if daysLeft <= 7: "TRIAL"
                    ↓
7. Write to Firestore:
   - premiumExpiry: Timestamp(expiryDate)
   - subscriptionType: "PREMIUM"  ← Key field!
   - isPremium: true
   - lastSubscriptionSync: NOW
                    ↓
8. Call PremiumStatusRepository.forceRefresh()
                    ↓
9. TGMainDrawer.displayAccountInfo() reads updated fields
                    ↓
10. UI shows "Premium (90 days)" ✅
```

---

## Migration from Old Schema

### Before This Fix
Old users only had:
```json
{
  "premiumExpiry": Timestamp
  // subscriptionType field: missing
  // isPremium field: missing
  // lastSubscriptionSync field: missing
}
```

### Backward Compatibility
The fix handles missing fields:
1. TGMainDrawer checks `isPremium` field first
2. Falls back to `subscriptionType` field check
3. Finally falls back to `daysLeft > 7` comparison
4. Next Firestore sync populates missing fields

**Result**: Old users continue to work ✅

### Next Sync Auto-Populates
When `PremiumStatusRepository.refreshFromFirestore()` is called:
```kotlin
if (revenueCatPremium && !firestorePremium) {
    // Missing fields → auto-sync from RevenueCat
    syncRevenueCatExpiryToFirestore(uid)
}
```

---

## Firestore Queries

### Query: Find all active premium users
```javascript
db.collection("users")
  .where("isPremium", "==", true)
  .where("premiumExpiry", ">", new Date())
// Returns only active premium users
```

### Query: Find expiring soon (< 7 days)
```javascript
db.collection("users")
  .where("subscriptionType", "==", "PREMIUM")
  .where("premiumExpiry", "<", sevenDaysFromNow)
  .where("premiumExpiry", ">", now)
// Useful for expiration notifications
```

### Query: Find users with failed sync
```javascript
db.collection("users")
  .where("lastSubscriptionSync", "<", thirtyMinutesAgo)
  .where("isPremium", "==", false)
// Old sync time might indicate sync issues
```

---

## Type Safety (Kotlin)

### Data class for subscription info
```kotlin
data class SubscriptionInfo(
    val premiumExpiry: Timestamp?,
    val subscriptionType: String?,  // "PREMIUM", "TRIAL", "NONE"
    val isPremium: Boolean,
    val lastSubscriptionSync: Timestamp?
)

// Extension function
fun DocumentSnapshot.getSubscriptionInfo(): SubscriptionInfo {
    return SubscriptionInfo(
        premiumExpiry = this.getTimestamp("premiumExpiry"),
        subscriptionType = this.getString("subscriptionType"),
        isPremium = this.getBoolean("isPremium") ?: false,
        lastSubscriptionSync = this.getTimestamp("lastSubscriptionSync")
    )
}

// Usage
val info = userDoc.getSubscriptionInfo()
val isPremium = info.isPremium && info.premiumExpiry?.compareTo(Timestamp.now()) ?: false
```

---

## Constants Reference

Located in `TGTrialsConstants.kt`:
```kotlin
const val PREMIUM_TRIAL_DAYS = 7L
const val PREMIUM_TRIAL_THRESHOLD = 30L
const val SUBSCRIPTION_TYPE_PREMIUM = "PREMIUM"
const val SUBSCRIPTION_TYPE_TRIAL = "TRIAL"
const val SUBSCRIPTION_TYPE_NONE = "NONE"
const val ENTITLEMENT_PREMIUM = "premium_entitlement"
```

---

## Example User Documents

### Premium Active (3-month purchase)
```json
{
  "premiumExpiry": Timestamp("2025-01-03T14:30:45Z"),
  "subscriptionType": "PREMIUM",
  "isPremium": true,
  "lastSubscriptionSync": Timestamp("2024-12-02T14:30:45Z")
}
```

### Premium Expiring Soon (in 2 days)
```json
{
  "premiumExpiry": Timestamp("2024-12-04T14:30:45Z"),
  "subscriptionType": "PREMIUM",
  "isPremium": true,
  "lastSubscriptionSync": Timestamp("2024-12-02T12:30:00Z")
}
```

### Trial Active (7 days)
```json
{
  "premiumExpiry": Timestamp("2024-12-09T14:30:45Z"),
  "subscriptionType": "TRIAL",
  "isPremium": false,
  "lastSubscriptionSync": Timestamp("2024-12-02T14:30:45Z")
}
```

### Trial Expired / No Subscription
```json
{
  "premiumExpiry": Timestamp("2024-12-01T14:30:45Z"),  // past date
  "subscriptionType": "NONE",
  "isPremium": false,
  "lastSubscriptionSync": Timestamp("2024-12-01T14:30:45Z")
}
```

### Old User (before fix - will auto-migrate)
```json
{
  "premiumExpiry": Timestamp("2025-01-03T14:30:45Z"),
  // subscriptionType: missing
  // isPremium: missing
  // lastSubscriptionSync: missing
}
```
↓ After next sync ↓
```json
{
  "premiumExpiry": Timestamp("2025-01-03T14:30:45Z"),
  "subscriptionType": "PREMIUM",        // ← Auto-populated!
  "isPremium": true,                    // ← Auto-populated!
  "lastSubscriptionSync": Timestamp("2024-12-02T14:35:20Z")  // ← Auto-populated!
}
```

---

## Validation Rules

When writing subscription data, ensure:

1. ✅ `premiumExpiry` is a valid Firestore Timestamp
2. ✅ `subscriptionType` is one of: "PREMIUM", "TRIAL", "NONE", or null
3. ✅ `isPremium` boolean matches subscription state:
   - `true` only if `subscriptionType == "PREMIUM"` AND `premiumExpiry > now`
   - `false` otherwise
4. ✅ `lastSubscriptionSync` is recent (within last 24 hours preferred)
5. ✅ No partial updates - always write all 4 fields together

---

## Index Recommendations

For Firestore optimization, consider creating composite indexes:

1. **Premium Users Report**
   ```
   Collection: users
   Fields: isPremium (ASC) + premiumExpiry (DESC)
   ```

2. **Expiration Alerts**
   ```
   Collection: users
   Fields: subscriptionType (ASC) + premiumExpiry (ASC)
   ```

3. **Audit Trail**
   ```
   Collection: users
   Fields: lastSubscriptionSync (DESC)
   ```

---

## Future Enhancements

Potential fields for future use:
- `subscriptionPlanId`: Which plan (3M, 6M)
- `autoRenewal`: Is subscription auto-renewing?
- `purchaseDatetime`: When was it purchased
- `cancelledAt`: When was it cancelled
- `renewalToken`: For renewal handling
- `lastNotificationSent`: For expiration reminders


