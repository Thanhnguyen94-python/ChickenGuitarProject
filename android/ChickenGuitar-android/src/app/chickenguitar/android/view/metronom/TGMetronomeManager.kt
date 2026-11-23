package app.chickenguitar.android.view.metronom

import android.widget.ImageButton
import app.chickenguitar.android.R
import app.chickenguitar.android.activity.TGActivity
import app.chickenguitar.android.view.dialog.metronome.TGMetronomeDialogController
import app.chickenguitar.util.TGContext

/**
 * Nut nhip tren thanh cong cu chung.
 *
 * <h3>Mot nut MOT viec: mo bang May go nhip</h3>
 * T57 da bo cu chi "nhan giu 2 giay" (mot nut hai viec, viec thu hai khong co
 * gi tren man hinh noi la no ton tai). T57b chot NOT cua hai viec do o lai
 * thanh cong cu:
 *
 * - **Bat/tat tieng go nhip CHAY THEO BAI** da co nut rieng trong ban dieu
 *   khien che do Phat ([app.chickenguitar.android.view.play.TGPlayDeckView],
 *   nut BTN_METRONOME) - nut do con to sang theo trang thai. Lam them mot nut
 *   bat/tat nua tren thanh cong cu la hai nut cung mot viec, va hai cho phai
 *   dong bo trang thai voi nhau.
 * - Cai thieu o thanh cong cu la **may go nhip RIENG**: nguoi dung bat nhip de
 *   tap mot thu gi do, khong dinh dang gi toi bai dang mo. Truoc T57 bang do
 *   chi mo duoc bang cu chi nhan giu ma khong ai bao.
 *
 * Nen nut nay bam mot cai la mo thang bang May go nhip (nhip do rieng, so chi
 * nhip, den bao phach, chon am thanh, am luong, nut phat/dung).
 *
 * <h3>Vi sao bieu tuong KHONG doi theo trang thai</h3>
 * Nut nay khong bat/tat gi ca, no mo mot bang. Bieu tuong doi sang/tat se noi
 * doi rang bam vao la bat - va noi doi theo trang thai cua MOT THU KHAC (tieng
 * go nhip cua bai) ma nut nay khong dieu khien.
 */
class TGMetronomeManager(
    private val activity: TGActivity,
    private val context: TGContext
) {
    private lateinit var metronomeButton: ImageButton

    fun setup() {
        metronomeButton = activity.findViewById(R.id.action_transport_metronome)
        metronomeButton.setImageResource(R.drawable.cg_metronome)
        metronomeButton.setOnClickListener {
            activity.openDialog(TGMetronomeDialogController())
        }
    }
}
