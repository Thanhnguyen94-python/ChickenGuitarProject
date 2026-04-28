package app.chickenguitar.android.view.dialog.repeat;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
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

		// Tính existentEndings (các endings đã được dùng trước đó)
		int existentEndings = getExistentEndings(song, header);
		int selectedEndings = (header.getRepeatAlternative() > 0) ? header.getRepeatAlternative() : getDefaultEndings(existentEndings);

		// Cập nhật trạng thái các checkbox
		for (int i = 0; i < checkBoxes.length; i++) {
			boolean enabled = ((existentEndings & (1 << i)) == 0);
			checkBoxes[i].setEnabled(enabled);
			checkBoxes[i].setChecked(enabled && ((selectedEndings & (1 << i)) != 0));
		}

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.repeat_alternative_dlg_title);
		builder.setView(view);

		// Nút Clean (xóa tất cả)
		builder.setNeutralButton(R.string.global_button_clean, (dialog, which) -> {
			changeRepeatAlternative(activity, song, header, 0);
			activity.resetDialogState();
		});

		// Nút OK
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
			int repeatAlternative = 0;
			for (int i = 0; i < checkBoxes.length; i++) {
				if (checkBoxes[i].isChecked()) {
					repeatAlternative |= (1 << i);
				}
			}
			changeRepeatAlternative(activity, song, header, repeatAlternative);
			activity.resetDialogState();
		});

		builder.setNegativeButton(R.string.global_button_cancel, (dialog, which) -> activity.resetDialogState());
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		// Thiết lập nền cửa sổ thành trong suốt để thấy được góc bo của drawable
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		dialog.show();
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