package app.chickenguitar.android.action.impl.layout;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;

public class TGSetChordNameEnabledAction extends TGActionBase{

	public static final String NAME = "action.view.layout-set-chord-name-enabled";

	public static final String ATTRIBUTE_SCALE = "scale";

	public TGSetChordNameEnabledAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		TGLayout tgLayout = TGSongViewController.getInstance(getContext()).getLayout();
		tgLayout.setStyle((tgLayout.getStyle() ^ TGLayout.DISPLAY_CHORD_NAME));

		// Update layout and redraw
//		TGEditorManager.getInstance(getContext()).updateSong();
		TGEditorManager.getInstance(getContext()).redraw();
	}
}
