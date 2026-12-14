package app.chickenguitar.android.view.tablature;

import android.content.Context;
import android.content.res.TypedArray;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.widget.TooltipCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.listener.gui.TGHideSoftInputListener;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.track.TGSetTrackLyricsAction;
import app.chickenguitar.graphics.control.TGBeatImpl;
import app.chickenguitar.graphics.control.TGLyricImpl;
import app.chickenguitar.graphics.control.TGMeasureImpl;
import app.chickenguitar.graphics.control.TGTrackImpl;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGLyric;

/**
 * THANH GO LOI - go loi bai hat ngay tren ban nhac (T124, QD5 phuong an B).
 *
 * <h3>Mot o nhap chu THAT, khong bat phim</h3>
 * Day la rang buoc ep cung ca thiet ke. Bo go Telex/VNI phai duoc quyen SUA LAI
 * chu vua go ({@code mai} + {@code x} -> {@code mãi}), ma quyen do chi co khi bo
 * go giu duoc {@code InputConnection} cua mot {@link EditText} that. Nen:
 * <ul>
 * <li>KHONG {@code onKeyDown} / {@code setOnKeyListener} /
 *     {@code dispatchKeyEvent} o bat ky dau trong lop nay;
 * <li>dau cach bat o tang VAN BAN ({@link TextWatcher}), tuc la sau khi bo go da
 *     chot chu - khong phai o tang phim.
 * </ul>
 * {@code setOnEditorActionListener} ben duoi KHONG pha luat do: no la su kien
 * "lenh cua ban phim" (Done/Next), khong di qua duong chu, va khong mot ky tu
 * nao bi no nuot.
 *
 * <h3>Vi sao la mot View trong {@code view_main.xml} chu khong phai PopupWindow</h3>
 * Hai ly do do duoc trong chinh du an:
 * <ul>
 * <li>{@code TGSelectionToolbarView} va {@code TGPlayDeckView} deu la con cua
 *     {@code main_body} va deu tu dich bang {@code translation}. Lam giong het
 *     nghia la {@code TGSongView.getLyricBarInset()} hoi duoc "bi che bao nhieu
 *     pixel" bang DUNG phep tinh cua T55, khong sinh co che thu hai.
 * <li>Mot {@code PopupWindow} la mot cua so khac: no co
 *     {@code InputConnection} rieng va la cho de de sinh ra loi mat dau nhat.
 * </ul>
 *
 * <h3>Bam tren mep ban phim bang WindowInsets, khong bang adjustResize</h3>
 * App nham targetSdk 36 nen he dieu hanh BAT BUOC ve tran vien, va
 * {@code TGActivity} tu dem inset cho {@code content_frame} (chi
 * {@code systemBars}, khong co {@code ime}). Nen thanh nay tu hoi inset cua ban
 * phim va tu nang minh len bang {@code translationY}. Phan nang = {@code ime} -
 * {@code systemBars}, vi {@code content_frame} da duoc dem san phan thanh dieu
 * huong.
 *
 * <p>Tren may API 24-29 thi {@code WindowInsetsCompat.Type.ime()} chi co so lieu
 * khi cua so o che do {@code ADJUST_RESIZE}, nen {@link #start} dat che do do va
 * {@link #stop} tra lai nguyen trang.
 *
 * <h3>O trong giua bai duoc giu bang MOT TU RONG</h3>
 * {@code TGLyric.getLyricBeats()} cat chuoi loi bang dau cach, nen hai dau cach
 * lien nhau sinh ra mot tu rong - va {@code TGMeasureImpl.getLyricsByBeat()} da
 * bo qua tu rong san. Giu cho bang dung co che do: khong them ky tu la nao vao
 * tep, khong doi dinh dang, va hop thoai Loi nhac cu doc ra y het.
 */
public class TGLyricBarView extends LinearLayout {

	/** Chan vong lap cua {@link #advance()} - xem ghi chu o do. */
	private static final int MAX_ADVANCE_STEPS = 512;

	private static final float PAD_DP = 8f;
	private static final float MIN_TOUCH_DP = 48f;

	private TextView position;
	private EditText input;
	private TextView done;

	private TGSongViewController controller;
	private boolean active;

	/** Dang tu dat chu vao o nhap -> {@link TextWatcher} phai dung im. */
	private boolean reloading;

	/** Not dang hien tren o nhap, de {@link #syncTo} biet luc nao can nap lai. */
	private int shownMeasure = -1;
	private long shownBeatStart = -1;

	private int imeLift;
	private int previousSoftInputMode = -1;
	private OnBackPressedCallback backCallback;

	private final Runnable reloadTask = new Runnable() {
		public void run() {
			reload();
		}
	};

	public TGLyricBarView(Context context) {
		super(context);
		this.initialize();
	}

	public TGLyricBarView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.initialize();
	}

	private void initialize() {
		this.setOrientation(HORIZONTAL);
		this.setGravity(Gravity.CENTER_VERTICAL);
		int pad = this.dp(PAD_DP);
		this.setPadding(pad, pad, pad, pad);
		this.setVisibility(View.GONE);
		this.setClickable(true);
		this.setBackgroundColor(this.themeColor(
			com.google.android.material.R.attr.colorSurface, 0xFF1C2024));
		this.setElevation(this.dp(8f));

		int ink = this.themeColor(
			com.google.android.material.R.attr.colorOnSurface, 0xFF202020);
		int inkHint = this.themeColor(
			com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFF606060);

		this.position = new TextView(this.getContext());
		this.position.setTextColor(inkHint);
		this.position.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
		this.position.setMaxLines(2);
		this.position.setLayoutParams(new LayoutParams(
			LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
		this.addView(this.position);

		this.input = new EditText(this.getContext());
		this.input.setSingleLine(true);
		// Khong dat NO_SUGGESTIONS / NO_PERSONALIZED_LEARNING: vai bo go Viet tat
		// han phan dat dau khi bi noi "dung goi y", va luc do chu ra khong dau.
		this.input.setInputType(InputType.TYPE_CLASS_TEXT);
		this.input.setImeOptions(EditorInfo.IME_ACTION_NEXT | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
		this.input.setTextColor(ink);
		this.input.setHintTextColor(inkHint);
		this.input.setHint(R.string.lyric_bar_hint);
		this.input.setMinHeight(this.dp(MIN_TOUCH_DP));
		LayoutParams inputParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
		inputParams.leftMargin = pad;
		inputParams.rightMargin = pad;
		this.input.setLayoutParams(inputParams);
		this.addView(this.input);

		this.done = new TextView(this.getContext());
		this.done.setText(R.string.lyric_bar_done);
		this.done.setAllCaps(false);
		this.done.setTextColor(ink);
		this.done.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
		this.done.setGravity(Gravity.CENTER);
		this.done.setMinWidth(this.dp(MIN_TOUCH_DP));
		this.done.setMinHeight(this.dp(MIN_TOUCH_DP));
		this.done.setPadding(pad, 0, pad, 0);
		this.done.setBackgroundResource(this.themeAttrResId(
			androidx.appcompat.R.attr.selectableItemBackground));
		this.done.setContentDescription(this.getContext().getString(R.string.lyric_bar_done));
		TooltipCompat.setTooltipText(this.done, this.getContext().getString(R.string.lyric_bar_done));
		this.done.setOnClickListener(new OnClickListener() {
			public void onClick(View view) {
				stop();
			}
		});
		this.addView(this.done);

		this.input.addTextChangedListener(new TextWatcher() {
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
				// khong lam gi
			}

			public void onTextChanged(CharSequence s, int start, int before, int count) {
				// khong lam gi
			}

			public void afterTextChanged(Editable s) {
				onTextTyped(s);
			}
		});

		this.input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
			public boolean onEditorAction(TextView view, int actionId, android.view.KeyEvent event) {
				if( actionId == EditorInfo.IME_ACTION_NEXT || actionId == EditorInfo.IME_ACTION_DONE ) {
					commitAndAdvance(input.getText().toString(), "");
					return true;
				}
				return false;
			}
		});

		ViewCompat.setOnApplyWindowInsetsListener(this, new androidx.core.view.OnApplyWindowInsetsListener() {
			public WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat insets) {
				applyImeInset(insets);
				return insets;
			}
		});
	}

	// --------------------------------------------------------------- bat/tat

	public boolean isActive() {
		return this.active;
	}

	/**
	 * Vao che do go loi. Goi tu o "Go loi" cua {@code TGToolsPaneView}.
	 *
	 * <p>Hoi che do truoc: lenh ghi loi ({@code TGSetTrackLyricsAction}) co co
	 * "sua tai lieu" nen {@code TGModeEditGateInterceptor} chan no o che do
	 * Xem/Phat. Mo thanh go o do la mo mot thanh go duoc nhung khong ghi duoc gi.
	 */
	public void start(TGSongViewController controller) {
		if( controller == null ) {
			return;
		}
		TGModeManager modeManager = TGModeManager.getInstance(controller.getContext());
		if(!modeManager.canEdit() ) {
			modeManager.notifyEditBlocked();
			return;
		}
		this.controller = controller;
		this.active = true;
		this.shownMeasure = -1;
		this.shownBeatStart = -1;
		this.setVisibility(View.VISIBLE);
		this.registerBackCallback();
		this.applyResizeSoftInputMode();
		this.reload();
		this.input.requestFocus();
		InputMethodManager imm = (InputMethodManager)
			this.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		if( imm != null ) {
			imm.showSoftInput(this.input, InputMethodManager.SHOW_IMPLICIT);
		}
		ViewCompat.requestApplyInsets(this);
	}

	/**
	 * Ra khoi che do go loi.
	 *
	 * <p>GHI NOT CHU DANG DO truoc khi dong: nguoi dung go chu cuoi roi bam
	 * "Xong" (khong go dau cach) la chuyen thuong, mat chu do la mat du lieu.
	 */
	public void stop() {
		if(!this.active ) {
			return;
		}
		this.commit(this.input.getText().toString());
		this.active = false;
		this.setVisibility(View.GONE);
		this.setTranslationY(0f);
		this.imeLift = 0;
		if( this.backCallback != null ) {
			this.backCallback.setEnabled(false);
		}
		InputMethodManager imm = (InputMethodManager)
			this.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		if( imm != null ) {
			imm.hideSoftInputFromWindow(this.input.getWindowToken(), 0);
		}
		this.input.clearFocus();
		this.restoreSoftInputMode();
		if( this.controller != null ) {
			this.controller.redraw();
		}
	}

	/**
	 * Nut Quay lai cua MAY cung phai thoat che do.
	 *
	 * <p>Dang ky mot {@code OnBackPressedCallback} RIENG thay vi sua
	 * {@code TGActivity.syncBackPressedCallback}: callback cua
	 * {@code TGNavigationManager} chi bat khi con trang de quay ve, ma luc dang
	 * go loi thi khong co trang nao - bat nho vao do la bat nham. Callback dang
	 * ky sau thi duoc hoi truoc, nen thanh nay thang trong luc no bat.
	 */
	private void registerBackCallback() {
		if( this.backCallback == null ) {
			if(!(this.getContext() instanceof TGActivity) ) {
				return;
			}
			this.backCallback = new OnBackPressedCallback(false) {
				public void handleOnBackPressed() {
					stop();
				}
			};
			((TGActivity) this.getContext()).getOnBackPressedDispatcher()
				.addCallback((TGActivity) this.getContext(), this.backCallback);
		}
		this.backCallback.setEnabled(true);
	}

	private void applyResizeSoftInputMode() {
		if(!(this.getContext() instanceof TGActivity) ) {
			return;
		}
		android.view.Window window = ((TGActivity) this.getContext()).getWindow();
		if( window == null ) {
			return;
		}
		if( this.previousSoftInputMode < 0 ) {
			this.previousSoftInputMode = window.getAttributes().softInputMode;
		}
		window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
	}

	private void restoreSoftInputMode() {
		if(!(this.getContext() instanceof TGActivity) || this.previousSoftInputMode < 0 ) {
			return;
		}
		android.view.Window window = ((TGActivity) this.getContext()).getWindow();
		if( window != null ) {
			window.setSoftInputMode(this.previousSoftInputMode);
		}
		this.previousSoftInputMode = -1;
	}

	private void applyImeInset(WindowInsetsCompat insets) {
		int ime = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
		int bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
		int lift = Math.max(0, (ime - bars));
		if( lift != this.imeLift ) {
			this.imeLift = lift;
			this.setTranslationY(-lift);
			if( this.active && this.controller != null ) {
				// Phan ban nhac bi che vua doi -> gia tri cuon toi da va phep
				// "not dang chon co nhin thay khong" phai duoc tinh lai.
				this.controller.getCaret().setChanges(true);
				this.controller.redraw();
			}
		}
	}

	/**
	 * Bao nhieu pixel o DAY khung nhin dang bi thanh nay + ban phim che mat.
	 * {@code TGSongView.getLyricBarInset()} hoi ham nay - xem ghi chu o do.
	 */
	public float getObstructedHeight() {
		if(!this.active || this.getVisibility() != View.VISIBLE ) {
			return 0f;
		}
		return (this.getHeight() + this.imeLift);
	}

	// ------------------------------------------------------------ dong bo

	/**
	 * Con tro vua doi cho -> nap lai chu cua not moi.
	 *
	 * <p>Goi tu {@code TGSongView.onDraw} (y nhu {@code syncSelectionToolbar}):
	 * cu cham vao ban nhac, phim mui ten, hoan tac - moi duong deu lam con tro
	 * doi cho va deu di qua vong ve, nen day la cho duy nhat phai hoi.
	 *
	 * <p>Nap lai bang {@code post} chu khong lam ngay: dang trong luot VE cua mot
	 * view khac, doi chu cua o nhap o day la goi {@code requestLayout} giua luot
	 * ve.
	 */
	public void syncTo(TGSongViewController controller) {
		if(!this.active ) {
			return;
		}
		this.controller = controller;
		TGCaret caret = controller.getCaret();
		TGMeasureImpl measure = caret.getMeasure();
		TGBeatImpl beat = caret.getSelectedBeat();
		int measureNumber = (measure != null ? measure.getNumber() : -1);
		long beatStart = (beat != null ? beat.getStart() : -1);
		if( measureNumber == this.shownMeasure && beatStart == this.shownBeatStart ) {
			return;
		}
		this.shownMeasure = measureNumber;
		this.shownBeatStart = beatStart;
		this.removeCallbacks(this.reloadTask);
		this.post(this.reloadTask);
	}

	/** Dat chu cua not dang chon vao o nhap va cap nhat dong chi duong. */
	private void reload() {
		if(!this.active || this.controller == null ) {
			return;
		}
		TGCaret caret = this.controller.getCaret();
		TGMeasureImpl measure = caret.getMeasure();
		this.shownMeasure = (measure != null ? measure.getNumber() : -1);
		this.shownBeatStart = (caret.getSelectedBeat() != null ? caret.getSelectedBeat().getStart() : -1);

		int index = this.resolveWordIndex();
		if( index < 0 || measure == null ) {
			// KHONG goi setEnabled(false): tat o nhap la mat tieu diem, va mat
			// tieu diem la ban phim dong. Cham nham mot dau lang ma phai mo lai
			// ban phim bang tay thi ca che do go mat nghia. O nhap van song, chi
			// la {@link #commit} tu bo qua vi khong co o nao de ghi vao.
			this.position.setText(R.string.lyric_bar_no_slot);
			this.setInputText("");
			return;
		}
		int noteNumber = ((index - measure.getLyricBeatIndex()) + 1);
		this.position.setText(this.getContext().getString(
			R.string.lyric_bar_position, measure.getNumber(), noteNumber));
		this.setInputText(this.wordAt(index));
	}

	private void setInputText(String text) {
		this.reloading = true;
		try {
			this.input.setText(text);
			this.input.setSelection(text.length());
		} finally {
			this.reloading = false;
		}
	}

	// --------------------------------------------------------------- go chu

	/**
	 * DAU CACH = chot chu nay, nhay sang not that ke tiep.
	 *
	 * <p>Bat o day - tang VAN BAN - chu khong o tang phim, vi bo go Viet chi tra
	 * chu da co dau ra o tang nay. Xem ghi chu dau lop.
	 */
	private void onTextTyped(Editable editable) {
		if( this.reloading || !this.active ) {
			return;
		}
		String text = editable.toString();
		int separator = -1;
		for(int i = 0; i < text.length(); i ++) {
			char c = text.charAt(i);
			if( c == ' ' || c == '\n' || c == '\r' || c == '\t' ) {
				separator = i;
				break;
			}
		}
		if( separator < 0 ) {
			return;
		}
		this.commitAndAdvance(text.substring(0, separator), text.substring(separator + 1));
	}

	/**
	 * Ghi {@code word} vao not dang chon, roi dua con tro sang not that ke tiep.
	 *
	 * @param rest phan nguoi dung da go VUOT qua dau cach (go nhanh, hoac dan
	 *             mot doan) - no thuoc ve not ke tiep, khong duoc vut di.
	 */
	private void commitAndAdvance(String word, String rest) {
		this.commit(word);
		boolean moved = this.advance();
		if( moved ) {
			this.controller.redraw();
		}
		this.reload();
		if( rest.length() > 0 ) {
			this.setInputText(rest);
		}
	}

	/**
	 * Ghi mot chu vao dung o thu N cua chuoi loi CA BE.
	 *
	 * <p>Di dung duong cua hop thoai Loi nhac cu ({@code TGLyricsDialogController})
	 * - cung mot {@code TGSetTrackLyricsAction}, nen hoan tac, cap nhat giao dien
	 * va cong chan che do deu chay san, va hai duong ghi khong the lech nhau.
	 *
	 * <p>{@code ATTRIBUTE_BY_PASS} la BAT BUOC: {@code TGHideSoftInputListener}
	 * duoc gan lam post-execution listener cho MOI lenh
	 * ({@code TGActionAdapterManager:81}), nen khong co co nay thi moi dau cach
	 * lai dong ban phim mot lan.
	 */
	private void commit(String word) {
		if( this.controller == null ) {
			return;
		}
		TGCaret caret = this.controller.getCaret();
		TGTrackImpl track = caret.getTrack();
		if( track == null || !(track.getLyrics() instanceof TGLyricImpl) ) {
			return;
		}
		int index = this.resolveWordIndex();
		if( index < 0 ) {
			return;
		}
		TGLyric lyrics = track.getLyrics();
		String updated = replaceWord(lyrics.getLyrics(), index, word.trim());
		if( updated.equals(lyrics.getLyrics()) ) {
			return;
		}
		TGLyric newLyric = this.controller.getSongManager().getFactory().newLyric();
		newLyric.setLyrics(updated);
		newLyric.setFrom(lyrics.getFrom());

		TGActionProcessor processor = new TGActionProcessor(
			this.controller.getContext(), TGSetTrackLyricsAction.NAME);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
		processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_LYRIC, newLyric);
		processor.setAttribute(TGHideSoftInputListener.ATTRIBUTE_BY_PASS, Boolean.TRUE);
		processor.setOnFinish(new Runnable() {
			public void run() {
				post(new Runnable() {
					public void run() {
						if( controller != null ) {
							controller.getLayout().updateSong();
							controller.redraw();
						}
					}
				});
			}
		});
		processor.processOnCurrentThread();
	}

	/**
	 * Dua con tro sang NOT THAT ke tiep: bo qua dau lang, bo qua not bi noi -
	 * dung cai phep dem ma {@code TGMeasureImpl.getLyricsByBeat()} dung de rai
	 * chu, nen con tro va chu khong bao gio lech nhau.
	 *
	 * <p>KHONG di qua {@code TGGoRightAction}: lenh do THEM MOT O NHIP MOI khi
	 * con tro da o cuoi bai ({@code TGGoRightAction.java:22-29}). Go het chu
	 * cuoi cua bai hat ma bai nhac dai them mot o nhip trong la mot thu nguoi
	 * dung khong he yeu cau.
	 *
	 * <p>{@link #MAX_ADVANCE_STEPS}: {@code TGCaret.moveRight()} tra ve
	 * {@code true} ca khi no khong dich duoc gi (nhanh {@code selectedBeat ==
	 * null}), nen khong co chan thi mot bai toan dau lang se treo vong nay.
	 */
	private boolean advance() {
		if( this.controller == null ) {
			return false;
		}
		TGCaret caret = this.controller.getCaret();
		TGTrackImpl track = caret.getTrack();
		if( track == null || !(track.getLyrics() instanceof TGLyricImpl) ) {
			return false;
		}
		TGLyricImpl lyric = (TGLyricImpl) track.getLyrics();
		for(int step = 0; step < MAX_ADVANCE_STEPS; step ++) {
			if(!caret.moveRight() ) {
				return false;
			}
			TGBeatImpl beat = caret.getSelectedBeat();
			if( beat == null ) {
				return false;
			}
			if(!beat.isRestBeat() && !lyric.isTiedBeat(beat) ) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O thu may trong chuoi loi ca be la cua not dang chon.
	 *
	 * <p>{@code assignBeatIndexes} duoc goi lai ngay truoc khi doc: chi so do chi
	 * duoc {@code TGLayout} gan lai luc tinh bo cuc, ma con tro thi dich duoc ma
	 * khong lam bo cuc chay lai. Goi lai la mot luot O(so o nhip) voi DUNG phep
	 * dem cu, nen khong the lech voi luc ve.
	 *
	 * @return -1 khi not dang chon khong mang duoc chu (dau lang, not bi noi,
	 *         hoac o nhip nam truoc o nhip bat dau loi).
	 */
	private int resolveWordIndex() {
		if( this.controller == null ) {
			return -1;
		}
		TGCaret caret = this.controller.getCaret();
		TGTrackImpl track = caret.getTrack();
		TGMeasureImpl measure = caret.getMeasure();
		TGBeatImpl selected = caret.getSelectedBeat();
		if( track == null || measure == null || selected == null ) {
			return -1;
		}
		if(!(track.getLyrics() instanceof TGLyricImpl) ) {
			return -1;
		}
		TGLyricImpl lyric = (TGLyricImpl) track.getLyrics();
		lyric.assignBeatIndexes(track);
		int base = measure.getLyricBeatIndex();
		if( base < 0 ) {
			return -1;
		}
		int offset = 0;
		for(int i = 0; i < measure.countBeats(); i ++) {
			TGBeat beat = measure.getBeat(i);
			if(!(beat instanceof TGBeatImpl) ) {
				continue;
			}
			TGBeatImpl beatImpl = (TGBeatImpl) beat;
			boolean meaningful = (!beatImpl.isRestBeat() && !lyric.isTiedBeat(beatImpl));
			if( beatImpl.getStart() == selected.getStart() ) {
				return (meaningful ? (base + offset) : -1);
			}
			if( meaningful ) {
				offset ++;
			}
		}
		return -1;
	}

	private String wordAt(int index) {
		if( this.controller == null ) {
			return "";
		}
		TGTrackImpl track = this.controller.getCaret().getTrack();
		if( track == null || track.getLyrics() == null ) {
			return "";
		}
		String[] words = track.getLyrics().getLyricBeats();
		if( words == null || index < 0 || index >= words.length ) {
			return "";
		}
		return words[index].trim();
	}

	// ------------------------------------------------------- chuoi loi ca be

	/** Ky tu ngan cach tu, dung HET danh sach cua {@code TGLyric.getLyricBeats()}. */
	private static boolean isSeparator(char c) {
		return (c == ' ' || c == '\n' || c == '\r');
	}

	/**
	 * Thay tu thu {@code index} trong chuoi loi ca be, GIU NGUYEN moi ky tu ngan
	 * cach.
	 *
	 * <h3>Vi sao khong cat ra mang roi noi lai bang dau cach</h3>
	 * {@code getLyricBeats()} doi {@code \n} thanh dau cach TRUOC khi cat, nen
	 * noi lai bang dau cach se xoa sach moi dau xuong dong nguoi dung da go
	 * trong hop thoai Loi nhac - mot bai loi chep theo tung dong se bi dan thanh
	 * mot khoi. Nen o day di tren chuoi GOC va chi dong mot tu duy nhat.
	 *
	 * <h3>O trong giua bai</h3>
	 * {@code word} rong -> con lai hai ky tu ngan cach lien nhau, tuc la mot tu
	 * RONG. {@code getLyricsByBeat()} bo qua tu rong khi ve, nhung {@code split}
	 * van dem no, nen moi chu phia sau DUNG NGUYEN cho - dung cai hau qua so 4
	 * cua QD5.
	 *
	 * <h3>Go vuot cuoi chuoi</h3>
	 * Chuoi dang co {@code n} tu ma ghi vao o thu {@code index >= n}: dem
	 * {@code index - n + 1} dau cach roi moi ghi, de tu moi rot dung o thu
	 * {@code index}.
	 */
	static String replaceWord(String lyrics, int index, String word) {
		if( index < 0 ) {
			return lyrics;
		}
		StringBuilder out = new StringBuilder();
		int length = lyrics.length();
		int token = 0;
		int start = 0;
		boolean written = false;
		while(true) {
			int end = start;
			while(end < length && !isSeparator(lyrics.charAt(end)) ) {
				end ++;
			}
			if( token == index ) {
				out.append(word);
				written = true;
			} else {
				out.append(lyrics, start, end);
			}
			token ++;
			if( end >= length ) {
				break;
			}
			out.append(lyrics.charAt(end));
			start = (end + 1);
		}
		if(!written ) {
			for(int i = token; i <= index; i ++) {
				out.append(' ');
			}
			out.append(word);
		}
		return out.toString();
	}

	// ----------------------------------------------------------------- tien

	private int dp(float value) {
		return Math.round(value * this.getResources().getDisplayMetrics().density);
	}

	private int themeAttrResId(int attr) {
		TypedArray values = this.getContext().getTheme().obtainStyledAttributes(new int[] { attr });
		try {
			return values.getResourceId(0, 0);
		} finally {
			values.recycle();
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
}
