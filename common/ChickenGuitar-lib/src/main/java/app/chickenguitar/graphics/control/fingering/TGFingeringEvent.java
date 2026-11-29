package app.chickenguitar.graphics.control.fingering;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mot DIEM THOI GIAN trong chuoi nhac: mot not don, hoac mot hop am (nhieu not
 * phai bam DONG THOI).
 *
 * <p>{@link #getGapTicks()} la khoang trong truoc su kien nay (dau lang, hoac
 * phan ngan dai cua not truoc). Co cho trong thi dich tay re hon - xem
 * {@link TGFingeringCost#SHIFT_PER_FRET_RELAXED}.
 */
public final class TGFingeringEvent {

	private final List<TGFingeringNote> notes;
	private long gapTicks;

	public TGFingeringEvent() {
		this.notes = new ArrayList<TGFingeringNote>();
		this.gapTicks = 0;
	}

	public static TGFingeringEvent of(TGFingeringNote... notes) {
		TGFingeringEvent event = new TGFingeringEvent();
		for (TGFingeringNote note : notes) {
			event.add(note);
		}
		return event;
	}

	public TGFingeringEvent add(TGFingeringNote note) {
		this.notes.add(note);
		return this;
	}

	/** Khoang thoi gian trong truoc su kien nay, tinh bang tick. */
	public TGFingeringEvent withGapTicks(long gapTicks) {
		this.gapTicks = Math.max(0, gapTicks);
		return this;
	}

	public long getGapTicks() {
		return this.gapTicks;
	}

	public List<TGFingeringNote> getNotes() {
		return Collections.unmodifiableList(this.notes);
	}

	public int countNotes() {
		return this.notes.size();
	}

	public TGFingeringNote getNote(int index) {
		return this.notes.get(index);
	}
}
