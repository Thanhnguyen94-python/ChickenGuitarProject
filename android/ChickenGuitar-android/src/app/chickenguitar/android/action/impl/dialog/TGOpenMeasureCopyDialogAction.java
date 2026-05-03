package app.chickenguitar.android.action.impl.dialog;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.measure.TGMeasureCopyDialogController;
import app.chickenguitar.util.TGContext;

public class TGOpenMeasureCopyDialogAction extends TGActionBase {
    public static final String NAME = "action.open.measurecopy.dialog";

    public TGOpenMeasureCopyDialogAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
        if (activity != null) {
//            activity.openPremiumDialog(new TGMeasureCopyDialogController(), "MeasureCopy");
            activity.openDialog(new TGMeasureCopyDialogController());
        }
    }
}