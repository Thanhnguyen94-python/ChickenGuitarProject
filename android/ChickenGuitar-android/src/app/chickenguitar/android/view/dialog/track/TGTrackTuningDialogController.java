package app.chickenguitar.android.view.dialog.track;

import app.chickenguitar.android.view.dialog.fragment.TGModalFragmentController;

public class TGTrackTuningDialogController extends TGModalFragmentController<TGTrackTuningDialog> {

	@Override
	public TGTrackTuningDialog createNewInstance() {
		return new TGTrackTuningDialog();
	}
}
