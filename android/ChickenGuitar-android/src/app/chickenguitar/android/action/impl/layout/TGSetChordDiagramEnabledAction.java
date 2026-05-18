package app.chickenguitar.android.action.impl.layout;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;

public class TGSetChordDiagramEnabledAction extends TGActionBase{

	public static final String NAME = "action.view.layout-set-chord-diagram-enabled";

	public static final String ATTRIBUTE_SCALE = "scale";

	public TGSetChordDiagramEnabledAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		TGLayout tgLayout = TGSongViewController.getInstance(getContext()).getLayout();
		tgLayout.setStyle((tgLayout.getStyle() ^ TGLayout.DISPLAY_CHORD_DIAGRAM));

		// Update layout and redraw
//		TGEditorManager.getInstance(getContext()).updateSong();
		TGEditorManager.getInstance(getContext()).redraw();
	}
}
