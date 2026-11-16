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

	public TGSongViewGestureDetector(Context context, TGSongView songView) {
		this.gestureDetector = new GestureDetectorCompat(context, this);
		this.songViewScaleGestureDetector = new TGSongViewScaleGestureDetector(context, songView);
		this.songView = songView;
	}

	public boolean processTouchEvent(MotionEvent event) {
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
