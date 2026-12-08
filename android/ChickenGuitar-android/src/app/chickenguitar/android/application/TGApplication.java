package app.chickenguitar.android.application;

import android.content.Context;
import android.util.Log;
import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;
import com.google.android.gms.ads.MobileAds;
import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.android.manager.billing.RevenueCatManager;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;

public class TGApplication extends MultiDexApplication {

	/**
	 * Context cua ca ung dung, dat ngay trong attachBaseContext nen co san
	 * TRUOC moi Activity, moi singleton va moi lenh.
	 *
	 * Vi sao can (T45a): TGSongViewStyles doc mau to nhac tu colors.xml de to
	 * nhac tu doi theo che do sang/toi, nhung no duoc dung trong ham dung cua
	 * singleton TGSongViewController - cho do khong co Activity nao chac chan
	 * dang song. Resources cua application context van phan anh dung cau hinh
	 * hien hanh (ke ca uiMode) nen doc o day la dung.
	 */
	private static Context appContext;

	/** Context cua ca ung dung. Chi null neu TGApplication chua duoc tao. */
	public static Context getAppContext() {
		return appContext;
	}

	public TGApplication() {
		super();
	}

	@Override
	public void onCreate() {
		super.onCreate();
		// Khoi tao AdMob SDK - CHI khi quang cao duoc phep chay.
		//
		// Dieu kien hoi AdManager.areAdsPossible() chu khong tu xet lai, de chi
		// co MOT nguon chan ly: doi ADS_MASTER_ENABLED trong AdManager la ca
		// day nay va AdManager cung bat/tat.
		//
		// Vi sao PHAI bo qua khi quang cao tat: SDK khong khoi tao thi khong doc
		// va khong gui ma quang cao thiet bi, nen loi khai An toan du lieu va
		// trang chinh sach rieng tu moi khop su that. Ngoai ra khi dang xay dung
		// tinh nang thi khong bi WebView quang cao nap nen.
		if (AdManager.areAdsPossible(this)) {
			MobileAds.initialize(this);
		} else {
			Log.i("TGApplication", "Quang cao DA TAT: bo qua MobileAds.initialize()");
		}
		// Khởi tạo RevenueCat SDK cho quản lý đăng ký
		RevenueCatManager.initialize(this);
		// Khởi tạo premium cache (sẽ tự động load cache và lắng nghe)
		PremiumStatusRepository.getInstance(this);
	}

	@Override
	protected void attachBaseContext(Context base) {
		super.attachBaseContext(base);
		// `base` chu khong phai getApplicationContext(): trong attachBaseContext
		// thi getApplicationContext() con co the tra null.
		appContext = base;
		MultiDex.install(this);
	}
}