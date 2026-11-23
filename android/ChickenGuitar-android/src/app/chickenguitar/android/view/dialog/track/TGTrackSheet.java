package app.chickenguitar.android.view.dialog.track;

import androidx.appcompat.app.AlertDialog;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.util.TGDialogUIUtils;

/**
 * Khung chung cho ba hop thoai thuoc ve be (T43): Nhac cu - Len day - So dong.
 *
 * Vi sao co lop nay: ba hop thoai goc cua TuxGuitar la TGModalFragment - chung
 * THAY ca ban nhac bang mot TRANG toan man hinh kieu may tinh (thanh tac vu rieng,
 * Spinner, danh sach chu). Chu du an nhin thay va bac: "khong phai hop thoai".
 * Lop nay dung lai chung bang dung khuon cua cac hop thoai dang co trong app:
 * `R.style.MyCustomAlertDialogTheme` + nen trong suot de lo bo goc +
 * `TGDialogUIUtils.applyStandardSize`, va moi dong la mot O CHAM 56dp cho ngon tay
 * chu khong phai mot dong chu.
 */
final class TGTrackSheet {

    private final TGActivity activity;
    private final View view;
    private final LinearLayout body;
    private final AlertDialog dialog;

    TGTrackSheet(TGActivity activity, int titleResId, String subtitle) {
        this.activity = activity;
        this.view = LayoutInflater.from(activity).inflate(R.layout.dialog_track_sheet, null);
        this.body = view.findViewById(R.id.track_sheet_body);

        ((TextView) view.findViewById(R.id.track_sheet_title)).setText(titleResId);
        ((TextView) view.findViewById(R.id.track_sheet_subtitle)).setText(subtitle);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(d -> activity.resetDialogState());
        this.dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }

    LinearLayout getBody() {
        return this.body;
    }

    AlertDialog getDialog() {
        return this.dialog;
    }

    int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics()));
    }

    void clearBody() {
        this.body.removeAllViews();
    }

    /** Mot dong co the chon: nhan + dau tich khi dang duoc chon. Cao 56dp. */
    View addSelectableRow(String label, boolean selected, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), 0, dp(12), 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        lp.bottomMargin = dp(6);
        row.setLayoutParams(lp);
        row.setBackgroundResource(selected
                ? R.drawable.rounded_dialog_bg_16dp_50per
                : R.drawable.rounded_dialog_bg_16dp_20per);
        row.setClickable(true);
        row.setOnClickListener(listener);

        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        text.setTextColor(activity.getResources().getColor(R.color.text_color_white));
        text.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text);

        if (selected) {
            TextView mark = new TextView(activity);
            mark.setText("✓");
            mark.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            mark.setTextColor(activity.getResources().getColor(R.color.text_color_white));
            row.addView(mark);
        }

        body.addView(row);
        return row;
    }

    /**
     * Mot dong "bam - / +": nhan ben trai, gia tri o giua, hai nut tron hai ben.
     * Thay cho o nhap so va Spinner kieu may tinh - ngon tay bam duoc ngay.
     */
    TextView addStepperRow(String label, String value,
                           View.OnClickListener onMinus, View.OnClickListener onPlus) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), 0, dp(6), 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        lp.bottomMargin = dp(6);
        row.setLayoutParams(lp);
        row.setBackgroundResource(R.drawable.rounded_dialog_bg_16dp_20per);

        TextView name = new TextView(activity);
        name.setText(label);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        name.setTextColor(activity.getResources().getColor(R.color.text_color_white));
        name.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(name);

        row.addView(createStepButton("−", onMinus));

        TextView valueView = new TextView(activity);
        valueView.setText(value);
        valueView.setGravity(Gravity.CENTER);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        valueView.setTextColor(activity.getResources().getColor(R.color.text_color_white));
        valueView.setLayoutParams(new LinearLayout.LayoutParams(dp(64),
                LinearLayout.LayoutParams.WRAP_CONTENT));
        row.addView(valueView);

        row.addView(createStepButton("+", onPlus));

        body.addView(row);
        return valueView;
    }

    private Button createStepButton(String text, View.OnClickListener listener) {
        Button button = new Button(activity);
        button.setText(text);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        button.setTextColor(activity.getResources().getColor(R.color.text_color_white));
        button.setBackgroundResource(R.drawable.rounded_dialog_bg_16dp_50per);
        button.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(44));
        lp.leftMargin = dp(4);
        lp.rightMargin = dp(4);
        button.setLayoutParams(lp);
        button.setOnClickListener(listener);
        return button;
    }

    /** Hai nut o day: Huy dong hop thoai, OK chay `onOk` roi dong. */
    void show(final Runnable onOk) {
        Button cancel = view.findViewById(R.id.btn_cancel);
        Button ok = view.findViewById(R.id.btn_ok);
        cancel.setOnClickListener(v -> dialog.dismiss());
        ok.setOnClickListener(v -> {
            if (onOk != null) {
                onOk.run();
            }
            dialog.dismiss();
        });

        dialog.show();
        TGDialogUIUtils.applyStandardSize(activity, dialog);
    }
}
