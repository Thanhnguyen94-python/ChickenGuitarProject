package app.chickenguitar.android.action.impl.selection;

import java.util.List;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.graphics.control.TGScoreSelection;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGNote;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

/**
 * Xoa moi not trong mot vung chon (T36a).
 *
 * <h3>Giu nguyen o nhip</h3>
 * Chi xoa NOT, khong xoa o nhip va khong don thoi gian lai. Beat nao het not thi
 * tu thanh dau lang - dung nghia nhac ly cua "o nhip nay van dai bao nhieu do,
 * cho nay khong co tieng". Xoa ca o nhip la viec khac, da co lenh rieng.
 *
 * <h3>Vi sao khong dung lai {@code TGDeleteNoteOrRestAction}</h3>
 * Lenh do nhan dung mot tap not qua {@code ATTRIBUTE_NOTE_RANGE} nen phan LAM
 * thi dung duoc. Nhung no dang duoc dang ky voi {@code UNDOABLE_MEASURE_GENERIC}
 * - chi chup DUNG MOT o nhip - trong khi mot vung chon vat qua nhieu o nhip.
 * Doi mapping cua no sang note-range thi lai lam mat hoan tac cua ba nhanh con
 * lai cua chinh no (beat range, mot beat), vi o nhung nhanh do note range RONG.
 * Nen T36 di bang lenh rieng, dang ky voi {@code UNDOABLE_SONG_GENERIC}.
 *
 * <p>Phai dang ky o CA HAI cho: {@code TGActionInstaller.installAction} va
 * {@code TGActionConfigMap.map}.
 */
public class TGDeleteSelectionAction extends TGActionBase {

	public static final String NAME = "action.selection.delete";

	public TGDeleteSelectionAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		if(!TGModeManager.requireEditable(getContext()) ) {
			return;
		}
		TGScoreSelection selection = TGSelectionActionUtil.getSelection(context);
		if( selection == null ) {
			return;
		}
		TGTrack track = TGSelectionActionUtil.findTrack(context, selection);
		if( track == null ) {
			return;
		}
		TGSongManager songManager = getSongManager(context);
		// Sao danh sach ra TRUOC khi xoa: removeNote co the gop/tach beat ngay
		// duoi chan vong lap, nen quet va xoa cung mot luc la bo sot not.
		List<TGNote> notes = selection.collectNotes(track);
		for(TGNote note : notes) {
			songManager.getMeasureManager().removeNote(note);
		}
	}
}
