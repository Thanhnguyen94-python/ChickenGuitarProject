package app.chickenguitar.android.view.dialog.tempo;

//import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGChangeTempoRangeAction;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTempo;
import app.chickenguitar.song.models.TGTempoBase;

public class TGTempoDialogController implements TGDialogController {

	private static final TGTempoBase[] tempoBase = TGTempoBase.getTempoBases();
	private AlertDialog dialog;

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader header = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getHeader();
		if (header == null) return;

		final TGTempo currentTempo = header.getTempo();

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_tempo_dialog, null);

		// --- Tempo base RadioGroup (dynamic) ---
		final RadioGroup tempoBaseGroup = view.findViewById(R.id.tempo_dlg_tempo_base);
		// Remove any existing views to avoid duplication if the layout is reused
		tempoBaseGroup.removeAllViews();
		final RadioButton[] tempoBaseButtons = new RadioButton[tempoBase.length];
		for (int i = 0; i < tempoBase.length; i++) {
			tempoBaseButtons[i] = new RadioButton(activity);
			tempoBaseGroup.addView(tempoBaseButtons[i]);
			tempoBaseButtons[i].setId(i);

			// Xử lý lấy Icon ID
			String iconName = "duration_" + tempoBase[i].getBase();
			if (tempoBase[i].isDotted()) iconName += "dotted";
			int iconId = activity.getResources().getIdentifier(iconName, "drawable", activity.getPackageName());

			if (iconId != 0) {
				Drawable icon = activity.getResources().getDrawable(iconId, activity.getTheme());

				// Lấy màu từ Theme (colorOnSurface)
				android.util.TypedValue typedValue = new android.util.TypedValue();
				int color = android.graphics.Color.GRAY; // Màu mặc định nếu không tìm thấy theme

				// Thử tìm màu colorOnSurface trong theme
				if (activity.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurface, typedValue, true)) {
					color = typedValue.data;
				}

				// Áp dụng màu cho Icon (Tint)
				tempoBaseButtons[i].setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(color));
				tempoBaseButtons[i].setCompoundDrawablesWithIntrinsicBounds(icon, null, null, null);

				// Áp dụng màu cho Chữ
				tempoBaseButtons[i].setTextColor(color);
			}

			String buttonText = " 1/" + tempoBase[i].getBase();
			if (tempoBase[i].isDotted()) buttonText += "•";
			tempoBaseButtons[i].setText(buttonText);

			if (currentTempo.getBase() == tempoBase[i].getBase() && currentTempo.isDotted() == tempoBase[i].isDotted()) {
				tempoBaseButtons[i].setChecked(true);
			}
		}

		// --- Spinner for tempo value ---
		Spinner tempoSpinner = view.findViewById(R.id.tempo_dlg_tempo_value);
		Integer[] tempoValues = createTempoValues();
		ArrayAdapter<Integer> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, tempoValues);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		tempoSpinner.setAdapter(adapter);
		tempoSpinner.setSelection(getPosition(tempoValues, currentTempo.getRawValue()));

		// --- Apply to RadioGroup ---
		final RadioGroup applyGroup = view.findViewById(R.id.tempo_dlg_options_group);
		RadioButton applyToSong = view.findViewById(R.id.tempo_dlg_options_apply_to_song);
		applyToSong.setChecked(true); // default

		// --- Build dialog (custom theme, no title from builder) ---
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(d -> activity.resetDialogState());
		this.dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// --- Handle custom buttons ---
		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button okButton = view.findViewById(R.id.btn_ok);
		cancelButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});
		okButton.setOnClickListener(v -> {
			int selectedTempoValue = (Integer) tempoSpinner.getSelectedItem();
			int selectedBaseIndex = tempoBaseGroup.getCheckedRadioButtonId();
			int selectedBase = tempoBase[selectedBaseIndex].getBase();
			boolean isDotted = tempoBase[selectedBaseIndex].isDotted();
			int applyTo = getApplyToValue(applyGroup);

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeTempoRangeAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, header);
			processor.setAttribute(TGChangeTempoRangeAction.ATTRIBUTE_TEMPO, selectedTempoValue);
			processor.setAttribute(TGChangeTempoRangeAction.ATTRIBUTE_TEMPO_BASE, selectedBase);
			processor.setAttribute(TGChangeTempoRangeAction.ATTRIBUTE_TEMPO_BASE_DOTTED, isDotted);
			processor.setAttribute(TGChangeTempoRangeAction.ATTRIBUTE_APPLY_TO, applyTo);
			processor.processOnNewThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();

			// 1. Lấy kích thước màn hình thực tế (pixel)
			android.view.Display display = dialog.getWindow().getWindowManager().getDefaultDisplay();
			android.graphics.Point size = new android.graphics.Point();
			display.getSize(size);
			int screenWidth = size.x;

			// 2. Thiết lập ngưỡng X = 320dp và quy đổi sang pixel
			float density = dialog.getContext().getResources().getDisplayMetrics().density;
			float thresholdX = 420 * density;

			// 3. Logic điều chỉnh Width dựa trên ngưỡng X
			if (screenWidth < thresholdX) {
				// Nếu màn hình bé hơn 320dp: Mở rộng tối đa (95%)
				params.width = (int) (screenWidth * 0.95f);
			} else {
				// Nếu màn hình lớn hơn 320dp: Chiếm 60% màn hình
				params.width = (int) (screenWidth * 0.60f);
			}

			// Giữ chiều cao tự co dãn theo nội dung
			params.height = WindowManager.LayoutParams.WRAP_CONTENT;

			// Thiết lập độ mờ cho nền phía sau
			params.dimAmount = 0.55f;

			dialog.getWindow().setAttributes(params);
		}
	}

	private Integer[] createTempoValues() {
		int length = TGChangeTempoRangeAction.MAX_TEMPO - TGChangeTempoRangeAction.MIN_TEMPO + 1;
		Integer[] items = new Integer[length];
		for (int i = 0; i < length; i++) {
			items[i] = TGChangeTempoRangeAction.MIN_TEMPO + i;
		}
		return items;
	}

	private int getPosition(Integer[] array, int value) {
		for (int i = 0; i < array.length; i++) {
			if (array[i] == value) return i;
		}
		return 0;
	}

	private int getApplyToValue(RadioGroup group) {
		int checkedId = group.getCheckedRadioButtonId();
		if (checkedId == R.id.tempo_dlg_options_apply_to_song) {
			return TGChangeTempoRangeAction.APPLY_TO_ALL;
		} else if (checkedId == R.id.tempo_dlg_options_apply_to_end) {
			return TGChangeTempoRangeAction.APPLY_TO_END;
		} else if (checkedId == R.id.tempo_dlg_options_apply_to_next_marker) {
			return TGChangeTempoRangeAction.APPLY_TO_NEXT;
		}
		return TGChangeTempoRangeAction.APPLY_TO_ALL;
	}
}