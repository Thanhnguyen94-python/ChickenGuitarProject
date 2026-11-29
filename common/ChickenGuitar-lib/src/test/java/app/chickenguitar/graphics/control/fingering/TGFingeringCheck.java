package app.chickenguitar.graphics.control.fingering;

import java.util.ArrayList;
import java.util.List;

import app.chickenguitar.graphics.control.TGFactoryImpl;
import app.chickenguitar.song.factory.TGFactory;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVoice;

/**
 * Kiem thu bo may the tay / so ngon (T68).
 *
 * <p>Viet y nhu {@code TGHitTesterCheck}: mot {@code main()} tran, chay bang
 * javac/java, KHONG dem framework moi vao du an. Thu muc src/test khong nam
 * trong sourceSet nao cua Gradle nen tep nay khong anh huong ban build.
 *
 * <pre>
 * cd D:/01_PROJECTS/ChickenGuitar/app
 * JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
 * "$JAVA_HOME/bin/javac" -nowarn -d /tmp/fingcheck \
 *     -sourcepath "common/ChickenGuitar-lib/src/main/java;common/ChickenGuitar-lib/src/test/java" \
 *     common/ChickenGuitar-lib/src/test/java/app/chickenguitar/graphics/control/fingering/TGFingeringCheck.java
 * "$JAVA_HOME/bin/java" -cp /tmp/fingcheck app.chickenguitar.graphics.control.fingering.TGFingeringCheck
 * </pre>
 */
public class TGFingeringCheck {

	static int fail = 0;

	static void bad(String msg) {
		fail++;
		if (fail < 40) {
			System.out.println("FAIL " + msg);
		}
	}

	/** Len day guitar chuan: day 1 = E4 (64) ... day 6 = E2 (40). */
	static final int[] STANDARD = {64, 59, 55, 50, 45, 40};

	/** Drop D: day 6 ha xuong D2 (38). */
	static final int[] DROP_D = {64, 59, 55, 50, 45, 38};

	/** Bass 4 day: day 1 = G2 (43) ... day 4 = E1 (28). */
	static final int[] BASS = {43, 38, 33, 28};

	public static void main(String[] args) {
		melodyStaysInOnePosition();
		prefersOpenStrings();
		chordIsPlayable();
		lockedNotesAreUntouched();
		dropDTuning();
		fourStringBass();
		tooLowIsReported();
		tooHighIsReported();
		pianoChordIsReported();
		chordTooWideIsReported();
		octaveShiftIsOffByDefault();
		restMakesShiftCheaper();
		realTrackAndBuilder();
		performance();

		System.out.println(fail == 0 ? "TAT CA DAT" : ("CO " + fail + " LOI"));
		if (fail > 0) {
			System.exit(1);
		}
	}

	// ============================================================ cac ca kiem

	/** 1. Giai dieu don gian o the thap: phai nam trong MOT the tay. */
	static void melodyStaysInOnePosition() {
		// Doan Sol truong o the buong: G3 A3 B3 C4 D4 E4
		TGFingeringPlan plan = planMelody(STANDARD, 22, new int[]{55, 57, 59, 60, 62, 64});
		invariants("the thap", plan);
		int minPos = Integer.MAX_VALUE;
		int maxPos = Integer.MIN_VALUE;
		int maxFret = 0;
		for (int e = 0; e < plan.countEvents(); e++) {
			TGFingering f = plan.get(e, 0);
			if (!f.isPlayable()) {
				bad("the thap: not " + e + " bao khong choi duoc, " + f);
			}
			minPos = Math.min(minPos, f.getHandPosition());
			maxPos = Math.max(maxPos, f.getHandPosition());
			maxFret = Math.max(maxFret, f.getFret());
		}
		if (maxFret > 5) {
			bad("the thap: nhay len ngan " + maxFret + ", phai o ngan thap");
		}
		if (maxPos - minPos > 0) {
			bad("the thap: the tay nhay tu " + minPos + " den " + maxPos + ", phai dung mot cho");
		}
		System.out.println("1. giai dieu the thap: the tay " + minPos + ".." + maxPos
				+ ", ngan cao nhat " + maxFret);
	}

	/** 2. Not nao dung duoc day buong thi phai chon day buong. */
	static void prefersOpenStrings() {
		TGFingeringPlan plan = planMelody(STANDARD, 22, new int[]{64, 59, 55, 50, 45, 40});
		invariants("day buong", plan);
		for (int e = 0; e < plan.countEvents(); e++) {
			TGFingering f = plan.get(e, 0);
			if (f.getFret() != 0) {
				bad("day buong: not " + e + " ra ngan " + f.getFret() + ", phai la 0");
			}
			if (f.getFinger() != TGFingering.FINGER_OPEN) {
				bad("day buong: not " + e + " doi ngon " + f.getFinger() + ", phai 0");
			}
		}
		// Ca mot not le giua doan cao: La3 (57) co the bam s3f2 hoac s4f7.
		TGFingeringPlan mixed = planMelody(STANDARD, 22, new int[]{64, 69, 71, 64, 59});
		invariants("day buong 2", mixed);
		if (mixed.get(0, 0).getFret() != 0) {
			bad("day buong 2: Mi4 dau doan phai la day buong, ra ngan " + mixed.get(0, 0).getFret());
		}
		System.out.println("2. day buong: 6 not buong deu ra ngan 0");
	}

	/** 3. Hop am: khong hai not cung day, va cac ngan nam trong tam mot ban tay. */
	static void chordIsPlayable() {
		// Mi truong the buong: E2 B2 E3 G#3 B3 E4
		List<TGFingeringEvent> events = new ArrayList<TGFingeringEvent>();
		events.add(chordOfPitches(new int[]{40, 47, 52, 56, 59, 64}));
		TGFingeringPlan plan = new TGFingeringPlanner(TGFretboard.of(STANDARD, 22)).plan(events);
		invariants("hop am", plan);

		int minFret = Integer.MAX_VALUE;
		int maxFret = Integer.MIN_VALUE;
		StringBuilder shape = new StringBuilder();
		for (int n = 0; n < plan.countNotes(0); n++) {
			TGFingering f = plan.get(0, n);
			if (!f.isPlayable()) {
				bad("hop am: not " + n + " khong choi duoc " + f);
				continue;
			}
			if (f.getFret() > 0) {
				minFret = Math.min(minFret, f.getFret());
				maxFret = Math.max(maxFret, f.getFret());
			}
			shape.append(" d").append(f.getStringNumber()).append("/n").append(f.getFret())
					.append("/t").append(f.getFinger());
		}
		if (minFret <= maxFret && (maxFret - minFret) > TGFingeringCost.HAND_SPAN) {
			bad("hop am: giang " + minFret + ".." + maxFret + " qua tam mot ban tay");
		}
		System.out.println("3. hop am Mi truong:" + shape + " (the tay "
				+ plan.getHandPosition(0) + ")");
	}

	/** 4. Not da khoa: bo may KHONG duoc doi day/ngan cua no. */
	static void lockedNotesAreUntouched() {
		List<TGFingeringEvent> events = new ArrayList<TGFingeringEvent>();
		events.add(TGFingeringEvent.of(TGFingeringNote.fromPitch(64)));
		// Nguoi dung tu chon: day 3, ngan 9 (cung cao do nhu day 1 ngan 2... khong,
		// day 3 ngan 9 = 55 + 9 = 64, dung cao do Mi4 nhung o the tay 9).
		events.add(TGFingeringEvent.of(TGFingeringNote.fromPosition(3, 9)));
		events.add(TGFingeringEvent.of(TGFingeringNote.fromPitch(67)));
		TGFingeringPlan plan = new TGFingeringPlanner(TGFretboard.of(STANDARD, 22)).plan(events);
		invariants("khoa", plan);

		TGFingering locked = plan.get(1, 0);
		if (locked.getStringNumber() != 3 || locked.getFret() != 9) {
			bad("khoa: bo may doi not khoa thanh " + locked);
		}
		if (!locked.isLocked()) {
			bad("khoa: mat co isLocked");
		}
		if (locked.getFinger() < 1 || locked.getFinger() > 4) {
			bad("khoa: ngon tay vo nghia " + locked.getFinger());
		}

		// Khoa mot not BEN TRONG hop am: not con lai phai tranh day do.
		List<TGFingeringEvent> chord = new ArrayList<TGFingeringEvent>();
		chord.add(TGFingeringEvent.of(
				TGFingeringNote.fromPosition(2, 5),
				TGFingeringNote.fromPitch(60),
				TGFingeringNote.fromPitch(55)));
		TGFingeringPlan chordPlan = new TGFingeringPlanner(TGFretboard.of(STANDARD, 22)).plan(chord);
		invariants("khoa trong hop am", chordPlan);
		if (chordPlan.get(0, 0).getStringNumber() != 2 || chordPlan.get(0, 0).getFret() != 5) {
			bad("khoa trong hop am: not khoa bi doi thanh " + chordPlan.get(0, 0));
		}
		System.out.println("4. not khoa: giu nguyen day 3 ngan 9, ngon "
				+ locked.getFinger() + ", the tay " + locked.getHandPosition());
	}

	/** 5. Tuning khac chuan (drop D). */
	static void dropDTuning() {
		TGFingeringPlan plan = planMelody(DROP_D, 22, new int[]{38, 40, 42, 43, 45, 50});
		invariants("drop D", plan);
		TGFingering first = plan.get(0, 0);
		if (first.getStringNumber() != 6 || first.getFret() != 0) {
			bad("drop D: Re2 phai la day 6 buong, ra " + first);
		}
		for (int e = 0; e < plan.countEvents(); e++) {
			if (!plan.get(e, 0).isPlayable()) {
				bad("drop D: not " + e + " khong choi duoc " + plan.get(e, 0));
			}
		}
		// Tren len day CHUAN thi Re2 (38) la qua thap - cung chuoi, khac ket qua.
		TGFingeringPlan onStandard = planMelody(STANDARD, 22, new int[]{38});
		if (onStandard.get(0, 0).getStatus() != TGFingering.STATUS_TOO_LOW) {
			bad("drop D: tren len day chuan Re2 phai bao qua thap, ra "
					+ onStandard.get(0, 0));
		}
		System.out.println("5. drop D: Re2 ra day 6 ngan 0; cung not do tren len day chuan"
				+ " bao QUA THAP");
	}

	/** 6. Dan 4 day (bass): khong vo. */
	static void fourStringBass() {
		TGFingeringPlan plan = planMelody(BASS, 20, new int[]{28, 31, 33, 35, 36, 38, 40, 43});
		invariants("bass", plan);
		for (int e = 0; e < plan.countEvents(); e++) {
			TGFingering f = plan.get(e, 0);
			if (!f.isPlayable()) {
				bad("bass: not " + e + " khong choi duoc " + f);
			}
			if (f.getStringNumber() < 1 || f.getStringNumber() > 4) {
				bad("bass: day " + f.getStringNumber() + " khong ton tai");
			}
		}
		if (plan.getUnplayableCount() != 0) {
			bad("bass: co " + plan.getUnplayableCount() + " not khong choi duoc");
		}
		System.out.println("6. bass 4 day: 8 not deu dat duoc, the tay dau "
				+ plan.getHandPosition(0));
	}

	/** 7. Not thap hon day tram nhat: bao QUA THAP, khong bia. */
	static void tooLowIsReported() {
		TGFingeringPlan plan = planMelody(STANDARD, 22, new int[]{30});
		TGFingering f = plan.get(0, 0);
		if (f.getStatus() != TGFingering.STATUS_TOO_LOW) {
			bad("qua thap: status " + f.getStatus() + ", phai " + TGFingering.STATUS_TOO_LOW);
		}
		if (f.isPlayable() || f.getStringNumber() != 0 || f.getFret() != -1) {
			bad("qua thap: bo may bia ra " + f);
		}
		if (f.isOctaveShifted()) {
			bad("qua thap: tu dich quang tam du tuy chon dang TAT");
		}
		System.out.println("7. not 30 (qua thap): status TOO_LOW, day 0 ngan -1, khong bia");
	}

	/** 8. Not cao hon ngan cuoi: bao QUA CAO. */
	static void tooHighIsReported() {
		// Day 1 buong 64 + 22 ngan = 86 la cao nhat.
		TGFingeringPlan plan = planMelody(STANDARD, 22, new int[]{100});
		TGFingering f = plan.get(0, 0);
		if (f.getStatus() != TGFingering.STATUS_TOO_HIGH) {
			bad("qua cao: status " + f.getStatus() + ", phai " + TGFingering.STATUS_TOO_HIGH);
		}
		if (f.isPlayable() || f.getFret() != -1) {
			bad("qua cao: bo may bia ra " + f);
		}
		System.out.println("8. not 100 (qua cao): status TOO_HIGH, khong bia");
	}

	/** 9. Hop am piano 8 not tren dan 6 day. */
	static void pianoChordIsReported() {
		int[] pitches = {40, 47, 52, 55, 60, 64, 67, 72};
		List<TGFingeringEvent> events = new ArrayList<TGFingeringEvent>();
		events.add(chordOfPitches(pitches));
		TGFingeringPlan plan = new TGFingeringPlanner(TGFretboard.of(STANDARD, 22)).plan(events);

		if (plan.countNotes(0) != pitches.length) {
			bad("hop am piano: bo may vut bot not, con " + plan.countNotes(0));
		}
		int reported = 0;
		boolean[] used = new boolean[8];
		for (int n = 0; n < plan.countNotes(0); n++) {
			TGFingering f = plan.get(0, n);
			if (f.isPlayable()) {
				if (f.getStringNumber() < 1 || used[f.getStringNumber()]) {
					bad("hop am piano: trung day " + f.getStringNumber());
				}
				used[f.getStringNumber()] = true;
			} else {
				reported++;
				if (f.getStatus() != TGFingering.STATUS_MORE_NOTES_THAN_STRINGS
						&& f.getStatus() != TGFingering.STATUS_CHORD_TOO_WIDE) {
					bad("hop am piano: ly do sai " + f);
				}
			}
		}
		if (reported < (pitches.length - 6)) {
			bad("hop am piano: chi bao " + reported + " not khong choi duoc, phai it nhat "
					+ (pitches.length - 6));
		}
		if (plan.getUnplayableCount() != reported) {
			bad("hop am piano: dem khong khop " + plan.getUnplayableCount() + " vs " + reported);
		}
		System.out.println("9. hop am piano 8 not / 6 day: giu du 8 not, bao " + reported
				+ " not khong choi duoc (ly do MORE_NOTES_THAN_STRINGS = "
				+ TGFingering.STATUS_MORE_NOTES_THAN_STRINGS + ")");
	}

	/** 9b. Hop am giang qua tam mot ban tay: bao dung ly do do. */
	static void chordTooWideIsReported() {
		// Fa2 chi co o day 6 ngan 1; La5 chi co o day 1 ngan 21. Khong the tay nao
		// phu duoc ca hai - mot trong hai PHAI bi bao la ngoai tam tay.
		List<TGFingeringEvent> events = new ArrayList<TGFingeringEvent>();
		events.add(chordOfPitches(new int[]{41, 85}));
		TGFingeringPlan plan = new TGFingeringPlanner(TGFretboard.of(STANDARD, 22)).plan(events);
		int wide = 0;
		for (int n = 0; n < plan.countNotes(0); n++) {
			TGFingering f = plan.get(0, n);
			if (f.getStatus() == TGFingering.STATUS_CHORD_TOO_WIDE) {
				wide++;
				if (f.getFinger() != TGFingering.FINGER_UNKNOWN) {
					bad("hop am giang: khong duoc doi ngon cho not khong voi noi " + f);
				}
			}
		}
		if (wide != 1) {
			bad("hop am giang: phai bao dung 1 not ngoai tam tay, bao " + wide);
		}
		if (plan.countNotes(0) != 2) {
			bad("hop am giang: bo may vut not");
		}
		System.out.println("9b. hop am giang qua tam tay: bao " + wide
				+ " not CHORD_TOO_WIDE (= " + TGFingering.STATUS_CHORD_TOO_WIDE
				+ "), khong vut not nao");
	}

	/** 10. Dich quang tam: MAC DINH TAT; bat thi phai danh dau. */
	static void octaveShiftIsOffByDefault() {
		TGFretboard board = TGFretboard.of(STANDARD, 22);
		List<TGFingeringEvent> events = new ArrayList<TGFingeringEvent>();
		events.add(TGFingeringEvent.of(TGFingeringNote.fromPitch(30)));

		TGFingeringPlan strict = new TGFingeringPlanner(board).plan(events);
		if (strict.get(0, 0).isPlayable() || strict.get(0, 0).isOctaveShifted()) {
			bad("quang tam: ban mac dinh phai KHONG dich, ra " + strict.get(0, 0));
		}

		TGFingeringPlan loose = new TGFingeringPlanner(board,
				TGFingeringOptions.strict().allowOctaveShift(true)).plan(events);
		TGFingering f = loose.get(0, 0);
		if (!f.isPlayable()) {
			bad("quang tam: bat tuy chon roi van khong dat duoc " + f);
		}
		if (f.getOctaveShift() != 1) {
			bad("quang tam: phai dich len 1 quang tam, ra " + f.getOctaveShift());
		}
		if (board.pitchAt(f.getStringNumber(), f.getFret()) != 42) {
			bad("quang tam: cao do sau khi dich phai la 42, ra "
					+ board.pitchAt(f.getStringNumber(), f.getFret()));
		}
		System.out.println("10. dich quang tam: mac dinh TAT (bao khong choi duoc); bat thi"
				+ " ra " + f + " va co co danh dau");
	}

	/** 11. Co cho trong truoc do (lang / not ngan dai) thi dich tay re hon. */
	static void restMakesShiftCheaper() {
		// Hai not BAT BUOC phai bam: Fa2 chi co o day 6 ngan 1, La5 chi co o day 1
		// ngan 21 - tay bat buoc phai dich ca can dan.
		int[] pitches = {41, 85};
		TGFretboard board = TGFretboard.of(STANDARD, 22);

		List<TGFingeringEvent> tight = new ArrayList<TGFingeringEvent>();
		List<TGFingeringEvent> relaxed = new ArrayList<TGFingeringEvent>();
		for (int i = 0; i < pitches.length; i++) {
			tight.add(TGFingeringEvent.of(TGFingeringNote.fromPitch(pitches[i])));
			TGFingeringEvent event = TGFingeringEvent.of(TGFingeringNote.fromPitch(pitches[i]));
			relaxed.add(event.withGapTicks(i == 0 ? 0 : (TGDuration.QUARTER_TIME * 2)));
		}
		long tightCost = new TGFingeringPlanner(board).plan(tight).getTotalCost();
		long relaxedCost = new TGFingeringPlanner(board).plan(relaxed).getTotalCost();
		if (relaxedCost >= tightCost) {
			bad("cho trong: dich tay phai re hon khi co lang (" + relaxedCost + " vs "
					+ tightCost + ")");
		}
		System.out.println("11. co lang truoc: chi phi " + relaxedCost + " < khong lang "
				+ tightCost);
	}

	/** 12. Doc len day THAT tu TGTrack, va bo dung su kien tu mo hinh nhac. */
	static void realTrackAndBuilder() {
		TGFactory factory = new TGFactoryImpl();
		TGTrack track = buildTrack(factory, DROP_D, 22, new int[][]{
				{6, 0}, {5, 2}, {4, 2}, {3, 0}, {2, 3}, {1, 0}});

		TGFretboard board = TGFretboard.fromTrack(track);
		if (board.stringCount() != 6 || board.openValue(6) != 38 || board.maxFret() != 22) {
			bad("fromTrack: doc len day sai, day 6 = " + board.openValue(6)
					+ " maxFret = " + board.maxFret());
		}

		List<TGFingeringEvent> kept = TGFingeringEventBuilder.fromTrack(track, 0, 0, true);
		if (kept.size() != 6) {
			bad("builder: phai ra 6 su kien, ra " + kept.size());
		}
		TGFingeringPlan keptPlan = new TGFingeringPlanner(board).plan(kept);
		invariants("builder giu vi tri", keptPlan);
		int[][] expected = {{6, 0}, {5, 2}, {4, 2}, {3, 0}, {2, 3}, {1, 0}};
		for (int e = 0; e < keptPlan.countEvents(); e++) {
			TGFingering f = keptPlan.get(e, 0);
			if (f.getStringNumber() != expected[e][0] || f.getFret() != expected[e][1]) {
				bad("builder giu vi tri: su kien " + e + " ra " + f);
			}
		}

		// Mo khoa: bo may dat lai tu cao do, phai ra dung cao do cu.
		List<TGFingeringEvent> free = TGFingeringEventBuilder.fromTrack(track, 0, 0, false);
		TGFingeringPlan freePlan = new TGFingeringPlanner(board).plan(free);
		invariants("builder dat lai", freePlan);
		for (int e = 0; e < freePlan.countEvents(); e++) {
			TGFingering f = freePlan.get(e, 0);
			int wanted = board.pitchAt(expected[e][0], expected[e][1]);
			if (!f.isPlayable() || board.pitchAt(f.getStringNumber(), f.getFret()) != wanted) {
				bad("builder dat lai: su kien " + e + " doi cao do, " + f);
			}
		}
		System.out.println("12. TGTrack that (drop D): fromTrack doc dung len day, builder ra "
				+ kept.size() + " su kien, dat lai khong doi cao do");
	}

	/** 13. Hieu nang: mot bai 200 o nhip. */
	static void performance() {
		int measures = 200;
		int[] scale = {40, 43, 45, 47, 48, 50, 52, 55, 57, 59, 60, 62, 64, 67, 69, 71};
		List<TGFingeringEvent> events = new ArrayList<TGFingeringEvent>();
		for (int m = 0; m < measures; m++) {
			for (int b = 0; b < 4; b++) {
				if (b == 3) {
					// Mot hop am 4 not moi o nhip - dat hon giai dieu.
					events.add(chordOfPitches(new int[]{
							40 + (m % 5), 47 + (m % 5), 52 + (m % 5), 56 + (m % 5)}));
				} else {
					int pitch = scale[((m * 3) + b) % scale.length];
					events.add(TGFingeringEvent.of(TGFingeringNote.fromPitch(pitch)));
				}
			}
		}
		TGFretboard board = TGFretboard.of(STANDARD, 22);

		// Lam nong truoc (JIT), roi do 5 lan lay nhanh nhat va trung binh.
		for (int i = 0; i < 3; i++) {
			new TGFingeringPlanner(board).plan(events);
		}
		long best = Long.MAX_VALUE;
		long total = 0;
		int runs = 5;
		for (int i = 0; i < runs; i++) {
			long t0 = System.nanoTime();
			TGFingeringPlan plan = new TGFingeringPlanner(board).plan(events);
			long elapsed = (System.nanoTime() - t0);
			best = Math.min(best, elapsed);
			total += elapsed;
			if (plan.countEvents() != events.size()) {
				bad("hieu nang: thieu su kien");
			}
			if (plan.getUnplayableCount() != 0) {
				bad("hieu nang: co " + plan.getUnplayableCount() + " not khong choi duoc");
			}
		}
		System.out.println("13. hieu nang: " + measures + " o nhip = " + events.size()
				+ " su kien (" + TGFingeringPlan.countNotes(events) + " not): nhanh nhat "
				+ (best / 1000000.0) + " ms, trung binh " + (total / runs / 1000000.0) + " ms");
	}

	// ================================================================ ho tro

	/** Nhung dieu LUON phai dung, bat ke ca kiem thu nao. */
	static void invariants(String label, TGFingeringPlan plan) {
		for (int e = 0; e < plan.countEvents(); e++) {
			boolean[] used = new boolean[64];
			for (int n = 0; n < plan.countNotes(e); n++) {
				TGFingering f = plan.get(e, n);
				if (!f.isPlayable()) {
					continue;
				}
				// Loi chi mang: hai not cung mot thoi diem tren CUNG mot day.
				if (f.getStringNumber() < 1) {
					bad(label + ": not choi duoc ma khong co day " + f);
					continue;
				}
				if (used[f.getStringNumber()]) {
					bad(label + ": hai not cung day " + f.getStringNumber() + " o su kien " + e);
				}
				used[f.getStringNumber()] = true;

				if (f.getFret() == 0) {
					if (f.getFinger() != TGFingering.FINGER_OPEN) {
						bad(label + ": day buong ma doi ngon " + f.getFinger());
					}
					continue;
				}
				if (f.getFinger() < 1 || f.getFinger() > 4) {
					bad(label + ": ngon tay " + f.getFinger() + " vo nghia o " + f);
				}
				if (!f.isLocked()) {
					int expected = (f.getFret() - f.getHandPosition() + 1);
					boolean stretch = (f.getFret()
							== (f.getHandPosition() + TGFingeringCost.HAND_SPAN));
					if (!stretch && f.getFinger() != expected) {
						bad(label + ": ngon " + f.getFinger() + " khong khop the tay " + f);
					}
					if (stretch && f.getFinger() != TGFingering.FINGER_PINKY) {
						bad(label + ": ngan ruon phai la ngon ut, ra " + f);
					}
				}
			}
		}
	}

	static TGFingeringPlan planMelody(int[] tuning, int maxFret, int[] pitches) {
		List<TGFingeringEvent> events = new ArrayList<TGFingeringEvent>();
		for (int pitch : pitches) {
			events.add(TGFingeringEvent.of(TGFingeringNote.fromPitch(pitch)));
		}
		return new TGFingeringPlanner(TGFretboard.of(tuning, maxFret)).plan(events);
	}

	static TGFingeringEvent chordOfPitches(int[] pitches) {
		TGFingeringEvent event = new TGFingeringEvent();
		for (int pitch : pitches) {
			event.add(TGFingeringNote.fromPitch(pitch));
		}
		return event;
	}

	/** Mot be that voi mot o nhip, moi not den mot not. */
	static TGTrack buildTrack(TGFactory factory, int[] tuning, int maxFret, int[][] notes) {
		TGTrack track = factory.newTrack();
		for (int i = 0; i < tuning.length; i++) {
			TGString string = factory.newString();
			string.setNumber(i + 1);
			string.setValue(tuning[i]);
			track.getStrings().add(string);
		}
		track.setMaxFret(maxFret);

		TGMeasureHeader header = factory.newHeader();
		header.setNumber(1);
		header.setStart(TGDuration.QUARTER_TIME);
		TGMeasure measure = factory.newMeasure(header);
		track.addMeasure(measure);

		long start = TGDuration.QUARTER_TIME;
		for (int[] pair : notes) {
			TGBeat beat = factory.newBeat();
			beat.setStart(start);
			TGVoice voice = beat.getVoice(0);
			voice.setEmpty(false);
			voice.getDuration().setValue(TGDuration.QUARTER);
			TGNote note = factory.newNote();
			note.setString(pair[0]);
			note.setValue(pair[1]);
			voice.addNote(note);
			measure.addBeat(beat);
			start += TGDuration.QUARTER_TIME;
		}
		return track;
	}
}
