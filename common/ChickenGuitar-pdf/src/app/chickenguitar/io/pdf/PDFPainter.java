package app.chickenguitar.io.pdf;

import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Path.Direction;
import android.graphics.Typeface;

import app.chickenguitar.ui.resource.UIColor;
import app.chickenguitar.ui.resource.UIFont;
import app.chickenguitar.ui.resource.UIImage;
import app.chickenguitar.ui.resource.UIPainter;

public class PDFPainter extends PDFResourceFactory implements UIPainter {

	private int style;

	// goc toa do cua Canvas nam o goc TREN trai, khong lat truc Y nhu PDF cua iText
	private Canvas cb;

	private Paint paint;

	private Path path;

	private boolean pathEmpty;

	private PDFColor background;

	private PDFColor foreground;

	private PDFFont font;

	public PDFPainter(){
		super();
	}

	public void init(Canvas gc){
		this.cb = gc;
		this.paint = new Paint();
		this.paint.setAntiAlias(true);
		this.path = null;
		this.pathEmpty = true;
		this.style = 0;
		this.background = new PDFColor(0xff, 0xff, 0xff);
		this.foreground = new PDFColor(0x00, 0x00, 0x00);
		this.font = new PDFFont(PDFLayoutStyles.FONT_SANS_SERIF, 9, false, false);
		this.applyFont();
	}

	public void initPath(int style){
		this.style = style;
		this.path = new Path();
		this.pathEmpty = true;
	}

	public void initPath(){
		this.initPath( PATH_DRAW );
	}

	public void closePath(){
		if( this.path != null && !this.pathEmpty ){
			// to truoc roi vien sau, giong thu tu cua phep fillStroke trong PDF
			if((this.style & PATH_FILL) != 0){
				this.paint.setStyle(Paint.Style.FILL);
				this.paint.setColor(this.background.createHandle());
				this.cb.drawPath(this.path, this.paint);
			}
			if((this.style & PATH_DRAW) != 0){
				this.paint.setStyle(Paint.Style.STROKE);
				this.paint.setColor(this.foreground.createHandle());
				this.cb.drawPath(this.path, this.paint);
			}
		}

		this.style = 0;
		this.path = null;
		this.pathEmpty = true;
	}

	public Canvas getGC(){
		return this.cb;
	}

	public void dispose(){
		this.cb = null;
		this.paint = null;
		this.path = null;
	}

	public boolean isDisposed() {
		return (this.cb == null || this.paint == null);
	}

	public void cubicTo(float xc1, float yc1, float xc2, float yc2, float x1, float y1) {
		this.path.cubicTo(xc1, this.getY(yc1), xc2, this.getY(yc2), x1, this.getY(y1));
		this.pathEmpty = false;
	}

	public void lineTo(float x, float y) {
		this.path.lineTo(x, this.getY(y));
		this.pathEmpty = false;
	}

	public void moveTo(float x, float y) {
		this.path.moveTo(x, this.getY(y));
		this.pathEmpty = false;
	}

	public void addCircle(float x, float y, float width) {
		// gop vao cung mot Path, chi ve khi closePath duoc goi
		this.path.addCircle(x, this.getY(y), (width / 2f), Direction.CW);
		this.pathEmpty = false;
	}

	public void addRectangle(float x, float y, float width, float height) {
		this.path.addRect(x, this.getY(y), (x + width), this.getY(y + height), Direction.CW);
		this.pathEmpty = false;
	}

	public void addString(String text, float x, float y, UIFont font) {
		this.addString(text, x, y, new PDFFont(font));
	}

	public void addString(String text, float x, float y, PDFFont font) {
		Typeface previousTypeface = this.paint.getTypeface();
		float previousTextSize = this.paint.getTextSize();

		this.paint.setStyle(Paint.Style.FILL);
		this.paint.setColor(this.foreground.createHandle());
		this.paint.setTypeface(font.createHandle());
		this.paint.setTextSize(font.getHeight());
		this.cb.drawText(text, x, this.getY(y), this.paint);

		this.paint.setTypeface(previousTypeface);
		this.paint.setTextSize(previousTextSize);
	}

	public void drawString(String string, float x, float y) {
		this.addString(string, x, y, this.font);
	}

	public void setFont(UIFont font) {
		this.font = new PDFFont(font);
		this.applyFont();
	}

	// giu Paint luon mang font hien hanh de cac phep do chu tra ve so dung
	private void applyFont() {
		if( this.paint != null && this.font != null ) {
			this.paint.setTypeface(this.font.createHandle());
			this.paint.setTextSize(this.font.getHeight());
		}
	}

	public void setBackground(UIColor color) {
		this.background = new PDFColor(color);
	}

	public void setForeground(UIColor color) {
		this.foreground = new PDFColor(color);
	}

	public void setLineWidth(float lineWidth) {
		this.paint.setStrokeWidth(lineWidth);
	}

	public void setLineStyleSolid() {
		this.paint.setPathEffect(null);
	}

	public void setLineStyleDot() {
		this.paint.setPathEffect(new DashPathEffect(new float[]{1, 1}, 0));
	}

	public void setLineStyleDash() {
		this.paint.setPathEffect(new DashPathEffect(new float[]{4, 1}, 0));
	}

	public void setLineStyleDashDot() {
		this.paint.setPathEffect(new DashPathEffect(new float[]{4, 1, 1, 1}, 0));
	}

	public float getFontSize() {
		return this.font.getHeight();
	}

	public float getFMTopLine() {
		return this.getFMAscent();
	}

	public float getFMMiddleLine(){
		return ((this.getFMTopLine() - this.getFMBaseLine()) / 2f);
	}

	public float getFMBaseLine() {
		return 0;
	}

	public float getFMHeight() {
		return this.getFMAscent();
	}

	// Paint tra ascent la so AM; dao dau de thanh so DUONG, dung quy uoc ma bo
	// dan trang ban in van dung tu truoc toi nay. Doi quy uoc o day lam tieu de
	// bi cat mep tren va ten hop am chui vao trong khung the bam - da do tren may that.
	public float getFMAscent() {
		return (-this.paint.getFontMetrics().ascent);
	}

	public float getFMWidth(String text) {
		return this.paint.measureText(text);
	}

	public float getY(float y) {
		return y;
	}

	public void setAlpha(int alpha) {
		// not implemented
	}

	public void setAntialias(boolean enabled) {
		if( this.paint != null ) {
			this.paint.setAntiAlias(enabled);
		}
	}

	public void setAdvanced(boolean advanced) {
		this.setAntialias(advanced);
	}

	public void drawImage(UIImage image, float srcX, float srcY, float srcWidth, float srcHeight, float destX, float destY, float destWidth, float destHeight) {
		// not implemented
	}

	public void drawImage(UIImage image, float x, float y) {
		// not implemented
	}
}
