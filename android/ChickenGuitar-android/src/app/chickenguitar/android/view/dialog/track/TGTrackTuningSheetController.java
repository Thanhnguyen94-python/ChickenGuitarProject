package app.chickenguitar.android.view.dialog.track;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.track.TGChangeTrackTuningAction;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGTrack;

/**
 * "Len day" dung khuon hop thoai chung cua app (T43).
 *
 * Thay cho {@link TGTrackTuningDialogController}: ban cu la mot TRANG toan man
 * hinh (Spinner "-- Presets --" RONG, danh sach chu, phai NHAN GIU mot dong roi
 * tim nut but chi tren thanh tac vu moi sua duoc mot day - khong ai doan ra).
 * O day moi day la mot dong bam -/+ nua cung, cong mot dong "So day" va mot dong
 * "Dich giong (capo)" cung kieu.
 *
 * Bang gia tri day theo TGTrack: `strings.get(0)` la DAY 1 (day cao nhat).
 */
public class TGTrackTuningSheetController implements TGDialogController {

    @Override
    public void showDialog(final TGActivity activity, final TGDialogContext context) {
        final TGTrack track = TGTrackSheetSupport.findTrack(activity, context);
        if (track == null) {
            return;
        }
        final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
        if (songManager == null) {
            return;
        }

        final List<Integer> values = new ArrayList<Integer>();
        for (int i = 0; i < track.stringCount(); i++) {
            values.add(Integer.valueOf(track.getString(i + 1).getValue()));
        }
        final int[] offset = new int[] { track.getOffset() };

        final TGTrackSheet sheet = new TGTrackSheet(activity,
                R.string.action_track_change_tuning, track.getName());
        rebuild(activity, sheet, values, offset);

        sheet.show(() -> {
            List<TGString> strings = new ArrayList<TGString>();
            for (int i = 0; i < values.size(); i++) {
                strings.add(TGSongManager.newString(songManager.getFactory(), (i + 1),
                        values.get(i).intValue()));
            }
            TGActionProcessor processor = new TGActionProcessor(activity.findContext(),
                    TGChangeTrackTuningAction.NAME);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
            processor.setAttribute(TGChangeTrackTuningAction.ATTRIBUTE_STRINGS, strings);
            if (offset[0] != track.getOffset()) {
                processor.setAttribute(TGChangeTrackTuningAction.ATTRIBUTE_OFFSET,
                        Integer.valueOf(offset[0]));
            }
            processor.process();
        });
    }

    private void rebuild(final TGActivity activity, final TGTrackSheet sheet,
                         final List<Integer> values, final int[] offset) {
        sheet.clearBody();

        sheet.addStepperRow(activity.getString(R.string.track_sheet_string_count_label),
                String.valueOf(values.size()),
                v -> {
                    if (values.size() > TGTrack.MIN_STRINGS) {
                        values.remove(values.size() - 1);
                        rebuild(activity, sheet, values, offset);
                    }
                },
                v -> {
                    if (values.size() < TGTrack.MAX_STRINGS) {
                        // Day moi them vao la day TRAM nhat: thap hon day cuoi mot
                        // quang bon (5 nua cung) - dung cach bass 5 day them day B.
                        int last = values.get(values.size() - 1).intValue();
                        values.add(Integer.valueOf(Math.max(0, last - 5)));
                        rebuild(activity, sheet, values, offset);
                    }
                });

        for (int i = 0; i < values.size(); i++) {
            final int index = i;
            sheet.addStepperRow(
                    activity.getString(R.string.track_sheet_string_label, Integer.valueOf(i + 1)),
                    TGTrackTuningLabel.valueOf(values.get(i), true),
                    v -> {
                        int value = values.get(index).intValue();
                        if (value > 0) {
                            values.set(index, Integer.valueOf(value - 1));
                            rebuild(activity, sheet, values, offset);
                        }
                    },
                    v -> {
                        int value = values.get(index).intValue();
                        if (value < 127) {
                            values.set(index, Integer.valueOf(value + 1));
                            rebuild(activity, sheet, values, offset);
                        }
                    });
        }

        sheet.addStepperRow(activity.getString(R.string.track_sheet_offset_label),
                String.valueOf(offset[0]),
                v -> {
                    if (offset[0] > TGTrack.MIN_OFFSET) {
                        offset[0]--;
                        rebuild(activity, sheet, values, offset);
                    }
                },
                v -> {
                    if (offset[0] < TGTrack.MAX_OFFSET) {
                        offset[0]++;
                        rebuild(activity, sheet, values, offset);
                    }
                });
    }
}
