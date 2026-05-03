package app.chickenguitar.android.action.impl.dialog;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.measure.TGMeasureAddDialogController;
import app.chickenguitar.util.TGContext;

public class TGOpenMeasureAddDialogAction extends TGActionBase {
    public static final String NAME = "action.open.measureadd.dialog";

    public TGOpenMeasureAddDialogAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
        if (activity != null) {
//            activity.openPremiumDialog(new TGMeasureAddDialogController(), "MeasureAdd");
            activity.openDialog(new TGMeasureAddDialogController());
        }
    }
}