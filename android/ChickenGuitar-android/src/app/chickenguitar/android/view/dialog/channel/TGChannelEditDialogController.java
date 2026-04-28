package app.chickenguitar.android.view.dialog.channel;

import app.chickenguitar.android.view.dialog.fragment.TGModalFragmentController;

public class TGChannelEditDialogController extends TGModalFragmentController<TGChannelEditDialog> {

	public TGChannelEditDialogController() {
		super();
	}

	@Override
	public TGChannelEditDialog createNewInstance() {
		return new TGChannelEditDialog();
	}
}
