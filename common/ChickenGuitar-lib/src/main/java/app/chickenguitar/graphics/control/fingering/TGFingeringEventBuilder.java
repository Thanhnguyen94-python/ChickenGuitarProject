package app.chickenguitar.graphics.control.fingering;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVoice;

/**
 * Doi mot doan cua be ({@link TGTrack}) thanh chuoi su kien cho bo may the tay.
 *
 * <p>Hai nhu cau khac nhau:
 * <ul>
 * <li>{@code keepPositions = true} - giu nguyen day/ngan da co, chi tinh NGON
 *     TAY va THE TAY cho ban TAB san co.</li>
 * <li>{@code keepPositions = false} - mo khoa, de bo may dat lai vi tri theo
 *     cao do (dung khi nhap .gp5/midi, hoac khi doi nhac cu tu piano sang
 *     guitar roi muon app tu dich ra TAB).</li>
 * </ul>
 *
 * <p>Cac not do nguoi dung tu chon ma muon KHOA cung thi nguoi goi tu danh dau
 * bang {@link TGFingeringNote#lock()} - tang nay khong biet y dinh cua nguoi
 * dung, no chi doc mo hinh nhac.
 */
public final class TGFingeringEventBuilder {

	private TGFingeringEventBuilder() {
	}

	public static List<TGFingeringEvent> fromTrack(TGTrack track, int fromMeasure, int toMeasure,
			boolean keepPositions) {
		List<TGFingeringEvent> events = new ArrayList<TGFingeringEvent>();
		if (track == null) {
			return events;
		}
		int first = Math.max(0, fromMeasure);
		int last = Math.min(track.countMeasures() - 1, toMeasure);

		long previousEnd = -1;
		for (int m = first; m <= last; m++) {
			TGMeasure measure = track.getMeasure(m);
			for (TGBeat beat : measure.getBeats()) {
				TGFingeringEvent event = new TGFingeringEvent();
				long shortest = Long.MAX_VALUE;
				for (int v = 0; v < beat.countVoices(); v++) {
					TGVoice voice = beat.getVoice(v);
					if (voice == null || voice.isRestVoice() || voice.isEmpty()) {
						continue;
					}
					if (voice.getDuration() != null) {
						shortest = Math.min(shortest, voice.getDuration().getTime());
					}
					for (TGNote note : voice.getNotes()) {
						TGFingeringNote input = TGFingeringNote.fromPosition(note.getString(),
								note.getValue());
						if (!keepPositions) {
							input.unlock();
						}
						event.add(input);
					}
				}
				if (event.countNotes() == 0) {
					continue;
				}
				if (previousEnd >= 0) {
					// Cho trong truoc su kien nay: dau lang, hoac not truoc ngan dai.
					event.withGapTicks(Math.max(0, beat.getStart() - previousEnd));
				}
				events.add(event);
				previousEnd = (beat.getStart() + (shortest == Long.MAX_VALUE ? 0 : shortest));
			}
		}
		return events;
	}
}
