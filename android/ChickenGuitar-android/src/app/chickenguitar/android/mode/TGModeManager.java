package app.chickenguitar.android.mode;

import java.util.ArrayList;
import java.util.List;

import android.os.Handler;
import android.os.Looper;

import app.chickenguitar.android.action.impl.transport.TGTransportStopAction;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

/**
 * MOT CHO DUY NHAT tra loi cau hoi "thao tac nay co duoc phep khong" (T24).
 *
 * <p>Vi sao phai la mot cho: truoc day cau tra loi nam rai rac - cu chi tu hoi
 * {@code TGDepthGuard}, action tu hoi lai mot lan nua, ban phim thi khong hoi
 * gi ca. Moi lan hanh vi doi la phai nho sua het cac diem nhap lieu, va da tung
 * sot: bat phoi canh thi luoi cong cu bi chan am tham, chu du an tuong mat han
 * chuc nang.
 *
 * <h3>Khong nho lai che do</h3>
 * App LUON mo o che do Xem. Co y lam vay: neu nho lai che do Soan, hom sau
 * nguoi dung cam dan len tap, ban nhac dang o trang thai sua duoc ngay duoi long
 * ban tay - dung rui ro ma che do sinh ra de dap bo.
 *
 * <h3>Doi che do khong duoc de lai rac</h3>
 * Roi Soan giua luc dang keo mot not -> huy cu keo (neu khong not mo treo lai
 * tren ban nhac mai mai). Roi Phat -> dung nhac. Vao Phat -> bat cuon lien tuc,
 * ra thi tra lai nhu cu.
 */
public class TGModeManager {

	private TGContext context;
	private TGAppMode mode;
	private List<TGModeListener> listeners;

	/**
	 * Nguoi dung dang bat/tat "cuon lien tuc" truoc khi vao Phat. Che do Phat tu
	 * bat co nay, nen phai nho de ra khoi Phat thi tra lai dung nhu ho de.
	 */
	private boolean continuousScrollRestore;
	private boolean continuousScrollForced;

	/**
	 * T87b - nguoi dung da bam nut mo khoa o ban dieu khien Phat.
	 *
	 * <p><b>KHONG song sot qua mot lan doi che do</b> (xem {@link #setMode}): mo
	 * khoa la mot hanh dong co chu y cho lan nay, khong phai mot tuy chon duoc
	 * nho. Roi Phat roi vao lai la khoa tro lai.
	 *
	 * <p>Co nay khong phai "duoc sua". No chi lam bang cu chi tra cuu hang VIEW
	 * thay cho hang PLAY - xem {@link TGGestureTable}. Hang VIEW khong co cu chi
	 * sua nao, nen mo khoa roi van khong dat duoc not.
	 */
	private boolean playUnlocked;

	private TGModeManager(TGContext context) {
		this.context = context;
		this.mode = TGAppMode.VIEW;
		this.listeners = new ArrayList<TGModeListener>();
	}

	public TGAppMode getMode() {
		return this.mode;
	}

	/**
	 * Dang o che do cho sua ban nhac? Day la CAU HOI DUY NHAT ve quyen sua.
	 *
	 * <p><b>KHONG dung cho cu chi ngon tay nua (T89).</b> Cau nay danh cho lenh
	 * menu, nut bam, bang cong cu - nhung cho chi can biet "co duoc sua khong".
	 * Mot cu chi phai hoi {@link #allows(TGGesture)}: hai cu chi cung can quyen
	 * sua van co the khac nhau theo che do, va chi co bang moi noi duoc dieu do.
	 */
	public boolean canEdit() {
		return this.mode.isEditable();
	}

	/**
	 * CU CHI nay co song o che do hien tai khong? Cau tra loi nam o
	 * {@link TGGestureTable}, khong o day va khong o noi goi (T89).
	 *
	 * <p>Chi tra loi truc CHE DO. Dieu kien luc chay (dang phat nhac, trinh soan
	 * dang khoa) la mot truc khac, phai hoi RIENG va hoi SAU - xem javadoc cua
	 * {@link TGGestureTable}.
	 *
	 * <p><b>Lich su cho ai di tim:</b> truoc T89 cho nay co mot ham rieng
	 * {@code canPointAtScore()} phuc vu dung mot cu chi (cham dat con tro). No
	 * da thanh hang {@link TGGesture#TAP_MOVE_CARET} cua bang; gia tri khong
	 * doi. Ly do "khong cham duoc o Phat" van the: ban nhac tu cuon theo not
	 * dang phat, cham doi con tro se danh nhau voi vong cuon do. Mo lai cham o
	 * Phat la viec cua T87b va can mot nut mo khoa ro rang.
	 *
	 * <p><b>T87a - khong con hoi phoi canh nua.</b> Truoc day cong nay dong o
	 * che do Xem khi dang bat phoi canh, vi anh bi bop meo luc dan len man hinh
	 * ma lop do toa do tinh theo toa do CHUA bop (cang ra mep phai cang lech) -
	 * do cung la ly do {@code TGDepthGuard} tung ton tai. Ly do do da het:
	 * {@code TGSongViewGestureDetector} chay diem cham qua
	 * {@link app.chickenguitar.android.view.tablature.TGDepthRenderer#mapTouchToScore}
	 * - nghich dao cua DUNG ma tran da dan khung hinh dang nhin - nen hai ben
	 * ve cung mot he toa do truoc khi hoi o nhip.
	 */
	public boolean allows(TGGesture gesture) {
		return TGGestureTable.allows(this.mode, gesture, this.playUnlocked);
	}

	/**
	 * Che do hien tai con cu chi NAO song khong? Xem
	 * {@link TGGestureTable#allowsAny(TGAppMode)}.
	 */
	public boolean allowsAnyGesture() {
		return TGGestureTable.allowsAny(this.mode, this.playUnlocked);
	}

	/**
	 * T87b - dang o che do Phat VA da mo khoa?
	 *
	 * <p>Hoi cau nay khi can biet "nguoi dung dang tu dieu khien khung nhin" -
	 * cu the la de vong TU CUON theo not dang phat nhuong duong
	 * ({@code TGSongView.paintTablaturePlayMode}). <b>Dung hoi cau nay de quyet
	 * dinh mot cu chi co song khong</b> - cu chi hoi {@link #allows(TGGesture)},
	 * neu khong la quay lai dung canh "rai co mo khoa ra bon noi" ma T89 vua
	 * dap bo.
	 */
	public boolean isPlayUnlocked() {
		return (this.mode == TGAppMode.PLAY && this.playUnlocked);
	}

	/**
	 * Bam nut mo khoa / khoa lai tren ban dieu khien Phat.
	 *
	 * @return trang thai sau khi bam.
	 */
	public boolean togglePlayUnlocked() {
		if( this.mode != TGAppMode.PLAY ) {
			return false;
		}
		this.playUnlocked = !this.playUnlocked;
		this.redraw();
		return this.playUnlocked;
	}

	/**
	 * Phoi canh duoc VE o Xem VA Phat; chi che do Soan moi ep phang (T31).
	 *
	 * <p><b>Luat cu rong hon ly do cua no.</b> T24 chot "phoi canh chi o Xem".
	 * Nhung ly do THAT SU phai tat phoi canh chi co mot: anh bi bop meo luc dan
	 * len man hinh ma lop do toa do van tinh theo toa do CHUA bop, nen cu cham
	 * roi lech khoi not nham - cang ra mep phai cang lech. Dieu do chi gay hai
	 * khi nguoi dung DANG SUA ban nhac bang cach cham. <b>Khong ai sua nhac
	 * trong luc dang phat</b>: o che do Phat man hinh khoa cham hoan toan va
	 * hang PLAY cua {@link TGGestureTable} tat ca deu KHONG, nen khong co cu
	 * cham nao de ma lech.
	 *
	 * <p>Nen cam phoi canh o Phat la cat mat thu de nhin nhat dung vao luc no
	 * dang dep nhat - luc ban nhac tu troi qua. Sua lai: chi Soan moi phang.
	 *
	 * <p><b>T87a dinh chinh ly do, KHONG doi gia tri tra ve.</b> Cu cham khong
	 * con lech nua: xem {@link TGGesture#TAP_MOVE_CARET}. Nay che do Soan ep phang
	 * chi vi mot le duy nhat con lai - o Soan nguoi dung dat not vao tung ngan
	 * dan, can ban nhac dung ty le that, khong phai vi phep do toa do. Ai muon
	 * mo phoi canh o Soan thi day la cho sua, va phai tu kiem lai T69/T86 tren
	 * may that truoc.
	 */
	public boolean isPerspectiveAllowed() {
		return (this.mode != TGAppMode.EDIT);
	}

	/**
	 * Doi che do. LUON chay tren luong giao dien.
	 *
	 * <p>Vi sao phai ep: cac listener (ban phim so, vong chon not, ban dieu khien
	 * Phat) deu goi {@code setVisibility} va chay hieu ung - lam viec do tu luong
	 * nen la app chet ngay. Tu T24b co duong goi tu luong nen that: bam phat o che
	 * do Xem thi action chay o luong nen va tu dua app vao che do Phat.
	 */
	public void setMode(final TGAppMode next) {
		if( next == null || next == this.mode ) {
			return;
		}
		if( Looper.myLooper() != Looper.getMainLooper() ) {
			new Handler(Looper.getMainLooper()).post(new Runnable() {
				public void run() {
					TGModeManager.this.setMode(next);
				}
			});
			return;
		}
		TGAppMode previous = this.mode;
		this.mode = next;
		// T87b: moi lan doi che do la mat trang thai mo khoa. Doi ngay o day, de
		// cac listener ben duoi (ban dieu khien Phat) ve lai theo trang thai moi.
		this.playUnlocked = false;

		if( previous == TGAppMode.EDIT ) {
			this.cancelPendingEdit();
		}
		if( previous == TGAppMode.PLAY ) {
			this.stopPlayback();
		}
		this.applyContinuousScroll();

		for(TGModeListener listener : new ArrayList<TGModeListener>(this.listeners)) {
			listener.onModeChanged(next);
		}
		this.redraw();
	}

	/** Mo app lai la ve Xem. Goi tu {@code TGActivity.onCreate}. */
	public void reset() {
		this.mode = TGAppMode.VIEW;
		this.continuousScrollForced = false;
		this.playUnlocked = false;
	}

	/**
	 * Mot thao tac sua vua bi tu choi. Khong im lang: bao cho chip che do nhap
	 * nhay len de nguoi dung thay NGAY THU DANG CHAN HO, chu khong phai doan.
	 */
	public void notifyEditBlocked() {
		for(TGModeListener listener : new ArrayList<TGModeListener>(this.listeners)) {
			listener.onEditBlocked(this.mode);
		}
	}

	/**
	 * Huy cu keo not dang do. Khong huy thi not mo ve o giua luc keo se nam lai
	 * tren ban nhac va khong co cach nao bo di.
	 */
	private void cancelPendingEdit() {
		TGSongViewController controller = TGSongViewController.getInstance(this.context);
		if( controller == null || controller.isDisposed() ) {
			return;
		}
		if( controller.getNoteDragController().isDragging() ) {
			controller.getNoteDragController().cancelDrag();
		}
		// Vung chon quet duoc (T35) cung chi co nghia o che do Soan. Giu lai khi
		// sang Xem/Phat thi no van nam do ma khong lenh nao dung toi duoc - dung
		// loai "thu hien tren man hinh ma khong lam gi", chu du an da bac mot lan.
		controller.getMarqueeController().clearSelection();
	}

	/** Roi che do Phat thi dung nhac, khong de nhac chay tiep o che do khac. */
	private void stopPlayback() {
		if( MidiPlayer.getInstance(this.context).isRunning() ) {
			new TGActionProcessor(this.context, TGTransportStopAction.NAME).processOnNewThread();
		}
	}

	/**
	 * Che do Phat bat "cuon lien tuc" (not dang phat ghim giua man hinh). Lat bit
	 * truc tiep tren {@code TGLayout} chu khong qua action: action co san la lenh
	 * DAO (XOR) nen khong dat duoc mot gia tri xac dinh, va co nay khong he sua
	 * ban nhac - no chi doi cach tinh gia tri cuon luc phat. Khong ghi vao prefs,
	 * nen tuy chon nguoi dung tu dat trong hop thoai van nguyen.
	 */
	private void applyContinuousScroll() {
		TGSongViewController controller = TGSongViewController.getInstance(this.context);
		if( controller == null || controller.isDisposed() ) {
			return;
		}
		TGLayout layout = controller.getLayout();
		boolean enabled = ((layout.getStyle() & TGLayout.CONTINUOUS_SCROLL) != 0);

		if( this.mode == TGAppMode.PLAY ) {
			if(!this.continuousScrollForced ) {
				this.continuousScrollRestore = enabled;
				this.continuousScrollForced = true;
			}
			if(!enabled ) {
				layout.setStyle(layout.getStyle() | TGLayout.CONTINUOUS_SCROLL);
			}
		} else if( this.continuousScrollForced ) {
			this.continuousScrollForced = false;
			if( enabled != this.continuousScrollRestore ) {
				layout.setStyle(layout.getStyle() ^ TGLayout.CONTINUOUS_SCROLL);
			}
		}
	}

	private void redraw() {
		TGSongViewController controller = TGSongViewController.getInstance(this.context);
		if( controller != null && !controller.isDisposed() ) {
			controller.redraw();
		}
	}

	public void addListener(TGModeListener listener) {
		if( listener != null && !this.listeners.contains(listener) ) {
			this.listeners.add(listener);
		}
	}

	public void removeListener(TGModeListener listener) {
		this.listeners.remove(listener);
	}

	public static TGModeManager getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGModeManager.class.getName(), new TGSingletonFactory<TGModeManager>() {
			public TGModeManager createInstance(TGContext context) {
				return new TGModeManager(context);
			}
		});
	}

	/**
	 * Duong tat cho cac diem nhap lieu: "co duoc sua khong". Tra ve false VA da
	 * tu bao cho nguoi dung biet bi chan.
	 *
	 * <p>Thay cho {@code TGDepthGuard.blockEditing} cu.
	 */
	public static boolean requireEditable(TGContext context) {
		if( context == null ) {
			return false;
		}
		TGModeManager manager = getInstance(context);
		if( manager.canEdit() ) {
			return true;
		}
		manager.notifyEditBlocked();
		return false;
	}
}
