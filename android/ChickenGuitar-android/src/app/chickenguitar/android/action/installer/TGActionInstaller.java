package app.chickenguitar.android.action.installer;

import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.action.TGActionAdapterManager;
import app.chickenguitar.android.action.impl.browser.TGBrowserAddCollectionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCdElementAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCdRootAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCdUpAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCloseAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserCloseSessionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserLoadSessionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserOpenElementAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserOpenSessionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserPrepareForReadAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserPrepareForWriteAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserRefreshAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserRemoveCollectionAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserRunnableAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserSaveCurrentElementAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserSaveElementAction;
import app.chickenguitar.android.action.impl.browser.TGBrowserSaveNewElementAction;
import app.chickenguitar.android.action.impl.caret.TGGoDownAction;
import app.chickenguitar.android.action.impl.caret.TGGoLeftAction;
import app.chickenguitar.android.action.impl.caret.TGGoRightAction;
import app.chickenguitar.android.action.impl.caret.TGGoUpAction;
import app.chickenguitar.android.action.impl.caret.TGMoveToAction;
import app.chickenguitar.android.action.impl.caret.TGMoveToAxisPositionAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenBendDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenClefDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenDivisionTypeDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenGraceDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenHarmonicDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenKeySignatureDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureAddDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureCleanDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureCopyDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasurePasteDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenMeasureRemoveDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenRepeatAlternativeDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenRepeatCloseDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenSongInfoDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenStrokeDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTempoDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTextDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTimeSignatureDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrackNameDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrackChannelDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrackTuningDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrackStringCountDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTremoloBarDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTremoloPickingDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrillDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTripletFeelDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGShowMetronomeDialogAction;
import app.chickenguitar.android.action.impl.edit.TGSetVoice1Action;
import app.chickenguitar.android.action.impl.edit.TGSetVoice2Action;
import app.chickenguitar.android.action.impl.gui.TGBackAction;
import app.chickenguitar.android.action.impl.gui.TGExitAction;
import app.chickenguitar.android.action.impl.gui.TGFinishAction;
import app.chickenguitar.android.action.impl.gui.TGOpenCabMenuAction;
import app.chickenguitar.android.action.impl.gui.TGOpenDialogAction;
import app.chickenguitar.android.action.impl.gui.TGOpenFragmentAction;
import app.chickenguitar.android.action.impl.gui.TGOpenMenuAction;
import app.chickenguitar.android.action.impl.gui.TGRequestPermissionsAction;
import app.chickenguitar.android.action.impl.gui.TGStartActivityForResultAction;
import app.chickenguitar.android.action.impl.intent.TGProcessIntentAction;
import app.chickenguitar.android.action.impl.layout.TGSetChordDiagramEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetChordNameEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetContinuousScrollEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetLayoutScaleAction;
import app.chickenguitar.android.action.impl.layout.TGSetLyricsEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetScoreEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetTablatureEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGSetTextEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGToggleHighlightPlayedBeatAction;
import app.chickenguitar.android.action.impl.measure.TGGoFirstMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoLastMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoNextMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoPreviousMeasureAction;
import app.chickenguitar.android.action.impl.shortcuts.TGShortcutsHelpAction;
import app.chickenguitar.android.action.impl.storage.TGOpenDocumentAction;
import app.chickenguitar.android.action.impl.storage.TGSaveDocumentAction;
import app.chickenguitar.android.action.impl.storage.TGSaveDocumentAsAction;
import app.chickenguitar.android.action.impl.storage.TGStorageLoadSettingsAction;
import app.chickenguitar.android.action.impl.storage.uri.TGUriReadAction;
import app.chickenguitar.android.action.impl.storage.uri.TGUriWriteAction;
import app.chickenguitar.android.action.impl.track.TGGoFirstTrackAction;
import app.chickenguitar.android.action.impl.track.TGGoLastTrackAction;
import app.chickenguitar.android.action.impl.track.TGGoNextTrackAction;
import app.chickenguitar.android.action.impl.track.TGGoPreviousTrackAction;
import app.chickenguitar.android.action.impl.track.TGGoToTrackAction;
import app.chickenguitar.android.action.impl.track.TGOpenLyricsDialogAction;
import app.chickenguitar.android.action.impl.transport.TGTransportLoadSettingsAction;
import app.chickenguitar.android.action.impl.transport.TGTransportPlayAction;
import app.chickenguitar.android.action.impl.transport.TGTransportStopAction;
import app.chickenguitar.android.action.impl.transport.TGTransportSetLoopSHeaderAction;
import app.chickenguitar.android.action.impl.transport.TGTransportSetLoopEHeaderAction;
import app.chickenguitar.android.action.impl.view.TGShowSmartMenuAction;
import app.chickenguitar.android.action.impl.view.TGToggleTabKeyboardAction;
import app.chickenguitar.editor.action.TGActionBase;
import app.chickenguitar.editor.action.channel.TGAddChannelAction;
import app.chickenguitar.editor.action.channel.TGAddNewChannelAction;
import app.chickenguitar.editor.action.channel.TGRemoveChannelAction;
import app.chickenguitar.editor.action.channel.TGSetChannelsAction;
import app.chickenguitar.editor.action.channel.TGUpdateChannelAction;
import app.chickenguitar.editor.action.composition.TGChangeClefAction;
import app.chickenguitar.editor.action.composition.TGChangeInfoAction;
import app.chickenguitar.editor.action.composition.TGChangeKeySignatureAction;
import app.chickenguitar.editor.action.composition.TGChangeTempoAction;
import app.chickenguitar.editor.action.composition.TGChangeTempoRangeAction;
import app.chickenguitar.editor.action.composition.TGChangeTimeSignatureAction;
import app.chickenguitar.editor.action.composition.TGChangeTripletFeelAction;
import app.chickenguitar.editor.action.composition.TGRepeatAlternativeAction;
import app.chickenguitar.editor.action.composition.TGRepeatCloseAction;
import app.chickenguitar.editor.action.composition.TGRepeatOpenAction;
import app.chickenguitar.editor.action.duration.TGChangeDottedDurationAction;
import app.chickenguitar.editor.action.duration.TGChangeDoubleDottedDurationAction;
import app.chickenguitar.editor.action.duration.TGDecrementDurationAction;
import app.chickenguitar.editor.action.duration.TGIncrementDurationAction;
import app.chickenguitar.editor.action.duration.TGSetDivisionTypeDurationAction;
import app.chickenguitar.editor.action.duration.TGSetDurationAction;
import app.chickenguitar.editor.action.duration.TGSetEighthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetHalfDurationAction;
import app.chickenguitar.editor.action.duration.TGSetQuarterDurationAction;
import app.chickenguitar.editor.action.duration.TGSetSixteenthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetThirtySecondDurationAction;
import app.chickenguitar.editor.action.duration.TGSetSixtyFourthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetWholeDurationAction;
import app.chickenguitar.editor.action.edit.TGRedoAction;
import app.chickenguitar.editor.action.edit.TGUndoAction;
import app.chickenguitar.editor.action.effect.TGChangeAccentuatedNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeBendNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeDeadNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeFadeInAction;
import app.chickenguitar.editor.action.effect.TGChangeGhostNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeGraceNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeHammerNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeHarmonicNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeHeavyAccentuatedNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeLetRingAction;
import app.chickenguitar.editor.action.effect.TGChangePalmMuteAction;
import app.chickenguitar.editor.action.effect.TGChangePoppingAction;
import app.chickenguitar.editor.action.effect.TGChangeSlappingAction;
import app.chickenguitar.editor.action.effect.TGChangeSlideNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeStaccatoAction;
import app.chickenguitar.editor.action.effect.TGChangeTappingAction;
import app.chickenguitar.editor.action.effect.TGChangeTremoloBarAction;
import app.chickenguitar.editor.action.effect.TGChangeTremoloPickingAction;
import app.chickenguitar.editor.action.effect.TGChangeTrillNoteAction;
import app.chickenguitar.editor.action.effect.TGChangeVibratoNoteAction;
import app.chickenguitar.editor.action.file.TGLoadSongAction;
import app.chickenguitar.editor.action.file.TGLoadTemplateAction;
import app.chickenguitar.editor.action.file.TGNewSongAction;
import app.chickenguitar.editor.action.file.TGReadSongAction;
import app.chickenguitar.editor.action.file.TGWriteSongAction;
import app.chickenguitar.editor.action.measure.TGAddMeasureAction;
import app.chickenguitar.editor.action.measure.TGAddMeasureListAction;
import app.chickenguitar.editor.action.measure.TGCleanMeasureAction;
import app.chickenguitar.editor.action.measure.TGCleanMeasureListAction;
import app.chickenguitar.editor.action.measure.TGCopyMeasureAction;
import app.chickenguitar.editor.action.measure.TGCopyMeasureFromAction;
import app.chickenguitar.editor.action.measure.TGFixMeasureVoiceAction;
import app.chickenguitar.editor.action.measure.TGInsertMeasuresAction;
import app.chickenguitar.editor.action.measure.TGPasteMeasureAction;
import app.chickenguitar.editor.action.measure.TGRemoveMeasureAction;
import app.chickenguitar.editor.action.measure.TGRemoveMeasureRangeAction;
import app.chickenguitar.editor.action.measure.TGRemoveUnusedVoiceAction;
import app.chickenguitar.editor.action.note.TGChangeNoteAction;
import app.chickenguitar.editor.action.note.TGChangePickStrokeDownAction;
import app.chickenguitar.editor.action.note.TGChangePickStrokeUpAction;
import app.chickenguitar.editor.action.note.TGChangeStrokeAction;
import app.chickenguitar.editor.action.note.TGChangeTiedNoteAction;
import app.chickenguitar.editor.action.note.TGChangeVelocityAction;
import app.chickenguitar.editor.action.note.TGCleanBeatAction;
import app.chickenguitar.editor.action.note.TGDecrementNoteSemitoneAction;
import app.chickenguitar.editor.action.note.TGDeleteNoteOrRestAction;
import app.chickenguitar.editor.action.note.TGIncrementNoteSemitoneAction;
import app.chickenguitar.editor.action.note.TGInsertChordAction;
import app.chickenguitar.android.action.impl.note.TGDropNoteAction;
import app.chickenguitar.android.action.impl.selection.TGDeleteSelectionAction;
import app.chickenguitar.android.action.impl.selection.TGDuplicateSelectionAction;
import app.chickenguitar.android.action.impl.selection.TGMoveSelectionAction;
import app.chickenguitar.android.action.impl.selection.TGSetSelectionDurationAction;
import app.chickenguitar.android.action.impl.selection.TGTransposeSelectionAction;
import app.chickenguitar.editor.action.note.TGInsertRestBeatAction;
import app.chickenguitar.editor.action.note.TGInsertTextAction;
import app.chickenguitar.editor.action.note.TGMoveBeatsAction;
import app.chickenguitar.editor.action.note.TGMoveBeatsLeftAction;
import app.chickenguitar.editor.action.note.TGMoveBeatsRightAction;
import app.chickenguitar.editor.action.note.TGRemoveChordAction;
import app.chickenguitar.editor.action.note.TGRemoveTextAction;
import app.chickenguitar.editor.action.note.TGSetNoteFretNumberAction;
import app.chickenguitar.editor.action.note.TGSetVoiceAutoAction;
import app.chickenguitar.editor.action.note.TGSetVoiceDownAction;
import app.chickenguitar.editor.action.note.TGSetVoiceUpAction;
import app.chickenguitar.editor.action.note.TGShiftNoteDownAction;
import app.chickenguitar.editor.action.note.TGShiftNoteUpAction;
import app.chickenguitar.editor.action.song.TGClearSongAction;
import app.chickenguitar.editor.action.song.TGCopySongFromAction;
import app.chickenguitar.editor.action.track.TGAddNewTrackAction;
import app.chickenguitar.editor.action.track.TGAddTrackAction;
import app.chickenguitar.editor.action.track.TGChangeTrackMuteAction;
import app.chickenguitar.editor.action.track.TGChangeTrackPropertiesAction;
import app.chickenguitar.editor.action.track.TGChangeTrackSoloAction;
import app.chickenguitar.editor.action.track.TGChangeTrackTuningAction;
import app.chickenguitar.editor.action.track.TGCloneTrackAction;
import app.chickenguitar.editor.action.track.TGCopyTrackFromAction;
import app.chickenguitar.editor.action.track.TGMoveTrackDownAction;
import app.chickenguitar.editor.action.track.TGMoveTrackUpAction;
import app.chickenguitar.editor.action.track.TGRemoveTrackAction;
import app.chickenguitar.editor.action.track.TGSetTrackChannelAction;
import app.chickenguitar.editor.action.track.TGSetTrackInfoAction;
import app.chickenguitar.editor.action.track.TGSetTrackLyricsAction;
import app.chickenguitar.editor.action.track.TGSetTrackMuteAction;
import app.chickenguitar.editor.action.track.TGSetTrackNameAction;
import app.chickenguitar.editor.action.track.TGSetTrackSoloAction;
import app.chickenguitar.editor.action.track.TGSetTrackStringCountAction;
import app.chickenguitar.editor.action.transport.TGTransportCountDownAction;
import app.chickenguitar.editor.action.transport.TGTransportMetronomeAction;
import app.chickenguitar.util.TGContext;

public class TGActionInstaller {

	private TGActionAdapterManager manager;
	private TGActionConfigMap configMap;

	public TGActionInstaller(TGActionAdapterManager manager) {
		this.manager = manager;
		this.configMap = new TGActionConfigMap();
	}

	public void installDefaultActions(){
		TGContext context = this.manager.getContext();
		//shortcuts actions
		installAction(new TGShortcutsHelpAction(context));

		//file actions
		installAction(new TGLoadSongAction(context));
		installAction(new TGNewSongAction(context));
		installAction(new TGLoadTemplateAction(context));
		installAction(new TGReadSongAction(context));
		installAction(new TGWriteSongAction(context));

		//edit actions
		installAction(new TGUndoAction(context));
		installAction(new TGRedoAction(context));
		installAction(new TGSetVoice1Action(context));
		installAction(new TGSetVoice2Action(context));

		//caret actions
		installAction(new TGMoveToAction(context));
		installAction(new TGGoRightAction(context));
		installAction(new TGGoLeftAction(context));
		installAction(new TGGoUpAction(context));
		installAction(new TGGoDownAction(context));
		installAction(new TGMoveToAxisPositionAction(context));

		//song actions
		installAction(new TGCopySongFromAction(context));
		installAction(new TGClearSongAction(context));
		installAction(new TGOpenTempoDialogAction(context));
		installAction(new TGOpenClefDialogAction(context));
		installAction(new TGOpenKeySignatureDialogAction(context));
		installAction(new TGOpenRepeatCloseDialogAction(context));
		installAction(new TGOpenRepeatAlternativeDialogAction(context));
		installAction(new TGOpenTripletFeelDialogAction(context));

		//track actions
		installAction(new TGAddTrackAction(context));
		installAction(new TGAddNewTrackAction(context));
		installAction(new TGSetTrackMuteAction(context));
		installAction(new TGSetTrackSoloAction(context));
		installAction(new TGChangeTrackMuteAction(context));
		installAction(new TGChangeTrackSoloAction(context));
		installAction(new TGCloneTrackAction(context));
		installAction(new TGGoFirstTrackAction(context));
		installAction(new TGGoLastTrackAction(context));
		installAction(new TGGoNextTrackAction(context));
		installAction(new TGGoPreviousTrackAction(context));
		installAction(new TGGoToTrackAction(context));
		installAction(new TGMoveTrackDownAction(context));
		installAction(new TGMoveTrackUpAction(context));
		installAction(new TGRemoveTrackAction(context));
		installAction(new TGSetTrackInfoAction(context));
		installAction(new TGSetTrackNameAction(context));
		installAction(new TGSetTrackChannelAction(context));
		installAction(new TGSetTrackStringCountAction(context));
		installAction(new TGChangeTrackTuningAction(context));
		installAction(new TGCopyTrackFromAction(context));
		installAction(new TGChangeTrackPropertiesAction(context));
		installAction(new TGSetTrackLyricsAction(context));
		installAction(new TGOpenLyricsDialogAction(context));
		installAction(new TGOpenSongInfoDialogAction(context));
		installAction(new TGOpenTrackNameDialogAction(context));
		installAction(new TGOpenTrackChannelDialogAction(context));
		installAction(new TGOpenTrackTuningDialogAction(context));
		installAction(new TGOpenTrackStringCountDialogAction(context));

		//measure actions
		installAction(new TGAddMeasureAction(context));
		installAction(new TGAddMeasureListAction(context));
		installAction(new TGCleanMeasureAction(context));
		installAction(new TGCleanMeasureListAction(context));
		installAction(new TGGoFirstMeasureAction(context));
		installAction(new TGGoLastMeasureAction(context));
		installAction(new TGGoNextMeasureAction(context));
		installAction(new TGGoPreviousMeasureAction(context));
		installAction(new TGRemoveMeasureAction(context));
		installAction(new TGRemoveMeasureRangeAction(context));
		installAction(new TGInsertMeasuresAction(context));
		installAction(new TGCopyMeasureFromAction(context));
		installAction(new TGCopyMeasureAction(context));
		installAction(new TGPasteMeasureAction(context));
		installAction(new TGFixMeasureVoiceAction(context));
		installAction(new TGOpenMeasureCopyDialogAction(context));
		installAction(new TGOpenMeasurePasteDialogAction(context));
		installAction(new TGOpenMeasureAddDialogAction(context));
		installAction(new TGOpenMeasureCleanDialogAction(context));
		installAction(new TGOpenMeasureRemoveDialogAction(context));


		//beat actions
		installAction(new TGChangeNoteAction(context));
		installAction(new TGChangeTiedNoteAction(context));
		installAction(new TGChangeVelocityAction(context));
		installAction(new TGCleanBeatAction(context));
		installAction(new TGDecrementNoteSemitoneAction(context));
		installAction(new TGDeleteNoteOrRestAction(context));
		installAction(new TGIncrementNoteSemitoneAction(context));
		installAction(new TGInsertRestBeatAction(context));
		// T11 - chen not bang keo tha. Phai co ca o TGActionConfigMap, neu khong
		// action se im lang khong lam gi.
		installAction(new TGDropNoteAction(context));
		// T36 - lam viec tren vung chon quet duoc (T35). Phai co ca o TGActionConfigMap.
		installAction(new TGMoveSelectionAction(context));
		installAction(new TGDeleteSelectionAction(context));
		installAction(new TGDuplicateSelectionAction(context));
		installAction(new TGTransposeSelectionAction(context));
		installAction(new TGSetSelectionDurationAction(context));
		installAction(new TGMoveBeatsAction(context));
		installAction(new TGMoveBeatsLeftAction(context));
		installAction(new TGMoveBeatsRightAction(context));
		installAction(new TGRemoveUnusedVoiceAction(context));
		installAction(new TGSetVoiceAutoAction(context));
		installAction(new TGSetVoiceDownAction(context));
		installAction(new TGSetVoiceUpAction(context));
		installAction(new TGShiftNoteDownAction(context));
		installAction(new TGShiftNoteUpAction(context));
		installAction(new TGChangePickStrokeDownAction(context));
		installAction(new TGChangePickStrokeUpAction(context));
		installAction(new TGChangeStrokeAction(context));
		installAction(new TGInsertTextAction(context));
		installAction(new TGRemoveTextAction(context));
		installAction(new TGOpenTextDialogAction(context));
		installAction(new TGOpenStrokeDialogAction(context));
		// Thêm chord actions
		installAction(new TGInsertChordAction(context));
		installAction(new TGRemoveChordAction(context));
		for( int i = 0 ; i < 10 ; i ++ ){
			installAction(new TGSetNoteFretNumberAction(context, i));
		}

		//effect actions
		installAction(new TGChangeAccentuatedNoteAction(context));
		installAction(new TGChangeBendNoteAction(context));
		installAction(new TGChangeDeadNoteAction(context));
		installAction(new TGChangeFadeInAction(context));
		installAction(new TGChangeGhostNoteAction(context));
		installAction(new TGChangeGraceNoteAction(context));
		installAction(new TGChangeHammerNoteAction(context));
		installAction(new TGChangeHarmonicNoteAction(context));
		installAction(new TGChangeHeavyAccentuatedNoteAction(context));
		installAction(new TGChangeLetRingAction(context));
		installAction(new TGChangePalmMuteAction(context));
		installAction(new TGChangePoppingAction(context));
		installAction(new TGChangeSlappingAction(context));
		installAction(new TGChangeSlideNoteAction(context));
		installAction(new TGChangeStaccatoAction(context));
		installAction(new TGChangeTappingAction(context));
		installAction(new TGChangeTremoloBarAction(context));
		installAction(new TGChangeTremoloPickingAction(context));
		installAction(new TGChangeTrillNoteAction(context));
		installAction(new TGChangeVibratoNoteAction(context));
		installAction(new TGOpenBendDialogAction(context));
		installAction(new TGOpenTremoloBarDialogAction(context));
		installAction(new TGOpenHarmonicDialogAction(context));
		installAction(new TGOpenGraceDialogAction(context));
		installAction(new TGOpenTrillDialogAction(context));
		installAction(new TGOpenTremoloPickingDialogAction(context));

		//duration actions
		installAction(new TGSetDurationAction(context));
		installAction(new TGSetWholeDurationAction(context));
		installAction(new TGSetHalfDurationAction(context));
		installAction(new TGSetQuarterDurationAction(context));
		installAction(new TGSetEighthDurationAction(context));
		installAction(new TGSetSixteenthDurationAction(context));
		installAction(new TGSetThirtySecondDurationAction(context));
		installAction(new TGSetSixtyFourthDurationAction(context));
		installAction(new TGSetDivisionTypeDurationAction(context));
		installAction(new TGChangeDottedDurationAction(context));
		installAction(new TGChangeDoubleDottedDurationAction(context));
		installAction(new TGIncrementDurationAction(context));
		installAction(new TGDecrementDurationAction(context));
		installAction(new TGOpenDivisionTypeDialogAction(context));

		//composition actions
		installAction(new TGChangeTempoAction(context));
		installAction(new TGChangeTempoRangeAction(context));
		installAction(new TGChangeClefAction(context));
		installAction(new TGChangeTimeSignatureAction(context));
		installAction(new TGChangeKeySignatureAction(context));
		installAction(new TGChangeTripletFeelAction(context));
		installAction(new TGChangeInfoAction(context));
		installAction(new TGRepeatOpenAction(context));
		installAction(new TGRepeatCloseAction(context));
		installAction(new TGRepeatAlternativeAction(context));
		installAction(new TGOpenTimeSignatureDialogAction(context));

		//channel actions
		installAction(new TGSetChannelsAction(context));
		installAction(new TGAddChannelAction(context));
		installAction(new TGAddNewChannelAction(context));
		installAction(new TGRemoveChannelAction(context));
		installAction(new TGUpdateChannelAction(context));

		//transport actions
		installAction(new TGTransportPlayAction(context));
		installAction(new TGTransportStopAction(context));
		installAction(new TGTransportMetronomeAction(context));
		installAction(new TGTransportCountDownAction(context));
		installAction(new TGTransportSetLoopSHeaderAction(context));
		installAction(new TGTransportSetLoopEHeaderAction(context));
		installAction(new TGTransportLoadSettingsAction(context));
		installAction(new TGShowMetronomeDialogAction(context));

		//layout actions
		installAction(new TGSetLayoutScaleAction(context));
		installAction(new TGSetScoreEnabledAction(context));
		installAction(new TGSetTablatureEnabledAction(context));
		installAction(new TGSetChordNameEnabledAction(context));
		installAction(new TGSetChordDiagramEnabledAction(context));
		installAction(new TGToggleHighlightPlayedBeatAction(context));
		installAction(new TGSetContinuousScrollEnabledAction(context));
		installAction(new TGSetLyricsEnabledAction(context));
		installAction(new TGSetTextEnabledAction(context));

		//view actions
		installAction(new TGToggleTabKeyboardAction(context));
		installAction(new TGShowSmartMenuAction(context));

		//storage
		installAction(new TGUriReadAction(context));
		installAction(new TGUriWriteAction(context));
		installAction(new TGOpenDocumentAction(context));
		installAction(new TGSaveDocumentAction(context));
		installAction(new TGSaveDocumentAsAction(context));
		installAction(new TGStorageLoadSettingsAction(context));

		//browser actions
		installAction(new TGBrowserCloseAction(context));
		installAction(new TGBrowserCdRootAction(context));
		installAction(new TGBrowserCdUpAction(context));
		installAction(new TGBrowserCdElementAction(context));
		installAction(new TGBrowserRefreshAction(context));
		installAction(new TGBrowserOpenElementAction(context));
		installAction(new TGBrowserSaveElementAction(context));
		installAction(new TGBrowserSaveNewElementAction(context));
		installAction(new TGBrowserSaveCurrentElementAction(context));
		installAction(new TGBrowserPrepareForReadAction(context));
		installAction(new TGBrowserPrepareForWriteAction(context));
		installAction(new TGBrowserLoadSessionAction(context));
		installAction(new TGBrowserOpenSessionAction(context));
		installAction(new TGBrowserCloseSessionAction(context));
		installAction(new TGBrowserAddCollectionAction(context));
		installAction(new TGBrowserRemoveCollectionAction(context));
		installAction(new TGBrowserRunnableAction(context));

		//intent actions
		installAction(new TGProcessIntentAction(context));

		//gui actions
		installAction(new TGBackAction(context));
		installAction(new TGExitAction(context));
		installAction(new TGFinishAction(context));
		installAction(new TGOpenDialogAction(context));
		installAction(new TGOpenMenuAction(context));
		installAction(new TGOpenCabMenuAction(context));
		installAction(new TGOpenFragmentAction(context));
		installAction(new TGStartActivityForResultAction(context));
		installAction(new TGRequestPermissionsAction(context));
	}

	public void installAction(TGActionBase action) {
		String actionId = action.getName();

		TGActionManager.getInstance(this.manager.getContext()).mapAction(actionId, action);
		TGActionConfig config = this.configMap.get(actionId);
		if( config != null ) {
			if( config.isDisableOnPlaying() ) {
				this.manager.getDisableOnPlayInterceptor().addActionId(actionId);
			}
			if( config.isStopTransport() ) {
				this.manager.getStopTransportInterceptor().addActionId(actionId);
			}
			if( config.isSyncThread() ) {
				this.manager.getSyncThreadInterceptor().addActionId(actionId);
			}
			if( config.isLockableAction() ) {
				this.manager.getLockableActionListener().addActionId(actionId);
			}
			// Che do Xem/Phat chan moi lenh sua ban nhac (T24). Danh sach sinh ra
			// tu day nen lenh moi them chi can danh dau dung trong TGActionConfigMap
			// la tu dong duoc chan - khong phai nho sua them cho nao.
			if( config.isDocumentModifier() ) {
				this.manager.getModeEditGateInterceptor().addActionId(actionId);
			}

			this.manager.getUpdatableActionListener().getControllers().set(actionId, config.getUpdateController());
			this.manager.getUndoableActionListener().getControllers().set(actionId, config.getUndoableController());
		}
	}
}