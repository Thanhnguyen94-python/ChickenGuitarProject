package app.chickenguitar.android.action.impl.layout;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;

public class TGSetScoreEnabledAction extends TGActionBase{

	public static final String NAME = "action.view.layout-set-score-enabled";

	public static final String ATTRIBUTE_SCALE = "scale";

	public TGSetScoreEnabledAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		TGLayout tgLayout = TGSongViewController.getInstance(getContext()).getLayout();
		tgLayout.setStyle((tgLayout.getStyle() ^ TGLayout.DISPLAY_SCORE));
		if((tgLayout.getStyle() & TGLayout.DISPLAY_TABLATURE) == 0 && (tgLayout.getStyle() & TGLayout.DISPLAY_SCORE) == 0 ){
			tgLayout.setStyle( ( tgLayout.getStyle() ^ TGLayout.DISPLAY_TABLATURE) );
		}

		// Update layout and request redraw so view is refreshed immediately
//		TGEditorManager.getInstance(getContext()).updateSong();
		TGEditorManager.getInstance(getContext()).redraw();
	}
}
