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
