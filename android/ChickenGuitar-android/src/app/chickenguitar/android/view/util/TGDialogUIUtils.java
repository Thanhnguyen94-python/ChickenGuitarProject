package app.chickenguitar.android.view.util;

import android.app.Activity;
import android.graphics.Point;
import android.graphics.Rect;
import android.view.Display;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AlertDialog;

import app.chickenguitar.android.util.ViewExtensionsKt;

public class TGDialogUIUtils {

    public static void applyStandardSize(Activity activity, AlertDialog dialog) {
        Window window = dialog.getWindow();
        if (window == null) return;

        WindowManager.LayoutParams params = window.getAttributes();
        Display display = window.getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);

        int screenWidth = size.x;
        int screenHeight = size.y;
        float density = activity.getResources().getDisplayMetrics().density;

        // 1. Tính toán Chiều rộng (Width)
        int targetWidthDp;
        if (screenWidth / density < 600) {
            targetWidthDp = (int) (screenWidth / density * 0.9);
        } else {
            targetWidthDp = 540;
        }
        targetWidthDp = Math.max(280, Math.min(600, targetWidthDp));
        params.width = (int) (targetWidthDp * density);

        // 2. Thiết lập mặc định
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
        window.setAttributes(params);

        // 2b. T60 - KHONG lam mo, KHONG phu toi nen. Day la mac dinh cua moi
        //     hop thoai di qua ham nay.
        //
        //     Truoc T60 cho nay goi TGGlassWindow.apply() nen ca 33 hop thoai
        //     deu lam mo toan man hinh. Chu du an bac: "lam mo nen khi mo hop
        //     thoai la khong can thiet, doi khi con te vi mo sheet nhac. Co
        //     nhung hop thoai mo thao tac thi sheet nhac cung cap nhat ngay, vi
        //     bi mo nen nguoi dung khong nhin thay su thay doi."
        //
        //     Hop thoai CO Y chan thao tac (xac nhan xoa, dang xuat, go may,
        //     hop dung toi tien) thi tu goi TGGlassWindow.applyBlocking() tai
        //     chinh no. Dat o day la ap cho tat ca - dung cai vua phai bo.
        TGGlassWindow.applyPlain(dialog);

        // 3. Giới hạn Chiều cao tối đa (Max Height)
        final int maxHeightPx = (int) (screenHeight * 0.70);
        final View contentView = window.getDecorView().findViewById(android.R.id.content);

        contentView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (contentView.getHeight() > maxHeightPx) {
                    params.height = maxHeightPx;
                    window.setAttributes(params);
                }
                // Lưu ý: Tùy phiên bản Android, có thể cần tháo listener sau khi check
                contentView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        if (dialog != null && dialog.getWindow() != null) {
            View decorView = dialog.getWindow().getDecorView();
            applyClickEffectToAllButtons(decorView);
        }
    }

    /**
     * Hàm đệ quy tìm kiếm toàn bộ Button/ImageButton trong Layout của Dialog để gắn hiệu ứng
     */
    private static void applyClickEffectToAllButtons(View view) {
        if (view instanceof Button || view instanceof ImageButton) {
            // Loại trừ các trường hợp không muốn nhận hiệu ứng (nếu cần)
            if (view.isClickable()) {
                ViewExtensionsKt.addClickEffect(view);
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyClickEffectToAllButtons(group.getChildAt(i));
            }
        }
    }

    /**
     * T62 - cap cho mot cong tac NHO mot vung cham vo hinh >= 48x48dp.
     *
     * Vi sao can: chu du an chot "chi chon duoc o togle", tuc nhan khong con
     * bam duoc nua. Neu dung lai o do thi vung cham co xuong con dung be mat
     * ve cua cong tac - va vi cong tac duoc thu nho bang scaleX/scaleY 0.8 de
     * can voi nhan 15sp, Android dua cu cham qua ma tran nghich dao nen vung
     * cham THUC chi con 41,7 x 38,9dp (DA DO bang uiautomator tren may that,
     * khong phai suy ra). Duoi 48dp = pham luat trong CLAUDE.md, va nguoi dung
     * se truot NHIEU HON truoc khi sua - dung cai dang muon tranh.
     *
     * TouchDelegate nam o HANG (cha), nhung o chu nhat chi phu quanh cong tac
     * da no rong, KHONG trai het hang - nen cham vao nhan van khong an.
     * Phai goi trong post(): truoc khi hang do xong, getWidth() = 0.
     */
    public static void expandSwitchTouchTarget(final View row, final View target) {
        if (row == null || target == null) {
            return;
        }
        row.post(new Runnable() {
            @Override
            public void run() {
                int minPx = Math.round(48f * row.getResources().getDisplayMetrics().density);
                Rect r = new Rect();
                target.getHitRect(r);
                int growX = Math.max(0, (minPx - r.width()) / 2 + 1);
                int growY = Math.max(0, (minPx - r.height()) / 2 + 1);
                r.inset(-growX, -growY);
                // Khong de vung cham tran ra ngoai hang: hang cao 48dp nen o
                // chu nhat vua khit, nhung chan tren/duoi cho chac.
                if (r.top < 0) { r.top = 0; }
                if (r.bottom > row.getHeight()) { r.bottom = row.getHeight(); }
                row.setTouchDelegate(new TouchDelegate(r, target));
            }
        });
    }
}