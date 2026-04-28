package app.chickenguitar.android.graphics;

import app.chickenguitar.ui.resource.UIColor;
import app.chickenguitar.ui.resource.UIColorModel;
import app.chickenguitar.ui.resource.UIFont;
import app.chickenguitar.ui.resource.UIFontModel;
import app.chickenguitar.ui.resource.UIImage;
import app.chickenguitar.ui.resource.UIResourceFactory;

import java.io.InputStream;

public class TGResourceFactoryImpl implements UIResourceFactory {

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
}
