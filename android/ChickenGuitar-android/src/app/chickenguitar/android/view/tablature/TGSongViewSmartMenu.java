package app.chickenguitar.android.view.tablature;

import app.chickenguitar.android.action.impl.gui.TGOpenCabMenuAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.activity.TGActivityController;
import app.chickenguitar.android.menu.controller.TGMenuController;
import app.chickenguitar.android.menu.controller.impl.smart.TGSelectedBeatMenu;
import app.chickenguitar.android.menu.controller.impl.smart.TGSelectedMeasureMenu;
import app.chickenguitar.android.menu.controller.impl.smart.TGSelectedNoteMenu;
import app.chickenguitar.android.menu.controller.impl.smart.TGSelectedTrackMenu;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.util.TGAbstractContext;

public class TGSongViewSmartMenu {

	public static final String REQUEST_SMART_MENU = "requestSmartMenu";

	public static final String TRACK_AREA_SELECTED = "trackAreaSelected";
	public static final String MEASURE_AREA_SELECTED = "measureAreaSelected";

	private TGSongViewController controller;

	public TGSongViewSmartMenu(TGSongViewController controller) {
		this.controller = controller;
	}

	public void openCabMenuAction(TGActivity activity, TGMenuController controller) {
		TGActionProcessor tgActionProcessor = new TGActionProcessor(this.controller.getContext(), TGOpenCabMenuAction.NAME);
		tgActionProcessor.setAttribute(TGOpenCabMenuAction.ATTRIBUTE_MENU_ACTIVITY, activity);
		tgActionProcessor.setAttribute(TGOpenCabMenuAction.ATTRIBUTE_MENU_CONTROLLER, controller);
		tgActionProcessor.setAttribute(TGOpenCabMenuAction.ATTRIBUTE_MENU_SELECTABLE_VIEW, null);
		tgActionProcessor.process();
	}

	public void openSmartMenu(TGAbstractContext context) {
		if(!MidiPlayer.getInstance(this.controller.getContext()).isRunning()) {
			TGActivity activity = TGActivityController.getInstance(this.controller.getContext()).getActivity();
			if (activity != null) {
				if( Boolean.TRUE.equals(context.getAttribute(TRACK_AREA_SELECTED))) {
					this.openCabMenuAction(activity, new TGSelectedTrackMenu(activity));
				} else if( Boolean.TRUE.equals(context.getAttribute(MEASURE_AREA_SELECTED))) {
					this.openCabMenuAction(activity, new TGSelectedMeasureMenu(activity));
				} else{
					TGNote note = this.controller.getCaret().getSelectedNote();
					if (note != null) {
						this.openCabMenuAction(activity, new TGSelectedNoteMenu(activity));
					} else {
						this.openCabMenuAction(activity, new TGSelectedBeatMenu(activity));
					}
				}
			}
		}
	}
}
