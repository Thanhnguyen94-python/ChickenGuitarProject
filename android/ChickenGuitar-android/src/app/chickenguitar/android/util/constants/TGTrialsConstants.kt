package app.chickenguitar.android.util.constants

object Constants {
    const val PREMIUM_TRIAL_DAYS = 7L   // Số ngày dùng thử (managed by RevenueCat entitlement)

    // RevenueCat Subscription SKUs
//    const val PRODUCT_PREMIUM_3_MONTH = "goithuebao_3_thang"    // 3-month subscription
//    const val PRODUCT_PREMIUM_6_MONTH = "goithuebao_6_thang"    // 6-month subscription
    const val PRODUCT_PREMIUM_3_MONTH = "goithuebao_3_thang:premium-3m-auto"
    const val PRODUCT_PREMIUM_6_MONTH = "goithuebao_6_thang:premium-6m-auto"

    // RevenueCat Entitlement ID (maps to subscriptions)
    const val ENTITLEMENT_PREMIUM = "premium_entitlement"
}