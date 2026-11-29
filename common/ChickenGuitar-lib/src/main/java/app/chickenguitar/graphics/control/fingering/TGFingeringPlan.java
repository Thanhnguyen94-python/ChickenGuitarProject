package app.chickenguitar.graphics.control.fingering;

import java.util.List;

/**
 * BANG TRA ket qua: the bam cua moi not, tinh MOT LAN roi dung lai.
 *
 * <p>Bo may nay <b>khong bao gio</b> duoc goi trong vong ve khung hinh hay
 * trong luc phat nhac (app dang no 19-20 ms/khung so voi moc 16 ms). Goi mot
 * lan luc mo bai hoac sau khi sua xong, giu lai cai bang nay.
 */
public final class TGFingeringPlan {

	private final TGFingering[][] fingerings;
	private final long totalCost;
	private final int unplayableCount;

	TGFingeringPlan(TGFingering[][] fingerings, long totalCost, int unplayableCount) {
		this.fingerings = fingerings;
		this.totalCost = totalCost;
		this.unplayableCount = unplayableCount;
	}

	public int countEvents() {
		return this.fingerings.length;
	}

	public int countNotes(int eventIndex) {
		return this.fingerings[eventIndex].length;
	}

	/** The bam cua not thu {@code noteIndex} trong su kien thu {@code eventIndex}. */
	public TGFingering get(int eventIndex, int noteIndex) {
		return this.fingerings[eventIndex][noteIndex];
	}

	public TGFingering[] getEvent(int eventIndex) {
		return this.fingerings[eventIndex];
	}

	/** Tong chi phi cua duong di da chon (de so sanh/go loi, khong de hien thi). */
	public long getTotalCost() {
		return this.totalCost;
	}

	/** Bao nhieu not KHONG choi duoc - nguoi goi nen bao cho nguoi dung. */
	public int getUnplayableCount() {
		return this.unplayableCount;
	}

	/** The tay (ngan cua ngon tro) tai su kien nay. */
	public int getHandPosition(int eventIndex) {
		TGFingering[] event = this.fingerings[eventIndex];
		return (event.length > 0 ? event[0].getHandPosition() : 1);
	}

	public static int countNotes(List<TGFingeringEvent> events) {
		int total = 0;
		for (TGFingeringEvent event : events) {
			total += event.countNotes();
		}
		return total;
	}
}
