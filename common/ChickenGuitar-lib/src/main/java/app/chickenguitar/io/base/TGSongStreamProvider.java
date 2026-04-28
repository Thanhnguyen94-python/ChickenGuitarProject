package app.chickenguitar.io.base;

public interface TGSongStreamProvider {

	String getProviderId();

	TGSongStream openStream(TGSongStreamContext context);
}
