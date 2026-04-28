package app.chickenguitar.android.menu.controller.impl.smart;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.dialog.pickstroke.TGPickStrokeDialogController;
import app.chickenguitar.android.view.dialog.stroke.TGStrokeDialogController;
import app.chickenguitar.android.view.dialog.text.TGTextDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.note.TGChangeTiedNoteAction;
import app.chickenguitar.editor.action.note.TGCleanBeatAction;
import app.chickenguitar.editor.action.note.TGDeleteNoteOrRestAction;
import app.chickenguitar.editor.action.note.TGMoveBeatsLeftAction;
import app.chickenguitar.editor.action.note.TGMoveBeatsRightAction;
import app.chickenguitar.editor.action.note.TGSetVoiceAutoAction;
import app.chickenguitar.editor.action.note.TGSetVoiceDownAction;
import app.chickenguitar.editor.action.note.TGSetVoiceUpAction;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.util.TGContext;

import android.view.Menu;
import android.view.MenuInflater;

public class TGSelectedBeatMenu extends TGMenuBase {

	public TGSelectedBeatMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_selected_beat, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		TGContext context = findContext();
		TGNote note = TGSongViewController.getInstance(context).getCaret().getSelectedNote();

		this.initializeItem(menu, R.id.action_delete_note_or_rest, this.createActionProcessor(TGDeleteNoteOrRestAction.NAME), true);
		this.initializeItem(menu, R.id.action_change_tied_note, this.createActionProcessor(TGChangeTiedNoteAction.NAME), true, note != null && note.isTiedNote());
		this.initializeItem(menu, R.id.add_chord, new TGTextDialogController(), true);
		this.initializeItem(menu, R.id.action_clean_beat, this.createActionProcessor(TGCleanBeatAction.NAME), true);
		this.initializeItem(menu, R.id.action_move_beats_left, this.createActionProcessor(TGMoveBeatsLeftAction.NAME), true);
		this.initializeItem(menu, R.id.action_move_beats_right, this.createActionProcessor(TGMoveBeatsRightAction.NAME), true);
		this.initializeItem(menu, R.id.action_set_voice_auto, this.createActionProcessor(TGSetVoiceAutoAction.NAME), true);
		this.initializeItem(menu, R.id.action_set_voice_down, this.createActionProcessor(TGSetVoiceDownAction.NAME), true);
		this.initializeItem(menu, R.id.action_set_voice_up, this.createActionProcessor(TGSetVoiceUpAction.NAME), true);
		this.initializeItem(menu, R.id.action_change_stroke, new TGStrokeDialogController(), true);
		this.initializeItem(menu, R.id.action_change_pickstroke, new TGPickStrokeDialogController(), true);
	}
}
