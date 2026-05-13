package app.chickenguitar.android.view.dialog.transport;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.action.impl.layout.TGToggleHighlightPlayedBeatAction;
import app.chickenguitar.android.action.impl.transport.TGTransportPlayAction;
import app.chickenguitar.android.action.impl.transport.TGTransportStopAction;
import app.chickenguitar.android.action.impl.transport.TGTransportSetLoopSHeaderAction;
import app.chickenguitar.android.action.impl.transport.TGTransportSetLoopEHeaderAction;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.transport.TGTransportCountDownAction;
import app.chickenguitar.editor.action.transport.TGTransportMetronomeAction;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.util.TGContext;

public class TGTransportOptionsDialogController implements TGDialogController {

    private AlertDialog dialog;

    @Override
    public void showDialog(TGActivity activity, TGDialogContext context) {
        TGContext tgContext = activity.findContext();
        MidiPlayer midiPlayer = MidiPlayer.getInstance(tgContext);
        MidiPlayerMode pm = midiPlayer.getMode();
        boolean running = midiPlayer.isRunning();
        TGLayout layout = TGSongViewController.getInstance(tgContext).getLayout();
        int style = layout.getStyle();
        int measureNb = TGSongViewController.getInstance(tgContext).getCaret().getMeasure().getNumber();

        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.dialog_transport_options, null);

        // Ánh xạ view
        Button modeButton = view.findViewById(R.id.action_transport_mode);
        CheckBox countDownCheck = view.findViewById(R.id.action_transport_count_down);
        CheckBox highlightCheck = view.findViewById(R.id.action_transport_highlight_played_beat);
        Button closeButton = view.findViewById(R.id.btn_close);

        // Set trạng thái ban đầu
        countDownCheck.setChecked(midiPlayer.getCountDown().isEnabled());
        highlightCheck.setChecked((style & TGLayout.HIGHLIGHT_PLAYED_BEAT) != 0);

        modeButton.setOnClickListener(v -> {
            new TGTransportModeDialogController().showDialog(activity, null);
            dialog.dismiss();
        });

        countDownCheck.setOnCheckedChangeListener((buttonView, isChecked) ->
                new TGActionProcessor(tgContext, TGTransportCountDownAction.NAME).processOnNewThread());

        highlightCheck.setOnCheckedChangeListener((buttonView, isChecked) ->
                new TGActionProcessor(tgContext, TGToggleHighlightPlayedBeatAction.NAME).processOnNewThread());

        // Tạo dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(d -> activity.resetDialogState());
        dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        closeButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.dimAmount = 0.55f;
            dialog.getWindow().setAttributes(params);
        }
    }
}