package app.chickenguitar.android.view.dialog.viewoptions;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.android.action.impl.layout.TGSetChordDiagramEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetChordNameEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetScoreEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetTablatureEnabledAction;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;

public class TGViewOptionsDialogController implements TGDialogController {

    @Override
    public void showDialog(final TGActivity activity, final TGDialogContext context) {
        TGContext tgContext = activity.findContext();
        TGLayout layout = TGSongViewController.getInstance(tgContext).getLayout();
        int style = layout.getStyle();

        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.dialog_view_options, null);

        CheckBox chkScore = view.findViewById(R.id.option_show_score);
        chkScore.setChecked(true);   // luôn checked
        chkScore.setEnabled(false);
        CheckBox chkTablature = view.findViewById(R.id.option_show_tablature);
        CheckBox chkChordName = view.findViewById(R.id.option_show_chord_name);
        CheckBox chkChordDiagram = view.findViewById(R.id.option_show_chord_diagram);

        chkScore.setChecked((style & TGLayout.DISPLAY_SCORE) != 0);
        chkTablature.setChecked((style & TGLayout.DISPLAY_TABLATURE) != 0);
        chkChordName.setChecked((style & TGLayout.DISPLAY_CHORD_NAME) != 0);
        chkChordDiagram.setChecked((style & TGLayout.DISPLAY_CHORD_DIAGRAM) != 0);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(d -> activity.resetDialogState());
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

//        Button cancelBtn = view.findViewById(R.id.btn_cancel);
        Button okBtn = view.findViewById(R.id.btn_ok);

//        cancelBtn.setOnClickListener(v -> {
//            activity.resetDialogState();
//            dialog.dismiss();
//        });

        okBtn.setOnClickListener(v -> {
            // Lưu các thay đổi bằng cách gọi action tương ứng
            boolean newScore = chkScore.isChecked();
            boolean newTablature = chkTablature.isChecked();
            boolean newChordName = chkChordName.isChecked();
            boolean newChordDiagram = chkChordDiagram.isChecked();

            // Gọi action cho từng thay đổi (chỉ gọi nếu khác trạng thái hiện tại)
//            if (newScore != ((style & TGLayout.DISPLAY_SCORE) != 0)) {
//                new TGActionProcessor(tgContext, TGSetScoreEnabledAction.NAME).process();
//            }
            if (newTablature != ((style & TGLayout.DISPLAY_TABLATURE) != 0)) {
                new TGActionProcessor(tgContext, TGSetTablatureEnabledAction.NAME).process();
            }
            if (newChordName != ((style & TGLayout.DISPLAY_CHORD_NAME) != 0)) {
                new TGActionProcessor(tgContext, TGSetChordNameEnabledAction.NAME).process();
            }
            if (newChordDiagram != ((style & TGLayout.DISPLAY_CHORD_DIAGRAM) != 0)) {
                new TGActionProcessor(tgContext, TGSetChordDiagramEnabledAction.NAME).process();
            }
            TGSongViewController.getInstance(tgContext).updateTablature();
            TGSongViewController.getInstance(tgContext).redraw();

            activity.resetDialogState();
            dialog.dismiss();
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.dimAmount = 0.55f;
            dialog.getWindow().setAttributes(params);
        }
    }
}