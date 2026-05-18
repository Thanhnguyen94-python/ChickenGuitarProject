package app.chickenguitar.android.action.impl.storage;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.manager.premium.PremiumFeatureManager;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.storage.TGStorageManager;
import app.chickenguitar.util.TGContext;

public class TGStorageLoadSettingsAction extends TGActionBase {

	public static final String NAME = "action.storage.load-settings";

	public TGStorageLoadSettingsAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
		if (activity == null) return;

		PremiumFeatureManager premium = new PremiumFeatureManager(activity);
		premium.requirePremiumFeature("LoadSettings", (Runnable) () -> {
			TGStorageManager.getInstance(getContext()).loadSettings();
		});
	}
}