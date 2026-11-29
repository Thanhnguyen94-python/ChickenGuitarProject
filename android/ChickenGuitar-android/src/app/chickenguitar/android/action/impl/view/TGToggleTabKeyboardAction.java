package app.chickenguitar.android.action.impl.view;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.view.compose.TGComposeWindowController;
import app.chickenguitar.util.TGContext;

/**
 * An/hien cua so soan nhac noi tu trinh don chinh.
 *
 * <p>T77: ten action giu nguyen ({@code action.view.toogle-tab-keyboard}, ke ca
 * loi chinh ta trong do). Ten nay la khoa trong {@code TGActionConfigMap} va
 * trong bo phim tat - doi la lam hong nhung cho dang tro toi no.
 */
public class TGToggleTabKeyboardAction extends TGActionBase{

	public static final String NAME = "action.view.toogle-tab-keyboard";

	public TGToggleTabKeyboardAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		TGComposeWindowController.getInstance(getContext()).toggleVisibility();
	}
}
