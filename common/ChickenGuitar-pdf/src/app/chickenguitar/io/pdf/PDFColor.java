package app.chickenguitar.io.pdf;

import android.graphics.Color;

import app.chickenguitar.ui.resource.UIColor;
import app.chickenguitar.ui.resource.UIColorModel;

public class PDFColor extends UIColorModel implements UIColor {

	private boolean disposed;

	public PDFColor(int red, int green, int blue){
		super(red, green, blue);
	}

	public PDFColor(UIColorModel model) {
		this(model.getRed(), model.getGreen(), model.getBlue());
	}

	public PDFColor(UIColor color) {
		this(color.getRed(), color.getGreen(), color.getBlue());
	}

	public void dispose() {
		this.disposed = true;
	}

	public boolean isDisposed() {
		return this.disposed;
	}

	// tra ve mau dang so nguyen ARGB cua Android, thay cho BaseColor cua iText
	public int createHandle() {
		return this.createHandle(0xff);
	}

	public int createHandle(int alpha) {
		return Color.argb(alpha, Math.round(getRed()), Math.round(getGreen()), Math.round(getBlue()));
	}
}
