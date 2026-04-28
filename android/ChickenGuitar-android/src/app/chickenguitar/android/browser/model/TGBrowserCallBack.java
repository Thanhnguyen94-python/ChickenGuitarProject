package app.chickenguitar.android.browser.model;

import app.chickenguitar.util.error.TGErrorHandler;

public interface TGBrowserCallBack<T> extends TGErrorHandler {

	void onSuccess(T data);
}
