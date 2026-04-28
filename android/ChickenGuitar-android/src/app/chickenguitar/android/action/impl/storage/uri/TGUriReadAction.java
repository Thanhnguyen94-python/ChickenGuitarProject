package app.chickenguitar.android.action.impl.storage.uri;

import android.app.Activity;
import android.net.Uri;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionException;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.util.TGStreamUtil;
import app.chickenguitar.editor.action.file.TGReadSongAction;
import app.chickenguitar.io.base.TGFileFormatUtils;
import app.chickenguitar.util.TGContext;

import java.io.InputStream;

public class TGUriReadAction extends TGActionBase {

	public static final String NAME = "action.storage.uri.read-uri";

	public static final String ATTRIBUTE_ACTIVITY = TGActivity.class.getName();
	public static final String ATTRIBUTE_URI = Uri.class.getName();

	public TGUriReadAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(final TGActionContext context) {
		try{
			Uri uri = context.getAttribute(ATTRIBUTE_URI);
			Activity activity = context.getAttribute(ATTRIBUTE_ACTIVITY);

			InputStream bufferedStream = null;
			InputStream inputStream = activity.getContentResolver().openInputStream(uri);
			try {
				bufferedStream = TGStreamUtil.getInputStream(inputStream);
			} finally {
				inputStream.close();
			}
			if( bufferedStream != null ) {
				context.setAttribute(TGReadSongAction.ATTRIBUTE_INPUT_STREAM, bufferedStream);
				context.setAttribute(TGReadSongAction.ATTRIBUTE_FORMAT_CODE, TGFileFormatUtils.getFileFormatCode(uri.getLastPathSegment()));

				TGActionManager.getInstance(getContext()).execute(TGReadSongAction.NAME, context);
			}
		} catch(Throwable throwable){
			throw new TGActionException(throwable);
		}
	}
}