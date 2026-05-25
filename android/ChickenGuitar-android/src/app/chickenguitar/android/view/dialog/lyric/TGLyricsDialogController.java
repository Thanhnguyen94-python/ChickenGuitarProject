package app.chickenguitar.android.view.dialog.lyric;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;

import com.google.android.gms.ads.AdView;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.track.TGSetTrackLyricsAction;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGLyric;
import app.chickenguitar.song.models.TGTrack;

public class TGLyricsDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		final TGTrack track = TGSongViewController.getInstance(activity.findContext()).getCaret().getTrack();
		if (track == null) return;

		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.dialog_track_lyrics, null);
		final EditText lyricsInput = view.findViewById(R.id.dialog_lyrics_text);

		if (track.getLyrics() != null) {
			lyricsInput.setText(track.getLyrics().getLyrics());
		}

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

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view); // Không setTitle, không set buttons
		builder.setOnDismissListener(dialog -> activity.resetDialogState());
		AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}
		Button saveButton = view.findViewById(R.id.btn_save);
		saveButton.setOnClickListener(v -> {
			TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
			TGLyric newLyric = songManager.getFactory().newLyric();
			newLyric.setLyrics(lyricsInput.getText().toString());
			newLyric.setFrom(track.getLyrics() != null ? track.getLyrics().getFrom() : 1);

			TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGSetTrackLyricsAction.NAME);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_LYRIC, newLyric);
			processor.setOnFinish(() -> activity.runOnUiThread(() -> {
				TGSongViewController.getInstance(activity.findContext()).getLayout().updateSong();
				TGSongViewController.getInstance(activity.findContext()).redraw();
			}));
			processor.processOnCurrentThread();

			activity.resetDialogState();
			dialog.dismiss();
		});

		dialog.show();
		// điều chỉnh kích thước dialog
		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}
}