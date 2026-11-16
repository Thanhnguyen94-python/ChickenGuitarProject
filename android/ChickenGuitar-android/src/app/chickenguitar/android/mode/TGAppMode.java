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
	VIEW(R.string.app_mode_view, R.string.app_mode_view_hint, 0xFF4DB6AC),

	/** Moi cu chi song: vong chon not, luoi cong cu khi giu lau, keo tha not. */
	EDIT(R.string.app_mode_edit, R.string.app_mode_edit_hint, 0xFFFFB300),

	/** Khoa het tru dieu khien phat. Cuon lien tuc, not dang phat ghim giua. */
	PLAY(R.string.app_mode_play, R.string.app_mode_play_hint, 0xFF66BB6A);

	private final int labelRes;
	private final int hintRes;
	private final int accentColor;

	private TGAppMode(int labelRes, int hintRes, int accentColor) {
		this.labelRes = labelRes;
		this.hintRes = hintRes;
		this.accentColor = accentColor;
	}

	public int getLabelRes() {
		return this.labelRes;
	}

	public int getHintRes() {
		return this.hintRes;
	}

	/** Mau nhan dien che do - de nhin mot cai la biet dang o dau. */
	public int getAccentColor() {
		return this.accentColor;
	}

	/** Che do nay co cho sua ban nhac khong? CHI che do Soan duoc sua. */
	public boolean isEditable() {
		return (this == EDIT);
	}
}
