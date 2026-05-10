package app.chickenguitar.android.view.dialog.info;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.composition.TGChangeInfoAction;
import app.chickenguitar.song.models.TGSong;

public class TGSongInfoDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
		if (song == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_song_info, null);

		final EditText nameEdit = view.findViewById(R.id.song_properties_dlg_name_value);
		final EditText artistEdit = view.findViewById(R.id.song_properties_dlg_artist_value);
		final EditText albumEdit = view.findViewById(R.id.song_properties_dlg_album_value);
		final EditText authorEdit = view.findViewById(R.id.song_properties_dlg_author_value);
		final EditText dateEdit = view.findViewById(R.id.song_properties_dlg_date_value);
		final EditText copyrightEdit = view.findViewById(R.id.song_properties_dlg_copyright_value);
		final EditText writerEdit = view.findViewById(R.id.song_properties_dlg_writer_value);
		final EditText transcriberEdit = view.findViewById(R.id.song_properties_dlg_transcriber_value);
		final EditText commentsEdit = view.findViewById(R.id.song_properties_dlg_comments_value);

		// Gán giá trị hiện tại của bài hát
		nameEdit.setText(song.getName());
		artistEdit.setText(song.getArtist());
		albumEdit.setText(song.getAlbum());
		authorEdit.setText(song.getAuthor());
		dateEdit.setText(song.getDate());
		copyrightEdit.setText(song.getCopyright());
		writerEdit.setText(song.getWriter());
		transcriberEdit.setText(song.getTranscriber());
		commentsEdit.setText(song.getComments());

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Xử lý nút từ layout
		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button saveButton = view.findViewById(R.id.btn_save);

		cancelButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});

		saveButton.setOnClickListener(v -> {
			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGChangeInfoAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
			processor.setAttribute(TGChangeInfoAction.ATTRIBUTE_NAME, nameEdit.getText().toString());
			processor.setAttribute(TGChangeInfoAction.ATTRIBUTE_ARTIST, artistEdit.getText().toString());
			processor.setAttribute(TGChangeInfoAction.ATTRIBUTE_ALBUM, albumEdit.getText().toString());
			processor.setAttribute(TGChangeInfoAction.ATTRIBUTE_AUTHOR, authorEdit.getText().toString());
			processor.setAttribute(TGChangeInfoAction.ATTRIBUTE_DATE, dateEdit.getText().toString());
			processor.setAttribute(TGChangeInfoAction.ATTRIBUTE_COPYRIGHT, copyrightEdit.getText().toString());
			processor.setAttribute(TGChangeInfoAction.ATTRIBUTE_WRITER, writerEdit.getText().toString());
			processor.setAttribute(TGChangeInfoAction.ATTRIBUTE_TRANSCRIBER, transcriberEdit.getText().toString());
			processor.setAttribute(TGChangeInfoAction.ATTRIBUTE_COMMENTS, commentsEdit.getText().toString());

			processor.setOnFinish(() -> {
				activity.runOnUiThread(() -> {
					activity.updateSongTitle(); // cập nhật title trên ActionBar
					// TGSongViewController.getInstance(activity.findContext()).redraw(); // nếu cần
				});
			});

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
			float thresholdX = 450 * density;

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
}