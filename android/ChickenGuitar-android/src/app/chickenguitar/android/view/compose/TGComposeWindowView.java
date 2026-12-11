package app.chickenguitar.android.view.compose;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.widget.TooltipCompat;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.mode.TGAppMode;
import app.chickenguitar.android.mode.TGModeListener;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsPrefs;
import app.chickenguitar.android.action.impl.caret.TGGoLeftAction;
import app.chickenguitar.android.action.impl.caret.TGGoRightAction;
import app.chickenguitar.editor.action.note.TGDeleteNoteOrRestAction;
import app.chickenguitar.editor.action.note.TGInsertRestBeatAction;
import app.chickenguitar.editor.action.note.TGSetNoteFretNumberAction;
import app.chickenguitar.util.TGContext;

/**
 * CUA SO SOAN NHAC NOI - keo di duoc khap man hinh (T77).
 *
 * <p>Thay cho ban phim so dinh cung o day man hinh. Ly do doi: khi soan, cho
 * dang sua co the o bat ky dau tren ban nhac, ma ban phim dinh o day thi nguoi
 * dung phai voi tay xuong duoi roi nhin nguoc len. Cua so noi di theo cho dang
 * sua.
 *
 * <h3>Chi keo bang THANH TAY CAM</h3>
 * Chu du an da bam thu ban mau hai kieu (keo ca than / chi keo bang thanh tay
 * cam) va chot kieu thu hai. Ly do: luc soan nhac nguoi dung <b>bam nhieu, doi
 * cho cua so it</b> - keo duoc ca than thi moi lan ngon tay nhich nhe luc bam so
 * la cua so chay di va so khong vao. Phai bao ve cai lam nhieu.
 *
 * <p>Thanh tay cam cao {@code compose_handle_height} = 48dp. Ban mau dau tien
 * cao 22 va chu du an yeu cau gap doi.
 *
 * <h3>Khong nuot cu chi cua ban nhac</h3>
 * Cua so la con {@code wrap_content} cua {@code main_body}: no chi chiem dung
 * cai hop cua minh o goc tren trai roi tu dich bang {@code translationX/Y} -
 * y nhu {@code TGSelectionToolbarView}. Ngoai cai hop do khong co view nao an
 * cu cham, nen moi cu cham khac di thang xuong {@code TGSongView}. Vong chon
 * not cu phai tu tay chuyen tiep cu cham vi no {@code match_parent}; cua so nay
 * khong can.
 *
 * <h3>Nho vi tri</h3>
 * Luu theo TI LE (0..1) chu khong theo diem anh: xoay may la khung doi kich co,
 * luu diem anh thi cua so nhay ra ngoai bien. {@link #onLayout} con ep lai lan
 * cuoi trong bien, nen du prefs co gia tri rac thi cua so van khong mat.
 *
 * <h3>Be rong tu co lai o man hinh doc (T78)</h3>
 * T77 dat be rong co dinh trong XML va ep che do Soan sang man hinh ngang.
 * Viec ep do da bo o T78 (Android 16 + app nham API 36 BO QUA moi rang buoc huong
 * man hinh tren man hinh lon sw >= 600dp), nen cua so phai dung duoc o CA man hinh
 * doc. {@link #onMeasure} la cho duy nhat quyet dinh be rong: 384dp khi con cho,
 * nhung khong bao gio qua 92% be rong khung - o man hinh hep cua so tu co lai,
 * khong tran ra ngoai, va van con thay ban nhac hai ben.
 *
 * <h3>Thu gon = mot vien thuoc (T78)</h3>
 * Truoc T78 thu gon chi an phan than, con lai mot thanh tay cam RONG NGANG trong
 * ruong - trong nhu mot manh giao dien bi hong. Gio thu gon bop CA cua so xuong
 * mot vien thuoc 64x48dp co mui ten len o giua: van keo di duoc, van du vung cham,
 * va cham vao chinh no la mo lai.
 */
public class TGComposeWindowView extends FrameLayout implements TGModeListener {

	/** Vi tri cua so, theo ti le phan khung con trong (0..1). */
	private static final String KEY_POS_X = "compose_window_pos_x";
	private static final String KEY_POS_Y = "compose_window_pos_y";
	/** Dang thu lai con mot thanh tay cam? */
	private static final String KEY_COLLAPSED = "compose_window_collapsed";
	/** The dang mo (T79) - nho qua cac lan mo app, nhu KEY_COLLAPSED. */
	private static final String KEY_TAB = "compose_window_tab";
	private static final float DEFAULT_POS_X = 0.5f;
	private static final float DEFAULT_POS_Y = 0.88f;

	/** The ban phim so. */
	public static final int TAB_DIGITS = 0;
	/** The can dan nam ngang (T79). */
	public static final int TAB_NECK = 1;
	/** The cong cu - ba hang vuot ngang (T80). */
	public static final int TAB_TOOLS = 2;

	/**
	 * Cac the: {id the, id chu, id gach duoi, ten the}. Cho duy nhat biet the
	 * nao ten gi. Them mot the = them MOT dong o day + mot khoi trong layout +
	 * mot nhanh trong {@link #applyTabPanes}.
	 */
	private static final int[][] TABS = new int[][] {
		{ R.id.compose_tab_digits, R.id.compose_tab_digits_text,
			R.id.compose_tab_digits_underline, R.string.compose_tab_digits },
		{ R.id.compose_tab_neck, R.id.compose_tab_neck_text,
			R.id.compose_tab_neck_underline, R.string.compose_tab_neck },
		{ R.id.compose_tab_tools, R.id.compose_tab_tools_text,
			R.id.compose_tab_tools_underline, R.string.compose_tab_tools },
	};

	/**
	 * Be rong mong muon khi con cho.
	 *
	 * <p>QD4: 336 -> 384 = 8 o x 48dp. Hang truong do co them o LIEN 3 (o thu 8),
	 * va 48dp la vung cham toi thieu cua du an - bop o xuong 42dp de giu 336 thi
	 * pha chinh luat do. So nay cung chia chan cho 4 cot phim so (96dp mot cot).
	 *
	 * <p>CHU Y: tren man hinh hep con so nay KHONG dat duoc - tran
	 * {@link #MAX_WIDTH_FRACTION_PERCENT} cat truoc. 384dp chi lot khi khung rong
	 * tu ~418dp tro len; may 360dp chi duoc 331dp, tuc moi o con ~41dp.
	 */
	private static final int PREFERRED_WIDTH_DP = 384;
	/** Tran be rong theo % khung: con vien hai ben de con thay ban nhac. */
	private static final int MAX_WIDTH_FRACTION_PERCENT = 92;
	/** Be rong vien thuoc luc thu gon. 64dp x 48dp cao - du vung cham. */
	private static final int COLLAPSED_WIDTH_DP = 64;
	/** Hinh giua tay cam: mui ten (luc thu gon) / vach grip (luc mo). */
	private static final int GRIP_COLLAPSED_SIZE_DP = 24;
	private static final int GRIP_WIDTH_DP = 32;
	private static final int GRIP_HEIGHT_DP = 18;

	/** Cac nut co ICON: {id nut, ten nut}. Day la cho duy nhat biet nut nao co ten. */
	private static final int[][] LABELLED_KEYS = new int[][] {
		{ R.id.compose_key_rest, R.string.compose_key_rest },
		{ R.id.compose_key_delete, R.string.compose_key_delete },
		{ R.id.compose_key_left, R.string.compose_key_left },
		{ R.id.compose_key_right, R.string.compose_key_right },
	};

	private View handle;
	private View body;
	private ImageView grip;
	private ImageButton toggleButton;
	private TGDurationRowView durationRow;
	private View tabRow;
	private View digitsPane;
	private TGNeckView neckPane;
	private View toolsPane;

	private float posX = DEFAULT_POS_X;
	private float posY = DEFAULT_POS_Y;
	private boolean collapsed;
	private int tab = TAB_DIGITS;

	public TGComposeWindowView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	@Override
	protected void onFinishInflate() {
		super.onFinishInflate();
		this.loadState();
		this.buildContent();
		TGComposeWindowController.getInstance(TGApplicationUtil.findContext(this)).setView(this);
	}

	/**
	 * Thoi ruot cua so va noi day moi nut.
	 *
	 * <p>Tach thanh mot ham rieng de {@link #reloadThemeColors()} goi lai duoc
	 * nguyen cum - xem ly do o do.
	 */
	private void buildContent() {
		// BAY: `setBackgroundResource` voi DUNG cai id dang co la mot lenh RONG
		// (View tu bo qua khi `resid == mBackgroundResource`). Luc doi che do
		// sang/toi thi id khong doi ma hinh ve phia sau no moi la cai phai doi,
		// nen phai go nen cu ra truoc. Khong go thi than cua so giu mau cua che
		// do cu trong khi thanh tay cam (duoc thoi lai) da doi - da nhin thay
		// that tren may.
		LayoutInflater.from(this.getContext()).inflate(R.layout.view_compose_window_content, this, true);

		this.handle = this.findViewById(R.id.compose_handle);
		this.body = this.findViewById(R.id.compose_body);
		this.grip = this.findViewById(R.id.compose_grip);
		this.toggleButton = this.findViewById(R.id.compose_toggle);
		this.durationRow = this.findViewById(R.id.compose_duration_row);
		this.tabRow = this.findViewById(R.id.compose_tab_row);
		this.digitsPane = this.findViewById(R.id.compose_digits);
		this.neckPane = this.findViewById(R.id.compose_neck);
		this.toolsPane = this.findViewById(R.id.compose_tools);

		this.installDrag();
		this.installKeys();
		this.installTabs();
		// `applyCollapsed` la cho dat nen cua so (vien thuoc hay cua so day du),
		// nen no phai chay sau khi thoi ruot.
		this.applyCollapsed(false);
		this.applyLabels();
		// T79 - phai nam TRONG `buildContent`: doi che do sang/toi thi ca cum bi
		// thoi lai tu dau, nen the dang mo va mau cua hang the phai duoc dat lai
		// o day, khong phai mot lan luc khoi tao.
		this.applyTab();
	}

	private int dp(int value) {
		return Math.round(value * this.getResources().getDisplayMetrics().density);
	}

	// ------------------------------------------------------------- che do

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		TGModeManager modeManager = this.findModeManager();
		if( modeManager != null ) {
			modeManager.addListener(this);
			this.applyMode(modeManager.getMode());
		}
	}

	@Override
	protected void onDetachedFromWindow() {
		TGModeManager modeManager = this.findModeManager();
		if( modeManager != null ) {
			modeManager.removeListener(this);
		}
		super.onDetachedFromWindow();
	}

	public void onModeChanged(TGAppMode mode) {
		this.applyMode(mode);
	}

	public void onEditBlocked(TGAppMode mode) {
		// Chip che do tu lo viec giai thich.
	}

	/** Cua so soan nhac chi song o che do Soan (T24). */
	private void applyMode(TGAppMode mode) {
		boolean editable = (mode != null && mode.isEditable());
		this.setVisibility(editable ? VISIBLE : GONE);
		if( editable && this.durationRow != null ) {
			// Con tro soan khong nho truong do qua cac lan mo app, kho tuy chon
			// thi co - vao Soan la luc phai keo hai ben ve mot moi, truoc khi
			// nguoi dung kip bam cai gi.
			this.durationRow.syncFromCaret();
		}
		if( editable && this.neckPane != null && this.tab == TAB_NECK ) {
			// Cung ly do: vao Soan la luc can dan phai dung voi track dang mo.
			this.neckPane.refreshFromCaret();
		}
	}

	private TGModeManager findModeManager() {
		TGContext context = TGApplicationUtil.findContext(this);
		return (context != null ? TGModeManager.getInstance(context) : null);
	}

	// --------------------------------------------------------------- vi tri

	private void loadState() {
		Context context = this.getContext();
		this.posX = TGViewOptionsPrefs.getFloat(context, KEY_POS_X, DEFAULT_POS_X);
		this.posY = TGViewOptionsPrefs.getFloat(context, KEY_POS_Y, DEFAULT_POS_Y);
		this.collapsed = TGViewOptionsPrefs.getBoolean(context, KEY_COLLAPSED, false);
		// Mac dinh la the So: do la cai nguoi dung da quen tu T77/T78. The moi
		// khong duoc tu dat minh len truoc mat nguoi dang soan do.
		int saved = TGViewOptionsPrefs.getInt(context, KEY_TAB, TAB_DIGITS);
		this.tab = (this.isKnownTab(saved) ? saved : TAB_DIGITS);
	}

	private void savePosition() {
		Context context = this.getContext();
		TGViewOptionsPrefs.save(context, KEY_POS_X, this.posX);
		TGViewOptionsPrefs.save(context, KEY_POS_Y, this.posY);
	}

	/**
	 * T78 - CHO DUY NHAT quyet dinh be rong cua so. Ruot cua so la
	 * {@code match_parent}, nen moi so dp co dinh dat o XML deu bi ham nay de len.
	 *
	 * <p>Vi sao can: khong con ep man hinh ngang (T78) nen cua so phai dung o man
	 * hinh DOC. Mot con so co dinh 384dp vua o man hinh ngang 822dp thi o may hep
	 * 360dp la rong hon ca man hinh - che mat cho dang sua. Nen: thich 384dp,
	 * nhung tran la 92% be rong khung.
	 *
	 * <p>Dung {@code MeasureSpec.getSize(widthMeasureSpec)} chu KHONG phai
	 * {@code getParent().getWidth()}: luc lam cua so lan dau khung chua co be rong
	 * (bang 0), con measure spec thi da mang dung cho trong con lai.
	 */
	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		super.onMeasure(MeasureSpec.makeMeasureSpec(
				this.measureWindowWidth(widthMeasureSpec), MeasureSpec.EXACTLY), heightMeasureSpec);
	}

	private int measureWindowWidth(int widthMeasureSpec) {
		if( this.collapsed ) {
			return this.dp(COLLAPSED_WIDTH_DP);
		}
		int available = MeasureSpec.getSize(widthMeasureSpec);
		View parent = (View) this.getParent();
		if( available <= 0 && parent != null ) {
			available = parent.getWidth();
		}
		int preferred = this.dp(PREFERRED_WIDTH_DP);
		if( available <= 0 ) {
			return preferred;
		}
		int ceiling = ((available * MAX_WIDTH_FRACTION_PERCENT) / 100);
		return Math.min(preferred, Math.max(this.dp(COLLAPSED_WIDTH_DP), ceiling));
	}

	@Override
	protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
		super.onLayout(changed, left, top, right, bottom);
		// Moi lan khung doi kich co (xoay may, chia doi man hinh) phai dat lai
		// cua so tu TI LE da luu. Lam o day chu khong o onSizeChanged cua khung
		// vi day la luc duy nhat BIET ca co cua so LAN co cua khung.
		this.applyPosition();
	}

	private void applyPosition() {
		View parent = (View) this.getParent();
		if( parent == null ) {
			return;
		}
		float freeX = Math.max(0f, (parent.getWidth() - this.getWidth()));
		float freeY = Math.max(0f, (parent.getHeight() - this.getHeight()));
		this.posX = Math.min(1f, Math.max(0f, this.posX));
		this.posY = Math.min(1f, Math.max(0f, this.posY));
		this.setTranslationX(freeX * this.posX);
		this.setTranslationY(freeY * this.posY);
	}

	@SuppressLint("ClickableViewAccessibility")
	private void installDrag() {
		if( this.handle == null ) {
			return;
		}
		this.handle.setOnTouchListener(new View.OnTouchListener() {

			private float downX;
			private float downY;
			private float startTranslationX;
			private float startTranslationY;
			private boolean dragging;

			public boolean onTouch(View view, MotionEvent event) {
				float slop = ViewConfiguration.get(TGComposeWindowView.this.getContext())
						.getScaledTouchSlop();
				switch(event.getActionMasked()) {
				case MotionEvent.ACTION_DOWN:
					this.downX = event.getRawX();
					this.downY = event.getRawY();
					this.startTranslationX = TGComposeWindowView.this.getTranslationX();
					this.startTranslationY = TGComposeWindowView.this.getTranslationY();
					this.dragging = false;
					return true;
				case MotionEvent.ACTION_MOVE:
					float dx = (event.getRawX() - this.downX);
					float dy = (event.getRawY() - this.downY);
					if(!this.dragging && (Math.abs(dx) > slop || Math.abs(dy) > slop) ) {
						this.dragging = true;
					}
					if( this.dragging ) {
						TGComposeWindowView.this.moveTo(
								this.startTranslationX + dx, this.startTranslationY + dy);
					}
					return true;
				case MotionEvent.ACTION_UP:
					if( this.dragging ) {
						TGComposeWindowView.this.savePosition();
					} else if( TGComposeWindowView.this.collapsed ) {
						// T78: luc thu gon ca cua so la mot vien thuoc 64dp, khong
						// con cho cho nut 48dp o goc - nen CHINH vien thuoc la cho
						// bam mo lai. Chi tinh khi ngon tay khong keo di dau.
						TGComposeWindowView.this.toggleVisibility();
					}
					this.dragging = false;
					return true;
				case MotionEvent.ACTION_CANCEL:
					if( this.dragging ) {
						TGComposeWindowView.this.savePosition();
					}
					this.dragging = false;
					return true;
				default:
					return false;
				}
			}
		});
	}

	/** Dich cua so toi mot cho, da ep trong bien khung. */
	private void moveTo(float translationX, float translationY) {
		View parent = (View) this.getParent();
		if( parent == null ) {
			return;
		}
		float freeX = Math.max(0f, (parent.getWidth() - this.getWidth()));
		float freeY = Math.max(0f, (parent.getHeight() - this.getHeight()));
		float x = Math.min(freeX, Math.max(0f, translationX));
		float y = Math.min(freeY, Math.max(0f, translationY));
		this.setTranslationX(x);
		this.setTranslationY(y);
		this.posX = (freeX > 0f ? (x / freeX) : 0f);
		this.posY = (freeY > 0f ? (y / freeY) : 0f);
	}

	// ---------------------------------------------------------------- an/hien

	/**
	 * Nut an/hien. Thu lai thi con MOT VIEN THUOC nho (T78) - khong an han ca cua
	 * so: an han thi khong con cho nao de bam cho no hien lai ngoai trinh don, va
	 * nguoi dung cung mat luon cho da keo toi.
	 */
	public void toggleVisibility() {
		this.collapsed = !this.collapsed;
		TGViewOptionsPrefs.save(this.getContext(), KEY_COLLAPSED, this.collapsed);
		this.applyCollapsed(true);
	}

	/**
	 * T78 - hai HINH DANG, khong phai "an mot nua".
	 *
	 * <p>MO: cua so day du - thanh tay cam rong ngang co vach grip o giua va nut
	 * mui ten xuong o goc phai.
	 *
	 * <p>THU GON: ca cua so con mot vien thuoc 64x48dp. Nut o goc bi an (64dp khong
	 * du cho ca mot nut 48dp lan cho de keo), vach grip doi thanh mui ten LEN, va
	 * cham vao chinh vien thuoc la mo lai (xem {@link #installDrag}). Nen cua so
	 * doi sang vien thuoc bo tron het va de tay cam bo di - de nguyen thi goc vuong
	 * phia duoi cua de tay cam chia vien thuoc lam hai.
	 */
	private void applyCollapsed(boolean animate) {
		if( this.body != null ) {
			this.body.setVisibility(this.collapsed ? GONE : VISIBLE);
		}
		// BAY 41/T59: `setBackgroundResource` voi DUNG cai id dang co la mot lenh
		// RONG, nen phai go nen cu ra truoc - cung ly do nhu `buildContent`.
		this.setBackground(null);
		this.setBackgroundResource(this.collapsed
				? R.drawable.compose_pill_bg : R.drawable.compose_window_bg);
		if( this.handle != null ) {
			this.handle.setBackground(null);
			if(!this.collapsed ) {
				this.handle.setBackgroundResource(R.drawable.compose_handle_bg);
			}
			this.handle.setContentDescription(this.getResources().getString(this.collapsed
					? R.string.compose_window_show : R.string.compose_window_drag));
			TooltipCompat.setTooltipText(this.handle, this.handle.getContentDescription());
		}
		if( this.grip != null ) {
			ViewGroup.LayoutParams params = this.grip.getLayoutParams();
			params.width = this.dp(this.collapsed ? GRIP_COLLAPSED_SIZE_DP : GRIP_WIDTH_DP);
			params.height = this.dp(this.collapsed ? GRIP_COLLAPSED_SIZE_DP : GRIP_HEIGHT_DP);
			this.grip.setLayoutParams(params);
			// T79: luc THU GON hien CAY VIET, khong phai mui ten len. Cay viet
			// la icon cua `action_tab_keyboard_toggle` tren thanh cong cu
			// (`menu_main.xml`, `@drawable/cg_pen`) - va muc do CHINH LA nut
			// mo/dong cua so soan nhac nay. Hai duong vao cung mot thu thi phai
			// nhin giong nhau: nhin la biet cham vao duoc.
			//
			// Nut thu gon o mep phai luc cua so DANG MO van la `cg_arrow_line_down`
			// - "thu xuong" la viec khac, khong doi.
			this.grip.setImageResource(this.collapsed
					? R.drawable.cg_pen : R.drawable.compose_handle_grip);
		}
		if( this.toggleButton != null ) {
			this.toggleButton.setVisibility(this.collapsed ? GONE : VISIBLE);
		}
		if( this.tabRow != null ) {
			// T79: cum the song trong thanh tay cam, nen luc thu gon no phai bien
			// mat y nhu nut o goc - vien thuoc 64dp khong du cho cho no, va de lai
			// thi cham vao the se an mat duong "cham vien thuoc de mo lai" cua T78.
			this.tabRow.setVisibility(this.collapsed ? GONE : VISIBLE);
		}
		if( animate ) {
			// Cua so vua doi kich co -> ti le vi tri phai duoc dan lai, neu khong
			// thi luc thu vao no nhay di mot doan.
			this.requestLayout();
		}
	}

	// ------------------------------------------------------------------- nut

	private void installKeys() {
		TGContext context = TGApplicationUtil.findContext(this);

		for(int digit = 0; digit <= 9; digit ++) {
			View key = this.findViewById(this.digitId(digit));
			if( key == null ) {
				continue;
			}
			key.setOnClickListener(new TGActionProcessorListener(context,
					TGSetNoteFretNumberAction.getActionName(digit)));
			String name = this.getResources().getString(R.string.compose_key_fret, digit);
			key.setContentDescription(name);
			TooltipCompat.setTooltipText(key, name);
		}

		this.bindKey(R.id.compose_key_rest, TGInsertRestBeatAction.NAME);
		this.bindKey(R.id.compose_key_delete, TGDeleteNoteOrRestAction.NAME);
		// Hai mui ten trai/phai la thu DUY NHAT con lai cua ban phim dieu huong
		// cu. Khong bo duoc: tu T69 cham len ban nhac la DAT NOT, nen khong con
		// cach nao nhich con tro mot phach ma khong de lai mot not.
		this.bindKey(R.id.compose_key_left, TGGoLeftAction.NAME);
		this.bindKey(R.id.compose_key_right, TGGoRightAction.NAME);

		if( this.toggleButton != null ) {
			this.toggleButton.setOnClickListener(new View.OnClickListener() {
				public void onClick(View view) {
					TGComposeWindowView.this.toggleVisibility();
				}
			});
		}
	}

	private void bindKey(int id, String actionName) {
		View key = this.findViewById(id);
		if( key == null ) {
			return;
		}
		key.setOnClickListener(new TGActionProcessorListener(
				TGApplicationUtil.findContext(this), actionName));
	}

	/**
	 * T78 - CHU HIEN THUONG TRUC duoi icon. Cong tac "Hien chu duoi icon" da bo
	 * han: chu du an chot "de hien chu duoc roi, them cai cong tac chi dai dong".
	 *
	 * <p>Nhan giu mot nut thi VAN hien ten day du ({@link TooltipCompat}, co san
	 * cua he dieu hanh) - giu lai co y: chu duoi icon chi 10sp va phai ngan, con
	 * nhan giu la cho de giai thich dai hon, va bai huong dan nguoi moi (T76) se
	 * dung lai duong do.
	 */
	private void applyLabels() {
		for(int[] entry : LABELLED_KEYS) {
			View view = this.findViewById(entry[0]);
			if(!(view instanceof Button) ) {
				continue;
			}
			Button key = (Button) view;
			String name = this.getResources().getString(entry[1]);
			key.setText(name);
			key.setContentDescription(name);
			TooltipCompat.setTooltipText(key, name);
		}
	}

	// ------------------------------------------------------------------- the

	/**
	 * T79 - CO CHE THE. Hai the "So" / "Can dan" doi cho nhau phan duoi cua so;
	 * hang truong do nam TREN hang the va khong thuoc the nao.
	 */
	private void installTabs() {
		for(int index = 0; index < TABS.length; index ++) {
			View view = this.findViewById(TABS[index][0]);
			if( view == null ) {
				continue;
			}
			final int target = index;
			view.setOnClickListener(new View.OnClickListener() {
				public void onClick(View clicked) {
					TGComposeWindowView.this.selectTab(target);
				}
			});
		}
	}

	/**
	 * Mot gia tri prefs la the co that? Loc o DUY NHAT mot cho de them the thu
	 * tu khong phai di sua hai chuoi `?:` long nhau o hai ham khac nhau - ban
	 * truoc T80 viet `(saved == TAB_NECK ? TAB_NECK : TAB_DIGITS)` o ca
	 * `loadState` va `selectTab`, nen the thu ba se bi lang le quy ve the So.
	 */
	private boolean isKnownTab(int value) {
		return (value >= 0 && value < TABS.length);
	}

	public void selectTab(int target) {
		int wanted = (this.isKnownTab(target) ? target : TAB_DIGITS);
		if( wanted == this.tab ) {
			return;
		}
		this.tab = wanted;
		TGViewOptionsPrefs.save(this.getContext(), KEY_TAB, this.tab);
		this.applyTab();
		// Hai the cao khac nhau -> cua so doi co -> ti le vi tri phai dan lai,
		// neu khong thi cua so nhay mot doan moi lan doi the.
		this.requestLayout();
	}

	/**
	 * Dat ten the, mau the, va cho mat nao hien.
	 *
	 * <p><b>Mau dat luc chay chu khong o XML</b> - BAY 41 / T59: app khai
	 * {@code uiMode} trong {@code configChanges} nen doi sang/toi khong dung lai
	 * Activity, ma mau khai trong XML chi duoc tra MOT lan luc thoi layout. Ham
	 * nay duoc goi tu {@link #buildContent}, nen moi lan ca cum bi thoi lai la
	 * mau the cung duoc doc lai.
	 *
	 * <p>Dung {@code setBackgroundColor} chu khong {@code setBackgroundResource}:
	 * dat lai DUNG cai id dang co la mot lenh RONG (xem {@link #applyCollapsed}),
	 * con mot gia tri mau that thi luon duoc ap.
	 */
	private void applyTab() {
		this.applyTabChrome();
		this.applyTabPanes();
	}

	/**
	 * HINH DANG cua hang the - <b>TACH RIENG CO Y, dang CHO DAC TA MOI.</b>
	 *
	 * <p>Chu du an da xem ban dau tien va BAC bo cuc nay, nguyen van: <i>"may cai
	 * 'so' 'can dan' nay no la nut bam it thao tac nhat nen thu hep de cho cac
	 * thu can thiet hon the hien. va button hinh nhu dang tan dung lai nhi khong
	 * phu hop."</i> Hai loi:
	 * <ul>
	 * <li>Hang the cao 48dp bang hang truong do, trong khi doi the la thao tac IT
	 *     dung nhat trong cua so - no an mat cho cua thu duoc bam nhieu.
	 * <li>Dung lai kieu nut vien thuoc nen dac mau chinh, nen the "Can dan" trong
	 *     nhu nut quan trong nhat man hinh - sai trong so thi giac.
	 * </ul>
	 *
	 * <p>Nen moi thu THUOC VE HINH DANG nam gon o ba cho: ham nay, style
	 * {@code TGComposeTab}, va khoi {@code compose_tab_row} trong layout. Logic
	 * doi the ({@link #selectTab} va {@link #applyTabPanes}) KHONG dung toi cai
	 * nao trong so do - thay ca ba cho tren la doi duoc hinh dang ma khong dong
	 * vao duong doi the.
	 *
	 * <p><b>Mau dat luc chay chu khong o XML</b> - BAY 41 / T59: app khai
	 * {@code uiMode} trong {@code configChanges} nen doi sang/toi khong dung lai
	 * Activity, ma mau trong XML chi duoc tra MOT lan luc thoi layout. Ham nay
	 * duoc goi tu {@link #buildContent}, nen moi lan ca cum bi thoi lai la mau
	 * the cung duoc doc lai.
	 *
	 * <p>Dung {@code setBackgroundColor} chu khong {@code setBackgroundResource}:
	 * dat lai DUNG cai id dang co la mot lenh RONG (xem {@link #applyCollapsed}),
	 * con mot gia tri mau that thi luon duoc ap.
	 */
	private void applyTabChrome() {
		int inkIdle = this.themeColor(
			com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFF606060);
		int inkActive = this.themeColor(
			com.google.android.material.R.attr.colorPrimary, 0xFF8B2635);

		for(int index = 0; index < TABS.length; index ++) {
			View tab = this.findViewById(TABS[index][0]);
			View text = this.findViewById(TABS[index][1]);
			View underline = this.findViewById(TABS[index][2]);
			boolean active = (index == this.tab);
			String name = this.getResources().getString(TABS[index][3]);

			if( text instanceof TextView ) {
				TextView label = (TextView) text;
				label.setText(name);
				label.setTextColor(active ? inkActive : inkIdle);
				label.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
			}
			if( underline != null ) {
				// Gach duoi LUON chiem cho (INVISIBLE chu khong GONE): GONE thi
				// chu nhay len xuong 5dp moi lan doi the.
				underline.setVisibility(active ? VISIBLE : INVISIBLE);
				underline.setBackgroundColor(inkActive);
			}
			if( tab != null ) {
				tab.setContentDescription(name);
				TooltipCompat.setTooltipText(tab, name);
				// Doc man hinh phai biet the nao dang mo: phan biet bang MAU va
				// mot gach duoi thi nguoi khiem thi khong thay duoc gi.
				tab.setSelected(active);
			}
		}
	}

	/**
	 * LOGIC doi the: mat nao hien. Khong cham vao mot mau nao - xem
	 * {@link #applyTabChrome} de biet vi sao tach doi.
	 */
	private void applyTabPanes() {
		if( this.digitsPane != null ) {
			this.digitsPane.setVisibility(this.tab == TAB_DIGITS ? VISIBLE : GONE);
		}
		if( this.toolsPane != null ) {
			this.toolsPane.setVisibility(this.tab == TAB_TOOLS ? VISIBLE : GONE);
		}
		if( this.neckPane != null ) {
			this.neckPane.setVisibility(this.tab == TAB_NECK ? VISIBLE : GONE);
			if( this.tab == TAB_NECK ) {
				// Vao the Can dan la luc phai doc lai track: so day, cach len
				// day va ngan cao nhat co the da doi tu luc the nay bi an.
				this.neckPane.refreshFromCaret();
			}
		}
	}

	private int themeColor(int attr, int fallback) {
		TypedArray values = this.getContext().getTheme().obtainStyledAttributes(new int[] { attr });
		try {
			return values.getColor(0, fallback);
		} finally {
			values.recycle();
		}
	}

	private int digitId(int digit) {
		switch(digit) {
		case 0: return R.id.compose_key_0;
		case 1: return R.id.compose_key_1;
		case 2: return R.id.compose_key_2;
		case 3: return R.id.compose_key_3;
		case 4: return R.id.compose_key_4;
		case 5: return R.id.compose_key_5;
		case 6: return R.id.compose_key_6;
		case 7: return R.id.compose_key_7;
		case 8: return R.id.compose_key_8;
		default: return R.id.compose_key_9;
		}
	}

	// ----------------------------------------------------------------- mau

	/**
	 * T59 / BAY 41 - doi che do sang/toi KHONG dung lai Activity (manifest khai
	 * {@code uiMode}), ma mau trong XML chi duoc tra MOT lan luc thoi layout.
	 *
	 * <p>Thoi lai CA CUM chu khong di dat lai tung mau: nen cua so, de thanh tay
	 * cam, mau chu cua 14 phim, mau hinh ve cua 4 icon va vach phan cach deu la
	 * {@code ?attr/...}. Dat tay tung cai la mot danh sach thu hai, va no se lech
	 * khoi XML ngay lan them nut tiep theo. Day cung la duong ma ban phim so cu
	 * dung - duong da duoc chay thu nhieu.
	 *
	 * <p>Da nhin thay that tren may: truoc khi co ham nay, bat che do toi thi
	 * nen cua so van la kem sang trong khi hang truong do (tu ve bang Canvas,
	 * doc mau LUC VE) da chuyen sang muc trang - bay hinh not gan nhu bien mat.
	 */
	public void reloadThemeColors() {
		this.removeAllViews();
		this.buildContent();
		this.requestLayout();
	}

	/** T79 - chuyen tiep cho can dan khi tuy chon ten not vua doi. */
	public void reloadNeckOptions() {
		if( this.neckPane != null ) {
			this.neckPane.reloadOptions();
		}
	}
}
