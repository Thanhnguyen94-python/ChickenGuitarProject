package app.chickenguitar.graphics.control.print;

import app.chickenguitar.ui.resource.UIInset;
import app.chickenguitar.ui.resource.UIPainter;
import app.chickenguitar.ui.resource.UISize;

public interface TGPrintDocument{

	void start();

	void finish();

	void pageStart();

	void pageFinish();

	boolean isPaintable(int page);

	boolean isTransparentBackground();

	UIPainter getPainter();

	UISize getSize();

	UIInset getMargins();
}
