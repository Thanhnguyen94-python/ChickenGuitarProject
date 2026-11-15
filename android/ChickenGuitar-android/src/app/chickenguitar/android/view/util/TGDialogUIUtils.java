package app.chickenguitar.android.view.util;

import android.app.Activity;
import android.graphics.Point;
import android.view.Display;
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

        // 2b. Chat kinh: lam MO THAT cai dang o phia sau hop thoai. Dat o day
        //     chu khong o tung hop thoai - moi hop thoai cua app deu di qua
        //     ham nay nen mot cho duy nhat la du. TGGlassWindow tu lo phuong an
        //     du phong cho may duoi Android 12 va cho luc he thong tat lam mo,
        //     va tu dat do phu toi (vi vay khong con dat dimAmount o day).
        TGGlassWindow.apply(activity, dialog);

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
}