package app.chickenguitar.android.view.dialog.trill;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.effect.TGChangeTrillNoteAction;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.factory.TGFactory;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.effects.TGEffectTrill;

import java.util.ArrayList;
import java.util.List;

public class TGTrillDialogController implements TGDialogController {

	private TGEffectTrill originalEffect;
	private boolean isSaved = false;

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		final TGNote note = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedNote();
		final TGString string = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedString();
		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (measure == null || beat == null || note == null || string == null || songManager == null) return;

		originalEffect = cloneEffect(songManager.getFactory(), note.getEffect().isTrill() ? note.getEffect().getTrill() : null);
		isSaved = false;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_trill_dialog, null);

		final Spinner fretSpinner = view.findViewById(R.id.trill_dlg_fret_value);
		final RadioGroup durationGroup = view.findViewById(R.id.trill_dlg_duration_group);

		List<TGSelectableItem> fretItems = new ArrayList<>();
		for (int i = 0; i <= 100; i++) {
			fretItems.add(new TGSelectableItem(i, String.valueOf(i)));
		}
		ArrayAdapter<TGSelectableItem> fretAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, fretItems);
		fretAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		fretSpinner.setAdapter(fretAdapter);

		int defaultFret;
		int currentDuration;
		if (note.getEffect().isTrill()) {
			TGEffectTrill currentTrill = note.getEffect().getTrill();
			defaultFret = currentTrill.getFret();
			currentDuration = currentTrill.getDuration().getValue();
		} else {
			defaultFret = note.getValue();
			currentDuration = TGDuration.EIGHTH;
		}

		for (int i = 0; i < fretItems.size(); i++) {
			if ((Integer) fretItems.get(i).getItem() == defaultFret) {
				fretSpinner.setSelection(i);
				break;
			}
		}

		RadioButton rb16 = view.findViewById(R.id.trill_dlg_duration_16);
		RadioButton rb32 = view.findViewById(R.id.trill_dlg_duration_32);
		RadioButton rb64 = view.findViewById(R.id.trill_dlg_duration_64);
		rb16.setTag(TGDuration.SIXTEENTH);
		rb32.setTag(TGDuration.THIRTY_SECOND);
		rb64.setTag(TGDuration.SIXTY_FOURTH);

		if (currentDuration == TGDuration.SIXTEENTH) rb16.setChecked(true);
		else if (currentDuration == TGDuration.THIRTY_SECOND) rb32.setChecked(true);
		else if (currentDuration == TGDuration.SIXTY_FOURTH) rb64.setChecked(true);
		else rb16.setChecked(true);

		final Runnable applyPreview = () -> {
			if (measure == null || beat == null || string == null) return;
			int fret = (Integer) ((TGSelectableItem) fretSpinner.getSelectedItem()).getItem();
			int duration = getSelectedDuration(durationGroup);
			TGEffectTrill trill = songManager.getFactory().newEffectTrill();
			trill.setFret(fret);
			trill.getDuration().setValue(duration);
			applyTemporaryEffect(activity, measure, beat, string, trill);
		};

		fretSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) { applyPreview.run(); }
			@Override public void onNothingSelected(AdapterView<?> parent) {}
		});
		durationGroup.setOnCheckedChangeListener((group, checkedId) -> applyPreview.run());

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> {
			if (!isSaved) {
				restoreOriginalEffect(activity, measure, beat, string);
			}
			activity.resetDialogState();
		});
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		Button cleanButton = view.findViewById(R.id.btn_clean);
		Button saveButton = view.findViewById(R.id.btn_save);

		cleanButton.setOnClickListener(v -> {
			isSaved = true;
			updateEffect(activity, measure, beat, string, null);
			activity.resetDialogState();
			dialog.dismiss();
		});

		saveButton.setOnClickListener(v -> {
			isSaved = true;
			int fret = (Integer) ((TGSelectableItem) fretSpinner.getSelectedItem()).getItem();
			int duration = getSelectedDuration(durationGroup);
			TGEffectTrill trill = songManager.getFactory().newEffectTrill();
			trill.setFret(fret);
			trill.getDuration().setValue(duration);
			updateEffect(activity, measure, beat, string, trill);
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
	}

	// --- Live preview helpers ---
	private void applyTemporaryEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectTrill effect) {
		if (measure == null || beat == null || string == null) return;
		try {
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTrillNoteAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
			processor.setAttribute(TGChangeTrillNoteAction.ATTRIBUTE_EFFECT, effect);
			processor.process();

			TGSongViewController.getInstance(activity.findContext()).redraw();
			MidiPlayer.getInstance(activity.findContext()).playBeat(beat);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void restoreOriginalEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string) {
		if (measure == null || beat == null || string == null) return;
		try {
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTrillNoteAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
			processor.setAttribute(TGChangeTrillNoteAction.ATTRIBUTE_EFFECT, originalEffect);
			processor.process();
			TGSongViewController.getInstance(activity.findContext()).redraw();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private TGEffectTrill cloneEffect(TGFactory factory, TGEffectTrill source) {
		if (source == null) return null;
		TGEffectTrill clone = factory.newEffectTrill();
		clone.setFret(source.getFret());
		clone.getDuration().setValue(source.getDuration().getValue());
		return clone;
	}

	private int getSelectedDuration(RadioGroup group) {
		int checkedId = group.getCheckedRadioButtonId();
		if (checkedId != -1) {
			RadioButton rb = group.findViewById(checkedId);
			if (rb != null && rb.getTag() != null) {
				return (Integer) rb.getTag();
			}
		}
		return TGDuration.SIXTEENTH;
	}

	private void updateEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectTrill effect) {
		TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTrillNoteAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGChangeTrillNoteAction.ATTRIBUTE_EFFECT, effect);
		processor.processOnNewThread();
	}
}