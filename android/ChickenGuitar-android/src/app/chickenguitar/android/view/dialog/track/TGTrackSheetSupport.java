package app.chickenguitar.android.view.dialog.track;

import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.song.models.TGTrack;

/** Tien ich dung chung cho ba hop thoai thuoc ve be (T43). */
final class TGTrackSheetSupport {

    private TGTrackSheetSupport() {
    }

    /**
     * Be ma hop thoai dang lam viec: lay tu dialog context neu nguoi goi co
     * truyen (trang "Cai dat be" luon truyen), khong thi lay be cua con tro.
     */
    static TGTrack findTrack(TGActivity activity, TGDialogContext context) {
        TGTrack track = (context != null
                ? (TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK)
                : null);
        if (track == null) {
            track = TGSongViewController.getInstance(activity.findContext()).getCaret().getTrack();
        }
        return track;
    }
}
