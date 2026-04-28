package app.chickenguitar.util.singleton;

import app.chickenguitar.util.TGContext;

public interface TGSingletonFactory<T> {

	T createInstance(TGContext context);
}
