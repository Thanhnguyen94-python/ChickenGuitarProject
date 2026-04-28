package app.chickenguitar.android.storage;

import app.chickenguitar.util.TGAbstractContext;

public interface TGStorageProvider {

	void openDocument();

	void saveDocument();

	void saveDocumentAs();

	void updateSession(TGAbstractContext source);
}
