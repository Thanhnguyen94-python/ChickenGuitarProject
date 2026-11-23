package app.chickenguitar.ui.resource;

import java.io.InputStream;

public interface UIResourceFactory {

	UIColor createColor(int red, int green, int blue);

	UIColor createColor(UIColorModel model);

	UIFont createFont(String name, float height, boolean bold, boolean italic);

	UIFont createFont(UIFontModel model);

	UIImage createImage(float width, float height);

	UIImage createImage(InputStream inputStream);

	/**
	 * Be rong cua mot chuoi chu khi ve bang phong da cho, tinh BEN NGOAI luc ve.
	 *
	 * Tang bo cuc (TGMeasureImpl.calculateBeats) can biet be rong chu de chua
	 * duoc loi bai hat, nhung luc do chua co UIPainter nao - painter chi ton tai
	 * trong luc ve. Nen phep do phai di qua day.
	 *
	 * Ban mac dinh chi UOC LUONG (0,6 lan chieu cao phong cho moi ky tu). Moi
	 * nen tang nen ghi de bang phep do that cua minh.
	 */
	default float getFontWidth(UIFont font, String text) {
		if( font == null || text == null ) {
			return 0f;
		}
		return (text.length() * font.getHeight() * 0.6f);
	}
}
