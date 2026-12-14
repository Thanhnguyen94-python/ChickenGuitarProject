package app.chickenguitar.android.activity

import android.content.Intent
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
import androidx.activity.OnBackPressedCallback
import app.chickenguitar.action.TGActionManager
import app.chickenguitar.android.view.tablature.TGLyricBarView
import app.chickenguitar.android.R
import app.chickenguitar.android.util.addClickEffect
import app.chickenguitar.android.view.metronom.TGMetronomeManager
import app.chickenguitar.android.action.TGActionAdapterManager
import app.chickenguitar.android.action.impl.gui.TGBackAction
import app.chickenguitar.android.action.impl.gui.TGFinishAction
import app.chickenguitar.android.action.impl.gui.TGOpenDialogAction
import app.chickenguitar.android.action.impl.gui.TGOpenMenuAction
import app.chickenguitar.android.action.impl.intent.TGProcessIntentAction
import app.chickenguitar.android.action.impl.storage.TGSaveDocumentAction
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
import app.chickenguitar.android.view.dialog.info.TGShortcutsHelpDialogController
import app.chickenguitar.android.view.dialog.metronome.TGMetronomeDialogController
import app.chickenguitar.android.view.dialog.track.TGTrackManagerDialogController
import app.chickenguitar.android.view.dialog.transport.TGTransportOptionsDialogController
import app.chickenguitar.android.view.dialog.viewoptions.TGViewOptionsDialogController
import app.chickenguitar.android.view.tablature.TGSongViewController
import app.chickenguitar.document.TGDocumentManager
import app.chickenguitar.editor.TGEditorManager
import app.chickenguitar.editor.action.TGActionProcessor
import app.chickenguitar.editor.action.file.TGLoadTemplateAction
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
    /**
     * Duong nhan nut Quay lai TREN MAY MOI (Android 16 tro len).
     *
     * App nham targetSdk 36. Tu Android 16, voi app nham API 36, he dieu hanh
     * KHONG GOI `onBackPressed()` nua va khong gui KEYCODE_BACK theo duong cu -
     * nut Quay lai di qua OnBackPressedDispatcher. Nen tren may moi, cai nay moi
     * la duong song; `onBackPressed()` ben duoi la ma chet.
     */
    private var backPressedCallback: OnBackPressedCallback? = null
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

    /**
     * T125b: ESC la duong thoat THU BA cua che do go loi (hai duong cu: nut
     * "Xong" tren thanh go, va nut Quay lai cua may). May bang cua chu du an co
     * ban phim cung gan lien nen tay luon o tren phim. Phai thoat bang MOT cai
     * bam, ke ca khi o nhap chu dang giu tieu diem.
     *
     * VI SAO o `dispatchKeyEvent` chu khong o `onKeyDown` (T125 dat nham cho,
     * da do tren may that): tren may chu du an (Android 16) co
     * `com.android.text.flags.escape_clears_focus` DANG BAT, nen
     * `TextView.doKeyDown` co nhanh `KEYCODE_ESCAPE` tu bo tieu diem + an ban
     * phim roi NUOT luon su kien. `Activity.onKeyDown` chi chay SAU khi cay view
     * tra `false`, nen cu ESC thu nhat khong bao gio toi noi - phai bam hai cai.
     * Do duoc: cai thu nhat chi lam gach chan doi tu CAM sang XAM (mat tieu
     * diem), thanh go van con; cai thu hai moi thoat.
     *
     * `Activity.dispatchKeyEvent` thi chay TRUOC ca cay view. Duong di that
     * trong ma nguon Android (android-36.1):
     * `ViewRootImpl.ViewPostImeInputStage.processKeyEvent` ->
     * `mView.dispatchKeyEvent` (= `DecorView.dispatchKeyEvent`) ->
     * `Window.Callback.dispatchKeyEvent` (= Activity nay) ->
     * `win.superDispatchKeyEvent` -> cay view -> o nhap chu. Nen chan o day la
     * chan truoc khi o chu kip nuot.
     *
     * Dat o DAY chu KHONG o [TGLyricBarView]: lop do co luat sat da "khong bat
     * phim tho" (xem javadoc cua no) vi bo go Telex phai giu duoc
     * `InputConnection` moi sua lai duoc chu vua go (mai + x -> mai nga).
     * `dispatchKeyEvent` cua Activity nam NGOAI cay view, khong dung gi toi
     * `InputConnection`.
     *
     * KHONG lam hong ban phim: dieu kien chi lot dung ESCAPE + `ACTION_DOWN`
     * khi DANG go loi; moi phim khac (chu, dau cach, Ctrl+S, Ctrl+Z...) roi
     * thang xuong `super.dispatchKeyEvent`, va day chuyen
     * `super.dispatchKeyEvent` -> `Activity.onKeyDown` -> [shortcutManager] van
     * nguyen. `ACTION_UP` cua ESC cung di tiep xuong `super` nhu thuong, va da
     * soat ca ba cho no co the roi vao: `TextView.onKeyUp` khong he co nhanh
     * `KEYCODE_ESCAPE`; `PhoneWindow.onKeyUp` chi lo phim am luong / phat nhac;
     * `Activity.onKeyUp` co nhanh ESCAPE nhung doi `event.isTracking()`, ma
     * tracking chi bat dau o `Activity.onKeyDown` - cho ma cu DOWN khong con toi
     * nua - nen no tra `false`. Khong ai nhan oan mot cu UP le.
     *
     * Khong o che do go loi thi [stopLyricBarIfActive] tra ve `false`, `&&`
     * chap mach, va ESC chay tiep xuong `shortcutManager` nhu cu
     * (`TGBackAction`) - khong nuot oan.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_ESCAPE
            && event.action == KeyEvent.ACTION_DOWN
            && stopLyricBarIfActive()
        ) {
            return true
        }
        return super.dispatchKeyEvent(event)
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

        // Dang ky TRUOC createModules(): createModules() -> setupManagers() ->
        // navigationManager.initialize(), ma ham do goi syncBackPressedCallback().
        registerBackPressedCallback()

        attachInstance()
        createModules()
        setContentView(R.layout.activity_tg)
        val appBarLayout = findViewById<View>(R.id.toolbar).parent as? View  // AppBarLayout
        val contentFrame = findViewById<View>(R.id.content_frame)

        // T119. Tam ngan truot (`left_drawer`) la mot con KHAC cua DrawerLayout,
        // khong nam trong nhanh LinearLayout chua AppBarLayout + contentFrame.
        // Bo xu ly inset o duoi chi dem cho hai thu do, nen bo sot tam ngan
        // truot. App nham targetSdk 36 nen Android BAT BUOC ve tran vien: moi
        // con cua goc layout tu bat dau tu y = 0, tuc nam duoi thanh trang
        // thai. Do tren may that: chu hai tab "Tap tin" / "Tai khoan" nam o
        // y 26-58 px, dong ho va icon thong bao cua he thong de chong len.
        // Co o ca che do sang va che do toi, nen khong phai loi mau.
        //
        // Dem o DAY, trong chinh bo xu ly da co, de khong sinh co che thu hai
        // tranh nhau. Khong can `requestApplyInsets` lai: `left_drawer` la con
        // TINH, khai bao san trong `activity_tg.xml`, nen da ton tai ngay sau
        // `setContentView` - cai duoc thoi phong muon o `onOpenFragment` chi la
        // NOI DUNG ben trong no (`view_main_drawer`), khong phai ban than tam.
        val leftDrawer = findViewById<View>(R.id.left_drawer)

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

            // T119. Tam ngan truot phai tu dem ca bon phia: tren de khong bi
            // thanh trang thai de, duoi de khong bi thanh dieu huong de, trai
            // phai cho tai tho / man hinh khuyet khi nam ngang.
            leftDrawer?.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // T102. Doc-va-xoa co "vua doi ngon ngu" o DAY, truoc cong che do, chu
        // khong o `setupManagers` nhu T101: cong che do chay truoc no, nen neu
        // doc sau thi che do da bi `reset()` day ve Xem roi, khong con cach nao
        // biet lan tao lai nay la do doi ngon ngu. Doc som hon KHONG lam yeu
        // luat "co chi song mot lan" cua T101 - no con chac hon, vi day la
        // duong di dau tien va duy nhat cua MOI lan `onCreate`, ke ca duong
        // ACTION_VIEW va duong khoi phuc that bai.
        val languageChangeRestart = consumeLanguageChangePendingFlag()

        // T24: app LUON mo o che do Xem, khong nho lai che do cu. Co y: nho lai
        // che do Soan thi hom sau nguoi dung cam dan len tap, ban nhac dang sua
        // duoc ngay duoi long ban tay - dung rui ro ma che do sinh ra de dap bo.
        //
        // T102 mo dung MOT khe: lan tao lai do nguoi dung vua doi ngon ngu thi
        // dat lai che do ho dang o. Doi ngon ngu khong phai mot lan "mo app" -
        // ho khong he roi tay khoi may, va bi day ve Xem giua luc dang soan la
        // mat cho dang lam. Moi duong khac (mo app binh thuong, mo lai sau khi
        // bi giet, xoay man hinh, Intent VIEW) khong co co nen VAN ve Xem.
        val modeManager = TGModeManager.getInstance(findContext())
        modeManager.reset()
        languageChangeRestart?.savedMode?.let { modeManager.setMode(it) }
        // Dat che do TRUOC `setupModeChrome`: ham do tu ve chrome theo che do
        // hien tai o cuoi, nen khong can mot lan ve thu hai.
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
        setupManagers(savedInstanceState, languageChangeRestart)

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
        // T81: thanh phu `toolbar_edit_actions` da bi go de ban nhac cao them
        // 48dp o che do Soan. Sau nut cua no (chep o nhip, dan o nhip, hop am,
        // loi nhac, chen chu, thong tin bai) nay nam trong the "Cong cu" cua
        // cua so soan nhac - xem TGToolsPaneView. O day chi con hang nut chung
        // cua thanh chinh (`toolbar_global_actions`).
        val buttonIds = listOf(
            R.id.btn_quick_save, R.id.action_menu_view, R.id.action_transport_player,
            R.id.action_track_list,
            R.id.action_transport_metronome, R.id.action_toggle_layout
        )

        buttonIds.forEach { id ->
            findViewById<ImageButton>(id)?.addClickEffect()
        }
        findViewById<ImageButton>(R.id.btn_quick_save).setOnClickListener {
            TGActionManager.getInstance(findContext()).execute(TGSaveDocumentAction.NAME)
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
        // T57: "Phim tat" va "Gioi thieu" khong con la nut tren thanh. Chung
        // khong lien quan gi toi viec sua nhac ma lai chiem cho ngang hang voi
        // cac nut sua, va o Xem/Phat (thanh phu an di) thi mat han duong vao.
        // Nay chung nam trong trinh don tran (ba cham) cua thanh chinh - luon
        // voi toi duoc o ca ba che do. Xem TGMainMenu.
    }
    private fun setupManagers(savedInstanceState: Bundle?, languageChangeRestart: LanguageChangeRestart?) {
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
        // T101/T102. Co "vua doi ngon ngu" da duoc doc VA xoa o dau `onCreate`
        // (xem cho goi `consumeLanguageChangePendingFlag`), roi truyen vao day
        // bang tham so. Khong doc lai o day: co da khong con, va doc lai la mo
        // duong cho mot lan doc thu hai khong xoa.

        // T54. Khoi phuc bai dang soan do cua lan truoc, NEU lan truoc bi dung giua
        // duong ma chua luu.
        //
        // T101 noi them mot khe DUY NHAT: `savedInstanceState != null` van chan
        // khoi phuc nhu truoc o moi truong hop khac, nhung lan tao lai do doi ngon
        // ngu thi duoc di qua. `setApplicationLocales` lam Activity bi tao lai va
        // lan tao lai do CO savedInstanceState, trong khi TGContext (va theo no la
        // TGDocumentManager) la cua tung the hien Activity nen ban nhac trong bo
        // nho da mat - khong mo khe nay thi nguoi dung nhan mot to nhac trang.
        // T103: `restoreCaret` chi khac `null` tren DUNG mot duong - lan tao lai
        // do doi ngon ngu. Luat T24 giu nguyen o moi duong khac: mo app binh
        // thuong, mo lai sau khi bi giet, xoay man hinh, Intent VIEW deu khong co
        // cum khoa nay nen con tro o lai o nhip 1 nhu cu.
        val isLanguageChangeRestart = (languageChangeRestart != null)
        val restoredPendingSession = ((savedInstanceState == null || isLanguageChangeRestart)
                && Intent.ACTION_VIEW != intent?.action
                && restorePendingSession(
                    silent = isLanguageChangeRestart,
                    restoreCaret = languageChangeRestart?.savedCaret
                ))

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
     * Luoi an toan cho thanh cong cu.
     *
     * `openDialog` TAT het con cua Toolbar roi trong cho hop thoai tu goi lai
     * `resetDialogState()`. Bat cu lop hop thoai nao quen mot dong
     * `setOnDismissListener` la nut ba gach chet VINH VIEN - phai tat app moi
     * mo lai duoc ngan keo (do dung o hop thoai chon goi thue bao).
     *
     * Khoa cua cho nay: mot hop thoai doi tieu diem cua so KHOI Activity, nen
     * khi Activity LAY LAI tieu diem thi hop thoai (hoac man mua hang) chac chan
     * da dong. Luc do bat lai thanh cong cu, khong can biet doi tuong hop thoai
     * la gi. Nho vay lop hop thoai moi co quen cung khong lam chet nut ba gach.
     *
     * Goi `resetDialogState()` lap lai la vo hai: no chi dat co ve false va bat
     * `isEnabled = true` cho cac con cua Toolbar (xem ngay ben tren) - cac lop
     * san co da goi lap (vua o nut dong y, vua o dismiss listener) tu truoc.
     */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && isDialogShowing) {
            resetDialogState()
        }
    }

    /**
     * Vo giao dien doi theo che do (T24b, mo rong o T57, thu gon o T81).
     *
     * T57 giau thanh `toolbar_edit_actions` o Xem/Phat de lay lai 48dp cho ban
     * nhac. T81 di not quang duong do: thanh ay bi GO HAN, nen 48dp duoc lay
     * lai o CA BA che do, ke ca Soan. Sau lenh cua no khong mat - chung nay
     * nam trong the "Cong cu" cua cua so soan nhac (`TGToolsPaneView`), mot cho
     * chi mo khi can nen khong an pixel nao cua ban nhac.
     *
     * Nen ham nay khong con View nao phai bat/tat theo che do.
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
                applyModeChrome()
            }

            override fun onEditBlocked(mode: app.chickenguitar.android.mode.TGAppMode) {
                // Chip che do tu lo viec giai thich.
            }
        }
        modeChromeListener = listener
        manager.addListener(listener)
        applyModeChrome()
    }

    private fun applyModeChrome() {
        // Muc trinh don cua thanh chinh: goi lai moi lan doi che do. Re - chi
        // la mot lan thoi lai 4 muc - va la duong duy nhat de MenuItem doi
        // trang thai (chung khong phai View nen khong tu dat lai duoc).
        //
        // T81: truoc day ham nay con an/hien `toolbar_edit_actions` theo che
        // do. Thanh do khong con, nen khong con View nao phai doi - va vi the
        // ham khong can biet che do nao nua.
        invalidateOptionsMenu()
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

    /**
     * Nut Quay lai cua MAY (KEYCODE_BACK) - CHI CON CHAY TREN MAY CU.
     *
     * DOC KY TRUOC KHI SUA GI O DAY: tren Android 16 tro len, ham nay LA MA CHET.
     * App nham targetSdk 36 (apk/build.gradle:65), va tu Android 16 thi voi app
     * nham API 36 he dieu hanh KHONG GOI `onBackPressed()` nua, cung khong gui
     * KEYCODE_BACK theo duong cu - nut Quay lai di qua OnBackPressedDispatcher.
     * Xem `registerBackPressedCallback()`: do la duong song tren may moi.
     * Sua logic o day ma khong sua o do thi tren may cua nguoi dung khong doi gi.
     *
     * Giu lai ham nay vi tren Android 15 tro xuong duong cu VAN chay, va o do
     * chinh ham nay la noi xu ly. Hai duong khong dap nhau: nhanh "con trang de
     * quay ve" khong goi `super` nen dispatcher khong duoc danh thuc; nhanh con
     * lai goi `super` nhung luc do callback dang TAT nen cung khong lam gi hai.
     *
     * BAY: `super.onBackPressed()` o day KET THUC ACTIVITY khi ngan xep fragment
     * cua FragmentManager rong. Ma `TGNavigationManager.processLoadFragment` dung
     * `replace(...).commitAllowingStateLoss()` ma KHONG goi `addToBackStack(...)`,
     * nen ngan xep do LUON rong. Hau qua: dang o mot trang khong phai ban nhac
     * (Cai dat, Nhac cu, trinh chon tep) ma bam Quay lai thi app bi day ra man
     * hinh chinh cua may, thay vi ve ban nhac.
     *
     * Duong cua MUI TEN tren man hinh thi dung, vi no khong di qua day:
     * `onOptionsItemSelected` -> `TGDrawerManager.onOptionsItemSelected` ->
     * `callOpenPreviousFragment()`.
     *
     * Nen khi CON trang de quay ve, khong goi `super` nua - de `callBackAction()`
     * (TGBackAction -> callOpenPreviousFragment) lam dung mot viec nhu mui ten.
     * Khi KHONG con trang nao de quay ve (dang o ban nhac) thi giu y nguyen hanh
     * vi cu: `super` roi `callBackAction()` - do la duong thoat app, khong doi.
     */
    override fun onBackPressed() {
        // T124: dang go loi thi Quay lai chi THOAT che do go, khong quay trang.
        // Phai chan o DAY tren may cu: `super.onBackPressed()` ben duoi danh
        // thuc OnBackPressedDispatcher, tuc la callback cua chinh thanh go loi
        // se chay - roi `callBackAction()` ngay sau do van chay tiep va day
        // nguoi dung ra khoi app. Tren Android 16 thi ham nay khong duoc goi,
        // va duong song la callback cua thanh go (TGLyricBarView).
        if (stopLyricBarIfActive()) {
            return
        }
        if (navigationManager.hasPreviousFragment()) {
            callBackAction()
            return
        }
        super.onBackPressed()
        callBackAction()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        callProcessIntent()
        // T122: manifest khai TGActivity la `singleTask`, nen dang nhap tu BEN
        // TRONG app (LoginActivity chi `startActivity(TGActivity)` roi `finish()`)
        // KHONG dung lai Activity nay - no chi duoc dua len truoc qua day. Ngan
        // keo khong duoc thoi lai, nen phan Tai khoan dung o trang thai khach va
        // hien "Chua dang nhap." du da dang nhap thanh cong. Nap lai ngay o day
        // de dung ca khi nguoi dung chua mo ngan keo.
        if (::drawerManager.isInitialized) {
            drawerManager.refreshAccountSection()
        }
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
            // T108: trinh don duoc thoi phong MOT lan trong TGMainMenu.inflate, va
            // mau nhuom icon (app:iconTint="@color/overflow_icon_tint" trong
            // res/menu/menu_main.xml, T107) duoc giai NGAY LUC DO. configChanges co
            // uiMode nen Activity khong dung lai -> ba icon tran giu mau nhuom cua che
            // do CU (do tren may that: doi sang sang ma khong khoi dong lai chi dat
            // 1,01:1; khoi dong lai thi dung, 14,87:1). invalidateOptionsMenu() ep
            // onCreateOptionsMenu chay lai -> inflate lai -> mau duoc giai theo cau hinh moi.
            invalidateOptionsMenu()
        }

        // T78: manifest khai `orientation|screenSize`, nen xoay may KHONG dung
        // lai Activity. Phai vay: dung lai Activity thi `onCreate` goi
        // `TGModeManager.reset()` va nguoi dung bi day ra khoi che do Soan moi
        // lan xoay may. Doi lai thi khong ai ve lai to nhac theo be ngang moi,
        // phai goi tay.
        //
        // (T77 tung ep man hinh ngang o che do Soan. Da go o T78: Android 16 voi
        // app nham API 36 BO QUA moi rang buoc huong man hinh tren man hinh lon
        // sw >= 600dp, ke ca `setRequestedOrientation`. Cua so soan nhac gio
        // dung duoc o ca doc lan ngang.)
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
     * T81: doan dat lai mau cho thanh phu `toolbar_edit_actions` da bo - thanh
     * do khong con. Cac o cong cu thay the no nam trong `TGToolsPaneView`, va
     * lop do tu doc lai mau trong `build()` moi lan cua so soan nhac duoc thoi
     * lai, nen BAY 41 van duoc lo o do chu khong phai o day.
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
     * T101. Danh dau "lan tao lai Activity sap toi la do doi ngon ngu", va ghi
     * ban nhac dang soan xuong dia truoc khi Activity chet.
     *
     * Goi NGAY TRUOC `AppCompatDelegate.setApplicationLocales`. Xem
     * `TGLanguageDialogController`.
     *
     * `markDirty()` roi `flushNow()`, khong chi `flushNow()`: bo khoi phuc chi ghi
     * khi co "ban", nen mot ban nhac vua mo ma chua sua se KHONG co file khoi phuc
     * va nguoi dung van nhan to nhac trang sau khi doi ngon ngu. Ep ghi mot lan la
     * dam bao cai dang nhin thay chac chan co tren dia.
     *
     * KHONG goi `TGSaveDocumentAction` va KHONG cham `SaveLimitManager`: doi ngon
     * ngu khong duoc tinh mot lan luu vao han muc 3 lan/ngay cua nguoi dung. Day
     * la file khoi phuc noi bo, khong phai mot ban luu cua ho.
     *
     * `commit()` chu khong `apply()`: ngay sau ham nay Activity (va o API 33 tro
     * len co the ca tien trinh) bi dung lai; `apply()` ghi dia bat dong bo nen co
     * the chet truoc khi kip xuong dia.
     */
    fun prepareLanguageChange() {
        recoveryManager?.let {
            it.markDirty()
            it.flushNow()
        }
        // T102: che do hien tai di CUNG mot lan `edit()...commit()` voi co. Hai
        // lan ghi roi nhau co the chet giua hai lan (tien trinh bi dung ngay sau
        // ham nay) va de lai mot cap lech nhau.
        //
        // Luu `name` chu khong `ordinal`: them hay doi thu tu mot gia tri trong
        // `TGAppMode` se bien so cu thanh mot che do khac ma khong ai thay.
        // T103: vi tri con tro di CUNG cum khoa do, cung mot lan `commit()`.
        // Doc TRUOC khi mo `edit()` de neu doc con tro nem thi khong de lai mot
        // lan ghi nua vo.
        val caret = findCaretSnapshot()

        getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
            .edit()
            .putBoolean(PREF_LANGUAGE_CHANGE_PENDING, true)
            .putString(
                PREF_LANGUAGE_CHANGE_MODE,
                TGModeManager.getInstance(findContext()).mode.name
            )
            .putInt(PREF_LANGUAGE_CHANGE_CARET_TRACK, caret?.track ?: CARET_ABSENT)
            .putLong(PREF_LANGUAGE_CHANGE_CARET_POSITION, caret?.position ?: -1L)
            .putInt(PREF_LANGUAGE_CHANGE_CARET_STRING, caret?.string ?: CARET_ABSENT)
            .commit()
    }

    /**
     * T103. Ba so du de dat lai con tro: so track, vi tri (tick) trong bai, va
     * so day dan.
     *
     * Vi sao ba truong nay: `TGUndoableCaretState` - cho duy nhat trong du an da
     * phai dinh vi lai con tro - cung luu dung bo nay roi goi
     * `TGCaret.update(track, position, string, velocity)`. Khong luu `velocity`
     * va `duration`: hai cai do la "nhip va do manh sap go" chu khong phai vi
     * tri, va chung duoc dat lai tu ban nhac khi con tro dap vao mot beat.
     *
     * Luu `position` (tick) chu khong phai so thu tu o nhip: tick la dung thu
     * `TGCaret` nhan, va no dinh vi den TRONG o nhip chu khong chi dung o dau o.
     *
     * Tra `null` khi chua co con tro that (chua co track hay chua chon day) -
     * luc do khong co gi dang luu.
     */
    private fun findCaretSnapshot(): SavedCaret? {
        return try {
            val caret = TGSongViewController.getInstance(findContext()).caret
            val trackNumber = caret.track?.number ?: return null
            val stringNumber = caret.selectedString?.number ?: return null
            SavedCaret(trackNumber, caret.position, stringNumber)
        } catch (e: Throwable) {
            // Khong co con tro thi mat mot tien nghi. Khong duoc keo theo ca
            // duong doi ngon ngu xuong.
            e.printStackTrace()
            null
        }
    }

    /**
     * T101. Doc co "vua doi ngon ngu" va XOA no trong cung mot nhip.
     *
     * Xoa o day - truoc khi khoi phuc, khong phai sau khi khoi phuc thanh cong -
     * la co y: khoi phuc co the that bai (file hong, bo nho thieu, nguoi dung mo
     * app bang Intent VIEW) va mot co khong duoc xoa se lam MOI lan mo app sau do
     * di nhanh khoi phuc. Co nay chi duoc song dung mot lan tao lai Activity.
     */
    private fun consumeLanguageChangePendingFlag(): LanguageChangeRestart? {
        val prefs = getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        val pending = prefs.getBoolean(PREF_LANGUAGE_CHANGE_PENDING, false)
        val savedModeName = prefs.getString(PREF_LANGUAGE_CHANGE_MODE, null)
        // T103: ba khoa con tro thuoc CUNG cum nay - doc chung o day, xoa chung
        // o duoi, khong them mot cum thu hai de hai cum khoi lech nhau.
        val caretTrack = prefs.getInt(PREF_LANGUAGE_CHANGE_CARET_TRACK, CARET_ABSENT)
        val caretPosition = prefs.getLong(PREF_LANGUAGE_CHANGE_CARET_POSITION, -1L)
        val caretString = prefs.getInt(PREF_LANGUAGE_CHANGE_CARET_STRING, CARET_ABSENT)

        // T102: xoa CA HAI khoa trong cung mot nhip, va xoa truoc khi tra ve -
        // truoc ca luc biet chuoi che do co doc duoc thanh `TGAppMode` khong.
        // Mot gia tri che do ket lai se lam lan mo app sau nho che do Soan, dung
        // cai luat T24 dap bo. Xoa ca khi `pending` la false: neu mot lan nao do
        // tien trinh chet giua duong va chi con lai gia tri che do mo coi thi no
        // cung bien mat ngay o lan `onCreate` dau tien.
        if (pending || savedModeName != null || caretTrack != CARET_ABSENT) {
            prefs.edit()
                .remove(PREF_LANGUAGE_CHANGE_PENDING)
                .remove(PREF_LANGUAGE_CHANGE_MODE)
                .remove(PREF_LANGUAGE_CHANGE_CARET_TRACK)
                .remove(PREF_LANGUAGE_CHANGE_CARET_POSITION)
                .remove(PREF_LANGUAGE_CHANGE_CARET_STRING)
                .commit()
        }
        if (!pending) {
            return null
        }
        // Khong dung `TGAppMode.valueOf`: mot chuoi la (ban cu cua app, prefs bi
        // sua) se nem ngoai le ngay trong `onCreate` va lam app khong mo len
        // duoc. Khong doc duoc thi che do o lai Xem - mat mot tien nghi, khong
        // mat ban nhac.
        val savedMode = app.chickenguitar.android.mode.TGAppMode.values()
            .firstOrNull { it.name == savedModeName }

        // T103: ba so doc tu prefs KHONG duoc tin. Ban cu cua app khong ghi
        // chung (ra so mac dinh), va prefs co the bi sua tay. Chi cac so hop le
        // ve HINH THUC moi di tiep; con viec chung co tro vao mot cho THAT CO
        // trong ban nhac khong thi `applySavedCaret` kiem, vi luc nay ban nhac
        // con chua duoc nap.
        val savedCaret = (
            if (caretTrack >= 1 && caretPosition >= 0L && caretString >= 1) {
                SavedCaret(caretTrack, caretPosition, caretString)
            } else {
                null
            }
            )
        return LanguageChangeRestart(savedMode, savedCaret)
    }

    /**
     * T102. Ket qua cua mot lan doc-va-xoa co ngon ngu. Chi duoc tao khi co
     * THAT SU dang bat, nen `null` nghia la "khong phai lan doi ngon ngu".
     *
     * `savedMode` co the `null` ngay khi co bat: khi do chi khoi phuc ban nhac
     * (T101), con che do o lai Xem.
     *
     * `savedCaret` (T103) cung co the `null` doc lap voi `savedMode`: khi do
     * ban nhac va che do van ve dung cho, chi con tro o lai o nhip 1.
     */
    private data class LanguageChangeRestart(
        val savedMode: app.chickenguitar.android.mode.TGAppMode?,
        val savedCaret: SavedCaret?
    )

    /**
     * T103. Vi tri con tro do duoc ngay truoc khi doi ngon ngu.
     *
     * `position` la tick trong bai, khong phai so thu tu o nhip - xem
     * {@link findCaretSnapshot}.
     */
    private data class SavedCaret(
        val track: Int,
        val position: Long,
        val string: Int
    )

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
    private fun restorePendingSession(
        silent: Boolean = false,
        restoreCaret: SavedCaret? = null
    ): Boolean {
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
            //
            // T101: khi day la lan tao lai do doi ngon ngu thi IM LANG. Nguoi dung
            // khong he mat gi - ho vua bam doi ngon ngu - noi "da khoi phuc ban
            // nhac" chi lam ho tuong app vua sap.
            if (!silent) {
                runOnUiThread { showRecoveryNotice(songName) }
            }
            // T103. Dat lai con tro O DAY va khong som hon mot nhip nao.
            //
            // `setOnFinish` chay SAU khi `action.song.load` da thuc su chay xong,
            // nen ban nhac da nam trong `TGDocumentManager` - dat con tro truoc do
            // la dat vao ban nhac TRONG ma `TGDocumentManager` tao san trong ham
            // dung, va con tro se bi day ve o nhip 1 ngay sau do.
            //
            // Vi sao phai qua `runOnUiThread`: `action.song.load` phat
            // `TGUpdateEvent.SONG_LOADED`, va `TGSongViewEventListener` xu ly su
            // kien do bang `resetScroll()` + `resetCaret()` - chinh
            // `resetCaret()` la thu day con tro ve track 1 / o nhip 1. Viec do
            // duoc `TGSynchronizer` xep vao Handler cua LUONG CHINH. `runOnUiThread`
            // xep vao cung hang doi do, va xep SAU, nen no chay sau `resetCaret()`
            // chu khong bi `resetCaret()` ghi de len.
            restoreCaret?.let { caret -> runOnUiThread { applySavedCaret(caret) } }
        }
        processor.process()
        return true
    }

    /**
     * T103. Dat con tro ve dung cho cu, hoac khong lam gi ca.
     *
     * Ba so nay den tu `SharedPreferences` nen co the tro vao mot cho KHONG CON
     * TON TAI: nguoi dung sua bai tren may khac roi dong bo lai, bai bi cat bot o
     * nhip, hoac prefs bi sua tay. Quy tac la IM LANG BO QUA - con tro o lai cho
     * mac dinh, khong nem ngoai le, va tuyet doi khong keo `onCreate` xuong theo.
     *
     * Khong du hai bang `TGCaret.update` tu lo: ham do co san duong lui "khong
     * tim thay thi lay track dau / o nhip dau / beat dau", nghia la mot so rac se
     * bi lam tron thanh "o nhip 1" - dung cai ma viec nay sinh ra de tranh, va
     * lang le keo con tro di mot cho khong ai yeu cau. Nen kiem TRUOC, va khong
     * cham vao con tro neu kiem khong qua.
     */
    private fun applySavedCaret(saved: SavedCaret) {
        try {
            val controller = TGSongViewController.getInstance(findContext())
            val documentManager = TGDocumentManager.getInstance(findContext())
            val songManager = documentManager.songManager
            val song = documentManager.song ?: return

            // Bai da doi: it track hon truoc, hoac it o nhip hon truoc.
            val track = songManager.getTrack(song, saved.track) ?: return
            songManager.trackManager.getMeasureAt(track, saved.position) ?: return

            // So day dan cung co the da doi (doi bo go). Kep lai thay vi bo han:
            // o nhip dung roi thi nguoi dung da ve gan dung cho, mot day lech
            // khong dang de ho mat ca cho.
            val stringCount = track.stringCount()
            if (stringCount < 1) {
                return
            }
            val stringNumber = saved.string.coerceIn(1, stringCount)

            controller.caret.update(saved.track, saved.position, stringNumber)
            // Hai buoc nay la cach `TGUpdateEvent.SELECTION` tu lam khi con tro
            // doi cho (xem `TGSongViewEventListener`): xoa anh dem cu roi xin ve
            // lai. Thieu chung thi con tro da o cho moi nhung man hinh van ve o
            // vuong o cho cu.
            controller.updateSelection()
            controller.redraw()
        } catch (e: Throwable) {
            e.printStackTrace()
        }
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

    /**
     * Khi CON trang de quay ve: callback BAT, va xu ly bang `callBackAction()` -
     * dung ham ma mui ten Quay lai tren man hinh dang dung.
     *
     * Khi KHONG con trang nao: callback TAT, de HE DIEU HANH lam mac dinh (thoat
     * app). Co y de he thong lam chu khong tu goi `finish()`: duong thoat hien
     * nay da duoc do la chay dung tren may that, nen khong dong vao. Tat callback
     * cung la cach duy nhat con giu duoc hieu ung "Quay lai doan truoc" (predictive
     * back) cua Android 16 cho man ban nhac.
     */
    private fun registerBackPressedCallback() {
        val callback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                callBackAction()
            }
        }
        backPressedCallback = callback
        onBackPressedDispatcher.addCallback(this, callback)
    }

    /**
     * Dong bo trang thai bat/tat cua callback voi danh sach trang.
     *
     * PHAI duoc goi moi lan danh sach trang doi, neu khong callback ket o trang
     * thai cu. `TGNavigationManager` goi ham nay o DU CA BA cho sua danh sach
     * (`initialize`, `processLoadFragment`, `removeLastFragment`) - da soat:
     * `navigationFragments` khong bi sua o cho nao khac.
     *
     * Dung runOnUiThread vi duong dieu huong co the chay ngoai luong giao dien
     * (`callOpenFragment` dung `processOnNewThread()`), con `isEnabled` thi bat
     * buoc dat tren luong giao dien.
     */
    /** @return true neu vua thoat che do go loi (T124), tuc la da xu ly xong. */
    private fun stopLyricBarIfActive(): Boolean {
        val bar = findViewById<View>(R.id.tgLyricBar)
        if (bar is TGLyricBarView && bar.isActive) {
            bar.stop()
            return true
        }
        return false
    }

    fun syncBackPressedCallback() {
        val callback = backPressedCallback ?: return
        runOnUiThread {
            callback.isEnabled = navigationManager.hasPreviousFragment()
        }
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

        /**
         * T101: dau hieu "lan tao lai Activity sap toi la do NGUOI DUNG vua doi
         * ngon ngu". Nam chung kho "app_prefs" voi PREF_FIRST_RUN_DONE.
         *
         * Phai la SharedPreferences chu KHONG duoc la bien tinh: doi ngon ngu tu
         * API 33 tro len di qua LocaleManager cua he thong, va duong do co the
         * khoi dong lai han tien trinh - bien tinh se mat.
         */
        private const val PREF_LANGUAGE_CHANGE_PENDING = "t101_language_change_pending"

        /**
         * T102: che do app dang o NGAY TRUOC khi nguoi dung doi ngon ngu, luu
         * bang `TGAppMode.name`. Cung kho "app_prefs", cung mot lan `commit()`
         * voi PREF_LANGUAGE_CHANGE_PENDING, va bi xoa cung luc voi no.
         *
         * Cung ly do nhu co tren: KHONG duoc la bien tinh, vi tu API 33 duong
         * doi ngon ngu co the khoi dong lai han tien trinh.
         */
        private const val PREF_LANGUAGE_CHANGE_MODE = "t102_language_change_mode"

        /**
         * T103: vi tri con tro NGAY TRUOC khi nguoi dung doi ngon ngu - so track,
         * vi tri (tick) trong bai, so day dan.
         *
         * Cung kho "app_prefs", cung MOT lan `commit()` voi hai khoa tren, va bi
         * xoa cung luc voi chung. Ba khoa chu khong mot chuoi ghep: ghep roi phai
         * tach, va mot chuoi ghep hong (ban cu, prefs bi sua) de nem ngoai le
         * ngay trong `onCreate`.
         *
         * Cung ly do nhu hai co tren: KHONG duoc la bien tinh / companion, vi tu
         * API 33 duong doi ngon ngu co the khoi dong lai han tien trinh va bien
         * do bay.
         */
        private const val PREF_LANGUAGE_CHANGE_CARET_TRACK = "t103_language_change_caret_track"
        private const val PREF_LANGUAGE_CHANGE_CARET_POSITION = "t103_language_change_caret_position"
        private const val PREF_LANGUAGE_CHANGE_CARET_STRING = "t103_language_change_caret_string"

        /** Khong co so con tro nao duoc ghi. So track va so day dan dem tu 1. */
        private const val CARET_ABSENT = -1
    }
}
