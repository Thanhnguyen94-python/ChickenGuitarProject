package app.chickenguitar.android.view.metronom

import android.widget.ImageButton
import android.widget.Toast
import app.chickenguitar.action.TGActionManager
import app.chickenguitar.android.R
import app.chickenguitar.android.activity.TGActivity

import app.chickenguitar.editor.action.transport.TGTransportMetronomeAction
import app.chickenguitar.player.base.MidiPlayer
import app.chickenguitar.util.TGContext

class TGMetronomeManager(
    private val activity: TGActivity,
    private val context: TGContext
) {
    private lateinit var metronomeButton: ImageButton

    fun setup() {
        metronomeButton = activity.findViewById(R.id.action_transport_metronome)
        updateIcon()

        // Click bình thường: bật/tắt metronome
        metronomeButton.setOnClickListener {
            TGActionManager.getInstance(context).execute(TGTransportMetronomeAction.NAME)
            metronomeButton.postDelayed({
                updateIcon()
                val isEnabled = MidiPlayer.getInstance(context).isMetronomeEnabled
                val status = if (isEnabled) activity.getString(R.string.metronome_status_on) else activity.getString(R.string.metronome_status_off)
                Toast.makeText(activity, activity.getString(R.string.metronome_status_toast, status), Toast.LENGTH_SHORT).show()
            }, 8)
        }

        // T57 - KHONG con nhan giu o day.
        //
        // Truoc T57 nut nay ganh hai viec: bam = bat/tat tieng go nhip cua bai,
        // nhan giu = mo ca bang "May go nhip" (nhip do rieng, so chi nhip, am
        // thanh, am luong, den bao phach). Mot nut hai viec thi viec thu hai
        // khong co gi tren man hinh noi la no ton tai - dung kieu "tinh nang
        // khong ai thay thi bang khong co" ma CLAUDE.md noi toi.
        //
        // Nay bang "May go nhip" co hai duong vao NHIN THAY DUOC: trinh don
        // tran cua thanh chinh (TGMainMenu) va nut trong hop thoai Doi nhip do
        // (TGTempoDialog) - dung cho no thuoc ve.
    }

    fun updateIcon() {
        val isEnabled = MidiPlayer.getInstance(context).isMetronomeEnabled
        val resId = if (isEnabled) R.drawable.cg_metronome_on else R.drawable.cg_metronome
        metronomeButton.setImageResource(resId)
    }
}