package app.chickenguitar.android.view.dialog.track;

import app.chickenguitar.android.view.dialog.fragment.TGModalFragmentController;

public class TGTrackChannelDialogController extends TGModalFragmentController<TGTrackChannelDialog> {

	@Override
	public TGTrackChannelDialog createNewInstance() {
		return new TGTrackChannelDialog();
	}
}
