package app.chickenguitar.android.action.impl.layout;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;

public class TGSetTextEnabledAction extends TGActionBase {

    public static final String NAME = "action.view.layout-set-text-enabled";

    public TGSetTextEnabledAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGLayout tgLayout = TGSongViewController.getInstance(getContext()).getLayout();
        // Đảo ngược bitmask DISPLAY_TEXT
        tgLayout.setStyle((tgLayout.getStyle() ^ TGLayout.DISPLAY_TEXT));
    }
}