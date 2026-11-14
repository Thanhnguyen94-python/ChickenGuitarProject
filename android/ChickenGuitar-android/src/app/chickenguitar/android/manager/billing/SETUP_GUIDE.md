# RevenueCat Setup Guide - Quick Start

> This guide covers the steps needed to activate the migrated RevenueCat subscription system.

## Step 1: Create RevenueCat Account & Project

1. Go to https://www.revenuecat.com/
2. Sign up or login
3. Create a new project named "ChickenGuitar"
4. Platform: Android
5. Copy your **API Key** (you'll need this in Step 3)

## Step 2: Create Google Play App Linking

1. In RevenueCat Dashboard → Settings → API Keys
2. Paste your Google Play Service Account JSON key
3. Select your app package: `com.jay.chickenguitar`

## Step 3: Add RevenueCat API Key to Strings

Edit: `res/values/strings.xml`

```xml
<string name="revenuecat_api_key">your_actual_api_key_from_step_1</string>
```

Replace `YOUR_REVENUECAT_API_KEY_HERE` with your real API key.

## Step 4: Configure Subscription Products in RevenueCat

In RevenueCat Dashboard → Products:

### Product 1: 3-Month Plan
- **Display Name:** 3-Month Premium
- **Product ID:** `goithuebao_3_thang`
- **Type:** Subscription
- **Duration:** 3 months (recurring)

### Product 2: 6-Month Plan
- **Display Name:** 6-Month Premium
- **Product ID:** `goithuebao_6_thang`
- **Type:** Subscription
- **Duration:** 6 months (recurring)

**Make sure these IDs match exactly with Constants.kt:**
```kotlin
const val PRODUCT_PREMIUM_3_MONTH = "goithuebao_3_thang"
const val PRODUCT_PREMIUM_6_MONTH = "goithuebao_6_thang"
```

## Step 5: Create Entitlement

In RevenueCat Dashboard → Entitlements:

- **Display Name:** Premium
- **Identifier:** `premium_entitlement`
- **Products:** Link both 3-month and 6-month subscriptions

## Step 6: Configure Trial Period

1. Go to each subscription product
2. Set **Free Trial Period:** 7 days
3. Save

## Step 7: Create & Publish Paywall

In RevRevenue Dashboard → Paywalls:

1. Click "Create New Paywall"
2. Name: "Premium Paywall"
3. Add both products (3-month and 6-month)
4. Design the UI (RevenueCat provides templates)
5. Configure trial offer visibility
6. **Publish** the paywall

## Step 8: Setup Firebase Integration

### 8a. Create Firebase Project (if not already created)

1. Go to Firebase Console
2. Create new project or select existing
3. Add Android app: `com.jay.chickenguitar`
4. Download `google-services.json` to `apk/`

### 8b. Enable RevenueCat Firebase Extension

In Firebase Console:

1. Extensions → RevenueCat
2. Select your project
3. Click "Install"
4. Configure:
   - **Firestore Collection:** `users`
   - **Webhook Enabled:** Yes

This webhook automatically syncs:
- `premiumExpiry` (from subscription expiry)
- `subscriptionActive` (boolean)
- `subscriptionId` (plan identifier)
- `renewalDate` (next billing date)

## Step 9: Build & Test

### Build the APK

```bash
cd D:\01_PROJECTS\ChickenGuitar\app\android\build-scripts\chickenguitar-android
gradlew build
```

### Test on Physical Device

1. Install app
2. Login
3. Tap any premium feature
4. Click "Upgrade"
5. Select a plan
6. In RevenueCat paywall: Use test payment method
7. After successful purchase:
   - Dialog closes
   - Firestore immediately updates (watch Firebase console)
   - Ads should disappear
   - Premium status should show in drawer

### Verify Firestore Updates

Open Firebase Console → Firestore → users collection:
```json
{
  email: "your-email@gmail.com",
  premiumExpiry: Timestamp (now + 3 months),
  subscriptionActive: true,
  subscriptionId: "goithuebao_3_thang",
  renewalDate: Timestamp (billing cycle)
}
```

## Step 10: Production Deployment

Before publishing to Google Play Store:

- [ ] Use production Google Play credentials (not sandbox)
- [ ] Test with real payment method in RevenueCat sandbox mode
- [ ] Verify all three plan options work
- [ ] Confirm Firestore updates via webhook
- [ ] Test ad removal after purchase
- [ ] Test trial period behavior
- [ ] Set production prices in RevenueCat

## Troubleshooting

### Issue: Paywall doesn't appear

**Solution:**
1. Check API key in strings.xml
2. Verify paywall is published in RevenueCat Dashboard
3. Verify entitlement ID is correct

### Issue: Firestore doesn't update

**Solution:**
1. Check Firebase Extension is installed
2. View Firebase Extension logs for errors
3. In RevenueCat Dashboard → Webhooks, check delivery status
4. Manually test webhook in RevenueCat → Advanced → Test Webhook

### Issue: Premium status not updating

**Solution:**
1. Force refresh: Restart app or call `forceRefresh()`
2. Check Firestore data in Firebase Console
3. Check SharedPreferences cache: `premium_cache`

## Files Modified/Created

**Created:**
- `RevenueCatManager.kt` - RevenueCat SDK wrapper
- `SubscriptionDialogController.java` - Plan selector UI
- `view_subscription_dialog.xml` - Dialog layout
- `subscription_card_bg.xml` - Card styling
- `button_primary_bg.xml` - Button styling
- `PREMIUM_MIGRATION_SUMMARY.md` - Architecture docs

**Modified:**
- `build.gradle` - Added RevenueCat SDK
- `TGApplication.java` - Initialize RevenueCat
- `PremiumFeatureManager.kt` - Use RevenueCat
- `Constants.kt` - New subscription SKUs

**Removed (Can Delete):**
- `BillingManager.kt` - No longer used

## Production Checklist

- [ ] RevenueCat API key added
- [ ] Subscription products created
- [ ] Entitlements configured
- [ ] Paywall published
- [ ] Firebase Extension enabled
- [ ] Prices set for target markets
- [ ] Trial period verified
- [ ] End-to-end test completed
- [ ] Team documented on new process
- [ ] Support team aware of RevenueCat dashboard location

## Links

- RevenueCat Dashboard: https://app.revenuecat.com/
- Firebase Console: https://console.firebase.google.com/
- RevenueCat Docs: https://docs.revenuecat.com/
- Android Docs: https://developer.android.com/

## Support

**RevenueCat Issues:**
- Contact: support@revenuecat.com
- Docs: https://docs.revenuecat.com/

**ChickenGuitar Specific:**
- See `PREMIUM_MIGRATION_SUMMARY.md` for architecture details
- Check code comments in `RevenueCatManager.kt`

---

**Next Steps:** Follow the steps above, then test end-to-end before publishing to production.

