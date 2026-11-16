package app.chickenguitar.android.action.impl.note;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.note.TGChangeNoteAction;
import app.chickenguitar.editor.action.note.TGInsertRestBeatAction;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGString;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

/**
 * Chen not (hoac dau lang) tai dung cho nguoi dung vua tha ngon tay ra - T11.
 *
 * <p>KHONG tu sua mo hinh. Chi don thuoc tinh roi uy quyen cho action co san
 * cua engine ({@link TGChangeNoteAction} / {@link TGInsertRestBeatAction}) de
 * duoc dung mot duong di voi ban phim so: cung kiem tra, cung lich su hoan tac,
 * cung bo cap nhat giao dien.
 *
 * <p>Vi sao can mot action rieng chu khong goi thang {@link TGChangeNoteAction}:
 * <ul>
 * <li>Phai chon giua not va dau lang - hai action khac nhau.
 * <li>Phai dua con tro soan (caret) ve dung cho vua tha, neu khong thi cu cham
 *     sua tiep se roi vao cho cu. Lam viec nay SAU khi chen (goi
 *     {@code caret.update(track, position, string)}) de khong doc phai doi tuong
 *     phach cu da bi thay the trong luc chen.
 * </ul>
 *
 * <p>Action nay phai duoc dang ky o CA HAI cho, neu khong no se im lang khong lam
 * gi: {@code TGActionInstaller.installAction} va {@code TGActionConfigMap.map}.
 */
public class TGDropNoteAction extends TGActionBase {

	public static final String NAME = "action.note.general.drop";

	/** {@code Boolean} - true thi chen dau lang thay vi not. */
	public static final String ATTRIBUTE_REST = "dropRest";

	public TGDropNoteAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext context) {
		// Chi che do Soan moi duoc chen not (T24). Chan o day nua du interceptor
		// cung chan: den duoc day la da ve not mo va bat caret, dung som thi re
		// hon. Phoi canh khong con la ly do chan: no chi ve o che do Xem, nen o
		// Soan toa do cham luon khop not that.
		if(!TGModeManager.requireEditable(getContext()) ){
			return;
		}
		TGTrack track = (TGTrack) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK);
		TGMeasure measure = (TGMeasure) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE);
		TGString string = (TGString) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_STRING);
		Long position = (Long) context.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_POSITION);
		Boolean rest = (Boolean) context.getAttribute(ATTRIBUTE_REST);

		if (track == null || measure == null || string == null || position == null) {
			return;
		}

		TGActionManager tgActionManager = TGActionManager.getInstance(getContext());
		if (Boolean.TRUE.equals(rest)) {
			tgActionManager.execute(TGInsertRestBeatAction.NAME, context);
		} else {
			tgActionManager.execute(TGChangeNoteAction.NAME, context);
		}

		// Dua con tro soan ve dung not vua tha. Tim lai theo THOI DIEM chu khong
		// giu doi tuong phach cu: viec chen co the da tach/ghep phach.
		getEditor().getCaret().update(track.getNumber(), position.longValue(), string.getNumber());
	}
}
