# RevenueCat Integration Checklist

## Pre-Implementation Verification

Use this checklist to verify all migration changes have been applied correctly.

---

## ✅ Code Changes Verification

### Dependencies
- [ ] `build.gradle` - RevenueCat SDK added (`purchases:7.11.1`)
- [ ] `build.gradle` - Google Play Billing removed (no `billing-ktx`)
- [ ] Build successful: `gradlew build`

### New Files Created
- [ ] `RevenueCatManager.kt` exists
- [ ] `SubscriptionDialogController.java` exists  
- [ ] `view_subscription_dialog.xml` exists
- [ ] All drawable files created (4 files)
- [ ] Documentation files created (3 files)

### File Modifications
- [ ] `TGApplication.java` - RevenueCatManager.initialize() added
- [ ] `PremiumFeatureManager.kt` - Uses SubscriptionDialogController
- [ ] `Constants.kt` - New SKUs: goithuebao_3_thang, goithuebao_6_thang
- [ ] `strings.xml` - Subscription strings added (both EN & VI)

### Optional Cleanup
- [ ] Verify `BillingManager.kt` is not imported anywhere else
- [ ] Keep `BillingManager.kt` in git history for rollback
- [ ] Delete or archive `BillingManager.kt` after testing

---

## 🔧 RevenueCat Configuration

### 1. RevenueCat Account Setup
- [ ] Create account at https://www.revenuecat.com/
- [ ] Create project named "ChickenGuitar"
- [ ] Select Android platform
- [ ] Copy API key from Dashboard

### 2. Add API Key to App
- [ ] Open `res/values/strings.xml`
- [ ] Find: `<string name="revenuecat_api_key">`
- [ ] Replace value with actual API key from RevenueCat Dashboard

### 3. Create Subscription Products
In RevenueCat Dashboard → Products:

**Product 1: 3-Month**
- [ ] Display Name: "3-Month Premium"
- [ ] Product ID: `goithuebao_3_thang`
- [ ] Type: Subscription
- [ ] Duration: 3 months
- [ ] Set price (e.g., 49,000 VND)

**Product 2: 6-Month**
- [ ] Display Name: "6-Month Premium"
- [ ] Product ID: `goithuebao_6_thang`
- [ ] Type: Subscription
- [ ] Duration: 6 months
- [ ] Set price (e.g., 79,000 VND)

### 4. Create Entitlement
In RevenueCat Dashboard → Entitlements:

- [ ] Click "Create Entitlement"
- [ ] Display Name: "Premium"
- [ ] Identifier: `premium_entitlement`
- [ ] Add products: Select both 3-month and 6-month
- [ ] Save

### 5. Configure Trial Period
For each subscription product:

- [ ] Select subscription
- [ ] Free Trial Period: 7 days
- [ ] Save

### 6. Create & Publish Paywall
In RevenueCat Dashboard → Paywalls:

- [ ] Click "Create New Paywall"
- [ ] Name: "Premium Paywall"
- [ ] Add entitlement: `premium_entitlement`
- [ ] Select both products from the entitlement
- [ ] Design UI (use provided templates)
- [ ] Enable trial offer visibility
- [ ] **Publish** the paywall

---

## 🔐 Google Play Integration

### In RevenueCat Dashboard:
- [ ] Go to Settings → API Keys
- [ ] Google Play Credentials: Upload service account JSON
- [ ] Test connection

### In Google Play Console:
- [ ] Ensure both subscription SKUs exist
- [ ] Each SKU shows correct product ID
- [ ] Pricing configured for target regions
- [ ] Products marked as "Active"

---

## 🔥 Firebase Integration

### Step 1: Create Firebase Project (if needed)
- [ ] Go to https://firebase.google.com/
- [ ] Create new project: "chickenguitar"
- [ ] Add Android app: `com.jay.chickenguitar`
- [ ] Download `google-services.json`
- [ ] Place in `apk/` directory

### Step 2: Enable RevenueCat Firebase Extension
In Firebase Console:

1. Navigate to Extensions
2. Search for "RevenueCat"
3. Click Install
4. Configure:
   - [ ] **Firestore Collection Path:** `users`
   - [ ] **Webhook User ID Field:** (leave default)
   - [ ] **Enable Webhook:** Yes
5. Click Install

### Step 3: Verify Firebase Integration
In RevenueCat Dashboard:

- [ ] Settings → Firebase Integration: Check "Enabled"
- [ ] Verify Firestore database selected
- [ ] Test webhook delivery (in dashboard)

---

## 🧪 Testing Checklist

### Phase 1: Build & Install
- [ ] Build APK successfully: `gradlew build`
- [ ] Sign APK for testing
- [ ] Install on physical Android device
- [ ] App launches without errors
- [ ] No RevenueCat initialization errors in logcat

### Phase 2: Paywall Testing
- [ ] User logs in
- [ ] Select any premium feature → Dialog appears
- [ ] Dialog shows "Choose Your Plan"
- [ ] Both "3-Month" and "6-Month" options visible
- [ ] Click "Choose Plan" → RevenueCat paywall loads
- [ ] Paywall shows pricing correctly
- [ ] Trial offer displayed (if configured)

### Phase 3: Purchase Flow
Using Google Play Sandbox Account:

- [ ] Add sandbox test account in Google Play Console
- [ ] Install app on test device
- [ ] Select "3-Month Plan"
- [ ] Complete mock purchase
- [ ] Purchase succeeds without errors
- [ ] Dialog closes automatically

### Phase 4: Firestore Verification
In Firebase Console → Firestore:

- [ ] Navigate to `users/{testUserID}`
- [ ] Verify `premiumExpiry` field exists
- [ ] Verify `premiumExpiry` > current time
- [ ] Verify `subscriptionActive: true`
- [ ] Verify `subscriptionId: "goithuebao_3_thang"`
- [ ] Verify `renewalDate` set correctly

**Note:** May take 30-60 seconds for webhook to update Firestore.

### Phase 5: App Functionality
After purchase:

- [ ] Open file save dialog
- [ ] Save limit message **should NOT appear**
- [ ] Ads **should be hidden**
- [ ] Main drawer shows "Premium" status
- [ ] Premium days countdown shows

### Phase 6: Cancellation Flow
- [ ] Open Google Play Store on device
- [ ] Account → Subscriptions → Select subscription
- [ ] Click "Cancel Subscription"
- [ ] Confirm cancellation
- [ ] Check Firestore in Firebase Console
- [ ] Verify `subscriptionActive` becomes `false`
- [ ] Close and reopen app
- [ ] Verify ads **reappear**
- [ ] Verify save limit **re-enforced**

---

## 🚀 Production Readiness

### Final Checks Before Google Play Submission
- [ ] All tests in "Testing Checklist" passed
- [ ] API key is production RevenueCat key (not sandbox)
- [ ] Prices set for all target markets
- [ ] Trial period configured (7 days)
- [ ] Paywall published (not in draft)
- [ ] Firebase webhook working reliably
- [ ] No errors in logcat logs
- [ ] No data privacy issues (log sensitive data)
- [ ] Terms & Conditions updated (mention auto-renewal)

### Google Play Store Requirements
- [ ] Subscription billing properly disclosed
- [ ] Auto-renewal terms visible during purchase
- [ ] Cancellation instructions clear
- [ ] Privacy policy updated
- [ ] Accurate SKU descriptions on Store Listing

---

## 📱 Device Testing Scenarios

Test on various devices/OS versions:

### Android 8.0 (API 26)
- [ ] RevenueCat initializes
- [ ] Paywall loads
- [ ] Purchase completed

### Android 10+ (API 29+)
- [ ] RevenueCat initializes
- [ ] Paywall loads
- [ ] Purchase completed

### Different Locales
- [ ] English: Paywall shows English text
- [ ] Vietnamese: Paywall shows Vietnamese pricing
- [ ] Other: Check for character encoding issues

---

## 🔍 Network & Safety

- [ ] Install on device with 3G/4G only (no WiFi)
  - [ ] Paywall loads
  - [ ] Purchase completes
- [ ] Install on device with WiFi only
  - [ ] Paywall loads
  - [ ] Purchase completes
- [ ] Toggle network while in paywall
  - [ ] Error handled gracefully
  - [ ] Can retry
- [ ] Background app refresh
  - [ ] RevenueCat catches renewal events

---

## 📊 Analytics & Monitoring

### Set up monitoring for:
- [ ] RevenueCat Dashboard - Active subscribers count
- [ ] RevenueCat Dashboard - Trial conversion rate
- [ ] RevenueCat Dashboard - Churn rate
- [ ] Firebase Firestore - Document size & read count
- [ ] App Logs - Any RevenueCat errors
- [ ] Google Play Console - Subscription revenue

---

## 🆘 Troubleshooting Verification

Can you diagnose these issues?

- [ ] Paywall doesn't appear → Check API key in strings.xml
- [ ] Firestore doesn't update → Check Firebase Extension status
- [ ] Premium status incorrect → Check Firestore data directly
- [ ] Purchase hangs → Check network; try again
- [ ] High logcat errors → Check SDK version compatibility

---

## 📝 Documentation Checklist

- [ ] Read `PREMIUM_MIGRATION_SUMMARY.md` - Understand architecture
- [ ] Read `SETUP_GUIDE.md` - Follow setup steps
- [ ] Read `MIGRATION_REPORT.md` - Know what changed
- [ ] Share documentation with team
- [ ] Team trained on RevenueCat Dashboard
- [ ] Support team knows how to handle refunds

---

## ✨ Final Sign-Off

- [ ] All verification items checked ✅
- [ ] All configuration items checked ✅
- [ ] All testing items checked ✅
- [ ] All readiness items checked ✅
- [ ] **Ready for production deployment** ✅

---

## 📋 Next Steps After Sign-Off

1. Build production APK
2. Submit to Google Play Store (Beta first recommended)
3. Monitor for errors in first 24 hours
4. Celebrate! 🎉

---

## 📞 Support Contacts

**If Paywall Issues:**
- RevenueCat Support: https://support.revenuecat.com/

**If Firebase Issues:**
- Firebase Support: https://firebase.google.com/support

**If Google Play Issues:**
- Google Play Support: https://support.google.com/googleplay

---

**Checklist Version:** 1.0  
**Last Updated:** July 1, 2026  
**Status:** Ready for Use

