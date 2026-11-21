package app.chickenguitar.android.action.impl.selection;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;

/**
 * Phan dung chung cua cac lenh lam viec tren mot vung chon (T36).
 *
 * <p>Ton tai de "vung chon nay gom nhung not nao" chi duoc tra loi o DUNG MOT
 * cho. Moi lenh tu lap mot vong quet rieng la cach chac chan nhat de hai lenh
 * hieu khac nhau ve cung mot vung chon sau vai thang - dung loai lech ma
 * {@code CLAUDE.md} goi la "danh sach thu hai".
 */
public final class TGSelectionActionUtil {

	/** Ten thuoc tinh: {@link TGScoreSelection} ma lenh phai lam viec tren. */
	public static final String ATTRIBUTE_SELECTION = "scoreSelection";

	private TGSelectionActionUtil() {
	}

	public static TGScoreSelection getSelection(TGActionContext context) {
		Object value = context.getAttribute(ATTRIBUTE_SELECTION);
		if(!(value instanceof TGScoreSelection) ) {
			return null;
		}
		TGScoreSelection selection = (TGScoreSelection) value;
		return (selection.isActive() ? selection : null);
	}

	/** Be chua vung chon, tra ve null neu khong con (vi du vua xoa be). */
	public static TGTrack findTrack(TGActionContext context, TGScoreSelection selection) {
		TGSongManager songManager = (TGSongManager) context.getAttribute(TGSongManager.class.getName());
		TGSong song = (TGSong) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG);
		if( songManager == null || song == null || selection == null ) {
			return null;
		}
		return songManager.getTrack(song, selection.getTrackNumber());
	}

}
