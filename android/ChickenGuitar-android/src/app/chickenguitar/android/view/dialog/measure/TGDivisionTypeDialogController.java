package app.chickenguitar.android.view.dialog.measure;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.widget.TooltipCompat;
import androidx.gridlayout.widget.GridLayout;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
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

            int iconResId = getTupletIconResId(activity, dt.getEnters());
            icon.setImageResource(iconResId);

            // O chi con HINH, khong con chu (chu du an chot cho gon). Ten cua o
            // phai di duong khac, neu khong o thanh cam: `contentDescription`
            // cho trinh doc man hinh, `TooltipCompat` cho cu nhan giu. Dung
            // cung mot chuoi, cung mot cach voi cac nut trong cua so soan.
            String nameText = getDivisionTypeName(activity, dt.getEnters());
            String labelText = dt.getEnters() + ":" + dt.getTimes();
            String cellText = (nameText.length() > 0 ? nameText + " " + labelText : labelText);

            cell.setContentDescription(cellText);
            TooltipCompat.setTooltipText(cell, cellText);

            cell.setOnClickListener(v -> {
                TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGSetDivisionTypeDurationAction.NAME);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_DURATION, currentDuration);
                processor.setAttribute(TGSetDivisionTypeDurationAction.PROPERTY_DIVISION_TYPE, dt);
                processor.processOnNewThread();
                dismiss();
            });
            grid.addView(cell);
        }

        Button btnClose = view.findViewById(R.id.btn_cancel);
        btnClose.setOnClickListener(v -> dismiss());

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(d -> activity.resetDialogState());
        this.dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.show();

        // điều chỉnh kích thước dialog
        TGDialogUIUtils.applyStandardSize(activity, dialog);
    }

    /**
     * Ten tieng Viet cua mot ti le, lay tu {@code @string/} - KHONG viet cung.
     *
     * <p>Dung lai dung bo khoa {@code action_set_duration_division_type_<enters>}
     * da co san trong app (QD4). Thieu khoa nao thi o do chi con dong ti le, chu
     * khong sap va khong hien ten tieng Anh cua khoa.
     */
    private String getDivisionTypeName(TGActivity activity, int enters) {
        String key = "action_set_duration_division_type_" + enters;
        int resId = activity.getResources().getIdentifier(key, "string", activity.getPackageName());
        return (resId != 0 ? activity.getString(resId) : "");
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