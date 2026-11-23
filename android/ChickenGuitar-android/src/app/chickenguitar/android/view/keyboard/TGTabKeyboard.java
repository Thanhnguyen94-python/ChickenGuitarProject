package app.chickenguitar.android.view.keyboard;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import app.chickenguitar.android.R;
import app.chickenguitar.android.mode.TGAppMode;
import app.chickenguitar.android.mode.TGModeListener;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.android.action.impl.caret.TGGoDownAction;
import app.chickenguitar.android.action.impl.caret.TGGoLeftAction;
import app.chickenguitar.android.action.impl.caret.TGGoRightAction;
import app.chickenguitar.android.action.impl.caret.TGGoUpAction;
import app.chickenguitar.android.action.impl.gui.TGOpenMenuAction;
import app.chickenguitar.android.action.impl.transport.TGTransportPlayAction;
import app.chickenguitar.android.action.impl.view.TGShowSmartMenuAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.menu.controller.TGMenuController;
import app.chickenguitar.android.menu.controller.impl.contextual.TGDurationMenu;
import app.chickenguitar.android.util.ViewExtensionsKt;
import app.chickenguitar.editor.action.duration.TGDecrementDurationAction;
import app.chickenguitar.editor.action.duration.TGIncrementDurationAction;
import app.chickenguitar.editor.action.note.TGDeleteNoteOrRestAction;
import app.chickenguitar.editor.action.note.TGInsertRestBeatAction;
import app.chickenguitar.editor.action.note.TGSetNoteFretNumberAction;
import app.chickenguitar.util.TGContext;

public class TGTabKeyboard extends FrameLayout implements TGModeListener {

	private static final String PREF_NAME = "tg_keyboard_prefs";
	private static final String KEY_IS_MODERN = "is_modern_layout";

	public TGTabKeyboard(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	@Override
	public void onFinishInflate() {
		this.inflateInnerLayout();
		this.attachView();
		this.addListeners();
		super.onFinishInflate();
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		// Ban phim so la cong cu SOAN. Che do Xem/Phat thi khong de no chiem mot
		// phan ba man hinh de bam vao khong an gi (T24).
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

	/**
	 * Vao Soan thi ban phim truot len, ra thi truot xuong - cung mot hieu ung
	 * voi {@link #toggleVisibility()} de nguoi dung thay no DI DAU chu khong
	 * thay no bien mat.
	 */
	private void applyMode(TGAppMode mode) {
		boolean editable = (mode != null && mode.isEditable());
		if( editable == (this.getVisibility() == VISIBLE) ) {
			return;
		}
		if( this.getHeight() == 0 ) {
			// Chua do xong kich thuoc (luc vua gan vao cua so) -> chua truot duoc
			// di dau ca, dat thang trang thai.
			this.setVisibility(editable ? VISIBLE : GONE);
			return;
		}
		this.toggleVisibility();
	}

	private TGModeManager findModeManager() {
		TGContext context = this.findContext();
		return (context != null ? TGModeManager.getInstance(context) : null);
	}

	public void attachView() {
		TGTabKeyboardController.getInstance(TGApplicationUtil.findContext(this)).setView(this);
	}

	/**
	 * Tự động kiểm tra SharedPreferences để nạp đúng giao diện người dùng chọn
	 */
	private void inflateInnerLayout() {
		SharedPreferences prefs = getContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
		boolean isModern = prefs.getBoolean(KEY_IS_MODERN, false);
		int layoutRes = isModern ? R.layout.view_tab_keyboard_modern : R.layout.view_tab_keyboard_classic;
		LayoutInflater.from(getContext()).inflate(layoutRes, this, true);
	}

	/**
	 * Logic chuyển đổi bàn phím mượt mà và lưu lại cấu hình
	 */
	public void switchLayout() {
		SharedPreferences prefs = getContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
		boolean isModern = prefs.getBoolean(KEY_IS_MODERN, false);
		prefs.edit().putBoolean(KEY_IS_MODERN, !isModern).apply();

		// Làm sạch view cũ, nạp view mới và bind lại sự kiện
		this.removeAllViews();
		this.inflateInnerLayout();
		this.addListeners();
	}

	/**
	 * T59 - thoi lai ban phim de no lay bo mau cua che do moi.
	 *
	 * Moi phim la mot {@code ImageButton} lay mau hinh ve tu
	 * {@code app:tint="?attr/colorOnSurface"} / {@code ?attr/colorSecondary}.
	 * Mau trong XML chi duoc tra MOT lan luc thoi layout, ma Activity khong bi
	 * dung lai khi doi che do sang/toi, nen khong co ai thoi lai thi o che do toi
	 * ban phim la 12 con so MAU MUC DEN nam tren 12 phim MAU GO TOI - do duoc
	 * 1,3:1, gan nhu khong nhin thay. Da nhin thay that bang anh chup o T59.
	 *
	 * Dung dung ba buoc cua {@link #switchLayout()} - duong do nguoi dung van
	 * chay moi lan doi kieu ban phim, nen no la duong da duoc chay thu nhieu.
	 */
	public void reloadThemeColors() {
		this.removeAllViews();
		this.inflateInnerLayout();
		this.addListeners();
	}

	public void addListeners() {
		TGContext context = this.findContext();
		View btn0 = findViewById(R.id.tab_kb_button_number_0);
		btn0.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(0)));
		ViewExtensionsKt.addClickEffect(btn0);

		View btn1 = findViewById(R.id.tab_kb_button_number_1);
		btn1.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(1)));
		ViewExtensionsKt.addClickEffect(btn1);

		View btn2 = findViewById(R.id.tab_kb_button_number_2);
		btn2.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(2)));
		ViewExtensionsKt.addClickEffect(btn2);

		View btn3 = findViewById(R.id.tab_kb_button_number_3);
		btn3.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(3)));
		ViewExtensionsKt.addClickEffect(btn3);

		View btn4 = findViewById(R.id.tab_kb_button_number_4);
		btn4.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(4)));
		ViewExtensionsKt.addClickEffect(btn4);

		View btn5 = findViewById(R.id.tab_kb_button_number_5);
		btn5.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(5)));
		ViewExtensionsKt.addClickEffect(btn5);

		View btn6 = findViewById(R.id.tab_kb_button_number_6);
		btn6.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(6)));
		ViewExtensionsKt.addClickEffect(btn6);

		View btn7 = findViewById(R.id.tab_kb_button_number_7);
		btn7.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(7)));
		ViewExtensionsKt.addClickEffect(btn7);

		View btn8 = findViewById(R.id.tab_kb_button_number_8);
		btn8.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(8)));
		ViewExtensionsKt.addClickEffect(btn8);

		View btn9 = findViewById(R.id.tab_kb_button_number_9);
		btn9.setOnClickListener(new TGActionProcessorListener(context, TGSetNoteFretNumberAction.getActionName(9)));
		ViewExtensionsKt.addClickEffect(btn9);

		View insertBtn = findViewById(R.id.tab_kb_button_insert);
		insertBtn.setOnClickListener(new TGActionProcessorListener(context, TGInsertRestBeatAction.NAME));
		ViewExtensionsKt.addClickEffect(insertBtn);

		View deleteBtn = findViewById(R.id.tab_kb_button_delete);
		deleteBtn.setOnClickListener(new TGActionProcessorListener(context, TGDeleteNoteOrRestAction.NAME));
		ViewExtensionsKt.addClickEffect(deleteBtn);

		View upBtn = findViewById(R.id.tab_kb_button_up);
		upBtn.setOnClickListener(new TGActionProcessorListener(context, TGGoUpAction.NAME));
		ViewExtensionsKt.addClickEffect(upBtn);

		View downBtn = findViewById(R.id.tab_kb_button_down);
		downBtn.setOnClickListener(new TGActionProcessorListener(context, TGGoDownAction.NAME));
		ViewExtensionsKt.addClickEffect(downBtn);

		View leftBtn = findViewById(R.id.tab_kb_button_left);
		leftBtn.setOnClickListener(new TGActionProcessorListener(context, TGGoLeftAction.NAME));
		ViewExtensionsKt.addClickEffect(leftBtn);

		View rightBtn = findViewById(R.id.tab_kb_button_right);
		rightBtn.setOnClickListener(new TGActionProcessorListener(context, TGGoRightAction.NAME));
		ViewExtensionsKt.addClickEffect(rightBtn);

		View incrementBtn = findViewById(R.id.tab_kb_button_increment_duration);
		incrementBtn.setOnClickListener(new TGActionProcessorListener(context, TGIncrementDurationAction.NAME));
		ViewExtensionsKt.addClickEffect(incrementBtn);

		View decrementBtn = findViewById(R.id.tab_kb_button_decrement_duration);
		decrementBtn.setOnClickListener(new TGActionProcessorListener(context, TGDecrementDurationAction.NAME));
		ViewExtensionsKt.addClickEffect(decrementBtn);

		// ĐÈ LÊN NÚT LOGO: Chức năng chuyển đổi kiểu bàn phím song song
		View toggleBtn = findViewById(R.id.tab_kb_button_set_duration);
		if (toggleBtn != null) {
			toggleBtn.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					switchLayout();
				}
			});
			ViewExtensionsKt.addClickEffect(toggleBtn);
		}

		View selectBtn = findViewById(R.id.tab_kb_button_select);
		selectBtn.setOnClickListener(new TGActionProcessorListener(context, TGTransportPlayAction.NAME));
		ViewExtensionsKt.addClickEffect(selectBtn);
	}

	public TGActionProcessorListener createContextMenuActionListener(TGMenuController controller) {
		TGActionProcessorListener tgActionProcessor = new TGActionProcessorListener(this.findContext(), TGOpenMenuAction.NAME);
		tgActionProcessor.setAttribute(TGOpenMenuAction.ATTRIBUTE_MENU_CONTROLLER, controller);
		tgActionProcessor.setAttribute(TGOpenMenuAction.ATTRIBUTE_MENU_ACTIVITY, this.findActivity());
		return tgActionProcessor;
	}

	public void toggleVisibility() {
		this.clearAnimation();
		if( this.getVisibility() == VISIBLE ) {
			this.animate().setDuration(300).translationY(this.getHeight()).setListener(new AnimatorListenerAdapter() {
				public void onAnimationEnd(Animator animation) {
					super.onAnimationEnd(animation);
					TGTabKeyboard.this.clearAnimation();
					TGTabKeyboard.this.setVisibility(GONE);
				}
			});
		} else {
			this.setVisibility(VISIBLE);
			this.animate().setDuration(300).translationY(0f).setListener(new AnimatorListenerAdapter() {
				public void onAnimationEnd(Animator animation) {
					super.onAnimationEnd(animation);
					TGTabKeyboard.this.clearAnimation();
				}
			});
		}
	}

	private TGActivity findActivity() {
		return (TGActivity) getContext();
	}

	private TGContext findContext() {
		return TGApplicationUtil.findContext(this);
	}
}