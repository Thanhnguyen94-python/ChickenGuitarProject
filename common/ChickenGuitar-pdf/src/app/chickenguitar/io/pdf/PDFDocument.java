package app.chickenguitar.io.pdf;

import java.io.OutputStream;

import android.graphics.pdf.PdfDocument;

import app.chickenguitar.graphics.control.print.TGPrintDocument;
import app.chickenguitar.ui.resource.UIInset;
import app.chickenguitar.ui.resource.UIPainter;
import app.chickenguitar.ui.resource.UISize;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.error.TGErrorManager;

public class PDFDocument implements TGPrintDocument{

	private TGContext context;
	private PDFPainter painter;
	private UISize size;
	private UIInset margins;
	private OutputStream stream;

	private PdfDocument document;
	private PdfDocument.Page page;
	private int pageNumber;

	public PDFDocument(TGContext context, UISize size, UIInset margins, OutputStream stream){
		this.context = context;
		this.stream = stream;
		this.size = size;
		this.margins = margins;
		this.painter = new PDFPainter();
	}

	public UIPainter getPainter() {
		return this.painter;
	}

	public UISize getSize() {
		return this.size;
	}

	public UIInset getMargins() {
		return this.margins;
	}

	public void pageStart() {
		this.pageNumber ++;

		int width = Math.round(this.size.getWidth());
		int height = Math.round(this.size.getHeight());

		// kich thuoc tinh theo diem (1/72 inch), dung don vi ma iText dung truoc day
		PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(width, height, this.pageNumber).create();

		this.page = this.document.startPage(pageInfo);
		this.painter.init(this.page.getCanvas());
	}

	public void pageFinish() {
		this.painter.dispose();
		this.document.finishPage(this.page);
		this.page = null;
	}

	public void start() {
		try {
			this.pageNumber = 0;
			this.document = new PdfDocument();
		} catch(Throwable e){
			TGErrorManager.getInstance(this.context).handleError(e);
		}
	}

	public void finish() {
		try{
			this.document.writeTo(this.stream);
			this.document.close();
		} catch(Throwable throwable){
			TGErrorManager.getInstance(this.context).handleError(throwable);
		}
	}

	public boolean isPaintable(int page) {
		return true;
	}

	public boolean isTransparentBackground() {
		return true;
	}
}
