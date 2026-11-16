package app.chickenguitar.editor.welcome;

import app.chickenguitar.song.factory.TGFactory;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.song.models.TGVelocities;
import app.chickenguitar.song.models.TGVoice;

/**
 * T30 buoc 2 - ban nhac nguoi moi nhin thay o lan mo app dau tien.
 *
 * <p><b>Vi sao phai co.</b> App mo ra o che do Xem (T24). Neu thu dau tien ho
 * thay la mot trang trang va mot dau lang, thi an tuong dau khong phai "ban nhac
 * toi doc duoc" ma "trinh soan thao toi so lam hong". Go duoc cong dang nhap ma
 * de ho roi vao trang trang thi con te hon luc truoc.
 *
 * <p><b>Vi sao la bai nay.</b> "Ode to Joy" - chu de khuc cuoi Giao huong so 9
 * cua Beethoven, cong bo nam 1824. Tac gia mat nam 1827, nen ca nhac lan ban
 * soan deu da thuoc ve cong chung tren toan the gioi, khong con bat ky han ban
 * quyen nao con hieu luc o bat ky nuoc nao. The bam duoi day la do du an tu dat
 * o the bam dau can dan, khong chep tu ban in nao - nen khong vuong ca ban quyen
 * cua mot ban bien soan cu the. Khong duoc thay bang bai hat hien dai nao.
 *
 * <p><b>Vi sao viet bang code chu khong nhung file .tg.</b> Mot file nhi phan
 * trong kho ma khong ai doc duoc la cho de giau thu khong kiem duoc. O dang nay
 * moi not deu doc duoc ngay trong ban review, va khong phai lo bo doc file nao.
 *
 * <p>Giai dieu 8 o nhip, nhip 4/4, Do truong, the bam dau can dan:
 * day 1 ngan 0 = Mi, day 1 ngan 1 = Fa, day 1 ngan 3 = Sol,
 * day 2 ngan 1 = Do, day 2 ngan 3 = Re. Khong co not nao qua ngan 3 - co y, de
 * nguoi chua biet dan cung bam duoc.
 */
public final class TGWelcomeSong {

	public static final String SONG_NAME = "Ode to Joy";
	public static final String SONG_AUTHOR = "Ludwig van Beethoven (1824)";

	private static final int MEASURE_COUNT = 8;
	private static final int TEMPO = 88;

	/** {day, ngan, gia tri truong do, co dau cham doi (1) hay khong (0)} */
	private static final int[][][] MELODY = {
		// Mi Mi Fa Sol
		{ {1,0,TGDuration.QUARTER,0}, {1,0,TGDuration.QUARTER,0}, {1,1,TGDuration.QUARTER,0}, {1,3,TGDuration.QUARTER,0} },
		// Sol Fa Mi Re
		{ {1,3,TGDuration.QUARTER,0}, {1,1,TGDuration.QUARTER,0}, {1,0,TGDuration.QUARTER,0}, {2,3,TGDuration.QUARTER,0} },
		// Do Do Re Mi
		{ {2,1,TGDuration.QUARTER,0}, {2,1,TGDuration.QUARTER,0}, {2,3,TGDuration.QUARTER,0}, {1,0,TGDuration.QUARTER,0} },
		// Mi. Re Re(trang)
		{ {1,0,TGDuration.QUARTER,1}, {2,3,TGDuration.EIGHTH,0}, {2,3,TGDuration.HALF,0} },
		// Mi Mi Fa Sol
		{ {1,0,TGDuration.QUARTER,0}, {1,0,TGDuration.QUARTER,0}, {1,1,TGDuration.QUARTER,0}, {1,3,TGDuration.QUARTER,0} },
		// Sol Fa Mi Re
		{ {1,3,TGDuration.QUARTER,0}, {1,1,TGDuration.QUARTER,0}, {1,0,TGDuration.QUARTER,0}, {2,3,TGDuration.QUARTER,0} },
		// Do Do Re Mi
		{ {2,1,TGDuration.QUARTER,0}, {2,1,TGDuration.QUARTER,0}, {2,3,TGDuration.QUARTER,0}, {1,0,TGDuration.QUARTER,0} },
		// Re. Do Do(trang)
		{ {2,3,TGDuration.QUARTER,1}, {2,1,TGDuration.EIGHTH,0}, {2,1,TGDuration.HALF,0} },
	};

	private TGWelcomeSong() {
		// chi goi ham tinh
	}

	public static TGSong create(TGSongManager manager) {
		TGFactory factory = manager.getFactory();
		TGSong song = manager.newSong();

		// Dat nhip do TRUOC khi them o nhip: addNewMeasureBeforeEnd chep nhip do
		// tu o nhip cuoi, nen dat sau thi chi o nhip dau doi.
		TGMeasureHeader firstHeader = manager.getFirstMeasureHeader(song);
		firstHeader.getTempo().setQuarterValue(TEMPO);

		while (song.countMeasureHeaders() < MEASURE_COUNT) {
			manager.addNewMeasureBeforeEnd(song);
		}

		TGTrack track = manager.getFirstTrack(song);
		track.setName(SONG_NAME);

		for (int i = 0; i < MEASURE_COUNT; i++) {
			TGMeasure measure = track.getMeasure(i);
			long position = measure.getStart();
			for (int n = 0; n < MELODY[i].length; n++) {
				int[] step = MELODY[i][n];

				TGBeat beat = factory.newBeat();
				beat.setStart(position);

				TGVoice voice = beat.getVoice(0);
				voice.getDuration().setValue(step[2]);
				voice.getDuration().setDotted(step[3] == 1);

				TGNote note = factory.newNote();
				note.setString(step[0]);
				note.setValue(step[1]);
				note.setVelocity(TGVelocities.DEFAULT);
				voice.addNote(note);

				measure.addBeat(beat);
				position += voice.getDuration().getTime();
			}
		}

		manager.setProperties(song, SONG_NAME, SONG_AUTHOR, "", SONG_AUTHOR, "1824",
				"Public domain", SONG_AUTHOR, "", "");
		manager.updatePreciseStart(song);

		return song;
	}
}
