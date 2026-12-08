package app.chickenguitar.android.view.dialog.subscription;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.annotation.NonNull;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.manager.billing.RevenueCatManager;
import app.chickenguitar.android.util.constants.Constants;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;

import com.revenuecat.purchases.Offering;
import com.revenuecat.purchases.Offerings;
import com.revenuecat.purchases.Package;
import com.revenuecat.purchases.Purchases;
import com.revenuecat.purchases.PurchasesError;
import com.revenuecat.purchases.interfaces.ReceiveOfferingsCallback;
import com.revenuecat.purchases.models.Price;
import com.revenuecat.purchases.models.StoreProduct;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Dialog controller for displaying subscription plan options
 * Fetches real pricing from RevenueCat and displays it with local currency formatting
 * 
 * Users can choose between:
 * - 3-month plan (goithuebao_3_thang)
 * - 6-month plan (goithuebao_6_thang) - highlighted with SAVE 20% badge
 *
 * When a plan is selected, RevenueCat paywall is presented
 */
public class SubscriptionDialogController implements TGDialogController {

    private static final String TAG = "SubscriptionDialog";

    @Override
    public void showDialog(@NonNull final TGActivity activity, @NonNull final TGDialogContext context) {
        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.view_subscription_dialog, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(activity.getString(R.string.subscription_dialog_title))
                .setView(view);

        final AlertDialog dialog = builder.create();

        // Apply custom theme if available
        if (activity.getTheme() != null) {
            try {
                dialog.getWindow().setBackgroundDrawable(
                        activity.getDrawable(R.drawable.dialog_bg_rounded)
                );
            } catch (Exception e) {
                Log.w(TAG, "Could not apply background drawable");
            }
        }

        // Get button and price text view references
        Button btn3Month = view.findViewById(R.id.btn_3_month);
        Button btn6Month = view.findViewById(R.id.btn_6_month);
        Button btnCancel = view.findViewById(R.id.btn_cancel);
        
        TextView price3Month = view.findViewById(R.id.price_3_month);
        TextView pricePerMonth3 = view.findViewById(R.id.price_per_month_3);
        
        TextView price6Month = view.findViewById(R.id.price_6_month);
        TextView pricePerMonth6 = view.findViewById(R.id.price_per_month_6);

        final RevenueCatManager revenueCatManager = RevenueCatManager.getInstance(activity);

        // Fetch pricing from RevenueCat and update UI
        fetchAndDisplayPricing(price3Month, pricePerMonth3, price6Month, pricePerMonth6);

        btn3Month.setOnClickListener(v -> {
            dialog.dismiss();
            launchSubscriptionFlow(activity, revenueCatManager, Constants.PRODUCT_PREMIUM_3_MONTH);
        });

        btn6Month.setOnClickListener(v -> {
            dialog.dismiss();
            launchSubscriptionFlow(activity, revenueCatManager, Constants.PRODUCT_PREMIUM_6_MONTH);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // BAY: openDialog() da TAT thanh cong cu (setAppBarInteraction(false)) truoc
        // khi hop thoai nay mo. Neu khong co dong duoi day thi MOI loi thoat - bam
        // ra ngoai, nut Huy, nut Quay lai, hay chon goi roi sang man mua - de nut ba
        // gach chet vinh vien, phai tat app moi mo lai duoc ngan keo.
        dialog.setOnDismissListener(d -> activity.resetDialogState());

        dialog.show();
        TGDialogUIUtils.applyStandardSize(activity, dialog);

    }

    /**
     * Fetch pricing from RevenueCat offerings (callback-based) and
     * display with local currency formatting.
     * RevenueCat delivers the callback on the main thread automatically.
     */
    private void fetchAndDisplayPricing(TextView price3Month,
                                       TextView pricePerMonth3,
                                       TextView price6Month,
                                       TextView pricePerMonth6) {

        Purchases.getSharedInstance().getOfferings(new ReceiveOfferingsCallback() {
            @Override
            public void onReceived(@NonNull Offerings offerings) {
                Offering offering = offerings.getCurrent();

                if (offering == null) {
                    Log.w(TAG, "No current offering found in RevenueCat");
                    updateUIOnMainThread(price3Month, price3Month.getContext().getString(R.string.subscription_contact_support), pricePerMonth3, "");
                    updateUIOnMainThread(price6Month, price6Month.getContext().getString(R.string.subscription_contact_support), pricePerMonth6, "");
                    return;
                }

                Log.d(TAG, "Current offering ID: " + offering.getIdentifier());

                // offering.getPackage(id) matches by RevenueCat Package IDENTIFIER (e.g. "$rc_three_month"),
                // NOT by Google Play Product ID. We iterate and compare product.getId() instead.
                Package pkg3Month = null;
                Package pkg6Month = null;
                for (Package pkg : offering.getAvailablePackages()) {
                    String pid = pkg.getProduct().getId();
                    if (Constants.PRODUCT_PREMIUM_3_MONTH.equals(pid)) {
                        pkg3Month = pkg;
                    } else if (Constants.PRODUCT_PREMIUM_6_MONTH.equals(pid)) {
                        pkg6Month = pkg;
                    }
                }
                if (pkg3Month == null) Log.w(TAG, "Product not matched: " + Constants.PRODUCT_PREMIUM_3_MONTH);
                if (pkg6Month == null) Log.w(TAG, "Product not matched: " + Constants.PRODUCT_PREMIUM_6_MONTH);

                // Process 3-month plan
                if (pkg3Month != null && pkg3Month.getProduct() != null) {
                    StoreProduct product3 = pkg3Month.getProduct();
                    Price price3 = product3.getPrice();
                    // price3.getFormatted() → "$5.00", price3.getAmountMicros() / 1_000_000.0 → 5.0
                    String priceString = price3.getFormatted();
                    String periodText = price3Month.getContext().getString(R.string.subscription_period_3_months_format, priceString);
                    double monthlyPrice3 = price3.getAmountMicros() / 1_000_000.0 / 3.0;
                    String monthlyString = pricePerMonth3.getContext().getString(R.string.subscription_monthly_price_format,
                            formatCurrency(monthlyPrice3, price3.getCurrencyCode()));
                    Log.d(TAG, "3-Month - Total: " + priceString + ", Monthly: " + monthlyString);
                    updateUIOnMainThread(price3Month, periodText, pricePerMonth3, monthlyString);
                } else {
                    updateUIOnMainThread(price3Month, price3Month.getContext().getString(R.string.subscription_not_available), pricePerMonth3, "");
                }

                // Process 6-month plan
                if (pkg6Month != null && pkg6Month.getProduct() != null) {
                    StoreProduct product6 = pkg6Month.getProduct();
                    Price price6 = product6.getPrice();
                    String priceString = price6.getFormatted();
                    String periodText = price6Month.getContext().getString(R.string.subscription_period_6_months_format, priceString);
                    double monthlyPrice6 = price6.getAmountMicros() / 1_000_000.0 / 6.0;
                    String monthlyString = pricePerMonth6.getContext().getString(R.string.subscription_monthly_price_format,
                            formatCurrency(monthlyPrice6, price6.getCurrencyCode()));
                    Log.d(TAG, "6-Month - Total: " + priceString + ", Monthly: " + monthlyString);
                    updateUIOnMainThread(price6Month, periodText, pricePerMonth6, monthlyString);
                } else {
                    updateUIOnMainThread(price6Month, price6Month.getContext().getString(R.string.subscription_not_available), pricePerMonth6, "");
                }
            }

            @Override
            public void onError(@NonNull PurchasesError error) {
                Log.e(TAG, "Error fetching offerings: " + error.getMessage());
                updateUIOnMainThread(price3Month, price3Month.getContext().getString(R.string.subscription_contact_support), pricePerMonth3, "");
                updateUIOnMainThread(price6Month, price6Month.getContext().getString(R.string.subscription_contact_support), pricePerMonth6, "");
            }
        });
    }

    /**
     * Update UI elements on the main thread safely
     */
    private void updateUIOnMainThread(TextView priceView, String price, 
                                     TextView perMonthView, String perMonth) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                if (priceView != null) {
                    priceView.setText(price);
                }
                if (perMonthView != null) {
                    perMonthView.setText(perMonth);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error updating UI", e);
            }
        });
    }

    /**
     * Format a price amount to local currency string
     * Example: 1.66 USD → "$1.66" or "1,66 USD"
     */
    private String formatCurrency(double amount, String currencyCode) {
        try {
            Locale locale = Locale.getDefault();
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(locale);
            return currencyFormat.format(amount);
        } catch (Exception e) {
            Log.w(TAG, "Error formatting currency, using fallback");
            // Fallback: simple format
            return String.format("%.2f %s", amount, currencyCode);
        }
    }

    /**
     * Launch the Google Play purchase sheet for the selected [productId].
     */
    private void launchSubscriptionFlow(TGActivity activity, RevenueCatManager manager, String productId) {

        final RevenueCatManager.SubscriptionCallback callback = new RevenueCatManager.SubscriptionCallback() {
            @Override
            public void onPurchaseSuccess(String productId) {
                activity.runOnUiThread(() -> {
                    Toast.makeText(
                            activity,
                            activity.getString(R.string.premium_welcome_toast),
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }

            @Override
            public void onPurchaseError(String error) {
                activity.runOnUiThread(() -> {
                    Toast.makeText(
                            activity,
                            activity.getString(R.string.premium_purchase_error, error),
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }

            @Override
            public void onPaywallDismissed() {
                // User cancelled - do nothing
                Log.i(TAG, "Paywall dismissed by user");
            }
        };

        manager.launchSubscriptionFlow(activity, productId, callback);
    }
}

