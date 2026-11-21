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
	 * <h3>Mot ngon = quet chon, hai ngon = cuon (T35)</h3>
	 * Truoc T35, keo mot ngon o bat ky dau tren khuon nhac deu cuon ban nhac. O
	 * che do Soan, keo mot ngon tu vung trong nay thanh quet chon - nen neu
	 * khong lam gi them thi che do Soan MAT duong cuon. Giu cuon bang cach chi
	 * arm quet chon khi dung MOT ngon: {@code GestureDetector} cua Android tinh
	 * tam cu chi theo trung binh MOI ngon dang cham, nen keo hai ngon van goi
	 * {@link #onScroll} nhu cu. Khong phai viet bo pan moi.
	 */
	public boolean processTouchEvent(MotionEvent event) {
		TGMarqueeController marquee = this.songView.getController().getMarqueeController();

		switch(event.getActionMasked()) {
		case MotionEvent.ACTION_DOWN:
			this.marqueeArmed = marquee.begin(event.getX(), event.getY());
			break;
		case MotionEvent.ACTION_POINTER_DOWN:
			// Ngon thu hai dat xuong -> nguoi dung muon cuon/phong, khong muon quet.
			if( this.marqueeArmed ) {
				this.marqueeArmed = false;
				marquee.cancel();
			}
			break;
		case MotionEvent.ACTION_UP:
			if( this.marqueeArmed ) {
				this.marqueeArmed = false;
				marquee.end();
			}
			break;
		case MotionEvent.ACTION_CANCEL:
			if( this.marqueeArmed ) {
				this.marqueeArmed = false;
				marquee.cancel();
			}
			break;
		default:
			break;
		}

		this.songViewScaleGestureDetector.processTouchEvent(event);
		if(!this.songViewScaleGestureDetector.isInProgress() ) {
			this.gestureDetector.onTouchEvent(event);
		}
		return true;
	}

//	@Override
//	public void onLongPress(MotionEvent e) {
//		this.moveToAxisPosition(e.getX(), e.getY(), false);
//	}
	@Override
	public void onLongPress(MotionEvent e) {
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
