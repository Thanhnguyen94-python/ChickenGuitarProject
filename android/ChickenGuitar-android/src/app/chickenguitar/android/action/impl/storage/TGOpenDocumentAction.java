package app.chickenguitar.android.action.impl.storage;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.storage.TGStorageManager;
import app.chickenguitar.util.TGContext;

public class TGOpenDocumentAction extends TGActionBase {

	public static final String NAME = "action.storage.open-document";

	public TGOpenDocumentAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		final TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
		if (activity == null) return;

		// Mo file la viec ai cung duoc lam, khong hoi gi. Thu phan biet free va
		// tra tien van la gioi han 3 lan luu/ngay (xem SaveLimitManager).
		//
		// Van giu loi goi showInterstitialIfAvailable de ban sau bat quang cao
		// lai thi co cho chen; khi quang cao dang tat thi ham do goi onDismissed
		// ngay nen file mo tuc thi.
		AdManager.getInstance(activity).showInterstitialIfAvailable(activity, () -> {
			TGStorageManager.getInstance(TGOpenDocumentAction.this.getContext()).openDocument();
		});
	}
}
