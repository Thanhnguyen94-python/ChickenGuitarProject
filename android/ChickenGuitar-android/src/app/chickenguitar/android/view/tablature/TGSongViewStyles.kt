package app.chickenguitar.android.view.tablature

import app.chickenguitar.graphics.control.TGLayoutStyles
import app.chickenguitar.ui.resource.UIColorModel
import app.chickenguitar.ui.resource.UIFontModel

class TGSongViewStyles : TGLayoutStyles() {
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
        
        foregroundColor = UIColorModel(0, 0, 0)
        backgroundColor = UIColorModel(255, 255, 255)
        
        lineColor = UIColorModel(80, 80, 80)
        lineColorInvalid = UIColorModel(205, 0, 0)
        
        scoreNoteColor = UIColorModel(0, 51, 153)
        tabNoteColor = UIColorModel(0, 153, 51)
        
        playNoteColor = UIColorModel(255, 0, 0)
        // Dau doan lap A/B tren ban nhac (TGMeasureImpl.paintLoopMarker) - T41 viec 4.
        // Truoc day ca hai deu DEN, thua ke tu TuxGuitar may tinh: tren man hinh
        // no hien ra la mot o vuong den sat mep tren o nhip, nhin y nhu rac anh
        // dem (BAY 28). Nay lay dung mau cua hai dau A/B tren ban dieu khien
        // (TGPlayDeckView): xanh 0xFF66BB6A cho dau A, cam 0xFFFFB300 cho dau B.
        // Hai mau khac nhau nen nhin la biet dau nao mo doan lap, dau nao dong.
        loopSMarkerColor = UIColorModel(102, 187, 106)
        loopEMarkerColor = UIColorModel(255, 179, 0)
        measureNumberColor = UIColorModel(255, 0, 0)
    }
}
