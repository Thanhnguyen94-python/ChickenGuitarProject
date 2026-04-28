package app.chickenguitar.android.variables;

import app.chickenguitar.util.TGVersion;

public class TGVarAppVersion {

	public static final String NAME = "appversion";

	public String toString() {
		return TGVersion.CURRENT.getVersion();
	}
}
