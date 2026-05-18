package app.chickenguitar.android.action.impl.layout;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.android.action.TGActionBase;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.graphics.control.TGLayout;
import app.chickenguitar.util.TGContext;

public class TGSetLyricsEnabledAction extends TGActionBase {

    public static final String NAME = "action.view.layout-set-lyrics-enabled";

    public TGSetLyricsEnabledAction(TGContext context) {
        super(context, NAME);
    }

    @Override
    protected void processAction(TGActionContext context) {
        TGLayout tgLayout = TGSongViewController.getInstance(getContext()).getLayout();
        // Đảo ngược bitmask DISPLAY_LYRICS
        tgLayout.setStyle((tgLayout.getStyle() ^ TGLayout.DISPLAY_LYRICS));

        // Update layout and redraw so the view refreshes with/without lyrics
//        TGEditorManager.getInstance(getContext()).updateSong();
        TGEditorManager.getInstance(getContext()).redraw();
    }
}