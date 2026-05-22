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

class AdManager private constructor(private val activity: Activity) {
    private var bannerAdView: AdView? = null
    private var interstitialAd: InterstitialAd? = null
    private val premiumRepo = PremiumStatusRepository.getInstance(activity)

    // Test Ad Unit IDs
    private val bannerAdUnitId = "ca-app-pub-3940256099942544/6300978111"
    private val interstitialAdUnitId = "ca-app-pub-3940256099942544/1033173712"

    init {
        // Khởi tạo SDK
        MobileAds.initialize(activity)
        loadInterstitial()
        startObservingPremiumStatus()
    }

    private fun startObservingPremiumStatus() {
        CoroutineScope(Dispatchers.Main).launch {
            premiumRepo.isPremium.collectLatest { isPremium ->
                val container = activity.findViewById<ViewGroup>(R.id.adContainer)
                if (isPremium) {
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

    fun loadBanner(container: ViewGroup) {
        // QUAN TRỌNG: Nếu là Premium thì không làm gì cả và ẩn container
        if (premiumRepo.isPremium.value) {
            container.visibility = View.GONE
            return
        }

        if (bannerAdView != null) return

        bannerAdView = AdView(activity).apply {
            adUnitId = bannerAdUnitId
            setAdSize(AdSize.BANNER)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            container.addView(this)
            loadAd(AdRequest.Builder().build())

            // Lắng nghe trạng thái để ẩn/hiện container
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
    fun createBannerAdView(): AdView {
        return AdView(activity).apply {
            adUnitId = bannerAdUnitId
            setAdSize(AdSize.BANNER)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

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
        if (premiumRepo.isPremium.value) {
            onDismissed?.invoke()
            return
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
    // Overload dành cho Java (Runnable) – đặt riêng, không lồng
    fun showInterstitialIfAvailable(activity: Activity, onDismissed: Runnable?) {
        showInterstitialIfAvailable(activity) {
            onDismissed?.run()
        }
    }

    fun onDestroy() {
        bannerAdView?.destroy()
        interstitialAd = null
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
