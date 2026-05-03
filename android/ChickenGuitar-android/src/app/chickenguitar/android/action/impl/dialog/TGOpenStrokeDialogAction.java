package app.chickenguitar.android.action.impl.dialog;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.stroke.TGStrokeDialogController;
import app.chickenguitar.util.TGContext;

public class TGOpenStrokeDialogAction extends TGActionBase {
    public static final String NAME = "action.open.stroke.dialog";

    public TGOpenStrokeDialogAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
        if (activity != null) {
//            activity.openPremiumDialog(new TGStrokeDialogController(), "Stroke");
            activity.openDialog(new TGStrokeDialogController());
        }
    }
}