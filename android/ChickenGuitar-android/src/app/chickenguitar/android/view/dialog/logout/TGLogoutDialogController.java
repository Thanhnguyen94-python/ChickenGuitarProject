package app.chickenguitar.android.view.dialog.logout;

import androidx.appcompat.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import com.google.firebase.auth.FirebaseAuth;

import app.chickenguitar.android.R;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;

public class TGLogoutDialogController implements TGDialogController {

    @Override
    public void showDialog(final TGActivity activity, final TGDialogContext context) {
        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.dialog_logout_confirmation, null);

//        Button cancelButton = view.findViewById(R.id.btn_cancel);
        Button confirmButton = view.findViewById(R.id.btn_logout_confirm);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(dialog -> activity.resetDialogState());
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // Tuỳ chọn: set kích thước 80% màn hình (giống các dialog khác)
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            android.view.Display display = dialog.getWindow().getWindowManager().getDefaultDisplay();
            android.graphics.Point size = new android.graphics.Point();
            display.getSize(size);
            params.width = (int) (size.x * 0.8f);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            // Do phu toi KHONG dat o day. T90: app KHONG con lam mo/phu toi
            // nen sau BAT KY hop thoai nao - applyStandardSize chay SAU va
            // xoa FLAG_DIM_BEHIND, nen dat dimAmount o day la ma chet.
            dialog.getWindow().setAttributes(params);
        }
        confirmButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            // T30: dang xuat phai TRA VE trang thai khach, khong duoc de lai goi
            // premium dang nam trong cache - neu khong thi "dang xuat" tro thanh
            // cach lay premium mien phi.
            PremiumStatusRepository.getInstance(activity).clearForSignedOutUser();
            // Va khong day ve man dang nhap nua: app van dung duoc khong can tai
            // khoan. Mo lai TGActivity de ngan keo ben trai ve dung trang thai khach.
            Intent intent = new Intent(activity, TGActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            activity.finish(); // đóng activity hiện tại
            dialog.dismiss();
        });

        dialog.show();
        TGDialogUIUtils.applyStandardSize(activity, dialog);
    }
}