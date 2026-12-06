package app.chickenguitar.android.storage.saf;

import android.content.Intent;
import android.net.Uri;

import app.chickenguitar.android.action.impl.gui.TGOpenDialogAction;
import app.chickenguitar.android.action.impl.gui.TGStartActivityForResultAction;
import app.chickenguitar.android.action.impl.storage.uri.TGUriReadAction;
import app.chickenguitar.android.action.impl.storage.uri.TGUriWriteAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.activity.TGActivityController;
import app.chickenguitar.android.view.dialog.chooser.TGChooserDialogController;
import app.chickenguitar.android.view.dialog.chooser.TGChooserDialogHandler;
import app.chickenguitar.android.view.dialog.chooser.TGChooserDialogOption;
import app.chickenguitar.android.view.dialog.message.TGMessageDialogController;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.file.TGWriteSongAction;
import app.chickenguitar.io.base.TGFileFormat;
import app.chickenguitar.util.TGContext;

import java.util.List;

public class TGSafActionHandler {

	private TGContext context;

	public TGSafActionHandler(TGContext context) {
		this.context = context;
	}

	public TGActionProcessor createActionProcessor(String id) {
		TGActionProcessor tgActionProcessor = new TGActionProcessor(this.context, id);
		tgActionProcessor.setAttribute(TGActivity.class.getName(), TGActivityController.getInstance(this.context).getActivity());
		return tgActionProcessor;
	}

	public void callStartActivityForResult(Intent intent, TGSafBaseHandler resultHandler) {
		TGActionProcessor tgActionProcessor = this.createActionProcessor(TGStartActivityForResultAction.NAME);
		tgActionProcessor.setAttribute(TGStartActivityForResultAction.ATTRIBUTE_INTENT, intent);
		tgActionProcessor.setAttribute(TGStartActivityForResultAction.ATTRIBUTE_REQUEST_CODE, resultHandler.getRequestCode());
		tgActionProcessor.process();
	}

	public void callReadUri(Uri uri) {
		TGActionProcessor tgActionProcessor = this.createActionProcessor(TGUriReadAction.NAME);
		tgActionProcessor.setAttribute(TGUriReadAction.ATTRIBUTE_URI, uri);
		tgActionProcessor.process();
	}

	public void callWriteUri(Uri uri, TGFileFormat fileFormat) {
		TGActionProcessor tgActionProcessor = this.createActionProcessor(TGUriWriteAction.NAME);
		tgActionProcessor.setAttribute(TGUriWriteAction.ATTRIBUTE_URI, uri);
		tgActionProcessor.setAttribute(TGWriteSongAction.ATTRIBUTE_FORMAT, fileFormat);
		tgActionProcessor.process();
	}

	/**
	 * T93: bao mot viec da xay ra, khong hoi gi. Dung hop thoai san co cua app
	 * (`TGMessageDialog`), KHONG dung Toast.
	 */
	public void callMessageDialog(String title, String message) {
		TGActionProcessor tgActionProcessor = this.createActionProcessor(TGOpenDialogAction.NAME);
		tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_CONTROLLER, new TGMessageDialogController());
		tgActionProcessor.setAttribute(TGMessageDialogController.ATTRIBUTE_TITLE, title);
		tgActionProcessor.setAttribute(TGMessageDialogController.ATTRIBUTE_MESSAGE, message);
		tgActionProcessor.process();
	}

	public <T> void callChooserDialog(String title, List<TGChooserDialogOption<T>> options, TGChooserDialogHandler<T> handler) {
		TGActionProcessor tgActionProcessor = this.createActionProcessor(TGOpenDialogAction.NAME);
		tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_CONTROLLER, new TGChooserDialogController<T>());
		tgActionProcessor.setAttribute(TGChooserDialogController.ATTRIBUTE_TITLE, title);
		tgActionProcessor.setAttribute(TGChooserDialogController.ATTRIBUTE_OPTIONS, options);
		tgActionProcessor.setAttribute(TGChooserDialogController.ATTRIBUTE_HANDLER, handler);
		tgActionProcessor.process();
	}
}
