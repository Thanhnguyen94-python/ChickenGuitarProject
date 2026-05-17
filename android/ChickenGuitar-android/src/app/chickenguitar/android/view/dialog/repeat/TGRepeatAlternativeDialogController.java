package app.chickenguitar.android.view.dialog.repeat;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGRepeatAlternativeAction;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;

import java.util.Iterator;

public class TGRepeatAlternativeDialogController implements TGDialogController {

	private AlertDialog dialog;

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGSongViewController.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader header = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getHeader();
		if (header == null) return;

		final int originalRepeatAlternative = header.getRepeatAlternative();   // Lưu giá trị gốc
		final boolean[] isConfirmed = {false};                                 // Cờ kiểm soát OK/Cancel

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_repeat_alternative, null);

		final CheckBox[] checkBoxes = new CheckBox[]{
				view.findViewById(R.id.repeat_alternative_dlg_alt_1),
				view.findViewById(R.id.repeat_alternative_dlg_alt_2),
				view.findViewById(R.id.repeat_alternative_dlg_alt_3),
				view.findViewById(R.id.repeat_alternative_dlg_alt_4),
				view.findViewById(R.id.repeat_alternative_dlg_alt_5),
				view.findViewById(R.id.repeat_alternative_dlg_alt_6),
				view.findViewById(R.id.repeat_alternative_dlg_alt_7),
				view.findViewById(R.id.repeat_alternative_dlg_alt_8)
		};

		// Calculate existent endings (already used before this measure)
		int existentEndings = getExistentEndings(song, header);
		int selectedEndings = (header.getRepeatAlternative() > 0) ? header.getRepeatAlternative() : getDefaultEndings(existentEndings);

		// Update checkbox state (enabled and checked)
		for (int i = 0; i < checkBoxes.length; i++) {
			boolean enabled = ((existentEndings & (1 << i)) == 0);
			checkBoxes[i].setEnabled(enabled);
			checkBoxes[i].setChecked(enabled && ((selectedEndings & (1 << i)) != 0));
		}

		// --- Live Preview: khi checkbox thay đổi -> cập nhật ngay giao diện ---
		CompoundButton.OnCheckedChangeListener previewListener = new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				updateLivePreview(activity, header, checkBoxes);
			}
		};
		for (CheckBox cb : checkBoxes) {
			cb.setOnCheckedChangeListener(previewListener);
		}

		// --- Xây dựng dialog ---
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(d -> {
			activity.resetDialogState();
			// Nếu không phải do OK hoặc Clean đóng (Cancel, back, click ra ngoài) thì revert về giá trị gốc
			if (!isConfirmed[0]) {
				header.setRepeatAlternative(originalRepeatAlternative);
				TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
				controller.resetLayout();
				controller.redraw();
			}
		});

		dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// --- Xử lý nút Clean (xóa tất cả lựa chọn, preview ngay, không đóng dialog) ---
		Button cleanButton = view.findViewById(R.id.btn_clean);
		cleanButton.setOnClickListener(v -> {
			for (CheckBox cb : checkBoxes) {
				if (cb.isEnabled()) {
					cb.setChecked(false);
				}
			}
			// updateLivePreview đã được gọi qua listener, nhưng gọi lại để chắc chắn
			updateLivePreview(activity, header, checkBoxes);
		});

		// --- Xử lý nút OK ---
		Button okButton = view.findViewById(R.id.btn_ok);
		okButton.setOnClickListener(v -> {
			isConfirmed[0] = true;

			int newRepeatAlternative = 0;
			for (int i = 0; i < checkBoxes.length; i++) {
				if (checkBoxes[i].isChecked()) {
					newRepeatAlternative |= (1 << i);
				}
			}

			// Rất quan trọng: khôi phục lại giá trị gốc trước khi gửi action
			// để Undo/Redo ghi nhận chính xác sự thay đổi từ original -> new
			header.setRepeatAlternative(originalRepeatAlternative);

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGRepeatAlternativeAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, header);
			processor.setAttribute(TGRepeatAlternativeAction.ATTRIBUTE_REPEAT_ALTERNATIVE, newRepeatAlternative);
			processor.processOnNewThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}

	/**
	 * Cập nhật trực tiếp repeatAlternative của header hiện tại và vẽ lại giao diện
	 * (không ghi vào lịch sử Undo, không lưu file)
	 */
	private void updateLivePreview(TGActivity activity, TGMeasureHeader header, CheckBox[] checkBoxes) {
		int repeatAlternative = 0;
		for (int i = 0; i < checkBoxes.length; i++) {
			if (checkBoxes[i].isChecked()) {
				repeatAlternative |= (1 << i);
			}
		}
		header.setRepeatAlternative(repeatAlternative);

		TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
		controller.resetLayout();
		controller.redraw();
	}

	private int getExistentEndings(TGSong song, TGMeasureHeader measureHeader) {
		int existentEndings = 0;
		Iterator<TGMeasureHeader> it = song.getMeasureHeaders();
		while (it.hasNext()) {
			TGMeasureHeader header = it.next();
			if (header.getNumber() == measureHeader.getNumber()) {
				break;
			}
			if (header.isRepeatOpen()) {
				existentEndings = 0;
			}
			existentEndings |= header.getRepeatAlternative();
		}
		return existentEndings;
	}

	private int getDefaultEndings(int existentEndings) {
		for (int i = 0; i < 8; i++) {
			if ((existentEndings & (1 << i)) == 0) {
				return (1 << i);
			}
		}
		return -1;
	}
}