package app.chickenguitar.android.mode;

import app.chickenguitar.android.R;

/**
 * Ba che do cua app (T24).
 *
 * <p>Vi sao can: truoc day MOI cu chi luc nao cung song. Nguoi dung dang cam
 * dan, que tay vao man hinh la ban nhac doi - va cang them cu chi cham (T23)
 * thi xac suat lam hong cang cao. Che do la hang rao duy nhat chan viec do.
 *
 * <p>Che do KHONG duoc nho lai giua hai lan mo app: xem {@link TGModeManager}.
 */
public enum TGAppMode {

	/**
	 * Doc va tap dan. Cham chi de cuon/phong to. Khong cu chi nao sua duoc ban
	 * nhac. Phoi canh (T16/T22) chi la mot kieu HIEN THI cua che do nay.
	 */
	VIEW(R.string.app_mode_view, R.string.app_mode_view_hint, R.color.mode_view),

	/** Moi cu chi song: vong chon not, luoi cong cu khi giu lau, keo tha not. */
	EDIT(R.string.app_mode_edit, R.string.app_mode_edit_hint, R.color.mode_edit),

	/** Khoa het tru dieu khien phat. Cuon lien tuc, not dang phat ghim giua. */
	PLAY(R.string.app_mode_play, R.string.app_mode_play_hint, R.color.mode_play);

	private final int labelRes;
	private final int hintRes;
	private final int accentColorRes;

	private TGAppMode(int labelRes, int hintRes, int accentColorRes) {
		this.labelRes = labelRes;
		this.hintRes = hintRes;
		this.accentColorRes = accentColorRes;
	}

	public int getLabelRes() {
		return this.labelRes;
	}

	public int getHintRes() {
		return this.hintRes;
	}

	/**
	 * Mau nhan dien che do - de nhin mot cai la biet dang o dau.
	 *
	 * <p>T45b: tra ve <b>ma tai nguyen</b> chu khong con tra ve so ARGB ghi
	 * cung. Ba mau cu (lam {@code #4DB6AC}, ho phach, xanh la) nam thang trong
	 * enum nen khong the di theo che do sang/toi, va mau lam thi lac han khoi
	 * bang mau cua app. Nay chung nam o {@code res/values/colors.xml} cung moi
	 * mau khac. Noi goi phai tu doi ra mau that bang
	 * {@code resources.getColor(res, null)} - lam vay thi doi che do la mau
	 * doi theo ma khong ai phai nho goi lai ai (BAY 40).
	 */
	public int getAccentColorRes() {
		return this.accentColorRes;
	}

	/** Che do nay co cho sua ban nhac khong? CHI che do Soan duoc sua. */
	public boolean isEditable() {
		return (this == EDIT);
	}
}
