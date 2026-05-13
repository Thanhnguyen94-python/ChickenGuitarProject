package app.chickenguitar.android.view.dialog.repeat;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGRepeatAlternativeAction;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;

import java.util.Iterator;

public class TGRepeatAlternativeDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGSongViewController.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGMeasureHeader header = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure().getHeader();
		if (header == null) return;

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

		// Update checkbox state
		for (int i = 0; i < checkBoxes.length; i++) {
			boolean enabled = ((existentEndings & (1 << i)) == 0);
			checkBoxes[i].setEnabled(enabled);
			checkBoxes[i].setChecked(enabled && ((selectedEndings & (1 << i)) != 0));
		}

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Handle custom buttons
//		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button cleanButton = view.findViewById(R.id.btn_clean);
		Button okButton = view.findViewById(R.id.btn_ok);

//		cancelButton.setOnClickListener(v -> {
//			activity.resetDialogState();
//			dialog.dismiss();
//		});

		cleanButton.setOnClickListener(v -> {
			changeRepeatAlternative(activity, song, header, 0);
			activity.resetDialogState();
			dialog.dismiss();
		});

		okButton.setOnClickListener(v -> {
			int repeatAlternative = 0;
			for (int i = 0; i < checkBoxes.length; i++) {
				if (checkBoxes[i].isChecked()) {
					repeatAlternative |= (1 << i);
				}
			}
			changeRepeatAlternative(activity, song, header, repeatAlternative);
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
				params.width = (int) (screenWidth * 0.85f);
			} else {
				// Nếu màn hình lớn hơn 320dp: Chiếm 60% màn hình
				params.width = (int) (screenWidth * 0.50f);
			}

			// Giữ chiều cao tự co dãn theo nội dung
			params.height = WindowManager.LayoutParams.WRAP_CONTENT;

			// Thiết lập độ mờ cho nền phía sau
			params.dimAmount = 0.55f;

			dialog.getWindow().setAttributes(params);
		}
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

	private void changeRepeatAlternative(TGActivity activity, TGSong song, TGMeasureHeader header, int repeatAlternative) {
		TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGRepeatAlternativeAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, header);
		processor.setAttribute(TGRepeatAlternativeAction.ATTRIBUTE_REPEAT_ALTERNATIVE, repeatAlternative);
		processor.processOnNewThread();
	}
}