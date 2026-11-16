package app.chickenguitar.android.mode;

/**
 * Ai can doi theo che do thi dang ky o {@link TGModeManager}.
 *
 * <p>Vi sao la listener chu khong de moi view tu hoi moi khung hinh: viec doi
 * che do phai KEO THEO hieu ung nhin thay duoc (ban phim truot xuong, vong chon
 * not mo di). Hoi theo khung hinh thi khong biet luc nao la "vua doi".
 */
public interface TGModeListener {

	void onModeChanged(TGAppMode mode);

	/**
	 * Vua co mot thao tac sua bi che do tu choi. Dung de CHI RA cho nguoi dung
	 * thu dang chan ho (lam chip che do nhap nhay), thay vi im lang.
	 */
	void onEditBlocked(TGAppMode mode);
}
