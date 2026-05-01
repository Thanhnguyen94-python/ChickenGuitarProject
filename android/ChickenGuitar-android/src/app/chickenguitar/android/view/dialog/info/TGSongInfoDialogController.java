package app.chickenguitar.android.view.dialog.info;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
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
		builder.setTitle(R.string.song_properties_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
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

			// Thêm callback khi action hoàn tất
			processor.setOnFinish(() -> {
				activity.runOnUiThread(() -> {
					activity.updateSongTitle();                 // cập nhật title trên ActionBar
//					TGSongViewController.getInstance(activity.findContext()).redraw(); // nếu cần vẽ lại bảng nhạc
				});
			});

			processor.processOnNewThread();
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
}