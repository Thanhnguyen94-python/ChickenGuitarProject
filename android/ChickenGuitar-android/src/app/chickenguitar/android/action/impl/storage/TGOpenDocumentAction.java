package app.chickenguitar.android.action.impl.storage;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.storage.TGStorageManager;
import app.chickenguitar.util.TGContext;
import androidx.appcompat.app.AlertDialog;

public class TGOpenDocumentAction extends TGActionBase {

	public static final String NAME = "action.storage.open-document";

	public TGOpenDocumentAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		final TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
		if (activity == null) return;

		PremiumStatusRepository premiumRepo = PremiumStatusRepository.getInstance(activity);

		// Premium: mở thẳng
		if (premiumRepo.isPremium().getValue()) {
			TGStorageManager.getInstance(this.getContext()).openDocument();
			return;
		}

		// Non-Premium
		activity.runOnUiThread(() -> {
			AlertDialog.Builder builder = new AlertDialog.Builder(activity)
					.setTitle(activity.getString(R.string.premium_feature_title))
					.setMessage(activity.getString(R.string.premium_feature_message, "Mở sheet nhạc"))
					.setPositiveButton(activity.getString(R.string.premium_upgrade_button),
							(dialog, which) -> {
								new app.chickenguitar.android.manager.premium.PremiumFeatureManager(activity)
										.launchPremiumUpgrade(null);
							})
					.setNegativeButton(activity.getString(R.string.premium_later_button),
							(dialog, which) -> {
								// Gọi overload mới với Runnable
								AdManager.getInstance(activity).showInterstitialIfAvailable(activity, () -> {
									TGStorageManager.getInstance(TGOpenDocumentAction.this.getContext()).openDocument();
								});
							});
			builder.show();
		});
	}
}