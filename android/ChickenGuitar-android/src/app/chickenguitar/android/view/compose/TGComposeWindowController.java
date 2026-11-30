package app.chickenguitar.android.view.compose;

import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

/**
 * Cho cac action tim thay cua so soan nhac dang gan tren man hinh.
 *
 * <p>Ban sao y nguyen vai tro cua {@code TGTabKeyboardController} cu (da bo
 * cung T77): action khong co duong nao khac de voi toi mot View.
 */
public class TGComposeWindowController {

	private TGComposeWindowView view;

	public TGComposeWindowController() {
		super();
	}

	public TGComposeWindowView getView() {
		return this.view;
	}

	public void setView(TGComposeWindowView view) {
		this.view = view;
	}

	/**
	 * T79 - tuy chon "ten not tren can dan" vua doi trong hop Tuy chon hien thi.
	 *
	 * <p>Di qua day chu khong de can dan tu doc lai moi lan ve: hop thoai nam o
	 * mot nhanh giao dien khac han, khong co duong nao khac voi toi View nay -
	 * dung vai tro ma controller nay sinh ra de lam.
	 */
	public void reloadNeckOptions() {
		if( this.view != null ) {
			this.view.reloadNeckOptions();
		}
	}

	public void toggleVisibility() {
		if( this.view != null ) {
			this.view.toggleVisibility();
		}
	}

	public static TGComposeWindowController getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGComposeWindowController.class.getName(), new TGSingletonFactory<TGComposeWindowController>() {
			public TGComposeWindowController createInstance(TGContext context) {
				return new TGComposeWindowController();
			}
		});
	}
}
