package app.chickenguitar.graphics.control.fingering;

import java.util.List;

/**
 * Bo may tinh THE TAY va SO NGON cho mot chuoi not (T68).
 *
 * <p><b>Vi sao khong doan tung not mot.</b> Mot cao do tren guitar bam duoc o
 * toi da 6 cho. Chon "day manh nhat, ngan thap nhat" cho ra ban TAB dung cao do
 * nhung tay nguoi choi nhay lung tung, co khi khong choi noi. Cach dung la xet
 * CA CHUOI mot luot bang quy hoach dong (Viterbi): trang thai la THE TAY (ngon
 * tro dang dong o ngan may), moi buoc tra chi phi dich tay, va ta chon duong di
 * co tong chi phi nho nhat. Ky thuat pho thong, viet lai tu dau; khong chep ma
 * cua du an nao khac.
 *
 * <p><b>Khong gian trang thai.</b> {@code p} = ngan cua ngon tro, chay tu 1 den
 * {@code maxFret}. The tay phu {@code [p, p+3]} (mot ngon mot ngan), ngon ut
 * ruon duoc toi {@code p+4} nhung bi phat. Ngan 0 (day buong) nam NGOAI he
 * thong nay: no luon bam duoc, khong rang buoc the tay, va duoc thuong - day la
 * ngoai le quan trong nhat va dung nhieu nhat trong nhac that.
 *
 * <p><b>Mot xap xi da biet va co y.</b> Chi phi nhay day duoc tinh giua day
 * "chinh" (day so nho nhat) cua hai su kien lien tiep, va KHONG tham gia vao
 * viec chon the bam ben trong mot su kien. Nho vay trang thai chi la {@code p}
 * (khoang 30 trang thai) thay vi {@code p} x day (khoang 200). Doi lai, voi hai
 * the bam cung gia tien o cung mot the tay, bo may khong biet uu tien cai gan
 * day truoc do hon. Chap nhan duoc vi phan lon truong hop chi co mot the bam
 * nam trong the tay.
 *
 * <p><b>Hieu nang.</b> Thiet ke de chay MOT LAN luc mo bai hoac sau khi sua
 * xong, ket qua giu trong {@link TGFingeringPlan}. KHONG BAO GIO goi trong
 * {@code onDraw} hay trong luc phat nhac.
 */
public final class TGFingeringPlanner {

	/** Chan de DFS hop am khong no ra vo han voi tuning la / hop am to. */
	private static final int MAX_SEARCH_NODES = 20000;

	private final TGFretboard fretboard;
	private final TGFingeringOptions options;
	private final int positionCount;
	private final int lowestPitch;
	private final int highestPitch;

	public TGFingeringPlanner(TGFretboard fretboard) {
		this(fretboard, TGFingeringOptions.strict());
	}

	public TGFingeringPlanner(TGFretboard fretboard, TGFingeringOptions options) {
		this.fretboard = fretboard;
		this.options = (options != null ? options : TGFingeringOptions.strict());
		this.positionCount = Math.max(1, fretboard.maxFret());

		int low = Integer.MAX_VALUE;
		int high = Integer.MIN_VALUE;
		for (int s = 1; s <= fretboard.stringCount(); s++) {
			low = Math.min(low, fretboard.pitchAt(s, 0));
			high = Math.max(high, fretboard.pitchAt(s, fretboard.maxFret()));
		}
		this.lowestPitch = low;
		this.highestPitch = high;
	}

	// ================================================================ dau vao

	/** Mot not sau khi da giai cao do va liet ke moi cho bam duoc. */
	private static final class Resolved {
		boolean locked;
		int lockedString;
		int lockedFret;
		int octaveShift;
		int[] optionString;
		int[] optionFret;
		int optionCount;
		int giveUpStatus;
	}

	/** Mot lua chon cho mot not, da biet gia tien o the tay dang xet. */
	private static final class Candidate {
		int stringNumber;
		int fret;
		int finger;
		int status;
		int cost;
	}

	/** The bam cua ca mot su kien tai mot the tay. */
	private static final class Placement {
		int cost;
		Candidate[] chosen;
		int primaryString;
		boolean hasFretted;
	}

	// ================================================================ cong vao

	public TGFingeringPlan plan(List<TGFingeringEvent> events) {
		int eventCount = events.size();
		if (eventCount == 0) {
			return new TGFingeringPlan(new TGFingering[0][], 0, 0);
		}

		Resolved[][] resolved = new Resolved[eventCount][];
		for (int e = 0; e < eventCount; e++) {
			TGFingeringEvent event = events.get(e);
			int conflictStatus = (event.countNotes() > this.fretboard.stringCount()
					? TGFingering.STATUS_MORE_NOTES_THAN_STRINGS
					: TGFingering.STATUS_STRING_CONFLICT);
			resolved[e] = new Resolved[event.countNotes()];
			for (int n = 0; n < event.countNotes(); n++) {
				resolved[e][n] = this.resolve(event.getNote(n), conflictStatus);
			}
		}

		// --- quy hoach dong tren the tay
		int nPos = this.positionCount;
		Placement[][] placements = new Placement[eventCount][nPos + 1];
		long[] dp = new long[nPos + 1];
		long[] next = new long[nPos + 1];
		int[][] back = new int[eventCount][nPos + 1];

		for (int p = 1; p <= nPos; p++) {
			placements[0][p] = this.place(resolved[0], p);
			dp[p] = (placements[0][p].cost + this.positionBias(placements[0][p], p));
			back[0][p] = 0;
		}

		for (int e = 1; e < eventCount; e++) {
			int shiftPerFret = (events.get(e).getGapTicks() >= TGFingeringCost.RELAXED_GAP_TICKS
					? TGFingeringCost.SHIFT_PER_FRET_RELAXED
					: TGFingeringCost.SHIFT_PER_FRET);
			for (int p = 1; p <= nPos; p++) {
				placements[e][p] = this.place(resolved[e], p);
			}
			for (int p = 1; p <= nPos; p++) {
				long best = Long.MAX_VALUE;
				int bestFrom = 1;
				for (int q = 1; q <= nPos; q++) {
					long cost = dp[q]
							+ ((long) shiftPerFret * Math.abs(p - q))
							+ stringJumpCost(placements[e - 1][q].primaryString,
									placements[e][p].primaryString);
					if (cost < best) {
						best = cost;
						bestFrom = q;
					}
				}
				next[p] = (best + placements[e][p].cost + this.positionBias(placements[e][p], p));
				back[e][p] = bestFrom;
			}
			System.arraycopy(next, 0, dp, 0, nPos + 1);
		}

		// --- lan nguoc lay duong di tot nhat
		int bestPos = 1;
		for (int p = 2; p <= nPos; p++) {
			if (dp[p] < dp[bestPos]) {
				bestPos = p;
			}
		}
		long totalCost = dp[bestPos];
		int[] chosenPos = new int[eventCount];
		int pos = bestPos;
		for (int e = eventCount - 1; e >= 0; e--) {
			chosenPos[e] = pos;
			pos = back[e][pos];
		}

		TGFingering[][] result = new TGFingering[eventCount][];
		int unplayable = 0;
		for (int e = 0; e < eventCount; e++) {
			Placement placement = placements[e][chosenPos[e]];
			result[e] = new TGFingering[resolved[e].length];
			for (int n = 0; n < resolved[e].length; n++) {
				Candidate candidate = placement.chosen[n];
				TGFingering fingering = new TGFingering(candidate.stringNumber, candidate.fret,
						candidate.finger, chosenPos[e], candidate.status,
						resolved[e][n].locked, resolved[e][n].octaveShift);
				result[e][n] = fingering;
				if (!fingering.isPlayable()) {
					unplayable++;
				}
			}
		}
		return new TGFingeringPlan(result, totalCost, unplayable);
	}

	// ============================================================ giai cao do

	private Resolved resolve(TGFingeringNote note, int conflictStatus) {
		Resolved resolved = new Resolved();
		resolved.giveUpStatus = conflictStatus;
		resolved.octaveShift = 0;
		resolved.optionString = new int[0];
		resolved.optionFret = new int[0];

		if (note.isLocked() && note.hasPosition()) {
			// Luat cung: nguoi dung da chon thi bo may KHONG doi.
			resolved.locked = true;
			resolved.lockedString = note.getStringNumber();
			resolved.lockedFret = note.getFret();
			if (resolved.lockedString > this.fretboard.stringCount()) {
				resolved.giveUpStatus = TGFingering.STATUS_STRING_CONFLICT;
			}
			return resolved;
		}

		int pitch = note.resolvePitch(this.fretboard);
		if (pitch == TGFingeringNote.NO_PITCH) {
			resolved.giveUpStatus = TGFingering.STATUS_STRING_CONFLICT;
			return resolved;
		}

		this.fillOptions(resolved, pitch);
		if (resolved.optionCount == 0 && this.options.isAllowOctaveShift()) {
			// Tuy chon nay MAC DINH TAT. Khi bat, not duoc danh dau da bi dich.
			for (int k = 1; k <= this.options.getMaxOctaveShift() && resolved.optionCount == 0; k++) {
				int firstTry = (pitch < this.lowestPitch ? k : -k);
				this.fillOptions(resolved, pitch + (12 * firstTry));
				if (resolved.optionCount > 0) {
					resolved.octaveShift = firstTry;
					break;
				}
				this.fillOptions(resolved, pitch - (12 * firstTry));
				if (resolved.optionCount > 0) {
					resolved.octaveShift = -firstTry;
				}
			}
		}
		if (resolved.optionCount == 0) {
			resolved.giveUpStatus = (pitch < this.lowestPitch ? TGFingering.STATUS_TOO_LOW
					: (pitch > this.highestPitch ? TGFingering.STATUS_TOO_HIGH
							: TGFingering.STATUS_TUNING_GAP));
		}
		return resolved;
	}

	private void fillOptions(Resolved resolved, int pitch) {
		int count = this.fretboard.stringCount();
		int[] strings = new int[count];
		int[] frets = new int[count];
		int found = 0;
		for (int s = 1; s <= count; s++) {
			int fret = this.fretboard.fretFor(s, pitch);
			if (fret >= 0) {
				strings[found] = s;
				frets[found] = fret;
				found++;
			}
		}
		resolved.optionString = strings;
		resolved.optionFret = frets;
		resolved.optionCount = found;
	}

	// ================================================================ the bam

	/** Tim the bam re nhat cua mot su kien khi ngon tro dong o ngan {@code p}. */
	private Placement place(Resolved[] notes, int p) {
		int count = notes.length;
		Placement placement = new Placement();
		placement.chosen = new Candidate[count];
		if (count == 0) {
			placement.cost = 0;
			placement.primaryString = 1;
			return placement;
		}

		Candidate[][] candidates = new Candidate[count][];
		for (int n = 0; n < count; n++) {
			candidates[n] = this.candidatesFor(notes[n], p);
		}

		// Not it lua chon nhat xet truoc - cat nhanh som (not khoa chi co 1).
		int[] order = new int[count];
		boolean[] taken = new boolean[count];
		for (int i = 0; i < count; i++) {
			int best = -1;
			for (int n = 0; n < count; n++) {
				if (!taken[n] && (best < 0 || candidates[n].length < candidates[best].length)) {
					best = n;
				}
			}
			taken[best] = true;
			order[i] = best;
		}

		Search search = new Search();
		search.candidates = candidates;
		search.order = order;
		search.chosen = new Candidate[count];
		search.best = new Candidate[count];
		search.bestCost = Integer.MAX_VALUE;
		search.usedString = new boolean[this.fretboard.stringCount() + 2];
		this.search(search, 0, 0);

		placement.cost = search.bestCost;
		int primary = Integer.MAX_VALUE;
		for (int n = 0; n < count; n++) {
			placement.chosen[n] = search.best[n];
			if (search.best[n].stringNumber >= 1) {
				primary = Math.min(primary, search.best[n].stringNumber);
			}
			if (search.best[n].fret > 0) {
				placement.hasFretted = true;
			}
		}
		placement.primaryString = (primary == Integer.MAX_VALUE ? 1 : primary);
		return placement;
	}

	private static final class Search {
		Candidate[][] candidates;
		int[] order;
		Candidate[] chosen;
		Candidate[] best;
		int bestCost;
		boolean[] usedString;
		int nodes;
	}

	private void search(Search search, int depth, int cost) {
		if (cost >= search.bestCost) {
			return;
		}
		if (depth == search.order.length) {
			int total = (cost + chordPenalty(search.chosen));
			if (total < search.bestCost) {
				search.bestCost = total;
				System.arraycopy(search.chosen, 0, search.best, 0, search.chosen.length);
			}
			return;
		}
		search.nodes++;
		if (search.nodes > MAX_SEARCH_NODES && search.bestCost < Integer.MAX_VALUE) {
			return;
		}
		int index = search.order[depth];
		for (int c = 0; c < search.candidates[index].length; c++) {
			Candidate candidate = search.candidates[index][c];
			if (candidate.stringNumber >= 1) {
				if (search.usedString[candidate.stringNumber]) {
					// Loi chi mang: hai not khac ngan tren CUNG MOT DAY.
					continue;
				}
				search.usedString[candidate.stringNumber] = true;
			}
			search.chosen[index] = candidate;
			this.search(search, depth + 1, cost + candidate.cost);
			if (candidate.stringNumber >= 1) {
				search.usedString[candidate.stringNumber] = false;
			}
		}
	}

	/** Phat cho the bam cang va cho chuyen chan ngang (barre). */
	private static int chordPenalty(Candidate[] chosen) {
		int penalty = 0;
		int minFret = Integer.MAX_VALUE;
		int maxFret = Integer.MIN_VALUE;
		for (int i = 0; i < chosen.length; i++) {
			Candidate candidate = chosen[i];
			if (candidate.fret > 0 && candidate.status == TGFingering.STATUS_OK) {
				minFret = Math.min(minFret, candidate.fret);
				maxFret = Math.max(maxFret, candidate.fret);
			}
		}
		if (minFret <= maxFret) {
			int spread = (maxFret - minFret);
			if (spread > TGFingeringCost.CHORD_SPREAD_FREE) {
				penalty += ((spread - TGFingeringCost.CHORD_SPREAD_FREE)
						* TGFingeringCost.CHORD_SPREAD_PER_FRET);
			}
		}
		for (int i = 0; i < chosen.length; i++) {
			if (chosen[i].finger < TGFingering.FINGER_INDEX) {
				continue;
			}
			for (int j = i + 1; j < chosen.length; j++) {
				if (chosen[j].finger != chosen[i].finger) {
					continue;
				}
				if (chosen[i].fret != chosen[j].fret) {
					// Cung mot ngon ma khac ngan: khong the bam duoc that.
					penalty += (4 * TGFingeringCost.BARRE_OTHER);
				} else {
					penalty += (chosen[i].finger == TGFingering.FINGER_INDEX
							? TGFingeringCost.BARRE_INDEX
							: TGFingeringCost.BARRE_OTHER);
				}
			}
		}
		return penalty;
	}

	private Candidate[] candidatesFor(Resolved note, int p) {
		if (note.locked) {
			if (note.lockedString > this.fretboard.stringCount()) {
				return new Candidate[]{giveUp(note)};
			}
			Candidate candidate = new Candidate();
			candidate.stringNumber = note.lockedString;
			candidate.fret = note.lockedFret;
			candidate.status = TGFingering.STATUS_OK;
			this.priceFretted(candidate, p, true);
			return new Candidate[]{candidate};
		}
		Candidate[] candidates = new Candidate[note.optionCount + 1];
		for (int i = 0; i < note.optionCount; i++) {
			Candidate candidate = new Candidate();
			candidate.stringNumber = note.optionString[i];
			candidate.fret = note.optionFret[i];
			candidate.status = TGFingering.STATUS_OK;
			this.priceFretted(candidate, p, false);
			candidates[i] = candidate;
		}
		candidates[note.optionCount] = giveUp(note);
		return candidates;
	}

	/** Gia tien + ngon tay cua mot cho bam cu the, khi ngon tro o ngan {@code p}. */
	private void priceFretted(Candidate candidate, int p, boolean locked) {
		int fret = candidate.fret;
		if (fret == 0) {
			// Day buong: luon bam duoc, khong can ngon, khong phu thuoc the tay.
			candidate.finger = TGFingering.FINGER_OPEN;
			candidate.cost = (locked ? 0 : -TGFingeringCost.OPEN_STRING_REWARD);
			return;
		}
		int span = (p + TGFingeringCost.HAND_SPAN - 1);
		if (fret >= p && fret <= span) {
			candidate.finger = (fret - p + 1);
			candidate.cost = 0;
			return;
		}
		if (fret == (span + TGFingeringCost.PINKY_STRETCH)) {
			candidate.finger = TGFingering.FINGER_PINKY;
			candidate.cost = TGFingeringCost.STRETCH_PINKY;
			return;
		}
		int distance = (fret < p ? (p - fret) : (fret - span));
		if (locked) {
			// Not nguoi dung tu chon: van la the bam hop le, chi keo tay ve phia no.
			candidate.finger = (fret < p ? TGFingering.FINGER_INDEX : TGFingering.FINGER_PINKY);
			candidate.cost = (TGFingeringCost.LOCKED_OUT_OF_HAND_PER_FRET * distance);
			return;
		}
		// Ngoai tam tay va KHONG phai not khoa: bao that la khong voi noi.
		candidate.finger = TGFingering.FINGER_UNKNOWN;
		candidate.status = TGFingering.STATUS_CHORD_TOO_WIDE;
		candidate.cost = (TGFingeringCost.OUT_OF_WINDOW_PER_FRET * distance);
	}

	private static Candidate giveUp(Resolved note) {
		Candidate candidate = new Candidate();
		candidate.stringNumber = 0;
		candidate.fret = -1;
		candidate.finger = TGFingering.FINGER_UNKNOWN;
		candidate.status = note.giveUpStatus;
		candidate.cost = TGFingeringCost.GIVE_UP_NOTE;
		return candidate;
	}

	private static int stringJumpCost(int fromString, int toString) {
		int jump = Math.abs(fromString - toString);
		if (jump <= TGFingeringCost.STRING_JUMP_FREE) {
			return 0;
		}
		return ((jump - TGFingeringCost.STRING_JUMP_FREE) * TGFingeringCost.STRING_JUMP_PER_STRING);
	}

	/**
	 * Phat rat nhe theo do cao cua the tay - chi tinh khi su kien CO not bam.
	 * Neu tinh ca doan toan day buong, tay se "troi" ve ngan 1 mien phi roi phai
	 * tra tien dich nguoc lai.
	 */
	private int positionBias(Placement placement, int p) {
		if (!placement.hasFretted) {
			return 0;
		}
		return (TGFingeringCost.HIGH_POSITION_PER_FRET * (p - 1));
	}
}
