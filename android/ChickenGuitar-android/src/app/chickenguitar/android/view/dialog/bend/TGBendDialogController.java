package app.chickenguitar.android.view.dialog.bend;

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
import app.chickenguitar.editor.action.effect.TGChangeBendNoteAction;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.factory.TGFactory;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.effects.TGEffectBend;

import java.util.ArrayList;
import java.util.List;

public class TGBendDialogController implements TGDialogController {

	private TGEffectBend originalBend;   // effect ban đầu của note (để khôi phục khi cancel)
	private boolean isSaved = false;     // đánh dấu đã lưu thay đổi

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		final TGNote note = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedNote();
		final TGString string = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedString();
		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (measure == null || beat == null || note == null || string == null || songManager == null) return;

		// Lưu effect ban đầu (clone để tránh tham chiếu bị thay đổi)
		originalBend = cloneEffect(songManager.getFactory(), note.getEffect().getBend());
		isSaved = false;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_bend_dialog, null);

		final Spinner presetSpinner = view.findViewById(R.id.bend_dlg_preset_value);
		final TGBendEditor bendEditor = view.findViewById(R.id.bend_dlg_bend_editor);

		// Tạo danh sách presets
		final List<TGBendPreset> presets = createPresets(activity, songManager);
		final TGBendPreset defaultPreset = findDefaultPreset(presets, note);
		final TGEffectBend defaultBend = findDefaultBend(note, defaultPreset);

		// Tạo adapter cho spinner preset
		TGSelectableItem[] presetItems = createSelectablePresets(activity, presets);
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, presetItems);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		presetSpinner.setAdapter(adapter);

		// Load bend hiện tại vào editor
		if (defaultBend != null) {
			bendEditor.loadBend(defaultBend);
		}

		// Runnable preview tạm thời (áp dụng effect nhưng không lưu vĩnh viễn)
		final Runnable applyPreview = () -> {
			if (measure == null || beat == null || string == null) return;
			TGEffectBend currentBend = bendEditor.createBend(songManager.getFactory());
			applyTemporaryEffect(activity, measure, beat, string, currentBend);
		};

		// Xử lý chọn preset: load và preview
		presetSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
				TGBendPreset selected = (TGBendPreset) ((TGSelectableItem) presetSpinner.getSelectedItem()).getItem();
				if (selected != null) {
					bendEditor.loadBend(selected.getBend());
					applyPreview.run();
				}
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {}
		});

		// Lắng nghe thay đổi từ editor: preview và reset spinner
		bendEditor.setListener(() -> {
			presetSpinner.setSelection(0, false);
			applyPreview.run();
		});

		// Chọn preset mặc định nếu có
		if (defaultPreset != null) {
			for (int i = 0; i < presetItems.length; i++) {
				if (presetItems[i].getItem() == defaultPreset) {
					presetSpinner.setSelection(i, false);
					break;
				}
			}
		} else if (defaultBend != null) {
			presetSpinner.setSelection(0, false);
		}

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> {
			// Nếu chưa lưu (thoát bằng back hoặc click ngoài) thì khôi phục effect gốc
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

		// Clean: xóa effect, lưu vĩnh viễn và đóng
		cleanButton.setOnClickListener(v -> {
			isSaved = true;
			updateEffect(activity, measure, beat, string, null);
			activity.resetDialogState();
			dialog.dismiss();
		});

		// Save: lưu effect hiện tại và đóng
		saveButton.setOnClickListener(v -> {
			isSaved = true;
			TGEffectBend finalBend = bendEditor.createBend(songManager.getFactory());
			updateEffect(activity, measure, beat, string, finalBend);
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// Độ mờ nền
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
	}

	/**
	 * Áp dụng effect tạm thời (dùng để preview) - thay đổi model, redraw và phát âm thanh.
	 * Effect này sẽ bị ghi đè nếu preview lại, hoặc được khôi phục khi cancel.
	 */
	private void applyTemporaryEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectBend bend) {
		if (measure == null || beat == null || string == null) return;
		try {
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeBendNoteAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
			processor.setAttribute(TGChangeBendNoteAction.ATTRIBUTE_EFFECT, bend);
			processor.process(); // đồng bộ, thay đổi model ngay

			TGSongViewController.getInstance(activity.findContext()).redraw();
			MidiPlayer.getInstance(activity.findContext()).playBeat(beat);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Khôi phục effect ban đầu khi thoát dialog mà không lưu.
	 */
	private void restoreOriginalEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string) {
		if (measure == null || beat == null || string == null) return;
		try {
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeBendNoteAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
			processor.setAttribute(TGChangeBendNoteAction.ATTRIBUTE_EFFECT, originalBend);
			processor.process();
			TGSongViewController.getInstance(activity.findContext()).redraw();
			// Không cần playBeat khi restore
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Clone effect để lưu trạng thái ban đầu.
	 */
	private TGEffectBend cloneEffect(TGFactory factory, TGEffectBend source) {
		if (source == null) return null;
		TGEffectBend clone = factory.newEffectBend();
		for (int i = 0; i < source.getPoints().size(); i++) {
			TGEffectBend.BendPoint point = source.getPoints().get(i);
			clone.addPoint(point.getPosition(), point.getValue());
		}
		return clone;
	}

	private List<TGBendPreset> createPresets(TGActivity activity, TGSongManager songManager) {
		List<TGBendPreset> presets = new ArrayList<>();
		TGFactory factory = songManager.getFactory();

		TGBendPreset preset = new TGBendPreset(activity.getString(R.string.bend_dlg_preset_bend), factory.newEffectBend());
		preset.getBend().addPoint(0,0);
		preset.getBend().addPoint(6, TGEffectBend.SEMITONE_LENGTH * 4);
		preset.getBend().addPoint(12, TGEffectBend.SEMITONE_LENGTH * 4);
		presets.add(preset);

		preset = new TGBendPreset(activity.getString(R.string.bend_dlg_preset_bend_release), factory.newEffectBend());
		preset.getBend().addPoint(0,0);
		preset.getBend().addPoint(3, TGEffectBend.SEMITONE_LENGTH * 4);
		preset.getBend().addPoint(6, TGEffectBend.SEMITONE_LENGTH * 4);
		preset.getBend().addPoint(9,0);
		preset.getBend().addPoint(12,0);
		presets.add(preset);

		preset = new TGBendPreset(activity.getString(R.string.bend_dlg_preset_bend_release_bend), factory.newEffectBend());
		preset.getBend().addPoint(0,0);
		preset.getBend().addPoint(2, TGEffectBend.SEMITONE_LENGTH * 4);
		preset.getBend().addPoint(4, TGEffectBend.SEMITONE_LENGTH * 4);
		preset.getBend().addPoint(6,0);
		preset.getBend().addPoint(8,0);
		preset.getBend().addPoint(10, TGEffectBend.SEMITONE_LENGTH * 4);
		preset.getBend().addPoint(12, TGEffectBend.SEMITONE_LENGTH * 4);
		presets.add(preset);

		preset = new TGBendPreset(activity.getString(R.string.bend_dlg_preset_prebend), factory.newEffectBend());
		preset.getBend().addPoint(0, TGEffectBend.SEMITONE_LENGTH * 4);
		preset.getBend().addPoint(12, TGEffectBend.SEMITONE_LENGTH * 4);
		presets.add(preset);

		preset = new TGBendPreset(activity.getString(R.string.bend_dlg_preset_prebend_release), factory.newEffectBend());
		preset.getBend().addPoint(0, TGEffectBend.SEMITONE_LENGTH * 4);
		preset.getBend().addPoint(4, TGEffectBend.SEMITONE_LENGTH * 4);
		preset.getBend().addPoint(8,0);
		preset.getBend().addPoint(12,0);
		presets.add(preset);

		return presets;
	}

	private TGSelectableItem[] createSelectablePresets(TGActivity activity, List<TGBendPreset> presets) {
		List<TGSelectableItem> items = new ArrayList<>();
		items.add(new TGSelectableItem(null, activity.getString(R.string.global_spinner_select_option)));
		for (TGBendPreset preset : presets) {
			items.add(new TGSelectableItem(preset, preset.getName()));
		}
		return items.toArray(new TGSelectableItem[0]);
	}

	private TGEffectBend findDefaultBend(TGNote note, TGBendPreset defaultPreset) {
		if (note != null && note.getEffect().isBend()) {
			return note.getEffect().getBend();
		}
		return (defaultPreset != null) ? defaultPreset.getBend() : null;
	}

	private TGBendPreset findDefaultPreset(List<TGBendPreset> presets, TGNote note) {
		if (note != null && note.getEffect().isBend()) {
			return null;
		}
		return presets.isEmpty() ? null : presets.get(0);
	}

	private void updateEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectBend effect) {
		TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeBendNoteAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGChangeBendNoteAction.ATTRIBUTE_EFFECT, effect);
		processor.processOnNewThread();
	}
}