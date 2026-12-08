package app.chickenguitar.android.drawer.main;

import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrackNameDialogAction;
import app.chickenguitar.android.action.impl.gui.TGOpenDialogAction;
import app.chickenguitar.android.action.impl.gui.TGOpenFragmentAction;
import app.chickenguitar.android.action.impl.gui.TGOpenMenuAction;
import app.chickenguitar.android.action.impl.storage.TGOpenDocumentAction;
import app.chickenguitar.android.action.impl.storage.TGSaveDocumentAction;
import app.chickenguitar.android.action.impl.storage.TGSaveDocumentAsAction;
import app.chickenguitar.android.action.impl.track.TGGoToTrackAction;
import app.chickenguitar.android.fragment.TGFragmentController;
import app.chickenguitar.android.fragment.impl.TGChannelListFragmentController;
import app.chickenguitar.android.fragment.impl.TGPreferencesFragmentController;
import app.chickenguitar.android.menu.controller.TGMenuController;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.dialog.info.TGSongInfoDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewSmartMenu;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.file.TGLoadTemplateAction;
import app.chickenguitar.editor.action.track.TGAddNewTrackAction;
import app.chickenguitar.song.models.TGTrack;

public class TGMainDrawerActionHandler {

	private TGMainDrawer mainDrawer;

	public TGMainDrawerActionHandler(TGMainDrawer mainDrawer) {
		this.mainDrawer = mainDrawer;
	}

	public TGActionProcessorListener createAction(String actionId) {
		return new TGActionProcessorListener(this.mainDrawer.findContext(), actionId);
	}

	public TGActionProcessorListener createGoToTrackAction(TGTrack track) {
		TGActionProcessorListener tgActionProcessor = this.createAction(TGGoToTrackAction.NAME);
		tgActionProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
		return tgActionProcessor;
	}

	public TGActionProcessorListener createGoToTrackWithSmartMenuAction(TGTrack track) {
		TGActionProcessorListener tgActionProcessor = this.createGoToTrackAction(track);
		tgActionProcessor.setAttribute(TGSongViewSmartMenu.REQUEST_SMART_MENU, true);
		tgActionProcessor.setAttribute(TGSongViewSmartMenu.TRACK_AREA_SELECTED, true);
		return tgActionProcessor;
	}

	public TGActionProcessorListener createNewFileAction() {
		return this.createAction(TGLoadTemplateAction.NAME);
	}

	public TGActionProcessorListener createOpenFileAction() {
		return this.createAction(TGOpenDocumentAction.NAME);
	}

	public TGActionProcessorListener createSaveFileAsAction() {
		return this.createAction(TGSaveDocumentAsAction.NAME);
	}

	public TGActionProcessorListener createSaveFileAction() {
		return this.createAction(TGSaveDocumentAction.NAME);
	}

	public TGActionProcessorListener createAddTrackAction() {
		return this.createAction(TGAddNewTrackAction.NAME);
	}

	public TGActionProcessorListener createOpenInstrumentsAction() {
		return this.createFragmentAction(TGChannelListFragmentController.getInstance(this.mainDrawer.findContext()));
	}

	/**
	 * T121: loi vao man Cai dat. Man hinh nay (TGPreferencesFragment +
	 * res/xml/preferences_main.xml) da co san tu truoc nhung KHONG CO CHO NAO MO
	 * NO - TGPreferencesFragmentController khong co mot noi goi nao trong ca du an.
	 * Nay the "Ung dung" cua ngan truot la duong vao do.
	 */
	public TGActionProcessorListener createOpenSettingsAction() {
		return this.createFragmentAction(TGPreferencesFragmentController.getInstance(this.mainDrawer.findContext()));
	}

	public TGActionProcessorListener createOpenInfoAction() {
		return this.createDialogAction(new TGSongInfoDialogController());
	}

	public TGActionProcessorListener createFragmentAction(TGFragmentController<?> controller) {
		TGActionProcessorListener tgActionProcessor = this.createAction(TGOpenFragmentAction.NAME);
		tgActionProcessor.setAttribute(TGOpenFragmentAction.ATTRIBUTE_CONTROLLER, controller);
		tgActionProcessor.setAttribute(TGOpenFragmentAction.ATTRIBUTE_ACTIVITY, this.mainDrawer.findActivity());
		return tgActionProcessor;
	}

	public TGActionProcessorListener createDialogAction(TGDialogController controller) {
		TGActionProcessorListener tgActionProcessor = this.createAction(TGOpenDialogAction.NAME);
		tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_CONTROLLER, controller);
		tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_ACTIVITY, this.mainDrawer.findActivity());
		return tgActionProcessor;
	}

	public TGActionProcessorListener createContextMenuActionProcessor(TGMenuController controller) {
		TGActionProcessorListener tgActionProcessor = this.createAction(TGOpenMenuAction.NAME);
		tgActionProcessor.setAttribute(TGOpenMenuAction.ATTRIBUTE_MENU_CONTROLLER, controller);
		tgActionProcessor.setAttribute(TGOpenMenuAction.ATTRIBUTE_MENU_ACTIVITY, this.mainDrawer.findActivity());
		return tgActionProcessor;
	}
	public TGActionProcessorListener createOpenTrackNameDialogAction(TGTrack track) {
		TGActionProcessorListener tgActionProcessor = this.createAction(TGOpenTrackNameDialogAction.NAME);
		tgActionProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
		return tgActionProcessor;
	}
}
