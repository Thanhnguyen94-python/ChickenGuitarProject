package app.chickenguitar.android.view.keyboard;

import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGTabKeyboardController {

	private TGTabKeyboard view;

	public TGTabKeyboardController() {
		super();
	}

	public TGTabKeyboard getView() {
		return view;
	}

	public void setView(TGTabKeyboard view) {
		this.view = view;
	}

	public void toggleVisibility() {
		if( this.getView() != null ) {
			this.getView().toggleVisibility();
		}
	}

	public static TGTabKeyboardController getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGTabKeyboardController.class.getName(), new TGSingletonFactory<TGTabKeyboardController>() {
			public TGTabKeyboardController createInstance(TGContext context) {
				return new TGTabKeyboardController();
			}
		});
	}
}
