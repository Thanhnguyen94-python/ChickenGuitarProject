package app.chickenguitar.android.view.tablature;

import java.util.List;

import app.chickenguitar.android.application.TGApplication;
import app.chickenguitar.android.graphics.TGResourceFactoryImpl;
import app.chickenguitar.android.transport.TGTransport;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.graphics.control.TGController;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.graphics.control.TGLayoutStyles;
import app.chickenguitar.graphics.control.TGLayoutVertical;
import app.chickenguitar.graphics.control.TGResourceBuffer;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGDuration;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.ui.resource.UIRectangle;
import app.chickenguitar.ui.resource.UIResourceFactory;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.TGSynchronizer;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGSongViewController implements TGController {

	public static final float EMPTY_SCALE = 0f;

	private boolean disposed;
	private TGContext context;
	private UIResourceFactory resourceFactory;
	private TGLayout layout;
	private TGSongViewStyles songStyles;
	private TGSongViewBufferController bufferController;
	private TGSongViewLayoutPainter layoutPainter;
	private TGSongViewAxisSelector axisSelector;
	private TGSongViewSmartMenu smartMenu;
	private TGNoteDragController noteDragController;
	private TGTapNoteController tapNoteController;
	private TGMarqueeController marqueeController;
	private TGCaret caret;
	private TGScroll scroll;
	private TGSongView songView;
	private float scalePreview;
	/** T38: bo cuc vua duoc nap lai (doi muc phong) - xem {@link #scale(float)}. */
	private boolean layoutReloaded;
	/** T38: bo cuc da nap lai VA da tinh lai be rong o nhip - gio moi doi cuon duoc. */
	private boolean viewportRestorePending;

	public void resetLayout() {
		this.getLayout().updateSong();
		this.getLayoutPainter().refreshBuffer();
		this.getCaret().update();
	}

	public TGSongViewController(TGContext context) {
		this.context = context;
		this.songStyles = new TGSongViewStyles(TGApplication.getAppContext().getResources());
		this.resourceFactory = new TGResourceFactoryImpl();
		this.bufferController = new TGSongViewBufferController(this);
		this.layoutPainter = new TGSongViewLayoutPainter(this);
		this.layout = new TGLayoutVertical(this, TGLayout.DISPLAY_TABLATURE | TGLayout.DISPLAY_SCORE | TGLayout.DISPLAY_COMPACT | TGLayout.HIGHLIGHT_PLAYED_BEAT | TGLayout.DISPLAY_CHORD_NAME | TGLayout.DISPLAY_CHORD_DIAGRAM);
		this.caret = new TGCaret(this);
		this.scroll = new TGScroll();
		this.smartMenu = new TGSongViewSmartMenu(this);
		this.axisSelector = new TGSongViewAxisSelector(this);
		this.noteDragController = new TGNoteDragController(this);
		this.tapNoteController = new TGTapNoteController(this);
		this.marqueeController = new TGMarqueeController(this);

		this.resetCaret();
		this.resetScroll();
		this.updateTablature();
		this.appendListeners();
	}

	public void appendListeners() {
		TGSongViewEventListener listener = new TGSongViewEventListener(this);
		TGEditorManager.getInstance(this.context).addRedrawListener(listener);
		TGEditorManager.getInstance(this.context).addUpdateListener(listener);
		TGEditorManager.getInstance(this.context).addDestroyListener(listener);
	}

	public void resetCaret() {
		this.getCaret().update(1, TGDuration.QUARTER_TIME, 1);
	}

	public void resetScroll() {
		this.getScroll().getX().reset(true, 0, 0, 0);
		this.getScroll().getY().reset(true, 0, 0, 0);
		// Ve dau bai la mot quyet dinh ro rang (mo bai khac, xoay man hinh) -
		// cai neo khung nhin cu khong duoc phep keo nguoc lai.
		this.layoutReloaded = false;
		this.viewportRestorePending = false;
	}

	public void setHorizontalScrollEnabled(boolean enabled) {
		this.getScroll().getX().reset(enabled, 0, 0, 0);
	}

	public void disposeUnregisteredResources() {
		TGSynchronizer.getInstance(this.context).executeLater(new Runnable() {
			public void run() {
				getResourceBuffer().disposeUnregisteredResources();
			}
		});
	}

	public void updateTablature() {
		this.getLayout().updateSong();
		this.getCaret().update();
		this.disposeUnregisteredResources();

		// T38: CHI o day moi duoc bat den xanh cho viec giu khung nhin. Doi muc
		// phong (loadStyles) mot minh chua du: be rong o nhip la gia tri da tinh
		// san, phai doi updateSong() tinh lai thi toa do o nhip moi dung muc
		// phong moi. Doi cuon som hon mot nhip la doi theo toa do CU va ban nhac
		// nhay di mot doan - da thay that tren may truoc khi sua cho nay.
		if( this.layoutReloaded ) {
			this.layoutReloaded = false;
			this.viewportRestorePending = true;
			// BAY 5: toa do o nhip (setPosX) chi duoc tinh lai khi anh dem ca
			// ban nhac duoc ve lai. Khong xin ve lai o day thi lan ve ke tiep
			// van cam toa do cua MUC PHONG CU, va phep dat lai cuon se tru nham
			// so - da thay that: phong nho mot nua thi ban nhac nhay di hai o
			// nhip thay vi dung yen.
			this.getLayoutPainter().refreshBuffer();
		}
	}

	public void updateMeasures(List<Integer> numbers) {
		this.getLayout().updateMeasureNumbers(numbers);
		this.getCaret().update();
		this.disposeUnregisteredResources();
	}

	public void updateScroll(UIRectangle bounds) {
		this.getScroll().getX().setMaximum(Math.max((this.getLayout().getWidth() - bounds.getWidth()), 0));
		this.getScroll().getY().setMaximum(Math.max((this.getLayout().getHeight() - bounds.getHeight()), 0));
	}

	public void updateSelection() {
		this.bufferController.updateSelection();
		this.layoutPainter.refreshBuffer();
	}

	/**
	 * Doc lai mau to nhac theo che do sang/toi dang hien hanh (T45a).
	 *
	 * Vi sao phai goi tay: TGActivity khai configChanges="...|uiMode" nen doi
	 * che do KHONG dung lai Activity, va lop nay la singleton theo TGContext
	 * nen no song qua moi lan doi che do. Khong co ai goi thi to nhac giu
	 * nguyen bo mau cu cho tới lan mo app sau.
	 *
	 * Ba buoc, thieu buoc nao cung khong thay gi doi:
	 *  1. songStyles.loadColors  - doc lai gia tri tu colors.xml / values-night
	 *  2. layout.loadStyles      - TGResources giu ban sao cua mau, phai nap lai
	 *                              (giu nguyen muc phong va co chu dang dung)
	 *  3. resetLayout            - BAY 5: redraw() ve lai tu anh dem CU, phai
	 *                              xin ve lai anh dem moi thay mau moi
	 */
	public void reloadColors() {
		this.songStyles.loadColors(TGApplication.getAppContext().getResources());
		float scale = this.getLayout().getScale();
		float fontScale = this.getLayout().getFontScale();
		// Chua ai nap bo cuc lan nao (scale con 0) thi de lan ve dau tien lo -
		// nap voi scale 0 la bop moi khoang cach ve 0.
		if( scale > 0f && fontScale > 0f ) {
			this.getLayout().loadStyles(scale, fontScale);
		}
		this.resetLayout();
		this.redraw();
	}

	public void scale(float scale) {
		this.getLayout().loadStyles(scale);
		this.setScalePreview(EMPTY_SCALE);
		// T38: bao cho vong ve biet bo cuc VUA duoc nap lai. Day la CHO DUY NHAT
		// dat co nay - nho vay lan ve ke tiep phan biet duoc "con tro bi danh dau
		// doi vi nap lai bo cuc" voi "nguoi dung that su dich con tro".
		this.layoutReloaded = true;
	}

	/**
	 * Lan ve nay co phai dat lai khung nhin khong? Doc MOT lan roi tu xoa -
	 * vong ve la nguoi doc duy nhat.
	 */
	public boolean consumeViewportRestore() {
		boolean pending = this.viewportRestorePending;
		this.viewportRestorePending = false;
		return pending;
	}

	/** Xin tu can lai muc phong cho ban nhac vua man hinh - xem TGSongView. */
	public void requestAutoFitScale(boolean forgetUserScale) {
		if( this.getSongView() != null ) {
			this.getSongView().requestAutoFitScale(forgetUserScale);
		}
	}

	public void redraw() {
		if( this.getSongView() != null ) {
			this.getSongView().redraw();
		}
	}

	public void redrawPlayingMode() {
		if( this.getSongView() != null && !this.getSongView().isPainting() && MidiPlayer.getInstance(this.context).isRunning()) {
			this.redraw();
		}
	}

	public TGSongManager getSongManager() {
		return TGDocumentManager.getInstance(getContext()).getSongManager();
	}
	public void refreshLayoutPainter() {
		this.layoutPainter.refreshBuffer();
	}

	public TGSong getSong() {
		return TGDocumentManager.getInstance(getContext()).getSong();
	}

	public UIResourceFactory getResourceFactory() {
		return this.resourceFactory;
	}

	public TGResourceBuffer getResourceBuffer() {
		return this.bufferController.getResourceBuffer();
	}

	public TGSongViewLayoutPainter getLayoutPainter() {
		return layoutPainter;
	}

	public TGLayoutStyles getStyles() {
		return this.songStyles;
	}

	public TGLayout getLayout() {
		return layout;
	}

	public TGCaret getCaret() {
		return caret;
	}

	public TGContext getContext() {
		return this.context;
	}

	public TGScroll getScroll() {
		return scroll;
	}

	public TGSongViewAxisSelector getAxisSelector() {
		return axisSelector;
	}

	/** Keo tha not tu bang mau (T11) + goi y dung tong (T13 muc 1). */
	public TGNoteDragController getNoteDragController() {
		return noteDragController;
	}

	/** Cham mot phat = ra not (T69). Duong THEM vao, keo-tha con nguyen. */
	public TGTapNoteController getTapNoteController() {
		return tapNoteController;
	}

	/**
	 * Quet chon hinh chu nhat (T35). Vung chon da chot doc o
	 * {@code getMarqueeController().getSelection()} - day la cho cac lenh sau
	 * (xoa, chuyen quang, doi truong do) noi vao.
	 */
	public TGMarqueeController getMarqueeController() {
		return marqueeController;
	}

	public TGSongViewSmartMenu getSmartMenu() {
		return smartMenu;
	}

	public TGSongView getSongView() {
		return songView;
	}

	public void setSongView(TGSongView tgSongView) {
		this.songView = tgSongView;
	}

	public float getScalePreview() {
		return scalePreview;
	}

	public void setScalePreview(float scalePreview) {
		this.scalePreview = scalePreview;
	}

	public int getTrackSelection() {
		if ((getLayout().getStyle() & TGLayout.DISPLAY_MULTITRACK) == 0) {
			return getCaret().getTrack().getNumber();
		}
		return -1;
	}

	public boolean isRunning(TGBeat beat) {
		return (isRunning(beat.getMeasure()) && TGTransport.getInstance(this.context).getCache().isPlaying(beat.getMeasure(), beat));
	}

	public boolean isRunning(TGMeasure measure) {
		return (measure.getTrack().equals(getCaret().getTrack()) && TGTransport.getInstance(this.context).getCache().isPlaying(measure));
	}

	public boolean isLoopSHeader(TGMeasureHeader measureHeader) {
		MidiPlayerMode pm = MidiPlayer.getInstance(this.context).getMode();
		return ( pm.isLoop() &&
				(pm.getLoopSHeader() == measureHeader.getNumber()
					|| (pm.getLoopSHeader() == -1 && measureHeader.getNumber() == 1)) );
	}

	public boolean isLoopEHeader(TGMeasureHeader measureHeader) {
		MidiPlayerMode pm = MidiPlayer.getInstance(this.context).getMode();
		return ( pm.isLoop() &&
				(pm.getLoopEHeader() == measureHeader.getNumber()
					|| (pm.getLoopEHeader() == -1 && measureHeader.getNumber() == measureHeader.getSong().countMeasureHeaders())) );
	}

	/**
	 * Dieu kien LUC CHAY cho viec doi muc phong. <b>Khong phai cau hoi ve che
	 * do</b> - xem {@code TGGestureTable} (T89).
	 *
	 * <p>Hai thu o day deu bat/tat trong CUNG mot che do: trinh soan co dang
	 * khoa khong, va nhac co dang chay khong. Chung la mot truc khac han truc
	 * che do. Noi goi hoi bang cu chi TRUOC roi hoi ham nay SAU
	 * ({@code TGSongViewScaleGestureDetector.allowsZoom}). Dung keo
	 * {@code MidiPlayer.isRunning()} vao bang: lam vay la ep hai truc thanh mot
	 * va se doi hanh vi that.
	 */
	public boolean isScaleActionAvailable() {
		return (!TGEditorManager.getInstance(getContext()).isLocked() && !MidiPlayer.getInstance(getContext()).isRunning());
	}

	/** Dieu kien LUC CHAY cho viec cuon - xem {@link #isScaleActionAvailable()}. */
	public boolean isScrollActionAvailable() {
		return (!TGEditorManager.getInstance(getContext()).isLocked());
	}

	public boolean isDisposed() {
		return this.disposed;
	}

	public void dispose() {
		this.getNoteDragController().dispose();
		this.getCaret().dispose();
		this.getLayout().disposeLayout();
		this.getResourceBuffer().disposeAllResources();
		this.disposed = true;
	}
	public void setLayout(TGLayout layout) {
		this.layout = layout;
	}

	public static TGSongViewController getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGSongViewController.class.getName(), new TGSingletonFactory<TGSongViewController>() {
			public TGSongViewController createInstance(TGContext context) {
				return new TGSongViewController(context);
			}
		});
	}
}

