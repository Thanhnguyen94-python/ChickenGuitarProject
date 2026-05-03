package app.chickenguitar.android.action.impl.dialog;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.keySignature.TGKeySignatureDialogController;
import app.chickenguitar.util.TGContext;

public class TGOpenKeySignatureDialogAction extends TGActionBase {
    public static final String NAME = "action.open.keysignature.dialog";

    public TGOpenKeySignatureDialogAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
        if (activity != null) {
//            activity.openPremiumDialog(new TGKeySignatureDialogController(), "KeySignature");
            activity.openDialog(new TGKeySignatureDialogController());
        }
    }
}