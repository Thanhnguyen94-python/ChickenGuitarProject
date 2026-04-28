package app.chickenguitar.editor.action.measure;

import app.chickenguitar.action.TGActionContext;
import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.song.managers.TGSongManager;
import app.chickenguitar.song.models.TGMeasure;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGCleanMeasureListAction extends TGActionBase {

	public static final String NAME = "action.measure.clean-list";

	public static final String ATTRIBUTE_MEASURE_NUMBER_1 = "measureNumber1";
	public static final String ATTRIBUTE_MEASURE_NUMBER_2 = "measureNumber2";

	public TGCleanMeasureListAction(TGContext context) {
		super(context, NAME);
	}

	protected void processAction(TGActionContext actionContext){
		TGTrack track = ((TGTrack) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK));
		TGMeasure measure = ((TGMeasure) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE));
		TGMeasureHeader header = ((TGMeasureHeader) actionContext.getAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER));
		int m1 = ((Integer) actionContext.getAttribute(ATTRIBUTE_MEASURE_NUMBER_1)).intValue();
		int m2 = ((Integer) actionContext.getAttribute(ATTRIBUTE_MEASURE_NUMBER_2)).intValue();
		if(m1 > 0 && m1 <= m2){
			TGSongManager songManager = getSongManager(actionContext);
			TGActionManager actionManager = TGActionManager.getInstance(getContext());
			for( int number = m1 ; number <= m2 ; number ++ ){
				TGMeasure nextMeasure = songManager.getTrackManager().getMeasure( track , number );
				if( nextMeasure != null ){
					actionContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, nextMeasure);
					actionContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, nextMeasure.getHeader());
					actionManager.execute(TGCleanMeasureAction.NAME, actionContext);
				}
			}
		}
		actionContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_HEADER, header);
		actionContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_MEASURE, measure);
	}
}
