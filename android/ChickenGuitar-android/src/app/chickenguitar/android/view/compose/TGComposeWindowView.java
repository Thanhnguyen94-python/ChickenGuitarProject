package app.chickenguitar.android.view.compose;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import androidx.appcompat.widget.SwitchCompat;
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
 */
public class TGComposeWindowView extends FrameLayout implements TGModeListener {

	/** Vi tri cua so, theo ti le phan khung con trong (0..1). */
	private static final String KEY_POS_X = "compose_window_pos_x";
	private static final String KEY_POS_Y = "compose_window_pos_y";
	/** Dang thu lai con mot thanh tay cam? */
	private static final String KEY_COLLAPSED = "compose_window_collapsed";
	/** Hien chu duoi icon - cho nguoi moi (T76 se bat san cai nay). */
	private static final String KEY_SHOW_LABELS = "compose_show_labels";

	private static final float DEFAULT_POS_X = 0.5f;
	private static final float DEFAULT_POS_Y = 0.88f;

	/** Cac nut co ICON: {id nut, ten nut}. Day la cho duy nhat biet nut nao co ten. */
	private static final int[][] LABELLED_KEYS = new int[][] {
		{ R.id.compose_key_rest, R.string.compose_key_rest },
		{ R.id.compose_key_delete, R.string.compose_key_delete },
		{ R.id.compose_key_left, R.string.compose_key_left },
		{ R.id.compose_key_right, R.string.compose_key_right },
	};

	private View handle;
	private View body;
	private ImageButton toggleButton;
	private TGDurationRowView durationRow;
	private SwitchCompat labelSwitch;

	private float posX = DEFAULT_POS_X;
	private float posY = DEFAULT_POS_Y;
	private boolean collapsed;
	private boolean showLabels;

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
		this.setBackground(null);
		this.setBackgroundResource(R.drawable.compose_window_bg);
		LayoutInflater.from(this.getContext()).inflate(R.layout.view_compose_window_content, this, true);

		this.handle = this.findViewById(R.id.compose_handle);
		this.body = this.findViewById(R.id.compose_body);
		this.toggleButton = this.findViewById(R.id.compose_toggle);
		this.durationRow = this.findViewById(R.id.compose_duration_row);
		this.labelSwitch = this.findViewById(R.id.compose_show_labels);

		this.installDrag();
		this.installKeys();
		this.applyCollapsed(false);
		this.applyLabels();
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
		this.showLabels = TGViewOptionsPrefs.getBoolean(context, KEY_SHOW_LABELS, false);
	}

	private void savePosition() {
		Context context = this.getContext();
		TGViewOptionsPrefs.save(context, KEY_POS_X, this.posX);
		TGViewOptionsPrefs.save(context, KEY_POS_Y, this.posY);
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
	 * Nut an/hien. Thu lai thi chi con THANH TAY CAM - khong an han ca cua so:
	 * an han thi khong con cho nao de bam cho no hien lai ngoai trinh don, va
	 * nguoi dung cung mat luon cho da keo toi.
	 */
	public void toggleVisibility() {
		this.collapsed = !this.collapsed;
		TGViewOptionsPrefs.save(this.getContext(), KEY_COLLAPSED, this.collapsed);
		this.applyCollapsed(true);
	}

	private void applyCollapsed(boolean animate) {
		if( this.body != null ) {
			this.body.setVisibility(this.collapsed ? GONE : VISIBLE);
		}
		if( this.toggleButton != null ) {
			this.toggleButton.setImageResource(this.collapsed
					? R.drawable.cg_arrow_line_up : R.drawable.cg_arrow_line_down);
			this.toggleButton.setContentDescription(this.getResources().getString(
					this.collapsed ? R.string.compose_window_show : R.string.compose_window_hide));
			TooltipCompat.setTooltipText(this.toggleButton, this.toggleButton.getContentDescription());
		}
		if( animate ) {
			// Cua so vua doi chieu cao -> ti le vi tri phai duoc dan lai, neu
			// khong thi luc thu vao no nhay len mot doan.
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
		if( this.labelSwitch != null ) {
			this.labelSwitch.setChecked(this.showLabels);
			this.labelSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
				public void onCheckedChanged(CompoundButton button, boolean checked) {
					TGComposeWindowView.this.showLabels = checked;
					TGViewOptionsPrefs.save(TGComposeWindowView.this.getContext(),
							KEY_SHOW_LABELS, checked);
					TGComposeWindowView.this.applyLabels();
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
	 * ICON LA CHINH, chu an di. Nhan giu mot icon thi hien ten no - do la
	 * {@link TooltipCompat}, co san cua he dieu hanh. Cong tac "Hien chu duoi
	 * icon" la cho nguoi moi bat thuong truc (T76 se dung lai ca hai).
	 */
	private void applyLabels() {
		for(int[] entry : LABELLED_KEYS) {
			View view = this.findViewById(entry[0]);
			if(!(view instanceof Button) ) {
				continue;
			}
			Button key = (Button) view;
			String name = this.getResources().getString(entry[1]);
			key.setText(this.showLabels ? name : "");
			key.setContentDescription(name);
			TooltipCompat.setTooltipText(key, name);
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
}
