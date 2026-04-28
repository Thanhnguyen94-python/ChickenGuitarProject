package app.chickenguitar.android.view.dialog.track;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.track.TGSetTrackLyricsAction;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGLyric;
import app.chickenguitar.song.models.TGTrack;

public class TGLyricsDialogController implements TGDialogController {

	public TGLyricsDialogController() {
	}

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGTrack track = (TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);
		if (track == null) {
			return;
		}

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.dialog_track_lyrics, null);

		final EditText lyricsInput = (EditText) view.findViewById(R.id.dialog_lyrics_text);

		if (track.getLyrics() != null) {
			lyricsInput.setText(track.getLyrics().getLyrics());
		}

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.track_lyrics_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				TGSongManager songManager = (TGSongManager) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG_MANAGER);
				if (songManager == null) {
					songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
				}
				TGLyric newLyric = songManager.getFactory().newLyric();
				newLyric.setLyrics(lyricsInput.getText().toString());
				if( track.getLyrics() != null ) {
					newLyric.setFrom(track.getLyrics().getFrom());
				} else {
					newLyric.setFrom(1);
				}

				TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGSetTrackLyricsAction.NAME);
				processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
				processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_LYRIC, newLyric);
				processor.setOnFinish(new Runnable() {
					@Override
					public void run() {
						activity.runOnUiThread(new Runnable() {
							@Override
							public void run() {
								TGSongViewController controller = TGSongViewController.getInstance(activity.findContext());
								controller.getLayout().updateSong();
								controller.redraw();
							}
						});
					}
				});
				// Sử dụng processOnCurrentThread để đảm bảo hành động thực thi đồng bộ với logic lưu của Android Studio hoặc xử lý undo
				processor.processOnCurrentThread();
			}
		});
		builder.setNegativeButton(R.string.global_button_cancel, null);
		AlertDialog dialog = builder.create();

		// Thiết lập nền cửa sổ thành trong suốt để thấy được góc bo của drawable
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		dialog.show();
	}
}
