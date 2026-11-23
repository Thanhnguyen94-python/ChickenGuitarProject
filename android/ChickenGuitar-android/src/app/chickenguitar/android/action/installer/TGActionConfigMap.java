package app.chickenguitar.android.action.installer;

import app.chickenguitar.android.action.TGActionMap;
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
import app.chickenguitar.android.action.impl.layout.TGSetTextEnabledAction;
import app.chickenguitar.android.action.impl.layout.TGToggleHighlightPlayedBeatAction;
import app.chickenguitar.android.action.impl.measure.TGGoFirstMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoLastMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoNextMeasureAction;
import app.chickenguitar.android.action.impl.measure.TGGoPreviousMeasureAction;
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
import app.chickenguitar.android.action.listener.cache.TGUpdateController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateAddedMeasureController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateAddedTrackController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateChannelsController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateItemsController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateLoadedSongController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateMeasureController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateModifiedChannelController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateModifiedDurationController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateModifiedNoteController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateModifiedVelocityController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdatePlayerTracksController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateRemovedMeasureController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateRemovedTrackController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateSavedSongController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateShiftedNoteController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateSongController;
import app.chickenguitar.android.action.listener.cache.controller.TGUpdateTransportPositionController;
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
import app.chickenguitar.editor.action.duration.TGSetSixtyFourthDurationAction;
import app.chickenguitar.editor.action.duration.TGSetThirtySecondDurationAction;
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
import app.chickenguitar.editor.action.note.TGChangeStrokeAction;
import app.chickenguitar.editor.action.note.TGChangePickStrokeDownAction;
import app.chickenguitar.editor.action.note.TGChangePickStrokeUpAction;
import app.chickenguitar.editor.action.note.TGChangeTiedNoteAction;
import app.chickenguitar.editor.action.note.TGChangeVelocityAction;
import app.chickenguitar.editor.action.note.TGCleanBeatAction;
import app.chickenguitar.editor.action.note.TGDecrementNoteSemitoneAction;
import app.chickenguitar.editor.action.note.TGDeleteNoteOrRestAction;
import app.chickenguitar.editor.action.note.TGIncrementNoteSemitoneAction;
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
import app.chickenguitar.editor.action.note.TGRemoveTextAction;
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
import app.chickenguitar.editor.undo.TGUndoableActionController;
import app.chickenguitar.editor.undo.impl.channel.TGUndoableChannelGenericController;
import app.chickenguitar.editor.undo.impl.channel.TGUndoableModifyChannelController;
import app.chickenguitar.editor.undo.impl.custom.TGUndoableAltRepeatController;
import app.chickenguitar.editor.undo.impl.custom.TGUndoableClefController;
import app.chickenguitar.editor.undo.impl.custom.TGUndoableCloseRepeatController;
import app.chickenguitar.editor.undo.impl.custom.TGUndoableKeySignatureController;
import app.chickenguitar.editor.undo.impl.custom.TGUndoableOpenRepeatController;
import app.chickenguitar.editor.undo.impl.custom.TGUndoableSongInfoController;
import app.chickenguitar.editor.undo.impl.custom.TGUndoableTempoController;
import app.chickenguitar.editor.undo.impl.custom.TGUndoableTimeSignatureController;
import app.chickenguitar.editor.undo.impl.custom.TGUndoableTripletFeelController;
import app.chickenguitar.editor.undo.impl.measure.TGUndoableAddMeasureController;
import app.chickenguitar.editor.undo.impl.measure.TGUndoableMeasureGenericController;
import app.chickenguitar.editor.undo.impl.measure.TGUndoableRemoveMeasureController;
import app.chickenguitar.editor.undo.impl.song.TGUndoableSongGenericController;
import app.chickenguitar.editor.undo.impl.track.TGUndoableAddTrackController;
import app.chickenguitar.editor.undo.impl.track.TGUndoableCloneTrackController;
import app.chickenguitar.editor.undo.impl.track.TGUndoableMoveTrackDownController;
import app.chickenguitar.editor.undo.impl.track.TGUndoableMoveTrackUpController;
import app.chickenguitar.editor.undo.impl.track.TGUndoableRemoveTrackController;
import app.chickenguitar.editor.undo.impl.track.TGUndoableTrackGenericController;
import app.chickenguitar.editor.undo.impl.track.TGUndoableTrackInfoController;
import app.chickenguitar.editor.undo.impl.track.TGUndoableTrackSoloMuteController;

public class TGActionConfigMap extends TGActionMap<TGActionConfig> {

	public static final int LOCKABLE = 0x01;
	public static final int SYNC_THREAD = 0x02;
	public static final int DISABLE_ON_PLAY = 0x04;
	public static final int STOP_TRANSPORT = 0x08;
	public static final int DISABLE_PROCESSING = 0x10;
	/**
	 * Lenh nay SUA BAN NHAC nhung khong tu gan bo hoan tac (vi no uy quyen cho
	 * lenh khac, hoac vi no la chinh bo hoan tac). Phai danh dau tay de che do
	 * Xem/Phat chan duoc - xem TGModeEditGateInterceptor.
	 */
	public static final int EDITS_SONG = 0x20;
	/**
	 * Lenh co bo hoan tac nhung VAN duoc phep o che do Xem/Phat. Chi danh cho
	 * tat/mo tieng tung be (mute/solo): do la thao tac TAP DAN - nguoi dung tat
	 * tieng guitar roi danh theo - chan no se lam che do Xem vo dung.
	 */
	public static final int READ_ONLY_SAFE = 0x40;

	private static final TGUpdateController UPDATE_ITEMS_CTL = new TGUpdateItemsController();
	private static final TGUpdateController UPDATE_MEASURE_CTL = new TGUpdateMeasureController();
	private static final TGUpdateController UPDATE_SONG_CTL = new TGUpdateSongController();
	private static final TGUpdateController UPDATE_SONG_LOADED_CTL = new TGUpdateLoadedSongController();
	private static final TGUpdateController UPDATE_SONG_SAVED_CTL = new TGUpdateSavedSongController();
	private static final TGUpdateController UPDATE_CHANNELS_CTL = new TGUpdateChannelsController();

	private static final TGUndoableActionController UNDOABLE_SONG_GENERIC = new TGUndoableSongGenericController();
	private static final TGUndoableActionController UNDOABLE_MEASURE_GENERIC = new TGUndoableMeasureGenericController();
	private static final TGUndoableActionController UNDOABLE_TRACK_GENERIC = new TGUndoableTrackGenericController();
	private static final TGUndoableActionController UNDOABLE_CHANNEL_GENERIC = new TGUndoableChannelGenericController();

	public TGActionConfigMap() {
		this.createConfigMap();
	}

	public void createConfigMap() {
		//Bạn có thể thêm DISABLE_ON_PLAY nếu muốn nó vô hiệu khi đang phát nhạc.
		//file actions
		this.map(TGLoadSongAction.NAME, LOCKABLE | STOP_TRANSPORT | DISABLE_ON_PLAY, UPDATE_SONG_LOADED_CTL);
		this.map(TGNewSongAction.NAME, LOCKABLE | STOP_TRANSPORT | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGLoadTemplateAction.NAME, LOCKABLE | STOP_TRANSPORT | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGReadSongAction.NAME, LOCKABLE | STOP_TRANSPORT | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGWriteSongAction.NAME, LOCKABLE , UPDATE_SONG_SAVED_CTL);

		//edit actions
		this.map(TGUndoAction.NAME, LOCKABLE | DISABLE_ON_PLAY | EDITS_SONG, UPDATE_ITEMS_CTL);
		this.map(TGRedoAction.NAME, LOCKABLE | DISABLE_ON_PLAY | EDITS_SONG, UPDATE_ITEMS_CTL);
		this.map(TGSetVoice1Action.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGSetVoice2Action.NAME, LOCKABLE, UPDATE_ITEMS_CTL);

		//caret actions
		this.map(TGMoveToAction.NAME, LOCKABLE, new TGUpdateTransportPositionController());
		this.map(TGGoRightAction.NAME, LOCKABLE |  DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGGoLeftAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGGoUpAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGGoDownAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGMoveToAxisPositionAction.NAME, LOCKABLE, null);


		//song actions
		this.map(TGCopySongFromAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_SONG_GENERIC);
		this.map(TGClearSongAction.NAME, LOCKABLE | DISABLE_ON_PLAY | EDITS_SONG, UPDATE_ITEMS_CTL);
		this.map(TGOpenSongInfoDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTempoDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTimeSignatureDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenClefDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenKeySignatureDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenRepeatCloseDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenRepeatAlternativeDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTripletFeelDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);



		//track actions
		this.map(TGAddTrackAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateAddedTrackController(), new TGUndoableAddTrackController());
		this.map(TGAddNewTrackAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateAddedTrackController(), new TGUndoableAddTrackController());
		this.map(TGSetTrackMuteAction.NAME, LOCKABLE | READ_ONLY_SAFE, new TGUpdatePlayerTracksController(), new TGUndoableTrackSoloMuteController());
		this.map(TGSetTrackSoloAction.NAME, LOCKABLE | READ_ONLY_SAFE, new TGUpdatePlayerTracksController(), new TGUndoableTrackSoloMuteController());
		this.map(TGChangeTrackMuteAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGChangeTrackSoloAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGCloneTrackAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, new TGUndoableCloneTrackController());
		this.map(TGGoFirstTrackAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGGoLastTrackAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGGoNextTrackAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGGoPreviousTrackAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGGoToTrackAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGMoveTrackDownAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, new TGUndoableMoveTrackDownController());
		this.map(TGMoveTrackUpAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, new TGUndoableMoveTrackUpController());
		this.map(TGRemoveTrackAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateRemovedTrackController(), new TGUndoableRemoveTrackController());
		this.map(TGSetTrackInfoAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL, new TGUndoableTrackInfoController());
		this.map(TGSetTrackNameAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGSetTrackChannelAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_TRACK_GENERIC);
		this.map(TGSetTrackStringCountAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_TRACK_GENERIC);
		this.map(TGChangeTrackTuningAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_TRACK_GENERIC);
		this.map(TGChangeTrackPropertiesAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGCopyTrackFromAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_TRACK_GENERIC);
		this.map(TGSetTrackLyricsAction.NAME, LOCKABLE, UPDATE_SONG_CTL, UNDOABLE_TRACK_GENERIC);
		this.map(TGOpenLyricsDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTrackNameDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTrackChannelDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTrackTuningDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTrackStringCountDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);


		//measure actions
		this.map(TGAddMeasureAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateAddedMeasureController(), new TGUndoableAddMeasureController());
		this.map(TGAddMeasureListAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGCleanMeasureAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGCleanMeasureListAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGGoFirstMeasureAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGGoLastMeasureAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGGoNextMeasureAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGGoPreviousMeasureAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGRemoveMeasureAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateRemovedMeasureController(), new TGUndoableRemoveMeasureController());
		this.map(TGRemoveMeasureRangeAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGCopyMeasureFromAction.NAME, LOCKABLE, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGInsertMeasuresAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_SONG_GENERIC);
		this.map(TGCopyMeasureAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGPasteMeasureAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_SONG_GENERIC);
		this.map(TGFixMeasureVoiceAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGOpenMeasureCopyDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenMeasurePasteDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenMeasureAddDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenMeasureCleanDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenMeasureRemoveDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);

		//beat actions
		this.map(TGChangeNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateModifiedNoteController(), UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeTiedNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeVelocityAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateModifiedVelocityController(), UNDOABLE_MEASURE_GENERIC);
		this.map(TGCleanBeatAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGDecrementNoteSemitoneAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGDeleteNoteOrRestAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGIncrementNoteSemitoneAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGInsertRestBeatAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		// T11 - keo tha. Khong gan bo cap nhat/hoan tac: action nay uy quyen cho
		// TGChangeNoteAction (hoac TGInsertRestBeatAction) va action duoc uy quyen
		// da mang san ca hai. Gan them o day se chay hai lan.
		this.map(TGDropNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY | EDITS_SONG, null);
		// T36 - vung chon vat qua nhieu o nhip, nen hoan tac phai la SONG generic.
		// UNDOABLE_MEASURE_GENERIC chi chup dung mot o nhip (cai o ATTRIBUTE_MEASURE),
		// hoan tac se tra lai thieu. Lenh dan o nhip co san cung dung song generic.
		this.map(TGMoveSelectionAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_SONG_GENERIC);
		this.map(TGDeleteSelectionAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_SONG_GENERIC);
		this.map(TGDuplicateSelectionAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_SONG_GENERIC);
		this.map(TGTransposeSelectionAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_SONG_GENERIC);
		this.map(TGSetSelectionDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_SONG_GENERIC);
		this.map(TGMoveBeatsAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, UNDOABLE_TRACK_GENERIC);
		this.map(TGMoveBeatsLeftAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGMoveBeatsRightAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGRemoveUnusedVoiceAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGSetVoiceAutoAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGSetVoiceDownAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGSetVoiceUpAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGShiftNoteDownAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateShiftedNoteController(), UNDOABLE_MEASURE_GENERIC);
		this.map(TGShiftNoteUpAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateShiftedNoteController(), UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangePickStrokeDownAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangePickStrokeUpAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeStrokeAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGInsertTextAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGRemoveTextAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGOpenTextDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenStrokeDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);


		//effect actions
		this.map(TGChangeAccentuatedNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeBendNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeDeadNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeFadeInAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeGhostNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeGraceNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeHammerNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeHarmonicNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeHeavyAccentuatedNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeLetRingAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangePalmMuteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangePoppingAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeSlappingAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeSlideNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeStaccatoAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeTappingAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeTremoloBarAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeTremoloPickingAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeTrillNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGChangeVibratoNoteAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, UNDOABLE_MEASURE_GENERIC);
		this.map(TGOpenBendDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTremoloBarDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenHarmonicDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenGraceDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTrillDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenTremoloPickingDialogAction.NAME, LOCKABLE | DISABLE_ON_PLAY | SYNC_THREAD, UPDATE_ITEMS_CTL);

		//duration actions
		this.map(TGSetDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, new TGUpdateModifiedDurationController(), UNDOABLE_MEASURE_GENERIC);
		this.map(TGSetWholeDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGSetHalfDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGSetQuarterDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGSetEighthDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGSetSixteenthDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGSetThirtySecondDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGSetSixtyFourthDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGSetDivisionTypeDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGChangeDottedDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGChangeDoubleDottedDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGIncrementDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGDecrementDurationAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGOpenDivisionTypeDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);

		//composition actions
		this.map(TGChangeTempoAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, new TGUndoableTempoController());
		this.map(TGChangeTempoRangeAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGChangeClefAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, new TGUndoableClefController());
		this.map(TGChangeTimeSignatureAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, new TGUndoableTimeSignatureController());
		this.map(TGChangeKeySignatureAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, new TGUndoableKeySignatureController());
		this.map(TGChangeTripletFeelAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_SONG_CTL, new TGUndoableTripletFeelController());
		this.map(TGChangeInfoAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL, new TGUndoableSongInfoController());
		this.map(TGRepeatOpenAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, new TGUndoableOpenRepeatController());
		this.map(TGRepeatCloseAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, new TGUndoableCloseRepeatController());
		this.map(TGRepeatAlternativeAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_MEASURE_CTL, new TGUndoableAltRepeatController());

		//channel actions
		this.map(TGSetChannelsAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_CHANNELS_CTL, UNDOABLE_CHANNEL_GENERIC);
		this.map(TGAddChannelAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_CHANNELS_CTL, UNDOABLE_CHANNEL_GENERIC);
		this.map(TGAddNewChannelAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_CHANNELS_CTL, UNDOABLE_CHANNEL_GENERIC);
		this.map(TGRemoveChannelAction.NAME, LOCKABLE | DISABLE_ON_PLAY, UPDATE_CHANNELS_CTL, UNDOABLE_CHANNEL_GENERIC);
		this.map(TGUpdateChannelAction.NAME, LOCKABLE, new TGUpdateModifiedChannelController(), new TGUndoableModifyChannelController());

		//transport actions
		this.map(TGTransportPlayAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGTransportStopAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGTransportMetronomeAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGTransportCountDownAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGTransportSetLoopSHeaderAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGTransportSetLoopEHeaderAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGTransportLoadSettingsAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);

		//layout actions
		this.map(TGSetLayoutScaleAction.NAME, LOCKABLE , UPDATE_SONG_CTL);//TODO test thử khi chơi nhạc có thể cho zomm màn hình
		this.map(TGSetScoreEnabledAction.NAME, LOCKABLE, UPDATE_SONG_CTL);
		this.map(TGSetChordNameEnabledAction.NAME, LOCKABLE, UPDATE_SONG_CTL);
		this.map(TGSetChordDiagramEnabledAction.NAME, LOCKABLE, UPDATE_SONG_CTL);
		this.map(TGToggleHighlightPlayedBeatAction.NAME, LOCKABLE, UPDATE_SONG_CTL);
		this.map(TGSetContinuousScrollEnabledAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGSetLyricsEnabledAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_SONG_CTL);
		this.map(TGSetTextEnabledAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_SONG_CTL);

		//view actions
		this.map(TGToggleTabKeyboardAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGShowSmartMenuAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);

		//browser actions
		this.map(TGBrowserCloseAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserCdRootAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserCdUpAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserCdElementAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserRefreshAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserOpenElementAction.NAME, LOCKABLE | STOP_TRANSPORT | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);
		this.map(TGBrowserSaveElementAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserSaveNewElementAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserSaveCurrentElementAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserPrepareForReadAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserPrepareForWriteAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserLoadSessionAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserOpenSessionAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserCloseSessionAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserAddCollectionAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserRemoveCollectionAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGBrowserRunnableAction.NAME, LOCKABLE, null);

		//storage actions
		this.map(TGUriReadAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGUriWriteAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGOpenDocumentAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGSaveDocumentAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGSaveDocumentAsAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);
		this.map(TGStorageLoadSettingsAction.NAME, LOCKABLE, UPDATE_ITEMS_CTL);

		//intent actions
		this.map(TGProcessIntentAction.NAME, LOCKABLE | STOP_TRANSPORT | DISABLE_ON_PLAY, UPDATE_ITEMS_CTL);

		//gui actions
		this.map(TGOpenDialogAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenMenuAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenCabMenuAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGOpenFragmentAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGStartActivityForResultAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGRequestPermissionsAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGBackAction.NAME, LOCKABLE | SYNC_THREAD, UPDATE_ITEMS_CTL);
		this.map(TGExitAction.NAME, LOCKABLE, null);
		this.map(TGFinishAction.NAME, LOCKABLE | SYNC_THREAD, null);
	}

	private void map(String actionId, int flags, TGUpdateController updateController) {
		this.map(actionId, flags, updateController, null);
	}

	private void map(String actionId, int flags, TGUpdateController updateController, TGUndoableActionController undoableController) {
		TGActionConfig tgActionConfig = new TGActionConfig();
		tgActionConfig.setUpdateController(updateController);
		tgActionConfig.setUndoableController(undoableController);
		tgActionConfig.setLockableAction((flags & LOCKABLE) != 0);
		tgActionConfig.setDisableOnPlaying((flags & DISABLE_ON_PLAY) != 0);
		tgActionConfig.setStopTransport((flags & STOP_TRANSPORT) != 0);
		tgActionConfig.setSyncThread((flags & SYNC_THREAD) != 0);
		// Mot lenh "sua ban nhac" la lenh phai hoan tac duoc. Dung chinh dieu kien
		// do lam danh sach chan cua che do (T24), khong viet lai danh sach thu hai
		// - hai danh sach roi ra la cach de sot nhat.
		tgActionConfig.setDocumentModifier(((flags & READ_ONLY_SAFE) == 0)
				&& (undoableController != null || (flags & EDITS_SONG) != 0));

		this.set(actionId, tgActionConfig);
	}
}
