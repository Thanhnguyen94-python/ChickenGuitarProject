package app.chickenguitar.android.activity;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.gridlayout.widget.GridLayout;

import app.chickenguitar.android.R;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.duration.TGSetDivisionTypeDurationAction;
import app.chickenguitar.song.models.TGDivisionType;
import app.chickenguitar.song.models.TGDuration;

public class TGDivisionTypeDialogController implements TGDialogController {

    private AlertDialog dialog;

    @Override
    public void showDialog(TGActivity activity, TGDialogContext context) {
        TGDuration currentDuration = TGSongViewController.getInstance(activity.findContext()).getCaret().getDuration();
        if (currentDuration == null) return;

        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.view_division_type_dialog, null);

        GridLayout grid = view.findViewById(R.id.division_grid);
        TGDivisionType[] divisionTypes = TGDivisionType.DIVISION_TYPES;

        for (TGDivisionType dt : divisionTypes) {
            View cell = inflater.inflate(R.layout.grid_division_item, grid, false);
            ImageView icon = cell.findViewById(R.id.icon);
            TextView label = cell.findViewById(R.id.label);

            int iconResId = getTupletIconResId(activity, dt.getEnters());
            icon.setImageResource(iconResId);

            String labelText = dt.getEnters() + ":" + dt.getTimes();
            label.setText(labelText);

            cell.setOnClickListener(v -> {
                TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGSetDivisionTypeDurationAction.NAME);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_DURATION, currentDuration);
                processor.setAttribute(TGSetDivisionTypeDurationAction.PROPERTY_DIVISION_TYPE, dt);
                processor.processOnNewThread();
                dismiss();
            });
            grid.addView(cell);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(d -> activity.resetDialogState());
        this.dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

//        // Xử lý nút Cancel
//        Button cancelButton = view.findViewById(R.id.btn_cancel);
//        cancelButton.setOnClickListener(v -> {
//            activity.resetDialogState();
//            dismiss();
//        });

        dialog.show();

        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();

            // 1. Lấy kích thước màn hình thực tế (pixel)
            android.view.Display display = dialog.getWindow().getWindowManager().getDefaultDisplay();
            android.graphics.Point size = new android.graphics.Point();
            display.getSize(size);
            int screenWidth = size.x;

            // 2. Thiết lập ngưỡng X = 320dp và quy đổi sang pixel
            float density = dialog.getContext().getResources().getDisplayMetrics().density;
            float thresholdX = 420 * density;

            // 3. Logic điều chỉnh Width dựa trên ngưỡng X
            if (screenWidth < thresholdX) {
                // Nếu màn hình bé hơn 320dp: Mở rộng tối đa (95%)
                params.width = (int) (screenWidth * 0.95f);
            } else {
                // Nếu màn hình lớn hơn 320dp: Chiếm 60% màn hình
                params.width = (int) (screenWidth * 0.50f);
            }

            // Giữ chiều cao tự co dãn theo nội dung
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;

            // Thiết lập độ mờ cho nền phía sau
            params.dimAmount = 0.55f;

            dialog.getWindow().setAttributes(params);
        }
    }

    private int getTupletIconResId(TGActivity activity, int enters) {
        String iconName = "ic_tuplet_" + enters;
        int resId = activity.getResources().getIdentifier(iconName, "drawable", activity.getPackageName());
        if (resId == 0) {
            return R.drawable.ic_music_triplet_24dp;
        }
        return resId;
    }

    private void dismiss() {
        if (this.dialog != null && this.dialog.isShowing()) {
            this.dialog.dismiss();
        }
    }
}