package app.chickenguitar.android.view.dialog.tremoloBar;

import android.app.AlertDialog;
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
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.effect.TGChangeTremoloBarAction;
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

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		final TGNote note = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedNote();
		final TGString string = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedString();
		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (measure == null || beat == null || note == null || string == null || songManager == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_tremolo_bar_dialog, null);

		final Spinner presetSpinner = view.findViewById(R.id.tremolo_bar_dlg_preset_value);
		final TGTremoloBarEditor tremoloBarEditor = view.findViewById(R.id.tremolo_bar_dlg_tremolo_bar_editor);

		// Tạo danh sách presets
		final List<TGTremoloBarPreset> presets = createPresets(activity, songManager);
		final TGTremoloBarPreset defaultPreset = findDefaultPreset(presets, note);
		final TGEffectTremoloBar defaultTremoloBar = findDefaultTremoloBar(note, defaultPreset);

		// Tạo adapter cho spinner preset
		TGSelectableItem[] presetItems = createSelectablePresets(activity, presets);
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, presetItems);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		presetSpinner.setAdapter(adapter);

		// Load tremolo bar hiện tại vào editor
		if (defaultTremoloBar != null) {
			tremoloBarEditor.loadTremoloBar(defaultTremoloBar);
		}

		// Xử lý chọn preset
		presetSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
				TGTremoloBarPreset selected = (TGTremoloBarPreset) ((TGSelectableItem) presetSpinner.getSelectedItem()).getItem();
				if (selected != null) {
					tremoloBarEditor.loadTremoloBar(selected.getTremoloBar());
				}
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {}
		});

		// Cập nhật spinner khi editor thay đổi
		tremoloBarEditor.setListener(() -> presetSpinner.setSelection(0, false));

		// Chọn preset mặc định nếu có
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
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Xử lý nút từ layout
		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button cleanButton = view.findViewById(R.id.btn_clean);
		Button saveButton = view.findViewById(R.id.btn_save);

		cancelButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});

		cleanButton.setOnClickListener(v -> {
			updateEffect(activity, measure, beat, string, null);
			activity.resetDialogState();
			dialog.dismiss();
		});

		saveButton.setOnClickListener(v -> {
			TGEffectTremoloBar tremoloBar = tremoloBarEditor.createTremoloBar(songManager.getFactory());
			updateEffect(activity, measure, beat, string, tremoloBar);
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// Dim amount
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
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
