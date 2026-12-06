package app.chickenguitar.android.view.tablature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.view.View;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.impl.note.TGDropNoteAction;
import app.chickenguitar.android.mode.TGGesture;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.graphics.control.TGBeatImpl;
import app.chickenguitar.graphics.control.TGHitPoint;
import app.chickenguitar.graphics.control.TGHitTester;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.graphics.control.TGMeasureImpl;
import app.chickenguitar.graphics.control.TGNoteImpl;
import app.chickenguitar.graphics.control.TGTrackSpacing;
import app.chickenguitar.graphics.control.painters.TGKeySignaturePainter;
import app.chickenguitar.graphics.control.painters.TGNotePainter;
import app.chickenguitar.graphics.control.TGTrackImpl;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGVoice;
import app.chickenguitar.ui.resource.UIColor;
import app.chickenguitar.ui.resource.UIPainter;
import app.chickenguitar.util.TGKeyScaleUtil;
import app.chickenguitar.util.TGMusicKeyUtils;

/**
 * Keo mot not tu bang mau tha vao ban nhac (T11), kem goi y vi tri dung tong
 * (T13 muc 1).
 *
 * <h3>HAI duong vao, co y giu ca hai</h3>
 * <ul>
 * <li><b>Duong cu (T11)</b>: {@link #startDrag} + {@link #updateDrag}. Vi tri
 *     ngon tay do ra CA day, CA o nhip, CA ngan - moi khung hinh do lai mot
 *     lan. Viet cho mot "bang mau not" nay khong con, hien chua co ai goi.
 * <li><b>Duong T86</b>: {@link #startFretDrag} + {@link #updateFretDrag}. Day
 *     va o nhip CHOT ngay luc dat ngon, sau do keo ngang chi doi SO NGAN; keo
 *     doc khong an gi. Day la cu chi chu du an chot.
 * </ul>
 * Hai duong KHONG gop duoc (mot cai do vi tri lien tuc, mot cai chot vi tri
 * roi dem buoc) va duong cu KHONG bi sua de nhuong cho duong moi: sua de la
 * mat luon, con de do thi lan nao can lai co ngay.
 *
 * <p>Tu {@link #endDrag} tro xuong (chen not that, ve not mo, goi y) thi HAI
 * duong dung chung het - do la cho dat tien cua lop nay.
 *
 * <p>Chia viec ro rang:
 * <ul>
 * <li>{@link TGHitTester} (thuan logic, o lib) do ra vi tri - khong co gi o day.
 * <li>Lop nay giu TRANG THAI keo va VE not mo. Khong sua mo hinh.
 * <li>{@link TGDropNoteAction} chen not that, qua action co san cua engine.
 * </ul>
 *
 * <h3>Muot</h3>
 * Khi keo, moi khung hinh chi goi {@code songView.redraw()}. KHONG goi
 * {@code refreshLayoutPainter()}: anh dem ca ban nhac khong he doi trong luc keo,
 * nen moi khung chi dan lai anh dem cu (do ~2.3ms) roi ve not mo len tren. Neu
 * lam lai anh dem thi moi khung mat 20-25ms va se giat thay ro.
 *
 * <h3>Goi y khong chay tren luong ve</h3>
 * Goi y duoc tinh trong {@link #updateDrag} (luc ngon tay di chuyen) roi nho
 * vao {@link #suggestedFrets}. Luc ve chi DOC mang da nho, khong tinh gi.
 */
public class TGNoteDragController {

	/** Khong ke qua mot ngan nay thi khong coi la mot vi tri de goi y. */
	private static final int SUGGESTION_SEARCH_RANGE = 24;

	/** Do mo cua not dang keo. */
	private static final int ALPHA_GHOST = 170;
	/** Do mo cua cac vi tri goi y khac. */
	private static final int ALPHA_SUGGESTION = 70;
	/** Do mo cua vach chi diem (cot phach, dong day) va day noi toi ngon tay. */
	private static final int ALPHA_GUIDE = 95;

	// ------------------------------------------------------ lech khoi ngon tay
	//
	// Dau ngon tay che dung cho dang nham. Chu du an chon cach LECH (khong lam
	// kinh lup). Hai con so duoi day do tren may that: 24 + 40dp cho khoang
	// cach 47dp tinh tu diem cham - vua du ra khoi vung bi dau ngon tay va mong
	// che, ma chua xa toi muc mat lien he "cai nay la cua ngon tay minh".
	//
	// QUAN TRONG: lech o day la lech DIEM DO, KHONG phai lech phan ve. Xem
	// phan giai thich o updateDrag().
	private static final float OFFSET_X_DP = 24f;
	private static final float OFFSET_Y_DP = 40f;
	/** Noi rong vung cam quanh chip che do, de not mo khong dinh sat vien chip. */
	private static final float RESERVE_PAD_DP = 10f;
	/** Sat mep ngang hon the nay thi phai lat huong lech sang ben kia. */
	private static final float RESERVE_SIDE_DP = 12f;

	private TGSongViewController controller;

	private boolean dragging;
	/** Truong do dang keo, theo {@code TGDuration.QUARTER} v.v. */
	private int durationValue = TGDuration.QUARTER;
	private boolean dotted;
	private boolean rest;

	private float fingerX;
	private float fingerY;
	/** Diem THAT SU duoc do ra vi tri = ngon tay + do lech. */
	private float probeX;
	private float probeY;
	/**
	 * true = day not mo sang TRAI. Vong chon not nam mep nao thi day not mo
	 * sang mep kia, vi ban tay di tu phia vong toi.
	 */
	private boolean pushLeft = true;
	/** Chip che do - tim mot lan roi nho lai, dung tim moi khung hinh. */
	private View modeChip;
	private TGHitPoint hitPoint;

	/**
	 * Ngan goi y cho tung day, chi so 0 = day so 1. -1 = khong co ngan nao thuoc
	 * giong. Tinh san luc keo, chi doc luc ve.
	 */
	private int[] suggestedFrets;
	/** Ngan se chen khi tha, da tinh san. -1 = khong chen duoc. */
	private int dropFret = -1;
	/** So hieu day se chen khi tha (quan trong khi tha tren khuong nhac). */
	private int dropString = -1;

	private boolean suggestionsEnabled = true;

	// ------------------------------------------------ T86: nhan giu + keo ngang

	/**
	 * Keo bao nhieu dp thi nhay mot ngan.
	 *
	 * <p>Chot bang cach bam thu tren may that (mat do 280dpi, ban nhac rong
	 * 823dp): 16dp thi mot cai run tay nhay hai ngan mot luc; 40dp thi keo het
	 * be rong man hinh moi duoc 20 ngan, nguoi dung phai nhac ngon ra giua
	 * duong. 28dp cho ca tam 0-24 nam trong 672dp - vua trong MOT lan keo, ma
	 * mot cai run tay (duoi touchSlop, khoang 8dp) khong du de nhay ngan.
	 */
	private static final float FRET_STEP_DP = 28f;

	/** true = dang o duong T86. false = duong cu (T11). */
	private boolean fretMode;
	/** x cua ngon tay luc nhan giu - moc de dem do dich ngang. */
	private float anchorX;
	/** Ngan luc cu chi bat dau. */
	private int baseFret;
	/**
	 * Ngan cao nhat cua be dang soan. Doc tu {@code track.getMaxFret()} chu
	 * KHONG ghi cung 24: bass, ukulele, be go moi thu mot kieu.
	 */
	private int maxFret;

	private UIColor ghostColor;
	private UIColor suggestionColor;

	public TGNoteDragController(TGSongViewController controller) {
		this.controller = controller;
	}

	/**
	 * Bat dau keo. {@code durationValue} theo cac hang so cua {@code TGDuration}.
	 *
	 * Chi che do Soan moi keo duoc (T24): o che do khac, ve mot not mo roi cuoi
	 * cung tu choi chen la lua nguoi dung. Cau tra loi lay o BANG CU CHI (T89),
	 * lop nay khong tu biet che do nao duoc keo.
	 */
	public void startDrag(int durationValue, boolean dotted, boolean rest) {
		if(!TGModeManager.getInstance(this.controller.getContext()).allows(TGGesture.NOTE_CIRCLE_DRAG) ) {
			return;
		}
		this.dragging = true;
		this.durationValue = durationValue;
		this.dotted = dotted;
		this.rest = rest;
		this.hitPoint = null;
		this.suggestedFrets = null;
		this.dropFret = -1;
		this.dropString = -1;
	}

	/**
	 * T86 - BAT DAU cu chi nhan-giu: chot day + o nhip tai (x,y), tu gio keo
	 * ngang la doi so ngan.
	 *
	 * <h3>Vi sao khong dung lai {@link #updateDrag}</h3>
	 * {@code updateDrag} do LAI vi tri moi khung hinh, nen ngon tay nhich len
	 * mot chut la doi sang day khac. Chu du an chon dung dieu nguoc lai: day
	 * chon bang CHO DAT NGON nen nhin la thay, va chi mot huong di chuyen co
	 * tac dung nen tay run khong lam sai. Hai yeu cau nay loai tru nhau,
	 * khong co cach gop.
	 *
	 * <h3>Chi tren khuong TABLATURE</h3>
	 * Tra false o khuong nhac 5 dong: o do khong co "day" nao de chot, va "so
	 * ngan" khong phai thu nguoi dung dang nhin. Tra false chu khong doan bua
	 * mot day - nguoi goi se de duong cu (cuon ban nhac) chay nhu truoc T86.
	 *
	 * @param durationValue truong do dang chon tren hang truong do
	 * @return true neu da vao che do keo. false = cu chi nay khong phai cu chi
	 *         dat not (ngoai khuon nhac, khuong nhac 5 dong, be bo go, che do
	 *         Xem/Phat) va nguoi goi phai de duong cu chay nhu truoc.
	 */
	public boolean startFretDrag(float x, float y, int durationValue, boolean dotted) {
		// BANG CU CHI (T89) - khong tu hoi "co duoc sua khong" nua.
		if(!TGModeManager.getInstance(this.controller.getContext()).allows(TGGesture.LONG_PRESS_FRET_DRAG) ) {
			return false;
		}
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getSong() == null ) {
			return false;
		}
		TGHitTester tester = new TGHitTester(layout);
		// BAY 20: findHitPoint KHONG tu choi theo y, nen phai hoi
		// isInsideStaffArea moi biet ngon tay co that su o tren ban nhac.
		if(!tester.isInsideStaffArea(x, y) ) {
			return false;
		}
		int voice = this.controller.getCaret().getVoice();
		TGHitPoint hit = tester.findHitPoint(x, y, voice);
		if( hit == null || !hit.isValid() || hit.getRegion() != TGHitPoint.REGION_TABLATURE ) {
			return false;
		}
		TGTrackImpl track = hit.getTrack();
		if( track == null || track.isPercussion() || hit.getStringNumber() < 1 ) {
			return false;
		}

		this.dragging = true;
		this.fretMode = true;
		this.durationValue = durationValue;
		this.dotted = dotted;
		this.rest = false;
		this.hitPoint = hit;
		this.fingerX = x;
		this.fingerY = y;
		this.anchorX = x;
		this.maxFret = Math.max(track.getMaxFret(), 0);

		// Dung lai dung ham cua duong cu de co bo goi y + dropString. No dat
		// luon dropFret = ngan goi y cua day dang cham; ngan bat dau duoc ghi
		// de ngay ben duoi.
		this.updateSuggestions();
		this.baseFret = this.resolveStartFret(tester, hit, x, y);
		this.dropFret = this.baseFret;
		this.applyFingerOffset();

		this.controller.redraw();
		return true;
	}

	/**
	 * Ngan de BAT DAU keo tu do.
	 *
	 * <h3>Nhan giu dung tren mot not da co = sua chinh not do</h3>
	 * Mo hinh thao tac chu du an da chot (javadoc {@link TGMarqueeController})
	 * noi: "keo tu tren mot not = danh cho viec di chuyen/sua not do". Nen o
	 * day KHONG dat chong mot not thu hai: bat dau tu ngan hien tai cua not
	 * do, va luc nha tay {@code TGChangeNoteAction} (qua
	 * {@code TGMeasureManager.addNoteKeepingDuration}) go not cu tren cung day
	 * cung phach roi dat not moi vao - tuc la NGAN CUA CHINH NOT DO doi, trong
	 * mot buoc hoan tac, va truong do cua phach giu nguyen.
	 *
	 * <h3>Cho trong = ngan goi y theo tong, khong phai ngan 0</h3>
	 * Ngan 0 (day buong) chi dung voi dung mot tong; mo ra la phai keo trung
	 * binh nam sau ngan. Ngan goi y dung lai {@code TGKeyScaleUtil} - cung bo
	 * ma cham-mot-phat (T69) dang dung, nen hai duong nhap lieu cho cung ket
	 * qua. Nguoi dung tat goi y trong Tuy chon thi {@link #updateSuggestions}
	 * da tra ve 0, va o day khong doan lai.
	 */
	private int resolveStartFret(TGHitTester tester, TGHitPoint hit, float x, float y) {
		TGNoteImpl note = tester.findNoteAt(x, y);
		if( note != null && note.getString() == hit.getStringNumber() ) {
			return this.clampFret(note.getValue());
		}
		return this.clampFret(this.dropFret);
	}

	/**
	 * T86 - ngon tay da keo toi (x,y). CHI so ngan doi.
	 *
	 * <p>Toa do y duoc nho lai de ve con so canh ngon tay, nhung khong he tham
	 * gia vao viec tinh ngan: "keo doc khong an gi" la yeu cau cua chu du an,
	 * khong phai cho sot.
	 *
	 * @return true neu so ngan vua NHAY mot buoc - nguoi goi rung mot cai
	 */
	public boolean updateFretDrag(float x, float y) {
		if(!this.dragging || !this.fretMode ) {
			return false;
		}
		this.fingerX = x;
		this.fingerY = y;
		this.applyFingerOffset();

		int steps = Math.round((x - this.anchorX) / (FRET_STEP_DP * this.getDensity()));
		int fret = this.clampFret(this.baseFret + steps);
		boolean stepped = (fret != this.dropFret);
		this.dropFret = fret;

		this.controller.redraw();
		return stepped;
	}

	private int clampFret(int fret) {
		return Math.max(0, Math.min(fret, this.maxFret));
	}

	/**
	 * Ngon tay vua di chuyen toi (x,y) TRONG HE TOA DO cua {@code TGSongView}.
	 * Nguoi goi phai tu quy doi neu su kien den tu view khac.
	 */
	public void updateDrag(float x, float y) {
		if (!this.dragging) {
			return;
		}
		this.fingerX = x;
		this.fingerY = y;
		this.applyFingerOffset();

		TGLayout layout = this.controller.getLayout();
		int voice = this.controller.getCaret().getVoice();
		this.hitPoint = new TGHitTester(layout).findHitPoint(this.probeX, this.probeY, voice);
		this.updateSuggestions();

		this.controller.redraw();
	}

	/**
	 * Vong chon not dang o mep nao. Not mo bi day sang mep NGUOC LAI: ban tay
	 * di tu phia vong toi nen chinh phia do la phia bi che nhieu nhat.
	 */
	public void setRingSideLeft(boolean ringSideLeft) {
		this.pushLeft = !ringSideLeft;
	}

	/**
	 * Tinh diem do = ngon tay + do lech, roi LAT huong khi diem do sap roi vao
	 * cho khong duoc phep.
	 *
	 * <h3>Vi sao lech DIEM DO chu khong lech phan ve</h3>
	 * Hai cach deu lam not mo roi ra khoi dau ngon tay. Nhung neu lech phan ve
	 * thi hit-test van chay theo ngon tay, nghia la not roi vao cho NGUOI DUNG
	 * KHONG NHIN - dung kieu loi im lang du an da dinh nhieu lan. Lech diem do
	 * thi not mo van duoc ve tai {@code hit.getSnapX/SnapY} nhu truoc, tuc la
	 * "thay o dau = tha vao do" dung theo dinh nghia, khong con cho nao de lech.
	 *
	 * <h3>Vung cam</h3>
	 * Dai tren cung co thanh cong cu va chip che do (T24) de len. Day not mo vao
	 * do la giau no di - con te hon khong lech gi. Gap mep thi lat nguoc huong,
	 * khong phai ep sat (ep sat se lam not mo dung yen trong khi ngon tay van di,
	 * nguoi dung tuong app treo).
	 */
	private void applyFingerOffset() {
		float density = this.getDensity();
		float dx = (OFFSET_X_DP * density);
		float dy = (OFFSET_Y_DP * density);
		float width = this.getViewWidth();

		float offsetX = (this.pushLeft ? -dx : dx);
		float offsetY = -dy;

		float x = (this.fingerX + offsetX);
		float y = (this.fingerY + offsetY);
		if (y < 0f || this.isUnderModeChip(x, y, density)) {
			offsetY = dy;
		}
		if (width > 0) {
			float margin = (RESERVE_SIDE_DP * density);
			if ((this.fingerX + offsetX) < margin) {
				offsetX = dx;
			} else if ((this.fingerX + offsetX) > (width - margin)) {
				offsetX = -dx;
			}
		}
		this.probeX = (this.fingerX + offsetX);
		this.probeY = (this.fingerY + offsetY);
	}

	/**
	 * Diem nay co nam duoi chip che do (T24) khong.
	 *
	 * <p>Hoi THANG kich thuoc that cua chip chu khong ghi lai mot con so thu
	 * hai: chip doi chieu cao hay doi ben thi cho nay tu dung theo. Danh sach
	 * thu hai la nguon loi cam - du an da dinh nhieu lan.
	 *
	 * <p>Chi cam dung o cho chip DANG NAM, khong cam ca dai ngang tren cung:
	 * khuong nhac 5 dong cua he thong dau tien nam ngay o dai do, cam het thi
	 * khong bao gio keo not len khuong nhac duoc nua.
	 */
	private boolean isUnderModeChip(float x, float y, float density) {
		View chip = this.getModeChip();
		TGSongView view = this.controller.getSongView();
		if (chip == null || view == null || chip.getVisibility() != View.VISIBLE) {
			return false;
		}
		int[] from = new int[2];
		int[] to = new int[2];
		chip.getLocationOnScreen(from);
		view.getLocationOnScreen(to);
		float pad = (RESERVE_PAD_DP * density);
		float left = ((from[0] - to[0]) - pad);
		float right = (left + chip.getWidth() + (pad * 2f));
		float bottom = ((from[1] - to[1]) + chip.getHeight() + pad);
		return (y < bottom && x > left && x < right);
	}

	private View getModeChip() {
		if (this.modeChip == null) {
			TGSongView view = this.controller.getSongView();
			View root = (view != null ? view.getRootView() : null);
			if (root != null) {
				this.modeChip = root.findViewById(R.id.tgModeSwitch);
			}
		}
		return this.modeChip;
	}

	private float getDensity() {
		TGSongView view = this.controller.getSongView();
		if (view == null) {
			return 1f;
		}
		return view.getResources().getDisplayMetrics().density;
	}

	private float getViewWidth() {
		TGSongView view = this.controller.getSongView();
		return (view != null ? view.getWidth() : 0f);
	}

	/** Bo keo, khong chen gi. */
	public void cancelDrag() {
		this.dragging = false;
		this.fretMode = false;
		this.hitPoint = null;
		this.suggestedFrets = null;
		this.controller.redraw();
	}

	/**
	 * Tha ngon tay ra. Chen not that neu diem tha hop le.
	 *
	 * @return true neu da gui yeu cau chen
	 */
	public boolean endDrag() {
		boolean dropped = false;
		if (this.dragging && this.hitPoint != null && this.hitPoint.isValid()) {
			dropped = this.callDropNote(this.hitPoint);
		}
		this.dragging = false;
		this.fretMode = false;
		this.hitPoint = null;
		this.suggestedFrets = null;
		this.controller.redraw();
		return dropped;
	}

	public boolean isDragging() {
		return this.dragging;
	}

	public boolean isSuggestionsEnabled() {
		return this.suggestionsEnabled;
	}

	/** T13 quy tac 3: tat duoc hoan toan. */
	public void setSuggestionsEnabled(boolean suggestionsEnabled) {
		this.suggestionsEnabled = suggestionsEnabled;
	}

	// ---------------------------------------------------------------- goi y

	/**
	 * Tinh san cac vi tri thuoc giong cho diem dang hover.
	 *
	 * <p>Tren khuong TABLATURE thi viec nay co nghia that: ngan dan la nua cung,
	 * phan lon ngan KHONG thuoc giong. Moi day duoc goi y mot ngan.
	 *
	 * <p>Tren khuong nhac 5 dong thi KHONG goi y gi, va day khong phai bo sot:
	 * moi dong/khe tren khuong la mot bac nhac, bac do cong dau hoa bieu cua no
	 * LUON thuoc giong. Noi cach khac khuong nhac tu no da la bang goi y.
	 * {@code TGHitTesterCheck} co kiem thu dieu nay (1767 bac).
	 */
	private void updateSuggestions() {
		this.suggestedFrets = null;
		this.dropFret = -1;
		this.dropString = -1;

		if (this.rest || this.hitPoint == null || !this.hitPoint.isValid()) {
			return;
		}
		TGTrackImpl track = this.hitPoint.getTrack();
		TGMeasureImpl measure = this.hitPoint.getMeasure();

		if (this.hitPoint.getRegion() == TGHitPoint.REGION_SCORE) {
			// Cao do da ro tu bac tren khuong - chi con tim the bam.
			// T71: tranh day ma phach dich da co not (xem TGHitTester).
			TGBeat targetBeat = this.hitPoint.getBeat();
			int voiceIndex = this.controller.getCaret().getVoice();
			int[] stringAndFret = new TGHitTester(this.controller.getLayout())
					.findStringAndFret(track, this.hitPoint.getMidiValue(),
							(targetBeat != null ? targetBeat.getVoice(voiceIndex) : null));
			if (stringAndFret != null) {
				this.dropString = stringAndFret[0];
				this.dropFret = stringAndFret[1];
			}
			return;
		}
		if (this.hitPoint.getRegion() != TGHitPoint.REGION_TABLATURE || track.isPercussion()) {
			return;
		}

		int keySignature = measure.getKeySignature();
		int homeFret = this.findHomeFret(measure);
		int maxFret = Math.min(track.getMaxFret(), SUGGESTION_SEARCH_RANGE);
		int count = track.stringCount();

		int[] frets = new int[count];
		for (int number = 1; number <= count; number++) {
			TGString string = track.getString(number);
			frets[number - 1] = (string != null
					? TGKeyScaleUtil.suggestFret(string.getValue(), keySignature, homeFret, maxFret)
					: -1);
		}
		this.suggestedFrets = frets;

		this.dropString = this.hitPoint.getStringNumber();
		int hovered = frets[Math.max(0, Math.min(this.dropString - 1, count - 1))];
		// Tat goi y thi tha ra day buong - khong tu chon cao do thay nguoi dung.
		this.dropFret = (this.suggestionsEnabled ? hovered : 0);
		if (this.dropFret < 0) {
			this.dropFret = 0;
		}
	}

	/**
	 * Vung tay dang o, uoc theo cac not DA CO trong o nhip. Lay trung vi de mot
	 * not le o ngan 12 khong keo lech ca o nhip.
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

	// ----------------------------------------------------------------- chen

	private boolean callDropNote(TGHitPoint hit) {
		TGMeasureImpl measure = hit.getMeasure();
		TGBeatImpl beat = hit.getBeat();
		int voiceIndex = this.controller.getCaret().getVoice();
		if (!this.rest && (this.dropFret < 0 || this.dropString < 1)) {
			return false;
		}
		TGString string = hit.getTrack().getString(Math.max(this.dropString, 1));
		if (string == null) {
			return false;
		}
		TGDuration duration = this.controller.getSongManager().getFactory().newDuration();
		duration.setValue(this.durationValue);
		duration.setDotted(this.dotted);

		TGActionProcessor processor = new TGActionProcessor(this.controller.getContext(), TGDropNoteAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, hit.getTrack());
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, measure.getHeader());
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_POSITION, Long.valueOf(hit.getStart()));
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING, string);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_DURATION, duration);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_FRET, Integer.valueOf(Math.max(this.dropFret, 0)));
		if (beat != null) {
			processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_VOICE, beat.getVoice(voiceIndex));
		}
		processor.setAttribute(TGDropNoteAction.ATTRIBUTE_REST, Boolean.valueOf(this.rest));
		processor.process();

		return true;
	}

	// ------------------------------------------------------------------- ve

	/**
	 * Ve not mo va cac vi tri goi y. Goi SAU khi da dan anh dem ban nhac, giong
	 * cho {@code TGCaret.paintCaret} duoc goi.
	 */
	public void paint(TGLayout layout, UIPainter painter) {
		if (!this.dragging) {
			return;
		}
		this.loadColors();
		// BAY: TGPainterImpl to mang dac (PATH_FILL) bang mau NEN, khong phai
		// mau VIEN. Thieu dong nay thi dau not den, dau lang va not mo bay theo
		// ngon tay deu duoc to bang mau trang cua nen ban nhac - tuc la VO HINH.
		// Da do tren may that: keo not ra ngoai o nhip thi khong thay gi ca.
		painter.setBackground(this.ghostColor);

		TGHitPoint hit = this.hitPoint;
		if (hit == null || !hit.isValid()) {
			// Chua vao vung ban nhac - van ve not bam theo diem do de nguoi dung
			// thay minh dang keo cai gi va dang nham vao dau.
			this.paintFloatingGhost(layout, painter);
			this.restoreBackground(layout, painter);
			return;
		}
		this.paintLandingGuides(layout, painter, hit);
		if (hit.getRegion() == TGHitPoint.REGION_TABLATURE) {
			this.paintTabSuggestions(layout, painter, hit);
			this.paintTabGhost(layout, painter, hit);
			if( this.fretMode ) {
				this.paintFretReadout(layout, painter);
				// T86b: ngan doi thi cao do doi - khuong nhac phai nhich theo
				// NGAY trong luc keo, khong cho toi luc nha tay.
				this.paintFretScoreGhost(layout, painter, hit);
			}
		} else {
			this.paintScoreGhost(layout, painter, hit);
		}
		this.restoreBackground(layout, painter);
	}

	/**
	 * Tra mau nen lai cho engine. Lop nay ve SAU cung nen thuc te khong ai doc
	 * phai mau nen cua no, nhung de lai mot trang thai la cho lan ve sau la
	 * dung kieu bay im lang du an da dinh nhieu lan.
	 */
	private void restoreBackground(TGLayout layout, UIPainter painter) {
		if (layout.getResources() != null) {
			painter.setBackground(layout.getResources().getBackgroundColor());
		}
	}

	/**
	 * Vach chi diem: mot cot doc o dung PHACH se tha vao, mot dong ngang o dung
	 * DAY se tha vao, va mot day noi tu dau ngon tay len not mo.
	 *
	 * <p>Vi sao can: rieng viec day not mo ra xa ngon tay chua du: nguoi dung
	 * nhin thay mot not lo lung cach ngon tay 47dp va khong co gi noi no voi
	 * dau ngon tay, cung khong co gi khang dinh "dung cot nay, dung dong nay".
	 * Ba net nay tra lai ca hai thu, va deu la net MO (alpha {@value #ALPHA_GUIDE})
	 * nen khong tranh cho voi not mo dang la thu duoc chu y.
	 *
	 * <p>Dong ngang chi ve o khuong tablature. Tren khuong nhac 5 dong, "dong
	 * nao" khong phai thong tin nguoi dung can - cao do da hien bang ten not.
	 */
	private void paintLandingGuides(TGLayout layout, UIPainter painter, TGHitPoint hit) {
		TGMeasureImpl measure = hit.getMeasure();
		if (measure == null || measure.getTs() == null) {
			return;
		}
		float x1 = measure.getPosX();
		float x2 = (x1 + measure.getWidth(layout) + measure.getSpacing());
		float y1 = measure.getPosY();
		float y2 = (y1 + measure.getTs().getSize());

		painter.setForeground(this.ghostColor);
		painter.setAlpha(ALPHA_GUIDE);
		painter.setLineWidth(1f);
		painter.setLineStyleDash();
		painter.initPath(UIPainter.PATH_DRAW);
		painter.moveTo(hit.getSnapX(), y1);
		painter.lineTo(hit.getSnapX(), y2);
		if (hit.getRegion() == TGHitPoint.REGION_TABLATURE) {
			painter.moveTo(x1, hit.getSnapY());
			painter.lineTo(x2, hit.getSnapY());
		}
		// Day noi ngon tay <-> not mo. Khong co no thi not mo trong nhu mot thu
		// tu nhien hien ra o cho khac, khong ai hieu no di theo ngon tay minh.
		painter.moveTo(this.fingerX, this.fingerY);
		painter.lineTo(hit.getSnapX(), hit.getSnapY());
		painter.closePath();

		painter.setLineStyleSolid();
		painter.setLineWidth(UIPainter.THINNEST_LINE_WIDTH);
		painter.setAlpha(255);
	}

	private void loadColors() {
		if (this.ghostColor == null || this.ghostColor.isDisposed()) {
			this.ghostColor = this.controller.getResourceFactory().createColor(10, 90, 200);
		}
		if (this.suggestionColor == null || this.suggestionColor.isDisposed()) {
			this.suggestionColor = this.controller.getResourceFactory().createColor(0, 140, 90);
		}
	}

	/** Not mo bam theo ngon tay khi chua tro vao cho hop le nao. */
	private void paintFloatingGhost(TGLayout layout, UIPainter painter) {
		float size = (layout.getStringSpacing() * 0.9f);
		painter.setAlpha(ALPHA_SUGGESTION);
		painter.setForeground(this.ghostColor);
		painter.initPath(UIPainter.PATH_FILL);
		// addCircle cua TGPainterImpl nhan TAM hinh tron, khong phai goc trai tren.
		painter.addCircle(this.probeX, this.probeY, size);
		painter.closePath();
		painter.setAlpha(255);
	}

	/**
	 * T13 muc 1: cac ngan thuoc giong tren TUNG day, tai dung cot se tha vao.
	 * Chi la nen chi dan - khong chan, khong ep.
	 */
	private void paintTabSuggestions(TGLayout layout, UIPainter painter, TGHitPoint hit) {
		if (!this.suggestionsEnabled || this.suggestedFrets == null || this.rest) {
			return;
		}
		TGMeasureImpl measure = hit.getMeasure();
		float spacing = layout.getStringSpacing();
		float tabTop = (measure.getPosY() + measure.getTs().getPosition(TGTrackSpacing.POSITION_TABLATURE));

		painter.setFont(layout.getResources().getNoteFont());
		painter.setForeground(this.suggestionColor);
		painter.setAlpha(ALPHA_SUGGESTION);
		for (int index = 0; index < this.suggestedFrets.length; index++) {
			int fret = this.suggestedFrets[index];
			if (fret < 0 || (index + 1) == hit.getStringNumber()) {
				continue;
			}
			// DIEM LAT nam trong TGHitTester; o day chi dung lai dung cong thuc
			// ve cua engine: day so n o dong thu (n-1) tinh tu tren.
			float y = (tabTop + (((index + 1) * spacing) - spacing));
			this.drawCenteredText(painter, String.valueOf(fret), hit.getSnapX(), y);
		}
		painter.setAlpha(255);
	}

	/** Not mo tren khuong tablature: con so ngan dan se chen. */
	private void paintTabGhost(TGLayout layout, UIPainter painter, TGHitPoint hit) {
		painter.setFont(layout.getResources().getNoteFont());
		painter.setForeground(this.ghostColor);
		painter.setAlpha(ALPHA_GHOST);

		String text = (this.rest ? "-" : String.valueOf(Math.max(this.dropFret, 0)));
		float size = (layout.getStringSpacing() * 1.1f);
		painter.initPath(UIPainter.PATH_DRAW);
		painter.addRoundedRectangle(hit.getSnapX() - (size / 2f), hit.getSnapY() - (size / 2f),
				size, size, (size / 4f));
		painter.closePath();
		this.drawCenteredText(painter, text, hit.getSnapX(), hit.getSnapY());

		painter.setAlpha(255);
	}

	/**
	 * T86: so ngan hien NGAY CANH ngon tay trong luc keo.
	 *
	 * <h3>Vi sao can, du not mo o cot sap tha da co san con so do</h3>
	 * Trong cu chi T86, cot tha duoc CHOT tu luc dat ngon, con ngon tay thi
	 * keo ngang di xa - cuoi mot cu keo 24 ngan no cach cot do gan het be rong
	 * man hinh. Mat nguoi dung o dau ngon tay chu khong o cot. Khong co con so
	 * o day thi keo nhu keo trong suong mu: khong biet dang o ngan may, phai
	 * nheo mat sang cho khac doc.
	 *
	 * <p>Dung lai dung {@link #applyFingerOffset}: con so cung bi dau ngon tay
	 * che y nhu not mo, va chinh ham do da biet cach lat huong khi gap mep man
	 * hinh hay chip che do.
	 */
	private void paintFretReadout(TGLayout layout, UIPainter painter) {
		float size = (layout.getStringSpacing() * 1.8f);
		painter.setFont(layout.getResources().getNoteFont());
		painter.setBackground(this.ghostColor);
		painter.setForeground(this.ghostColor);
		painter.setAlpha(ALPHA_GHOST);
		painter.initPath(UIPainter.PATH_DRAW);
		painter.addRoundedRectangle(this.probeX - (size / 2f), this.probeY - (size / 2f),
				size, size, (size / 4f));
		painter.closePath();
		this.drawCenteredText(painter, String.valueOf(Math.max(this.dropFret, 0)),
				this.probeX, this.probeY);
		painter.setAlpha(255);
	}

	/** Not mo tren khuong nhac 5 dong: dau not + duoi + mui, dung hinh truong do. */
	private void paintScoreGhost(TGLayout layout, UIPainter painter, TGHitPoint hit) {
		float lineSpacing = layout.getScoreLineSpacing();
		float scale = layout.getScale();
		float x = hit.getSnapX();
		float y = hit.getSnapY();

		painter.setForeground(this.ghostColor);
		painter.setAlpha(ALPHA_GHOST);

		if (this.rest) {
			// Dau lang: mot thanh ngang don gian, du de biet se tha vao dau.
			painter.initPath(UIPainter.PATH_FILL);
			painter.addRectangle(x - lineSpacing, y - (lineSpacing / 4f), (lineSpacing * 2f), (lineSpacing / 2f));
			painter.closePath();
			painter.setAlpha(255);
			return;
		}

		boolean hollow = (this.durationValue <= TGDuration.HALF);
		painter.initPath(hollow ? UIPainter.PATH_DRAW : UIPainter.PATH_FILL);
		TGNotePainter.paintNote(painter, x, y - (lineSpacing / 2f), lineSpacing);
		painter.closePath();

		// Duoi not: not tron khong co duoi.
		if (this.durationValue > TGDuration.WHOLE) {
			float stemX = (x + layout.getScoreNoteWidth());
			float stemTop = (y - (lineSpacing * 3.5f));
			painter.initPath(UIPainter.PATH_DRAW);
			painter.moveTo(stemX, y - (lineSpacing / 2f));
			painter.lineTo(stemX, stemTop);
			// Moc: mot gach cho moc don, hai gach cho moc kep tro len.
			int flags = this.countFlags();
			for (int i = 0; i < flags; i++) {
				float flagY = (stemTop + (i * (lineSpacing * 0.7f)));
				painter.moveTo(stemX, flagY);
				painter.lineTo(stemX + (lineSpacing * 0.9f), flagY + (lineSpacing * 0.8f));
			}
			painter.closePath();
		}

		if (this.dotted) {
			float dot = (2.5f * scale);
			painter.initPath(UIPainter.PATH_FILL);
			painter.addCircle(x + layout.getScoreNoteWidth() + dot, y - (lineSpacing / 2f), dot);
			painter.closePath();
		}

		// Ten not va the bam, de nguoi dung biet minh sap tha ra cai gi.
		if (hit.getMidiValue() >= 0) {
			painter.setFont(layout.getResources().getNoteFont());
			String name = TGMusicKeyUtils.noteName(hit.getMidiValue(), hit.getMeasure().getKeySignature());
			String label = (name != null ? name : "");
			if (this.dropString >= 1 && this.dropFret >= 0) {
				label = (label + " (" + this.dropString + "/" + this.dropFret + ")");
			} else {
				// Cao do nay khong day nao voi duoc. Phai noi ra: tha xuong se khong
				// co gi xay ra, va "khong bao gi" chinh la kieu loi im lang ma du an
				// da dinh nhieu lan.
				label = (label + " - ngoai tam can dan");
			}
			painter.drawString(label, x + (lineSpacing * 1.2f), y + (lineSpacing * 1.6f));
		}
		painter.setAlpha(255);
	}

	/**
	 * T86b - not mo tren KHUONG NHAC trong luc keo ngang (duong T86).
	 *
	 * <h3>Vi sao can mot ham rieng, khong dung lai {@link #paintScoreGhost}</h3>
	 * {@code paintScoreGhost} ve o cho {@code hit.getSnapY()} - toa do do
	 * {@link TGHitTester} tinh ra TU NGON TAY khi ngon tay o tren khuong nhac.
	 * Trong cu chi T86 ngon tay LUON o tren khuong tablature, nen snapY la toa do
	 * mot DAY DAN, khong phai mot bac nhac. Phai tu suy ra bac nhac tu (day, ngan).
	 *
	 * <h3>Khong tu tinh nhac ly - dung lai dung phep cua engine</h3>
	 * Hai buoc, ca hai deu la ma co san:
	 * <ol>
	 * <li>(day, ngan) -> cao do MIDI: {@code string.getValue() + fret}, y nguyen
	 *     {@code TGMeasureManager.getRealNoteValue(note)} - cung mot phep ma
	 *     {@code TGNotation.computePosition} nhan vao de ve not THAT.
	 * <li>cao do -> bac tren khuong: {@link TGHitTester#toScorePosition}, duoc
	 *     viet dung de la phep NGUOC cua {@code TGNotation.computePosition} va co
	 *     kiem thu vong tron trong {@code TGHitTesterCheck}.
	 * </ol>
	 * Nho vay not mo va not that dung CHUNG mot phep tinh cao do: quy uoc guitar
	 * cua app (day 1 buong doc thanh Mi quang 5) duoc giu nguyen, khong "sua" o day.
	 *
	 * <h3>Toa do y: lay dung goc ma not that lay</h3>
	 * Not that: {@code y1 = fromY + getPaintPosition(POSITION_SCORE_MIDDLE_LINES)
	 * + computePosition * (scoreLineSpacing / 2)} (xem {@code TGNoteImpl}
	 * {@code paintScoreNote} + {@code TGBeatGroup.getY1}), roi dau not duoc ve
	 * bang {@code TGNotePainter.paintNote(painter, x, y1, scoreLineSpacing)}.
	 * O day lam y HET nhu vay, nen not mo trung dung cho not that se hien ra.
	 *
	 * <h3>Muot</h3>
	 * Moi khung chi them: mot phep chia lay bac, mot phep nhan ra y, va 2-3 duong
	 * ve. KHONG goi {@code refreshLayoutPainter()}, khong tao doi tuong not, khong
	 * doc lai mo hinh bai. Cung hang gia nhu {@link #paintTabGhost}.
	 */
	private void paintFretScoreGhost(TGLayout layout, UIPainter painter, TGHitPoint hit) {
		if((layout.getStyle() & TGLayout.DISPLAY_SCORE) == 0 ) {
			// Nguoi dung tat khuong nhac - khong co cho nao de ve.
			return;
		}
		TGMeasureImpl measure = hit.getMeasure();
		TGTrackImpl track = hit.getTrack();
		if( measure == null || measure.getTs() == null || track == null || track.isPercussion() ) {
			return;
		}
		if( this.dropString < 1 || this.dropFret < 0 ) {
			return;
		}
		TGString string = track.getString(this.dropString);
		if( string == null ) {
			return;
		}
		int midiValue = (string.getValue() + this.dropFret);
		int position = TGHitTester.toScorePosition(measure.getClef(), measure.getKeySignature(), midiValue);

		float lineSpacing = layout.getScoreLineSpacing();
		float scoreTop = (measure.getPosY()
				+ measure.getTs().getPosition(TGTrackSpacing.POSITION_SCORE_MIDDLE_LINES));
		float x = hit.getSnapX();
		float y = (scoreTop + (position * (lineSpacing / 2f)));

		painter.setForeground(this.ghostColor);
		painter.setAlpha(ALPHA_GHOST);

		// Dong ke phu: ra ngoai 5 dong chinh ma khong co dong ke phu thi khong con
		// gi de dem, nguoi soan doc sai cao do ngay. Engine co ve dong ke phu cho
		// not that, nen not mo thieu no cung se lech hinh voi not that luc nha tay.
		this.paintLedgerLines(layout, painter, x, scoreTop, position);

		boolean hollow = (this.durationValue <= TGDuration.HALF);
		painter.initPath(hollow ? UIPainter.PATH_DRAW : UIPainter.PATH_FILL);
		TGNotePainter.paintNote(painter, x, y, lineSpacing);
		painter.closePath();

		// Dau hoa. BAT BUOC co, khong phai trang tri: Do va Do thang nam CUNG
		// mot bac tren khuong, nen keo tu ngan 5 sang ngan 6 ma khong ve dau
		// thang thi khuong nhac dung im - dung cai loi T86b sinh ra de chua.
		// Do tren may that: khong co dong nay, anh ngan 5 va anh ngan 6 giong
		// nhau tung diem anh o vung khuong nhac.
		//
		// BAY: KHONG goi {@code TGMeasureImpl.getNoteAccidental} - ham do CO
		// TAC DUNG PHU (no ghi vao bang registeredAccidentals cua o nhip de
		// nho "dau nay da hien roi"). Goi no moi khung hinh trong luc keo se
		// bam nat so sach do. {@code TGMusicKeyUtils.noteAccidental} la ham
		// thuan, cho cung ket qua khi trong o nhip chua co dau cung loai.
		int accidental = TGMusicKeyUtils.noteAccidental(midiValue, measure.getKeySignature());
		if( accidental != TGMusicKeyUtils.NONE ) {
			float ax = (x - (lineSpacing - (lineSpacing / 4f)));
			float ay = (y + (lineSpacing / 2f));
			painter.initPath(UIPainter.PATH_FILL);
			painter.setLineWidth(layout.getLineWidth(0));
			if( accidental == TGMusicKeyUtils.SHARP ) {
				TGKeySignaturePainter.paintSharp(painter, ax, ay, lineSpacing);
			} else if( accidental == TGMusicKeyUtils.FLAT ) {
				TGKeySignaturePainter.paintFlat(painter, ax, ay, lineSpacing);
			} else if( accidental == TGMusicKeyUtils.NATURAL ) {
				TGKeySignaturePainter.paintNatural(painter, ax, ay, lineSpacing);
			}
			painter.closePath();
		}

		// Duoi not: not tron khong co duoi. Duoi luon ve len, khong doi theo
		// huong chum phach - day la not mo, khong phai ban in.
		if( this.durationValue > TGDuration.WHOLE ) {
			float stemX = (x + layout.getScoreNoteWidth());
			float stemTop = (y - (lineSpacing * 3f));
			painter.initPath(UIPainter.PATH_DRAW);
			painter.moveTo(stemX, y + (lineSpacing / 2f));
			painter.lineTo(stemX, stemTop);
			int flags = this.countFlags();
			for (int i = 0; i < flags; i++) {
				float flagY = (stemTop + (i * (lineSpacing * 0.7f)));
				painter.moveTo(stemX, flagY);
				painter.lineTo(stemX + (lineSpacing * 0.9f), flagY + (lineSpacing * 0.8f));
			}
			painter.closePath();
		}

		if( this.dotted ) {
			float dot = (2.5f * layout.getScale());
			painter.initPath(UIPainter.PATH_FILL);
			painter.addCircle(x + layout.getScoreNoteWidth() + dot, y + (lineSpacing / 2f), dot);
			painter.closePath();
		}

		painter.setAlpha(255);
	}

	/**
	 * Dong ke phu cho not mo nam ngoai 5 dong chinh.
	 *
	 * <h3>Bac NAO nam tren dong ke - da kiem lai bang mot cao do biet truoc</h3>
	 * Khoa Sol co {@code clefOffset = 30}. Cao do MIDI 64 cho
	 * {@code position = 30 - 2 - 7*4 = 0}. Dau not duoc ve voi GOC TREN o
	 * {@code scoreTop + position * (lineSpacing/2)}, nen TAM dau not o
	 * {@code scoreTop + (position + 1) * (lineSpacing/2)}; voi bac 0 tam nam
	 * giua dong tren cung va dong thu hai - dung la mot KHE. Suy ra: bac LE nam
	 * tren dong ke, bac CHAN nam trong khe. Nam dong chinh la bac -1, 1, 3, 5, 7.
	 * Vay dong ke phu la bac -3, -5... (phia tren) va 9, 11... (phia duoi).
	 */
	private void paintLedgerLines(TGLayout layout, UIPainter painter, float x, float scoreTop, int position) {
		float half = (layout.getScoreLineSpacing() / 2f);
		float width = (layout.getScoreNoteWidth() * 2f);
		painter.initPath(UIPainter.PATH_DRAW);
		for (int p = -3; p >= position; p -= 2) {
			float ly = (scoreTop + ((p + 1) * half));
			painter.moveTo(x - (width / 4f), ly);
			painter.lineTo(x + width, ly);
		}
		for (int p = 9; p <= position; p += 2) {
			float ly = (scoreTop + ((p + 1) * half));
			painter.moveTo(x - (width / 4f), ly);
			painter.lineTo(x + width, ly);
		}
		painter.closePath();
	}

	private int countFlags() {
		switch (this.durationValue) {
		case TGDuration.EIGHTH:
			return 1;
		case TGDuration.SIXTEENTH:
			return 2;
		case TGDuration.THIRTY_SECOND:
			return 3;
		case TGDuration.SIXTY_FOURTH:
			return 4;
		default:
			return 0;
		}
	}

	private void drawCenteredText(UIPainter painter, String text, float centerX, float centerY) {
		float width = painter.getFMWidth(text);
		float middle = painter.getFMMiddleLine();
		painter.drawString(text, centerX - (width / 2f), centerY - middle);
	}

	public void dispose() {
		if (this.ghostColor != null && !this.ghostColor.isDisposed()) {
			this.ghostColor.dispose();
		}
		if (this.suggestionColor != null && !this.suggestionColor.isDisposed()) {
			this.suggestionColor.dispose();
		}
		this.ghostColor = null;
		this.suggestionColor = null;
	}
}
