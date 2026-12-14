package app.chickenguitar.android.view.compose;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.TooltipCompat;
import androidx.core.content.ContextCompat;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.view.dialog.chord.TGChordDialogController;
import app.chickenguitar.android.view.tablature.TGLyricBarView;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.menu.GridMenuItem;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.song.models.TGVelocities;
import app.chickenguitar.util.TGContext;

import app.chickenguitar.android.action.impl.dialog.TGOpenClefDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenDivisionTypeDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenKeySignatureDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureAddDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureCleanDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureRemoveDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenRepeatAlternativeDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenRepeatCloseDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenStrokeDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTempoDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTimeSignatureDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTripletFeelDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenBendDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenGraceDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenHarmonicDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTremoloBarDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTremoloPickingDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrillDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureCopyDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasurePasteDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenSongInfoDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTextDialogAction;
import app.chickenguitar.android.action.impl.track.TGOpenLyricsDialogAction;
import app.chickenguitar.android.action.impl.measure.TGGoFirstMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoLastMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoNextMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoPreviousMeasureAction;

import app.chickenguitar.editor.action.composition.TGRepeatOpenAction;
import app.chickenguitar.editor.action.duration.TGChangeDoubleDottedDurationAction;
import app.chickenguitar.editor.action.duration.TGSetSixtyFourthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetThirtySecondDurationAction;
import app.chickenguitar.editor.action.effect.TGChangeAccentuatedNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeDeadNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeFadeInAction;
import app.chickenguitar.editor.action.effect.TGChangeGhostNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeHammerNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeHeavyAccentuatedNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeLetRingAction;
import app.chickenguitar.editor.action.effect.TGChangePalmMuteAction;
import app.chickenguitar.editor.action.effect.TGChangePoppingAction;
import app.chickenguitar.editor.action.effect.TGChangeSlappingAction;
import app.chickenguitar.editor.action.effect.TGChangeSlideNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeStaccatoAction;
import app.chickenguitar.editor.action.effect.TGChangeTappingAction;
import app.chickenguitar.editor.action.effect.TGChangeVibratoNoteAction;
import app.chickenguitar.editor.action.measure.TGRemoveUnusedVoiceAction;
import app.chickenguitar.editor.action.note.TGChangeTiedNoteAction;
import app.chickenguitar.editor.action.note.TGChangeVelocityAction;
import app.chickenguitar.editor.action.note.TGCleanBeatAction;
import app.chickenguitar.editor.action.note.TGDecrementNoteSemitoneAction;
import app.chickenguitar.editor.action.note.TGIncrementNoteSemitoneAction;
import app.chickenguitar.editor.action.note.TGMoveBeatsLeftAction;
import app.chickenguitar.editor.action.note.TGMoveBeatsRightAction;
import app.chickenguitar.editor.action.note.TGSetVoiceAutoAction;
import app.chickenguitar.editor.action.note.TGSetVoiceDownAction;
import app.chickenguitar.editor.action.note.TGSetVoiceUpAction;
import app.chickenguitar.editor.action.note.TGShiftNoteDownAction;
import app.chickenguitar.editor.action.note.TGShiftNoteUpAction;
import app.chickenguitar.editor.action.track.TGMoveTrackDownAction;
import app.chickenguitar.editor.action.track.TGMoveTrackUpAction;

import java.util.Map;

/**
 * THE "CONG CU" trong cua so soan nhac (T80) - BA HANG VUOT NGANG.
 *
 * <p>Chu du an xem hai ban mau (ba hang vuot ngang / mot luoi cuon doc) va chot
 * BA HANG VUOT NGANG. Ly do: luon thay du ca ba nhom nen khong lac, va cua so
 * giu chieu cao co dinh giong the Can dan nen khong che them ban nhac.
 *
 * <h3>Moi o LAY LAI icon + nhan da co, khong ve moi</h3>
 * Brief T80 muc 4.2 dem icon trong {@code res/menu/*.xml} va ket luan "chi
 * 22/47 lenh co icon, 25 lenh con lai phai dung o CHU". Con so do dung VOI CAC
 * TEP MENU, nhung cac tep menu do KHONG phai nguon cua luoi nhan-giu:
 * {@code TGContextGridDialogController} tu giu mot bang rieng 67 muc, va MOI
 * muc da co san mot {@code R.drawable.*} + mot {@code R.string.ctxgrid_*} co
 * ban tieng Viet. Lop nay dung lai dung bang do, nen so lenh phai ve icon moi
 * la 0 va so chuoi phai dich moi la 0.
 *
 * <p>Chi 10 lenh o day la KHONG co trong bang cua luoi (chung truoc gio chi
 * nam trong cac {@code menu_*.xml} ma khong con duong vao nao - xem ghi chu ve
 * {@code TGMainDrawerToolsListAdapter} trong bao cao T80). Dung 10 lenh do
 * dung o CHU, theo quyet dinh o muc 4.2.
 *
 * <h3>Mot lenh chi o day neu CHUA co duong vao nao khac</h3>
 * Chu du an: <i>"da so cong cu da co o ngoai va trong do dang lap lai, nen cai
 * nao chua co o ngoai thi giu."</i> Nen mot so muc cua luoi nhan-giu da bi BO
 * khoi bang nay vi da co duong vao khac ma nguoi dung thay duoc:
 * <ul>
 * <li>hop {@code TGTrackManagerDialogController}: them be, xoa be;
 * <li>the So cua chinh cua so nay: dau lang, xoa not;
 * <li>hang truong do luon hien: tron, trang, den, moc don, moc kep, cham doi.
 * </ul>
 * CHU Y - hang truong do chi phu 6 trong 10 muc truong do cua luoi, nen bon muc
 * {@code 32}, {@code 64}, {@code cham doi kep} va {@code lien ba} VAN o day:
 * bo chung di la cat duong vao duy nhat.
 *
 * <h3>T81 - sau khi thanh {@code toolbar_edit_actions} bi go</h3>
 * T80 con bo them SAU lenh vi chung dang nam tren thanh phu
 * {@code toolbar_edit_actions}: copy o nhip, dan o nhip, hop am, loi nhac,
 * chen chu, thong tin bai. T81 go han thanh do (chu du an muon rong man hinh),
 * nen ly do bo cung mat theo va ca sau lenh quay lai day - do la duong vao DUY
 * NHAT con lai cua chung trong cua so soan nhac.
 *
 * <p>Ghi chu cho nguoi doc sau: javadoc cu o day ghi "thanh
 * {@code toolbar_global_actions}: thong tin bai, loi nhac, chen chu". Do la
 * SAI - doc lai {@code activity_tg.xml} thi ca ba nut do nam trong
 * {@code toolbar_edit_actions}, con {@code toolbar_global_actions} (tren thanh
 * chinh) chi co bo cuc ngang/doc, tuy chon hien thi, be, lap A-B, nhip, luu.
 *
 * <h3>O CO ICON xep len dau hang - {@link #orderByIcon}</h3>
 * Nhan 9sp phai DOC moi hieu, icon thi nhin la hieu. Mat chay vao hang tu ben
 * trai, nen phan nhin-la-hieu phai nam ngay cho mat cham dau tien, con cac o
 * chi-co-chu don ve cuoi. Viec xep nay lam LUC DUNG hang chu khong xep tay
 * trong bang: xep tay thi nguoi them o moi se pha lai luat ma khong biet.
 *
 * <h3>Mau dat luc chay, khong o XML - BAY 41 / T59</h3>
 * App khai {@code uiMode} trong {@code configChanges} nen doi che do sang/toi
 * KHONG dung lai Activity, ma mau khai trong XML chi duoc tra MOT lan luc thoi
 * layout. {@link #build()} chay tu {@link #onFinishInflate}, tuc la moi lan ca
 * cum cua so bi thoi lai ({@code TGComposeWindowView.buildContent}) thi mau chu
 * va tint cua icon o day cung duoc doc lai.
 *
 * <h3>BAY 29 - lenh mang GIA TRI rieng</h3>
 * Tam o cuong do {@code ppp..fff} dung chung mot {@code actionName}. Chay bang
 * ngu canh MAC DINH thi ngu canh do da dien san
 * {@code ATTRIBUTE_VELOCITY = caret.getVelocity()}, nen bam o nao cung dat lai
 * dung gia tri dang co - im lang, khong lam gi. Nen moi o mang theo tui thuoc
 * tinh cua {@link GridMenuItem} va {@link #bind} do tui do vao
 * {@code TGActionProcessorListener.setAttribute}, cai nay GHI DE len gia tri
 * mac dinh (xem {@code TGActionProcessor.fillActionContext}).
 */
public class TGToolsPaneView extends LinearLayout {

	/** Cao mot hang o - LUAT DU AN ve vung cham. */
	private static final int ROW_HEIGHT_DP = 48;
	/**
	 * Be rong mot o. Phai dat BANG MA chu khong lay tu style
	 * {@code TGComposeTool}: tao view bang ma thi Android KHONG doc
	 * {@code layout_*} trong style (chung chi duoc doc khi thoi tu XML), nen
	 * o se co be rong 0 va ca hang trong rong. Da la cai bay thuc su o day.
	 */
	private static final int CELL_WIDTH_DP = 64;
	/**
	 * Co icon trong mot o 48dp.
	 *
	 * <p>16dp chu khong phai 24dp nhu trong luoi nhan-giu: o day con phai chua
	 * mot nhan 9sp co the dai HAI dong ("Go/nhac ngon", "Be tu dong") trong
	 * cung 48dp. Ban dau de 20dp va da thay that tren may: chan dong chu thu
	 * hai bi hang cat mat. 16 + 1 dem + ~22 (hai dong 9sp o mat do 1.75) + 4
	 * dem tren duoi = 43dp, con du cho trong 48dp.
	 */
	private static final int CELL_ICON_SIZE_DP = 16;
	/**
	 * Co icon trong mot o KHONG CO NHAN (xem {@link #ICON_ONLY_LABELS}).
	 *
	 * <p>16dp o tren la con so bi EP: no phai chua mot nhan 9sp dai toi hai
	 * dong trong cung 48dp. O khong co nhan thi khong con gi phai chua, nen lay
	 * lai 24dp y nhu luoi nhan-giu. Cho that: 48 - 2dp dem tren - 1dp dem duoi
	 * = 45dp, thua cho 24dp hinh ve - da nhin tan mat tren may, khong tran.
	 */
	private static final int CELL_ICON_ONLY_SIZE_DP = 24;

	/**
	 * Nhung NHAN danh dau o "chi hien icon" - o do khong ve chu ben duoi.
	 *
	 * <h3>Vi sao - day la LUAT, khong phai ai do quen gan nhan</h3>
	 * Hinh ve cua tam o cuong do CHINH LA chu do, viet bang phong nhac:
	 * {@code dynamic_mf} la hai chu "mf" nghieng, {@code dynamic_fff} la "fff".
	 * In them nhan "mf" ngay duoi no la viet dung mot chu HAI LAN trong mot o
	 * 64x48dp - vua thua vua lam chat o. Chu du an chi ra dung cho nay.
	 *
	 * <p>DUNG hieu thanh "o nay khong co ten". Ten day du VAN duoc gan vao
	 * {@code contentDescription} va {@link TooltipCompat} trong
	 * {@link #buildCell}: nhan giu van doc duoc ten, trinh doc man hinh van noi
	 * duoc. Chi rieng phan CHU HIEN RA bi bo.
	 *
	 * <h3>Da ra soat ca bang - dung 8 o nay, khong hon</h3>
	 * Luat la "hinh ve chua DUNG CHU cua nhan", khong phai "hinh ve co chu".
	 * May o sau co chu trong hinh ve nhung KHONG lap, nen giu nhan:
	 * <ul>
	 * <li>{@code P.M. / T / S / P / tr} (chat tay, cham ngon, vo day, moc day,
	 *     lay ren): hinh ve la chu viet tat TIENG ANH, nhan la tieng Viet - bo
	 *     nhan thi chi con moi chu "T" khong ai doan ra;
	 * <li>{@code ic_3_sharps / ic_3_flats}: hinh ve la dau thang/giang, nhan la
	 *     "Tang/Giam nua cung" - hai thu khac nhau;
	 * <li>{@code duration_32 / duration_64}: hinh ve la hinh NOT, nhan la ten
	 *     truong do ("Moc ba", "Moc bon").
	 * </ul>
	 * Va hai cho nguoc lai, nhan cang KHONG duoc bo vi no la thu duy nhat phan
	 * biet duoc hai lenh: {@code cg_piano_keys} dung chung cho ca "Dich len"
	 * lan "Dich xuong", {@code ic_music_triplet_24dp} dung chung cho "Chum ba"
	 * (hang 1) lan "Nhip lien ba" (hang 3).
	 */
	private static final int[] ICON_ONLY_LABELS = new int[] {
		R.string.ctxgrid_dyn_ppp,
		R.string.ctxgrid_dyn_pp,
		R.string.ctxgrid_dyn_p,
		R.string.ctxgrid_dyn_mp,
		R.string.ctxgrid_dyn_mf,
		R.string.ctxgrid_dyn_f,
		R.string.ctxgrid_dyn_ff,
		R.string.ctxgrid_dyn_fff,
	};

	/**
	 * O "Hop am" - o DUY NHAT cua bang nay khong chay bang mot action.
	 *
	 * <p>Ca app khong co {@code TGOpenChordDialogAction}: hop am chi mo duoc
	 * bang cach dua thang {@link TGChordDialogController} cho
	 * {@code TGActivity.openDialog}, vi hop thoai do doc track/o nhip/phach/be
	 * tu NGU CANH va lang im khong lam gi neu thieu mot trong bon. Nen o nay
	 * mang mot TEN DANH DAU thay cho actionName, va {@link #bind} nhan ra ten
	 * do roi di duong rieng.
	 *
	 * <p>CANH BAO - {@code TGBeatMenu}, {@code TGSelectedBeatMenu} va
	 * {@code TGSelectedNoteMenu} deu noi {@code R.id.add_chord} voi
	 * {@code TGTextDialogController}, tuc la "hop am" o cac trinh don do mo
	 * nham hop CHEN CHU. Do la loi san co cua chung, khong duoc chep sang day.
	 */
	private static final String ACTION_CHORD_DIALOG = TGChordDialogController.class.getName();

	/**
	 * O "Go loi" (T124) - o thu HAI cua bang nay khong chay bang mot action.
	 *
	 * <p>No khong LAM mot viec, no BAT MOT CHE DO: thanh go hien ra tren mep ban
	 * phim va o day cho toi khi nguoi dung bam Xong. Khong co action nao dien ta
	 * duoc viec do (mot action chay mot phat roi het), nen o nay mang mot TEN DANH
	 * DAU y nhu {@link #ACTION_CHORD_DIALOG} va {@link #bind} di duong rieng.
	 *
	 * <p>O {@code cg_lyrics} cu (dan ca bai qua hop thoai) GIU NGUYEN ngay ben
	 * canh - chu du an chot 29/11. Hai duong ghi vao CUNG mot chuoi loi nen khong
	 * the lech nhau.
	 */
	private static final String ACTION_LYRIC_BAR = TGLyricBarView.class.getName();

	/**
	 * HANG 1 - "Sua not dang chon": moi lenh doi mot thuoc tinh cua not/phach
	 * dang o duoi con tro.
	 *
	 * <p>Cuong do ({@code ppp..fff}) xep vao day chu khong thanh mot hang thu
	 * tu: brief T80 khong xep chung vao nhom nao, nhung cuong do la mot thuoc
	 * tinh CUA NOT dang chon y nhu luyen hay vibrato, nen day la cho dung.
	 * Bon muc truong do con lai ({@code 32}, {@code 64}, cham doi kep, lien ba)
	 * cung vay - chung doi truong do cua chinh not dang chon.
	 */
	private static final GridMenuItem[] ROW_NOTE = new GridMenuItem[] {
		new GridMenuItem(R.drawable.ic_tiednote_24dp, R.string.ctxgrid_tied_note, TGChangeTiedNoteAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_vibrato_24dp, R.string.ctxgrid_vibrato, TGChangeVibratoNoteAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_bend_24dp, R.string.ctxgrid_bend, TGOpenBendDialogAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_slide_24dp, R.string.ctxgrid_slide, TGChangeSlideNoteAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_hammer_24dp, R.string.ctxgrid_hammer, TGChangeHammerNoteAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_dead_24dp, R.string.ctxgrid_dead_note, TGChangeDeadNoteAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_ghost_24dp, R.string.ctxgrid_ghost_note, TGChangeGhostNoteAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_accentuated_24dp, R.string.ctxgrid_accentuated, TGChangeAccentuatedNoteAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_heavy_accentuated_24dp, R.string.ctxgrid_heavy_accentuated, TGChangeHeavyAccentuatedNoteAction.NAME),
		new GridMenuItem(R.drawable.cg_let_ring, R.string.ctxgrid_let_ring, TGChangeLetRingAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_harmonic_24dp, R.string.ctxgrid_harmonic, TGOpenHarmonicDialogAction.NAME),
		new GridMenuItem(R.drawable.cg_magic_wand, R.string.ctxgrid_grace, TGOpenGraceDialogAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_trill_24dp, R.string.ctxgrid_trill, TGOpenTrillDialogAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_tremolo_bar_24dp, R.string.ctxgrid_tremolo_bar, TGOpenTremoloBarDialogAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_tremolo_picking_24dp, R.string.ctxgrid_tremolo_picking, TGOpenTremoloPickingDialogAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_palm_mute_24dp, R.string.ctxgrid_palm_mute, TGChangePalmMuteAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_staccato_24dp, R.string.ctxgrid_staccato, TGChangeStaccatoAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_tapping_24dp, R.string.ctxgrid_tapping, TGChangeTappingAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_slapping_24dp, R.string.ctxgrid_slapping, TGChangeSlappingAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_popping_24dp, R.string.ctxgrid_popping, TGChangePoppingAction.NAME),
		new GridMenuItem(R.drawable.ic_effect_fade_in_24dp, R.string.ctxgrid_fade_in, TGChangeFadeInAction.NAME),
		new GridMenuItem(R.drawable.ic_3_sharps, R.string.ctxgrid_semitone_up, TGIncrementNoteSemitoneAction.NAME),
		new GridMenuItem(R.drawable.ic_3_flats, R.string.ctxgrid_semitone_down, TGDecrementNoteSemitoneAction.NAME),
		new GridMenuItem(R.drawable.cg_piano_keys, R.string.ctxgrid_shift_up, TGShiftNoteUpAction.NAME),
		new GridMenuItem(R.drawable.cg_piano_keys, R.string.ctxgrid_shift_down, TGShiftNoteDownAction.NAME),
		new GridMenuItem(R.drawable.duration_32, R.string.ctxgrid_duration_thirtysecond, TGSetThirtySecondDurationAction.NAME),
		new GridMenuItem(R.drawable.duration_64, R.string.ctxgrid_duration_sixtyfourth, TGSetSixtyFourthDurationAction.NAME),
		new GridMenuItem(R.drawable.ic_two_dotes, R.string.ctxgrid_duration_double_dotted, TGChangeDoubleDottedDurationAction.NAME),
		new GridMenuItem(R.drawable.ic_music_triplet_24dp, R.string.ctxgrid_duration_tuplet, TGOpenDivisionTypeDialogAction.NAME),
		GridMenuItem.withAttribute(R.drawable.dynamic_ppp, R.string.ctxgrid_dyn_ppp,
			TGChangeVelocityAction.NAME, "ppp",
			TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.PIANO_PIANISSIMO),
		GridMenuItem.withAttribute(R.drawable.dynamic_pp, R.string.ctxgrid_dyn_pp,
			TGChangeVelocityAction.NAME, "pp",
			TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.PIANISSIMO),
		GridMenuItem.withAttribute(R.drawable.dynamic_p, R.string.ctxgrid_dyn_p,
			TGChangeVelocityAction.NAME, "p",
			TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.PIANO),
		GridMenuItem.withAttribute(R.drawable.dynamic_mp, R.string.ctxgrid_dyn_mp,
			TGChangeVelocityAction.NAME, "mp",
			TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.MEZZO_PIANO),
		GridMenuItem.withAttribute(R.drawable.dynamic_mf, R.string.ctxgrid_dyn_mf,
			TGChangeVelocityAction.NAME, "mf",
			TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.MEZZO_FORTE),
		GridMenuItem.withAttribute(R.drawable.dynamic_f, R.string.ctxgrid_dyn_f,
			TGChangeVelocityAction.NAME, "f",
			TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.FORTE),
		GridMenuItem.withAttribute(R.drawable.dynamic_ff, R.string.ctxgrid_dyn_ff,
			TGChangeVelocityAction.NAME, "ff",
			TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.FORTISSIMO),
		GridMenuItem.withAttribute(R.drawable.dynamic_fff, R.string.ctxgrid_dyn_fff,
			TGChangeVelocityAction.NAME, "fff",
			TGDocumentContextAttributes.ATTRIBUTE_VELOCITY, TGVelocities.FORTE_FORTISSIMO),
	};

	/**
	 * HANG 2 - "Them vao ban nhac": lenh dat/doi cai gi o cho con tro dang dung.
	 *
	 * <p>Dau lang va xoa not van KHONG o day: the So cua chinh cua so nay da co
	 * ca hai. Nhung hop am, loi nhac va chen chu thi CO (T81) - thanh phu tung
	 * giu chung da bi go. Ba lenh do dung nghia "them mot thu gi do vao ban
	 * nhac" nen vao hang nay chu khong phai hang o nhip.
	 *
	 * <p>Nam lenh cuoi hang truoc gio KHONG CO duong vao nao (chung chi nam
	 * trong {@code menu_beat.xml}, ma trinh don do khong con cho mo) - chung
	 * khong co icon san nen dung o CHU, va {@link #orderByIcon} tu day chung ve
	 * cuoi hang.
	 */
	private static final GridMenuItem[] ROW_INSERT = new GridMenuItem[] {
		new GridMenuItem(R.drawable.cg_broom, R.string.ctxgrid_clean_beat, TGCleanBeatAction.NAME),
		new GridMenuItem(R.drawable.cg_arrows_down_up, R.string.ctxgrid_stroke, TGOpenStrokeDialogAction.NAME),
		// T81 - ba o tu thanh phu da go. Hop am KHONG di qua mot action: xem
		// ghi chu o ACTION_CHORD_DIALOG.
		new GridMenuItem(R.drawable.cg_chord, R.string.ctxgrid_chord, ACTION_CHORD_DIALOG),
		new GridMenuItem(R.drawable.cg_lyrics, R.string.ctxgrid_lyrics, TGOpenLyricsDialogAction.NAME),
		// T124 - go tung chu ngay tren ban nhac. Dat canh o dan ca bai o tren:
		// hai duong vao cua cung mot viec, nguoi dung phai thay ca hai cung luc.
		new GridMenuItem(R.drawable.cg_lyric_type, R.string.ctxgrid_lyric_typing, ACTION_LYRIC_BAR),
		new GridMenuItem(R.drawable.cg_text, R.string.ctxgrid_text, TGOpenTextDialogAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_move_beats_left, TGMoveBeatsLeftAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_move_beats_right, TGMoveBeatsRightAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_voice_auto, TGSetVoiceAutoAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_voice_up, TGSetVoiceUpAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_voice_down, TGSetVoiceDownAction.NAME),
	};

	/**
	 * HANG 3 - "O nhip va ban nhac": lenh tac dong len ca o nhip, ca be hoac ca
	 * bai, khong phai len mot not.
	 *
	 * <p>Them/xoa be KHONG co o day (hop danh sach track da lo), nhung DOI CHO
	 * be len/xuong thi co: hop danh sach track khong lam duoc viec do, nen day
	 * la duong vao duy nhat.
	 *
	 * <p>T81: copy/dan o nhip va thong tin bai tu thanh phu da go ve day -
	 * chung tac dong len CA O NHIP hoac CA BAI chu khong len mot not.
	 */
	private static final GridMenuItem[] ROW_MEASURE = new GridMenuItem[] {
		new GridMenuItem(R.drawable.cg_plus, R.string.ctxgrid_measure_add, TGOpenMeasureAddDialogAction.NAME),
		new GridMenuItem(R.drawable.cg_eraser, R.string.ctxgrid_measure_clean, TGOpenMeasureCleanDialogAction.NAME),
		new GridMenuItem(R.drawable.cg_cut, R.string.ctxgrid_measure_remove, TGOpenMeasureRemoveDialogAction.NAME),
		// T81 - hai o tu thanh phu da go, dat canh cac lenh o nhip khac.
		new GridMenuItem(R.drawable.cg_copy, R.string.ctxgrid_measure_copy, TGOpenMeasureCopyDialogAction.NAME),
		new GridMenuItem(R.drawable.cg_paste, R.string.ctxgrid_measure_paste, TGOpenMeasurePasteDialogAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_measure_first, TGGoFirstMeasureAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_measure_previous, TGGoPreviousMeasureAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_measure_next, TGGoNextMeasureAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_measure_last, TGGoLastMeasureAction.NAME),
		new GridMenuItem(0, R.string.compose_tool_remove_unused_voice, TGRemoveUnusedVoiceAction.NAME),
		new GridMenuItem(R.drawable.cg_speedometer, R.string.ctxgrid_tempo, TGOpenTempoDialogAction.NAME),
		new GridMenuItem(R.drawable.ic_time_signature_24dp, R.string.ctxgrid_time_signature, TGOpenTimeSignatureDialogAction.NAME),
		new GridMenuItem(R.drawable.cg_g_clef_musical, R.string.ctxgrid_clef, TGOpenClefDialogAction.NAME),
		new GridMenuItem(R.drawable.cg_flat_sharp, R.string.ctxgrid_key_signature, TGOpenKeySignatureDialogAction.NAME),
		new GridMenuItem(R.drawable.ic_music_triplet_24dp, R.string.ctxgrid_triplet_feel, TGOpenTripletFeelDialogAction.NAME),
		new GridMenuItem(R.drawable.ic_repeat_open_24dp, R.string.ctxgrid_repeat_open, TGRepeatOpenAction.NAME),
		new GridMenuItem(R.drawable.ic_repeat_close_24dp, R.string.ctxgrid_repeat_close, TGOpenRepeatCloseDialogAction.NAME),
		new GridMenuItem(R.drawable.ic_repeat_alternative_24dp, R.string.ctxgrid_repeat_alternative, TGOpenRepeatAlternativeDialogAction.NAME),
		new GridMenuItem(R.drawable.cg_arrow_line_up, R.string.ctxgrid_track_up, TGMoveTrackUpAction.NAME),
		new GridMenuItem(R.drawable.cg_arrow_line_down, R.string.ctxgrid_track_down, TGMoveTrackDownAction.NAME),
		// T81 - o cuoi cung tu thanh phu da go. Tac dong len CA BAI nen dat
		// cuoi nhom icon cua hang nay.
		new GridMenuItem(R.drawable.cg_user_list, R.string.ctxgrid_song_info, TGOpenSongInfoDialogAction.NAME),
	};

	/** {tieu de hang, cac o cua hang}. Cho duy nhat biet the Cong cu co gi. */
	private static final int[] ROW_TITLES = new int[] {
		R.string.compose_tools_row_note,
		R.string.compose_tools_row_insert,
		R.string.compose_tools_row_measure,
	};

	private static final GridMenuItem[][] ROWS = new GridMenuItem[][] {
		ROW_NOTE, ROW_INSERT, ROW_MEASURE,
	};

	public TGToolsPaneView(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.setOrientation(VERTICAL);
	}

	@Override
	protected void onFinishInflate() {
		super.onFinishInflate();
		this.build();
	}

	private int dp(int value) {
		return Math.round(value * this.getResources().getDisplayMetrics().density);
	}

	/**
	 * Dung lai ca ba hang tu dau.
	 *
	 * <p>Goi tu {@link #onFinishInflate}, tuc la tu
	 * {@code TGComposeWindowView.buildContent} - nen moi lan cum cua so bi thoi
	 * lai (doi che do sang/toi) la mau o day cung duoc doc lai. BAY 41 / T59.
	 */
	private void build() {
		this.removeAllViews();

		int ink = this.themeColor(
			com.google.android.material.R.attr.colorOnSurface, 0xFF202020);
		int inkTitle = this.themeColor(
			com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFF606060);

		for(int index = 0; index < ROWS.length; index ++) {
			if( index > 0 ) {
				this.addView(this.buildSeparator());
			}
			this.addView(this.buildTitle(ROW_TITLES[index], inkTitle));
			this.addView(this.buildRow(ROWS[index], ink));
		}
	}

	private View buildSeparator() {
		View line = new View(this.getContext());
		line.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, Math.max(1, this.dp(1) / 2)));
		// Mot mau xam nua trong suot an duoc tren ca hai che do - khong can doc
		// theme, va khong co token nao cua Material dung cho vach mong nay.
		line.setBackgroundColor(0x22888888);
		return line;
	}

	private TextView buildTitle(int titleResId, int color) {
		TextView title = new TextView(this.getContext(), null, 0, R.style.TGComposeToolRowTitle);
		// Style cho be rong/chieu cao khong duoc doc khi tao bang ma - xem
		// ghi chu o CELL_WIDTH_DP.
		title.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
		title.setText(titleResId);
		title.setTextColor(color);
		return title;
	}

	/**
	 * Mot hang = {@code HorizontalScrollView} boc mot hang ngang cac o.
	 *
	 * <p>{@code HorizontalScrollView} tu co da (fling) san, nen "vuot co da"
	 * khong can viet gi them. Tat thanh cuon ({@code setHorizontalScrollBarEnabled})
	 * vi mot vach cuon trong hang 48dp an mat mot phan nhan, con da thi van con.
	 */
	private View buildRow(GridMenuItem[] items, int ink) {
		HorizontalScrollView scroller = new HorizontalScrollView(this.getContext());
		scroller.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, this.dp(ROW_HEIGHT_DP)));
		scroller.setHorizontalScrollBarEnabled(false);
		// Chi lia bong khi hang DAI hon cho: hang 2 chi co bay o nen o man hinh
		// rong no khong day man, va mot vet bong o hang khong cuon duoc la bao
		// nham rang con cai gi ben phai.
		scroller.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

		LinearLayout row = new LinearLayout(this.getContext());
		row.setOrientation(HORIZONTAL);
		// `wrap_content` be ngang: do la cai cho hang DAI hon cua so va vuot
		// ngang duoc. Dat `match_parent` la hang bi bop vua cua so va het vuot.
		row.setLayoutParams(new ViewGroup.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, this.dp(ROW_HEIGHT_DP)));

		for(GridMenuItem item : this.orderByIcon(items)) {
			row.addView(this.buildCell(item, ink));
		}
		scroller.addView(row);

		return scroller;
	}

	/**
	 * Day cac o CO ICON len dau hang, giu nguyen thu tu tuong doi trong tung
	 * nhom (xep ON DINH).
	 *
	 * <p>Vi sao: nhan o day chi 9sp va co the dai hai dong - phai DOC moi hieu.
	 * Icon thi nhin la hieu. Mat chay vao hang tu ben trai, nen de phan
	 * nhin-la-hieu o ngay cho mat cham dau tien thi tim nhanh hon, con cac o
	 * chi-co-chu don ve cuoi - cho nguoi nao chiu doc.
	 *
	 * <p>Xep LUC DUNG hang chu khong xep tay trong bang: nguoi them o moi sau
	 * nay chi can viet them mot dong vao dung nhom y nghia cua no, khong phai
	 * nho luat nay - no tu dung.
	 */
	/**
	 * O nay co thuoc dien "chi hien icon" khong - cho DUY NHAT tra loi cau hoi
	 * do. Xem {@link #ICON_ONLY_LABELS}.
	 *
	 * <p>Chu y: o chi-hien-icon VAN la o CO icon, nen {@link #orderByIcon} van
	 * xep no vao nhom dau hang, khong phai nhom cuoi.
	 */
	private boolean isIconOnly(int labelResId) {
		for(int iconOnlyLabel : ICON_ONLY_LABELS) {
			if( iconOnlyLabel == labelResId ) {
				return true;
			}
		}
		return false;
	}

	private GridMenuItem[] orderByIcon(GridMenuItem[] items) {
		GridMenuItem[] ordered = new GridMenuItem[items.length];
		int next = 0;
		for(GridMenuItem item : items) {
			if( item.getIconResId() != 0 ) {
				ordered[next ++] = item;
			}
		}
		for(GridMenuItem item : items) {
			if( item.getIconResId() == 0 ) {
				ordered[next ++] = item;
			}
		}
		return ordered;
	}

	/**
	 * Mot o cong cu. Ba dang, theo dung thu tu uu tien:
	 * <ul>
	 * <li>o trong {@link #ICON_ONLY_LABELS}: CHI icon 24dp, khong chu;
	 * <li>o co icon: icon 16dp + nhan duoi;
	 * <li>o khong co icon: CHI nhan chu (quyet dinh cua quan ly, brief T80 muc
	 *     4.2 - icon tu nghi ma nguoi dung khong doan ra thi te hon chu).
	 * </ul>
	 *
	 * <p>Ca ba dang deu mang ten day du o {@code contentDescription} va
	 * {@link TooltipCompat} - y nhu cac phim cua the So (T78). Voi dang thu
	 * nhat day la cho DUY NHAT con ten, nen dung bo.
	 */
	private View buildCell(GridMenuItem item, int ink) {
		String name = this.getResources().getString(item.getLabelResId());

		if( item.getIconResId() != 0 && this.isIconOnly(item.getLabelResId()) ) {
			return this.buildIconOnlyCell(item, name, ink);
		}
		return this.buildLabelledCell(item, name, ink);
	}

	/**
	 * O chi-hien-icon. La {@link ImageView}, KHONG phai {@code TextView}.
	 *
	 * <h3>Vi sao khong dung {@code TextView} voi nhan rong</h3>
	 * Da lam the va da DO duoc la sai. {@code TextView} co nhan rong VAN chua
	 * san cho cho mot dong chu ben duoi hinh ve, va {@code gravity=center} can
	 * giua ca cum <i>hinh ve + dem + dong chu rong</i> - nen rieng hinh ve bi
	 * day len nua chieu cao cua dong rong do. Do tren may (mat do 280): o co
	 * nhan co tam cum muc o y=501..506, o chi-icon o y=490 - lech 16 diem anh,
	 * tam o chi-icon treo len tren, duoi trong mot khoang.
	 *
	 * <p>{@code ImageView} khong co dong chu nao de chua cho, nen hinh ve nam
	 * giua THAT. Khong vá bang {@code paddingBottom} cong them: con so do phu
	 * thuoc co chu va mat do may, doi phong la lech lai, va nguoi sau khong
	 * hieu no o dau ra.
	 *
	 * <h3>Phai tu dat lai nhung thu style {@code TGComposeTool} von cho</h3>
	 * Style do chi ap cho {@code TextView}. Doi sang {@code ImageView} la rot
	 * het, nen o day dat tay lai dung tung mon: be rong/cao, nen gon song khi
	 * cham, {@code clickable}, {@code focusable}, va can giua.
	 *
	 * <p>Co hinh ve dat bang DEM DOI XUNG hai ben chu khong bang
	 * {@code setBounds}: {@code ImageView} bo qua {@code setBounds} (no tu dat
	 * lai theo {@code scaleType}). Dem doi xung co mot tinh chat dang gia: du
	 * con so co sai thi hinh ve cung chi SAI CO, khong bao gio lech tam.
	 */
	private View buildIconOnlyCell(GridMenuItem item, String name, int ink) {
		ImageView cell = new ImageView(this.getContext());

		cell.setLayoutParams(new LinearLayout.LayoutParams(
				this.dp(CELL_WIDTH_DP), LinearLayout.LayoutParams.MATCH_PARENT));
		cell.setScaleType(ImageView.ScaleType.FIT_CENTER);

		int box = this.dp(CELL_ICON_ONLY_SIZE_DP);
		int padHorizontal = Math.max(0, (this.dp(CELL_WIDTH_DP) - box) / 2);
		int padVertical = Math.max(0, (this.dp(ROW_HEIGHT_DP) - box) / 2);
		cell.setPadding(padHorizontal, padVertical, padHorizontal, padVertical);

		// `?attr/selectableItemBackground` cua AppCompat - DUNG cai style
		// TGComposeTool dang cho o thuong, de gon song khi cham giong het nhau.
		cell.setBackgroundResource(this.themeAttrResId(
			androidx.appcompat.R.attr.selectableItemBackground));
		cell.setClickable(true);
		cell.setFocusable(true);

		// Bo chu hien ra KHONG phai bo ten: day la cho duy nhat con ten cua o.
		cell.setContentDescription(name);
		TooltipCompat.setTooltipText(cell, name);

		Drawable icon = ContextCompat.getDrawable(this.getContext(), item.getIconResId());
		if( icon != null ) {
			icon = icon.mutate();
			// BAY 41 - y nhu o thuong: vector mot mau #000000, khong to lai thi
			// che do TOI gan nhu mat hinh.
			icon.setTint(ink);
			cell.setImageDrawable(icon);
		}

		this.bind(cell, item);

		return cell;
	}

	/** O thuong: icon 16dp + nhan duoi, hoac chi nhan chu neu khong co icon. */
	private View buildLabelledCell(GridMenuItem item, String name, int ink) {
		TextView cell = new TextView(this.getContext(), null, 0, R.style.TGComposeTool);

		// Style cho be rong/chieu cao khong duoc doc khi tao bang ma - xem
		// ghi chu o CELL_WIDTH_DP.
		cell.setLayoutParams(new LinearLayout.LayoutParams(
				this.dp(CELL_WIDTH_DP), LinearLayout.LayoutParams.MATCH_PARENT));
		cell.setText(name);
		cell.setTextColor(ink);
		cell.setContentDescription(name);
		TooltipCompat.setTooltipText(cell, name);

		if( item.getIconResId() != 0 ) {
			Drawable icon = ContextCompat.getDrawable(this.getContext(), item.getIconResId());
			if( icon != null ) {
				icon = icon.mutate();
				// Cac icon cua luoi deu la vector MOT MAU #000000 (T60), nen
				// khong to lai thi o che do TOI chung gan nhu bien mat. To bang
				// DUNG mau chu cua o de icon va nhan di cung nhau.
				icon.setTint(ink);
				icon.setBounds(0, 0, this.dp(CELL_ICON_SIZE_DP), this.dp(CELL_ICON_SIZE_DP));
				cell.setCompoundDrawables(null, icon, null, null);
			}
		}

		this.bind(cell, item);

		return cell;
	}

	/**
	 * Noi mot o voi lenh cua no.
	 *
	 * <p>Dung {@code TGActionProcessorListener} - DUNG mau da chay cua the So
	 * ({@code TGComposeWindowView.bindKey}) va cua cac trinh don
	 * ({@code TGMenuBase.createActionProcessor}), nen interceptor, hoan tac va
	 * cap nhat giao dien khong mat gi.
	 *
	 * <p>Tui thuoc tinh (BAY 29) do vao bang {@code setAttribute}:
	 * {@code fillActionContext} ap tui nay SAU khi ngu canh mac dinh da dien
	 * san, nen no ghi de duoc gia tri theo con tro.
	 */
	private void bind(View cell, GridMenuItem item) {
		if( ACTION_LYRIC_BAR.equals(item.getActionName()) ) {
			// T124 - bat che do go loi. Khong di qua TGActionProcessor: khong co
			// action nao o day, va mot action thi post-execution listener
			// TGHideSoftInputListener se dong ngay cai ban phim vua mo.
			final TGActivity activity = (TGActivity) this.getContext();
			cell.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View view) {
					View found = activity.findViewById(R.id.tgLyricBar);
					if( found instanceof TGLyricBarView ) {
						((TGLyricBarView) found).start(
							TGSongViewController.getInstance(activity.findContext()));
					}
				}
			});
			return;
		}
		if( ACTION_CHORD_DIALOG.equals(item.getActionName()) ) {
			// Hop am khong co action - xem ghi chu o ACTION_CHORD_DIALOG. Mot
			// controller MOI cho moi lan bam: controller giu tham chieu toi cac
			// view cua lan mo truoc. Di qua `openDialog` (chu khong goi thang
			// `showDialog`) de duoc dung mot duong voi nut cu tren thanh phu:
			// `TGOpenDialogAction` dien san ngu canh theo con tro, con
			// `TGActivity` thi khoa thanh cong cu lai trong luc hop mo.
			final TGActivity activity = (TGActivity) this.getContext();
			cell.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View view) {
					activity.openDialog(new TGChordDialogController());
				}
			});
			return;
		}

		TGContext context = TGApplicationUtil.findContext(this);
		TGActionProcessorListener processor =
			new TGActionProcessorListener(context, item.getActionName());

		for(Map.Entry<String, Object> attribute : item.getAttributes().entrySet()) {
			processor.setAttribute(attribute.getKey(), attribute.getValue());
		}
		cell.setOnClickListener(processor);
	}

	/** Ma tai nguyen ma mot {@code ?attr/...} cua theme dang tro toi. */
	private int themeAttrResId(int attr) {
		TypedArray values = this.getContext().getTheme().obtainStyledAttributes(new int[] { attr });
		try {
			return values.getResourceId(0, 0);
		} finally {
			values.recycle();
		}
	}

	private int themeColor(int attr, int fallback) {
		TypedArray values = this.getContext().getTheme().obtainStyledAttributes(new int[] { attr });
		try {
			return values.getColor(0, fallback);
		} finally {
			values.recycle();
		}
	}
}
