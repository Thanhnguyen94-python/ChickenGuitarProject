package app.chickenguitar.io.pdf;

import android.graphics.Typeface;

import app.chickenguitar.ui.resource.UIFont;
import app.chickenguitar.ui.resource.UIFontModel;

public class PDFFont extends UIFontModel implements UIFont {

	private boolean disposed;

	public PDFFont(String name, float height, boolean bold, boolean italic) {
		super(name, height, bold, italic);
	}

	public PDFFont(UIFontModel model) {
		this(model.getName(), model.getHeight(), model.isBold(), model.isItalic());
	}

	public PDFFont(UIFont font) {
		this(font.getName(), font.getHeight(), font.isBold(), font.isItalic());
	}

	public void dispose() {
		this.disposed = true;
	}

	public boolean isDisposed() {
		return this.disposed;
	}

	// Typeface xu ly Unicode san, khong con bi gioi han bang ma CP1252 nhu BaseFont cua iText
	public Typeface createHandle() {
		int style = (this.isBold() ? Typeface.BOLD : 0) | (this.isItalic() ? Typeface.ITALIC : 0);
		Typeface typeface = Typeface.create(this.getName(), style);
		if( typeface == null ) {
			typeface = Typeface.defaultFromStyle(style);
		}
		return typeface;
	}
}
