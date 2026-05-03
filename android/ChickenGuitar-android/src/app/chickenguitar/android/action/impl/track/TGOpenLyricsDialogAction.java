package app.chickenguitar.android.action.impl.track;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.activity.PremiumFeatureManager;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.track.TGLyricsDialogController;
import app.chickenguitar.util.TGContext;

public class TGOpenLyricsDialogAction extends TGActionBase {

    public static final String NAME = "action.open.lyrics.dialog";

    public TGOpenLyricsDialogAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGActivity activity = (TGActivity) getContext().getAttribute(TGActivity.class.getName());
        if (activity != null) {
//            activity.openPremiumDialog(new TGLyricsDialogController(), "Lyrics");
            activity.openDialog(new TGLyricsDialogController());
        }
    }
}