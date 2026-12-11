package app.chickenguitar.android.menu.controller.impl.contextual;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.tablature.TGCaret;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.duration.TGChangeDottedDurationAction;
import app.chickenguitar.editor.action.duration.TGChangeDoubleDottedDurationAction;
import app.chickenguitar.editor.action.duration.TGSetDivisionTypeDurationAction;
import app.chickenguitar.editor.action.duration.TGSetEighthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetHalfDurationAction;
import app.chickenguitar.editor.action.duration.TGSetQuarterDurationAction;
import app.chickenguitar.editor.action.duration.TGSetSixteenthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetSixtyFourthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetThirtySecondDurationAction;
import app.chickenguitar.editor.action.duration.TGSetWholeDurationAction;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGDivisionType;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.util.TGContext;

public class TGDurationMenu extends TGMenuBase {

	public TGDurationMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_duration, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		TGContext context = findContext();
		TGCaret caret = TGSongViewController.getInstance(context).getCaret();
		TGDuration duration = caret.getDuration();
		boolean running = MidiPlayer.getInstance(context).isRunning();

		this.initializeItem(menu, R.id.action_set_duration_whole, this.createActionProcessor(TGSetWholeDurationAction.NAME), !running, duration.getValue() == TGDuration.WHOLE);
		this.initializeItem(menu, R.id.action_set_duration_half, this.createActionProcessor(TGSetHalfDurationAction.NAME), !running, duration.getValue() == TGDuration.HALF);
		this.initializeItem(menu, R.id.action_set_duration_quarter, this.createActionProcessor(TGSetQuarterDurationAction.NAME), !running, duration.getValue() == TGDuration.QUARTER);
		this.initializeItem(menu, R.id.action_set_duration_eighth, this.createActionProcessor(TGSetEighthDurationAction.NAME), !running, duration.getValue() == TGDuration.EIGHTH);
		this.initializeItem(menu, R.id.action_set_duration_sixteenth, this.createActionProcessor(TGSetSixteenthDurationAction.NAME), !running, duration.getValue() == TGDuration.SIXTEENTH);
		this.initializeItem(menu, R.id.action_set_duration_thirtysecond, this.createActionProcessor(TGSetThirtySecondDurationAction.NAME), !running, duration.getValue() == TGDuration.THIRTY_SECOND);
		this.initializeItem(menu, R.id.action_set_duration_sixtyfourth, this.createActionProcessor(TGSetSixtyFourthDurationAction.NAME), !running, duration.getValue() == TGDuration.SIXTY_FOURTH);
		this.initializeItem(menu, R.id.action_set_duration_dotted, this.createActionProcessor(TGChangeDottedDurationAction.NAME), !running, duration.isDotted());
		this.initializeItem(menu, R.id.action_set_duration_doubledotted, this.createActionProcessor(TGChangeDoubleDottedDurationAction.NAME), !running, duration.isDoubleDotted());

		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_1, TGDivisionType.NORMAL, duration, running);
		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_3, TGDivisionType.getDivisionType(3), duration, running);
		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_5, TGDivisionType.getDivisionType(5), duration, running);
		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_6, TGDivisionType.getDivisionType(6), duration, running);
		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_7, TGDivisionType.getDivisionType(7), duration, running);
		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_9, TGDivisionType.getDivisionType(9), duration, running);
		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_10, TGDivisionType.getDivisionType(10), duration, running);
		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_11, TGDivisionType.getDivisionType(11), duration, running);
		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_12, TGDivisionType.getDivisionType(12), duration, running);
		this.initializeDivisionItem(menu, R.id.action_set_duration_division_type_13, TGDivisionType.getDivisionType(13), duration, running);
	}

	public void initializeDivisionItem(Menu menu, int id, TGDivisionType divisionType, TGDuration duration, boolean running) {
		this.initializeItem(menu, id, this.createDivisionTypeActionProcessor(divisionType), !running, divisionType.isEqual(duration.getDivision()));
	}

	public TGActionProcessorListener createDivisionTypeActionProcessor(TGDivisionType divisionType) {
		TGSongManager tgSongManager = TGDocumentManager.getInstance(this.findContext()).getSongManager();
		TGActionProcessorListener tgActionProcessor = this.createActionProcessor(TGSetDivisionTypeDurationAction.NAME);
		tgActionProcessor.setAttribute(TGSetDivisionTypeDurationAction.PROPERTY_DIVISION_TYPE, divisionType.clone(tgSongManager.getFactory()));
		return tgActionProcessor;
	}
}
