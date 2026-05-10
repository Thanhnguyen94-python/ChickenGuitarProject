package app.chickenguitar.android.view.dialog.harmonic;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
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
import app.chickenguitar.editor.action.effect.TGChangeHarmonicNoteAction;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.effects.TGEffectHarmonic;

import java.util.ArrayList;
import java.util.List;

public class TGHarmonicDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		final TGBeat beat = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedBeat();
		final TGNote note = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedNote();
		final TGString string = TGSongViewController.getInstance(activity.findContext()).getCaret().getSelectedString();
		final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
		if (measure == null || beat == null || note == null || string == null || songManager == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_harmonic_dialog, null);

		final RadioGroup typeGroup = view.findViewById(R.id.harmonic_dlg_type_group);
		final Spinner dataSpinner = view.findViewById(R.id.harmonic_dlg_data_value);

		// Gán tag cho các radio button
		final RadioButton rbNatural = view.findViewById(R.id.harmonic_dlg_type_nh);
		final RadioButton rbArtificial = view.findViewById(R.id.harmonic_dlg_type_ah);
		final RadioButton rbTapped = view.findViewById(R.id.harmonic_dlg_type_th);
		final RadioButton rbPinch = view.findViewById(R.id.harmonic_dlg_type_ph);
		final RadioButton rbSemi = view.findViewById(R.id.harmonic_dlg_type_sh);

		rbNatural.setTag(TGEffectHarmonic.TYPE_NATURAL);
		rbArtificial.setTag(TGEffectHarmonic.TYPE_ARTIFICIAL);
		rbTapped.setTag(TGEffectHarmonic.TYPE_TAPPED);
		rbPinch.setTag(TGEffectHarmonic.TYPE_PINCH);
		rbSemi.setTag(TGEffectHarmonic.TYPE_SEMI);

		// Kiểm tra natural harmonic có khả dụng không
		boolean isNaturalAvailable = isNaturalHarmonicAvailable(note);
		rbNatural.setEnabled(isNaturalAvailable);

		// Xác định loại harmonic hiện tại
		int currentType = getCurrentType(note, isNaturalAvailable);
		int currentData = (note != null && note.getEffect().isHarmonic()) ? note.getEffect().getHarmonic().getData() : 0;

		// Chọn radio button
		selectRadioByType(typeGroup, currentType);
		updateDataSpinner(activity, dataSpinner, currentType, currentData);

		// Lắng nghe thay đổi loại harmonic
		typeGroup.setOnCheckedChangeListener((group, checkedId) -> {
			int selectedType = getSelectedType(group);
			updateDataSpinner(activity, dataSpinner, selectedType, 0);
		});

		// Tạo AlertDialog với theme custom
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
			int type = getSelectedType(typeGroup);
			int data = findSelectedData(dataSpinner);
			TGEffectHarmonic harmonic = songManager.getFactory().newEffectHarmonic();
			harmonic.setType(type);
			harmonic.setData(data);
			updateEffect(activity, measure, beat, string, harmonic);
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

	private boolean isNaturalHarmonicAvailable(TGNote note) {
		if (note == null) return false;
		int noteValue = note.getValue() % 12;
		for (int[] freq : TGEffectHarmonic.NATURAL_FREQUENCIES) {
			if (noteValue == (freq[0] % 12)) {
				return true;
			}
		}
		return false;
	}

	private int getCurrentType(TGNote note, boolean isNaturalAvailable) {
		if (note != null && note.getEffect().isHarmonic()) {
			return note.getEffect().getHarmonic().getType();
		}
		return isNaturalAvailable ? TGEffectHarmonic.TYPE_NATURAL : TGEffectHarmonic.TYPE_ARTIFICIAL;
	}

	private void selectRadioByType(RadioGroup group, int type) {
		for (int i = 0; i < group.getChildCount(); i++) {
			View child = group.getChildAt(i);
			if (child instanceof RadioButton) {
				RadioButton rb = (RadioButton) child;
				if (rb.getTag() != null && (int) rb.getTag() == type) {
					rb.setChecked(true);
					break;
				}
			}
		}
	}

	private int getSelectedType(RadioGroup group) {
		int checkedId = group.getCheckedRadioButtonId();
		if (checkedId != -1) {
			RadioButton rb = group.findViewById(checkedId);
			if (rb != null && rb.getTag() != null) {
				return (int) rb.getTag();
			}
		}
		return TGEffectHarmonic.TYPE_NATURAL;
	}

	private void updateDataSpinner(TGActivity activity, Spinner spinner, int type, int currentData) {
		List<TGSelectableItem> items = new ArrayList<>();
		if (type != TGEffectHarmonic.TYPE_NATURAL) {
			String label = getTypeLabel(type);
			for (int i = 0; i < TGEffectHarmonic.NATURAL_FREQUENCIES.length; i++) {
				String display = label + "(" + TGEffectHarmonic.NATURAL_FREQUENCIES[i][0] + ")";
				items.add(new TGSelectableItem(i, display));
			}
		}
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, items);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spinner.setAdapter(adapter);
		spinner.setEnabled(!items.isEmpty());
		spinner.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);

		if (!items.isEmpty()) {
			// Tìm vị trí của currentData
			int position = 0;
			for (int i = 0; i < items.size(); i++) {
				if ((Integer) items.get(i).getItem() == currentData) {
					position = i;
					break;
				}
			}
			spinner.setSelection(position);
		}
	}

	private int findSelectedData(Spinner spinner) {
		TGSelectableItem item = (TGSelectableItem) spinner.getSelectedItem();
		return (item != null) ? (Integer) item.getItem() : 0;
	}

	private String getTypeLabel(int type) {
		switch (type) {
			case TGEffectHarmonic.TYPE_NATURAL: return TGEffectHarmonic.KEY_NATURAL;
			case TGEffectHarmonic.TYPE_ARTIFICIAL: return TGEffectHarmonic.KEY_ARTIFICIAL;
			case TGEffectHarmonic.TYPE_TAPPED: return TGEffectHarmonic.KEY_TAPPED;
			case TGEffectHarmonic.TYPE_PINCH: return TGEffectHarmonic.KEY_PINCH;
			case TGEffectHarmonic.TYPE_SEMI: return TGEffectHarmonic.KEY_SEMI;
			default: return "";
		}
	}

	private void updateEffect(TGActivity activity, TGMeasure measure, TGBeat beat, TGString string, TGEffectHarmonic effect) {
		TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeHarmonicNoteAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGChangeHarmonicNoteAction.ATTRIBUTE_EFFECT, effect);
		processor.processOnNewThread();
	}
}