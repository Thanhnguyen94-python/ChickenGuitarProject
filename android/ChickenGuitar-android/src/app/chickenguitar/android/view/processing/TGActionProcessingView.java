package app.chickenguitar.android.view.processing;

import app.chickenguitar.android.R;
import android.app.ProgressDialog;

import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.util.TGException;
import app.chickenguitar.util.TGSynchronizer;

public class TGActionProcessingView {

	private TGActivity activity;
	private ProgressDialog dialog;

	private boolean updating;
	private boolean destroyed;

	public TGActionProcessingView(TGActivity activity){
		this.activity = activity;
	}

	private void createProgressDialog() {
		if(!this.isDestroyed() && !this.isVisible()) {
			this.dialog = new ProgressDialog(this.activity);
			this.dialog.setMessage(this.activity.getString(R.string.processing_message));
			this.dialog.setIndeterminate(true);
			this.dialog.setCancelable(false);
			this.dialog.show();
		}
	}

	private void dismissProgressDialog() {
		if(!this.isDestroyed() && this.isVisible()) {
			this.dialog.dismiss();
			this.dialog = null;
		}
	}

	private void updateProgressDialog(boolean visible) {
		if( visible ) {
			this.createProgressDialog();
		} else {
			this.dismissProgressDialog();
		}
	}

	public void postUpdateProgressDialog(final boolean visible) {
		if(!this.isDestroyed()) {
			this.updating = true;

			TGSynchronizer.getInstance(this.activity.findContext()).executeLater(new Runnable() {
				public void run() throws TGException {
					TGActionProcessingView.this.updateProgressDialog(visible);
					TGActionProcessingView.this.updating = false;
				}
			});
		}
	}

	public void destroy() {
		this.dismissProgressDialog();
		this.destroyed = true;
	}

	public boolean isVisible() {
		return (this.dialog != null);
	}

	public boolean isUpdating() {
		return updating;
	}

	public boolean isDestroyed() {
		return (this.destroyed || this.activity.isDestroyed());
	}
}
