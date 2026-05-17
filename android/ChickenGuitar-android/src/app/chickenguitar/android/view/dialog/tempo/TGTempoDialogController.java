package app.chickenguitar.android.view.dialog.tempo;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.AdapterView;

import androidx.appcompat.app.AlertDialog;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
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

		// 1. Lưu lại các giá trị gốc để có thể revert nếu người dùng Cancel/Dismiss
		final int originalRawValue = currentTempo.getRawValue();
		final int originalBase = currentTempo.getBase();
		final boolean originalDotted = currentTempo.isDotted();

		// Cờ kiểm soát việc xác nhận lưu
		final boolean[] isConfirmed = {false};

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

		// --- Lắng nghe sự kiện để Live Preview ---
		tempoSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
				updateLivePreview(activity, currentTempo, tempoSpinner, tempoBaseGroup);
			}

			@Override
			public void onNothingSelected(AdapterView<?> parent) {
			}
		});

		tempoBaseGroup.setOnCheckedChangeListener((group, checkedId) -> {
			updateLivePreview(activity, currentTempo, tempoSpinner, tempoBaseGroup);
		});

		// --- Apply to RadioGroup ---
		final RadioGroup applyGroup = view.findViewById(R.id.tempo_dlg_options_group);
		RadioButton applyToSong = view.findViewById(R.id.tempo_dlg_options_apply_to_song);
		applyToSong.setChecked(true); // default

		// --- Build dialog (custom theme, no title from builder) ---
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);

		// Xử lý khi dismiss dialog (click ra ngoài hoặc bấm nút back)
		builder.setOnDismissListener(d -> {
			activity.resetDialogState();
			// Nếu tắt dialog mà không qua nút OK, tiến hành revert về giá trị ban đầu
			if (!isConfirmed[0]) {
				currentTempo.setValueBase(originalRawValue, originalBase, originalDotted);
				TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
				controller.resetLayout();
				controller.redraw();
			}
		});

		this.dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// --- Handle custom buttons ---
		Button okButton = view.findViewById(R.id.btn_ok);
		okButton.setOnClickListener(v -> {
			// Đánh dấu đã xác nhận để DismissListener không bị revert data
			isConfirmed[0] = true;

			int selectedTempoValue = (Integer) tempoSpinner.getSelectedItem();
			int selectedBaseIndex = tempoBaseGroup.getCheckedRadioButtonId();
			int selectedBase = tempoBase[selectedBaseIndex].getBase();
			boolean isDotted = tempoBase[selectedBaseIndex].isDotted();
			int applyTo = getApplyToValue(applyGroup);

			// RẤT QUAN TRỌNG: Trả lại data gốc trước khi gọi ActionProcessor
			// Điều này giúp hệ thống Undo/Redo ghi nhận sự thay đổi từ "Original State -> New State" một cách chính xác
			currentTempo.setValueBase(originalRawValue, originalBase, originalDotted);

			// Gửi Action thay đổi vĩnh viễn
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

		// điều chỉnh kích thước dialog
		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}

	/**
	 * Hàm cập nhật Tablature ngay lập tức nhưng không ghi vào file / Action History (Visual only)
	 */
	private void updateLivePreview(TGActivity activity, TGTempo currentTempo, Spinner tempoSpinner, RadioGroup tempoBaseGroup) {
		if (tempoSpinner.getSelectedItem() == null || tempoBaseGroup.getCheckedRadioButtonId() == -1) {
			return;
		}

		int selectedTempoValue = (Integer) tempoSpinner.getSelectedItem();
		int selectedBaseIndex = tempoBaseGroup.getCheckedRadioButtonId();

		if (selectedBaseIndex >= 0 && selectedBaseIndex < tempoBase.length) {
			int selectedBase = tempoBase[selectedBaseIndex].getBase();
			boolean isDotted = tempoBase[selectedBaseIndex].isDotted();

			// Thay đổi data trực tiếp trong object trên memory
			currentTempo.setValueBase(selectedTempoValue, selectedBase, isDotted);

			// Ra lệnh vẽ lại giao diện (không sinh ra Undo rác và không phát âm thanh)
			TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
			controller.resetLayout();
			controller.redraw();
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
