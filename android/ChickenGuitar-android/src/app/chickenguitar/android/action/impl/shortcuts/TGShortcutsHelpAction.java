package app.chickenguitar.android.action.impl.shortcuts;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.info.TGShortcutsHelpDialogController;
import app.chickenguitar.util.TGContext;

public class TGShortcutsHelpAction extends TGActionBase {

    public static final String NAME = "action.shortcuts.help";

    public TGShortcutsHelpAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());

        if (activity != null) {
            activity.runOnUiThread(() -> {
                try {
                    activity.openDialog(new TGShortcutsHelpDialogController());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }
}
