package app.chickenguitar.android.manager.shortcut

import android.view.KeyEvent
import app.chickenguitar.action.TGActionManager
import app.chickenguitar.android.action.impl.caret.TGGoDownAction
import app.chickenguitar.android.action.impl.caret.TGGoLeftAction
import app.chickenguitar.android.action.impl.caret.TGGoRightAction
import app.chickenguitar.android.action.impl.caret.TGGoUpAction
import app.chickenguitar.android.action.impl.gui.TGBackAction
import app.chickenguitar.android.action.impl.shortcuts.TGShortcutsHelpAction
import app.chickenguitar.android.action.impl.storage.TGSaveDocumentAction
import app.chickenguitar.android.action.impl.track.TGOpenLyricsDialogAction
import app.chickenguitar.android.action.impl.transport.TGTransportPlayAction
import app.chickenguitar.android.activity.TGActivity
import app.chickenguitar.android.view.dialog.text.TGTextDialogController
import app.chickenguitar.android.view.tablature.TGSongViewController
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsDialogController
import app.chickenguitar.editor.action.TGActionProcessor
import app.chickenguitar.editor.action.duration.TGChangeDottedDurationAction
import app.chickenguitar.editor.action.duration.TGDecrementDurationAction
import app.chickenguitar.editor.action.duration.TGIncrementDurationAction
import app.chickenguitar.editor.action.edit.TGUndoAction
import app.chickenguitar.editor.action.effect.TGChangeLetRingAction
import app.chickenguitar.editor.action.effect.TGChangePalmMuteAction
import app.chickenguitar.editor.action.effect.TGChangeVibratoNoteAction
import app.chickenguitar.editor.action.note.TGChangeTiedNoteAction
import app.chickenguitar.editor.action.note.TGDecrementNoteSemitoneAction
import app.chickenguitar.editor.action.note.TGDeleteNoteOrRestAction
import app.chickenguitar.editor.action.note.TGIncrementNoteSemitoneAction
import app.chickenguitar.editor.action.note.TGInsertRestBeatAction
import app.chickenguitar.editor.action.note.TGSetNoteFretNumberAction
import app.chickenguitar.editor.action.note.TGShiftNoteDownAction
import app.chickenguitar.editor.action.note.TGShiftNoteUpAction

/**
 * Handles all keyboard shortcuts for TGActivity.
 * To add a new shortcut, simply add a new branch in [handleKeyDown].
 */
class TGShortcutManager(private val activity: TGActivity) {

    /**
     * Dang o che do go loi (T124) khong.
     *
     * Hoi THANG `TGSongView.isLyricTypingActive()` - dung cai ma
     * `TGSongViewGestureDetector` dang hoi, va ham do chi chuyen tiep cau hoi
     * cho `TGLyricBarView.isActive()`. Mot co duy nhat, khong co ban sao nao o
     * day de phai nho dong bo.
     */
    private fun isLyricTypingActive(): Boolean {
        val songView = TGSongViewController.getInstance(activity.findContext()).songView
        return (songView != null && songView.isLyricTypingActive)
    }

    /**
     * @return true if the key event was handled, false otherwise.
     */
    fun handleKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        // T124 - DANG GO LOI thi KHONG mot phim tat nao duoc chay. Do duoc tren
        // may that (may bang co ban phim cung roi, `show_ime_with_hard_keyboard
        // = 0` nen khong co ban phim mem): o nhap chu rong roi ma bam Backspace
        // them mot cai la `TextView.onKeyDown` tra `false`, phim noi len toi
        // `TGActivity.onKeyDown` va `TGDeleteNoteOrRestAction` XOA LUON NOT
        // NHAC - nguoi dung dang nhin o chu nen khong he biet.
        //
        // Chan o DAY chu khong o `TGLyricBarView`: day la cho DUY NHAT moi phim
        // tat phai di qua. Va o day moi thay het be rong cua lo hong - khong chi
        // Backspace ma ca ESCAPE (`TGBackAction`), TAB (`TGInsertRestBeatAction`
        // - chen dau lang), DPAD len/xuong, va ca PHIM SO: go chu "Verse 1" thi
        // so 1 chay vao `TGSetNoteFretNumberAction`. Va duoi cung: ai them mot
        // phim tat moi ngay mai cung duoc chan san, khong phai nho gi.
        if (isLyricTypingActive()) {
            return false
        }

        val tgActionManager = TGActionManager.getInstance(activity.findContext())

        // ----- Ctrl + X shortcuts -----
        if (event.isCtrlPressed) {
            when (keyCode) {
                KeyEvent.KEYCODE_S -> {
                    tgActionManager.execute(TGSaveDocumentAction.NAME)
                    return true
                }
                KeyEvent.KEYCODE_SLASH -> {
                    tgActionManager.execute(TGShortcutsHelpAction.NAME)
                    return true
                }
                KeyEvent.KEYCODE_V -> {
                    TGViewOptionsDialogController().showDialog(activity, null)
                    return true
                }
                KeyEvent.KEYCODE_Z -> {
                    tgActionManager.execute(TGUndoAction.NAME)
                    return true
                }
            }
        }

        // ----- Shift + X shortcuts -----
        if (event.isShiftPressed) {
            when (keyCode) {
                // T85 - Shift+O (mo luoi cong cu nhan-giu) DA BO cung voi
                // luoi. Day la duong vao THU HAI cua luoi, brief T85 khong
                // nhac toi; no khong he duoc ghi trong bang phim tat
                // (view_shortcuts_help_dialog.xml) nen khong hua gi voi nguoi
                // dung. Phim O nay do lai TRONG - dung cho ai can.
                KeyEvent.KEYCODE_DPAD_UP -> {
                    tgActionManager.execute(TGShiftNoteUpAction.NAME)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    tgActionManager.execute(TGShiftNoteDownAction.NAME)
                    return true
                }
                KeyEvent.KEYCODE_MINUS, KeyEvent.KEYCODE_Q -> {
                    tgActionManager.execute(TGDecrementNoteSemitoneAction.NAME)
                    return true
                }
                KeyEvent.KEYCODE_EQUALS, KeyEvent.KEYCODE_A -> {
                    tgActionManager.execute(TGIncrementNoteSemitoneAction.NAME)
                    return true
                }
            }
        }

        // ----- Single key shortcuts (no modifier) -----
        when (keyCode) {
            KeyEvent.KEYCODE_ESCAPE -> {
                val backAction = TGActionProcessor(activity.findContext(), TGBackAction.NAME)
                backAction.setAttribute(TGBackAction.ATTRIBUTE_ACTIVITY, activity)
                backAction.process()
                return true
            }
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_G -> {
                tgActionManager.execute(TGTransportPlayAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_T -> {
                activity.openDialog(TGTextDialogController())
                return true
            }
            KeyEvent.KEYCODE_L -> {
                tgActionManager.execute(TGOpenLyricsDialogAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_DPAD_UP -> {
                tgActionManager.execute(TGGoUpAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                tgActionManager.execute(TGGoDownAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                tgActionManager.execute(TGGoLeftAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                tgActionManager.execute(TGGoRightAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_DEL -> {
                tgActionManager.execute(TGDeleteNoteOrRestAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_TAB -> {
                tgActionManager.execute(TGInsertRestBeatAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_MINUS, KeyEvent.KEYCODE_Q -> {
                tgActionManager.execute(TGDecrementDurationAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_EQUALS, KeyEvent.KEYCODE_A -> {
                tgActionManager.execute(TGIncrementDurationAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_PERIOD -> {
                tgActionManager.execute(TGChangeDottedDurationAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_D -> {
                tgActionManager.execute(TGDeleteNoteOrRestAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_I -> {
                tgActionManager.execute(TGChangeLetRingAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_N -> {
                tgActionManager.execute(TGChangeTiedNoteAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_P -> {
                tgActionManager.execute(TGChangePalmMuteAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_V -> {
                tgActionManager.execute(TGChangeVibratoNoteAction.NAME)
                return true
            }
        }

        // ----- Number keys (fret numbers) -----
        if (keyCode in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9) {
            val fret = keyCode - KeyEvent.KEYCODE_0
            tgActionManager.execute(TGSetNoteFretNumberAction.getActionName(fret))
            return true
        }

        // Not handled
        return false
    }
}