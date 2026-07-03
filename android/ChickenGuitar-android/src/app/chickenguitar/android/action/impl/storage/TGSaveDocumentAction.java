package app.chickenguitar.android.action.impl.storage;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;
import app.chickenguitar.android.manager.ads.SaveLimitManager;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.storage.TGStorageManager;
import app.chickenguitar.util.TGContext;
import android.widget.Toast;

public class TGSaveDocumentAction extends TGActionBase {

	public static final String NAME = "action.storage.save-document";

	public TGSaveDocumentAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
		if (activity == null) return;

		PremiumStatusRepository premiumRepo = PremiumStatusRepository.getInstance(activity);
		SaveLimitManager saveLimit = SaveLimitManager.getInstance(activity);

		// Chi goi da mua moi duoc mo khoa gioi han luu file.
		if (premiumRepo.isPremiumPurchased().getValue()) {
			TGStorageManager.getInstance(this.getContext()).saveDocument();
			return;
		}

		// Non-Premium: kiểm tra giới hạn ngày
		if (!saveLimit.canSaveNonPremium()) {
			activity.runOnUiThread(() -> {
				new androidx.appcompat.app.AlertDialog.Builder(activity)
						.setTitle(activity.getString(R.string.save_limit_title))
						.setMessage(activity.getString(R.string.save_limit_message, 3)) // 3 là số lần giới hạn
						.setPositiveButton(activity.getString(R.string.save_limit_upgrade_button), (d, w) -> {
							new app.chickenguitar.android.manager.premium.PremiumFeatureManager(activity)
									.launchPremiumUpgrade(null);
						})
						.setNegativeButton(activity.getString(R.string.save_limit_later_button), null)
						.show();
			});
			return;
		}

		// Thực hiện lưu (giả sử thành công ngay, vì saveDocument trả về void)
		TGStorageManager.getInstance(this.getContext()).saveDocument();

		// Tăng bộ đếm và hiển thị interstitial
		saveLimit.incrementSaveCount();
		activity.runOnUiThread(() -> {
			AdManager.getInstance(activity).showInterstitialIfAvailable(activity, (Runnable) null);
		});
	}
}