package app.chickenguitar.android.view.tablature

import android.content.res.Resources
import android.graphics.Color
import androidx.annotation.ColorRes
import app.chickenguitar.android.R
import app.chickenguitar.android.application.TGApplication
import app.chickenguitar.android.view.dialog.viewoptions.TGSongColorPrefs
import app.chickenguitar.graphics.control.TGLayoutStyles
import app.chickenguitar.ui.resource.UIColorModel
import app.chickenguitar.ui.resource.UIFontModel

/**
 * Kich thuoc + phong chu + MAU cua to nhac tren man hinh.
 *
 * T45a: mau khong con ghi cung o day nua. Truoc day `backgroundColor` la
 * (255,255,255) va `foregroundColor` la (0,0,0) viet thang trong Kotlin, nen
 * ban dem ca app chuyen sang toi ma to nhac van TRANG LOA giua man hinh.
 *
 * Nay moi mau doc tu `res/values/colors.xml` (ten `song_*`), va Android tu lay
 * ban `res/values-night/` khi may o che do toi - khong co cho nao trong ma
 * Kotlin phai hoi "dang sang hay toi". Mot nguon duy nhat, khong co danh sach
 * thu hai de lech nhau.
 *
 * Doi che do GIUA LUC CHAY: `TGActivity` khai `android:configChanges=...|uiMode`
 * nen Activity KHONG bi dung lai, va lop nay la mot phan cua singleton
 * `TGSongViewController`. Vi vay phai co ai goi lai [loadColors] - duong do la
 * `TGActivity.onConfigurationChanged` -> `TGSongViewController.reloadColors()`.
 *
 * KHONG lien quan toi xuat PDF/in: `PDFSongWriter` dung `PDFLayoutStyles` rieng
 * (den tren trang trang) va khong bao gio di qua lop nay. Nen ban in khong bao
 * gio ra nen den du may dang o che do toi.
 */
class TGSongViewStyles(resources: Resources) : TGLayoutStyles() {
    init {
        isBufferEnabled = false

        trackSpacing = 5f
        firstTrackSpacing = 15f
        firstMeasureSpacing = 5f

        stringSpacing = 10f
        scoreLineSpacing = 8f

        minBufferSeparator = 20f
        minTopSpacing = 10f
        minScoreTabSpacing = 5f

        firstNoteSpacing = 10f
        measureLeftSpacing = 15f
        measureRightSpacing = 15f
        clefSpacing = 30f
        keySignatureSpacing = 15f
        timeSignatureSpacing = 15f

        chordFretIndexSpacing = 8f
        chordStringSpacing = 5f
        chordFretSpacing = 6f
        chordNoteSize = 4f
        chordLineWidth = 0f
        repeatEndingSpacing = 20f
        textSpacing = 15f
        markerSpacing = 15f
        loopMarkerSpacing = 5f
        divisionTypeSpacing = 10f
        pickStrokeSpacing = 8f
        bendSpacing = 8f
        effectSpacing = 8f

        lineWidths = floatArrayOf(0.5f, 1.5f, 2.5f, 3.5f, 4.5f, 5.5f)
        durationWidths = floatArrayOf(30f, 25f, 21f, 20f, 19f, 18f)

        defaultFont = UIFontModel("sans-serif", 8f, false, false)
        noteFont = UIFontModel("sans-serif", 9f, true, false)
        lyricFont = UIFontModel("sans-serif", 8f, false, false)
        textFont = UIFontModel("sans-serif", 8f, false, false)
        markerFont = UIFontModel("sans-serif", 8f, false, false)
        graceFont = UIFontModel("sans-serif", 6f, false, false)
        chordFont = UIFontModel("sans-serif", 8f, false, false)
        chordFretFont = UIFontModel("sans-serif", 8f, false, false)

        loadColors(resources)
    }

    /**
     * Doc lai ca bo mau theo che do dang hien hanh.
     *
     * Goi xong thi CHUA du: `TGResources` giu mot ban sao cua cac mau da dung
     * (xem `TGLayout.loadStyles` -> `TGResources.load`), nen phai nap lai bo cuc
     * roi xin ve lai anh dem. `TGSongViewController.reloadColors()` lam dung
     * chuoi do - dung goi thang ham nay tu cho khac.
     */
    fun loadColors(resources: Resources) {
        // T46: sau mau duoi day nguoi dung doi duoc (hop thoai "Mau ban nhac").
        // `userColor` tra ve lua chon cua nguoi dung cho CHE DO DANG HIEN, hoac
        // gia tri trong colors.xml neu ho chua chon gi. Danh sach cac doi tuong
        // doi duoc nam o MOT cho: TGSongColorPrefs.ITEMS.
        foregroundColor = userColor(resources, TGSongColorPrefs.INK)
        backgroundColor = userColor(resources, TGSongColorPrefs.PAPER)

        lineColor = userColor(resources, TGSongColorPrefs.LINE)
        lineColorInvalid = color(resources, R.color.song_line_invalid)

        // Hai mau KHAC NHAU cho not khuong nhac va so ngan tab la quyet dinh cua
        // chu du an: nhin la phan biet duoc ngay dang doc dong nao. Nguoi dung
        // doi duoc hai mau nay, nhung van la HAI muc rieng - khong co duong nao
        // gop chung lam mot.
        scoreNoteColor = userColor(resources, TGSongColorPrefs.SCORE_NOTE)
        tabNoteColor = userColor(resources, TGSongColorPrefs.TAB_NOTE)

        playNoteColor = color(resources, R.color.song_play_note)

        // Dau doan lap A/B tren ban nhac (TGMeasureImpl.paintLoopMarker) - T41
        // viec 4. Truoc day ca hai deu DEN, thua ke tu TuxGuitar may tinh: tren
        // man hinh no hien ra la mot o vuong den sat mep tren o nhip, nhin y nhu
        // rac anh dem (BAY 28). Nay dung mau cua hai dau A/B tren ban dieu khien
        // (TGPlayDeckView): xanh cho dau A, ho phach cho dau B. Hai mau khac
        // nhau nen nhin la biet dau nao mo doan lap, dau nao dong.
        loopSMarkerColor = color(resources, R.color.song_loop_marker_start)
        loopEMarkerColor = color(resources, R.color.song_loop_marker_end)

        measureNumberColor = userColor(resources, TGSongColorPrefs.MEASURE_NUMBER)

        // T45b: o vuong con tro. Truoc day KHONG AI dat mau nay nen con tro ve
        // bang mau mac dinh cua painter (den) - o che do toi no chim han vao
        // go cam. Con tro la "cho ban dang dung", nen no dung dung vai tro cua
        // mau nhan: ho phach. Be khac thi dung sac thep de con phan biet.
        caretColor = color(resources, R.color.song_caret)
        caretColorOtherVoice = color(resources, R.color.song_caret_other_voice)
    }

    private fun color(resources: Resources, @ColorRes id: Int): UIColorModel {
        val argb = resources.getColor(id, null)
        return UIColorModel(Color.red(argb), Color.green(argb), Color.blue(argb))
    }

    /**
     * T46: mau nguoi dung chon cho doi tuong nay, hoac mau trong colors.xml neu
     * ho chua chon gi.
     *
     * Context lay tu `TGApplication` chu khong tu Activity: lop nay la mot phan
     * cua singleton `TGSongViewController`, no song qua moi Activity. Va bo
     * Resources truyen vao day CHINH la bo ma `TGSongColorPrefs` hoi "dang sang
     * hay toi" - mot nguon duy nhat, nen mau mac dinh va mau nguoi dung khong
     * bao gio den tu hai che do khac nhau.
     */
    private fun userColor(resources: Resources, item: TGSongColorPrefs.Item): UIColorModel {
        val argb = TGSongColorPrefs.getEffectiveColor(
            TGApplication.getAppContext(), resources, item)
        return UIColorModel(Color.red(argb), Color.green(argb), Color.blue(argb))
    }
}
