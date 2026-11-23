package app.chickenguitar.android.view.dialog.track;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.channel.TGUpdateChannelAction;
import app.chickenguitar.editor.action.track.TGSetTrackChannelAction;
import app.chickenguitar.player.base.MidiInstrument;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGChannel;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;

/**
 * "Nhac cu" dung khuon hop thoai chung cua app (T43).
 *
 * Thay cho {@link TGTrackChannelDialogController}: ban cu la mot TRANG toan man
 * hinh chi co mot Spinner ten KENH, con muon doi TIENG that su thi phai bam tiep
 * mot nut tren thanh tac vu de sang mot trang khac nua (va trang do dang lam
 * CHET APP - xem `view_channel_list_item.xml`).
 *
 * O day gop lai mot cho: chon kenh cua be, va chon thang TIENG (program MIDI)
 * cua kenh dang chon. Hai viec do la tat ca nhung gi nguoi soan nhac can.
 */
public class TGTrackChannelSheetController implements TGDialogController {

    @Override
    public void showDialog(final TGActivity activity, final TGDialogContext context) {
        final TGTrack track = TGTrackSheetSupport.findTrack(activity, context);
        if (track == null) {
            return;
        }
        final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
        final TGSongManager songManager = TGDocumentManager.getInstance(activity.findContext()).getSongManager();
        if (song == null || songManager == null) {
            return;
        }

        final List<TGChannel> channels = new ArrayList<TGChannel>();
        Iterator<TGChannel> it = songManager.getChannels(song).iterator();
        while (it.hasNext()) {
            channels.add(it.next());
        }
        if (channels.isEmpty()) {
            return;
        }

        final TGChannel[] selected = new TGChannel[] { findChannel(channels, track.getChannelId()) };
        if (selected[0] == null) {
            selected[0] = channels.get(0);
        }
        final short[] program = new short[] { selected[0].getProgram() };

        final TGTrackSheet sheet = new TGTrackSheet(activity,
                R.string.action_track_set_channel, track.getName());
        rebuild(activity, sheet, channels, selected, program);

        sheet.show(() -> {
            if (selected[0].getProgram() != program[0]) {
                TGActionProcessor processor = new TGActionProcessor(activity.findContext(),
                        TGUpdateChannelAction.NAME);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHANNEL, selected[0]);
                processor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_PROGRAM, Short.valueOf(program[0]));
                processor.processOnCurrentThread();
            }
            if (selected[0].getChannelId() != track.getChannelId()) {
                TGActionProcessor processor = new TGActionProcessor(activity.findContext(),
                        TGSetTrackChannelAction.NAME);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHANNEL, selected[0]);
                processor.process();
            }
        });
    }

    private void rebuild(final TGActivity activity, final TGTrackSheet sheet,
                         final List<TGChannel> channels, final TGChannel[] selected,
                         final short[] program) {
        sheet.clearBody();

        for (final TGChannel channel : channels) {
            boolean isSelected = (channel.getChannelId() == selected[0].getChannelId());
            sheet.addSelectableRow(channel.getName(), isSelected, v -> {
                selected[0] = channel;
                program[0] = channel.getProgram();
                rebuild(activity, sheet, channels, selected, program);
            });
        }

        // Dong cuoi: thang TIENG cua kenh dang chon. Bam vao mo mot hop thoai
        // con cung khuon, liet ke 128 tieng General MIDI.
        sheet.addSelectableRow(
                activity.getString(R.string.track_sheet_program_label,
                        programName(activity, program[0])),
                false,
                v -> showProgramPicker(activity, program, () -> rebuild(activity, sheet, channels, selected, program)));
    }

    private void showProgramPicker(final TGActivity activity, final short[] program,
                                   final Runnable onDone) {
        final TGTrackSheet picker = new TGTrackSheet(activity,
                R.string.track_sheet_program_title, programName(activity, program[0]));
        final short[] pending = new short[] { program[0] };
        for (short i = 0; i < 128; i++) {
            final short value = i;
            picker.addSelectableRow(programName(activity, value), (value == program[0]), v -> {
                pending[0] = value;
                picker.getDialog().dismiss();
                program[0] = pending[0];
                if (onDone != null) {
                    onDone.run();
                }
            });
        }
        picker.show(() -> {
            program[0] = pending[0];
            if (onDone != null) {
                onDone.run();
            }
        });
    }

    /**
     * Ten tieng lay tu bo tong hop am thanh dang chay. Neu bo do chua nap xong
     * thi KHONG tra ve danh sach rong (loi cua trang kenh cu: `instruments.length`
     * bang 0 nen Spinner trong tron) ma lui ve "Tieng #n" - van chon duoc.
     */
    private String programName(TGActivity activity, short value) {
        MidiInstrument[] instruments = MidiPlayer.getInstance(activity.findContext()).getInstruments();
        if (instruments != null && value >= 0 && value < instruments.length
                && instruments[value] != null && instruments[value].getName() != null
                && instruments[value].getName().trim().length() > 0) {
            return instruments[value].getName();
        }
        return activity.getString(R.string.track_sheet_program_unnamed, Integer.valueOf(value));
    }

    private TGChannel findChannel(List<TGChannel> channels, int channelId) {
        for (TGChannel channel : channels) {
            if (channel.getChannelId() == channelId) {
                return channel;
            }
        }
        return null;
    }
}
