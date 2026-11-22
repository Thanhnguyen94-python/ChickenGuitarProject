package app.chickenguitar.android.view.tablature;

import java.util.List;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.util.DisplayMetrics;
import android.view.View;

import app.chickenguitar.android.action.impl.selection.TGDeleteSelectionAction;
import app.chickenguitar.android.action.impl.selection.TGDuplicateSelectionAction;
import app.chickenguitar.android.action.impl.selection.TGMoveSelectionAction;
import app.chickenguitar.android.action.impl.selection.TGSetSelectionDurationAction;
import app.chickenguitar.android.action.impl.selection.TGTransposeSelectionAction;
import app.chickenguitar.android.action.impl.selection.TGSelectionActionUtil;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.graphics.control.TGHitPoint;
import app.chickenguitar.graphics.control.TGHitTester;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.graphics.control.TGNoteImpl;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.ui.resource.UIRectangle;

/**
 * Quet chon hinh chu nhat tren khuon nhac (T35).
 *
 * <h3>Mo hinh thao tac (chu du an chot, khong duoc doi)</h3>
 * <ul>
 * <li>Keo tu <b>vung trong</b> cua khuon nhac = quet chon hinh chu nhat.
 * <li>Keo tu <b>tren mot not</b> = danh cho viec di chuyen/sua not do.
 * <li>Keo tu <b>vong tron chon not</b> = dat not ({@link TGNoteDragController}).
 * <li><b>Khong co quy uoc trai&rarr;phai / phai&rarr;trai.</b> Hai chieu keo cho
 *     ket qua y nhau - {@link TGScoreSelection} tu chuan hoa hai dau.
 * </ul>
 *
 * <h3>Chi song o che do Soan</h3>
 * Cong duy nhat la {@link TGModeManager#canEdit()}. Hoi o {@link #begin} (de khong
 * arm) va o {@link #draw} (de khong con gi tren man hinh neu nguoi dung doi che do
 * giua duong). Hoi o hai cho vi mot cu doi che do co the xay ra giua luc dang keo.
 *
 * <h3>Ve o TANG PHAN CUNG, khong ve vao anh dem</h3>
 * {@link #draw} nhan {@code android.graphics.Canvas} cua
 * {@link TGSongView#onDraw} - tang duoc tang toc phan cung. KHONG di qua
 * {@code UIPainter} / {@code TGSongViewLayoutPainter}: anh dem ca ban nhac ve bang
 * Canvas phan mem, da do that la 40,5ms moi khung so voi 2,0ms o tang nay
 * (BAY 4 trong {@code docs/ORIENT.md}).
 *
 * <h3>Khong co hieu ung mo dan khi chot vung chon - co y</h3>
 * Mot hieu ung mo dan can mot vong {@code postInvalidateOnAnimation}, va moi
 * khung cua vong do lam {@code TGSongView.onDraw} ve lai anh dem ca ban nhac
 * (19-20ms, no T7c). Hieu ung 160ms se ra 8 khung giat. Khong co hieu ung con
 * hon hieu ung giat; ban than cu keo da la phan hoi lien tuc roi.
 *
 * <h3>Cho noi cho buoc sau (xoa / chuyen quang / doi truong do)</h3>
 * {@link #getSelection()} tra ve mot {@link TGScoreSelection} gom be, khoang
 * tick va khoang day. Lenh moi chi can doc sau gia tri do - khong can biet gi
 * ve cu chi hay ve viec ve.
 */
public class TGMarqueeController {

	/** Mau chu dao cua app (colorPrimary #FF8F00). Giu mot cho de doi mot lan. */
	private static final int ACCENT_R = 0xFF;
	private static final int ACCENT_G = 0x8F;
	private static final int ACCENT_B = 0x00;

	/** Do mo cua long khung dang keo. */
	private static final int ALPHA_DRAG_FILL = 38;
	/** Do mo cua vien khung dang keo. */
	private static final int ALPHA_DRAG_STROKE = 215;
	/** Do mo cua dai vung chon da chot. */
	private static final int ALPHA_BAND = 46;
	/** Do mo cua o to sang quanh tung not. */
	private static final int ALPHA_NOTE = 105;

	/** Do mo cua long bong mo o cho sap dat (khi keo vung chon di). */
	private static final int ALPHA_GHOST_FILL = 30;
	/** Do mo cua vien bong mo o cho sap dat. */
	private static final int ALPHA_GHOST_STROKE = 180;

	private static final float STROKE_DP = 1.8f;
	private static final float CORNER_DP = 3f;

	/**
	 * Noi rong dai vung chon ra bao nhieu de tinh "ngon tay dat TRONG vung chon".
	 * Dai to sang mong hon mot dau ngon tay, nen lay dung dai do lam vung cham se
	 * thanh "phai cham that chinh xac moi keo duoc", va nguoi dung chi thay la
	 * thi thoang keo duoc thi thoang khong.
	 */
	private static final float GRAB_PAD_DP = 12f;

	private TGSongViewController controller;

	private boolean dragging;
	private float anchorX;
	private float anchorY;
	private float currentX;
	private float currentY;

	/** Vung chon DA CHOT (sau khi nha tay). Dang keo thi ve theo khung tam. */
	private TGScoreSelection selection;
	/** Vung chon tam trong luc keo, de to sang not ngay khi dang keo. */
	private TGScoreSelection preview;

	// --------------------------------------------------- T36a: keo de di chuyen
	/** Dang keo chinh VUNG CHON di (khac han voi dang quet mot vung chon moi). */
	private boolean moving;
	/** Cho ngon tay dat xuong luc bat dau keo vung chon. */
	private float grabX;
	private float grabY;
	/** Diem neo cua vung chon tren man hinh luc bat dau keo. */
	private float grabAnchorX;
	private float grabAnchorY;
	/** Do dich da CHUM vao phach / day. Day la thu se duoc thuc hien khi nha tay. */
	private long deltaTick;
	private int deltaString;
	/** Vung chon se roi vao dau - dung de ve bong mo, va de nhay sang sau khi xong. */
	private TGScoreSelection destination;
	/** Lenh vung chon chay gan nhat co lam duoc gi khong (T36b). */
	private boolean lastActionDone;

	// ------------------------------------------- T37: nhan ban co chon cho dat
	/**
	 * Dang o buoc DAT CHO cua nhan ban: ban sao chua duoc ghi vao bai, nguoi
	 * dung dang dich no bang mui ten.
	 *
	 * <p>Chua ghi gi het cho toi khi bam Xong - nen nut Huy khong phai hoan tac
	 * cai gi, va lich su hoan tac khong co buoc rac nao.
	 */
	private boolean placing;
	/** Do dich cua ban sao so voi vung chon, tinh bang tick. */
	private long placeDelta;
	/** true = chen o nhip trong roi dat vao; false = ghi de len cai dang co. */
	private boolean placeInsert;
	/**
	 * true = buoc dat cho nay thuoc nut <b>Di chuyen</b>; false = <b>Nhan ban</b>
	 * (T39).
	 *
	 * <p>Mot co thay vi hai duong rieng: ca hai viec dung y nguyen mot buoc dat
	 * cho (dich theo phach, bong mo net dut, ban nhac cuon theo, chua ghi gi vao
	 * bai cho toi khi bam Xong). Chi {@link #commitPlacement} la khac nhau - no
	 * chay lenh nao.
	 */
	private boolean placeMove;

	private Paint dragFillPaint;
	private Paint dragStrokePaint;
	private Paint bandPaint;
	private Paint notePaint;
	private Paint ghostFillPaint;
	private Paint ghostStrokePaint;
	private float cornerPx;
	private float grabPadPx;

	public TGMarqueeController(TGSongViewController controller) {
		this.controller = controller;
		this.selection = new TGScoreSelection();
		this.preview = new TGScoreSelection();
		this.destination = new TGScoreSelection();
	}

	/**
	 * Ngon tay vua dat xuong. Quyet dinh cu keo nay la gi: di chuyen vung chon,
	 * quet mot vung chon moi, hay de cho duong cu (cuon / keo not).
	 *
	 * <p><b>Thu tu cac phep thu la co y va khong duoc doi:</b> hoi "co dat TRONG
	 * vung chon khong" TRUOC ca phep thu trung not. Trong vung chon thi phan lon
	 * cho co not - neu hoi not truoc thi cu keo tu giua vung chon se roi vao
	 * nhanh "keo not", va di chuyen vung chon chi chay duoc o nhung khe trong
	 * giua cac not. Nhin tu ngoai y het "thi thoang keo duoc thi thoang khong".
	 *
	 * @return true neu da arm (quet chon HOAC di chuyen); false thi de cu chi di
	 *         duong cu (cuon ban nhac)
	 */
	public boolean begin(float x, float y) {
		this.dragging = false;
		this.moving = false;
		if(!this.canSelect() ) {
			return false;
		}
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getSong() == null ) {
			return false;
		}
		TGHitTester tester = new TGHitTester(layout);
		if( this.beginMove(tester, x, y) ) {
			return true;
		}
		if(!tester.isInsideStaffArea(x, y) ) {
			// Keo bat dau o khoang trong NGOAI khuon nhac (duoi bai, ben phai o
			// nhip cuoi dong) -> van la cuon ban nhac nhu truoc T35. Khong co cai
			// nay thi che do Soan mat han duong cuon mot ngon.
			return false;
		}
		TGNoteImpl note = tester.findNoteAt(x, y);
		if( note != null ) {
			// Keo bat dau tren mot not (ngoai vung chon) -> danh cho viec di
			// chuyen rieng not do, chua lam.
			return false;
		}
		this.anchorX = x;
		this.anchorY = y;
		this.currentX = x;
		this.currentY = y;
		this.preview.clear();
		this.dragging = true;
		return true;
	}

	/**
	 * Ngon tay co dat TRONG vung chon da chot khong - neu co thi bat dau keo
	 * chinh vung chon di (T36a).
	 *
	 * <p>Vung cham lay chinh cac dai DANG TO SANG tren man hinh (noi them
	 * {@value #GRAB_PAD_DP}dp), khong do lai bang mot phep khac: cho nao nhin
	 * thay sang thi cho do keo duoc, khong co vung cham vo hinh.
	 */
	private boolean beginMove(TGHitTester tester, float x, float y) {
		if(!this.selection.isActive() ) {
			return false;
		}
		if(!this.isInsideSelection(tester, x, y) ) {
			return false;
		}
		float[] anchor = tester.findSelectionAnchor(this.selection);
		if( anchor == null ) {
			// Phach dau cua vung chon dang khong duoc dan trang (cuon ra ngoai):
			// khong co diem neo thi khong do duoc do dich, de cu chi di duong cu.
			return false;
		}
		this.grabX = x;
		this.grabY = y;
		this.grabAnchorX = anchor[0];
		this.grabAnchorY = anchor[1];
		this.deltaTick = 0;
		this.deltaString = 0;
		this.destination.clear();
		this.moving = true;
		return true;
	}

	private boolean isInsideSelection(TGHitTester tester, float x, float y) {
		this.loadPaints();
		for(UIRectangle band : tester.collectSelectionBands(this.selection)) {
			if( x >= (band.getX() - this.grabPadPx) && x <= (band.getX() + band.getWidth() + this.grabPadPx)
					&& y >= (band.getY() - this.grabPadPx) && y <= (band.getY() + band.getHeight() + this.grabPadPx) ) {
				return true;
			}
		}
		return false;
	}

	/** Ngon tay dang keo. Khung tu chuan hoa nen chieu keo khong co y nghia. */
	public void update(float x, float y) {
		if( this.moving ) {
			this.updateMove(x, y);
			return;
		}
		if(!this.dragging ) {
			return;
		}
		if(!this.canSelect() ) {
			this.cancel();
			return;
		}
		this.currentX = x;
		this.currentY = y;
		TGLayout layout = this.controller.getLayout();
		if( layout != null && layout.getSong() != null ) {
			new TGHitTester(layout).buildSelection(this.preview, this.anchorX, this.anchorY, x, y);
		}
	}

	/**
	 * Do dich cua ngon tay -> do dich da CHUM vao phach va vao day (T36a).
	 *
	 * <h3>Khong tinh nguoc tu pixel ra tick</h3>
	 * Lay diem neo cong them do dich cua ngon tay roi nem vao
	 * {@code findHitPoint}, tuc la dung lai dung phep khop phach ma ca app dang
	 * dung. Tu tinh "moi pixel bang bao nhieu tick" la sai ngay: khoang cach VE
	 * khong ty le voi thoi gian NHAC (vach nhip, le dau o nhip, not dai hep hon
	 * ty le).
	 *
	 * <h3>Kep do dich day thay vi bo qua</h3>
	 * Keo xuong qua day cuoi thi vung chon DUNG LAI o day cuoi, khong phai
	 * "khong di chuyen gi". Bo qua se lam vung chon dung im trong khi ngon tay
	 * van di, nguoi dung tuong app treo - cung ly do {@code TGNoteDragController}
	 * lat huong lech thay vi ep sat.
	 */
	private void updateMove(float x, float y) {
		if(!this.canSelect() || !this.selection.isActive() ) {
			this.cancel();
			return;
		}
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getSong() == null ) {
			this.cancel();
			return;
		}
		this.currentX = x;
		this.currentY = y;

		TGHitTester tester = new TGHitTester(layout);
		float probeX = (this.grabAnchorX + (x - this.grabX));
		float probeY = (this.grabAnchorY + (y - this.grabY));
		TGHitPoint hit = tester.findHitPoint(probeX, probeY, this.controller.getCaret().getVoice());
		if( hit == null || !hit.isValid() ) {
			return;
		}
		this.deltaTick = (hit.getStart() - this.selection.getStartTick());
		this.deltaString = this.clampStringDelta(hit);
		this.destination.copyFrom(this.selection.translated(this.deltaTick, this.deltaString));
		this.controller.redraw();
	}

	/**
	 * Keo doc doi bao nhieu day - sau khi kep cho ca vung chon con nam trong can
	 * dan.
	 *
	 * <p>Tra ve 0 o khuong nhac 5 dong: o do truc doc la CAO DO chu khong phai
	 * day, va vung chon o khuong nhac von lay TOAN BO so day (xem chu thich dau
	 * {@code TGScoreSelection}), nen "doi day" khong co nghia gi de doi.
	 */
	private int clampStringDelta(TGHitPoint hit) {
		if( this.selection.getRegion() != TGHitPoint.REGION_TABLATURE
				|| hit.getRegion() != TGHitPoint.REGION_TABLATURE ) {
			return 0;
		}
		TGTrack track = this.findTrack();
		if( track == null ) {
			return 0;
		}
		int delta = (hit.getStringNumber() - this.selection.getMinString());
		int lowest = (1 - this.selection.getMinString());
		int highest = (track.stringCount() - this.selection.getMaxString());
		return Math.max(lowest, Math.min(delta, highest));
	}

	private TGTrack findTrack() {
		if( this.controller == null || this.controller.getSong() == null || !this.selection.isActive() ) {
			return null;
		}
		return this.controller.getSongManager().getTrack(this.controller.getSong(), this.selection.getTrackNumber());
	}

	/** Nha tay: chot vung chon vua quet, hoac thuc hien cu di chuyen. */
	public void end() {
		if( this.moving ) {
			this.endMove();
			return;
		}
		if(!this.dragging ) {
			return;
		}
		this.dragging = false;
		this.selection.copyFrom(this.preview);
		this.preview.clear();
	}

	/**
	 * Nha tay sau khi keo vung chon: thuc hien MOT lan, qua lenh co bo hoan tac.
	 *
	 * <p>Lam o day chu khong lam dan trong luc keo: moi buoc keo mot lan sua se
	 * do day lich su hoan tac bang hang chuc buoc trung gian, va nguoi dung muon
	 * bo thi phai bam hoan tac hang chuc lan.
	 *
	 * <p>Vung chon NHAY SANG cho moi sau khi xong - neu khong, vung to sang se
	 * nam o cho khong con not nao, va mot cu keo nua se khong tim thay gi.
	 * Dat trong {@code setOnFinish} vi {@code process()} chay khong dong bo
	 * (BAY 2): viet thang dong duoi la doi vung chon truoc khi nhac doi.
	 */
	private void endMove() {
		this.moving = false;
		if(!this.destination.isActive() || (this.deltaTick == 0 && this.deltaString == 0) ) {
			this.destination.clear();
			this.controller.redraw();
			return;
		}
		final TGScoreSelection moved = new TGScoreSelection();
		moved.copyFrom(this.destination);
		this.destination.clear();

		TGActionProcessor processor = new TGActionProcessor(this.controller.getContext(), TGMoveSelectionAction.NAME);
		processor.setAttribute(TGSelectionActionUtil.ATTRIBUTE_SELECTION, this.copyOfSelection());
		processor.setAttribute(TGMoveSelectionAction.ATTRIBUTE_DELTA_TICK, Long.valueOf(this.deltaTick));
		processor.setAttribute(TGMoveSelectionAction.ATTRIBUTE_DELTA_STRING, Integer.valueOf(this.deltaString));
		processor.setOnFinish(new Runnable() {
			public void run() {
				selection.copyFrom(moved);
				controller.redraw();
			}
		});
		processor.process();
	}

	/**
	 * Xoa moi not trong vung chon (T36a, nut Xoa cua thanh cong cu ngu canh).
	 *
	 * <p>Vung chon duoc GIU LAI sau khi xoa: vung do van la mot khoang thoi gian
	 * co that tren khuon nhac, va giu lai thi hoan tac xong la thay ngay no quay
	 * ve. Bo chon luon se lam nguoi dung phai quet lai de thu lai.
	 */
	public void deleteSelection(Runnable listener) {
		this.runSelectionAction(TGDeleteSelectionAction.NAME, null, null, listener);
	}

	/**
	 * Nhan ban vung chon, dat ban sao ngay sau, roi vung chon NHAY SANG ban sao
	 * (T36b).
	 *
	 * <p>Nhay sang la phan chinh cua y tuong: lap mot cau nhac thuong di theo
	 * chuoi "nhan ban, nhan ban, nhan ban". Neu vung chon o lai cho cu thi cu
	 * bam thu hai se nhan ban chinh cai cu mot lan nua, de chong len ban sao.
	 *
	 * @param listener duoc goi tren luong NEN sau khi lenh chay xong
	 */
	public void duplicateSelection(final Runnable listener) {
		this.runSelectionAction(TGDuplicateSelectionAction.NAME, null, null, listener);
	}

	/** Chuyen quang ca vung chon mot nua cung (T36b). */
	public void transposeSelection(boolean up, final Runnable listener) {
		this.runSelectionAction(TGTransposeSelectionAction.NAME,
				TGTransposeSelectionAction.ATTRIBUTE_UP, Boolean.valueOf(up), listener);
	}

	/** Doi truong do moi phach trong vung chon (T36b). */
	public void setSelectionDuration(int durationValue, boolean dotted, final Runnable listener) {
		if(!this.selection.isActive() || !this.canSelect() ) {
			return;
		}
		TGActionProcessor processor = this.newSelectionProcessor(TGSetSelectionDurationAction.NAME, listener);
		processor.setAttribute(TGSetSelectionDurationAction.ATTRIBUTE_DURATION_VALUE, Integer.valueOf(durationValue));
		processor.setAttribute(TGSetSelectionDurationAction.ATTRIBUTE_DOTTED, Boolean.valueOf(dotted));
		processor.process();
	}

	// ------------------------------------------- T37: nhan ban co chon cho dat

	/**
	 * Mot phach = buoc dich nho nhat cua mui ten. Dich theo phach chu khong theo
	 * pixel nen ban sao KHONG BAO GIO roi vao tick le - do la ca ly do buoc dat
	 * cho nay ton tai (keo tay thi roi vao tick le va de len not co san).
	 */
	private static final long PLACE_STEP = TGDuration.QUARTER_TIME;

	/**
	 * Bat dau buoc dat cho cho nut Nhan ban (T37) hoac nut Di chuyen (T39).
	 *
	 * <h3>Cho dat ban dau</h3>
	 * <ul>
	 * <li><b>Nhan ban</b>: ngay sau vung chon - dung cho ma T36b dat thang vao.
	 *     Nguoi dung khong doi gi thi bam Xong la ra ket qua cu, nen viec hay lam
	 *     nhat van chi ton mot cham nua.
	 * <li><b>Di chuyen</b>: <b>mot phach ve phia truoc</b>. Khong lay 0 (dung tai
	 *     cho): bong mo se trung khit vung chon nen nhin nhu khong co gi xay ra,
	 *     ma di chuyen 0 tick thi bam Xong cung khong lam gi. Het duong phia truoc
	 *     (vung chon o cuoi bai) thi lui lai mot phach.
	 * </ul>
	 *
	 * @param move true = di chuyen; false = nhan ban
	 * @return false neu khong co gi de lam
	 */
	public boolean beginPlacement(boolean move) {
		if(!this.selection.isActive() || !this.canSelect() ) {
			return false;
		}
		TGTrack track = this.findSelectionTrack();
		if( track == null ) {
			return false;
		}
		List<TGNote> notes = this.selection.collectNotes(track);
		if( notes.isEmpty() ) {
			return false;
		}
		long shift;
		if( move ) {
			shift = PLACE_STEP;
			if(!this.isPlacementInsideSong(shift) ) {
				shift = -PLACE_STEP;
				if(!this.isPlacementInsideSong(shift) ) {
					return false;
				}
			}
		} else {
			// Nhan ban: KHONG hoi `isPlacementInsideSong` - giu dung hanh vi T37.
			// Vung chon o cuoi bai thi cho dat mac dinh nam ngoai bai that, va
			// duong di cua nguoi dung o do la bat "Chen o nhip" chu khong phai bi
			// nut tu choi ngay tu dau.
			shift = TGSelectionActionUtil.defaultDuplicateShift(this.selection, notes);
			if( shift <= 0 ) {
				return false;
			}
		}
		this.placing = true;
		this.placeMove = move;
		this.placeInsert = false;
		this.placeDelta = shift;
		this.refreshPlacementGhost();
		return true;
	}

	public boolean isPlacing() {
		return this.placing;
	}

	public boolean isPlaceMove() {
		return this.placeMove;
	}

	public boolean isPlaceInsert() {
		return this.placeInsert;
	}

	public void setPlaceInsert(boolean placeInsert) {
		if( this.placing && this.placeInsert != placeInsert ) {
			this.placeInsert = placeInsert;
			this.controller.redraw();
		}
	}

	/**
	 * Dich ban sao mot phach toi (+1) hoac lui (-1).
	 *
	 * @return true neu that su dich duoc - de ben goi biet co nen rung mot nhip
	 *         khong. Dung sat gioi han ma van rung moi buoc la noi doi voi ngon tay.
	 */
	public boolean nudgePlacement(int steps) {
		if(!this.placing ) {
			return false;
		}
		long wanted = (this.placeDelta + (steps * PLACE_STEP));
		// Khong cho de len chinh no, va khong cho ra ngoai bai hat: ra ngoai thi
		// khong ve duoc bong mo, ma khong thay bong mo thi dat cho thanh mu.
		if( wanted == 0 ) {
			wanted += (steps * PLACE_STEP);
		}
		if(!this.isPlacementInsideSong(wanted) ) {
			return false;
		}
		this.placeDelta = wanted;
		this.refreshPlacementGhost();
		return true;
	}

	/**
	 * Chot: chay lenh nhan ban (hoac di chuyen, T39) voi cho dat va kieu dat
	 * dang chon.
	 *
	 * <p>Lenh di chuyen chi nhan do dich theo THOI GIAN o duong nay
	 * ({@code deltaString = 0}): mui ten chi co tien va lui. Doi day van la viec
	 * cua cu keo tay (T36a) - mot cap mui ten len/xuong nua la hai o nut nua, va
	 * doi day chi co nghia o khuon tab chu khong co nghia o khuong nhac 5 dong.
	 */
	public void commitPlacement(final Runnable listener) {
		if(!this.placing ) {
			return;
		}
		long delta = this.placeDelta;
		boolean insert = this.placeInsert;
		boolean move = this.placeMove;
		this.endPlacement();
		if(!this.selection.isActive() || !this.canSelect() ) {
			return;
		}
		if( move ) {
			TGActionProcessor processor = this.newSelectionProcessor(TGMoveSelectionAction.NAME, listener);
			processor.setAttribute(TGMoveSelectionAction.ATTRIBUTE_DELTA_TICK, Long.valueOf(delta));
			processor.setAttribute(TGMoveSelectionAction.ATTRIBUTE_DELTA_STRING, Integer.valueOf(0));
			processor.setAttribute(TGMoveSelectionAction.ATTRIBUTE_INSERT_MEASURES, Boolean.valueOf(insert));
			processor.process();
			return;
		}
		TGActionProcessor processor = this.newSelectionProcessor(TGDuplicateSelectionAction.NAME, listener);
		processor.setAttribute(TGDuplicateSelectionAction.ATTRIBUTE_DELTA_TICK, Long.valueOf(delta));
		processor.setAttribute(TGDuplicateSelectionAction.ATTRIBUTE_INSERT_MEASURES, Boolean.valueOf(insert));
		processor.process();
	}

	/** Bo buoc dat cho. Khong co gi phai hoan tac: chua ghi gi vao bai hat. */
	public void cancelPlacement() {
		if(!this.placing ) {
			return;
		}
		this.endPlacement();
		this.controller.redraw();
	}

	private void endPlacement() {
		this.placing = false;
		this.placeDelta = 0;
		this.placeInsert = false;
		this.placeMove = false;
		this.destination.clear();
	}

	private void refreshPlacementGhost() {
		this.destination.copyFrom(this.selection.translated(this.placeDelta, 0));
		this.followGhost();
		this.controller.redraw();
	}

	/**
	 * Cuon ban nhac cho bong mo luon nam trong tam nhin.
	 *
	 * <p>Khong co cai nay thi giu mui ten vai giay la bong mo chay ra ngoai man
	 * hinh, con nguoi dung thi ngoi nhin mot ban nhac dung yen va khong biet ban
	 * sao dang o dau - dung cai ma buoc dat cho sinh ra de tranh.
	 */
	private void followGhost() {
		if(!this.controller.isScrollActionAvailable() ) {
			return;
		}
		View view = this.controller.getSongView();
		TGLayout layout = this.controller.getLayout();
		if( view == null || layout == null || layout.getSong() == null || view.getWidth() <= 0 ) {
			return;
		}
		UIRectangle bounds = new TGHitTester(layout).getSelectionBounds(this.destination);
		if( bounds == null ) {
			return;
		}
		// Chua mot khoang le ra hai ben: dan bong mo sat mep man hinh thi van la
		// "khong nhin thay no dang o dau trong bai".
		float margin = (this.grabPadPx > 0f ? (this.grabPadPx * 4f) : 48f);
		float right = (bounds.getX() + bounds.getWidth());
		float overflow = 0f;
		if( right > (view.getWidth() - margin) ) {
			overflow = (right - (view.getWidth() - margin));
		} else if( bounds.getX() < margin ) {
			overflow = (bounds.getX() - margin);
		}
		if( overflow == 0f ) {
			return;
		}
		TGScrollAxis axis = this.controller.getScroll().getX();
		if(!axis.isEnabled() ) {
			return;
		}
		axis.setValue(Math.max(axis.getMinimum(), Math.min(axis.getValue() + overflow, axis.getMaximum())));
	}

	/** Cho dat co con nam trong bai hat khong (de con ve duoc bong mo). */
	private boolean isPlacementInsideSong(long delta) {
		TGTrack track = this.findSelectionTrack();
		if( track == null ) {
			return false;
		}
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getSong() == null ) {
			return false;
		}
		long start = (this.selection.getStartTick() + delta);
		if( start < TGDuration.QUARTER_TIME ) {
			return false;
		}
		return (layout.getSongManager().getTrackManager().getMeasureAt(track, start) != null);
	}

	private TGTrack findSelectionTrack() {
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getSong() == null || layout.getSongManager() == null ) {
			return null;
		}
		return layout.getSongManager().getTrack(layout.getSong(), this.selection.getTrackNumber());
	}

	/**
	 * Cho biet lenh vung chon vua chay co LAM duoc gi khong. Doc ngay trong
	 * {@code listener}; sau do no bi ghi de boi lenh ke tiep.
	 */
	public boolean wasLastActionDone() {
		return this.lastActionDone;
	}

	private void runSelectionAction(String actionName, String attribute, Object value, Runnable listener) {
		if(!this.selection.isActive() || !this.canSelect() ) {
			return;
		}
		TGActionProcessor processor = this.newSelectionProcessor(actionName, listener);
		if( attribute != null ) {
			processor.setAttribute(attribute, value);
		}
		processor.process();
	}

	/**
	 * Mot {@link TGActionProcessor} da gan san vung chon va duong tra ket qua.
	 *
	 * <p>Ket qua phai di qua mot vat rieng ({@code TGSelectionActionUtil.Result})
	 * chu khong doc lai tu {@code TGActionContext}: {@code setOnFinish} khong
	 * duoc dua context vao. Xem chu thich o lop {@code Result}.
	 */
	private TGActionProcessor newSelectionProcessor(String actionName, final Runnable listener) {
		final TGSelectionActionUtil.Result result = new TGSelectionActionUtil.Result();
		TGActionProcessor processor = new TGActionProcessor(this.controller.getContext(), actionName);
		processor.setAttribute(TGSelectionActionUtil.ATTRIBUTE_SELECTION, this.copyOfSelection());
		processor.setAttribute(TGSelectionActionUtil.ATTRIBUTE_RESULT, result);
		processor.setOnFinish(new Runnable() {
			public void run() {
				lastActionDone = result.isDone();
				if( result.getSelection() != null ) {
					selection.copyFrom(result.getSelection());
				}
				controller.redraw();
				if( listener != null ) {
					listener.run();
				}
			}
		});
		return processor;
	}

	/**
	 * Ban SAO cua vung chon de gui cho lenh. Khong gui chinh vat dang dung: lenh
	 * chay o luong khac, con vung chon o day co the doi ngay sau do (nhay sang
	 * cho moi, hoac bi bo chon vi mot cu cham).
	 */
	private TGScoreSelection copyOfSelection() {
		TGScoreSelection copy = new TGScoreSelection();
		copy.copyFrom(this.selection);
		return copy;
	}

	/** Huy cu keo, khong chot gi. Vung chon cu (neu co) duoc giu nguyen. */
	public void cancel() {
		this.dragging = false;
		this.moving = false;
		this.preview.clear();
		this.destination.clear();
	}

	/** Cham ra ngoai, doi che do, hoac dong ban nhac -> bo chon. */
	public void clearSelection() {
		this.dragging = false;
		this.moving = false;
		this.placing = false;
		this.placeDelta = 0;
		this.placeInsert = false;
		this.placeMove = false;
		this.preview.clear();
		this.destination.clear();
		this.selection.clear();
	}

	public boolean isDragging() {
		return (this.dragging || this.moving);
	}

	public boolean hasSelection() {
		return this.selection.isActive();
	}

	/**
	 * Hinh chu nhat bao ca vung chon tren man hinh, de dat thanh cong cu ngu
	 * canh len tren no (T36a). Tra ve null khi khong co gi de bao.
	 */
	public UIRectangle getSelectionBounds() {
		if(!this.selection.isActive() || !this.canSelect() ) {
			return null;
		}
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getSong() == null ) {
			return null;
		}
		return new TGHitTester(layout).getSelectionBounds(this.selection);
	}

	/** Vung chon da chot. Day la cho cac lenh sau (xoa, chuyen quang...) doc vao. */
	public TGScoreSelection getSelection() {
		return this.selection;
	}

	/**
	 * Ve khung dang keo + vung chon da chot. Goi tu {@link TGSongView#onDraw},
	 * tren Canvas cua tang phan cung.
	 */
	public void draw(Canvas canvas) {
		if( canvas == null || this.controller == null || this.controller.isDisposed() ) {
			return;
		}
		if(!this.canSelect() ) {
			// Doi che do giua luc dang keo: khong de lai gi tren man hinh.
			return;
		}
		TGLayout layout = this.controller.getLayout();
		if( layout == null || layout.getSong() == null ) {
			return;
		}
		this.loadPaints();

		TGScoreSelection shown = (this.dragging ? this.preview : this.selection);
		if( shown.isActive() ) {
			TGHitTester tester = new TGHitTester(layout);
			this.drawRectangles(canvas, tester.collectSelectionBands(shown), this.bandPaint);
			this.drawRectangles(canvas, tester.collectNoteMarks(shown), this.notePaint);
		}
		if( this.dragging ) {
			float x1 = Math.min(this.anchorX, this.currentX);
			float y1 = Math.min(this.anchorY, this.currentY);
			float x2 = Math.max(this.anchorX, this.currentX);
			float y2 = Math.max(this.anchorY, this.currentY);
			canvas.drawRect(x1, y1, x2, y2, this.dragFillPaint);
			canvas.drawRect(x1, y1, x2, y2, this.dragStrokePaint);
		}
		// Bong mo o cho SAP DAT (T36a). Ve bang chinh phep gom dai cua vung chon,
		// ap len vung chon da doi cho - nen bong mo nam dung noi not se roi vao,
		// khong phai mot hinh truot theo ngon tay. "Thay o dau = dat vao do".
		if( (this.moving || this.placing) && this.destination.isActive() ) {
			TGHitTester tester = new TGHitTester(layout);
			List<UIRectangle> bands = tester.collectSelectionBands(this.destination);
			this.drawRectangles(canvas, bands, this.ghostFillPaint);
			this.drawRectangles(canvas, bands, this.ghostStrokePaint);
		}
	}

	private void drawRectangles(Canvas canvas, List<UIRectangle> rectangles, Paint paint) {
		for(UIRectangle rectangle : rectangles) {
			canvas.drawRoundRect(rectangle.getX(), rectangle.getY(),
					rectangle.getX() + rectangle.getWidth(), rectangle.getY() + rectangle.getHeight(),
					this.cornerPx, this.cornerPx, paint);
		}
	}

	/** Cong duy nhat: chi che do Soan moi duoc quet chon. */
	private boolean canSelect() {
		if( this.controller == null || this.controller.isDisposed() || this.controller.getContext() == null ) {
			return false;
		}
		return TGModeManager.getInstance(this.controller.getContext()).canEdit();
	}

	private void loadPaints() {
		if( this.dragFillPaint != null ) {
			return;
		}
		float density = 1f;
		View view = this.controller.getSongView();
		if( view != null && view.getResources() != null ) {
			DisplayMetrics metrics = view.getResources().getDisplayMetrics();
			if( metrics != null ) {
				density = metrics.density;
			}
		}
		this.cornerPx = (CORNER_DP * density);
		this.grabPadPx = (GRAB_PAD_DP * density);

		this.dragFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.dragFillPaint.setStyle(Paint.Style.FILL);
		this.dragFillPaint.setColor(Color.argb(ALPHA_DRAG_FILL, ACCENT_R, ACCENT_G, ACCENT_B));

		this.dragStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.dragStrokePaint.setStyle(Paint.Style.STROKE);
		this.dragStrokePaint.setStrokeWidth(STROKE_DP * density);
		this.dragStrokePaint.setColor(Color.argb(ALPHA_DRAG_STROKE, ACCENT_R, ACCENT_G, ACCENT_B));

		this.bandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.bandPaint.setStyle(Paint.Style.FILL);
		this.bandPaint.setColor(Color.argb(ALPHA_BAND, ACCENT_R, ACCENT_G, ACCENT_B));

		this.notePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.notePaint.setStyle(Paint.Style.FILL);
		this.notePaint.setColor(Color.argb(ALPHA_NOTE, ACCENT_R, ACCENT_G, ACCENT_B));

		this.ghostFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.ghostFillPaint.setStyle(Paint.Style.FILL);
		this.ghostFillPaint.setColor(Color.argb(ALPHA_GHOST_FILL, ACCENT_R, ACCENT_G, ACCENT_B));

		this.ghostStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		this.ghostStrokePaint.setStyle(Paint.Style.STROKE);
		this.ghostStrokePaint.setStrokeWidth(STROKE_DP * density);
		this.ghostStrokePaint.setColor(Color.argb(ALPHA_GHOST_STROKE, ACCENT_R, ACCENT_G, ACCENT_B));
		// Vien net dut: bong mo la cho SE dat, khong phai cai dang co. Net lien se
		// nhin y nhu mot vung chon thu hai da ton tai.
		this.ghostStrokePaint.setPathEffect(new DashPathEffect(
				new float[]{(6f * density), (4f * density)}, 0f));
	}
}
