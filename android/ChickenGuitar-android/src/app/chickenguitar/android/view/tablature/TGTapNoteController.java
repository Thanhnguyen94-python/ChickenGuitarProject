package app.chickenguitar.android.view.tablature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.content.Context;

import app.chickenguitar.android.action.impl.note.TGDropNoteAction;
import app.chickenguitar.android.mode.TGGesture;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsPrefs;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.graphics.control.TGBeatImpl;
import app.chickenguitar.graphics.control.TGHitPoint;
import app.chickenguitar.graphics.control.TGHitTester;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.graphics.control.TGMeasureImpl;
import app.chickenguitar.graphics.control.TGTrackImpl;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGVoice;
import app.chickenguitar.util.TGKeyScaleUtil;

/**
 * CHAM MOT PHAT = RA NOT (T69).
 *
 * <p>Duong nhap lieu thu hai, song song voi keo-tha ({@link TGNoteDragController})
 * va ban phim so. Khong thay the gi: T69 chi THEM duong cham, hai duong cu con
 * nguyen.
 *
 * <h3>Khong co logic moi nao o day</h3>
 * <ul>
 * <li>Do diem cham: {@link TGHitTester} (thuan logic, o lib) - khong viet
 *     hit-test moi.
 * <li>Chen not that: {@link TGDropNoteAction} - dung dung action ma duong
 *     keo-tha dang goi, nen hoan tac / cap nhat giao dien / cong chan che do
 *     chay san.
 * <li>Doan ngan: {@link TGKeyScaleUtil#suggestFret} + {@link
 *     TGHitTester#findStringAndFret}, y nhu {@code TGNoteDragController
 *     .updateSuggestions()}.
 * </ul>
 *
 * <h3>Bon ket cuc cua mot cu cham trong che do Soan</h3>
 * <table>
 * <tr><td>Cho trong tren mot day (TAB)</td><td>chen not, ngan theo bo goi y</td></tr>
 * <tr><td>Khuong nhac 5 dong</td><td>chen not, cao do theo do cao cham, day+ngan
 *     suy ra bang {@code findStringAndFret}</td></tr>
 * <tr><td>Trung mot not da co</td><td>KHONG chen - chi di con tro, de nguoi dung
 *     con sua not do</td></tr>
 * <tr><td>Ngoai vung khuong nhac</td><td>KHONG chen - giu hanh vi cu (di con tro)</td></tr>
 * </table>
 *
 * <p>Ba truong hop "khong chen" tra ve {@code false} va nguoi goi
 * ({@link TGSongViewGestureDetector#onSingleTapUp}) lam tiep viec cu. Day la
 * cho duy nhat quyet dinh, khong co danh sach thu hai.
 *
 * <h3>Truong do lay tu dau</h3>
 * Hang truong do cua cua so soan nhac ({@code TGDurationRowView}) GHI LAI moi
 * lan nguoi dung doi, nen doc tu kho tuy chon la doc dung cai dang hien tren
 * hang do - khong phu thuoc cua so co dang gan vao man hinh hay khong. Ba khoa
 * duoi day phai TRUNG voi ba hang so cua {@code TGDurationRowView}; chung la
 * mot danh sach thu hai nho, co y chap nhan de hai lop khong phu thuoc nhau.
 *
 * <p>T77 dong mot mon no cua T69: truoc day {@code restMode} chi nam trong bo
 * nho cua vong chon not va khong duoc luu, nen cham len ban nhac khong bao gio
 * dat duoc dau lang. Nay co khoa {@code radial_rest}.
 */
public class TGTapNoteController {

	/** Trung voi {@code TGDurationRowView.KEY_DURATION}. */
	private static final String KEY_DURATION = "radial_duration";
	/** Trung voi {@code TGDurationRowView.KEY_DOTTED}. */
	private static final String KEY_DOTTED = "radial_dotted";
	/** Trung voi {@code TGDurationRowView.KEY_REST}. */
	private static final String KEY_REST = "radial_rest";

	/** Y nhu {@code TGNoteDragController.SUGGESTION_SEARCH_RANGE}. */
	private static final int SUGGESTION_SEARCH_RANGE = 24;

	private TGSongViewController controller;

	public TGTapNoteController(TGSongViewController controller) {
		this.controller = controller;
	}

	/**
	 * Nguoi dung vua cham mot phat tai (x,y) TRONG HE TOA DO cua
	 * {@code TGSongView}.
	 *
	 * @return true neu da gui yeu cau chen not (nguoi goi khong phai lam gi
	 *         them: {@link TGDropNoteAction} tu dua con tro ve dung cho).
	 *         false = cu cham nay khong phai cu cham dat not, nguoi goi lam
	 *         tiep viec cu.
	 */
	public boolean tap(float x, float y) {
		// Che do Xem/Phat: tuyet doi khong chen gi. Hoi BANG CU CHI (T89) chu
		// khong goi requireEditable() - cu cham o che do Xem la cu cham di con
		// tro hop le, nhay chip che do len la bao loi oan cho nguoi dung.
		if (!TGModeManager.getInstance(this.controller.getContext()).allows(TGGesture.TAP_INSERT_NOTE)) {
			return false;
		}
		TGLayout layout = this.controller.getLayout();
		if (layout == null || layout.getSong() == null) {
			return false;
		}
		TGHitTester tester = new TGHitTester(layout);

		// BAY 20: findMeasure KHONG tu choi theo y, nen phai hoi isInsideStaffArea
		// moi biet cu cham co trung ban nhac that khong.
		if (!tester.isInsideStaffArea(x, y)) {
			return false;
		}
		// Cham trung not da co = nguoi dung muon SUA not do, khong muon chen de.
		if (tester.findNoteAt(x, y) != null) {
			return false;
		}
		int voiceIndex = this.controller.getCaret().getVoice();
		TGHitPoint hit = tester.findHitPoint(x, y, voiceIndex);
		if (hit == null || !hit.isValid()) {
			return false;
		}
		int[] stringAndFret = this.resolveStringAndFret(tester, hit, voiceIndex);
		if (stringAndFret == null) {
			return false;
		}
		return this.callDropNote(hit, stringAndFret[0], stringAndFret[1], voiceIndex);
	}

	// ----------------------------------------------------------------- goi y

	/**
	 * Day + ngan se chen. Lam GIONG HET
	 * {@code TGNoteDragController.updateSuggestions()}:
	 * <ul>
	 * <li>Vung khuong nhac 5 dong: cao do da ro tu bac tren khuong, chi con tim
	 *     the bam bang {@link TGHitTester#findStringAndFret}.
	 * <li>Vung TAB: day lay theo dong vua cham, ngan lay tu bo doan ngan dang co.
	 *     Tat goi y thi tha ra day buong (ngan 0) - khong tu chon cao do thay
	 *     nguoi dung.
	 * </ul>
	 *
	 * @return {day, ngan}, hoac null khi khong ra duoc the bam nao
	 */
	private int[] resolveStringAndFret(TGHitTester tester, TGHitPoint hit, int voiceIndex) {
		TGTrackImpl track = hit.getTrack();
		TGMeasureImpl measure = hit.getMeasure();
		if (track == null || measure == null) {
			return null;
		}
		if (hit.getRegion() == TGHitPoint.REGION_SCORE) {
			// Cao do ngoai tam can dan -> khong co the bam nao. Khong chen gi, va
			// nguoi goi se di con tro nhu cu (thay vi im lang khong lam gi).
			//
			// T71: tranh nhung day ma phach dich DA CO not. Cham mot cao do la
			// noi cao do, khong phai noi day - may chon trung day dang co not
			// thi nguoi dung thay "cham mot cai, mat mot not".
			TGBeat targetBeat = hit.getBeat();
			return tester.findStringAndFret(track, hit.getMidiValue(),
					(targetBeat != null ? targetBeat.getVoice(voiceIndex) : null));
		}
		if (hit.getRegion() != TGHitPoint.REGION_TABLATURE) {
			return null;
		}
		int stringNumber = hit.getStringNumber();
		if (stringNumber < 1) {
			return null;
		}
		if (track.isPercussion() || !this.isSuggestionsEnabled()) {
			return new int[] { stringNumber, 0 };
		}
		TGString string = track.getString(stringNumber);
		if (string == null) {
			return new int[] { stringNumber, 0 };
		}
		int maxFret = Math.min(track.getMaxFret(), SUGGESTION_SEARCH_RANGE);
		int fret = TGKeyScaleUtil.suggestFret(string.getValue(), measure.getKeySignature(),
				this.findHomeFret(measure), maxFret);
		return new int[] { stringNumber, Math.max(fret, 0) };
	}

	/**
	 * Vung tay dang o, uoc theo cac not DA CO trong o nhip - ban sao cua
	 * {@code TGNoteDragController.findHomeFret} (ham do private). Lay trung vi
	 * de mot not le o ngan 12 khong keo lech ca o nhip.
	 */
	private int findHomeFret(TGMeasureImpl measure) {
		List<Integer> frets = new ArrayList<Integer>();
		for (TGBeat beat : measure.getBeats()) {
			for (int v = 0; v < beat.countVoices(); v++) {
				TGVoice voice = beat.getVoice(v);
				if (voice == null) {
					continue;
				}
				for (TGNote note : voice.getNotes()) {
					frets.add(Integer.valueOf(note.getValue()));
				}
			}
		}
		if (frets.isEmpty()) {
			return 0;
		}
		Collections.sort(frets);
		return frets.get(frets.size() / 2).intValue();
	}

	private boolean isSuggestionsEnabled() {
		Context context = this.getAndroidContext();
		if (context == null) {
			return true;
		}
		return TGViewOptionsPrefs.getBoolean(context, TGViewOptionsPrefs.KEY_NOTE_SUGGESTIONS, true);
	}

	private Context getAndroidContext() {
		TGSongView view = this.controller.getSongView();
		return (view != null ? view.getContext() : null);
	}

	// ------------------------------------------------------------------ chen

	/**
	 * Bay thuoc tinh y het {@code TGNoteDragController.callDropNote} - mot cu
	 * cham va mot cu tha phai di cung mot duong, neu khong thi hai duong lech
	 * nhau theo thoi gian.
	 */
	private boolean callDropNote(TGHitPoint hit, int stringNumber, int fret, int voiceIndex) {
		TGMeasureImpl measure = hit.getMeasure();
		TGBeatImpl beat = hit.getBeat();
		TGString string = hit.getTrack().getString(Math.max(stringNumber, 1));
		if (string == null) {
			return false;
		}
		TGDuration duration = this.controller.getSongManager().getFactory().newDuration();
		duration.setValue(this.readDurationValue());
		duration.setDotted(this.readDotted());

		TGActionProcessor processor = new TGActionProcessor(this.controller.getContext(), TGDropNoteAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, hit.getTrack());
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, measure.getHeader());
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_POSITION, Long.valueOf(hit.getStart()));
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_DURATION, duration);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_FRET, Integer.valueOf(Math.max(fret, 0)));
		if (beat != null) {
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE, beat.getVoice(voiceIndex));
		}
		// Dau lang: doc tu cong tac tren hang truong do. Bat cong tac do thi moi
		// cu cham dat mot dau lang thay vi mot not, dung nhu nguoi dung thay no
		// dang sang len.
		processor.setAttribute(TGDropNoteAction.ATTRIBUTE_REST,
				Boolean.valueOf(this.readRestMode()));
		processor.process();

		return true;
	}

	// Ba ham doc duoi day la PUBLIC tu T86: cu chi nhan-giu-keo-ngang cung
	// phai lay truong do tu dung hang truong do do. Mo ra o day thay vi chep
	// ba khoa prefs sang lop khac - ba khoa nay da la mot danh sach thu hai
	// (xem javadoc lop), them mot ban nua la ba cho phai sua cung luc.
	public int readDurationValue() {
		Context context = this.getAndroidContext();
		if (context == null) {
			return TGDuration.QUARTER;
		}
		return TGViewOptionsPrefs.getInt(context, KEY_DURATION, TGDuration.QUARTER);
	}

	public boolean readDotted() {
		Context context = this.getAndroidContext();
		if (context == null) {
			return false;
		}
		return TGViewOptionsPrefs.getBoolean(context, KEY_DOTTED, false);
	}

	public boolean readRestMode() {
		Context context = this.getAndroidContext();
		if (context == null) {
			return false;
		}
		return TGViewOptionsPrefs.getBoolean(context, KEY_REST, false);
	}
}
