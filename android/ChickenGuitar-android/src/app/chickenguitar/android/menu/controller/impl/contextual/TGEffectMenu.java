package app.chickenguitar.android.menu.controller.impl.contextual;

import android.view.Menu;
import android.view.MenuInflater;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.menu.controller.TGMenuBase;
import app.chickenguitar.android.view.dialog.bend.TGBendDialogController;
import app.chickenguitar.android.view.dialog.grace.TGGraceDialogController;
import app.chickenguitar.android.view.dialog.harmonic.TGHarmonicDialogController;
import app.chickenguitar.android.view.dialog.tremoloBar.TGTremoloBarDialogController;
import app.chickenguitar.android.view.dialog.tremoloPicking.TGTremoloPickingDialogController;
import app.chickenguitar.android.view.dialog.trill.TGTrillDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.effect.TGChangeAccentuatedNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeDeadNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeFadeInAction;
import app.chickenguitar.editor.action.effect.TGChangeGhostNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeHammerNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeHeavyAccentuatedNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeLetRingAction;
import app.chickenguitar.editor.action.effect.TGChangePalmMuteAction;
import app.chickenguitar.editor.action.effect.TGChangePoppingAction;
import app.chickenguitar.editor.action.effect.TGChangeSlappingAction;
import app.chickenguitar.editor.action.effect.TGChangeSlideNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeStaccatoAction;
import app.chickenguitar.editor.action.effect.TGChangeTappingAction;
import app.chickenguitar.editor.action.effect.TGChangeVibratoNoteAction;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.util.TGContext;

public class TGEffectMenu extends TGMenuBase {

	public TGEffectMenu(TGActivity activity) {
		super(activity);
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_effect, menu);
		initializeItems(menu);
	}

	public void initializeItems(Menu menu) {
		TGContext context = findContext();
		TGNote note = TGSongViewController.getInstance(context).getCaret().getSelectedNote();
		boolean running = MidiPlayer.getInstance(context).isRunning();

		this.initializeItem(menu, R.id.action_change_vibrato, this.createActionProcessor(TGChangeVibratoNoteAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_dead_note, this.createActionProcessor(TGChangeDeadNoteAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_slide, this.createActionProcessor(TGChangeSlideNoteAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_hammer, this.createActionProcessor(TGChangeHammerNoteAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_ghost_note, this.createActionProcessor(TGChangeGhostNoteAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_accentuated_note, this.createActionProcessor(TGChangeAccentuatedNoteAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_heavy_accentuated_note, this.createActionProcessor(TGChangeHeavyAccentuatedNoteAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_palm_mute, this.createActionProcessor(TGChangePalmMuteAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_let_ring, this.createActionProcessor(TGChangeLetRingAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_staccato, this.createActionProcessor(TGChangeStaccatoAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_tapping, this.createActionProcessor(TGChangeTappingAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_slapping, this.createActionProcessor(TGChangeSlappingAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_popping, this.createActionProcessor(TGChangePoppingAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_fade_in, this.createActionProcessor(TGChangeFadeInAction.NAME), !running && note != null);
		this.initializeItem(menu, R.id.action_change_bend, new TGBendDialogController(), !running && note != null);
		this.initializeItem(menu, R.id.action_change_tremolo_bar, new TGTremoloBarDialogController(), !running && note != null);
		this.initializeItem(menu, R.id.action_change_grace, new TGGraceDialogController(), !running && note != null);
		this.initializeItem(menu, R.id.action_change_harmonic, new TGHarmonicDialogController(), !running && note != null);
		this.initializeItem(menu, R.id.action_change_trill, new TGTrillDialogController(), !running && note != null);
		this.initializeItem(menu, R.id.action_change_tremolo_picking, new TGTremoloPickingDialogController(), !running && note != null);
	}
}
