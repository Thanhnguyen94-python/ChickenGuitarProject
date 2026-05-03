package app.chickenguitar.android.action.impl.dialog;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.timeSignature.TGTimeSignatureDialogController;
import app.chickenguitar.util.TGContext;

public class TGOpenTimeSignatureDialogAction extends TGActionBase {
    public static final String NAME = "action.open.timesignature.dialog";

    public TGOpenTimeSignatureDialogAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
        if (activity != null) {
//            activity.openPremiumDialog(new TGTimeSignatureDialogController(), "TimeSignature");
            activity.openDialog(new TGTimeSignatureDialogController());
        }
    }
}