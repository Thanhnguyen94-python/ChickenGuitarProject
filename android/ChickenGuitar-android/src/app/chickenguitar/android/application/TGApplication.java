package app.chickenguitar.android.application;

import android.content.Context;
import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;
import com.google.android.gms.ads.MobileAds;
import app.chickenguitar.android.manager.billing.RevenueCatManager;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;

public class TGApplication extends MultiDexApplication {

	public TGApplication() {
		super();
	}

	@Override
	public void onCreate() {
		super.onCreate();
		// Khởi tạo AdMob SDK
		MobileAds.initialize(this);
		// Khởi tạo RevenueCat SDK cho quản lý đăng ký
		RevenueCatManager.initialize(this);
		// Khởi tạo premium cache (sẽ tự động load cache và lắng nghe)
		PremiumStatusRepository.getInstance(this);
	}

	@Override
	protected void attachBaseContext(Context base) {
		super.attachBaseContext(base);
		MultiDex.install(this);
	}
}