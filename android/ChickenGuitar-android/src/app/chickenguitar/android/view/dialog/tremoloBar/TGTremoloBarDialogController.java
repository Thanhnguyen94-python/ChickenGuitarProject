package app.chickenguitar.android.view.dialog.tremoloBar;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.effect.TGChangeTremoloBarAction;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.factory.TGFactory;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.effects.TGEffectTremoloBar;

import java.util.ArrayList;
import java.util.List;

public class TGTremoloBarDialogController implements TGDialogController {

	private TGEffectTremoloBar originalEffect;
	private boolean isSaved = false;

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		final TGNote note = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedNote();
		final TGString string = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedString();
		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (measure == null || beat == null || note == null || string == null || songManager == null) return;

		// Lưu hiệu ứng ban đầu (clone)
		originalEffect = cloneEffect(songManager.getFactory(), note.getEffect().getTremoloBar());
		isSaved = false;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_tremolo_bar_dialog, null);

		final Spinner presetSpinner = view.findViewById(R.id.tremolo_bar_dlg_preset_value);
		final TGTremoloBarEditor tremoloBarEditor = view.findViewById(R.id.tremolo_bar_dlg_tremolo_bar_editor);

		// Tạo danh sách presets
		final List<TGTremoloBarPreset> presets = createPresets(activity, songManager);
		final TGTremoloBarPreset defaultPreset = findDefaultPreset(presets, note);
		final TGEffectTremoloBar defaultTremoloBar = findDefaultTremoloBar(note, defaultPreset);

		// Adapter cho spinner preset
		TGSelectableItem[] presetItems = createSelectablePresets(activity, presets);
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, presetItems);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		presetSpinner.setAdapter(adapter);

		if (defaultTremoloBar != null) {
			tremoloBarEditor.loadTremoloBar(defaultTremoloBar);
		}

		// Runnable preview tạm thời
		final Runnable applyPreview = () -> {
			if (measure == null || beat == null || string == null) return;
			TGEffectTremoloBar current = tremoloBarEditor.createTremoloBar(songManager.getFactory());
			applyTemporaryEffect(activity, measure, beat, string, current);
		};

		// Preset selection
		presetSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
				TGTremoloBarPreset selected = (TGTremoloBarPreset) ((TGSelectableItem) presetSpinner.getSelectedItem()).getItem();
				if (selected != null) {
					tremoloBarEditor.loadTremoloBar(selected.getTremoloBar());
					applyPreview.run();
				}
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {}
		});

		// Editor change listener
		tremoloBarEditor.setListener(() -> {
			presetSpinner.setSelection(0, false);
			applyPreview.run();
		});

		// Chọn preset mặc định
		if (defaultPreset != null) {
			for (int i = 0; i < presetItems.length; i++) {
				if (presetItems[i].getItem() == defaultPreset) {
					presetSpinner.setSelection(i, false);
					break;
				}
			}
		} else if (defaultTremoloBar != null) {
			presetSpinner.setSelection(0, false);
		}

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
			TGEffectTremoloBar finalEffect = tremoloBarEditor.createTremoloBar(songManager.getFactory());
			updateEffect(activity, measure, beat, string, finalEffect);
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();
		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}

	// --- Live preview helpers ---
	private void applyTemporaryEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectTremoloBar effect) {
		if (measure == null || beat == null || string == null) return;
		try {
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTremoloBarAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
			processor.setAttribute(TGChangeTremoloBarAction.ATTRIBUTE_EFFECT, effect);
			processor.process(); // đồng bộ

			TGSongViewController.getInstance(activity.findContext()).redraw();
			MidiPlayer.getInstance(activity.findContext()).playBeat(beat);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void restoreOriginalEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string) {
		if (measure == null || beat == null || string == null) return;
		try {
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTremoloBarAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
			processor.setAttribute(TGChangeTremoloBarAction.ATTRIBUTE_EFFECT, originalEffect);
			processor.process();
			TGSongViewController.getInstance(activity.findContext()).redraw();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private TGEffectTremoloBar cloneEffect(TGFactory factory, TGEffectTremoloBar source) {
		if (source == null) return null;
		TGEffectTremoloBar clone = factory.newEffectTremoloBar();
		for (int i = 0; i < source.getPoints().size(); i++) {
			TGEffectTremoloBar.TremoloBarPoint point = source.getPoints().get(i);
			clone.addPoint(point.getPosition(), point.getValue());
		}
		return clone;
	}

	private List<TGTremoloBarPreset> createPresets(TGActivity activity, TGSongManager songManager) {
		List<TGTremoloBarPreset> presets = new ArrayList<>();
		TGFactory factory = songManager.getFactory();
		TGTremoloBarPreset preset;

		preset = new TGTremoloBarPreset(activity.getString(R.string.tremolo_bar_dlg_preset_dip), factory.newEffectTremoloBar());
		preset.getTremoloBar().addPoint(0,0);
		preset.getTremoloBar().addPoint(6,-2);
		preset.getTremoloBar().addPoint(12,0);
		presets.add(preset);

		preset = new TGTremoloBarPreset(activity.getString(R.string.tremolo_bar_dlg_preset_dive), factory.newEffectTremoloBar());
		preset.getTremoloBar().addPoint(0,0);
		preset.getTremoloBar().addPoint(9,-2);
		preset.getTremoloBar().addPoint(12,-2);
		presets.add(preset);

		preset = new TGTremoloBarPreset(activity.getString(R.string.tremolo_bar_dlg_preset_release_up), factory.newEffectTremoloBar());
		preset.getTremoloBar().addPoint(0,-2);
		preset.getTremoloBar().addPoint(9,-2);
		preset.getTremoloBar().addPoint(12,0);
		presets.add(preset);

		preset = new TGTremoloBarPreset(activity.getString(R.string.tremolo_bar_dlg_preset_inverted_dip), factory.newEffectTremoloBar());
		preset.getTremoloBar().addPoint(0,0);
		preset.getTremoloBar().addPoint(6,2);
		preset.getTremoloBar().addPoint(12,0);
		presets.add(preset);

		preset = new TGTremoloBarPreset(activity.getString(R.string.tremolo_bar_dlg_preset_return), factory.newEffectTremoloBar());
		preset.getTremoloBar().addPoint(0,0);
		preset.getTremoloBar().addPoint(9,2);
		preset.getTremoloBar().addPoint(12,2);
		presets.add(preset);

		preset = new TGTremoloBarPreset(activity.getString(R.string.tremolo_bar_dlg_preset_release_down), factory.newEffectTremoloBar());
		preset.getTremoloBar().addPoint(0,2);
		preset.getTremoloBar().addPoint(9,2);
		preset.getTremoloBar().addPoint(12,0);
		presets.add(preset);

		return presets;
	}

	private TGSelectableItem[] createSelectablePresets(TGActivity activity, List<TGTremoloBarPreset> presets) {
		List<TGSelectableItem> items = new ArrayList<>();
		items.add(new TGSelectableItem(null, activity.getString(R.string.global_spinner_select_option)));
		for (TGTremoloBarPreset preset : presets) {
			items.add(new TGSelectableItem(preset, preset.getName()));
		}
		return items.toArray(new TGSelectableItem[0]);
	}

	private TGEffectTremoloBar findDefaultTremoloBar(TGNote note, TGTremoloBarPreset defaultPreset) {
		if (note != null && note.getEffect().isTremoloBar()) {
			return note.getEffect().getTremoloBar();
		}
		return (defaultPreset != null) ? defaultPreset.getTremoloBar() : null;
	}

	private TGTremoloBarPreset findDefaultPreset(List<TGTremoloBarPreset> presets, TGNote note) {
		if (note != null && note.getEffect().isTremoloBar()) {
			return null;
		}
		return presets.isEmpty() ? null : presets.get(0);
	}

	private void updateEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectTremoloBar effect) {
		TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTremoloBarAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGChangeTremoloBarAction.ATTRIBUTE_EFFECT, effect);
		processor.processOnNewThread();
	}
}
