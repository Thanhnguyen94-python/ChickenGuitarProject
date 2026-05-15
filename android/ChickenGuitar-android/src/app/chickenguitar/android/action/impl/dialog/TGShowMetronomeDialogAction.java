package app.chickenguitar.android.action.impl.dialog;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.metronome.TGMetronomeDialogController;
import app.chickenguitar.util.TGContext;

public class TGShowMetronomeDialogAction extends TGActionBase {
    public static final String NAME = "action.show.metronome.dialog";

    public TGShowMetronomeDialogAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
        if (activity != null) {
            activity.runOnUiThread(() -> activity.openDialog(new TGMetronomeDialogController()));
        }
    }
}