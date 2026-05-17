package app.chickenguitar.android.view.dialog.clef;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.AdapterView;

import androidx.appcompat.app.AlertDialog;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGSelectableItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGChangeClefAction;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;

public class TGClefDialogController implements TGDialogController {

	private AlertDialog dialog;

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		final TGTrack track = TGSongViewController.getInstance(activity.findContext()).getCaret().getTrack();
		if (track == null) return;

		final TGMeasure measure = TGSongViewController.getInstance(activity.findContext()).getCaret().getMeasure();
		if (measure == null) return;

		final int originalClef = measure.getClef();         // Lưu giá trị gốc
		final boolean[] isConfirmed = {false};              // Cờ kiểm soát OK/Cancel

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_clef_dialog, null);

		final Spinner clefSpinner = view.findViewById(R.id.clef_dlg_clef_value);
		final CheckBox applyToEndCheckbox = view.findViewById(R.id.clef_dlg_options_apply_to_end);

		// Clef options
		TGSelectableItem[] clefValues = createClefValues(activity);
		ArrayAdapter<TGSelectableItem> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, clefValues);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		clefSpinner.setAdapter(adapter);

		// Đặt giá trị hiện tại lên spinner
		for (int i = 0; i < clefValues.length; i++) {
			if ((Integer) clefValues[i].getItem() == originalClef) {
				clefSpinner.setSelection(i);
				break;
			}
		}

		applyToEndCheckbox.setChecked(true);   // Mặc định như cũ

		// --- Live Preview: khi thay đổi clef -> cập nhật ngay giao diện ---
		clefSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
				updateLivePreview(activity, measure, clefSpinner);
			}

			@Override
			public void onNothingSelected(AdapterView<?> parent) {
				// Không làm gì
			}
		});

		// (Tuỳ chọn) Nếu muốn checkbox cũng trigger preview (dù không ảnh hưởng đến measure hiện tại)
		// Có thể bỏ qua vì preview chỉ dựa trên giá trị clef.
		// Ở đây giữ nguyên không làm gì thêm.

		// --- Xây dựng dialog ---
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(d -> {
			activity.resetDialogState();
			// Nếu không phải do OK đóng (Cancel, back, click ra ngoài) thì revert về giá trị gốc
			if (!isConfirmed[0]) {
				measure.setClef(originalClef);
				TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
				controller.resetLayout();
				controller.redraw();
			}
		});

		dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// --- Xử lý nút OK ---
		Button okButton = view.findViewById(R.id.btn_ok);
		okButton.setOnClickListener(v -> {
			isConfirmed[0] = true;

			int selectedClef = (Integer) ((TGSelectableItem) clefSpinner.getSelectedItem()).getItem();
			boolean applyToEnd = applyToEndCheckbox.isChecked();

			// Rất quan trọng: khôi phục lại giá trị gốc trước khi gửi action
			// để Undo/Redo ghi nhận chính xác sự thay đổi từ original -> new
			measure.setClef(originalClef);

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeClefAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
			processor.setAttribute(TGChangeClefAction.ATTRIBUTE_CLEF, selectedClef);
			processor.setAttribute(TGChangeClefAction.ATTRIBUTE_APPLY_TO_END, applyToEnd);
			processor.processOnCurrentThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();

		// Điều chỉnh kích thước dialog (giữ nguyên logic cũ)
		if (dialog.getWindow() != null) {
			android.view.WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			android.view.Display display = dialog.getWindow().getWindowManager().getDefaultDisplay();
			android.graphics.Point size = new android.graphics.Point();
			display.getSize(size);
			int screenWidth = size.x;
			float density = dialog.getContext().getResources().getDisplayMetrics().density;
			float thresholdX = 420 * density;
			if (screenWidth < thresholdX) {
				params.width = (int) (screenWidth * 0.85f);
			} else {
				params.width = (int) (screenWidth * 0.50f);
			}
			params.height = android.view.WindowManager.LayoutParams.WRAP_CONTENT;
			params.dimAmount = 0.55f;
			dialog.getWindow().setAttributes(params);
		}
	}

	/**
	 * Cập nhật trực tiếp clef của measure hiện tại và vẽ lại giao diện
	 * (không ghi vào lịch sử Undo, không lưu file)
	 */
	private void updateLivePreview(TGActivity activity, TGMeasure measure, Spinner clefSpinner) {
		if (clefSpinner.getSelectedItem() == null) return;

		int newClef = (Integer) ((TGSelectableItem) clefSpinner.getSelectedItem()).getItem();
		measure.setClef(newClef);

		TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
		controller.resetLayout();
		controller.redraw();
	}

	private TGSelectableItem[] createClefValues(TGActivity activity) {
		return new TGSelectableItem[]{
				new TGSelectableItem(TGMeasure.CLEF_TREBLE, activity.getString(R.string.clef_dlg_clef_value_treble)),
				new TGSelectableItem(TGMeasure.CLEF_BASS, activity.getString(R.string.clef_dlg_clef_value_bass)),
				new TGSelectableItem(TGMeasure.CLEF_TENOR, activity.getString(R.string.clef_dlg_clef_value_tenor)),
				new TGSelectableItem(TGMeasure.CLEF_ALTO, activity.getString(R.string.clef_dlg_clef_value_alto))
		};
	}
}