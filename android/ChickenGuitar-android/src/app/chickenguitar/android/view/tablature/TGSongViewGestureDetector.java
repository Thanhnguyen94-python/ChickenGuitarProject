package app.chickenguitar.android.view.tablature;

import app.chickenguitar.android.action.impl.caret.TGMoveToAxisPositionAction;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.mode.TGGesture;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.ui.resource.UIRectangle;
import app.chickenguitar.util.TGContext;

import android.content.Context;
import androidx.core.view.GestureDetectorCompat;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;

public class TGSongViewGestureDetector extends GestureDetector.SimpleOnGestureListener {

	private GestureDetectorCompat gestureDetector;
	private TGSongViewScaleGestureDetector songViewScaleGestureDetector;
	private TGSongView songView;

	/**
	 * Cu keo hien tai dang la quet chon (T35), nen {@link #onScroll} khong duoc
	 * cuon ban nhac. Chi arm khi CHI CO MOT ngon dat xuong - xem
	 * {@link #processTouchEvent}.
	 */
	private boolean marqueeArmed;

	/**
	 * Cu cham hien tai da tung co TU HAI NGON tro len, nen duong cuon la bo pan
	 * rieng duoi day chu khong phai {@link #onScroll}. Co nay giu nguyen cho tan
	 * cu cham, ke ca sau khi nguoi dung nhac bot mot ngon.
	 */
	private boolean multiTouchPan;

	/**
	 * Cu cham hien tai da thanh cu chi T86 (nhan giu -&gt; keo ngang doi so
	 * ngan -&gt; nhac ngon la dat not). Tu luc nay den khi nha tay, moi su kien
	 * MOVE thuoc ve cu chi do: khong quet chon, khong cuon.
	 */
	private boolean fretDragArmed;

	/**
	 * Cu chi T86 vua ket thuc trong chinh cu cham nay.
	 *
	 * <p>Vi sao can mot co thu hai: {@code processTouchEvent} xu ly
	 * {@code ACTION_UP} TRUOC khi dua su kien cho {@code GestureDetector}, nen
	 * den luc {@link #onSingleTapUp} co the duoc goi thi {@link #fretDragArmed}
	 * da bi tat. {@code GestureDetector} ban than no khong ban
	 * {@code onSingleTapUp} sau mot {@code onLongPress}, nhung mot cu cham ma
	 * thanh hai lan dat not (hoac bi xoa vung chon sau khi dat not) la kieu loi
	 * im lang du an da dinh nhieu lan - tra gia mot bien boolean de khoi phai
	 * dua vao chi tiet ben trong lop cua Android.
	 */
	private boolean fretDragJustEnded;

	/** Tam (trung binh toa do) cac ngon o buoc truoc, de tinh do dich. */
	private float panFocusX;
	private float panFocusY;

	public TGSongViewGestureDetector(Context context, TGSongView songView) {
		this.gestureDetector = new GestureDetectorCompat(context, this);
		this.songViewScaleGestureDetector = new TGSongViewScaleGestureDetector(context, songView);
		this.songView = songView;
	}

	/**
	 * Phan luong mot cu cham tren khuon nhac.
	 *
	 * <h3>Vi sao phai lay DOWN/UP o day chu khong o onDown / onFling</h3>
	 * {@code GestureDetector} khong co su kien "nha tay" cho mot cu keo cham
	 * (khong du nhanh de thanh fling), nen khong co cho nao de CHOT vung chon.
	 * Va so ngon tay thi chi doc duoc tu chinh {@code MotionEvent}.
	 *
	 * <h3>Mot ngon = quet chon, hai ngon = cuon (T35/T37)</h3>
	 * Truoc T35, keo mot ngon o bat ky dau tren khuon nhac deu cuon ban nhac. O
	 * che do Soan, keo mot ngon tu vung trong nay thanh quet chon - nen duong
	 * cuon con lai o Soan la HAI NGON.
	 *
	 * <h3>Vi sao T37 phai viet bo pan hai ngon RIENG</h3>
	 * Ban T35 dua vao {@code GestureDetector}: no tinh tam cu chi theo trung
	 * binh moi ngon dang cham, nen keo hai ngon van sinh {@link #onScroll}. Co
	 * che do dung, nhung no bi mot cai cong chan truoc: {@code onScroll} chi
	 * duoc goi khi {@code ScaleGestureDetector.isInProgress()} con false.
	 * {@code ScaleGestureDetector} bat dau ngay khi khoang cach hai ngon lech
	 * khoi khoang cach ban dau qua {@code spanSlop} (= 2 x touchSlop, khoang
	 * 16dp) va tu do no o trong trang thai "dang phong" suot phan con lai cua
	 * cu cham. Tay nguoi khong giu noi khoang cach hai ngon trong 16dp qua mot
	 * cu keo dai, nen cuon hai ngon se chet giua duong.
	 *
	 * Nen o day: tu tinh tam hai ngon va tu cuon, SONG SONG voi bo phong to -
	 * khong con cong {@code isInProgress} nua. Hai viec chay cung luc, dung nhu
	 * ban do: vua xoe ngon vua day ban nhac di.
	 */
	public boolean processTouchEvent(MotionEvent event) {
		TGMarqueeController marquee = this.songView.getController().getMarqueeController();

		switch(event.getActionMasked()) {
		case MotionEvent.ACTION_DOWN:
			this.multiTouchPan = false;
			this.fretDragArmed = false;
			this.fretDragJustEnded = false;
			this.marqueeArmed = marquee.begin(event.getX(), event.getY());
			break;
		case MotionEvent.ACTION_POINTER_DOWN:
			// Ngon thu hai dat xuong -> nguoi dung muon cuon/phong, khong muon
			// quet, cung khong muon dat not.
			this.cancelFretDrag();
			if( this.marqueeArmed ) {
				this.marqueeArmed = false;
				marquee.cancel();
			}
			this.multiTouchPan = true;
			this.resetPanFocus(event, -1);
			break;
		case MotionEvent.ACTION_MOVE:
			if( this.fretDragArmed ) {
				// T86: keo ngang doi so ngan. Rung mot cai MOI LAN nhay ngan -
				// khong co no thi khong biet minh vua di qua bao nhieu ngan.
				if( this.songView.getController().getNoteDragController()
						.updateFretDrag(event.getX(), event.getY()) ) {
					this.songView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
				}
				break;
			}
			if( this.multiTouchPan ) {
				this.panByFocus(event);
			}
			break;
		case MotionEvent.ACTION_POINTER_UP:
			// Bo ngon dang nhac len ra khoi phep tinh tam. Khong bo thi tam nhay
			// mot cu sang ngon con lai va ban nhac giat mot doan.
			this.resetPanFocus(event, event.getActionIndex());
			break;
		case MotionEvent.ACTION_UP:
			this.multiTouchPan = false;
			if( this.fretDragArmed ) {
				// T86: NHAC NGON LA DAT NOT. Di qua TGDropNoteAction nhu moi
				// duong dat not khac, nen hoan tac va cap nhat giao dien co san.
				this.fretDragArmed = false;
				this.fretDragJustEnded = true;
				this.songView.getController().getNoteDragController().endDrag();
			} else if( this.marqueeArmed ) {
				this.marqueeArmed = false;
				marquee.end();
			}
			break;
		case MotionEvent.ACTION_CANCEL:
			this.multiTouchPan = false;
			this.cancelFretDrag();
			if( this.marqueeArmed ) {
				this.marqueeArmed = false;
				marquee.cancel();
			}
			break;
		default:
			break;
		}

		this.songViewScaleGestureDetector.processTouchEvent(event);
		// KHONG con hoi isInProgress nua (xem javadoc tren): cuon hai ngon da do
		// panByFocus lo, con onScroll tu chan minh bang co multiTouchPan.
		this.gestureDetector.onTouchEvent(event);
		return true;
	}

	/**
	 * Bo cu chi T86 dang do (doi che do, ngon thu hai dat xuong, he thong thu
	 * hoi cu cham). Khong chen gi - khac han {@code endDrag}.
	 */
	private void cancelFretDrag() {
		if(!this.fretDragArmed ) {
			return;
		}
		this.fretDragArmed = false;
		this.songView.getController().getNoteDragController().cancelDrag();
	}

	/**
	 * Ngon tay co dat TRONG vung chon da chot khong.
	 *
	 * <p>Cho do da co chu: keo tu trong vung chon la keo CHINH VUNG CHON di
	 * (T36a). Cu chi T86 khong gianh cho do. Hoi bang {@code getSelectionBounds}
	 * - dung cai hinh chu nhat ma lop quet chon tu bao quanh vung chon, khong
	 * do lai bang mot phep thu hai.
	 */
	private boolean isInsideSelection(float x, float y) {
		UIRectangle bounds = this.songView.getController().getMarqueeController().getSelectionBounds();
		if( bounds == null ) {
			return false;
		}
		return (x >= bounds.getX() && x <= (bounds.getX() + bounds.getWidth())
				&& y >= bounds.getY() && y <= (bounds.getY() + bounds.getHeight()));
	}

	/**
	 * Ghi lai tam cac ngon lam diem goc cho buoc dich ke tiep.
	 *
	 * @param skipIndex chi so ngon KHONG duoc tinh vao tam (ngon dang nhac len
	 *                  trong {@code ACTION_POINTER_UP}), hoac -1 de tinh het.
	 */
	private void resetPanFocus(MotionEvent event, int skipIndex) {
		this.panFocusX = this.focus(event, skipIndex, true);
		this.panFocusY = this.focus(event, skipIndex, false);
	}

	/**
	 * Hoi BANG CU CHI (T89) - che do hien tai co cho cu chi nay song khong.
	 *
	 * <p>Khong tim duoc {@code TGContext} thi tra ve true: trong app that khong
	 * xay ra, va "khong hoi duoc" khong phai ly do de tu nhien giet mot cu chi
	 * von van chay truoc T89. Rieng {@link #onSingleTapUp} giu cai chan chat hon
	 * cua no (khong co context thi khong dich con tro) - do la hanh vi co tu
	 * truoc, khong doi o day.
	 *
	 * <p>Day chi la truc CHE DO. Dieu kien luc chay (trinh soan dang khoa, dang
	 * phat nhac) van hoi rieng ngay sau, qua
	 * {@code TGSongViewController.isScrollActionAvailable}.
	 */
	private boolean allows(TGGesture gesture) {
		TGContext tgContext = TGApplicationUtil.findContext(this.songView);
		if( tgContext == null ) {
			return true;
		}
		return TGModeManager.getInstance(tgContext).allows(gesture);
	}

	/** Cuon ban nhac theo do dich cua tam cac ngon ke tu buoc truoc. */
	private void panByFocus(MotionEvent event) {
		float focusX = this.focus(event, -1, true);
		float focusY = this.focus(event, -1, false);
		// Cung dau voi distanceX/distanceY cua onScroll: truoc - sau.
		float distanceX = (this.panFocusX - focusX);
		float distanceY = (this.panFocusY - focusY);
		this.panFocusX = focusX;
		this.panFocusY = focusY;

		if(!this.allows(TGGesture.SCROLL_TWO_FINGER) ) {
			return;
		}
		if( this.songView.getController().isScrollActionAvailable() ) {
			this.updateAxis(this.songView.getController().getScroll().getX(), distanceX);
			this.updateAxis(this.songView.getController().getScroll().getY(), distanceY);
		}
	}

	private float focus(MotionEvent event, int skipIndex, boolean horizontal) {
		float sum = 0f;
		int count = 0;
		for( int i = 0 ; i < event.getPointerCount() ; i ++ ) {
			if( i == skipIndex ) {
				continue;
			}
			sum += (horizontal ? event.getX(i) : event.getY(i));
			count ++;
		}
		return (count > 0 ? (sum / count) : 0f);
	}

	/**
	 * NHAN GIU -&gt; KEO NGANG CHON NGAN -&gt; NHAC NGON LA DAT NOT (T86).
	 *
	 * <p>Day la tinh nang chu du an mong nhat. T85 go LUOI CONG CU
	 * ({@code TGContextGridDialogController}) ra khoi cho nhan-giu nay de danh
	 * cho no.
	 *
	 * <h3>Cu chi chu du an chot</h3>
	 * Dat ngon dung DAY muon, giu yen, keo NGANG de chay so ngan, nhac ngon la
	 * not ra. <b>Keo doc khong an gi</b> - tay run cung khong nhay sang day
	 * khac. Ly do ho chon: day chon bang cho dat ngon nen nhin la thay, va chi
	 * mot huong di chuyen co tac dung nen kho bam nham.
	 *
	 * <h3>Vi sao quet chon (T35) khong phai nhuong cho</h3>
	 * Android chi ban {@code onLongPress} khi ngon tay DUNG YEN qua nguong thoi
	 * gian; nhuc nhich truoc do la khong ban. Nen hai cu chi tu phan biet duoc:
	 * <b>keo ngay</b> = quet chon (nguyen nhu cu), <b>giu yen roi moi keo</b> =
	 * dat not. Viec duy nhat phai lam o day la HUY cu quet dang arm:
	 * {@code processTouchEvent} da dat {@code marqueeArmed = marquee.begin(...)}
	 * tu {@code ACTION_DOWN}. Goi {@code cancel()} chu KHONG
	 * {@code clearSelection()}: vung chon nguoi dung quet tu truoc do khong lien
	 * quan gi, xoa no di la lam mat viec cua nguoi khac.
	 *
	 * <h3>Hai cong chan van song, dung bo</h3>
	 * <ul>
	 * <li>{@code multiTouchPan} (T37): Android van ban {@code onLongPress} khi
	 *     ngon thu hai vua dat xuong ma ngon dau chua kip di chuyen. Khong chan
	 *     thi dang xoe hai ngon de phong to lai dat ra mot not. Cai chan nay
	 *     sinh ra tu mot loi THAT thay tren may - xem javadoc T37 o
	 *     {@link #processTouchEvent}.
	 * <li>Che do: {@code TGNoteDragController.startFretDrag} tu hoi bang cu chi
	 *     ({@code TGGesture.LONG_PRESS_FRET_DRAG}) va tra false o Xem/Phat. Hoi
	 *     bang chu khong goi {@code requireEditable()}: nhan giu o che do Xem la
	 *     mot cu cham binh thuong, nhay chip che do len la bao loi oan cho nguoi
	 *     dung - cung ly do {@code TGTapNoteController.tap} dang dung.
	 * </ul>
	 *
	 * <h3>Cong tac DAU LANG tren hang truong do KHONG duoc hoi o day</h3>
	 * Cu chi nay tu dau den cuoi chi lam mot viec: chon SO NGAN. Dau lang khong
	 * co ngan nao, nen mot cu chi danh ca thoi gian de chay so ngan ma ket thuc
	 * bang mot dau lang la vo nghia. Day KHONG phai cho sot va cung khong phai
	 * loi im lang: suot cu keo, nguoi dung nhin thay mot not mo kem dung con so
	 * ngan se ra, va nhac ngon thi duoc dung cai do. Cong tac dau lang van an
	 * nguyen cho duong cham-mot-phat (T69), noi no co nghia.
	 *
	 * <p>Da do tren may chu du an: khoa {@code radial_rest} dang BAT. Neu o day
	 * hoi cong tac do roi tu choi thi cu chi mong nhat cua du an se "bam khong
	 * len" ngay tren may cua ho ma khong co mot dau hieu nao.
	 *
	 * <p>Lop nay KHONG tu quyet dinh gi ve nhac: do day, o nhip, ngan goi y,
	 * chen not that - tat ca o {@link TGNoteDragController}. O day chi co viec
	 * phan luong cu chi.
	 */
	@Override
	public void onLongPress(MotionEvent e) {
		if( this.multiTouchPan ) {
			return;
		}
		TGSongViewController controller = this.songView.getController();
		if( this.isInsideSelection(e.getX(), e.getY()) ) {
			return;
		}
		TGTapNoteController tap = controller.getTapNoteController();
		if(!controller.getNoteDragController().startFretDrag(e.getX(), e.getY(),
				tap.readDurationValue(), tap.readDotted()) ) {
			return;
		}
		if( this.marqueeArmed ) {
			this.marqueeArmed = false;
			controller.getMarqueeController().cancel();
		}
		this.fretDragArmed = true;
		// Rung MOT cai luc cu chi bat dau: nguoi dung phai biet app vua chuyen
		// sang che do dat not, khong con la quet chon nua.
		this.songView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
	}

	@Override
	public boolean onSingleTapUp(MotionEvent e) {
		if( this.fretDragJustEnded ) {
			// Cu cham nay da la mot cu chi T86 roi - xem javadoc
			// {@link #fretDragJustEnded}.
			this.fretDragJustEnded = false;
			return true;
		}
		// Cham mot phat = BO CHON (T35). Mot cu cham khong bao gio sinh ra
		// onScroll, nen loi goi nay khong the xoa mat vung chon vua quet.
		this.songView.getController().getMarqueeController().clearSelection();

		// Dua con tro soan toi cho vua cham. Khong phai sua ban nhac, nhung van
		// phai hoi BANG CU CHI (T89): luc dang phat thi ban nhac tu cuon va cu
		// cham se danh nhau voi vong cuon do.
		TGContext tgContext = TGApplicationUtil.findContext(this.songView);
		if( tgContext == null || !TGModeManager.getInstance(tgContext).allows(TGGesture.TAP_MOVE_CARET) ) {
			return true;
		}

		// T69 - CHAM MOT PHAT = RA NOT. O che do Soan, mot cu cham vao cho trong
		// trong khuon nhac chen luon mot not tai do; moi truong hop khac
		// (che do Xem, cham trung not da co, cham ra ngoai khuon nhac) thi
		// tapNoteController tra false va duong cu chay nguyen nhu truoc.
		// Quyet dinh nam GON trong TGTapNoteController, khong rai ra day.
		// T124: dang go loi thi cu cham CHI dich con tro. Chen not o day la chen
		// mot not khong ai yeu cau giua luc nguoi dung dang danh van loi bai hat.
		if(!this.songView.isLyricTypingActive()
				&& this.songView.getController().getTapNoteController().tap(e.getX(), e.getY()) ) {
			// TGDropNoteAction tu dua con tro ve dung not vua dat - goi
			// moveToAxisPosition nua la dich con tro hai lan.
			return true;
		}
		// T87a: phoi canh dan anh dem qua mot phep bop hinh thang, con
		// TGSongViewAxisSelector ben duoi do theo toa do CHUA bop - khong doi
		// thi cang ra mep phai con tro cang dung sai o nhip. Doi dung mot lan,
		// ngay truoc khi hoi; phep tinh nam o TGDepthRenderer, khong o day.
		// Phoi canh tat (luon tat o che do Soan) -> ham nay khong doi gi.
		float[] point = new float[] { e.getX(), e.getY() };
		this.songView.mapTouchToScore(point);
		this.moveToAxisPosition(point[0], point[1], false);

		return true;
	}

	@Override
	public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
		// T86 dang chay: cu keo nay thuoc cu chi dat not. Cuon o day se lam hai
		// viec sai cung luc - not mo truot khoi cho da chot, va anh dem ca ban
		// nhac phai ve lai moi khung (20-25ms thay vi 2ms, vi cuon doi diem goc
		// cua anh dem - xem TGSongViewLayoutPainter.updatePoint).
		if( this.fretDragArmed ) {
			return true;
		}
		// Dang quet chon thi KHONG cuon: hai viec cung an mot cu keo, phai chon
		// mot. Quyet dinh nam o processTouchEvent + marquee.begin, khong o day.
		if( this.marqueeArmed ) {
			this.songView.getController().getMarqueeController().update(e2.getX(), e2.getY());
			return true;
		}
		// Tu hai ngon tro len thi panByFocus da cuon roi - cuon them o day la
		// cuon hai lan moi buoc.
		if( this.multiTouchPan ) {
			return true;
		}
		if(!this.allows(TGGesture.SCROLL_ONE_FINGER) ) {
			return true;
		}
		if( this.songView.getController().isScrollActionAvailable() ) {
			this.updateAxis(this.songView.getController().getScroll().getX(), distanceX);
			this.updateAxis(this.songView.getController().getScroll().getY(), distanceY);
		}
		return true;
	}

	public void updateAxis(TGScrollAxis axis, float distance) {
		if( axis.isEnabled() ) {
			axis.setValue(Math.max(Math.min(axis.getValue() + distance, axis.getMaximum()), axis.getMinimum()));
		}
	}

	private void moveToAxisPosition(Float x, Float y, Boolean requestSmartMenu) {
		TGActionProcessor tgActionProcessor = new TGActionProcessor(TGApplicationUtil.findContext(this.songView), TGMoveToAxisPositionAction.NAME);
		tgActionProcessor.setAttribute(TGMoveToAxisPositionAction.ATTRIBUTE_X, x);
		tgActionProcessor.setAttribute(TGMoveToAxisPositionAction.ATTRIBUTE_Y, y);
		tgActionProcessor.setAttribute(TGMoveToAxisPositionAction.ATTRIBUTE_REQUEST_SMART_MENU, requestSmartMenu);
		tgActionProcessor.processOnNewThread();
	}
}
