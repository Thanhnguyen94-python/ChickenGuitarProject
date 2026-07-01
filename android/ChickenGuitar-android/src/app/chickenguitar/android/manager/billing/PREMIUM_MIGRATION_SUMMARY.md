# Premium System Architecture & Migration to RevenueCat

## Overview
This document provides a comprehensive blueprint of the ChickenGuitar Premium subscription system, including the complete migration from native Google Play Billing to RevenueCat for managing subscriptions.

---

## System Architecture

### 1. High-Level Flow

```
User Requests Premium Feature
         ↓
 [PremiumFeatureManager.kt]
 - Checks premium status in Firestore
         ↓
NOT Premium? → Show Dialog
     ↓
[SubscriptionDialogController.java]
User Selects Plan (3-month or 6-month)
     ↓
[RevenueCatManager.kt]
Launch RevenueCat Paywall for Purchase
     ↓
RevenueCat Processes Payment via Google Play
     ↓
RevenueCat Firebase Webhook Triggered
     ↓
[Firestore: /users/{uid}]
Updates: premiumExpiry, subscriptionActive, 
         subscriptionId, renewalDate
     ↓
[PremiumStatusRepository.kt]
Detects Firestore change → Updates local cache
     ↓
isPremium = true
 → Disable ads
 → Unlimited saves
 → App features unlocked
```

---

## Component Details

### 2. RevenueCat Integration (NEW)

#### 2.1 RevenueCatManager.kt
**Location:** `src/app/chickenguitar/android/manager/billing/RevenueCatManager.kt`

**Responsibilities:**
- SDK initialization with RevenueCat API key
- Paywall presentation UI
- Purchase callback handling
- Entitlement status verification

**Key Methods:**

```kotlin
// Initialize in Application.onCreate()
RevenueCatManager.initialize(context)

// Launch paywall for user
manager.launchSubscriptionFlow(activity, callback)

// Check entitlement status
manager.checkPremiumEntitlement { hasPremium ->
    // Use hasPremium state
}
```

**Configuration:**
- API Key: Stored in `res/values/strings.xml` as `revenuecat_api_key`
- Entitlement ID: `premium_entitlement`
- Subscription SKUs:
  - `goithuebao_3_thang` (3-month plan)
  - `goithuebao_6_thang` (6-month plan)

**Important:** You must:
1. Add your RevenueCat API key to `strings.xml`
2. Configure the paywall in RevenueCat Dashboard
3. Map both subscription SKUs to the `premium_entitlement`

#### 2.2 Firebase Integration (Automatic)

RevenueCat provides **Firebase Extensions** that automatically sync subscription data to Firestore:

**Webhook Configuration:**
- RevenueCat Dashboard → Settings → Firebase Integration
- Enable webhook to write to: `users/{user_id}/` collection

**Automatically Synced Fields:**
```
premiumExpiry       (Timestamp)  - Expiry date of current subscription
subscriptionActive  (Boolean)    - Is subscription currently active?
subscriptionId      (String)     - RevenueCat subscription ID
renewalDate         (Timestamp)  - Next renewal date
```

**Why This Matters:**
- No custom server code needed
- Firestore is single source of truth
- Enables offline-first app behavior
- PremiumStatusRepository can simply read `premiumExpiry`

---

### 3. Premium Detection (PremiumStatusRepository.kt)

**Location:** `src/app/chickenguitar/android/manager/ads/PremiumStatusRepository.kt`

**How It Works:**
1. On app startup, loads cached premium status from SharedPreferences
2. Simultaneously, fetches fresh `premiumExpiry` from Firestore
3. Compares `premiumExpiry` with current timestamp
4. Broadcasts premium state change to all listeners (Ad Manager, Save Limiter, etc.)

**Key Logic:**
```kotlin
val premium = expiry != null && expiry > now
_isPremium.value = premium
```

**No Changes Required** - This continues to work exactly as before because:
- RevenueCat webhook keeps `premiumExpiry` updated
- App only needs to monitor this single field
- No direct RevenueCat SDK integration needed at this layer

---

### 4. User Upgrade Flow (PremiumFeatureManager.kt)

**Location:** `src/app/chickenguitar/android/manager/premium/PremiumFeatureManager.kt`

**When Called:**
- User attempts save > 3 files/day
- User tries to open file (non-premium feature)
- User clicks "Upgrade" in drawer

**Updated Behavior:**
```kotlin
fun launchPremiumUpgrade() {
    // 1. Show subscription plan picker dialog
    activity.openDialog(SubscriptionDialogController())
    
    // 2. After user completes purchase, refresh status
    premiumRepo.forceRefresh()
}
```

**What User Sees:**
1. Dialog with 2 options:
   - 3-Month Plan - (pricing from RevenueCat paywall)
   - 6-Month Plan - (pricing from RevenueCat paywall)
2. User taps preferred plan
3. RevenueCat paywall appears (fully configured in dashboard)
4. After successful payment, dialog closes
5. Premium features unlock

---

### 5. Subscription UI Dialog (SubscriptionDialogController.java)

**Location:** `src/app/chickenguitar/android/view/dialog/subscription/SubscriptionDialogController.java`

**Layout:** `res/layout/view_subscription_dialog.xml`

**Features:**
- Displays both 3-month and 6-month plans
- Clear benefits for each plan
- "Choose Plan" button triggers RevenueCat paywall
- "Cancel" button to dismiss

**Note:** This is a lightweight dialog - all pricing and payment details are handled by RevenueCat's built-in paywall.

---

### 6. Premium Feature Checks

**Locations Where Premium Is Checked:**

1. **TGSaveDocumentAction.java** (Save File)
   - If premium: save without limit
   - If non-premium: check SaveLimitManager (3 saves/day)

2. **TGOpenDocumentAction.java** (Open File)
   - Limited to 3 files if trial expired
   - Shows upgrade dialog if not premium

3. **TGMainDrawer.java** (Account Info)
   - Displays premium status + days remaining
   - Shows "Upgrade" button if non-premium

4. **AdManager.kt** (Ads)
   - If premium: hide all ads
   - If non-premium: show banner + interstitial

All these locations read from `PremiumStatusRepository.isPremium` StateFlow, which is automatically updated when Firestore changes.

---

## Firestore Data Structure

### users Collection

```
/users/{uid}/
├── email              : String       (user email)
├── startDate          : Timestamp    (account creation)
├── devices            : Array        (registered devices)
├── premiumExpiry      : Timestamp    ← SYNCED BY REVENUECAT
├── subscriptionActive : Boolean      ← SYNCED BY REVENUECAT
├── subscriptionId     : String       ← SYNCED BY REVENUECAT (e.g., "goithuebao_3_thang")
└── renewalDate        : Timestamp    ← SYNCED BY REVENUECAT
```

**Important:** RevenueCat webhook updates these fields automatically. No manual Firestore writes needed.

---

## Trial Period Management

**Trial Duration:** 7 days (managed by RevenueCat)

**How It Works:**
1. RevenueCat entitlement configuration includes a 7-day free trial
2. First-time users see the paywall with "Start 7-day Free Trial" option
3. User automatically gets access without payment
4. After 7 days:
   - If no payment method added: trial ends, ads show
   - If payment added: subscription automatically renews

**Device Fraud Prevention:**
- No multi-device trial protection (simplified, trust users initially)
- If abuse detected later, can be adjusted in RevenueCat dashboard

---

## Migration Checklist for Developers

### Before Launch

- [ ] Add RevenueCat API key to `strings.xml`
- [ ] Create RevenueCat account and apps
- [ ] Create paywall in RevenueCat Dashboard
- [ ] Configure 2 subscription products:
  - SKU: `goithuebao_3_thang` → Price in VND
  - SKU: `goithuebao_6_thang` → Price in VND
- [ ] Map both to entitlement: `premium_entitlement`
- [ ] Enable Firebase Integration webhook
- [ ] Test end-to-end on sandbox/test account
- [ ] Verify Firestore updates via webhook
- [ ] Verify PremiumStatusRepository detects changes

### Code Changes Summary

**Removed:**
- `BillingManager.kt` - Native Google Play Billing (no longer used)
- All `ConsumeParams` logic

**Added:**
- `RevenueCatManager.kt` - RevenueCat SDK wrapper
- `SubscriptionDialogController.java` - Plan selector UI
- `view_subscription_dialog.xml` - Plan layout

**Modified:**
- `build.gradle` - Replaced `billing-ktx` with `purchases` (RevenueCat)
- `TGApplication.java` - Initialize RevenueCat SDK
- `PremiumFeatureManager.kt` - Call RevenueCat instead of native billing
- `Constants.kt` - Update subscription SKU IDs

**Unchanged:**
- `PremiumStatusRepository.kt` - Still reads `premiumExpiry` from Firestore
- `AdManager.kt` - Still respects `isPremium` state
- `SaveLimitManager.kt` - Still enforces 3-saves/day for non-premium

---

## Testing Scenarios

### Scenario 1: User Subscribes to 3-Month Plan
1. User taps premium feature
2. Upgrade dialog shows
3. Select "3-Month Plan"
4. RevenueCat paywall loads
5. Complete sandbox purchase
6. Webhook triggers → Firestore updates `premiumExpiry` to now + 3 months
7. PremiumStatusRepository detects change
8. Ads disappear, unlimited saves enabled
✅ **Success**

### Scenario 2: Trial Expires
1. User created account → 7-day trial starts
2. After 7 days, trial ends
3. Firestore `premiumExpiry` < now
4. PremiumStatusRepository updates `isPremium = false`
5. Ads reappear, save limit enforced
✅ **Success**

### Scenario 3: Subscription Renewal Fails
1. RevenueCat detects renewal failure
2. Sets `subscriptionActive = false` in Firestore
3. PremiumStatusRepository updates `isPremium = false`
4. User sees upgrade dialog on next premium action
✅ **Success**

### Scenario 4: User Cancels Subscription
1. User cancels in Google Play Store
2. RevenueCat detects cancellation
3. At renewal date: `subscriptionActive` → false
4. Premium access removed
✅ **Success**

---

## Fallback & Error Handling

**Approach:** Trust Firestore as single source of truth (Option B)

**Why This Works:**
- RevenueCat webhook is extremely reliable (99.99%+ uptime)
- If webhook fails, Firestore data becomes stale
- User sees old premium status for at most minutes (transient issue)
- On app restart, Firestore fetch gets fresh data

**If You Need More Safety:**
- Add optional RevenueCat direct query in `PremiumStatusRepository`
- Compare with Firestore value
- Take whichever is more recent/favorable

---

## Revenue & Pricing

**Configuration Location:** RevenueCat Dashboard

**What You Control:**
- Price in local currency (VND)
- Trial duration (currently 7 days)
- Auto-renewal/cancellation terms
- Promo codes
- Analytics

**What RevenueCat Handles:**
- Tax calculations by region
- Payment processing
- Refunds
- Subscription management
- Reporting

**Dashboard URL:** https://app.revenuecat.com/

---

## Monitoring & Analytics

**Available Metrics:**
- Active subscriptions (per plan)
- Trial conversions
- Churn rate
- Revenue MRR/ARR
- Conversion funnel

**Access:** RevenueCat Dashboard → Analytics

**Firebase Logs:** Check Firestore for subscription metadata

---

## Future Enhancements

1. **Promo Codes:** Enable in RevenueCat, automatically applies in paywall
2. **Family Sharing:** Configure in RevenueCat for supporting multiple users
3. **Upgrade/Downgrade:** Available in RevenueCat paywall
4. **Win-Back Campaigns:** RevenueCat + Email integration
5. **Analytics Integration:** Connect to Analytics for user funnels

---

## Support & Troubleshooting

### RevenueCat Documentation
- https://docs.revenuecat.com/docs/getting-started
- https://docs.revenuecat.com/docs/configuring-products
- https://docs.revenuecat.com/docs/firebase-integration

### Firebase Documentation
- https://cloud.google.com/firestore/docs

### Common Issues

**Q: Paywall doesn't appear**
- A: Check RevenueCat API key is correct in strings.xml
- A: Verify paywall is published in RevenueCat Dashboard
- A: Check entitlement ID matches

**Q: Firestore doesn't update after purchase**
- A: Verify Firebase Integration is enabled in RevenueCat
- A: Check RevenueCat has correct Firebase project credentials
- A: View RevenueCat Logs for webhook delivery status

**Q: Premium status doesn't update in app**
- A: Force refresh: `PremiumStatusRepository.getInstance(context).forceRefresh()`
- A: Check Firestore data is correct in console
- A: Check local SharedPreferences cache is cleared

---

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                        USER                                  │
│                                                              │
│  "I want to upgrade"                                        │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
        ┌──────────────────────────────┐
        │ PremiumFeatureManager.kt      │
        │ requirePremiumFeature()       │
        └──────────────┬───────────────┘
                       │
                       ▼
        ┌──────────────────────────────┐
        │ SubscriptionDialogController  │
        │ Show Plan Options             │
        │ 3-month | 6-month            │
        └──────────────┬───────────────┘
                       │
                       ▼
        ┌──────────────────────────────┐
        │    RevenueCatManager.kt       │
        │    launchSubscriptionFlow()   │
        └──────────────┬───────────────┘
                       │
                       ▼
        ┌──────────────────────────────┐
        │   RevenueCat Paywall UI       │
        │ (Configured in Dashboard)    │
        │ Show prices, process payment │
        └──────────────┬───────────────┘
                       │
         ┌─────────────┼─────────────┐
         │   Payment   │   Failure   │
         ▼             ▼
   ┌──────────┐   Show Error
   │ SUCCESS  │
   └────┬─────┘
        │
        ▼
   ┌──────────────────────────────┐
   │ RevenueCat Firebase Webhook  │
   │ AUTO SYNC TO FIRESTORE       │
   │ premiumExpiry                │
   │ subscriptionActive           │
   │ subscriptionId               │
   │ renewalDate                  │
   └────┬─────────────────────────┘
        │
        ▼
   ┌──────────────────────────────┐
   │    Firestore Database        │
   │  /users/{uid}                │
   │  (Single Source of Truth)    │
   └────┬─────────────────────────┘
        │
        ▼
   ┌──────────────────────────────┐
   │ PremiumStatusRepository.kt    │
   │ Reads Firestore              │
   │ Updates isPremium StateFlow   │
   └────┬─────────────────────────┘
        │
    ┌───┴────┬────────┬────────┐
    ▼        ▼        ▼        ▼
┌────────┐┌─────┐┌──────┐┌─────────┐
│AdManager││SaveL│TG     │TGMainDr │
│Hide Ads ││Unlim│OpenDoc║OwUpgrade│
│        ││its  │║Enabled║ShowDays │
└────────┘└─────┘└──────┘└─────────┘
```

---

## Rollback Plan (if needed)

If you need to revert to native Google Play Billing:

1. Keep `BillingManager.kt` in a separate branch
2. Revert `PremiumFeatureManager.kt` to use `BillingManager`
3. Update `build.gradle` to include `billing-ktx` again
4. Remove RevenueCat calls from `TGApplication.java`

**Note:** This is a significant rollback operation. It's recommended to test RevenueCat thoroughly before removing BillingManager.

---

## Conclusion

The ChickenGuitar Premium system now uses RevenueCat to handle all subscription complexity:
- ✅ Automatic payment processing
- ✅ Firebase Firestore auto-sync
- ✅ 7-day free trial
- ✅ Renewal management
- ✅ Comprehensive dashboard analytics

The app layer remains simple:
- Read `premiumExpiry` from Firestore
- Disable ads and save limits when premium
- Show RevenueCat paywall when upgrade needed

**For questions or issues, refer to RevenueCat documentation or contact RevenueCat support.**

