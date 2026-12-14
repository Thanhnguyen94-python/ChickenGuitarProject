package app.chickenguitar.android.drawer.main;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import android.util.Log;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.AdRequest;
import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;
import java.util.List;
import java.util.Map;
import app.chickenguitar.android.util.constants.Constants;
import app.chickenguitar.android.R;
import app.chickenguitar.android.view.dialog.device.DeviceManagementDialog;
import app.chickenguitar.android.manager.premium.PremiumFeatureManager;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.view.dialog.logout.TGLogoutDialogController;
import app.chickenguitar.android.view.dialog.account.AccountDeletionDialog;
import app.chickenguitar.util.TGContext;

public class TGMainDrawer extends RelativeLayout {

	private static final String ATTRIBUTE_SELECTED_TAB = (TGMainDrawer.class.getName() + "-selectedTab");

	private TGMainDrawerActionHandler actionHandler;
	private TGMainDrawerListAdapter fileListAdapter;
	private TGMainDrawerListAdapter toolsListAdapter;
	private PremiumFeatureManager premiumManager;
	private Animation blinkAnimation;
	private Button upgradeBtn;
	private LinearLayout upgradeContainer, thanksContainer;
	private TextView upgradeDesc, thanksMessage;
	private ListenerRegistration userDocumentListener;
	private AdView drawerBannerAdView;

	public TGMainDrawer(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.actionHandler = new TGMainDrawerActionHandler(this);
		this.fileListAdapter = new TGMainDrawerFileListAdapter(this);
		this.toolsListAdapter = new TGMainDrawerToolsListAdapter(this);
	}

	public TGContext findContext() {
		return TGApplicationUtil.findContext(this);
	}

	public TGActivity findActivity() {
		return (TGActivity) getContext();
	}

	@Override
	public void onFinishInflate() {
		super.onFinishInflate();

		// Khởi tạo views
		upgradeContainer = findViewById(R.id.ll_upgrade_container);
		thanksContainer = findViewById(R.id.ll_thanks_container);
		upgradeBtn = findViewById(R.id.btn_upgrade_premium);
		upgradeDesc = findViewById(R.id.tv_upgrade_desc);
		thanksMessage = findViewById(R.id.tv_thanks_message);

		this.premiumManager = new PremiumFeatureManager(findActivity());
		updateUserInfo();
		setupAccountButtons();
		createTabs();
		fillFileListView();
		setupDrawerBanner();  // Call Ads

	}
	private void setupDrawerBanner() {
		FrameLayout bannerContainer = findViewById(R.id.adContainerDrawer);
		if (bannerContainer == null) return;

		PremiumStatusRepository premiumRepo = PremiumStatusRepository.getInstance(getContext());
		if (!premiumRepo.isPremium().getValue()) {
			AdManager adManager = AdManager.getInstance(findActivity());
			drawerBannerAdView = adManager.createAndLoadBannerAdView(bannerContainer);
			bannerContainer.setVisibility(View.VISIBLE);
		} else {
			bannerContainer.setVisibility(View.GONE);
		}
	}

	/**
	 * ✅ FIX: Cập nhật hiển thị banner quảng cáo trong drawer theo trạng thái premium mới nhất.
	 * Được gọi mỗi khi Firestore snapshot listener phát hiện thay đổi premiumExpiry.
	 */
	private void refreshDrawerBannerVisibility(boolean isPremium) {
		FrameLayout bannerContainer = findViewById(R.id.adContainerDrawer);
		if (bannerContainer == null) return;

		if (isPremium) {
			// Ẩn và huỷ quảng cáo trong drawer
			bannerContainer.setVisibility(View.GONE);
			if (drawerBannerAdView != null) {
				drawerBannerAdView.destroy();
				drawerBannerAdView = null;
			}
			bannerContainer.removeAllViews();
		} else {
			// Chỉ khởi tạo lại banner nếu chưa có
			if (drawerBannerAdView == null) {
				AdManager adManager = AdManager.getInstance(findActivity());
				drawerBannerAdView = adManager.createAndLoadBannerAdView(bannerContainer);
			}
			bannerContainer.setVisibility(View.VISIBLE);
		}
	}

	/**
	 * T122: nap lai TOAN BO phan Tai khoan theo trang thai dang nhap hien tai.
	 *
	 * Vi sao can: {@code setupAccountButtons()} doc
	 * {@code FirebaseAuth.getCurrentUser()} MOT lan trong {@code onFinishInflate}
	 * roi quyet dinh ca giao dien khach/da-dang-nhap (nhan nut {@code btn_logout},
	 * an/hien {@code danger_zone_card}, {@code btn_change_password}). Dang nhap tu
	 * BEN TRONG app khong dung lai Activity ({@code TGActivity} la
	 * {@code singleTask}, {@code LoginActivity} chi {@code startActivity} nen
	 * Activity cu chi duoc dua len truoc qua {@code onNewIntent}), nen ngan keo
	 * khong duoc thoi lai va phan Tai khoan dung o trang thai khach - dang nhap
	 * thanh cong ma van hien "Chua dang nhap.".
	 *
	 * An toan khi goi lai nhieu lan: {@code updateUserInfo()} go listener Firestore
	 * cu truoc khi gan listener moi, va {@code setupAccountButtons()} chi dung
	 * {@code setOnClickListener} (ghi de, khong cong don) cung voi
	 * {@code setVisibility}/{@code setText}.
	 */
	public void refreshAccountSection() {
		// premiumManager duoc tao trong onFinishInflate; neu chua co thi layout
		// cung chua san sang - khong co gi de nap lai.
		if (this.premiumManager == null) {
			return;
		}
		updateUserInfo();
		setupAccountButtons();
	}

	private void updateUserInfo() {
		TextView emailText = findViewById(R.id.user_email_text);
		TextView accountTypeText = findViewById(R.id.account_type_text);
		TextView deviceCountText = findViewById(R.id.device_count_text);

		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user != null) {
			if (emailText != null) emailText.setText(getContext().getString(R.string.drawer_email_prefix) + user.getEmail());
			// Phai dua o loai tai khoan hien lai: nhanh "khach" ben duoi an no di. Neu
			// khong dat lai VISIBLE o day thi sau khi dang xuat roi dang nhap lai TREN
			// CUNG MOT ngan keo, o nay se an vinh vien. Dat lai chu cho ("Loai: Dang
			// tai...") de khong chop lai chu cu truoc khi listener Firestore ban ve.
			if (accountTypeText != null) {
				accountTypeText.setText(getContext().getString(R.string.main_drawer_user_type_loading));
				accountTypeText.setVisibility(View.VISIBLE);
			}
			if (deviceCountText != null) deviceCountText.setVisibility(View.VISIBLE);

			if (userDocumentListener != null) {
				userDocumentListener.remove();
			}
			userDocumentListener = FirebaseFirestore.getInstance().collection("users").document(user.getUid())
					.addSnapshotListener((document, e) -> {
						if (e != null) {
							if (accountTypeText != null) accountTypeText.setText(getContext().getString(R.string.drawer_load_error));
							return;
						}
						if (document != null && document.exists()) {
							displayAccountInfo(document, accountTypeText, deviceCountText);
						}
					});
		} else {
			if (emailText != null) emailText.setText(R.string.main_drawer_guest);
			// Truoc day o nay cung duoc gan "Chua dang nhap." giong het o email ngay
			// ben tren, nen the Tai khoan hien HAI DONG trung nhau (mot thuong, mot
			// dam). Khach khong co loai goi nao de hien - an han o di, dung cach ma
			// deviceCountText ngay ben duoi da dung.
			if (accountTypeText != null) accountTypeText.setVisibility(View.GONE);
			// Khach khong co danh sach thiet bi nao de tai. De nguyen "Devices:
			// Dang tai..." thi dong chu do treo mai mai - trong nhu app bi loi.
			if (deviceCountText != null) deviceCountText.setVisibility(View.GONE);
			if (userDocumentListener != null) {
				userDocumentListener.remove();
				userDocumentListener = null;
			}
		}
	}

	private void displayAccountInfo(DocumentSnapshot document, TextView typeTxt, TextView deviceTxt) {
		if (typeTxt == null || deviceTxt == null) return;

		Timestamp expiry = document.getTimestamp("premiumExpiry");
		String subscriptionType = document.getString("subscriptionType");
		Boolean isPremium = document.getBoolean("isPremium");
		Timestamp now = Timestamp.now();
		boolean hasActiveSubscription = expiry != null && expiry.compareTo(now) > 0;

		// ✅ FIX: Dựa vào subscriptionType field thay vì chỉ dùng daysLeft
		// isPremium được set lúc purchase, không dựa vào tính toán
		boolean isPremiumBool = isPremium != null && isPremium;

		Log.d("TGMainDrawer", "🔹 displayAccountInfo called:");
		Log.d("TGMainDrawer", "   - expiry: " + expiry);
		Log.d("TGMainDrawer", "   - subscriptionType: " + subscriptionType);
		Log.d("TGMainDrawer", "   - isPremium: " + isPremiumBool);
		Log.d("TGMainDrawer", "   - now: " + now);

		// ✅ FIX: Cập nhật PremiumStatusRepository local cache để các module khác (AdManager, SaveLimit)
		// cũng biết trạng thái mới ngay sau khi Firestore snapshot listener bắn
		PremiumStatusRepository.getInstance(getContext()).forceRefresh();

		// ✅ FIX: Cập nhật hiển thị banner quảng cáo trong drawer theo trạng thái premium
		refreshDrawerBannerVisibility(hasActiveSubscription);

		if (hasActiveSubscription) {
			// Subscription chưa hết hạn
			long daysLeft = (expiry.toDate().getTime() - now.toDate().getTime()) / (24 * 60 * 60 * 1000);
			Log.d("TGMainDrawer", "✅ Premium detected: daysLeft=" + daysLeft);

			// ✅ PRIMARY CHECK: Sử dụng subscriptionType field thay vì chỉ so sánh daysLeft
			if (isPremiumBool || (subscriptionType != null && subscriptionType.equals(Constants.SUBSCRIPTION_TYPE_PREMIUM))) {
				// Premium đã mua (không phải trial)
				Log.d("TGMainDrawer", "✅ Showing PREMIUM PURCHASED state (subscriptionType=" + subscriptionType + ")");
				typeTxt.setText(String.format(getContext().getString(R.string.drawer_premium_label), daysLeft));
				typeTxt.setTextColor(0xFFFF9800);
				typeTxt.setShadowLayer(3, 2, 2, 0x80000000);
				// Hiển thị container cảm ơn, thu nhỏ container nâng cấp
				if (upgradeContainer != null) {
					upgradeContainer.setVisibility(View.VISIBLE);
					Log.d("TGMainDrawer", "✅ upgradeContainer visible");
				}
				if (thanksContainer != null) {
					thanksContainer.setVisibility(View.VISIBLE);
					Log.d("TGMainDrawer", "✅ thanksContainer visible");
				}
				if (upgradeBtn != null) {
					// ✅ FIX: Dừng animation khi đã là Premium
					stopBlinkAnimation();
					upgradeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
					upgradeBtn.setPadding(8, 4, 8, 4);
					ViewGroup.LayoutParams params = upgradeBtn.getLayoutParams();
					params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
					upgradeBtn.setLayoutParams(params);
				}
			} else if (daysLeft <= Constants.PREMIUM_TRIAL_DAYS) {
				// Trial period (daysLeft ≤ 7 days)
				Log.d("TGMainDrawer", "⏱️ Showing TRIAL state (daysLeft=" + daysLeft + " <= " + Constants.PREMIUM_TRIAL_DAYS + ")");
				typeTxt.setText(String.format(getContext().getString(R.string.drawer_trial_label), daysLeft));
				typeTxt.setTextColor(0xFF2196F3);
				typeTxt.setShadowLayer(0, 0, 0, 0);
				if (upgradeContainer != null) upgradeContainer.setVisibility(View.VISIBLE);
				if (thanksContainer != null) thanksContainer.setVisibility(View.GONE);
				if (upgradeDesc != null) {
					upgradeDesc.setText(getContext().getString(R.string.drawer_upgrade_desc));
				}
				if (upgradeBtn != null) {
					upgradeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);   // cỡ chữ gốc
					upgradeBtn.setPadding(16, 8, 16, 8);
					startBlinkAnimation();
				}
			} else {
				// Fallback: daysLeft > PREMIUM_TRIAL_DAYS but subscriptionType is not PREMIUM
				// This is a safety check in case subscriptionType is not set correctly
				Log.w("TGMainDrawer", "⚠️ Showing PREMIUM state (fallback daysLeft=" + daysLeft + " > " + Constants.PREMIUM_TRIAL_DAYS + ")");
				typeTxt.setText(String.format(getContext().getString(R.string.drawer_premium_label), daysLeft));
				typeTxt.setTextColor(0xFFFF9800);
				typeTxt.setShadowLayer(3, 2, 2, 0x80000000);
				if (upgradeContainer != null) upgradeContainer.setVisibility(View.VISIBLE);
				if (thanksContainer != null) thanksContainer.setVisibility(View.VISIBLE);
				if (upgradeBtn != null) {
					stopBlinkAnimation();
					upgradeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
					upgradeBtn.setPadding(8, 4, 8, 4);
					ViewGroup.LayoutParams params = upgradeBtn.getLayoutParams();
					params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
					upgradeBtn.setLayoutParams(params);
				}
			}
		} else {
			// Tài khoản thường (không có subscription)
			Log.d("TGMainDrawer", "❌ Showing NORMAL ACCOUNT state (no active subscription)");
			typeTxt.setText(getContext().getString(R.string.drawer_normal_account));
			typeTxt.setTextColor(0xFFF44336);
			typeTxt.setShadowLayer(0, 0, 0, 0);
			if (upgradeContainer != null) upgradeContainer.setVisibility(View.VISIBLE);
			if (thanksContainer != null) thanksContainer.setVisibility(View.GONE);
			if (upgradeDesc != null) {
				upgradeDesc.setText(getContext().getString(R.string.drawer_upgrade_desc));
			}
			if (upgradeBtn != null) {
				startBlinkAnimation();
			}
		}

		Object raw = document.get("devices");
		List<Map<String, Object>> devices = normalizeDevices(raw);
		int count = (devices != null) ? devices.size() : 0;
		deviceTxt.setText(String.format(getContext().getString(R.string.drawer_device_count), count));
	}

	@SuppressWarnings("unchecked")
	private List<Map<String, Object>> normalizeDevices(Object raw) {
		if (raw == null) return null;
		try {
			if (raw instanceof List) {
				return (List<Map<String, Object>>) raw;
			} else if (raw instanceof Map) {
				Map<String, Object> map = (Map<String, Object>) raw;
				List<Map<String, Object>> list = new java.util.ArrayList<>();
				for (Object v : map.values()) {
					if (v instanceof Map) list.add((Map<String, Object>) v);
				}
				return list;
			} else {
				Log.w("TGMainDrawer", "normalizeDevices: unexpected devices type: " + raw.getClass());
				return null;
			}
		} catch (Exception e) {
			Log.w("TGMainDrawer", "normalizeDevices: failed to normalize devices", e);
			return null;
		}
	}

	private void startBlinkAnimation() {
		if (upgradeBtn == null) return;
		blinkAnimation = new AlphaAnimation(1.0f, 0.3f);
		blinkAnimation.setDuration(800);
		blinkAnimation.setInterpolator(new LinearInterpolator());
		blinkAnimation.setRepeatMode(Animation.REVERSE);
		blinkAnimation.setRepeatCount(Animation.INFINITE);
		upgradeBtn.startAnimation(blinkAnimation);
	}

	private void stopBlinkAnimation() {
		if (upgradeBtn != null && blinkAnimation != null) {
			upgradeBtn.clearAnimation();
		}
	}

	private void setupAccountButtons() {
		Button logoutBtn = findViewById(R.id.btn_logout);
		Button manageDevicesBtn = findViewById(R.id.btn_manage_devices);
		Button changePasswordBtn = findViewById(R.id.btn_change_password);
		Button deleteAccountBtn = findViewById(R.id.btn_delete_account);
		View dangerZoneDivider = findViewById(R.id.danger_zone_divider);
		// T120b: tu khi vung nguy hiem nam trong mot THE rieng, phai an CA THE khi
		// la khach. An rieng nut ben trong thi con lai mot khung vien do rong.
		View dangerZoneCard = findViewById(R.id.danger_zone_card);
		View deleteAccountHint = findViewById(R.id.delete_account_hint);

		if (upgradeBtn != null) {
			upgradeBtn.setOnClickListener(v -> premiumManager.launchPremiumUpgrade(this::updateUserInfo));
		}

		// T121: loi vao man Cai dat trong the "Ung dung". Khong can dang nhap -
		// cai dat MIDI va cach luu tap tin la viec cua may, khong phai cua tai khoan.
		Button settingsBtn = findViewById(R.id.btn_settings);
		if (settingsBtn != null) {
			settingsBtn.setOnClickListener(this.actionHandler.createOpenSettingsAction());
		}

		if (manageDevicesBtn != null) {
			// Quan ly thiet bi la viec THAT SU can danh tinh: khong co tai khoan
			// thi khong co danh sach thiet bi nao de hien. Khach bam vao duoc moi
			// dang nhap kem ly do, thay vi mo mot hop thoai rong hoac lam app chet.
			manageDevicesBtn.setOnClickListener(v -> premiumManager.requireSignedInUser((Runnable) () -> {
				DeviceManagementDialog dialog = new DeviceManagementDialog();
				dialog.show(findActivity().getSupportFragmentManager(), "DeviceManagement");
			}));
		}

		// --- ĐOẠN CODE KIỂM TRA VÀ ẨN NÚT ĐỔI MẬT KHẨU ---
		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		boolean isGoogleUser = false;

		if (user != null) {
			// Duyệt qua các phương thức đăng nhập liên kết với tài khoản này
			for (com.google.firebase.auth.UserInfo profile : user.getProviderData()) {
				if (profile.getProviderId().equals(com.google.firebase.auth.GoogleAuthProvider.PROVIDER_ID)) {
					isGoogleUser = true;
					break;
				}
			}
		}

		if (changePasswordBtn != null) {
			if (user == null) {
				// Khach khong co mat khau nao de doi.
				changePasswordBtn.setVisibility(View.GONE);
			} else if (isGoogleUser) {
				// Nếu là tài khoản Google, ẩn hoàn toàn nút này đi để tránh sai logic UX
				changePasswordBtn.setVisibility(View.GONE);
			} else {
				// Ngược lại, hiển thị bình thường và gán sự kiện click (gọi hàm đã tách ở câu trước)
				changePasswordBtn.setVisibility(View.VISIBLE);
				changePasswordBtn.setOnClickListener(v -> requestPasswordReset());
			}
		}

		// T109: duong xoa tai khoan. Ca vung nguy hiem (duong ke + nut + ghi chu)
		// bien mat khi dang la khach: khach khong co tai khoan nao de xoa, nen mot
		// nut do nam day chi lam nguoi ta so. Toan bo phan xac nhan, dang nhap lai
		// va xoa nam trong AccountDeletionDialog - ngan truot chi mo hop thoai.
		if (user == null) {
			if (dangerZoneCard != null) dangerZoneCard.setVisibility(View.GONE);
			if (dangerZoneDivider != null) dangerZoneDivider.setVisibility(View.GONE);
			if (deleteAccountBtn != null) deleteAccountBtn.setVisibility(View.GONE);
			if (deleteAccountHint != null) deleteAccountHint.setVisibility(View.GONE);
		} else {
			if (dangerZoneCard != null) dangerZoneCard.setVisibility(View.VISIBLE);
			if (dangerZoneDivider != null) dangerZoneDivider.setVisibility(View.VISIBLE);
			if (deleteAccountHint != null) deleteAccountHint.setVisibility(View.VISIBLE);
			if (deleteAccountBtn != null) {
				deleteAccountBtn.setVisibility(View.VISIBLE);
				deleteAccountBtn.setOnClickListener(v -> {
					androidx.fragment.app.FragmentManager fm = findActivity().getSupportFragmentManager();
					// Chan mo hai hop cung luc: hai luong xoa chay song song la hai
					// lan goi user.delete(), lan thu hai chac chan that bai va bao
					// loi vo co cho nguoi dung.
					if (fm.findFragmentByTag(AccountDeletionDialog.FRAGMENT_TAG) != null) return;
					new AccountDeletionDialog().show(fm, AccountDeletionDialog.FRAGMENT_TAG);
				});
			}
		}

		if (logoutBtn != null) {
			// T30: khach khong co gi de dang XUAT. Cung mot nut doi nhan thanh
			// "Dang nhap" va dua thang toi man dang nhap - de dang nhap van la
			// mot loi moi nhin thay duoc, khong bi chon mat.
			if (user == null) {
				logoutBtn.setText(R.string.drawer_signin_button);
				logoutBtn.setOnClickListener(v -> findActivity().startActivity(
						new android.content.Intent(findActivity(), app.chickenguitar.android.activity.LoginActivity.class)));
			} else {
				logoutBtn.setText(R.string.drawer_logout_confirm);
				logoutBtn.setOnClickListener(v -> {
					new TGLogoutDialogController().showDialog(findActivity(), null);
				});
			}
		}
	}

	// Hàm mới được tách riêng để xử lý logic đổi mật khẩu
	private void requestPasswordReset() {
		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user == null || user.getEmail() == null) {
			android.widget.Toast.makeText(getContext(), getContext().getString(R.string.main_drawer_guest), android.widget.Toast.LENGTH_SHORT).show();
			return;
		}

		new androidx.appcompat.app.AlertDialog.Builder(getContext())
				.setTitle(getContext().getString(R.string.drawer_password_reset_title))
				// Đã sửa: Dùng đúng string resource dành riêng cho việc đổi mật khẩu
				.setMessage(getContext().getString(R.string.drawer_password_reset_confirm, user.getEmail()))
				.setPositiveButton(getContext().getString(R.string.drawer_password_reset_button_send), (dialog, which) -> {
					FirebaseAuth.getInstance().sendPasswordResetEmail(user.getEmail())
							.addOnSuccessListener(aVoid -> android.widget.Toast.makeText(getContext(), getContext().getString(R.string.drawer_password_reset_success), android.widget.Toast.LENGTH_SHORT).show())
							.addOnFailureListener(e -> android.widget.Toast.makeText(getContext(), getContext().getString(R.string.drawer_password_reset_failed, e.getMessage()), Toast.LENGTH_SHORT).show());
				})
				.setNegativeButton(android.R.string.cancel, null)
				.show();
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		this.attachListeners();
		this.updateUserInfo();
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		this.detachListeners();
		if (this.userDocumentListener != null) {
			this.userDocumentListener.remove();
			this.userDocumentListener = null;
		}
		// TỐI ƯU THÊM: Hủy view quảng cáo riêng của drawer khi view bị tháo khỏi màn hình
		if (this.drawerBannerAdView != null) {
			this.drawerBannerAdView.destroy();
			this.drawerBannerAdView = null;
		}
	}

	public void createTabs() {
		Object selectedTab = this.findContext().getAttribute(ATTRIBUTE_SELECTED_TAB);
		TabLayout tabLayout = (TabLayout) findViewById(R.id.main_drawer_tabHost);
		this.createTabSelectionListener(tabLayout);
		this.createTab(tabLayout, R.id.main_drawer_file_tab, this.findActivity().getString(R.string.main_drawer_file), selectedTab);
		this.createTab(tabLayout, R.id.main_drawer_tools_tab, this.findActivity().getString(R.string.main_drawer_user_management), selectedTab);
	}

	public void createTab(TabLayout tabLayout, int layoutId, String indicator, Object selectedTab) {
		TabLayout.Tab tab = tabLayout.newTab();
		tab.setTag(layoutId);
		tab.setText(indicator);
		tabLayout.addTab(tab);
		if(selectedTab != null && selectedTab.equals(layoutId)) {
			tab.select();
		}
	}

	public void createTabSelectionListener(TabLayout tabLayout) {
		tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
			public void onTabSelected(TabLayout.Tab tab) { onTabSelectionUpdate(tab, true); }
			public void onTabUnselected(TabLayout.Tab tab){ onTabSelectionUpdate(tab, false); }
			public void onTabReselected(TabLayout.Tab tab){}
		});
	}

	public void onTabSelectionUpdate(TabLayout.Tab tab, Boolean selected) {
		Object tag = tab.getTag();
		if(tag != null) {
			findViewById((Integer) tag).setVisibility(selected ? View.VISIBLE : View.GONE);
		}
		if(selected) {
			this.findContext().setAttribute(ATTRIBUTE_SELECTED_TAB, tag);
		}
	}
	public void fillFileListView() {
		this.fillListView(R.id.main_drawer_file_items, this.fileListAdapter);
	}

	public void fillListView(int id, TGMainDrawerListAdapter adapter) {
		ListView listView = (ListView) findViewById(id);
		listView.setAdapter(adapter);
	}

	public void attachListeners() {
		this.fileListAdapter.attachListeners();
		this.toolsListAdapter.attachListeners();
	}

	public void detachListeners() {
		this.fileListAdapter.detachListeners();
		this.toolsListAdapter.detachListeners();
	}

	public TGMainDrawerActionHandler getActionHandler() {
		return actionHandler;
	}
}
