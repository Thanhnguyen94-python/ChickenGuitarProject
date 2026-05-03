package app.chickenguitar.android.action.impl.dialog;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.text.TGTextDialogController;
import app.chickenguitar.util.TGContext;

public class TGOpenTextDialogAction extends TGActionBase {
    public static final String NAME = "action.open.text.dialog";

    public TGOpenTextDialogAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
        if (activity != null) {
//            activity.openPremiumDialog(new TGTextDialogController(), "Text");
            activity.openDialog(new TGTextDialogController());
        }
    }
}