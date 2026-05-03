package app.chickenguitar.android.action.impl.dialog;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.grace.TGGraceDialogController;
import app.chickenguitar.util.TGContext;

public class TGOpenGraceDialogAction extends TGActionBase {
    public static final String NAME = "action.open.grace.dialog";

    public TGOpenGraceDialogAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
        if (activity != null) {
//            activity.openPremiumDialog(new TGGraceDialogController(), "Grace");
            activity.openDialog(new TGGraceDialogController());
        }
    }
}