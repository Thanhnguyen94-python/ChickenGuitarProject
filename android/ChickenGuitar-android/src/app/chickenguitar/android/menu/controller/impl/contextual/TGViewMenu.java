package app.chickenguitar.android.menu.controller.impl.contextual;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.impl.layout.TGSetChordDiagramEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetChordNameEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetScoreEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetTablatureEnabledAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;

public class TGViewMenu extends TGMenuBase {

	public TGViewMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_view, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		TGContext context = findContext();
		TGLayout layout = TGSongViewController.getInstance(context).getLayout();
		int style = layout.getStyle();

		this.initializeItem(menu, R.id.action_view_layout_show_score, this.createActionProcessor(TGSetScoreEnabledAction.NAME), true, (style & TGLayout.DISPLAY_SCORE) != 0);
		this.initializeItem(menu, R.id.action_view_layout_show_tablature, this.createActionProcessor(TGSetTablatureEnabledAction.NAME), true, (style & TGLayout.DISPLAY_TABLATURE) != 0);
		this.initializeItem(menu, R.id.action_view_layout_show_chord_name, this.createActionProcessor(TGSetChordNameEnabledAction.NAME), true, (style & TGLayout.DISPLAY_CHORD_NAME) != 0);
		this.initializeItem(menu, R.id.action_view_layout_show_chord_diagram, this.createActionProcessor(TGSetChordDiagramEnabledAction.NAME), true, (style & TGLayout.DISPLAY_CHORD_DIAGRAM) != 0);
	}
}
