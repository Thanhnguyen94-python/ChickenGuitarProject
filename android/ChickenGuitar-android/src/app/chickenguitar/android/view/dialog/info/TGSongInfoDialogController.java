package app.chickenguitar.android.view.dialog.info;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;
import android.widget.Button;
import android.widget.EditText;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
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

		// Ánh xạ các EditText
		final EditText nameEdit = view.findViewById(R.id.song_properties_dlg_name_value);
		final EditText artistEdit = view.findViewById(R.id.song_properties_dlg_artist_value);
		final EditText albumEdit = view.findViewById(R.id.song_properties_dlg_album_value);
		final EditText authorEdit = view.findViewById(R.id.song_properties_dlg_author_value);
		final EditText dateEdit = view.findViewById(R.id.song_properties_dlg_date_value);
		final EditText copyrightEdit = view.findViewById(R.id.song_properties_dlg_copyright_value);
		final EditText writerEdit = view.findViewById(R.id.song_properties_dlg_writer_value);
		final EditText transcriberEdit = view.findViewById(R.id.song_properties_dlg_transcriber_value);
		final EditText commentsEdit = view.findViewById(R.id.song_properties_dlg_comments_value);

		// Gán giá trị hiện tại
		nameEdit.setText(song.getName());
		artistEdit.setText(song.getArtist());
		albumEdit.setText(song.getAlbum());
		authorEdit.setText(song.getAuthor());
		dateEdit.setText(song.getDate());
		copyrightEdit.setText(song.getCopyright());
		writerEdit.setText(song.getWriter());
		transcriberEdit.setText(song.getTranscriber());
		commentsEdit.setText(song.getComments());

		// Xử lý banner quảng cáo
		FrameLayout bannerContainer = view.findViewById(R.id.adContainerDialog);
		PremiumStatusRepository premiumRepo = PremiumStatusRepository.getInstance(activity);

		if (!premiumRepo.isPremium().getValue()) {
			AdManager adManager = AdManager.getInstance(activity);
			AdView adView = adManager.createAndLoadBannerAdView(bannerContainer);
//			AdView adView = adManager.createBannerAdView(bannerContainer);
//			bannerContainer.addView(adView);
//			adView.loadAd(new AdRequest.Builder().build());
			bannerContainer.setVisibility(View.VISIBLE);
		} else {
			bannerContainer.setVisibility(View.GONE);
		}

		// Tạo dialog
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		Button saveButton = view.findViewById(R.id.btn_save);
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
					activity.updateSongTitle();
				});
			});

			processor.processOnNewThread();
			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();
		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}
}