package app.chickenguitar.android.view.tablature;

import app.chickenguitar.android.action.impl.layout.TGSetLayoutScaleAction;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.graphics.TGPainterImpl;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.android.transport.TGTransport;
import app.chickenguitar.android.transport.TGTransportCache;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.ui.resource.UIColorModel;
import app.chickenguitar.ui.resource.UIPainter;
import app.chickenguitar.ui.resource.UIRectangle;
import app.chickenguitar.graphics.control.TGBeatImpl;
import app.chickenguitar.graphics.control.TGMeasureImpl;
import app.chickenguitar.graphics.control.TGHitPoint;
import app.chickenguitar.graphics.control.TGHitTester;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGException;
import app.chickenguitar.util.error.TGErrorManager;

import app.chickenguitar.android.R;
import app.chickenguitar.android.mode.TGAppMode;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.android.view.play.TGPlayDeckView;

import android.content.Context;
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsPrefs;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class TGSongView extends View {

	/**
	 * Hang so thoi gian cua chuyen dong truot doc (mili giay). Sau khoang 3 lan
	 * con so nay thi coi nhu da toi noi, tuc la doi dong mat khoang nua giay.
	 *
	 * De 80ms thi doan dau truot qua nhanh: do tren may tinh bang thay khung hinh
	 * dau da di 277px chi trong mot nhip ve - mat van thay giat. De 160ms thi buoc
	 * dau chi con khoang mot nua, nhin ra la truot chu khong phai nhay.
	 */
	private static final float EASE_TAU_MS = 160f;

	/** Bo cuc ngang: khuong nhac chiem bao nhieu phan chieu cao khung nhin. */
	private static final float HORIZONTAL_FILL = 0.75f;
	/** Bo cuc doc: moi be ngang bao nhieu dp thi them duoc mot o nhip tren mot dong. */
	private static final float DP_PER_MEASURE = 300f;
	/** So lan tinh lai muc phong, vi be rong o nhip khong ty le tuyet doi voi muc phong. */
	private static final int AUTO_FIT_PASSES = 2;
	/**
	 * T38: so diem tham theo chieu doc khi di tim o nhip o mep khung nhin. Mot
	 * diem la khong du: o bo cuc doc, mep tren co the roi vao khoang trang giua
	 * hai dong va khong trung o nhip nao.
	 */
	private static final int VIEWPORT_ANCHOR_PROBES = 5;

	private TGContext context;
	private TGSongViewController controller;
	private TGSongViewGestureDetector gestureDetector;

	private Bitmap bufferedBitmap;
	/** T16 muc B - phoi canh luc dan anh len man hinh. */
	private TGDepthRenderer depthRenderer;
	private boolean painting;
	/** Moc dong ho cua khung hinh truoc, dung cho {@link #easeTowards}. */
	private long lastEaseTime;
	/** Con bao nhieu lan can tu chinh muc phong cho vua man hinh. */
	private int autoFitPasses;
	/** Nguoi dung da tu chum tay chinh muc phong -> khong duoc tu dong de len nua. */
	private boolean userScaled;

	/**
	 * T38 - NEO KHUNG NHIN. Truoc khi ban lenh doi muc phong, ghi lai o nhip
	 * dang nam o mep khung nhin; nap lai bo cuc xong thi keo dung o nhip do ve
	 * lai mep. Xem {@link #captureViewportAnchor()}.
	 *
	 * <p>Luu SO BE + SO O NHIP, khong luu toa do va khong giu con tro toi
	 * {@code TGMeasureImpl}: nap lai bo cuc tinh lai toan bo toa do.
	 *
	 * <p>T41 viec 2 - luu THEM TY LE phan o nhip da bi cuon qua. Chi so o nhip
	 * mot minh chi dua duoc DAU o nhip ve mep, nen mat dung phan nguoi dung da
	 * cuon VAO TRONG o nhip do: sai so toi da bang mot be rong o nhip, phong
	 * nho thi khong ai thay, phong to thi lo ra. Luu TY LE chu khong luu pixel,
	 * vi ty le khong phu thuoc muc phong nen song duoc qua lan nap lai bo cuc.
	 */
	private boolean viewportAnchorValid;
	private int viewportAnchorTrack;
	private int viewportAnchorMeasure;
	private float viewportAnchorRatioX;
	private float viewportAnchorRatioY;

	/** Lam toi phan ban nhac ngoai vung dang phat (che do Phat, T24b). */
	private Paint focusPaint;
	private Paint markerPaint;
	private LinearGradient focusGradientStart;
	private LinearGradient focusGradientEnd;
	private Matrix focusMatrix;
	private boolean focusHorizontal;
	private float focusFadeLength;
	private TGPlayDeckView playDeck;
	/**
	 * T55: khung nhin SAU KHI tru phan day bi ban dieu khien che. Mot o dung
	 * lai, khong sinh moi moi khung hinh - ham dung no chay trong vong ve.
	 */
	private final UIRectangle unobstructed = new UIRectangle();
	/** T36a: thanh cong cu ngu canh cua vung chon. Tim mot lan roi nho lai. */
	private TGSelectionToolbarView selectionToolbar;
	private TGLyricBarView lyricBar;
	/** Vung sang cua che do Phat, tinh san luc ve ban nhac. */
	private boolean playFocusValid;
	private float playFocusFrom;
	private float playFocusTo;
	private boolean playFocusHorizontal;
	/** T31: den roi la TUY CHON, mac dinh TAT. Doc mot lan roi nho lai. */
	private boolean spotlightEnabled;
	private boolean spotlightLoaded;

	public TGSongView(Context context) {
		super(context);
	}

	public TGSongView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public TGSongView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@Override
	protected void onFinishInflate() {
		super.onFinishInflate();

		this.context = TGApplicationUtil.findContext(this);
		this.controller = TGSongViewController.getInstance(this.context);
		this.controller.setSongView(this);
		this.controller.getLayout().loadStyles(this.getDefaultScale());
		this.controller.updateTablature();
		this.gestureDetector = new TGSongViewGestureDetector(getContext(), this);

		// loadStyles(getDefaultScale()) chi biet mat do diem anh cua man hinh, no
		// khong biet man hinh RONG bao nhieu. Tren may tinh bang chu se be ti va
		// thua cho hai ben. Day la luc xin tu can lai cho vua mat nhin.
		this.requestAutoFitScale(true);
	}

	public float getDefaultScale() {
		return this.getResources().getDisplayMetrics().density;
	}

	public float getMinimumScale() {
		return (this.getDefaultScale() / 2f);
	}

	public float getMaximumScale() {
		return (this.getDefaultScale() * 2f);
	}

	public void redraw() {
		this.setPainting(true);
		// Ưu tiên invalidate trực tiếp nếu đang ở UI thread
		if (Looper.myLooper() == Looper.getMainLooper()) {
			this.invalidate();
		} else {
			this.postInvalidate();
		}
	}

	public void paintBuffer(Canvas canvas) {
		try {
			UIRectangle area = createClientArea(canvas);

			UIPainter painter = createBufferedPainter(area);

			this.paintArea(painter, area);

			if (this.controller.getScalePreview() != TGSongViewController.EMPTY_SCALE) {
				float currentSale = (1 / (this.controller.getLayout().getScale()) * this.controller.getScalePreview());
				((TGPainterImpl) painter).getCanvas().scale(currentSale, currentSale);
			}

			this.paintTablature(painter, area);

			painter.dispose();
		} catch (Throwable throwable) {
			TGErrorManager.getInstance(this.context).handleError(throwable);
		}
	}

	public void paintArea(UIPainter painter, UIRectangle area) {
		// T45a: xem chu thich cung ten o TGSongViewLayoutPainter - trang giay
		// phai theo che do sang/toi, khong duoc ghi cung mau trang.
		UIColorModel paper = this.controller.getStyles().getBackgroundColor();
		painter.setBackground(this.controller.getResourceFactory().createColor(paper.getRed(), paper.getGreen(), paper.getBlue()));
		painter.initPath(UIPainter.PATH_FILL);
		painter.addRectangle(area.getX(), area.getY(), area.getWidth(), area.getHeight());
		painter.closePath();
	}

	public void paintTablature(UIPainter painter, UIRectangle area) {
		if (this.controller.getSong() != null) {
			this.controller.getLayoutPainter().paint(painter, area, -this.getPaintableScrollX(), -this.getPaintableScrollY());
			this.controller.getCaret().paintCaret(this.controller.getLayout(), painter);
			// Not mo cua thao tac keo tha (T11) ve SAU cung, tren cung mot lan dan
			// anh dem. Khong goi refreshLayoutPainter() o day: anh dem ca ban nhac
			// khong doi trong luc keo, lam lai no moi khung se mat 20-25ms va giat.
			this.controller.getNoteDragController().paint(this.controller.getLayout(), painter);

			// T55: TRU phan day bi ban dieu khien che. Lam o day la lam mot the
			// hai viec: maximum cuon Y tang them dung bang phan bi che (neu
			// khong thi he thong CUOI bai khong bao gio keo len khoi ban duoc),
			// va moi phep "co nam trong khung nhin khong" ben duoi hoi dung cai
			// khung NHIN THAY DUOC.
			UIRectangle visible = this.unobstructedArea(area);

			this.controller.updateScroll(visible);

			// Phai lam o day chu khong phai luc mo file: chi den luc ve moi biet
			// khung nhin that su rong/cao bao nhieu va o nhip dang rong bao nhieu.
			if (this.autoFitPasses > 0) {
				this.applyAutoFitScale(area);
			}

			// T38: bo cuc vua nap lai (doi muc phong) -> keo o nhip da neo ve lai
			// mep khung nhin. Hoi TRUOC nhanh con tro ben duoi, vi chinh lan nap
			// lai do cung danh dau con tro "co thay doi" (TGCaret.moveTo ->
			// setChanges) va neu de nhanh kia chay thi man hinh bi nem ve con tro.
			boolean viewportRestored = false;
			if (this.controller.consumeViewportRestore()) {
				viewportRestored = this.restoreViewportAnchor(area);
			}

			this.playFocusValid = false;
			if (MidiPlayer.getInstance(this.context).isRunning()) {
				this.paintTablaturePlayMode(painter, area, visible);
			}
			// Si no estoy reproduciendo y hay cambios
			// muevo el scroll al compas seleccionado
			else if (this.controller.getCaret().hasChanges()) {
				// Mover el scroll puede necesitar redibujar
				// por eso es importante desmarcar los cambios antes de hacer el
				// moveScrollTo
				this.controller.getCaret().setChanges(false);

				// Chi NUOT khi vua giu khung nhin xong. Nguoi dung dich con tro
				// that (bam mui ten, cham vao not) thi khong co co nao duoc dat,
				// nen man hinh van chay theo con tro nhu cu.
				if (!viewportRestored) {
					this.moveScrollTo(this.controller.getCaret().getMeasure(), visible);
				}
			}

			// Che do Phat nhung chua bam phat: vung sang om o nhip con tro dang
			// dung. Nho vay vua vao Phat la thay man hinh doi ngay, khong phai
			// bam phat moi thay.
			if (!this.playFocusValid && this.isPlayMode()) {
				this.updatePlayFocus(area, this.controller.getCaret().getMeasure(), null);
			}
		}
	}

	/**
	 * @param area   ca khung nhin - dung de VE (den roi phu kin man hinh).
	 * @param visible phan con NHIN THAY, da tru ban dieu khien - dung de CUON.
	 */
	public void paintTablaturePlayMode(UIPainter painter, UIRectangle area, UIRectangle visible) {
		TGTransportCache transportCache = TGTransport.getInstance(this.context).getCache();
		TGMeasureImpl measure = transportCache.getPlayMeasure();
		TGBeatImpl beat = transportCache.getPlayBeat();
		if (measure != null && measure.hasTrack(this.controller.getCaret().getTrack().getNumber())) {
			// T87b: DA MO KHOA thi vong tu cuon nay NHUONG DUONG. Khong nhuong
			// thi nguoi dung vuot di dau cung bi nem ve not dang phat trong
			// vong 16ms - cu vuot nhin nhu khong an gi, con chuc nang mo khoa
			// thanh vo dung. Chi tat phan CUON; vung sang va den roi ben duoi
			// van ve nhu cu, nguoi dung phai thay nhac dang chay den dau.
			if (!this.isPlayUnlocked()) {
				if ((this.controller.getLayout().getStyle() & TGLayout.CONTINUOUS_SCROLL) != 0) {
					this.moveScrollToCenter(measure, beat, visible);
				} else {
					this.moveScrollTo(measure, visible);
				}
			}

			// Vung sang tinh TAI DAY, tu chinh o nhip/not ma lop ve vua dung.
			// Khong hoi lai transportCache.getPlayBeat() o buoc ve den roi: ham
			// do SUA trang thai chung va luong transport cung goi no - goi them
			// mot lan moi khung hinh tu luong giao dien la mo rong cua so dua
			// nhau cua mot loi dua san co (xem bao cao T24b).
			this.updatePlayFocus(area, measure, beat);

			if(!measure.isOutOfBounds() ) {
				this.controller.getLayout().paintPlayMode(painter, measure, beat);
			}
		}
	}

	/**
	 * Cuon de GHIM vi tri dang phat o GIUA man hinh, thay vi doi no cham mep
	 * man hinh roi moi nhay mot trang (xem {@link #moveScrollTo}).
	 *
	 * Ap dung cho ca hai kieu bo cuc, va moi kieu lam mot viec khac nhau:
	 *
	 *   - Bo cuc NGANG (mot hang dai): ghim theo truc X. Ban nhac troi sang
	 *     trai lien tuc, not dang phat luon o giua - kieu may nhac chu.
	 *   - Bo cuc DOC (dang trang): mot dong da vua be ngang man hinh nen ghim
	 *     theo truc Y. Ca trang troi len deu, dong dang phat nam giua man hinh.
	 *
	 * Nguoi dung chon kieu bang nut doi bo cuc san co tren thanh cong cu.
	 */
	public boolean moveScrollToCenter(TGMeasureImpl measure, TGBeatImpl beat, UIRectangle area) {
		boolean success = false;
		if (measure == null || measure.getTs() == null || area == null) {
			return false;
		}
		TGScrollAxis axisX = this.controller.getScroll().getX();
		TGScrollAxis axisY = this.controller.getScroll().getY();

		// Truc X: chi ghim khi ban nhac rong hon man hinh, tuc la dang bo cuc ngang.
		// O bo cuc doc thi mot dong vua khit be ngang, keo ngang se chi lam rung hinh.
		if (axisX.isEnabled() && axisX.getMaximum() > 0) {
			float beatX = this.getSmoothBeatX(measure, beat);
			float target = (this.getPaintableScrollX() + beatX) - (area.getWidth() / 2f);
			if (this.applyScroll(axisX, target)) {
				success = true;
			}
		}

		// Truc Y: ghim giua O NHIP dang phat, khong phai mep tren, de thay duoc
		// ca phan ban nhac phia truoc lan phia sau.
		//
		// O bo cuc doc, moi dong chua nhieu o nhip nen MUC DICH cua truc Y dung
		// yen suot ca dong roi nhay mot phat khi sang dong moi. Noi suy theo thoi
		// gian nhu truc X se lam dong dang phat troi khoi giua man hinh, nen o day
		// dung cach khac: moi khung hinh keo gia tri cuon tien them mot phan ve
		// phia muc dich. Mat thay la ca trang truot muot sang dong moi trong
		// khoang nua giay, thay vi giat mot cai.
		if (axisY.isEnabled() && axisY.getMaximum() > 0) {
			float measureMiddleY = measure.getPosY() + (measure.getTs().getSize() / 2f);
			float target = (this.getPaintableScrollY() + measureMiddleY) - (area.getHeight() / 2f);
			if (this.applyScroll(axisY, this.easeTowards(axisY.getValue(), target))) {
				success = true;
			}
		}

		if (success) {
			this.redraw();
		}
		return success;
	}

	/**
	 * Vi tri X cua not dang phat, NOI SUY THEO DONG HO giua not hien tai va not
	 * ke tiep.
	 *
	 * Truoc day cho nay lay thang {@code measure.getPosX() + beat.getPosX()}, ma
	 * hai gia tri do chi doi moi khi engine bao sang not khac. O tempo 90 mot not
	 * den keo dai hon 600ms, nghia la man hinh dung im hon 600ms roi nhay mot
	 * buoc - dung thu chu du an bao la "not nhac nhay chuyen not khong muot".
	 */
	private float getSmoothBeatX(TGMeasureImpl measure, TGBeatImpl beat) {
		float fromX = measure.getPosX() + (beat != null ? beat.getPosX() : 0f);
		if (beat == null) {
			return fromX;
		}
		long fromStart = beat.getStart();

		// Diem den: not ke tiep. Thu trong o nhip truoc, het thi lay not dau cua
		// o nhip sau - nho vay doan noi giua hai o nhip van troi deu, khong giat
		// mot cai o moi vach nhip.
		long toStart;
		float toX;
		TGBeatImpl next = this.findNextBeat(measure, beat);
		if (next != null) {
			toStart = next.getStart();
			toX = measure.getPosX() + next.getPosX();
		} else {
			toStart = measure.getStart() + measure.getLength();
			toX = measure.getPosX() + measure.getWidth(this.controller.getLayout());

			TGMeasureImpl following = this.findNextMeasure(measure);
			if (following != null) {
				TGBeatImpl first = this.findFirstBeat(following);
				if (first != null) {
					toStart = following.getStart();
					toX = following.getPosX() + first.getPosX();
				}
			}
		}
		if (toStart <= fromStart || toX <= fromX) {
			return fromX;
		}

		long now = TGTransport.getInstance(this.context).getCache().getSmoothStart();
		float ratio = ((now - fromStart) / (float) (toStart - fromStart));
		if (ratio <= 0f) {
			return fromX;
		}
		if (ratio >= 1f) {
			return toX;
		}
		return (fromX + ((toX - fromX) * ratio));
	}

	/** Not dau tien trong o nhip bat dau SAU not dang cho, hoac null neu da het. */
	private TGBeatImpl findNextBeat(TGMeasureImpl measure, TGBeatImpl beat) {
		TGBeatImpl next = null;
		for (TGBeat current : measure.getBeats()) {
			if (current.getStart() > beat.getStart()) {
				if (next == null || current.getStart() < next.getStart()) {
					next = (TGBeatImpl) current;
				}
			}
		}
		return next;
	}

	/**
	 * O nhip ngay sau, CHI khi no nam cung mot dong. Khac dong thi toa do X nhay
	 * ve dau dong nen khong noi suy theo X duoc.
	 */
	private TGMeasureImpl findNextMeasure(TGMeasureImpl measure) {
		TGTrack track = measure.getTrack();
		if (track == null || measure.getNumber() >= track.countMeasures()) {
			return null;
		}
		// So hieu o nhip dem tu 1, chi so trong danh sach dem tu 0 -> phan tu thu
		// getNumber() chinh la o nhip ke tiep.
		TGMeasureImpl following = (TGMeasureImpl) track.getMeasure(measure.getNumber());
		if (following == null || following.getTs() == null || following.getPosY() != measure.getPosY()) {
			return null;
		}
		return following;
	}

	/** Not dau tien cua o nhip. */
	private TGBeatImpl findFirstBeat(TGMeasureImpl measure) {
		TGBeatImpl first = null;
		for (TGBeat current : measure.getBeats()) {
			if (first == null || current.getStart() < first.getStart()) {
				first = (TGBeatImpl) current;
			}
		}
		return first;
	}

	/**
	 * Keo {@code value} tien ve {@code target} mot phan, tinh theo thoi gian that
	 * giua hai khung hinh - may ve nhanh hay cham thi toc do truot van nhu nhau.
	 */
	private float easeTowards(float value, float target) {
		long now = System.nanoTime();
		long previous = this.lastEaseTime;
		this.lastEaseTime = now;

		float distance = (target - value);
		if (previous == 0 || Math.abs(distance) < 1f) {
			return target;
		}
		float millis = ((now - previous) / 1000000f);
		if (millis <= 0f) {
			return value;
		}
		if (millis > 250f) {
			// Lau khong ve (vua mo bai, vua xoay man hinh) - nhay thang, dung truot
			return target;
		}
		return (value + (distance * (float) (1d - Math.exp(-millis / EASE_TAU_MS))));
	}

	/**
	 * Gan gia tri cuon, cat bot cho khoi vuot ra ngoai ban nhac.
	 * Tra ve true neu gia tri thuc su doi - de khong ve lai thua.
	 */
	private boolean applyScroll(TGScrollAxis axis, float target) {
		float clamped = Math.max(0f, Math.min(target, axis.getMaximum()));
		if (Math.abs(clamped - axis.getValue()) < 0.2f) {
			return false;
		}
		axis.setValue(clamped);
		return true;
	}

	/**
	 * Xin tu can lai muc phong cho ban nhac vua man hinh.
	 *
	 * @param forgetUserScale true khi mo ban nhac khac hoac doi kieu bo cuc - luc
	 *        do muc phong cu khong con y nghia nen quen di. Khi chi xoay man hinh
	 *        thi truyen false: muc phong nguoi dung tu chum tay chinh phai duoc giu.
	 */
	public void requestAutoFitScale(boolean forgetUserScale) {
		if (forgetUserScale) {
			this.userScaled = false;
		}
		this.autoFitPasses = AUTO_FIT_PASSES;
	}

	/** Nguoi dung vua chum tay chinh muc phong - tu day khong tu chinh de len nua. */
	public void setUserScaled(boolean userScaled) {
		this.userScaled = userScaled;
		if (userScaled) {
			this.autoFitPasses = 0;
		}
	}

	/**
	 * Chon muc phong sao cho ban nhac vua mat nhin ngay khi mo.
	 *
	 *   - Bo cuc DOC: ban nhac tu xuong dong nen be rong tong luon bang be rong
	 *     man hinh; can theo be rong o day nghia la chon muc phong sao cho mot
	 *     dong chua duoc dung so o nhip hop ly (2-4 o tuy man hinh to nho).
	 *   - Bo cuc NGANG: ban nhac la mot hang dai vo tan, khong can theo rong duoc,
	 *     nen can theo CHIEU CAO cho khuong nhac vua khung nhin.
	 */
	private void applyAutoFitScale(UIRectangle area) {
		this.autoFitPasses--;

		if (this.userScaled || area == null || this.controller.getSong() == null) {
			return;
		}
		if (area.getWidth() < 1f || area.getHeight() < 1f) {
			return;
		}
		// Ban nhac trong (vua tao moi, mot o nhip rong): can theo no se phong het
		// co ma chang de lam gi. Giu nguyen muc mac dinh.
		TGTrack caretTrack = this.controller.getCaret().getTrack();
		if (caretTrack == null || caretTrack.countMeasures() < 2) {
			return;
		}
		TGLayout layout = this.controller.getLayout();
		float scale = layout.getScale();
		if (scale <= 0f) {
			return;
		}

		float target;
		if (layout.getMode() == TGLayout.MODE_HORIZONTAL) {
			float height = layout.getHeight();
			if (height < 1f) {
				return;
			}
			target = (scale * ((area.getHeight() * HORIZONTAL_FILL) / height));
		} else {
			float measureWidth = this.getAverageMeasureWidth(layout);
			if (measureWidth < 1f) {
				return;
			}
			// Giong cach TGLayoutVertical chua le: le trai + 10 diem le phai
			float available = (area.getWidth() - layout.getFirstMeasureSpacing() - 10f);
			if (available < 1f) {
				return;
			}
			target = (scale * ((available / this.getMeasuresPerLine(area)) / measureWidth));
		}

		target = Math.max(this.getMinimumScale(), Math.min(target, this.getMaximumScale()));
		if (Math.abs(target - scale) < (scale * 0.02f)) {
			this.autoFitPasses = 0;
			return;
		}

		// T38: neo khung nhin TRUOC khi ban lenh - sau khi bo cuc nap lai thi
		// toa do cu khong con y nghia nua.
		this.captureViewportAnchor();

		// Di qua action chu khong goi thang controller.scale(): action da duoc dang
		// ky UPDATE_SONG_CTL nen se tu dung lai bo cuc va ve lai. Goi thang se doi
		// kieu chu ma khong tinh lai be rong o nhip.
		TGActionProcessor tgActionProcessor = new TGActionProcessor(this.context, TGSetLayoutScaleAction.NAME);
		tgActionProcessor.setAttribute(TGSetLayoutScaleAction.ATTRIBUTE_SCALE, Float.valueOf(target));
		tgActionProcessor.processOnNewThread();
	}

	/** Be rong trung binh cua vai o nhip dau, lam moc de uoc luong muc phong. */
	private float getAverageMeasureWidth(TGLayout layout) {
		TGTrack track = this.controller.getCaret().getTrack();
		// Ban nhac trong (vua tao moi, chi co mot o nhip rong) thi o nhip hep ti,
		// can theo no se phong to het co. Truong hop do giu nguyen muc mac dinh.
		if (track == null || track.countMeasures() < 2) {
			return 0f;
		}
		int count = Math.min(track.countMeasures(), 8);
		float total = 0f;
		for (int i = 0; i < count; i++) {
			total += ((TGMeasureImpl) track.getMeasure(i)).getWidth(layout);
		}
		return (total / count);
	}

	/** Man hinh cang rong cang chua duoc nhieu o nhip tren mot dong. */
	private int getMeasuresPerLine(UIRectangle area) {
		float density = Math.max(this.getDefaultScale(), 0.1f);
		int count = Math.round((area.getWidth() / density) / DP_PER_MEASURE);
		return Math.max(2, Math.min(count, 4));
	}

	/** Dang phat VA nguoi dung da bat "Cuon lien tuc khi phat". */
	private boolean isContinuousScrollPlaying() {
		if (this.controller == null || this.controller.isDisposed()) {
			return false;
		}
		if ((this.controller.getLayout().getStyle() & TGLayout.CONTINUOUS_SCROLL) == 0) {
			return false;
		}
		return MidiPlayer.getInstance(this.context).isRunning();
	}

	/**
	 * T38 - ghi lai o nhip dang o MEP khung nhin, de giu duoc cho dang xem khi
	 * bo cuc sap bi nap lai.
	 *
	 * <p>Goi NGAY TRUOC khi ban lenh doi muc phong, luc bo cuc cu con nguyen.
	 * Lenh chay o luong nen nen bo cuc chi doi sau do mot luc; neo giu bang so
	 * be + so o nhip nen khong so bo cuc doi giua chung.
	 *
	 * <p>Do bang {@code TGHitTester} (chinh thu marquee T35 dung), tham tu tren
	 * xuong vai muc chieu cao: o bo cuc doc, mep tren khung nhin co the roi vao
	 * khoang trang giua hai dong nen mot diem tham la khong du.
	 */
	public void captureViewportAnchor() {
		this.viewportAnchorValid = false;

		if (this.controller == null || this.controller.isDisposed() || this.controller.getSong() == null) {
			return;
		}
		float width = this.getWidth();
		float height = this.getHeight();
		if (width < 1f || height < 1f) {
			return;
		}
		TGLayout layout = this.controller.getLayout();
		if (layout == null) {
			return;
		}
		// Bo cuc doc: mep trai la le dau dong, chua thuoc o nhip nao - tham vao
		// sau le mot chut. Bo cuc ngang: mep trai la giua ban nhac, tham thang.
		float x = (layout.getMode() == TGLayout.MODE_HORIZONTAL ? 2f : (layout.getFirstMeasureSpacing() + 2f));
		TGHitTester tester = new TGHitTester(layout);
		for (int i = 0; i < VIEWPORT_ANCHOR_PROBES; i++) {
			float y = (height * ((i + 1f) / (VIEWPORT_ANCHOR_PROBES + 1f)));
			TGHitPoint hit = tester.findHitPoint(x, y, this.controller.getCaret().getVoice());
			TGMeasureImpl measure = (hit != null ? hit.getMeasure() : null);
			if (measure != null && measure.getTrack() != null) {
				this.viewportAnchorTrack = measure.getTrack().getNumber();
				this.viewportAnchorMeasure = measure.getNumber();
				// BAY 16: getPosX()/getPosY() DA LA toa do tren man hinh, nen
				// "mep khung nhin" chinh la 0 va phan o nhip da cuon qua la -posX.
				// Ty le co the AM: o dau bai o nhip 1 bat dau o posX = le dau dong,
				// luc phuc hoi ty le am do dua no ve lai dung chinh cai le ay.
				float mWidth = measure.getWidth(layout);
				float mHeight = (measure.getTs() != null ? measure.getTs().getSize() : 0f);
				this.viewportAnchorRatioX = (mWidth > 0f ? (-measure.getPosX() / mWidth) : 0f);
				this.viewportAnchorRatioY = (mHeight > 0f ? (-measure.getPosY() / mHeight) : 0f);
				this.viewportAnchorValid = true;
				return;
			}
		}
	}

	/**
	 * T38 - dat o nhip da neo ve lai mep khung nhin, sau khi bo cuc da nap lai.
	 * T41 viec 2 - keo theo ca TY LE phan da cuon vao trong o nhip do, qua
	 * {@link #scrollToAnchor}.
	 *
	 * @return true neu da xu ly cai neo - khi do vong ve KHONG duoc chay theo
	 *         con tro nua (xem {@link #paintTablature}).
	 */
	private boolean restoreViewportAnchor(UIRectangle area) {
		if (!this.viewportAnchorValid) {
			return false;
		}
		this.viewportAnchorValid = false;

		if (area == null || this.controller.getSong() == null) {
			return false;
		}
		TGTrack track = this.controller.getSongManager().getTrack(this.controller.getSong(), this.viewportAnchorTrack);
		if (track == null) {
			return false;
		}
		TGMeasure measure = this.controller.getSongManager().getTrackManager().getMeasure(track, this.viewportAnchorMeasure);
		if (!(measure instanceof TGMeasureImpl)) {
			return false;
		}
		return this.scrollToAnchor((TGMeasureImpl) measure, area);
	}

	/**
	 * T41 viec 2 - duong RIENG cho cai neo khung nhin. Khong dung
	 * {@link #moveScrollTo}: duong do la duong binh thuong (man hinh chay theo
	 * con tro nguoi dung dich that) va khong duoc doi mot chu nao.
	 *
	 * <p>Dat gia tri cuon sao cho DUNG CHO dang xem tro lai mep khung nhin: khong
	 * phai dau o nhip, ma la diem nam sau {@code ty_le x be_rong_MOI} tinh tu dau
	 * o nhip. Be rong moi doc o muc phong moi, nen cho dang xem duoc giu nguyen
	 * du phong to hay phong nho.
	 *
	 * <p>LUON tra ve {@code true}, ke ca khi gia tri cuon khong doi mot pixel nao:
	 * vong ve dua vao gia tri nay de NUOT {@code caret.hasChanges()} cua dung lan
	 * ve ay (xem T38). Tra ve {@code false} la man hinh bi nem ve con tro.
	 */
	private boolean scrollToAnchor(TGMeasureImpl measure, UIRectangle area) {
		if (measure != null && measure.getTs() != null) {
			boolean changed = false;
			TGScrollAxis axisX = this.controller.getScroll().getX();
			TGScrollAxis axisY = this.controller.getScroll().getY();
			float mWidth = measure.getWidth(this.controller.getLayout());
			float mHeight = measure.getTs().getSize();

			if (axisX.isEnabled()) {
				float target = (this.getPaintableScrollX() + measure.getPosX())
						- (area.getX() - (this.viewportAnchorRatioX * mWidth));
				changed |= this.applyScroll(axisX, target);
			}
			if (axisY.isEnabled()) {
				float target = (this.getPaintableScrollY() + measure.getPosY())
						- (area.getY() - (this.viewportAnchorRatioY * mHeight));
				changed |= this.applyScroll(axisY, target);
			}
			if (changed) {
				this.redraw();
			}
		}
		return true;
	}

	public boolean moveScrollTo(TGMeasureImpl measure, UIRectangle area) {
		boolean success = false;
		if (measure != null && measure.getTs() != null) {
			int scrollX = getPaintableScrollX();
			int scrollY = getPaintableScrollY();

			float mX = measure.getPosX();
			float mY = measure.getPosY();
			float mWidth = measure.getWidth(this.controller.getLayout());
			float mHeight = measure.getTs().getSize();
			float marginWidth = this.controller.getLayout().getFirstMeasureSpacing();
			float marginHeight = this.controller.getLayout().getFirstTrackSpacing();

			// Solo se ajusta si es necesario
			// si el largo del compas es mayor al de la pantalla. nunca se puede
			// ajustar a la medida.
			if (mX < 0 || ((mX + mWidth) > area.getWidth() && (area.getWidth() >= mWidth + marginWidth || mX > marginWidth))) {
				this.controller.getScroll().getX().setValue((scrollX + mX) - marginWidth);
				success = true;
			}

			// Solo se ajusta si es necesario
			// si el alto del compas es mayor al de la pantalla. nunca se puede
			// ajustar a la medida.
			if (mY < 0 || ((mY + mHeight) > area.getHeight() && (area.getHeight() >= mHeight + marginHeight || mY > marginHeight))) {
				this.controller.getScroll().getY().setValue((scrollY + mY) - marginHeight);
				success = true;
			}

			if (success) {
				redraw();
			}
		}
		return success;
	}

	public void onDraw(Canvas canvas) {
		try {
			if(!this.controller.isDisposed()) {
				TGEditorManager editor = TGEditorManager.getInstance(this.context);
				if (editor.tryLock()) {
					try {
						this.setPainting(true);

						this.paintBuffer(canvas);

						this.setPainting(false);
					} finally {
						editor.unlock();
					}
				} else {
					// try later
					this.postInvalidate();
				}
			}

			boolean playMode = this.isPlayMode();

			if (this.bufferedBitmap != null) {
				// T45a: to nen bang dung mau GIAY truoc khi dan anh dem.
				// Phoi canh (paintPerspective) bop anh dem thanh hinh thang, nen
				// phan canvas NGOAI hinh thang do khong duoc anh dem phu - truoc
				// day no la mau trang cua cua so nen khong ai thay (giay cung
				// trang). Tu khi giay doi theo che do toi, cho do lo ra thanh
				// mot mang trang chenh venh ben canh to nhac. Mot lenh to nen o
				// tang tang toc phan cung, khong dang ke ve hieu nang.
				UIColorModel paper = this.controller.getStyles().getBackgroundColor();
				canvas.drawColor(android.graphics.Color.rgb(paper.getRed(), paper.getGreen(), paper.getBlue()));
				// T16 muc B - phoi canh: ap phep bien doi DUNG O DAY, tren lop
				// ve cuoi cung, vi lop nay duoc tang toc phan cung. Da do tren
				// may that: lam cung phep do bang Canvas phan mem (cho ve ban
				// nhac) ton 40ms moi khung hinh; o day GPU lam, gan nhu khong
				// ton gi cua CPU.
				if (!this.paintPerspective(canvas)) {
					canvas.drawBitmap(this.bufferedBitmap, 0, 0, null);
				}
			}

			// Den roi cua che do Phat. Ve o DAY, tren lop tang toc phan cung, va
			// chi la hai hinh chu nhat - khong duoc dung toi lop ve ban nhac bang
			// Canvas phan mem (do tren may that: 40,5ms so voi 2,0ms, BAY 4).
			if (playMode && this.isSpotlightEnabled()) {
				this.paintPlayFocus(canvas);
			}

			// Quet chon hinh chu nhat (T35). Cung ly do nhu den roi: ve o DAY,
			// tren lop tang toc phan cung. Ve vao anh dem phan mem la 40,5ms moi
			// khung so voi 2,0ms - BAY 4. Lop nay tu hoi che do, khong hoi o day.
			this.controller.getMarqueeController().draw(canvas);

			// Thanh cong cu ngu canh cua vung chon (T36a) bam theo vung chon vua ve.
			// Dong bo o DAY chu khong o cho chot vung chon: vung chon trot di khi
			// cuon ban nhac, va cuon thi khong di qua cho chot nao ca - chi di qua
			// day. No tu bo qua khi khong co gi doi, nen khong sinh vong ve lai.
			this.syncSelectionToolbar();

			// T124 - thanh go loi doc con tro tu dung lan ve nay.
			this.syncLyricBar();

			// Vong ve lai LIEN TUC trong luc phat. Khong cho su kien "doi not" nua:
			// su kien do chi den moi not mot lan (hon 600ms o tempo 90) nen ban nhac
			// dung im roi giat. postInvalidateOnAnimation bam theo nhip quet man hinh
			// nen moi khung hinh tinh lai mot vi tri cuon moi. Vong nay tu tat khi
			// ngung phat hoac tat o "Cuon lien tuc khi phat".
			if (this.isContinuousScrollPlaying()) {
				this.postInvalidateOnAnimation();
			} else {
				this.lastEaseTime = 0;
			}
		} catch (Throwable throwable) {
			this.handleError(throwable);
		}
	}

	/**
	 * Dan anh dem da ve xong len man hinh theo phoi canh (T16 muc B).
	 *
	 * @return true neu da dan; false neu che do dang tat -> ben goi dan phang.
	 */
	private boolean paintPerspective(Canvas canvas) {
		TGSongViewLayoutPainter layoutPainter = this.controller.getLayoutPainter();
		float rightScale = layoutPainter.getPerspectiveRightScale();
		if (this.depthRenderer == null) {
			this.depthRenderer = new TGDepthRenderer(this.controller);
		}
		// T87a: KHONG duoc chan "phoi canh dang tat" o day nua. compose() tu bo
		// qua khi rightScale >= 0.999f, va chi minh no moi duoc quyet dinh dieu
		// do: no con phai XOA phep bop da nho (mapTouchToScore). Chan som o day
		// thi ngay sau khi nguoi dung tat phoi canh, cu cham dau tien van bi doi
		// toa do theo ma tran cua khung hinh cu.
		return this.depthRenderer.compose(canvas, this.bufferedBitmap, -this.getPaintableScrollY(), rightScale);
	}

	/**
	 * T87a: doi toa do ngon tay sang toa do ban nhac CHUA BOP phoi canh.
	 *
	 * <p>Lop cu chi goi ham nay ngay truoc khi hoi o nhip. Khi phoi canh tat
	 * (ke ca o che do Soan, noi no luon tat) ham khong doi gi.
	 *
	 * @param point mang {x, y}, duoc sua tai cho.
	 */
	public void mapTouchToScore(float[] point) {
		if (this.depthRenderer != null) {
			this.depthRenderer.mapTouchToScore(point);
		}
	}

	public boolean onTouchEvent(MotionEvent event) {
		// Che do Phat: ban nhac TU chay theo nhac, man hinh khong duoc phan ung
		// voi long ban tay quet phai. Chan o day chu khong chan trong
		// TGSongViewGestureDetector: chan som hon thi ca cuon lan phong to cung
		// chet theo - dung y do, khong con cu chi nao cua ban nhac song o Phat.
		//
		// T89: khong con tu biet "dang o Phat" nua ma HOI BANG CU CHI. Ket qua
		// y het (hang PLAY hien tat ca deu KHONG), nhung hom nao T87b mo hang do
		// ra thi cai chan som nay tu nhuong duong - khong con mot cho thu hai
		// phai nho sua.
		if (this.isTouchLocked()) {
			if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
				// Khong im lang: lam dong chu "da khoa cham" tren ban dieu khien
				// sang len. Khong dung toast - luat T24.
				this.notifyTouchLocked();
			}
			return true;
		}
		this.gestureDetector.processTouchEvent(event);
		this.redraw();

		return true;
	}

	/**
	 * Dang o che do Phat? CHI dung cho viec VE (den roi, not dang phat) - do la
	 * thuoc tinh cua che do Phat that su, khong phai cua quyen cham.
	 */
	private boolean isPlayMode() {
		if (this.context == null) {
			return false;
		}
		return (TGModeManager.getInstance(this.context).getMode() == TGAppMode.PLAY);
	}

	/**
	 * Che do hien tai co khoa SACH moi cu chi khong?
	 *
	 * <p>T89: cau hoi nay KHAC {@link #isPlayMode()} du hom nay hai ben cho cung
	 * mot ket qua. "Dang phat" la chuyen cua viec VE; "khoa cham" la chuyen cua
	 * bang cu chi. T87b se mo hang PLAY ra ma van giu nguyen cach ve - luc do
	 * hai cau nay tach doi, va day la ly do khong gop chung lam mot.
	 */
	private boolean isTouchLocked() {
		if (this.context == null) {
			return false;
		}
		return !TGModeManager.getInstance(this.context).allowsAnyGesture();
	}

	/**
	 * T87b - che do Phat dang MO KHOA? Dung cho dung mot viec: cho vong tu cuon
	 * theo not dang phat nhuong duong (xem {@link #paintTablaturePlayMode}).
	 *
	 * <p>Khong dung cho quyen cham: cau do la {@link #isTouchLocked()}, va no di
	 * qua bang cu chi.
	 */
	private boolean isPlayUnlocked() {
		if (this.context == null) {
			return false;
		}
		return TGModeManager.getInstance(this.context).isPlayUnlocked();
	}

	/**
	 * Den roi co dang duoc bat khong (T31). Doc mot lan roi nho: day la duong ve
	 * MOI KHUNG HINH, doc SharedPreferences 60 lan mot giay la phi.
	 */
	private boolean isSpotlightEnabled() {
		if(!this.spotlightLoaded ) {
			Context androidContext = this.getContext();
			this.spotlightEnabled = (androidContext != null && TGViewOptionsPrefs.getBoolean(androidContext,
					TGViewOptionsPrefs.KEY_PLAY_SPOTLIGHT, TGViewOptionsPrefs.DEFAULT_PLAY_SPOTLIGHT));
			this.spotlightLoaded = true;
		}
		return this.spotlightEnabled;
	}

	/** Nguoi dung vua gat cong tac den roi trong Tuy chon hien thi. */
	public void refreshPlaySpotlight() {
		this.spotlightLoaded = false;
		this.redraw();
	}

	/**
	 * Dat thanh cong cu ngu canh dung cho tren vung chon (T36a).
	 *
	 * <p>Tim view mot lan roi nho lai, giong cach {@link #notifyTouchLocked} lam
	 * voi ban dieu khien che do Phat: {@code findViewById} moi khung hinh la mot
	 * phep do cay view moi khung hinh.
	 */
	private void syncSelectionToolbar() {
		if (this.selectionToolbar == null) {
			View root = this.getRootView();
			if (root != null) {
				View found = root.findViewById(R.id.tgSelectionToolbar);
				if (found instanceof TGSelectionToolbarView) {
					this.selectionToolbar = (TGSelectionToolbarView) found;
				}
			}
		}
		if (this.selectionToolbar != null) {
			this.selectionToolbar.syncTo(this.controller);
		}
	}

	private void notifyTouchLocked() {
		TGPlayDeckView deck = this.findPlayDeck();
		if (deck != null) {
			deck.pulseLock();
		}
	}

	/** Tim mot lan roi nho lai: ham goi no chay trong vong ve. */
	private TGPlayDeckView findPlayDeck() {
		if (this.playDeck == null) {
			View root = this.getRootView();
			if (root != null) {
				View found = root.findViewById(R.id.tgPlayDeck);
				if (found instanceof TGPlayDeckView) {
					this.playDeck = (TGPlayDeckView) found;
				}
			}
		}
		return this.playDeck;
	}

	/**
	 * Bao nhieu pixel o DAY khung nhin dang bi ban dieu khien che do Phat che
	 * mat (T55). Khong o che do Phat thi ban an va ham tra 0.
	 *
	 * <p><b>Vi sao hoi bang {@code getTop()}.</b> Ban dieu khien va view nay la
	 * hai con cua CUNG mot {@code FrameLayout} ({@code main_body}, xem
	 * {@code view_main.xml}) va view nay {@code match_parent}, nen toa do bo cuc
	 * cua ban da cung he voi toa do trong view nay - khong phai quy doi qua man
	 * hinh. Dung lai dung cach T41 viec 1 da dung cho thanh cong cu vung chon ne
	 * chip che do; day KHONG phai mot co che thu hai.
	 *
	 * <p><b>Vi sao KHONG cong {@code translationY}.</b> Luc vao/ra che do Phat
	 * ban truot len/xuong trong 260ms. Neu lay ca do truot thi phan bi che doi
	 * moi khung hinh, keo theo gia tri cuon nhay giat suot cu truot. Lay cho
	 * DUNG YEN cua ban: phan bi che doi dung mot lan, roi ban nhac tu troi toi
	 * cho moi bang {@code easeTowards} san co.
	 *
	 * <p><b>Ban che qua nua khung nhin thi THA DE NGUYEN.</b> Don ban nhac vao
	 * mot khe hep con te hon bi che - cung ly le voi T41 viec 1 ("duoi khong du
	 * cho thi tha de nguyen o tren"). Tren may that ban cao ~450px tren khung
	 * nhin ~1270px nen khong cham han nay.
	 */
	private float getPlayDeckInset() {
		TGPlayDeckView deck = this.findPlayDeck();
		if (deck == null || deck.getVisibility() != View.VISIBLE || deck.getHeight() <= 0) {
			return 0f;
		}
		float height = this.getHeight();
		float inset = (height - deck.getTop());
		if (inset <= 0f || height <= 0f) {
			return 0f;
		}
		return Math.min(inset, (height / 2f));
	}

	/**
	 * Bao nhieu pixel o DAY khung nhin dang bi THANH GO LOI + ban phim mem che
	 * mat (T124). Khong o che do go loi thi thanh an va ham tra 0.
	 *
	 * <p>Cong thang vao cung mot con so voi ban dieu khien che do Phat, nen moi
	 * phep "not dang chon co nhin thay khong" va gia tri cuon toi da deu tu dung
	 * theo - khong co duong tinh thu hai. Day la ly do thanh go loi la mot View
	 * con cua {@code main_body} chu khong phai mot {@code PopupWindow}.
	 *
	 * <p><b>Vi sao chan o 3/4 khung nhin chu khong 1/2 nhu ban dieu khien.</b>
	 * Ban phim mem + thanh go an gan het nua man hinh doc; chan o 1/2 nhu
	 * {@link #getPlayDeckInset} thi khe con lai khong du de ke "not dang chon
	 * phai nhin thay duoc", ma do la ca muc dich cua T124. Van phai co chan:
	 * tru het 100% thi khung nhin bang 0 va phep cuon chia cho 0.
	 */
	private float getLyricBarInset() {
		TGLyricBarView bar = this.findLyricBar();
		if( bar == null ) {
			return 0f;
		}
		float obstructed = bar.getObstructedHeight();
		float height = this.getHeight();
		if( obstructed <= 0f || height <= 0f ) {
			return 0f;
		}
		return Math.min(obstructed, (height * 0.75f));
	}

	/**
	 * Dang o che do go loi (T124) khong.
	 *
	 * <p>Lop cu chi hoi ham nay de KHONG chen not khi cham vao ban nhac: o che do
	 * go loi, mot cu cham la "chon not de go chu vao", y nhu cham vao mot chu
	 * trong trang van ban. Neu khong hoi thi cham vao cho trong se chen luon mot
	 * not moi (T69) - nguoi dang viet loi khong he yeu cau mot not nao.
	 */
	public boolean isLyricTypingActive() {
		TGLyricBarView bar = this.findLyricBar();
		return (bar != null && bar.isActive());
	}

	/** Tim mot lan roi nho lai - y nhu {@link #findPlayDeck}. */
	private TGLyricBarView findLyricBar() {
		if( this.lyricBar == null ) {
			View root = this.getRootView();
			if( root != null ) {
				View found = root.findViewById(R.id.tgLyricBar);
				if( found instanceof TGLyricBarView ) {
					this.lyricBar = (TGLyricBarView) found;
				}
			}
		}
		return this.lyricBar;
	}

	/**
	 * Thanh go loi (T124) phai biet con tro vua doi cho. Dong bo o DAY vi cung
	 * mot ly do voi {@link #syncSelectionToolbar}: moi duong lam con tro dich
	 * (cu cham, phim mui ten, hoan tac, dau cach) deu di qua vong ve nay. Thanh
	 * tu bo qua khi khong o che do go loi va khi not khong doi.
	 */
	private void syncLyricBar() {
		TGLyricBarView bar = this.findLyricBar();
		if( bar != null ) {
			bar.syncTo(this.controller);
		}
	}

	/**
	 * Khung nhin con NHIN THAY DUOC: {@code area} tru phan bi ban dieu khien
	 * che (T55). Khong bi che thi tra ve chinh {@code area}, khong dung toi o
	 * dem - de duong di thuong khong khac gi truoc.
	 */
	private UIRectangle unobstructedArea(UIRectangle area) {
		float inset = (this.getPlayDeckInset() + this.getLyricBarInset());
		if (inset <= 0f || area == null) {
			return area;
		}
		this.unobstructed.getPosition().setX(area.getX());
		this.unobstructed.getPosition().setY(area.getY());
		this.unobstructed.getSize().setWidth(area.getWidth());
		this.unobstructed.getSize().setHeight(Math.max(0f, (area.getHeight() - inset)));
		return this.unobstructed;
	}

	/**
	 * Den roi cua che do Phat: giu NET phan ban nhac dang vang len, lam TOI phan
	 * con lai. Dung nguyen tac chung cua du an - thu dang duoc chu y thi ro, thu
	 * lam nen thi lui lai.
	 *
	 * <p><b>Vi sao lam toi chu khong lam nhoe.</b> Cach lam nhoe dung (nhoe mot
	 * lan bang RenderEffect roi moi khung chi dan hai anh) can mot anh dem DUNG
	 * YEN. O che do Phat anh dem ca ban nhac duoc ve lai MOI KHUNG vi ban nhac
	 * dang cuon lien tuc, nen anh nhoe cung phai lam lai moi khung - qua dat.
	 * Lam toi bang hai hinh chu nhat co dai mo dan thi cho ra dung cam giac den
	 * roi ma gan nhu khong ton gi. Va day la lam TOI dan ve phia ngoai, khong
	 * phai loang sang - cai loang trang da bi bac o T16.
	 *
	 * <p>Vung sang bam theo not dang phat (da noi suy theo dong ho nen troi deu),
	 * hoac theo con tro khi chua bam phat - nho vay vua vao Phat la thay ngay
	 * man hinh doi, khong phai doi bam phat moi thay.
	 */
	/**
	 * Tinh vung GIU NET cua che do Phat, theo toa do man hinh.
	 *
	 * <p>BAY: {@code getPosX()/getPosY()} cua o nhip DA LA toa do tren man hinh -
	 * lop ve ban nhac tru san gia tri cuon khi dat vi tri (xem {@link #moveScrollTo},
	 * no so thang {@code mX} voi be rong khung nhin). Tru them gia tri cuon mot
	 * lan nua la vung sang lech di dung bang gia tri cuon.
	 */
	private void updatePlayFocus(UIRectangle area, TGMeasureImpl measure, TGBeatImpl beat) {
		if (measure == null || measure.getTs() == null || area == null) {
			return;
		}
		boolean horizontal = (this.controller.getLayout().getMode() == TGLayout.MODE_HORIZONTAL);
		if (horizontal) {
			// Bo cuc ngang: ca man hinh la mot khuong nhac, nen vung sang la mot
			// DAI DOC bam theo cot not dang phat. Lay vi tri DA NOI SUY: luc dang
			// phat, gia tri cuon ghim chinh no vao giua man hinh nen dai sang dung
			// im hoan toan, khong rung theo tung not.
			float center;
			if (beat != null) {
				center = this.getSmoothBeatX(measure, beat);
			} else {
				center = (measure.getPosX() + (measure.getWidth(this.controller.getLayout()) / 2f));
			}
			float half = Math.max((area.getWidth() * 0.16f), (this.getDefaultScale() * 120f));
			this.playFocusFrom = (center - half);
			this.playFocusTo = (center + half);
		} else {
			// Bo cuc doc: vung sang la mot DAI NGANG om tron dong dang phat.
			float pad = (this.getDefaultScale() * 22f);
			this.playFocusFrom = (measure.getPosY() - pad);
			this.playFocusTo = (this.playFocusFrom + measure.getTs().getSize() + (pad * 2f));
		}
		this.playFocusHorizontal = horizontal;
		this.playFocusValid = true;
	}

	/**
	 * Den roi cua che do Phat: giu NET phan ban nhac dang vang len, lam TOI phan
	 * con lai. Dung nguyen tac chung cua du an - thu dang duoc chu y thi ro, thu
	 * lam nen thi lui lai.
	 *
	 * <p><b>Vi sao lam toi chu khong lam nhoe.</b> Cach lam nhoe dung (nhoe mot
	 * lan bang RenderEffect roi moi khung chi dan hai anh) can mot anh dem DUNG
	 * YEN. O che do Phat anh dem ca ban nhac duoc ve lai MOI KHUNG vi ban nhac
	 * dang cuon lien tuc, nen anh nhoe cung phai lam lai moi khung - qua dat.
	 * Lam toi bang hai hinh chu nhat co dai mo dan thi cho ra dung cam giac den
	 * roi ma gan nhu khong ton gi. Va day la lam TOI dan ve phia ngoai, khong
	 * phai loang sang - cai loang trang da bi bac o T16.
	 */
	private void paintPlayFocus(Canvas canvas) {
		if (!this.playFocusValid) {
			return;
		}
		float width = this.getWidth();
		float height = this.getHeight();
		if (width < 1f || height < 1f) {
			return;
		}
		this.prepareFocusPaints(this.playFocusHorizontal, (this.getDefaultScale() * 110f));

		float from = this.playFocusFrom;
		float to = this.playFocusTo;
		if (this.playFocusHorizontal) {
			this.focusMatrix.setTranslate((from - this.focusFadeLength), 0f);
			this.focusGradientStart.setLocalMatrix(this.focusMatrix);
			this.focusPaint.setShader(this.focusGradientStart);
			canvas.drawRect(0f, 0f, Math.max(0f, from), height, this.focusPaint);

			this.focusMatrix.setTranslate(to, 0f);
			this.focusGradientEnd.setLocalMatrix(this.focusMatrix);
			this.focusPaint.setShader(this.focusGradientEnd);
			canvas.drawRect(Math.min(width, to), 0f, width, height, this.focusPaint);
		} else {
			this.focusMatrix.setTranslate(0f, (from - this.focusFadeLength));
			this.focusGradientStart.setLocalMatrix(this.focusMatrix);
			this.focusPaint.setShader(this.focusGradientStart);
			canvas.drawRect(0f, 0f, width, Math.max(0f, from), this.focusPaint);

			this.focusMatrix.setTranslate(0f, to);
			this.focusGradientEnd.setLocalMatrix(this.focusMatrix);
			this.focusPaint.setShader(this.focusGradientEnd);
			canvas.drawRect(0f, Math.min(height, to), width, height, this.focusPaint);
		}
		this.paintFocusMarker(canvas, ((from + to) / 2f), this.playFocusHorizontal, width, height);
	}

	/**
	 * Hai vach ngan o hai mep man hinh, dung vao giua vung sang. No noi "cho nay
	 * la cho dang duoc nhin" ma khong de len chinh not dang phat - khung do cua
	 * engine van la thu danh dau not, vach nay chi la vach ngam.
	 */
	private void paintFocusMarker(Canvas canvas, float center, boolean horizontal, float width, float height) {
		float thickness = (this.getDefaultScale() * 3f);
		float length = (this.getDefaultScale() * 26f);
		// T45b: vach ngam ve TREN TO GIAY, nen no theo mau giay chu khong dung
		// chung mau voi chip che do Phat (chip nam tren vien thuoc toi o ca hai
		// che do). Doc tai luc ve de doi che do la doi theo (BAY 40).
		this.markerPaint.setColor(this.getResources().getColor(R.color.song_play_focus_marker, null));
		if (horizontal) {
			canvas.drawRect((center - (thickness / 2f)), 0f, (center + (thickness / 2f)), length, this.markerPaint);
			canvas.drawRect((center - (thickness / 2f)), (height - length), (center + (thickness / 2f)), height, this.markerPaint);
		} else {
			canvas.drawRect(0f, (center - (thickness / 2f)), length, (center + (thickness / 2f)), this.markerPaint);
			canvas.drawRect((width - length), (center - (thickness / 2f)), width, (center + (thickness / 2f)), this.markerPaint);
		}
	}

	/**
	 * Dung san hai dai mau mo dan, dung mot lan roi moi khung chi DICH di bang
	 * {@code setLocalMatrix}. Tao LinearGradient moi moi khung hinh la sinh rac
	 * 60 lan mot giay - dung loai chi phi am tham lam giat.
	 */
	private void prepareFocusPaints(boolean horizontal, float fade) {
		if (this.focusPaint == null) {
			this.focusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
			this.markerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
			this.focusMatrix = new Matrix();
		}
		if (this.focusGradientStart != null && this.focusHorizontal == horizontal && Math.abs(this.focusFadeLength - fade) < 0.5f) {
			return;
		}
		this.focusHorizontal = horizontal;
		this.focusFadeLength = fade;

		int dim = 0xA60E1316;
		int clear = 0x000E1316;
		float dx = (horizontal ? fade : 0f);
		float dy = (horizontal ? 0f : fade);
		// CLAMP: ngoai doan mo dan, mau giu nguyen - nho vay MOT hinh chu nhat
		// phu kin tu mep man hinh toi vung sang la du, khong can hinh thu hai.
		this.focusGradientStart = new LinearGradient(0f, 0f, dx, dy, dim, clear, Shader.TileMode.CLAMP);
		this.focusGradientEnd = new LinearGradient(0f, 0f, dx, dy, clear, dim, Shader.TileMode.CLAMP);
	}

//	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
//		super.onSizeChanged(w, h, oldw, oldh);
//
//		this.controller.getCaret().setChanges(true);
//		this.controller.resetScroll();
//		this.redraw();
//	}
	@Override
	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		// Dọn buffer cũ để tạo lại với kích thước mới
		this.recycleBuffer();
		// Báo cho controller biết cần cập nhật lại layout và scroll
		this.controller.getCaret().setChanges(true);
		this.controller.resetCaret();
		this.controller.resetScroll();
		// Xoay may / doi kich thuoc cua so -> can lai cho vua be ngang moi. Giu
		// nguyen muc phong neu nguoi dung da tu chum tay chinh.
		this.requestAutoFitScale(false);
		// Yêu cầu vẽ lại toàn bộ
		this.redraw();
	}

	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();

		this.recycleBuffer();
		this.controller.getLayoutPainter().dispose();
	}

	public UIPainter createPainter(Canvas canvas) {
		return new TGPainterImpl(canvas);
	}

	public UIPainter createBufferedPainter(UIRectangle area) {
		if( this.bufferedBitmap == null || this.bufferedBitmap.getWidth() != area.getWidth() || this.bufferedBitmap.getHeight() != area.getHeight() ) {
			this.recycleBuffer();
			this.bufferedBitmap = Bitmap.createBitmap(Math.round(area.getWidth()), Math.round(area.getHeight()), Bitmap.Config.ARGB_8888);
		}
		return createPainter(new Canvas(this.bufferedBitmap));
	}

	public void recycleBuffer() {
		if( this.bufferedBitmap != null && !this.bufferedBitmap.isRecycled() ) {
			this.bufferedBitmap.recycle();
			this.bufferedBitmap = null;
		}
	}

	public UIRectangle createClientArea(Canvas canvas) {
		Rect rect = canvas.getClipBounds();
		return new UIRectangle(rect.left, rect.top, rect.right, rect.bottom);
	}

	public void handleError(Throwable throwable) {
		TGErrorManager.getInstance(this.context).handleError(new TGException(throwable));
	}

	public int getPaintableScrollX() {
		if (this.controller.getScroll().getX().isEnabled()) {
			return Math.round(this.controller.getScroll().getX().getValue());
		}
		return 0;
	}

	public int getPaintableScrollY() {
		if (this.controller.getScroll().getY().isEnabled()) {
			return Math.round(this.controller.getScroll().getY().getValue());
		}
		return 0;
	}

	public TGSongViewController getController() {
		return controller;
	}

	public boolean isPainting() {
		return this.painting;
	}

	public void setPainting(boolean painting) {
		this.painting = painting;
	}
}
