package app.chickenguitar.android.activity

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.view.ContextMenu
import android.view.ContextMenu.ContextMenuInfo
import android.view.KeyEvent
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import app.chickenguitar.graphics.control.TGLayout
import androidx.activity.enableEdgeToEdge
import app.chickenguitar.action.TGActionManager
import app.chickenguitar.android.R
import app.chickenguitar.android.util.addClickEffect
import app.chickenguitar.android.view.metronom.TGMetronomeManager
import app.chickenguitar.android.action.TGActionAdapterManager
import app.chickenguitar.android.action.impl.dialog.TGOpenSongInfoDialogAction
import app.chickenguitar.android.action.impl.gui.TGBackAction
import app.chickenguitar.android.action.impl.gui.TGFinishAction
import app.chickenguitar.android.action.impl.gui.TGOpenDialogAction
import app.chickenguitar.android.action.impl.gui.TGOpenMenuAction
import app.chickenguitar.android.action.impl.intent.TGProcessIntentAction
import app.chickenguitar.android.action.impl.storage.TGSaveDocumentAction
import app.chickenguitar.android.action.impl.track.TGOpenLyricsDialogAction
import app.chickenguitar.android.drawer.TGDrawerManager
import app.chickenguitar.android.error.TGErrorHandlerImpl
import app.chickenguitar.android.fragment.impl.TGMainFragmentController
import app.chickenguitar.android.manager.layout.TGLayoutManager
import app.chickenguitar.android.mode.TGModeManager
import app.chickenguitar.android.manager.premium.PremiumFeatureManager
import app.chickenguitar.android.manager.recovery.TGSessionRecoveryManager
import app.chickenguitar.android.manager.result.TGActivityResultManager
import app.chickenguitar.android.manager.shortcut.TGShortcutManager
import app.chickenguitar.android.menu.controller.TGMenuContextualInflater
import app.chickenguitar.android.menu.controller.TGMenuController
import app.chickenguitar.android.navigation.TGNavigationManager
import app.chickenguitar.android.properties.TGPropertiesAdapter
import app.chickenguitar.android.resource.TGResourceLoaderImpl
import app.chickenguitar.android.synchronizer.TGSynchronizerControllerImpl
import app.chickenguitar.android.transport.TGTransportAdapter
import app.chickenguitar.android.variables.TGVarAdapter
import app.chickenguitar.android.view.dialog.TGDialogController
import app.chickenguitar.android.view.dialog.info.TGAboutDialogController
import app.chickenguitar.android.view.dialog.info.TGShortcutsHelpDialogController
import app.chickenguitar.android.view.dialog.measure.TGMeasureCopyDialogController
import app.chickenguitar.android.view.dialog.measure.TGMeasurePasteDialogController
import app.chickenguitar.android.view.dialog.metronome.TGMetronomeDialogController
import app.chickenguitar.android.view.dialog.text.TGTextDialogController
import app.chickenguitar.android.view.dialog.track.TGTrackManagerDialogController
import app.chickenguitar.android.view.dialog.transport.TGTransportOptionsDialogController
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsDialogController
import app.chickenguitar.android.view.dialog.chord.TGChordDialogController
import app.chickenguitar.android.view.tablature.TGSongViewController
import app.chickenguitar.document.TGDocumentManager
import app.chickenguitar.editor.TGEditorManager
import app.chickenguitar.editor.action.TGActionProcessor
import app.chickenguitar.editor.action.file.TGLoadTemplateAction
import app.chickenguitar.editor.action.note.TGDeleteNoteOrRestAction
import app.chickenguitar.editor.action.transport.TGTransportMetronomeAction
import app.chickenguitar.android.manager.ads.AdManager
import app.chickenguitar.android.manager.ads.PremiumStatusRepository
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
import java.util.Locale
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class TGActivity : AppCompatActivity(), ActivityCompat.OnRequestPermissionsResultCallback {
    private lateinit var premiumManager: PremiumFeatureManager
    private lateinit var shortcutManager: TGShortcutManager
    private lateinit var layoutManager: TGLayoutManager
    private lateinit var metronomeManager: TGMetronomeManager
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
    /**
     * Che do sang/toi lan truoc (T45a). Configuration doi vi nhieu ly do khac
     * nhau (xoay, ban phim, font) nen phai so lai chinh bit uiMode, dung lam
     * to nhac ve lai moi lan co bat ky cau hinh nao doi.
     */
    private var nightModeFlags = Configuration.UI_MODE_NIGHT_UNDEFINED
    private var isDialogShowing = false
    private lateinit var adManager: AdManager
    private var chordOverlayPanel: app.chickenguitar.android.view.overlay.TGChordPlaybackOverlayPanel? = null
    private var modeChromeListener: app.chickenguitar.android.mode.TGModeListener? = null

    /**
     * T54: bo luu/khoi phuc bai dang soan. Tao trong `createModules`, nghe moi
     * lenh sua ban nhac, va la thu duy nhat dung giua "app bi giet" va "mat bai".
     */
    private var recoveryManager: TGSessionRecoveryManager? = null

    fun openPremiumDialog(controller: TGDialogController, featureName: String) {
        premiumManager.requirePremiumFeature(featureName) {
            openDialog(controller)
        }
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
        resultManager = TGActivityResultManager()
        permissionResultManager = TGActivityPermissionResultManager()
        navigationManager = TGNavigationManager(this)
        drawerManager = TGDrawerManager(this)
        actionBarController = TGActivityActionBarController(this)
    }

    /**
     * Cu cham vao icon goc tren trai di duong nay. Truoc T24b KHONG AI goi
     * `drawerManager.onOptionsItemSelected` - no la ham chet - nen cu cham icon
     * roi vao xu ly mac dinh cua AppCompat ("len mot cap") chu khong mo ngan keo.
     * Gio ngan keo chi con mo duoc bang icon nen duong nay bat buoc phai song.
     */
    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        if (drawerManager.onOptionsItemSelected(item)) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (shortcutManager.handleKeyDown(keyCode, event)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    fun openDialog(controller: TGDialogController) {
        isDialogShowing = true
        setAppBarInteraction(false)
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

        // 1. Thêm dòng này để kích hoạt tràn viền trước khi vẽ giao diện
//        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        destroyed = false
        attachInstance()
        createModules()
        setContentView(R.layout.activity_tg)
        val appBarLayout = findViewById<View>(R.id.toolbar).parent as? View  // AppBarLayout
        val contentFrame = findViewById<View>(R.id.content_frame)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root_layout)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Chỉ apply top padding cho AppBarLayout (tránh status bar che toolbar)
            appBarLayout?.setPadding(0, systemBars.top, 0, 0)

            // Chỉ apply bottom padding cho content (tránh navigation bar che nội dung)
            contentFrame?.setPadding(
                systemBars.left,
                0,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // T24: app LUON mo o che do Xem, khong nho lai che do cu. Co y: nho lai
        // che do Soan thi hom sau nguoi dung cam dan len tap, ban nhac dang sua
        // duoc ngay duoi long ban tay - dung rui ro ma che do sinh ra de dap bo.
        TGModeManager.getInstance(findContext()).reset()
        setupModeChrome()

        layoutManager = TGLayoutManager(this).apply { initialize() }
        premiumManager = PremiumFeatureManager(this)
        shortcutManager = TGShortcutManager(this)

        metronomeManager = TGMetronomeManager(this, findContext())
        metronomeManager.setup()
        setupToolbar()
        setupButtons()
        // T59: cung mot duong voi onConfigurationChanged. Chay o day de neu ham
        // do lech khoi XML thi lech hien ra ngay lan mo app dau tien, khong phai
        // doi tai mot lan doi che do moi lo.
        nightModeFlags = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        applyThemeColors()
        setupManagers(savedInstanceState)

        premiumManager.checkAndNotifySubscriptionStatus()
        syncSignedInUserSession()

        //TODO Ads
        adManager = AdManager.getInstance(this)
////        val adContainer = findViewById<ViewGroup>(R.id.adContainer)
////         Chỉ load nếu chắc chắn không phải Premium
//        if (!PremiumStatusRepository.getInstance(this).isPremium.value) {
////            adManager.loadBanner(adContainer)
//            // Gọi hiển thị quảng cáo Interstitial
//            adManager.showInterstitialIfAvailable(this)
////        } else {
////            adContainer.visibility = View.GONE
//        }

    }

    /**
     * T30: viec khoi dong phu thuoc tai khoan, truoc day nam trong `SplashActivity`.
     *
     * Chuyen ve day vi hai ly do. Mot: Splash gio chi con la logo, no `finish()`
     * ngay nen coroutine gan vao vong doi cua no bi huy giua chung. Hai: day la
     * cho duy nhat biet "da co nguoi dung that" hay "dang la khach".
     *
     * Khach thi khong dang ky thiet bi, khong co trial, va phai bi don sach cache
     * premium cua tai khoan truoc do tren may nay.
     */
    private fun syncSignedInUserSession() {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (user == null) {
            PremiumStatusRepository.getInstance(this).clearForSignedOutUser()
            return
        }

        val deviceId = android.provider.Settings.Secure.getString(
            contentResolver, android.provider.Settings.Secure.ANDROID_ID
        )
        val deviceName = android.os.Build.MODEL ?: "Unknown Device"

        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val result = app.chickenguitar.android.manager.device.DeviceManager
                .registerDeviceForUser(applicationContext, user.uid, deviceId, deviceName)

            // Chi dang xuat khi co bang chung RO RANG la thiet bi nay khong duoc
            // phep: vuot han muc, hoac chinh chu tai khoan da go no ra. Loi mo ho
            // (mat mang, Firestore tu choi) thi GIU nguyen phien - dang xuat o do
            // la cuop goi da mua cua nguoi dung vi mot su co mang.
            val signOutReason = when (result) {
                is app.chickenguitar.android.manager.device.RegistrationResult.DEVICE_LIMIT_REACHED ->
                    R.string.device_limit_signed_out
                is app.chickenguitar.android.manager.device.RegistrationResult.DEVICE_DISABLED ->
                    R.string.device_disabled_signed_out
                else -> null
            }
            if (signOutReason == null) {
                return@launch
            }

            app.chickenguitar.android.repository.AuthRepository(application).signOut()
            PremiumStatusRepository.getInstance(applicationContext).clearForSignedOutUser()
            runOnUiThread {
                // App VAN dung duoc voi tu cach khach: khong day ve man dang nhap
                // nua, chi noi cho ho biet chuyen gi vua xay ra.
                Toast.makeText(this@TGActivity, signOutReason, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupToolbar() {
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        
        actionBarController.apply {
            setDisplayHomeAsUpEnabled(true)
            setHomeButtonEnabled(true)
            setDisplayUseLogoEnabled(true)
        }
    }

    private fun setupButtons() {
        // 1. Áp dụng hiệu ứng Scale UI cho tất cả các nút (Không ảnh hưởng logic)
        val buttonIds = listOf(
            R.id.action_track_lyrics, R.id.action_change_text, R.id.action_song_info,
            R.id.action_delete_note_or_rest, R.id.btn_quick_save, R.id.action_copy,
            R.id.action_paste, R.id.action_menu_view, R.id.action_transport_player,
            R.id.action_track_list, R.id.add_chord,
            R.id.action_transport_metronome, R.id.action_toggle_layout
        )

        buttonIds.forEach { id ->
            findViewById<ImageButton>(id)?.addClickEffect()
        }
        findViewById<ImageButton>(R.id.action_track_lyrics).setOnClickListener {
            adManager.showInterstitialIfAvailable(this){TGActionManager.getInstance(findContext()).execute(TGOpenLyricsDialogAction.NAME)}/// Mở Dialog ACTION
        }
        findViewById<ImageButton>(R.id.action_change_text).setOnClickListener {
            openDialog(TGTextDialogController())
//            adManager.showInterstitialIfAvailable(this){openDialog(TGTextDialogController())} /// mở Dialog CONTROLLER
        }
        findViewById<ImageButton>(R.id.action_song_info).setOnClickListener {
//            TGActionManager.getInstance(findContext()).execute(TGOpenSongInfoDialogAction.NAME)
            adManager.showInterstitialIfAvailable(this){TGActionManager.getInstance(findContext()).execute(
                TGOpenSongInfoDialogAction.NAME)}
        }
        findViewById<ImageButton>(R.id.action_delete_note_or_rest).setOnClickListener {
            TGActionManager.getInstance(findContext()).execute(TGDeleteNoteOrRestAction.NAME)
        }
        findViewById<ImageButton>(R.id.btn_quick_save).setOnClickListener {
            TGActionManager.getInstance(findContext()).execute(TGSaveDocumentAction.NAME)
        }
        findViewById<ImageButton>(R.id.action_copy).setOnClickListener {
            openDialog(TGMeasureCopyDialogController())
        }
        findViewById<ImageButton>(R.id.action_paste).setOnClickListener {
            openDialog(TGMeasurePasteDialogController())
        }
        findViewById<ImageButton>(R.id.action_menu_view).setOnClickListener {
//            TGViewOptionsDialogController().showDialog(this, null)
            adManager.showInterstitialIfAvailable(this){TGViewOptionsDialogController().showDialog(this, null)}
        }
        findViewById<ImageButton>(R.id.action_transport_player).setOnClickListener {
//            TGTransportOptionsDialogController().showDialog(this, null)
            adManager.showInterstitialIfAvailable(this){TGTransportOptionsDialogController().showDialog(this, null)}
        }
        findViewById<ImageButton>(R.id.action_track_list).setOnClickListener {
//            openDialog(TGTrackManagerDialogController())
            adManager.showInterstitialIfAvailable(this){openDialog(TGTrackManagerDialogController())}
        }
        findViewById<ImageButton>(R.id.add_chord).setOnClickListener {
            adManager.showInterstitialIfAvailable(this) {
                openAddChordDialog()
            }
        }
        // T57: "Phim tat" va "Gioi thieu" khong con la nut tren thanh. Chung
        // khong lien quan gi toi viec sua nhac ma lai chiem cho ngang hang voi
        // cac nut sua, va o Xem/Phat (thanh phu an di) thi mat han duong vao.
        // Nay chung nam trong trinh don tran (ba cham) cua thanh chinh - luon
        // voi toi duoc o ca ba che do. Xem TGMainMenu.
    }
    private fun setupManagers(savedInstanceState: Bundle?) {
        registerForContextMenu(findViewById(R.id.root_layout))

        val bundle = TGResourceBundle.getBundle(context, LANGUAGE_RESOURCE, Locale.getDefault())
        TGMessagesManager.getInstance().setResources(bundle)

        resultManager.initialize()
        permissionResultManager.initialize()
        navigationManager.initialize()
        drawerManager.initialize()

        // Initialize chord playback overlay panel
        try {
            val rootViewGroup = findViewById<ViewGroup>(R.id.root_layout)
            val panel = app.chickenguitar.android.view.overlay.TGChordPlaybackOverlayPanel(this)
            panel.visibility = View.GONE
            chordOverlayPanel = panel
            // root_layout la mot DrawerLayout. Panel tu dat FrameLayout.LayoutParams cho
            // chinh no trong constructor; neu them thang vao day thi DrawerLayout.onMeasure
            // ep kieu that bai va app crash NGAY KHI panel chuyen sang VISIBLE.
            // DrawerLayout bo qua con dang GONE nen loi nay an minh cho toi khi bat hop am.
            val src = panel.layoutParams
            val lp = androidx.drawerlayout.widget.DrawerLayout.LayoutParams(
                src?.width ?: ViewGroup.LayoutParams.WRAP_CONTENT,
                src?.height ?: ViewGroup.LayoutParams.WRAP_CONTENT
            )
            rootViewGroup?.addView(panel, lp)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // T54. Khoi phuc bai dang soan do cua lan truoc, NEU lan truoc bi dung giua
        // duong ma chua luu. Dat truoc ca hai nhanh duoi vi no phai thang bai mau
        // (khong ai muon mat viec dang do de nhan lai bai gioi thieu).
        //
        // Khong khoi phuc khi mo app bang Intent VIEW: luc do nguoi dung dang doi
        // hoi mot file cu the, dua bai khac len la sai y ho.
        val restoredPendingSession = (savedInstanceState == null
                && Intent.ACTION_VIEW != intent?.action
                && restorePendingSession())

        if (savedInstanceState == null && TGDocumentManager.getInstance(findContext()).song == null) {
            loadDefaultSong()
        } else if (!restoredPendingSession && savedInstanceState == null && Intent.ACTION_VIEW != intent?.action && consumeFirstRunFlag()) {
            // T30 buoc 2. Luu y cho nguoi doc sau: nhanh tren KHONG BAO GIO chay.
            // `TGDocumentManager` tao san mot ban nhac trong ngay trong ham dung,
            // nen `song` khong bao gio null, nen `loadDefaultSong()` la code chet
            // tren duong khoi dong. Chinh ban nhac trong do la "trang trang" ma
            // nguoi moi nhin thay. Khong sua dieu kien cu o day de khoi dao lai
            // duong mo file bang Intent; chi them mot nhanh rieng cho lan dau.
            loadWelcomeSong()
        }
        loadDefaultFragment()
    }

    override fun onResume() {
        super.onResume()
        attachInstance()
        updateSongTitle()
    }

    /**
     * Vo giao dien doi theo che do (T24b, mo rong o T57).
     *
     * Thanh cong cu SUA NHAC (`toolbar_edit_actions`) chi hien o che do SOAN.
     * Khong phai de cho dep - moi nut con lai trong hang do deu di toi mot lenh
     * bi `TGModeEditGateInterceptor` tu choi khi ra ngoai Soan, nen de no lai la
     * bay: nguoi dung bam vao mot nut khong bao gio an. An di thi o Xem va Phat
     * ban nhac cao them 48dp THAT - dung muc tieu "mo rong man hinh" cua chu du
     * an. Nhung nut KHONG sua nhac (bo cuc ngang/doc, tuy chon hien thi, be,
     * lap A-B, nhip, luu) da duoc chuyen len hang nut chung cua thanh chinh,
     * nen chung van con o ca ba che do ma khong ton them mot pixel nao.
     *
     * Ba muc trinh don cua thanh chinh (Hoan tac - Lam lai - Ban phim so) cung
     * la lenh sua nhac, nen cung an theo che do. Chung la MenuItem chu khong
     * phai View nen phai di qua `invalidateOptionsMenu()`; cho dat lai o
     * `TGMainMenu.applyMode`.
     */
    private fun setupModeChrome() {
        val manager = TGModeManager.getInstance(findContext())
        val listener = object : app.chickenguitar.android.mode.TGModeListener {
            override fun onModeChanged(mode: app.chickenguitar.android.mode.TGAppMode) {
                applyModeChrome(mode)
            }

            override fun onEditBlocked(mode: app.chickenguitar.android.mode.TGAppMode) {
                // Chip che do tu lo viec giai thich.
            }
        }
        modeChromeListener = listener
        manager.addListener(listener)
        applyModeChrome(manager.mode)
    }

    private fun applyModeChrome(mode: app.chickenguitar.android.mode.TGAppMode) {
        // Muc trinh don cua thanh chinh: goi lai moi lan doi che do. Re - chi
        // la mot lan thoi lai 4 muc - va la duong duy nhat de MenuItem doi
        // trang thai (chung khong phai View nen khong tu dat lai duoc).
        invalidateOptionsMenu()

        applyModeOrientation(mode)

        val bar: View = findViewById(R.id.toolbar_edit_actions) ?: return
        // Hoi chinh che do, dung so sanh ten: `isEditable()` la cho duy nhat
        // tra loi "che do nay co sua duoc khong" trong ca app.
        val wanted = mode.isEditable
        if (wanted == (bar.visibility == View.VISIBLE)) {
            return
        }
        bar.animate().cancel()
        if (wanted) {
            bar.visibility = View.VISIBLE
            bar.alpha = 0f
            bar.animate().alpha(1f).setDuration(220).start()
        } else {
            bar.animate().alpha(0f).setDuration(220).withEndAction {
                bar.visibility = View.GONE
            }.start()
        }
    }

    /**
     * T77 - che do SOAN ep man hinh NGANG; Xem va Phat de tu do.
     *
     * Vi sao chi Soan: khuong nhac chay theo chieu ngang, man hinh doc thi mot
     * dong chi chua hai ba o nhip, lai con mat them cho cho cua so cong cu. Con
     * o Xem va Phat thi dat may dung len ma tap dan la tu the tu nhien, va may
     * dang KHOA XOAY ma app tu lat ngang thi nguoi dung tuong app loi - nen hai
     * che do kia khong ep.
     *
     * **BAY - doc truoc khi sua:** viec nay chi chay duoc vi manifest da khai
     * `configChanges="orientation|screenSize"`. Khong khai thi xoay may lam
     * Android DUNG LAI Activity, `onCreate` goi `TGModeManager.reset()` dua che
     * do ve Xem, roi ham nay tra lai tu do va may xoay nguoc - app lat qua lat
     * lai va nguoi dung bi day ra khoi che do Soan. Bo `orientation|screenSize`
     * khoi manifest la mo lai dung cai bay do.
     */
    private fun applyModeOrientation(mode: app.chickenguitar.android.mode.TGAppMode) {
        if (mode.isEditable) {
            if (requestedOrientation != ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                showLandscapeHintOnce()
            }
        } else if (requestedOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    /**
     * Lan dau vao Soan thi noi mot cau vi sao man hinh tu xoay, roi thoi. Mot
     * dong nhac mot lan - khong phai mot hop thoai phai bam OK, va khong lap
     * lai moi lan vao Soan.
     */
    private fun showLandscapeHintOnce() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        if (prefs.getBoolean(PREF_LANDSCAPE_HINT_SHOWN, false)) {
            return
        }
        prefs.edit().putBoolean(PREF_LANDSCAPE_HINT_SHOWN, true).apply()
        Toast.makeText(this, R.string.compose_landscape_hint, Toast.LENGTH_LONG).show()
    }

    /**
     * T54. `onPause` la moc cuoi cung Android CHAC CHAN cho chay truoc khi tien
     * trinh co the bi giet (vuot tat app, chuyen app khac roi bi thu hoi bo nho,
     * Play cap nhat app). Ghi dong bo ngay o day, khong hen gio.
     *
     * Ghi dinh ky o `TGSessionRecoveryManager` van can thiet: `install -r` va cu
     * giet tien trinh lanh KHONG goi `onPause`.
     */
    override fun onPause() {
        super.onPause()
        recoveryManager?.flushNow()
    }

    override fun onDestroy() {
        super.onDestroy()
        recoveryManager?.let {
            TGActionManager.getInstance(findContext()).removePostExecutionListener(it)
            it.flushNow()
            it.dispose()
            recoveryManager = null
        }
        modeChromeListener?.let {
            TGModeManager.getInstance(findContext()).removeListener(it)
            modeChromeListener = null
        }
        detachInstance()
        destroyModules()
        clearContext()
        // GIẢI PHÁP: Gọi onDestroy của adManager để hủy bannerAdView
        if (::adManager.isInitialized) {
            adManager.onDestroy()
        }
        destroyed = true
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        connectPlugins()
        drawerManager.syncState()
    }

    override fun onSaveInstanceState(savedInstanceState: Bundle) {
        super.onSaveInstanceState(savedInstanceState)
        savedInstanceState.putBoolean("TG_STATE_SAVED", true)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        callBackAction()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        callProcessIntent()
    }


    override fun onConfigurationChanged(configuration: Configuration) {
        super.onConfigurationChanged(configuration)
        drawerManager.onConfigurationChanged(configuration)
        // T45a: manifest khai configChanges="...|uiMode" nen doi che do sang/toi
        // KHONG dung lai Activity. Khong dung lai Activity thi KHONG AI nap lai
        // layout, nen ca hai nua deu phai goi tay:
        //  - to nhac   -> reloadColors()     (mau nam trong mot singleton)
        //  - khung XML -> applyThemeColors()  (mau trong XML chi duoc tra MOT lan
        //    luc thoi layout; T59)
        // Truoc T59 chi co nua dau, nen doi che do giua luc chay ra giao dien
        // nua sang nua toi (BAY 41).
        if (nightModeFlags != (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK)) {
            nightModeFlags = configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            TGSongViewController.getInstance(findContext()).reloadColors()
            applyThemeColors()
            drawerManager.reloadThemeColors()
            // Ban phim so va ngan keo khong dat lai tung mau duoc: mau cua chung
            // nam trong `?attr/...` cua hang chuc view con. Thoi lai ca cum -
            // ca hai deu la View tu dung lai noi dung cua minh, va deu da co san
            // duong thoi lai duoc chay thu (doi kieu ban phim / doi trang).
            findViewById<app.chickenguitar.android.view.compose.TGComposeWindowView>(
                R.id.tgComposeWindow
            )?.reloadThemeColors()
        }

        // T77: manifest nay khai `orientation|screenSize`, nen xoay may KHONG
        // dung lai Activity nua (phai vay, neu khong `onCreate` se day nguoi
        // dung ra khoi che do Soan - xem `applyModeOrientation`). Doi lai thi
        // khong ai ve lai to nhac theo be ngang moi, phai goi tay.
        TGSongViewController.getInstance(findContext()).redraw()
    }

    /**
     * T59 - dat lai moi mau LAY TU `colors.xml` cho phan khung cua `activity_tg.xml`.
     *
     * Vi sao can: `configChanges` co `uiMode` nen Activity khong bi dung lai khi
     * nguoi dung doi che do sang/toi. `getResources()` thi DA cap nhat ngay (tra
     * ve gia tri cua `values-night/` sau khi doi), nhung mau trong XML da duoc
     * tra xong luc thoi layout va khong ai tra lai lan hai. Day la nguoi tra lai.
     *
     * **Ham nay duoc goi tu CA `onCreate` VA `onConfigurationChanged`** - co y.
     * Neu chi goi luc doi che do thi no la mot "danh sach thu hai" am tham lech
     * khoi XML sau vai lan sua layout (xem CLAUDE.md). Goi tu ca hai cho thi no
     * la duong duy nhat luc chay: lech la thay ngay o lan mo app dau tien.
     *
     * Khong dat lai: thanh chinh (`@color/wood`) va ten bai
     * (`@color/amber_on_dark`) - hai mau tuyet doi, giong nhau o ca hai che do -
     * va moi thu ve bang Canvas (`TGModeSwitchView`, `TGSongView`,
     * `TGComposeWindowView`, `TGPlayDeckView`) vi chung doc mau LUC VE.
     *
     * Hang nut cua thanh phu khong duoc liet ke theo id: duyet thang con cua
     * hang. `ImageButton` -> o bam + mau hinh ve; con lai (`View` 1dp) -> vach
     * phan cach. Them/bo mot nut trong XML khong phai sua ham nay.
     */
    private fun applyThemeColors() {
        // Nen cua so: `root_layout` to bang mot tam kinh TRONG SUOT 10%, nen nen
        // cua so an ra toi ca dai duoi thanh dieu huong. Nen do duoc theme gan
        // luc dung cua so -> cung dung yen khi doi che do.
        window.setBackgroundDrawable(
            android.graphics.drawable.ColorDrawable(resolveThemeColor(android.R.attr.colorBackground))
        )

        val toolbar: Toolbar? = findViewById(R.id.toolbar)
        // AppBarLayout khong co id: no la cha cua thanh chinh. Phan nhin thay la
        // dai dem cao bang thanh trang thai (xem listener insets o onCreate).
        (toolbar?.parent as? View)?.setBackgroundColor(
            resolveThemeColor(com.google.android.material.R.attr.colorSurface)
        )

        val editBar: ViewGroup? = findViewById(R.id.toolbar_edit_actions)
        if (editBar != null) {
            editBar.setBackgroundColor(themeColor(R.color.toolbar_edit_bg))
            val row = editBar.getChildAt(0) as? ViewGroup
            if (row != null) {
                val iconTint = android.content.res.ColorStateList
                    .valueOf(themeColor(R.color.toolbar_edit_icon))
                val dividerColor = themeColor(R.color.toolbar_divider)
                for (i in 0 until row.childCount) {
                    val child = row.getChildAt(i)
                    if (child is ImageButton) {
                        child.imageTintList = iconTint
                        child.setBackgroundResource(R.drawable.toolbar_icon_chip)
                    } else {
                        child.setBackgroundColor(dividerColor)
                    }
                }
            }
        }
    }

    private fun themeColor(id: Int): Int = resources.getColor(id, null)

    /**
     * Lay mau cua mot vai tro theme (`?attr/...`).
     *
     * Co y di qua `resourceId` roi doc lai bang `resources` chu khong dung thang
     * `TypedValue.data`: cai sau la gia tri da tra san trong `Theme`, ma `Theme`
     * co the con giu ban cu sau khi doi che do. TEN tai nguyen (`@color/surface`)
     * thi khong doi theo che do, chi GIA TRI cua no doi - nen doc lai qua
     * `resources` la chac dung.
     */
    private fun resolveThemeColor(attr: Int): Int {
        val value = android.util.TypedValue()
        if (!theme.resolveAttribute(attr, value, true)) {
            return 0
        }
        return if (value.resourceId != 0) themeColor(value.resourceId) else value.data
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
        TGMenuContextualInflater.getInstance(findContext()).inflate(menu, menuInflater)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        resultManager.onActivityResult(requestCode, resultCode, data)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        @Suppress("UNCHECKED_CAST")
        permissionResultManager.onRequestPermissionsResult(requestCode, permissions as Array<String>, grantResults)
    }

    fun attachInstance() {
        TGActivityController.getInstance(findContext()).activity = this
    }

    fun detachInstance() {
        TGActivityController.getInstance(findContext()).activity = null
    }

    fun createModules() {
        val context = findContext()
        
        TGThreadManager.getInstance(context).threadHandler = TGMultiThreadHandler()
        TGSynchronizer.getInstance(context).setController(TGSynchronizerControllerImpl(context))
        TGErrorManager.getInstance(context).addErrorHandler(TGErrorHandlerImpl(this))
        TGResourceManager.getInstance(context).resourceLoader = TGResourceLoaderImpl(this)
        
        val editorManager = TGEditorManager.getInstance(context)
        editorManager.lockControl = TGLock(context)
        
        TGActionAdapterManager.getInstance(context).initialize(this)

        // T54. Phai dat SAU `TGActionAdapterManager.initialize`: bo khoi phuc hoi
        // chinh interceptor cua che do de biet lenh nao sua ban nhac, va danh sach
        // do chi day du khi moi lenh da duoc cai dat.
        val recovery = TGSessionRecoveryManager(context, applicationContext)
        recoveryManager = recovery
        TGActionManager.getInstance(context).addPostExecutionListener(recovery)

        TGVarAdapter.initialize(context)
        TGPropertiesAdapter.initialize(context, this)
        TGTransportAdapter.getInstance(context).initialize()
    }

    fun destroyModules() {
        val context = findContext()
        TGThreadManager.getInstance(context).dispose()
    }

    fun connectPlugins() {
        TGPluginManager.getInstance(findContext()).connectEnabled()
    }

    fun findToolbarAndEnableMarquee() {
        val toolbar: Toolbar? = findViewById(R.id.toolbar)
        toolbar?.let { tb ->
            for (i in 0 until tb.childCount) {
                val view = tb.getChildAt(i)
                if (view is TextView) {
                    view.apply {
                        ellipsize = android.text.TextUtils.TruncateAt.MARQUEE
                        marqueeRepeatLimit = -1
                        isSingleLine = true
                        isSelected = true
                        isFocusable = true
                        isFocusableInTouchMode = true
                        setHorizontallyScrolling(true)
                    }
                }
            }
            tb.requestLayout()
            tb.invalidate()

        }
    }

    fun disconnectPlugins() {
        TGPluginManager.getInstance(findContext()).disconnectAll()
    }

    fun destroyEditor() {
        TGEditorManager.getInstance(findContext()).destroy(null)
    }

    fun updateCache(updateItems: Boolean) {
        updateCache(updateItems, null)
    }

    fun updateCache(updateItems: Boolean, sourceContext: TGAbstractContext?) {
        runOnUiThread {
            val context = findContext()
            val editorManager = TGEditorManager.getInstance(context)
            if (updateItems) {
                editorManager.updateSelection(sourceContext)
            }
            editorManager.redraw(sourceContext)
            updateSongTitle()
            updateChordOverlay()
        }
    }

    fun getTuningManager(): TuningManager {
        return TuningManager.getInstance(findContext())
    }

    fun updateSongTitle() {
        val song = TGDocumentManager.getInstance(findContext()).song
        val songName = if (song != null && !song.name.isNullOrEmpty()) song.name else "Chưa có tên."

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        supportActionBar?.title = songName
        toolbar.title = songName

        toolbar.post {
            findToolbarAndEnableMarquee()
        }
    }

    fun findContext(): TGContext {
        if (context == null) {
            context = TGContext()
            context?.setAttribute(TGActivity::class.java.name, this)
        }
        return context!!
    }

    fun clearContext() {
        findContext().clear()
    }

    fun loadDefaultFragment() {
        navigationManager.callOpenFragment(TGMainFragmentController.getInstance(findContext()))
    }

    fun loadDefaultSong() {
        val intent = intent
        if (intent != null && Intent.ACTION_VIEW == intent.action) {
            callProcessIntent()
        } else {
            val tgActionProcessor = TGActionProcessor(findContext(), TGLoadTemplateAction.NAME)
            tgActionProcessor.process()
        }
    }

    /**
     * T30 buoc 2: chi lan mo app DAU TIEN THAT SU moi nap bai mau.
     *
     * Co ghi co xuong ngay o lan dau, khong doi nap xong: nguoi dung co the thoat
     * app giua chung, va ep bai mau quay lai lan thu hai thi tu mon qua thanh
     * phien toai. Tu lan sau tro di app mo len nhu cu - ban nhac trong de soan.
     */
    private fun consumeFirstRunFlag(): Boolean {
        val prefs = getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        if (prefs.getBoolean(PREF_FIRST_RUN_DONE, false)) {
            return false
        }
        prefs.edit().putBoolean(PREF_FIRST_RUN_DONE, true).apply()
        return true
    }

    /**
     * Nap bai mau qua chinh he lenh (`action.song.load`), khong goi thang
     * `TGDocumentManager.setSong`: co the ho mo ban nhac theo dung duong ma moi
     * ban nhac khac di qua, nen bo cap nhat giao dien va lich su chay day du.
     *
     * `action.song.load` khong mang co "sua tai lieu" nen khong bi cong che do
     * (T24) chan o che do Xem - dung nhu mong muon, day la viec MO ban nhac chu
     * khong phai sua no.
     */
    private fun loadWelcomeSong() {
        try {
            val songManager = TGDocumentManager.getInstance(findContext()).songManager
            val song = app.chickenguitar.editor.welcome.TGWelcomeSong.create(songManager)
            val tgActionProcessor = TGActionProcessor(findContext(), app.chickenguitar.editor.action.file.TGLoadSongAction.NAME)
            tgActionProcessor.setAttribute(
                app.chickenguitar.document.TGDocumentContextAttributes.ATTRIBUTE_SONG, song
            )
            tgActionProcessor.process()
        } catch (e: Throwable) {
            // Bai mau hong thi van phai co ban nhac trong de dung, khong duoc de
            // man hinh trang.
            e.printStackTrace()
            TGActionProcessor(findContext(), TGLoadTemplateAction.NAME).process()
        }
    }

    /**
     * T54 buoc KHOI PHUC.
     *
     * Tra `true` nghia la "da nhan viec khoi phuc", de nguoi goi khong nap bai mau
     * de len. Doc file truoc khi dung den he lenh: file hong thi coi nhu khong co
     * va app mo len binh thuong.
     *
     * Nap qua chinh `action.song.load` nhu `loadWelcomeSong` - khong goi thang
     * `TGDocumentManager.setSong` - de bo cap nhat giao dien chay day du.
     */
    private fun restorePendingSession(): Boolean {
        val recovery = recoveryManager ?: return false
        if (!recovery.hasRecovery()) {
            return false
        }
        val song = recovery.readRecoveredSong() ?: return false
        val songName = recovery.readRecoveredSongName()

        // `action.song.load` chinh la tin hieu "bo file khoi phuc" (nguoi dung mo
        // bai khac). Lan nap NAY thi khong duoc bo: viec van chua luu.
        recovery.setRestoring(true)

        val processor = TGActionProcessor(
            findContext(), app.chickenguitar.editor.action.file.TGLoadSongAction.NAME
        )
        processor.setAttribute(
            app.chickenguitar.document.TGDocumentContextAttributes.ATTRIBUTE_SONG, song
        )
        processor.setOnFinish {
            recovery.setRestoring(false)
            // BAY: setOnFinish chay tren LUONG NEN. Moi thu cham vao giao dien
            // phai day qua luong chinh, neu khong Toast/Snackbar lam app chet that.
            runOnUiThread { showRecoveryNotice(songName) }
        }
        processor.process()
        return true
    }

    /**
     * Noi ro da khoi phuc cai gi.
     *
     * Vi sao thong bao chu khong hoi truoc: muc dich cua ca tinh nang la khong mat
     * viec. Hoi "co khoi phuc khong" moi lan mo app la dat mot cai bay - bam quen
     * mot nut la mat han ban nhac, khong lay lai duoc. Khoi phuc luon, roi noi ro
     * mot cau, la cach khong co duong nao dan ton mat du lieu.
     *
     * Mau: chu ho phach #FFB300 tren nen go toi (T45). Vi nen cua dai thong bao
     * duoc dat cung la mau go toi o CA HAI che do sang/toi, nen day luon la
     * "ho phach tren nen toi" - khong bao gio ra truong hop ho phach tren nen sang.
     */
    private fun showRecoveryNotice(songName: String) {
        try {
            val root: View = findViewById(R.id.root_layout) ?: return
            val text = if (songName.isNotBlank()) {
                getString(R.string.recovery_restored_named, songName)
            } else {
                getString(R.string.recovery_restored)
            }
            val bar = com.google.android.material.snackbar.Snackbar.make(
                root, text, com.google.android.material.snackbar.Snackbar.LENGTH_LONG
            )
            bar.setBackgroundTint(resources.getColor(R.color.wood_raised, null))
            bar.setTextColor(resources.getColor(R.color.ivory, null))
            bar.setActionTextColor(resources.getColor(R.color.amber_on_dark, null))
            bar.setAction(R.string.recovery_restored_save_now) {
                TGActionProcessor(findContext(), TGSaveDocumentAction.NAME).process()
            }
            bar.show()
        } catch (e: Throwable) {
            e.printStackTrace()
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
        return destroyed || super.isDestroyed()
    }

    fun setDisplayOn(displayOn: Boolean) {
        if (maintainDisplayON != displayOn) {
            runOnUiThread {
                if (displayOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }
        maintainDisplayON = displayOn
    }

    private fun openAddChordDialog() {
        try {
            openDialog(TGChordDialogController())
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi: không thể mở dialog hợp âm", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    fun updateChordOverlay() {
        runOnUiThread {
            try {
                val tgContext = findContext()
                val tgLayout = TGSongViewController.getInstance(tgContext).layout
                // TAM THOI: bang hop am chay theo nhip la tinh nang RIENG, khong nen
                // bat/tat theo co hien so do hop am tren ban nhac. Dang tach ra (T1).
                val shouldShow = false
//                val shouldShow = ((tgLayout.style and app.chickenguitar.graphics.control.TGLayout.DISPLAY_CHORD_NAME) != 0) ||
//                                ((tgLayout.style and app.chickenguitar.graphics.control.TGLayout.DISPLAY_CHORD_DIAGRAM) != 0)

                chordOverlayPanel?.visibility = if (shouldShow) View.VISIBLE else View.GONE

                if (shouldShow) {
                    val transport = app.chickenguitar.android.transport.TGTransport.getInstance(tgContext)
                    val cache = transport.cache
                    val playBeat = cache.playBeat

                    if (playBeat != null) {
                        val measure = cache.playMeasure
                        val beatIndex = if (measure != null) {
                            (0 until measure.countBeats()).indexOfFirst { i -> measure.getBeat(i) == playBeat }
                        } else -1

                        val nextBeat = if (measure != null && beatIndex >= 0 && beatIndex + 1 < measure.countBeats()) {
                            measure.getBeat(beatIndex + 1)
                        } else null

                        chordOverlayPanel?.updateChords(playBeat, nextBeat)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    companion object {
        private const val LANGUAGE_RESOURCE = "lang/messages"

        // T30: dau hieu "da tung mo app tren may nay". Nam chung kho "app_prefs"
        // voi TGLayoutManager / TGViewOptionsPrefs de khong sinh them mot kho nua.
        private const val PREF_FIRST_RUN_DONE = "t30_first_run_done"

        // T77: da noi cau "dang xoay ngang de soan cho rong" chua. Mot lan cho
        // ca doi app, khong lap lai moi lan vao Soan.
        private const val PREF_LANDSCAPE_HINT_SHOWN = "t77_landscape_hint_shown"
    }
}
