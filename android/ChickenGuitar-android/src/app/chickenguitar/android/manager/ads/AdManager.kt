package app.chickenguitar.android.manager.ads

import android.app.Activity
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import app.chickenguitar.android.R
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Job

class AdManager private constructor(private val activity: Activity) {
    private var bannerAdView: AdView? = null
    private var interstitialAd: InterstitialAd? = null
    private val premiumRepo = PremiumStatusRepository.getInstance(activity)
    private val dialogBannerScopes = mutableListOf<CoroutineScope>()

    /**
     * Scope theo doi trang thai Premium. PHAI giu lai de huy trong onDestroy:
     * neu khong, scope nay giu reference toi Activity vinh vien va van chay
     * findViewById tren Activity da bi huy.
     */
    private var premiumScope: CoroutineScope? = null

    /**
     * true chi khi mot banner da tai ve THANH CONG.
     * Dung de khong bao gio hien o chua banner truoc khi biet quang cao co ve hay
     * khong - day la nguyen nhan cac o vien rong tren ban Play.
     */
    private var bannerLoaded = false

    // ---------------------------------------------------------------------
    // QUANG CAO: ban debug tu dong dung Test Ad, ban release dung quang cao that.
    //
    // KHONG BAO GIO chay quang cao that tren may cua minh. Mot cu nhan vao
    // quang cao that tu may lap trinh vien bi AdMob tinh la "invalid traffic",
    // co the bi gioi han phan phoi quang cao hoac khoa tai khoan AdMob.
    //
    // Muon thu quang cao test tren ban release: doi FORCE_TEST_ADS = true.
    // ---------------------------------------------------------------------
    private val forceTestAds = FORCE_TEST_ADS

    /** true khi apk duoc build o che do debug (android:debuggable). */
    private val isDebuggableBuild: Boolean =
        (activity.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    private val useTestAds: Boolean = isDebuggableBuild || forceTestAds

    private val bannerAdUnitId =
        if (useTestAds) TEST_BANNER_AD_UNIT_ID else LIVE_BANNER_AD_UNIT_ID
    private val interstitialAdUnitId =
        if (useTestAds) TEST_INTERSTITIAL_AD_UNIT_ID else LIVE_INTERSTITIAL_AD_UNIT_ID

    /**
     * Bat/tat quang cao.
     * - Ban release: theo ADS_MASTER_ENABLED (cong tac chinh).
     * - Ban debug  : theo SHOW_ADS_IN_DEBUG, mac dinh TAT de khong bi lam phien
     *                khi dang xay dung tinh nang.
     */
    private val adsEnabled: Boolean = areAdsPossible(activity)

    init {
        if (!adsEnabled) {
            // Khong goi MobileAds.initialize(): SDK khong khoi tao thi khong thu ma
            // quang cao thiet bi, nen loi khai An toan du lieu tren Play moi khop su that.
            Log.i(
                TAG,
                "AdMob: quang cao DA TAT. Bat lai bang SHOW_ADS_IN_DEBUG (ban debug) " +
                    "hoac ADS_MASTER_ENABLED (ban release)."
            )
        } else {
            // Khởi tạo SDK - chi khi thuc su dung quang cao
            MobileAds.initialize(activity)
            if (useTestAds) {
                Log.i(TAG, "AdMob: dang dung TEST ads (debuggable=$isDebuggableBuild, forced=$forceTestAds)")
            } else {
                Log.w(TAG, "AdMob: dang dung QUANG CAO THAT. Khong tu nhan vao quang cao!")
            }
            loadInterstitial()
        }
        startObservingPremiumStatus()
    }


    private fun startObservingPremiumStatus() {
        val scope = CoroutineScope(Dispatchers.Main + Job())
        premiumScope = scope
        scope.launch {
            premiumRepo.isPremium.collectLatest { isPremium ->
                val container = activity.findViewById<ViewGroup>(R.id.adContainer)
                if (isPremium || !adsEnabled) {  // ✅ Thêm điều kiện này
                    hideBanner()
                    container?.visibility = View.GONE
                    interstitialAd = null // Giải phóng interstitial nếu đã load
                } else {
                    showBannerIfNeeded()
                    // Chi hien o chua khi da co quang cao thuc su ve.
                    container?.visibility = if (bannerLoaded) View.VISIBLE else View.GONE
                }
            }
        }
    }
    private fun getAdaptiveAdSize(container: ViewGroup): AdSize {
        // Lấy thông số màn hình hiện tại
        val displayMetrics = activity.resources.displayMetrics

        // Đo chiều rộng của container chứa quảng cáo, nếu chưa render xong (bằng 0) thì lấy chiều rộng màn hình
        var adWidthPixels = container.width.toFloat()
        if (adWidthPixels == 0f) {
            adWidthPixels = displayMetrics.widthPixels * 0.9f
        }

        val density = displayMetrics.density
        val adWidth = (adWidthPixels / density).toInt()

        // Trả về kích thước Adaptive chuẩn Google dựa trên chiều rộng tính được
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth)
    }
    fun createAndLoadBannerAdView(container: ViewGroup): AdView {
        if (premiumRepo.isPremium.value || !adsEnabled) {  // ✅ Thêm điều kiện này
            container.visibility = View.GONE
            return AdView(activity)
        }
        container.clipToOutline = true // ÉP CẮT THEO GÓC BO CỦA BACKGROUND XML
        // An tu dau: chi hien khi onAdLoaded bao quang cao da ve.
        container.visibility = View.GONE

        val adView = AdView(activity).apply {
            adUnitId = bannerAdUnitId
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    bannerLoaded = true
                    container.visibility =
                        if (premiumRepo.isPremium.value) View.GONE else View.VISIBLE
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    // Tai that bai: an han o chua, neu khong se con lai o vien rong.
                    bannerLoaded = false
                    container.visibility = View.GONE
                }
            }
        }

        container.addView(adView)

        // Đợi layout xong rồi set size + load
        adView.addOnLayoutChangeListener(object : View.OnLayoutChangeListener {
            override fun onLayoutChange(v: View?, left: Int, top: Int, right: Int, bottom: Int,
                                        oldLeft: Int, oldTop: Int, oldRight: Int, oldBottom: Int) {
                if (right - left > 0) {
                    adView.removeOnLayoutChangeListener(this)

                    val adaptiveSize = getAdaptiveAdSize(container)
                    adView.setAdSize(adaptiveSize)
                    adView.loadAd(AdRequest.Builder().build())
                }
            }
        })

        return adView
    }

    fun loadBanner(container: ViewGroup) {
        // QUAN TRỌNG: Nếu là Premium thì không làm gì cả và ẩn container
        if (premiumRepo.isPremium.value || !adsEnabled) {  // ✅ Thêm điều kiện này
            container.visibility = View.GONE
            return
        }

        if (bannerAdView != null) return

        // An tu dau: chi hien khi onAdLoaded bao quang cao da ve.
        container.visibility = View.GONE

        bannerAdView = AdView(activity).apply {
            adUnitId = bannerAdUnitId
            val adaptiveSize = getAdaptiveAdSize(container)
            setAdSize(adaptiveSize)

            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            container.addView(this)

            // Dat adListener TRUOC loadAd, neu khong co the mat callback.
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    bannerLoaded = true
                    container.visibility =
                        if (premiumRepo.isPremium.value) View.GONE else View.VISIBLE
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    // Tai that bai: an han o chua va chinh AdView.
                    bannerLoaded = false
                    visibility = View.GONE
                    container.visibility = View.GONE
                }
            }

            loadAd(AdRequest.Builder().build())
        }
    }
    /**
     * Tạo một banner AdView mới với cùng AdUnitId đã cấu hình.
     * Dùng cho các dialog hoặc view cần banner riêng.
     * @return AdView đã được cấu hình sẵn (chưa load quảng cáo)
     */
//    fun createBannerAdView(container: ViewGroup): AdView {
//        return AdView(activity).apply {
//            adUnitId = bannerAdUnitId
//            setAdSize(getAdaptiveAdSize(container))
//            layoutParams = FrameLayout.LayoutParams(
//                ViewGroup.LayoutParams.MATCH_PARENT,
//                ViewGroup.LayoutParams.WRAP_CONTENT
//            )
//        }
//    }

    private fun showBannerIfNeeded() {
        if (premiumRepo.isPremium.value) return
        // Chi hien khi banner da thuc su tai ve, neu khong se la o vien rong.
        if (!bannerLoaded) return
        bannerAdView?.visibility = View.VISIBLE
    }

    private fun hideBanner() {
        bannerAdView?.visibility = View.GONE
    }

    private fun loadInterstitial() {
        InterstitialAd.load(activity, interstitialAdUnitId, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    interstitialAd = null
                }
            })
    }

    fun showInterstitialIfAvailable(activity: Activity, onDismissed: (() -> Unit)? = null) {
        activity.runOnUiThread {
            if (premiumRepo.isPremium.value || !adsEnabled) {  // ✅ Thêm điều kiện này
                onDismissed?.invoke()
                return@runOnUiThread
            }
            val ad = interstitialAd
            if (ad != null) {
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        loadInterstitial()
                        onDismissed?.invoke()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        loadInterstitial()
                        onDismissed?.invoke()
                    }
                }
                ad.show(activity) // Sử dụng activity truyền vào
            } else {
                loadInterstitial()
                onDismissed?.invoke()
            }
        }
    }
    // Overload dành cho Java (Runnable) – đặt riêng, không lồng
    fun showInterstitialIfAvailable(activity: Activity, onDismissed: Runnable?) {
        showInterstitialIfAvailable(activity) {
            onDismissed?.run()
        }
    }
    /**
     * Setup banner cho Dialog - Tối ưu để ẩn ngay khi lên Premium
     */
    fun setupBannerForDialog(container: ViewGroup): AdView? {
        if (premiumRepo.isPremium.value || !adsEnabled) {  // ✅ Thêm điều kiện này
            container.visibility = View.GONE
            return null
        }

        container.clipToOutline = true
        // An tu dau: chi hien khi onAdLoaded bao quang cao da ve.
        container.visibility = View.GONE

        /**
         * Co rieng CHO BANNER NAY.
         * Co y la bien cuc bo chu khong phai thuoc tinh cua AdManager: ham nay
         * duoc goi nhieu lan, moi hop thoai mot banner doc lap, nen mot co dung
         * chung se lam banner hop thoai nay tuong minh da tai vi hop thoai khac
         * da tai xong. Moi lan goi ham sinh mot bien rieng, khong can map va
         * khong de lai gi khi hop thoai dong.
         */
        var thisBannerLoaded = false

        val adView = AdView(activity).apply {
            adUnitId = bannerAdUnitId
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        container.addView(adView)

        // Dat adListener TRUOC loadAd (loadAd goi trong onLayoutChange ben duoi),
        // neu khong co the mat callback.
        adView.adListener = object : AdListener() {
            override fun onAdLoaded() {
                thisBannerLoaded = true
                val hide = premiumRepo.isPremium.value
                container.visibility = if (hide) View.GONE else View.VISIBLE
                adView.visibility = if (hide) View.GONE else View.VISIBLE
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                // Tai that bai: an han, neu khong se con lai o vien rong trong hop thoai.
                thisBannerLoaded = false
                container.visibility = View.GONE
                adView.visibility = View.GONE
            }
        }

        // Observer mạnh + tự destroy
        val dialogScope = CoroutineScope(Dispatchers.Main + Job())
        dialogBannerScopes.add(dialogScope)

        dialogScope.launch {
            premiumRepo.isPremium.collectLatest { isPremium ->
                if (isPremium) {
                    container.visibility = View.GONE
                    adView.visibility = View.GONE
                    try {
                        adView.destroy()           // Quan trọng: destroy quảng cáo
                    } catch (e: Exception) {}
                    container.removeAllViews()     // Xóa sạch view quảng cáo
                } else {
                    // Chi hien khi chinh banner NAY da co quang cao ve.
                    val show = if (thisBannerLoaded) View.VISIBLE else View.GONE
                    container.visibility = show
                    adView.visibility = show
                }
            }
        }

        // Load banner
        adView.addOnLayoutChangeListener(object : View.OnLayoutChangeListener {
            override fun onLayoutChange(v: View?, left: Int, top: Int, right: Int, bottom: Int,
                                        oldLeft: Int, oldTop: Int, oldRight: Int, oldBottom: Int) {
                if (right - left > 0) {
                    adView.removeOnLayoutChangeListener(this)
                    val adaptiveSize = getAdaptiveAdSize(container)
                    adView.setAdSize(adaptiveSize)
                    adView.loadAd(AdRequest.Builder().build())
                }
            }
        })

        return adView
    }


    /**
     * Don dep tai nguyen cua instance nay. KHONG dung toi bien [instance] tinh,
     * de con dung duoc khi thay the instance cu bang instance moi.
     */
    private fun releaseResources() {
        bannerAdView?.destroy()
        bannerAdView = null // Giải phóng view quảng cáo
        interstitialAd = null
        premiumScope?.cancel()
        premiumScope = null
        dialogBannerScopes.forEach { it.cancel() }
        dialogBannerScopes.clear()
    }

    fun onDestroy() {
        releaseResources()
        // CHI xoa instance tinh neu no van la instance NAY.
        // Khi chuyen Activity, onCreate cua man hinh moi chay TRUOC onDestroy cua
        // man hinh cu; neu xoa vo dieu kien se xoa nham instance vua tao.
        synchronized(AdManager) {
            if (instance === this) {
                instance = null
            }
        }
    }

    companion object {
        private const val TAG = "AdManager"

        /**
         * Doi thanh true neu can thu quang cao test tren ban RELEASE
         * (vi du khi kiem tra bo cuc banner tren ban da minify).
         * PHAI doi lai false truoc khi build ban len Google Play.
         */
        private const val FORCE_TEST_ADS = false

        /**
         * Co hien quang cao tren ban DEBUG hay khong.
         * false = tat han quang cao khi dang phat trien (mac dinh, de khong bi lam phien).
         * true  = bat quang cao test de kiem tra bo cuc banner / interstitial.
         * Khong anh huong ban release: ban release luon co quang cao.
         */
        private const val SHOW_ADS_IN_DEBUG = false

        /**
         * CONG TAC CHINH cua quang cao tren ban RELEASE.
         * false (08/12/2026) = tat han quang cao. Ly do: tai khoan AdMob cu da chet,
         *   ID that khong tra quang cao nua, nen ban tren Play chi hien o vien rong.
         * true  = bat lai. Khi bat lai PHAI thay LIVE_BANNER_AD_UNIT_ID va
         *   LIVE_INTERSTITIAL_AD_UNIT_ID bang ID cua tai khoan AdMob moi truoc da.
         */
        private const val ADS_MASTER_ENABLED = false

        /**
         * Quang cao co duoc phep chay hay khong - NGUON CHAN LY DUY NHAT.
         *
         * Ca AdManager (khoi tao SDK khi co Activity, tai banner, tai
         * interstitial) va TGApplication.onCreate (khoi tao SDK som) deu phai
         * hoi ham nay. Nho vay doi ADS_MASTER_ENABLED thanh true la CA HAI cho
         * cung bat, khong ai phai nho sua cho thu hai.
         *
         * Nhan Context chu khong phai Activity vi TGApplication goi no truoc
         * khi co Activity nao ton tai.
         */
        @JvmStatic
        fun areAdsPossible(context: Context): Boolean {
            val debuggable =
                (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
            return if (debuggable) SHOW_ADS_IN_DEBUG else ADS_MASTER_ENABLED
        }

        // Ad Unit ID test chinh thuc cua Google - khong tinh tien, khong vi pham
        private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
        private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

        // Ad Unit ID that cua ChickenGuitar
        private const val LIVE_BANNER_AD_UNIT_ID = "ca-app-pub-2982099340663822/5212530276"
        private const val LIVE_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-2982099340663822/4756666488"

        @Volatile
        private var instance: AdManager? = null
        /**
         * Tra ve AdManager gan voi DUNG Activity dang goi.
         *
         * Truoc day ham nay tra ve instance cu bat ke Activity nao goi, nen sau khi
         * dang nhap xong thi man hinh soan nhac van dung Activity cua man hinh dang
         * nhap da bi huy - banner khong hien, findViewById luon tra ve null.
         * Nay neu Activity khac thi huy instance cu va tao instance moi.
         */
        @JvmStatic
        fun getInstance(activity: Activity): AdManager {
            val current = instance
            if (current != null && current.activity === activity) {
                return current
            }
            return synchronized(this) {
                val existing = instance
                if (existing != null && existing.activity === activity) {
                    existing
                } else {
                    existing?.releaseResources()
                    AdManager(activity).also { instance = it }
                }
            }
        }
    }
}
