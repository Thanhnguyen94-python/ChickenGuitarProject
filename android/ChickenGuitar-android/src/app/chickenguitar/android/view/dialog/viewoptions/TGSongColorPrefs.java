package app.chickenguitar.android.view.dialog.viewoptions;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import app.chickenguitar.android.R;

/**
 * T46 - mau to nhac do NGUOI DUNG chon.
 *
 * <h3>Quyet dinh kien truc: MOI CHE DO MOT BO MAU RIENG</h3>
 * Cau hoi kho nhat cua T46 la "tuy chon cua nguoi dung song the nao cung voi
 * che do sang/toi". Da chon: <b>moi che do giu mot bo rieng, va luc chinh la
 * chinh cho CHE DO DANG HIEN</b>. Ba ly do, theo thu tu quan trong:
 *
 * <ol>
 * <li><b>Mot bo mau chung thi chac chan sinh ra chu toi tren nen toi.</b> Nguoi
 *     dung chon mau not la xanh navy #1F3A6E tren giay kem - dep. Mang nguyen
 *     mau do sang che do toi (giay go cam #2B2119) thi do duoc 1,4:1, tuc la
 *     <i>mat not</i>. Khong co phep bien doi nao chua duoc chuyen nay ma khong
 *     doi mau nguoi dung chon thanh mot mau khac - va khi da doi thi do khong
 *     con la lua chon cua ho nua.</li>
 * <li><b>Du lieu goc da la hai bo roi.</b> {@code colors.xml} va
 *     {@code values-night/colors.xml} von la hai bo mac dinh khac nhau (T45a).
 *     Lam tuy chon nguoi dung thanh mot bo duy nhat la bat no cheo ngang cai
 *     cau truc da co - roi phai sinh ra mot danh sach thu hai de doi chieu, dung
 *     loai loi cam ma CLAUDE.md canh.</li>
 * <li><b>Nguoi dung hieu duoc ngay.</b> Ho dang nhin to nhac toi, bam vao mot
 *     mon mau, to nhac toi doi ngay. Khong co loi giai thich nao can viet ra.</li>
 * </ol>
 *
 * Doi lai: ai dung ca hai che do phai chon mau hai lan. Day la gia phai tra, va
 * no re hon gia cua "doi che do xong mat chu".
 *
 * <h3>Khong the chon ra mau khong doc duoc</h3>
 * Bang mau chia theo VAI TRO ({@link #PALETTE_PAPER} / {@link #PALETTE_MARK}),
 * va ca hai bang duoc dinh nghia lai trong {@code values-night/}. Nen o che do
 * toi, bang "giay" chi co mon toi va bang "vet ve" chi co mon sang. Khong co
 * duong nao bam ra duoc chu toi tren nen toi.
 *
 * <h3>Luu o dau</h3>
 * Kho {@code app_prefs} qua {@link TGViewOptionsPrefs} - cung cho voi moi tuy
 * chon hien thi khac (phoi canh, bo giao dien vong chon, den roi). <b>KHONG</b>
 * dung {@code TGSharedPreferencesUtil} cua BAY 44: ham do la ten file cua
 * <i>trang Cai dat</i>, va {@code app_prefs} chua bao gio mang versionCode nen
 * no von da song qua moi lan cap nhat app.
 */
public final class TGSongColorPrefs {

	/** Bang mau GIAY (nen). */
	public static final int PALETTE_PAPER = 0;
	/** Bang mau VET VE (chu, not, dong ke, so o nhip). */
	public static final int PALETTE_MARK = 1;

	/**
	 * Khong co mau nao duoc chon de len mac dinh.
	 *
	 * Dung 0 (den hoan toan trong suot) lam dau: moi mau that duoc ghi vao day
	 * luon mang alpha 0xFF nen khong bao gio bang 0. Nho vay khong can mot khoa
	 * thu hai kieu "has_override" - mot khoa, khong co hai nguon de lech nhau.
	 */
	private static final int NO_OVERRIDE = 0;

	/**
	 * Mot doi tuong tren to nhac ma nguoi dung doi mau duoc.
	 *
	 * Day la danh sach DUY NHAT: hop thoai dung no de dung cac hang,
	 * {@code TGSongViewStyles} dung no de tra mau, nut "Tra ve mac dinh" dung no
	 * de xoa. Them mot doi tuong moi = them mot dong vao {@link #ITEMS}.
	 */
	public static final class Item {
		public final String key;
		@StringRes public final int labelRes;
		@ColorRes public final int defaultColorRes;
		public final int palette;

		private Item(String key, @StringRes int labelRes, @ColorRes int defaultColorRes, int palette) {
			this.key = key;
			this.labelRes = labelRes;
			this.defaultColorRes = defaultColorRes;
			this.palette = palette;
		}
	}

	/** To giay (nen ban nhac). */
	public static final Item PAPER =
		new Item("paper", R.string.song_color_paper, R.color.song_paper, PALETTE_PAPER);
	/** Not tren khuong nhac. */
	public static final Item SCORE_NOTE =
		new Item("score_note", R.string.song_color_score_note, R.color.song_score_note, PALETTE_MARK);
	/** So ngan tren tab. */
	public static final Item TAB_NOTE =
		new Item("tab_note", R.string.song_color_tab_note, R.color.song_tab_note, PALETTE_MARK);
	/** Dong ke khuong nhac / tab. */
	public static final Item LINE =
		new Item("line", R.string.song_color_line, R.color.song_line, PALETTE_MARK);
	/** Muc chung: loi bai hat, chu ghi chu, moi net ve khong co mau rieng. */
	public static final Item INK =
		new Item("ink", R.string.song_color_ink, R.color.song_ink, PALETTE_MARK);
	/** So thu tu o nhip. */
	public static final Item MEASURE_NUMBER =
		new Item("measure_number", R.string.song_color_measure_number, R.color.song_measure_number, PALETTE_MARK);

	/**
	 * Thu tu o day la thu tu hien tren hop thoai, va no la thu tu uu tien cua
	 * chu du an: GIAY va NOT truoc (hai thu nguoi dung muon doi nhat), roi dong
	 * ke, roi phan con lai.
	 *
	 * Tang ve goi TEN (PAPER, SCORE_NOTE...) chu <b>khong</b> goi theo chi so
	 * cua mang nay: doi thu tu hien tren hop thoai khong duoc phep doi mau cua
	 * doi tuong nao.
	 */
	public static final Item[] ITEMS = new Item[] {
		PAPER, SCORE_NOTE, TAB_NOTE, LINE, INK, MEASURE_NUMBER,
	};

	private static final int[] PAPER_SWATCHES = new int[] {
		R.color.song_sw_paper_1, R.color.song_sw_paper_2, R.color.song_sw_paper_3,
		R.color.song_sw_paper_4, R.color.song_sw_paper_5,
	};

	private static final int[] MARK_SWATCHES = new int[] {
		R.color.song_sw_mark_1, R.color.song_sw_mark_2, R.color.song_sw_mark_3,
		R.color.song_sw_mark_4, R.color.song_sw_mark_5,
	};

	private TGSongColorPrefs() {
	}

	/**
	 * Dang o che do toi khong - doc tu CHINH bo Resources da cap mau mac dinh.
	 *
	 * Khong hoi {@code AppCompatDelegate} hay mot co rieng nao: neu co nao do
	 * lech khoi bo Resources dang dung thi mau mac dinh se lay tu bo nay ma
	 * mau nguoi dung lai lay tu bo kia - dung loai loi cam.
	 */
	public static boolean isNightMode(Resources resources) {
		int mode = (resources.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK);
		return (mode == Configuration.UI_MODE_NIGHT_YES);
	}

	private static String prefKey(Item item, boolean night) {
		return ("song_color_" + item.key + (night ? "_dark" : "_light"));
	}

	/** Cac mon mau bam chon duoc cho mot doi tuong, theo che do dang hien. */
	public static int[] getSwatchColorRes(Item item) {
		return (item.palette == PALETTE_PAPER ? PAPER_SWATCHES : MARK_SWATCHES);
	}

	/** Mau mac dinh (tu colors.xml / values-night) cua doi tuong nay. */
	public static int getDefaultColor(Resources resources, Item item) {
		return resources.getColor(item.defaultColorRes, null);
	}

	/**
	 * Mau dang co hieu luc: nguoi dung chon neu co, khong thi mac dinh.
	 *
	 * Day la ham DUY NHAT ma tang ve goi den (xem
	 * {@code TGSongViewStyles.loadColors}).
	 */
	public static int getEffectiveColor(Context context, Resources resources, Item item) {
		int override = getOverride(context, resources, item);
		return (override != NO_OVERRIDE ? override : getDefaultColor(resources, item));
	}

	/** Mau nguoi dung da chon, hoac {@link #NO_OVERRIDE} neu chua chon gi. */
	public static int getOverride(Context context, Resources resources, Item item) {
		if( context == null ) {
			return NO_OVERRIDE;
		}
		return TGViewOptionsPrefs.getInt(context, prefKey(item, isNightMode(resources)), NO_OVERRIDE);
	}

	/** Co phai dang dung mau mac dinh khong (de hop thoai danh dau o "Mac dinh"). */
	public static boolean isDefault(Context context, Resources resources, Item item) {
		return (getOverride(context, resources, item) == NO_OVERRIDE);
	}

	/** Ghi lai lua chon cho CHE DO DANG HIEN. */
	public static void setColor(Context context, Resources resources, Item item, int argb) {
		// Luon ep alpha 0xFF: xem ghi chu o NO_OVERRIDE, va to nhac khong co
		// tang nao de mau nua trong suot dan vao.
		int opaque = (argb | 0xFF000000);
		TGViewOptionsPrefs.save(context, prefKey(item, isNightMode(resources)), opaque);
	}

	/** Bo lua chon cua mot doi tuong, tra no ve mau mac dinh. */
	public static void clear(Context context, Resources resources, Item item) {
		TGViewOptionsPrefs.save(context, prefKey(item, isNightMode(resources)), NO_OVERRIDE);
	}

	/**
	 * Tra TAT CA ve mac dinh - cho CHE DO DANG HIEN.
	 *
	 * Co y chi dong vao che do dang hien: ca hop thoai lam viec tren mot che do,
	 * mot cai nut tu tay voi sang che do kia la pha vo dung cai mo hinh ma nguoi
	 * dung vua hieu. Muon tra ve o che do kia thi doi che do roi bam lai - mot
	 * buoc, va nhin thay duoc ket qua.
	 */
	public static void clearAll(Context context, Resources resources) {
		for (Item item : ITEMS) {
			clear(context, resources, item);
		}
	}

	/** Co bat ky doi tuong nao dang khac mac dinh khong (de bat/tat nut Tra ve). */
	public static boolean hasAnyOverride(Context context, Resources resources) {
		for (Item item : ITEMS) {
			if( !isDefault(context, resources, item) ) {
				return true;
			}
		}
		return false;
	}
}
