package app.chickenguitar.android.view.tablature;

import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.context.TGContextGridDialogController;
import app.chickenguitar.android.action.impl.caret.TGMoveToAxisPositionAction;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.util.TGContext;

import android.content.Context;
import androidx.core.view.GestureDetectorCompat;
import android.view.GestureDetector;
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
			this.marqueeArmed = marquee.begin(event.getX(), event.getY());
			break;
		case MotionEvent.ACTION_POINTER_DOWN:
			// Ngon thu hai dat xuong -> nguoi dung muon cuon/phong, khong muon quet.
			if( this.marqueeArmed ) {
				this.marqueeArmed = false;
				marquee.cancel();
			}
			this.multiTouchPan = true;
			this.resetPanFocus(event, -1);
			break;
		case MotionEvent.ACTION_MOVE:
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
			if( this.marqueeArmed ) {
				this.marqueeArmed = false;
				marquee.end();
			}
			break;
		case MotionEvent.ACTION_CANCEL:
			this.multiTouchPan = false;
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
	 * Ghi lai tam cac ngon lam diem goc cho buoc dich ke tiep.
	 *
	 * @param skipIndex chi so ngon KHONG duoc tinh vao tam (ngon dang nhac len
	 *                  trong {@code ACTION_POINTER_UP}), hoac -1 de tinh het.
	 */
	private void resetPanFocus(MotionEvent event, int skipIndex) {
		this.panFocusX = this.focus(event, skipIndex, true);
		this.panFocusY = this.focus(event, skipIndex, false);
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

//	@Override
//	public void onLongPress(MotionEvent e) {
//		this.moveToAxisPosition(e.getX(), e.getY(), false);
//	}
	@Override
	public void onLongPress(MotionEvent e) {
		// Hai ngon tro len = dang cuon/phong, khong phai nhan giu. GestureDetector
		// hen gio nhan-giu ngay o ACTION_DOWN va KHONG tu huy khi ngon thu hai dat
		// xuong, nen khong chan o day thi moi cu cuon hai ngon cham tay deu bat ra
		// luoi cong cu. Da thay that tren may (T37).
		if( this.multiTouchPan ) {
			return;
		}
		// Luoi cong cu soan nhac chi song o che do Soan (T24). Che do tu lo viec
		// noi cho nguoi dung biet - chip che do nhap nhay len.
		if(!TGModeManager.requireEditable(TGApplicationUtil.findContext(this.songView)) ) {
			return;
		}
		TGActivity activity = (TGActivity) this.songView.getContext();
		new TGContextGridDialogController().showDialog(activity, null);
	}

	@Override
	public boolean onSingleTapUp(MotionEvent e) {
		// Cham mot phat = BO CHON (T35). Mot cu cham khong bao gio sinh ra
		// onScroll, nen loi goi nay khong the xoa mat vung chon vua quet.
		this.songView.getController().getMarqueeController().clearSelection();

		// Dua con tro soan toi cho vua cham. Khong phai sua ban nhac, nhung van
		// phai hoi che do: luc dang phat thi ban nhac tu cuon (cham se danh nhau
		// voi no), va luc bat phoi canh thi toa do cham khong khop not that.
		TGContext tgContext = TGApplicationUtil.findContext(this.songView);
		if( tgContext == null || !TGModeManager.getInstance(tgContext).canPointAtScore() ) {
			return true;
		}

		// T69 - CHAM MOT PHAT = RA NOT. O che do Soan, mot cu cham vao cho trong
		// trong khuon nhac chen luon mot not tai do; moi truong hop khac
		// (che do Xem, cham trung not da co, cham ra ngoai khuon nhac) thi
		// tapNoteController tra false va duong cu chay nguyen nhu truoc.
		// Quyet dinh nam GON trong TGTapNoteController, khong rai ra day.
		if( this.songView.getController().getTapNoteController().tap(e.getX(), e.getY()) ) {
			// TGDropNoteAction tu dua con tro ve dung not vua dat - goi
			// moveToAxisPosition nua la dich con tro hai lan.
			return true;
		}
		this.moveToAxisPosition(e.getX(), e.getY(), false);

		return true;
	}

	@Override
	public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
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
