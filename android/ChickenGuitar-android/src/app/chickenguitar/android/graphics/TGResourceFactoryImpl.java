package app.chickenguitar.android.graphics;

import app.chickenguitar.ui.resource.UIColor;
import app.chickenguitar.ui.resource.UIColorModel;
import app.chickenguitar.ui.resource.UIFont;
import app.chickenguitar.ui.resource.UIFontModel;
import app.chickenguitar.ui.resource.UIImage;
import app.chickenguitar.ui.resource.UIResourceFactory;

import android.graphics.Paint;
import android.graphics.Typeface;

import java.io.InputStream;

public class TGResourceFactoryImpl implements UIResourceFactory {

	/**
	 * Thuoc do chu dung rieng cho tang bo cuc, khong lien quan toi luc ve.
	 * Giu lai mot cai de khong sinh rac moi lan tinh be rong mot tu.
	 */
	private final Paint measurePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

	public UIColor createColor(UIColorModel colorModel) {
		return new TGColorImpl(colorModel);
	}

	public UIColor createColor(int red, int green, int blue) {
		return createColor(new UIColorModel(red, green, blue));
	}

	public UIFont createFont(UIFontModel fontModel) {
		return new TGFontImpl(fontModel);
	}

	public UIFont createFont(String name, float height, boolean bold, boolean italic) {
		return createFont(new UIFontModel(name, height, bold, italic));
	}

	public UIImage createImage(float width, float height) {
		return new TGImageImpl(width, height);
	}

	public UIImage createImage(InputStream inputStream) {
		return new TGImageImpl(inputStream);
	}

	/**
	 * Do be rong chu THEO DUNG CACH TGPainterImpl.setFont dung phong, de con so
	 * tang bo cuc tinh ra khop voi chu thuc su ve ra. Lech phong o day la lech
	 * be rong o nhip - dung loai loi cau.
	 */
	@Override
	public float getFontWidth(UIFont font, String text) {
		if( font == null || text == null || text.length() == 0 ) {
			return 0f;
		}
		synchronized (this.measurePaint) {
			this.measurePaint.setTypeface(Typeface.create(font.getName(), (font.isBold() ? Typeface.BOLD : 0) | (font.isItalic() ? Typeface.ITALIC : 0)));
			this.measurePaint.setTextSize(font.getHeight());
			return this.measurePaint.measureText(text);
		}
	}
}
