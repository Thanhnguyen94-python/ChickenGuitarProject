package app.chickenguitar.android.view.dialog.info;

import android.os.Bundle;

import app.chickenguitar.android.R;
import app.chickenguitar.android.view.dialog.fragment.TGModalFragment;

public class TGShortcutsHelpDialog extends TGModalFragment {

	public TGShortcutsHelpDialog() {
		super(R.layout.view_shortcuts_help_dialog);
	}

	@Override
	public void onPostCreate(Bundle savedInstanceState) {
		this.createActionBar(false, false, R.string.shortcuts_help_title);
	}
}
