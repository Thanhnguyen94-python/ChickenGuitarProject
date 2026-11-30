package app.chickenguitar.android.menu.controller.impl.contextual;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.dialog.stroke.TGStrokeDialogController;
import app.chickenguitar.android.view.dialog.text.TGTextDialogController;
import app.chickenguitar.android.view.tablature.TGCaret;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.note.TGChangeTiedNoteAction;
import app.chickenguitar.editor.action.note.TGCleanBeatAction;
import app.chickenguitar.editor.action.note.TGDecrementNoteSemitoneAction;
import app.chickenguitar.editor.action.note.TGDeleteNoteOrRestAction;
import app.chickenguitar.editor.action.note.TGIncrementNoteSemitoneAction;
import app.chickenguitar.editor.action.note.TGInsertRestBeatAction;
import app.chickenguitar.editor.action.note.TGMoveBeatsLeftAction;
import app.chickenguitar.editor.action.note.TGMoveBeatsRightAction;
import app.chickenguitar.editor.action.note.TGSetVoiceAutoAction;
import app.chickenguitar.editor.action.note.TGSetVoiceDownAction;
import app.chickenguitar.editor.action.note.TGSetVoiceUpAction;
import app.chickenguitar.editor.action.note.TGShiftNoteDownAction;
import app.chickenguitar.editor.action.note.TGShiftNoteUpAction;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.util.TGContext;

public class TGBeatMenu extends TGMenuBase {

	public TGBeatMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_beat, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		TGContext context = findContext();
		TGCaret caret = TGSongViewController.getInstance(context).getCaret();
		TGNote note = caret.getSelectedNote();
		boolean restBeat = caret.isRestBeatSelected();
		boolean running = MidiPlayer.getInstance(context).isRunning();

		this.initializeItem(menu, R.id.action_change_tied_note, this.createActionProcessor(TGChangeTiedNoteAction.NAME), !running, note != null && note.isTiedNote());
		this.initializeItem(menu, R.id.action_clean_beat, this.createActionProcessor(TGCleanBeatAction.NAME), !running);
		this.initializeItem(menu, R.id.action_decrement_note_semitone, this.createActionProcessor(TGDecrementNoteSemitoneAction.NAME), (!running && note != null));
		this.initializeItem(menu, R.id.action_delete_note_or_rest, this.createActionProcessor(TGDeleteNoteOrRestAction.NAME), !running);
		this.initializeItem(menu, R.id.action_increment_note_semitone, this.createActionProcessor(TGIncrementNoteSemitoneAction.NAME), (!running && note != null));
		this.initializeItem(menu, R.id.action_insert_rest_beat, this.createActionProcessor(TGInsertRestBeatAction.NAME), !running);
		this.initializeItem(menu, R.id.action_move_beats_left, this.createActionProcessor(TGMoveBeatsLeftAction.NAME), !running);
		this.initializeItem(menu, R.id.action_move_beats_right, this.createActionProcessor(TGMoveBeatsRightAction.NAME), !running);
		this.initializeItem(menu, R.id.action_set_voice_auto, this.createActionProcessor(TGSetVoiceAutoAction.NAME), (!running && !restBeat));
		this.initializeItem(menu, R.id.action_set_voice_down, this.createActionProcessor(TGSetVoiceDownAction.NAME), (!running && !restBeat));
		this.initializeItem(menu, R.id.action_set_voice_up, this.createActionProcessor(TGSetVoiceUpAction.NAME), (!running && !restBeat));
		this.initializeItem(menu, R.id.action_shift_note_down, this.createActionProcessor(TGShiftNoteDownAction.NAME), (!running && note != null));
		this.initializeItem(menu, R.id.action_shift_note_up, this.createActionProcessor(TGShiftNoteUpAction.NAME), (!running && note != null));
		this.initializeItem(menu, R.id.action_change_stroke, new TGStrokeDialogController(), !running);
		// T85 - "Gay len/gay xuong" DA BO DUONG VAO theo quyet dinh cua chu du
		// an. Bo DUONG VAO thoi, KHONG bo ky hieu: TGPickStroke nam trong mo
		// hinh ban nhac, trong dinh dang .cg (TGSongReaderImpl /
		// TGSongWriterImpl / TGStream) va trong ca doc/ghi Guitar Pro
		// (GP4/GP5/GPX). Bai nao da co dau gay len/xuong van ve dung va van
		// luu dung - chi la trong app khong con cho dat dau do nua.
		this.initializeItem(menu, R.id.add_chord, new TGTextDialogController(), !running);
	}
}
