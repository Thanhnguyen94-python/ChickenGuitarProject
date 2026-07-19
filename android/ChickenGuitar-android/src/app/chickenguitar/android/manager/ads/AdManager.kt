package app.chickenguitar.android.manager.ads

import android.app.Activity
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

    // Test Ad Unit IDs
    private val bannerAdUnitId = "ca-app-pub-3940256099942544/6300978111"
    private val interstitialAdUnitId = "ca-app-pub-3940256099942544/1033173712"

    // quảng cáo thật
//    private val bannerAdUnitId = "ca-app-pub-2982099340663822/5212530276"
//    private val interstitialAdUnitId = "ca-app-pub-2982099340663822/4756666488"

    // ✅ THÊM DÒNG NÀY - Bật/tắt quảng cáo để test
    private val adsEnabled = true  // false = ẩn quảng cáo, true = hiển thị quảng cáo

    init {
        // Khởi tạo SDK
        MobileAds.initialize(activity)
        if (adsEnabled) {  // ✅ Chỉ load nếu adsEnabled = true
            loadInterstitial()
        }
        startObservingPremiumStatus()
    }


    private fun startObservingPremiumStatus() {
        CoroutineScope(Dispatchers.Main).launch {
            premiumRepo.isPremium.collectLatest { isPremium ->
                val container = activity.findViewById<ViewGroup>(R.id.adContainer)
                if (isPremium || !adsEnabled) {  // ✅ Thêm điều kiện này
                    hideBanner()
                    container?.visibility = View.GONE
                    interstitialAd = null // Giải phóng interstitial nếu đã load
                } else {
                    showBannerIfNeeded()
                    container?.visibility = View.VISIBLE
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

        val adView = AdView(activity).apply {
            adUnitId = bannerAdUnitId
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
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

                    container.visibility = View.VISIBLE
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

        bannerAdView = AdView(activity).apply {
            adUnitId = bannerAdUnitId
            val adaptiveSize = getAdaptiveAdSize(container)
            setAdSize(adaptiveSize)

            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            container.addView(this)
            loadAd(AdRequest.Builder().build())

            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    container.visibility = if (premiumRepo.isPremium.value) View.GONE else View.VISIBLE
                }
            }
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

        val adView = AdView(activity).apply {
            adUnitId = bannerAdUnitId
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        container.addView(adView)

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
                    container.visibility = View.VISIBLE
                    adView.visibility = View.VISIBLE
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


    fun onDestroy() {
        bannerAdView?.destroy()
        bannerAdView = null // Giải phóng view quảng cáo
        interstitialAd = null
        dialogBannerScopes.forEach { it.cancel() }
        dialogBannerScopes.clear()
        instance = null // Xóa luôn instance để xóa tận gốc reference của Activity cũ
    }

    companion object {
        @Volatile
        private var instance: AdManager? = null
        @JvmStatic
        fun getInstance(activity: Activity): AdManager {
            return instance ?: synchronized(this) {
                instance ?: AdManager(activity).also { instance = it }
            }
        }
    }
}
