package app.chickenguitar.android.activity

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.ContextMenu
import android.view.ContextMenu.ContextMenuInfo
import android.view.KeyEvent
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import app.chickenguitar.action.TGActionManager
import app.chickenguitar.android.R
import app.chickenguitar.android.action.TGActionAdapterManager
import app.chickenguitar.android.action.impl.caret.TGGoDownAction
import app.chickenguitar.android.action.impl.caret.TGGoLeftAction
import app.chickenguitar.android.action.impl.caret.TGGoRightAction
import app.chickenguitar.android.action.impl.caret.TGGoUpAction
import app.chickenguitar.android.action.impl.gui.TGBackAction
import app.chickenguitar.android.action.impl.gui.TGFinishAction
import app.chickenguitar.android.action.impl.gui.TGOpenDialogAction
import app.chickenguitar.android.action.impl.gui.TGOpenMenuAction
import app.chickenguitar.android.action.impl.intent.TGProcessIntentAction
import app.chickenguitar.android.action.impl.storage.TGSaveDocumentAction
import app.chickenguitar.android.action.impl.transport.TGTransportPlayAction
import app.chickenguitar.android.drawer.TGDrawerManager
import app.chickenguitar.android.error.TGErrorHandlerImpl
import app.chickenguitar.android.fragment.impl.TGMainFragmentController
import app.chickenguitar.android.menu.controller.TGMenuContextualInflater
import app.chickenguitar.android.menu.controller.TGMenuController
import app.chickenguitar.android.menu.controller.impl.contextual.TGTransportMenu
import app.chickenguitar.android.menu.controller.impl.contextual.TGViewMenu
import app.chickenguitar.android.navigation.TGNavigationManager
import app.chickenguitar.android.properties.TGPropertiesAdapter
import app.chickenguitar.android.resource.TGResourceLoaderImpl
import app.chickenguitar.android.synchronizer.TGSynchronizerControllerImpl
import app.chickenguitar.android.transport.TGTransportAdapter
import app.chickenguitar.android.variables.TGVarAdapter
import app.chickenguitar.android.view.dialog.TGDialogController
import app.chickenguitar.android.view.dialog.info.TGAboutDialogController
import app.chickenguitar.android.view.dialog.info.TGShortcutsHelpDialogController
import app.chickenguitar.android.view.dialog.info.TGSongInfoDialogController
import app.chickenguitar.android.view.dialog.measure.TGMeasureCopyDialogController
import app.chickenguitar.android.view.dialog.measure.TGMeasurePasteDialogController
import app.chickenguitar.android.view.dialog.track.TGLyricsDialogController
import app.chickenguitar.android.view.tablature.TGSongViewController
import app.chickenguitar.document.TGDocumentContextAttributes
import app.chickenguitar.document.TGDocumentManager
import app.chickenguitar.editor.TGEditorManager
import app.chickenguitar.editor.action.TGActionProcessor
import app.chickenguitar.editor.action.duration.TGChangeDottedDurationAction
import app.chickenguitar.editor.action.duration.TGDecrementDurationAction
import app.chickenguitar.editor.action.duration.TGIncrementDurationAction
import app.chickenguitar.editor.action.effect.TGChangeLetRingAction
import app.chickenguitar.editor.action.effect.TGChangePalmMuteAction
import app.chickenguitar.editor.action.effect.TGChangeVibratoNoteAction
import app.chickenguitar.editor.action.file.TGLoadTemplateAction
import app.chickenguitar.editor.action.note.TGDecrementNoteSemitoneAction
import app.chickenguitar.editor.action.note.TGDeleteNoteOrRestAction
import app.chickenguitar.editor.action.note.TGIncrementNoteSemitoneAction
import app.chickenguitar.editor.action.note.TGInsertRestBeatAction
import app.chickenguitar.editor.action.note.TGSetNoteFretNumberAction
import app.chickenguitar.editor.action.note.TGShiftNoteDownAction
import app.chickenguitar.editor.action.note.TGShiftNoteUpAction
import app.chickenguitar.editor.action.track.TGChangeTrackMuteAction
import app.chickenguitar.editor.action.transport.TGTransportMetronomeAction
import app.chickenguitar.player.base.MidiPlayer
import app.chickenguitar.resource.TGResourceBundle
import app.chickenguitar.resource.TGResourceManager
import app.chickenguitar.song.helpers.tuning.TuningManager
import app.chickenguitar.thread.TGMultiThreadHandler
import app.chickenguitar.thread.TGThreadManager
import app.chickenguitar.util.TGAbstractContext
import app.chickenguitar.util.TGContext
import app.chickenguitar.util.TGLock
import app.chickenguitar.util.TGMessagesManager
import app.chickenguitar.util.TGSynchronizer
import app.chickenguitar.util.error.TGErrorManager
import app.chickenguitar.util.plugin.TGPluginManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import app.chickenguitar.android.view.dialog.text.TGTextDialogController
import app.chickenguitar.editor.action.edit.TGUndoAction
import app.chickenguitar.graphics.control.TGLayoutVertical
import app.chickenguitar.graphics.control.TGLayoutHorizontal
import android.content.Context
import app.chickenguitar.editor.action.note.TGChangeTiedNoteAction

class TGActivity : AppCompatActivity(), ActivityCompat.OnRequestPermissionsResultCallback {
    private lateinit var toggleLayoutButton: ImageButton
    private var isHorizontal = false
    private var destroyed = false
    private var context: TGContext? = null
    lateinit var navigationManager: TGNavigationManager
        private set
    lateinit var drawerManager: TGDrawerManager
        private set
    lateinit var actionBarController: TGActivityActionBarController
        private set
    lateinit var resultManager: TGActivityResultManager
        private set
    lateinit var permissionResultManager: TGActivityPermissionResultManager
        private set
    private var maintainDisplayON = false
    private var isDialogShowing = false


    // Khai báo local functions trước khi dùng
    private fun updateLayoutIcon() {
        if (isHorizontal) {
            toggleLayoutButton.setImageResource(R.drawable.vertical_option_image)
        } else {
            toggleLayoutButton.setImageResource(R.drawable.horizontal_option_image)
        }
    }

    private fun toggleLayout() {
        val controller = TGSongViewController.getInstance(findContext())
        val currentStyle = controller.layout.style
        val newLayout = if (isHorizontal) {
            isHorizontal = false
            TGLayoutVertical(controller, currentStyle)
        } else {
            isHorizontal = true
            TGLayoutHorizontal(controller, currentStyle)
        }
        controller.setLayout(newLayout)

        // Bật/tắt cuộn ngang dựa trên chế độ
        if (isHorizontal) {
            controller.setHorizontalScrollEnabled(true)
        } else {
            controller.setHorizontalScrollEnabled(false)
        }

        controller.updateTablature()
        controller.redraw()
        controller.scroll.x.maximum?.let { Log.d("ScrollX", "Maximum = $it") }

        // Lưu trạng thái
        getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit().putBoolean("layout_horizontal", isHorizontal).apply()
        updateLayoutIcon()
    }



    fun resetDialogState() {
        isDialogShowing = false
        setAppBarInteraction(true)
    }
    private fun setAppBarInteraction(enabled: Boolean) {
        val toolbar: Toolbar? = findViewById(R.id.toolbar)
        toolbar?.let { tb ->
            for (i in 0 until tb.childCount) {
                tb.getChildAt(i).isEnabled = enabled
            }
            tb.isEnabled = enabled
        }
    }

    init {
        this.resultManager = TGActivityResultManager()
        this.permissionResultManager = TGActivityPermissionResultManager()
        this.navigationManager = TGNavigationManager(this)
        this.drawerManager = TGDrawerManager(this)
        this.actionBarController = TGActivityActionBarController(this)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val tgActionManager = TGActionManager.getInstance(findContext())
        if (event.isCtrlPressed && keyCode == KeyEvent.KEYCODE_S) {
            tgActionManager.execute(TGSaveDocumentAction.NAME)

            return true
        }
        if (event.isShiftPressed && keyCode == KeyEvent.KEYCODE_O) {
            this.openDialog(TGContextGridDialogController())
            return true
        }
        if (event.isCtrlPressed && keyCode == KeyEvent.KEYCODE_V) {
            this.openMenu(TGViewMenu(this))
            return true
        }
        if (event.isCtrlPressed && keyCode == KeyEvent.KEYCODE_Z) {
            tgActionManager.execute(TGUndoAction.NAME)
            return true
        }

        when (keyCode) {
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_G -> {
                tgActionManager.execute(TGTransportPlayAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_T -> {
                this.openDialog(TGTextDialogController())
                return true
            }

            KeyEvent.KEYCODE_L -> {
                this.openDialog(TGLyricsDialogController())
                return true
            }
            KeyEvent.KEYCODE_DPAD_UP -> {
                if (event.isShiftPressed) tgActionManager.execute(TGShiftNoteUpAction.NAME)
                else tgActionManager.execute(TGGoUpAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                if (event.isShiftPressed) tgActionManager.execute(TGShiftNoteDownAction.NAME)
                else tgActionManager.execute(TGGoDownAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                tgActionManager.execute(TGGoLeftAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                tgActionManager.execute(TGGoRightAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_DEL -> {
                tgActionManager.execute(TGDeleteNoteOrRestAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_TAB -> {
                tgActionManager.execute(TGInsertRestBeatAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_MINUS, KeyEvent.KEYCODE_Q -> {
                if (event.isShiftPressed) tgActionManager.execute(TGDecrementNoteSemitoneAction.NAME)
                else tgActionManager.execute(TGDecrementDurationAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_EQUALS, KeyEvent.KEYCODE_A -> {
                if (event.isShiftPressed) tgActionManager.execute(TGIncrementNoteSemitoneAction.NAME)
                else tgActionManager.execute(TGIncrementDurationAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_3,
            KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_7,
            KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_9 -> {
                val fret = keyCode - KeyEvent.KEYCODE_0
                tgActionManager.execute(TGSetNoteFretNumberAction.getActionName(fret))
                return true
            }
            KeyEvent.KEYCODE_PERIOD -> {
                tgActionManager.execute(TGChangeDottedDurationAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_D -> {
                tgActionManager.execute(TGDeleteNoteOrRestAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_I -> {
                tgActionManager.execute(TGChangeLetRingAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_N -> {
                tgActionManager.execute(TGChangeTiedNoteAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_P -> {
                tgActionManager.execute(TGChangePalmMuteAction.NAME)
                return true
            }
            KeyEvent.KEYCODE_V -> {
                tgActionManager.execute(TGChangeVibratoNoteAction.NAME)
                return true
            }
            else -> return super.onKeyUp(keyCode, event)
        }
    }

    fun openSongInfoDialog() {
        val song = TGDocumentManager.getInstance(findContext()).song
        if (song != null) {
            val controller = TGSongInfoDialogController()
            val tgActionProcessor = TGActionProcessor(findContext(), TGOpenDialogAction.NAME)
            tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_CONTROLLER, controller)
            tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_ACTIVITY, this)
            tgActionProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, song)
            tgActionProcessor.process()
        }
    }

    fun openDialog(controller: TGDialogController) {
        val tgActionProcessor = TGActionProcessor(findContext(), TGOpenDialogAction.NAME)
        tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_CONTROLLER, controller)
        tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_ACTIVITY, this)
        tgActionProcessor.process()
    }

    fun openMenu(controller: TGMenuController) {
        val tgActionProcessor = TGActionProcessor(findContext(), TGOpenMenuAction.NAME)
        tgActionProcessor.setAttribute(TGOpenMenuAction.ATTRIBUTE_MENU_CONTROLLER, controller)
        tgActionProcessor.setAttribute(TGOpenMenuAction.ATTRIBUTE_MENU_ACTIVITY, this)
        tgActionProcessor.process()
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        super.onCreate(savedInstanceState)
        this.destroyed = false
        this.attachInstance()
        this.createModules()
        this.setContentView(R.layout.activity_tg)

        toggleLayoutButton = findViewById(R.id.action_toggle_layout)
        // Khôi phục trạng thái
        isHorizontal = getSharedPreferences("app_prefs", Context.MODE_PRIVATE).getBoolean("layout_horizontal", false)
        updateLayoutIcon()
        toggleLayoutButton.setOnClickListener {
            toggleLayout()
        }

        // Thiết lập Toolbar mới
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Thiết lập sự kiện cho các nút công cụ nhanh
        findViewById<ImageButton>(R.id.action_track_lyrics).setOnClickListener {
            requirePremiumFeature("Lyrics") {
                this.openDialog(TGLyricsDialogController())
            }
        }
        findViewById<ImageButton>(R.id.action_change_text).setOnClickListener {
            this.openDialog(TGTextDialogController())
        }
        findViewById<ImageButton>(R.id.action_song_info).setOnClickListener {
            this.openSongInfoDialog()
//            Toast.makeText(this, "Chỉnh sửa thông tin bài hát", Toast.LENGTH_SHORT).show()
        }

        findViewById<ImageButton>(R.id.action_delete_note_or_rest).setOnClickListener {
            TGActionManager.getInstance(findContext()).execute(TGDeleteNoteOrRestAction.NAME)
        }

        findViewById<ImageButton>(R.id.btn_quick_save).setOnClickListener {
            TGActionManager.getInstance(findContext()).execute(TGSaveDocumentAction.NAME)

        }

        findViewById<ImageButton>(R.id.action_copy).setOnClickListener {
            this.openDialog(TGMeasureCopyDialogController())
//            Toast.makeText(this, "Project Copy!", Toast.LENGTH_SHORT).show()
        }
        findViewById<ImageButton>(R.id.action_paste).setOnClickListener {
            this.openDialog(TGMeasurePasteDialogController())
//            Toast.makeText(this, "Project Paste!", Toast.LENGTH_SHORT).show()
        }
        findViewById<ImageButton>(R.id.action_menu_view).setOnClickListener {
            this.openMenu(TGViewMenu(this))
        }


        findViewById<ImageButton>(R.id.action_transport_player).setOnClickListener {
            this.openMenu(TGTransportMenu(this))
        }
        findViewById<ImageButton>(R.id.action_menu_shortcuts_help).setOnClickListener {
            this.openDialog(TGShortcutsHelpDialogController())

        }

        findViewById<ImageButton>(R.id.add_chord).setOnClickListener {
//            this.openDialog(TGChordDialogController())//TODO add_Chord
            Toast.makeText(this, "Đang phát triển", Toast.LENGTH_SHORT).show()
        }

        findViewById<ImageButton>(R.id.action_menu_about).setOnClickListener {
            // Sử dụng openDialog và gọi constructor không tham số của Controller
            this.openDialog(TGAboutDialogController())
//            Toast.makeText(this, "Hướng dẫn!", Toast.LENGTH_SHORT).show()
        }

        val metronomeButton = findViewById<ImageButton>(R.id.action_transport_metronome)

        fun updateMetronomeColor() {
            val midiPlayer = MidiPlayer.getInstance(findContext()) // dùng findContext()
            val isEnabled = midiPlayer.isMetronomeEnabled
            Log.d("Metronome", "Trạng thái hiện tại: isEnabled = $isEnabled")
            if (isEnabled) {
                metronomeButton.setColorFilter(Color.parseColor("#004d40"))
                Log.d("Metronome", "Màu xanh (đang bật)")
            } else {
                metronomeButton.setColorFilter(Color.WHITE)
//                Log.d("Metronome", "Màu trắng (đang tắt)")
            }
        }

        updateMetronomeColor()

        metronomeButton.setOnClickListener {
            Log.d("Metronome", "Người dùng bấm nút")
            TGActionManager.getInstance(findContext()).execute(TGTransportMetronomeAction.NAME)

            metronomeButton.postDelayed({
                updateMetronomeColor()
                val midiPlayer = MidiPlayer.getInstance(findContext())
                val isEnabled = midiPlayer.isMetronomeEnabled
                val status = if (isEnabled) "Bật" else "Tắt"
                Toast.makeText(this, "Máy gõ nhịp: $status", Toast.LENGTH_SHORT).show()
            }, 50)
        }


        val muteButton = findViewById<ImageButton>(R.id.action_track_change_mute)

        fun updateMuteIcon() {
            val track = TGSongViewController.getInstance(findContext()).caret.track
            val isMuted = track?.isMute ?: false

            if (isMuted) {
                muteButton.setImageResource(android.R.drawable.ic_lock_silent_mode)
                muteButton.setColorFilter(Color.RED)
            } else {
                muteButton.setImageResource(android.R.drawable.ic_lock_silent_mode_off)
                muteButton.setColorFilter(Color.WHITE)
            }
        }

        updateMuteIcon()

        muteButton.setOnClickListener {
            val tgActionManager = TGActionManager.getInstance(findContext())
            val track = TGSongViewController.getInstance(findContext()).caret.track
            if (track != null) {
                val actionContext = tgActionManager.createActionContext()
                actionContext.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track)
                tgActionManager.execute(TGChangeTrackMuteAction.NAME, actionContext)

                muteButton.postDelayed({
                    updateMuteIcon()
                    val isMutedNow = TGSongViewController.getInstance(findContext()).caret.track.isMute
                    val status = if (isMutedNow) "Đã tắt tiếng" else "Đã bật tiếng"
                    Toast.makeText(this@TGActivity, "Track: $status", Toast.LENGTH_SHORT).show()
                }, 50)
            }
        }

        this.registerForContextMenu(findViewById(R.id.root_layout))
        this.actionBarController.setDisplayHomeAsUpEnabled(true)
        this.actionBarController.setHomeButtonEnabled(true)
        this.actionBarController.setDisplayUseLogoEnabled(true)


        TGMessagesManager.getInstance().setResources(TGResourceBundle.getBundle(context, LANGUAGE_RESOURCE, Locale.getDefault()))

        this.resultManager.initialize()
        this.permissionResultManager.initialize()
        this.navigationManager.initialize()
        this.drawerManager.initialize()

        if (savedInstanceState == null && TGDocumentManager.getInstance(findContext()).song == null) {
            this.loadDefaultSong()
        }
        this.loadDefaultFragment()
        
        // Kiểm tra hạn dùng thử và hiển thị thông báo nhắc nhở
        //TODO bỏ qua  login tạm thời
//        checkSubscriptionStatus()
    }
    override fun onResume() {
        super.onResume()
        // 1. Đảm bảo Activity này là instance đang hoạt động
        this.attachInstance()

        // 2. Ép cập nhật lại tên bài hát mỗi khi màn hình này hiện ra
        this.updateSongTitle()
    }

    private fun checkSubscriptionStatus() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val db = FirebaseFirestore.getInstance()
            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val isPremium = document.getBoolean("isPremium") ?: false
                        val startDate = document.getDate("startDate")
                        
                        if (!isPremium && startDate != null) {
                            val now = Date()
                            val calendar = Calendar.getInstance()
                            calendar.time = startDate
                            calendar.add(Calendar.DAY_OF_YEAR, 30)
                            val expiryDate = calendar.time
                            
                            val diffInMillies = expiryDate.time - now.time
                            val daysLeft = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS)
                            
                            if (daysLeft in 0..7) {
                                val message = if (daysLeft == 0L) {
                                    "Hôm nay là ngày cuối dùng thử! Liên hệ 0962.953.260 để nâng cấp ngay."
                                } else {
                                    "Tài khoản dùng thử của bạn còn $daysLeft ngày. Hãy nâng cấp để không bị gián đoạn!"
                                }
                                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        this.detachInstance()
        this.destroyModules()
        this.clearContext()
        this.destroyed = true
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        this.connectPlugins()
        this.drawerManager.syncState()
    }

    override fun onSaveInstanceState(savedInstanceState: Bundle) {
        super.onSaveInstanceState(savedInstanceState)
        savedInstanceState.putBoolean("TG_STATE_SAVED", true)
    }

    override fun onBackPressed() {
        this.callBackAction()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        this.setIntent(intent)
        this.callProcessIntent()
    }

    override fun onConfigurationChanged(configuration: Configuration) {
        super.onConfigurationChanged(configuration)
        this.drawerManager.onConfigurationChanged(configuration)
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        if (menu != null && menu.javaClass.simpleName == "MenuBuilder") {
            try {
                val m = menu.javaClass.getDeclaredMethod("setOptionalIconsVisible", Boolean::class.javaPrimitiveType)
                m.isAccessible = true
                m.invoke(menu, true)
            } catch (e: Exception) {
                // Ignore
            }
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        return super.onCreateOptionsMenu(menu)
    }

    override fun onCreateContextMenu(menu: ContextMenu, v: View, menuInfo: ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        TGMenuContextualInflater.getInstance(this.findContext()).inflate(menu, menuInflater)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        this.resultManager.onActivityResult(requestCode, resultCode, data)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        @Suppress("UNCHECKED_CAST")
        this.permissionResultManager.onRequestPermissionsResult(requestCode, permissions as Array<String>, grantResults)
    }

    fun attachInstance() {
        TGActivityController.getInstance(findContext()).activity = this
    }

    fun detachInstance() {
        TGActivityController.getInstance(findContext()).activity = null
    }

    fun createModules() {
        val context = this.findContext()
        
        // Khởi tạo các thành phần cốt lõi trước
        TGThreadManager.getInstance(context).threadHandler = TGMultiThreadHandler()
        TGSynchronizer.getInstance(context).setController(TGSynchronizerControllerImpl(context))
        TGErrorManager.getInstance(context).addErrorHandler(TGErrorHandlerImpl(this))
        TGResourceManager.getInstance(context).resourceLoader = TGResourceLoaderImpl(this)
        
        // Cài đặt EditorManager và Lock
        val editorManager = TGEditorManager.getInstance(context)
        editorManager.lockControl = TGLock(context)
        
        // Khởi tạo Adapter
        TGActionAdapterManager.getInstance(context).initialize(this)
        TGVarAdapter.initialize(context)
        TGPropertiesAdapter.initialize(context, this)
        TGTransportAdapter.getInstance(context).initialize()
    }

    fun destroyModules() {
        val context = this.findContext()
        TGThreadManager.getInstance(context).dispose()
    }

    fun connectPlugins() {
        TGPluginManager.getInstance(this.findContext()).connectEnabled()
    }

    fun findToolbarAndEnableMarquee() {
        // Tìm trực tiếp Toolbar bằng ID bạn đã đặt trong layout
        val toolbar: Toolbar? = findViewById(R.id.toolbar)
        toolbar?.let { tb ->
            for (i in 0 until tb.childCount) {
                val view = tb.getChildAt(i)
                // Tìm TextView (thường là Title của Toolbar)
                if (view is TextView) {
                    view.apply {
                        ellipsize = android.text.TextUtils.TruncateAt.MARQUEE
                        marqueeRepeatLimit = -1 // Chạy vô hạn
                        isSingleLine = true
                        isSelected = true // Quan trọng: Phải là true thì chữ mới chạy
                        isFocusable = true
                        isFocusableInTouchMode = true
                        setHorizontallyScrolling(true) // Đảm bảo hỗ trợ cuộn ngang
                    }
                }
            }
            tb.requestLayout() // Ép tính toán lại kích thước
            tb.invalidate()    // Ép vẽ lại màu sắc/chữ
        }
    }

    fun disconnectPlugins() {
        TGPluginManager.getInstance(this.findContext()).disconnectAll()
    }

    fun destroyEditor() {
        TGEditorManager.getInstance(this.findContext()).destroy(null)
    }

    fun updateCache(updateItems: Boolean) {
        this.updateCache(updateItems, null)
    }

    fun updateCache(updateItems: Boolean, sourceContext: TGAbstractContext?) {
        runOnUiThread {
            val context = this@TGActivity.findContext()
            val editorManager = TGEditorManager.getInstance(context)
            if (updateItems) {
                editorManager.updateSelection(sourceContext)
            }
            editorManager.redraw(sourceContext)
            this@TGActivity.updateSongTitle()
        }
    }

    fun getTuningManager(): TuningManager {
        return TuningManager.getInstance(findContext())
    }

    fun updateSongTitle() {
        val song = TGDocumentManager.getInstance(this.findContext()).song
        val songName = if (song != null && !song.name.isNullOrEmpty()) song.name else "Chưa có tên."
        Log.d("TGActivity", "Đang cập nhật tên bài hát thành: $songName")
        this.actionBarController.setTitle(songName)
        supportActionBar?.title = songName // Thêm dòng này: Gán thẳng vào SupportActionBar của Toolbar

        // Gọi hàm chạy chữ sau khi tiêu đề đã được gán
        val toolbar: Toolbar? = findViewById(R.id.toolbar)
        toolbar?.post {
            this.findToolbarAndEnableMarquee()
        }
    }

    fun findContext(): TGContext {
        if (this.context == null) {
            this.context = TGContext()
        }
        return context!!
    }

    fun clearContext() {
        this.findContext().clear()
    }

    fun loadDefaultFragment() {
        this.navigationManager.callOpenFragment(TGMainFragmentController.getInstance(findContext()))
    }

    fun loadDefaultSong() {
        val intent = this.intent
        if (intent != null && Intent.ACTION_VIEW == intent.action) {
            this.callProcessIntent()
        } else {
            val tgActionProcessor = TGActionProcessor(findContext(), TGLoadTemplateAction.NAME)
            tgActionProcessor.process()
        }
    }

    fun callProcessIntent() {
        val tgActionProcessor = TGActionProcessor(findContext(), TGProcessIntentAction.NAME)
        tgActionProcessor.setAttribute(TGProcessIntentAction.ATTRIBUTE_ACTIVITY, this)
        tgActionProcessor.process()
    }

    fun callBackAction() {
        val tgActionProcessor = TGActionProcessor(findContext(), TGBackAction.NAME)
        tgActionProcessor.setAttribute(TGBackAction.ATTRIBUTE_ACTIVITY, this)
        tgActionProcessor.process()
    }

    fun callFinishAction() {
        val tgActionProcessor = TGActionProcessor(findContext(), TGFinishAction.NAME)
        tgActionProcessor.setAttribute(TGFinishAction.ATTRIBUTE_ACTIVITY, this)
        tgActionProcessor.process()
    }

    override fun isDestroyed(): Boolean {
        return this.destroyed || super.isDestroyed()
    }

    fun setDisplayOn(displayOn: Boolean) {
        if (this.maintainDisplayON != displayOn) {
            runOnUiThread {
                if (displayOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }
        this.maintainDisplayON = displayOn
    }
    //TODO
//    override fun onOptionsItemSelected(item: MenuItem): Boolean {
//        when (item.itemId) {
//            R.id.action_lyric -> {
//                showLyricsDialog()
//                return true
//            }
//            android.R.id.home -> {
//                callBackAction()
//                return true
//            }
//        }
//        return super.onOptionsItemSelected(item)
//    }
//
//    private fun showLyricsDialog() {
//        requirePremiumFeature("Lyrics") {
//            this.openDialog(TGLyricsDialogController())
//        }
//    }
    //TODO
    private fun requirePremiumFeature(featureName: String, onPremium: () -> Unit) {
        lateinit var billingManager: BillingManager
        val callback = object : BillingManager.BillingCallback {
            override fun onPurchaseSuccess(productId: String) {
                Toast.makeText(this@TGActivity, "Premium unlocked!", Toast.LENGTH_SHORT).show()
            }

            override fun onPurchaseError(error: String) {
                Toast.makeText(this@TGActivity, "Purchase failed: $error", Toast.LENGTH_SHORT).show()
            }

            override fun onBillingSetupFinished() {
                billingManager.checkPremiumStatus { isPremium ->
                    runOnUiThread {
                        if (isPremium) {
                            onPremium()
                        } else {
                            showPremiumPromptDialog(featureName)
                        }
                    }
                }
            }
        }
        billingManager = BillingManager(this, callback)
        billingManager.initialize()
    }

    private fun showPremiumPromptDialog(featureName: String) {
        // Show dialog with ad and upgrade option
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Premium Feature")
            .setMessage("$featureName is a premium feature.\n\nUpgrade to premium to unlock this and other advanced features.")
            .setPositiveButton("Upgrade") { _, _ ->
                lateinit var billingManager: BillingManager
                val callback = object : BillingManager.BillingCallback {
                    override fun onPurchaseSuccess(productId: String) {
                        Toast.makeText(this@TGActivity, "Welcome to Premium!", Toast.LENGTH_SHORT).show()
                    }

                    override fun onPurchaseError(error: String) {
                        Toast.makeText(this@TGActivity, "Purchase failed: $error", Toast.LENGTH_SHORT).show()
                    }

                    override fun onBillingSetupFinished() {
                        billingManager.launchBillingFlow(this@TGActivity, "premium_monthly")
                    }
                }
                billingManager = BillingManager(this, callback)
                billingManager.initialize()
            }
            .setNegativeButton("Later", null)
            .create()
        dialog.show()
    }

    companion object {
        private const val LANGUAGE_RESOURCE = "lang/messages"
    }
}
