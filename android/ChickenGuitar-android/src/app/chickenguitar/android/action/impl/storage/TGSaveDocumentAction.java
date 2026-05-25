package app.chickenguitar.android.action.impl.storage;

import app.chickenguitar.action.TGActionContext;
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

		// Premium: lưu thẳng, không giới hạn, không quảng cáo
		if (premiumRepo.isPremium().getValue()) {
			TGStorageManager.getInstance(this.getContext()).saveDocument();
			return;
		}

		// Non-Premium: kiểm tra giới hạn ngày
		if (!saveLimit.canSaveNonPremium()) {
			activity.runOnUiThread(() -> {
				new androidx.appcompat.app.AlertDialog.Builder(activity)
						.setTitle("Hết lượt lưu trong ngày")
						.setMessage("Bạn chỉ được lưu tối đa 3 lần mỗi ngày. Hãy nâng cấp Premium để lưu không giới hạn.")
						.setPositiveButton("Nâng cấp", (d, w) -> {
							new app.chickenguitar.android.manager.premium.PremiumFeatureManager(activity)
									.launchPremiumUpgrade(null);
						})
						.setNegativeButton("Để sau", null)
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