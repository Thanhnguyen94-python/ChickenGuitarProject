package app.chickenguitar.android.view.dialog.track;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.track.TGSetTrackStringCountAction;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;

/**
 * "So dong" cua be go, dung khuon hop thoai chung cua app (T43).
 *
 * Thay cho {@link TGTrackStringCountDialogController}: ban cu la mot TRANG toan
 * man hinh kieu may tinh voi mot Spinner. O day la mot hop thoai bo goc, mot dong
 * bam -/+ cao 56dp.
 */
public class TGTrackStringCountSheetController implements TGDialogController {

    @Override
    public void showDialog(final TGActivity activity, final TGDialogContext context) {
        final TGTrack track = TGTrackSheetSupport.findTrack(activity, context);
        if (track == null) {
            return;
        }
        final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();

        final TGTrackSheet sheet = new TGTrackSheet(activity,
                R.string.action_track_change_string_count, track.getName());
        final int[] count = new int[] { track.stringCount() };
        rebuild(activity, sheet, count);

        sheet.show(() -> {
            if (count[0] != track.stringCount()) {
                TGActionProcessor processor = new TGActionProcessor(activity.findContext(),
                        TGSetTrackStringCountAction.NAME);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
                processor.setAttribute(TGSetTrackStringCountAction.ATTRIBUTE_STRING_COUNT,
                        Integer.valueOf(count[0]));
                processor.process();
            }
        });
    }

    private void rebuild(final TGActivity activity, final TGTrackSheet sheet, final int[] count) {
        sheet.clearBody();
        sheet.addStepperRow(activity.getString(R.string.action_track_change_string_count),
                String.valueOf(count[0]),
                v -> {
                    if (count[0] > TGTrack.MIN_STRINGS) {
                        count[0]--;
                        rebuild(activity, sheet, count);
                    }
                },
                v -> {
                    if (count[0] < TGTrack.MAX_STRINGS) {
                        count[0]++;
                        rebuild(activity, sheet, count);
                    }
                });
    }
}
