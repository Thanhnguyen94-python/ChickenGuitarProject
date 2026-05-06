package app.chickenguitar.android.drawer.main;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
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

import java.util.List;
import java.util.Map;
import app.chickenguitar.android.activity.Constants;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.DeviceManagementDialog;
import app.chickenguitar.android.activity.LoginActivity;
import app.chickenguitar.android.activity.PremiumFeatureManager;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.util.TGContext;

public class TGMainDrawer extends RelativeLayout {

	private static final String ATTRIBUTE_SELECTED_TAB = (TGMainDrawer.class.getName() + "-selectedTab");

	private TGMainDrawerActionHandler actionHandler;
	private TGMainDrawerListAdapter fileListAdapter;
	private TGMainDrawerListAdapter trackListAdapter;
	private TGMainDrawerListAdapter toolsListAdapter;
	private PremiumFeatureManager premiumManager;
	private Animation blinkAnimation;
	private Button upgradeBtn;
	private LinearLayout upgradeContainer, thanksContainer;
	private TextView upgradeDesc, thanksMessage;

	public TGMainDrawer(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.actionHandler = new TGMainDrawerActionHandler(this);
		this.fileListAdapter = new TGMainDrawerFileListAdapter(this);
		this.trackListAdapter = new TGMainDrawerTrackListAdapter(this);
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
		fillTrackListView();
		addActionListeners();
	}

	private void updateUserInfo() {
		TextView emailText = findViewById(R.id.user_email_text);
		TextView accountTypeText = findViewById(R.id.account_type_text);
		TextView deviceCountText = findViewById(R.id.device_count_text);

		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user != null) {
			if (emailText != null) emailText.setText(getContext().getString(R.string.drawer_email_prefix) + user.getEmail());

			FirebaseFirestore.getInstance().collection("users").document(user.getUid())
					.get()
					.addOnSuccessListener(document -> {
						if (document.exists()) {
							displayAccountInfo(document, accountTypeText, deviceCountText);
						}
					})
					.addOnFailureListener(e -> {
						if (accountTypeText != null) accountTypeText.setText(getContext().getString(R.string.drawer_load_error));
					});
		} else {
			if (emailText != null) emailText.setText(R.string.main_drawer_guest);
			if (accountTypeText != null) accountTypeText.setText("Chưa đăng nhập");
		}
	}

	private void displayAccountInfo(DocumentSnapshot document, TextView typeTxt, TextView deviceTxt) {
		if (typeTxt == null || deviceTxt == null) return;

		Timestamp expiry = document.getTimestamp("premiumExpiry");
		Timestamp now = Timestamp.now();
		boolean isPremium = (expiry != null && expiry.compareTo(now) > 0);

		if (isPremium) {
			long daysLeft = (expiry.toDate().getTime() - now.toDate().getTime()) / (24 * 60 * 60 * 1000);
			if (daysLeft > Constants.PREMIUM_TRIAL_DAYS) { // Premium đã mua
				typeTxt.setText(String.format(getContext().getString(R.string.drawer_premium_label), daysLeft));
				typeTxt.setTextColor(0xFFFF9800);
				typeTxt.setShadowLayer(3, 2, 2, 0x80000000);
				// Hiển thị container cảm ơn, thu nhỏ container nâng cấp
				if (upgradeContainer != null) upgradeContainer.setVisibility(View.VISIBLE);
				if (thanksContainer != null) {
					thanksContainer.setVisibility(View.VISIBLE);
				}
				if (upgradeBtn != null) {
					upgradeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
					upgradeBtn.setPadding(8, 4, 8, 4);
					ViewGroup.LayoutParams params = upgradeBtn.getLayoutParams();
					params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
					upgradeBtn.setLayoutParams(params);
				}
			} else { // Dùng thử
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
			}
		} else {
			// Tài khoản thường
			typeTxt.setText("Tài khoản thường");
			typeTxt.setTextColor(0xFFF44336);
			typeTxt.setShadowLayer(0, 0, 0, 0);
			if (upgradeContainer != null) upgradeContainer.setVisibility(View.VISIBLE);
			if (thanksContainer != null) thanksContainer.setVisibility(View.GONE);
			if (upgradeDesc != null) {
				upgradeDesc.setText(getContext().getString(R.string.drawer_upgrade_desc));
			}
			if (upgradeBtn != null) startBlinkAnimation();
		}

		List<Map<String, Object>> devices = (List<Map<String, Object>>) document.get("devices");
		int count = (devices != null) ? devices.size() : 0;
		deviceTxt.setText(String.format(getContext().getString(R.string.drawer_device_count), count));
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
		if (upgradeBtn != null) {
			upgradeBtn.setOnClickListener(v -> premiumManager.launchPremiumUpgrade());
		}
		if (manageDevicesBtn != null) {
			manageDevicesBtn.setOnClickListener(v -> {
				DeviceManagementDialog dialog = new DeviceManagementDialog();
				dialog.show(findActivity().getSupportFragmentManager(), "DeviceManagement");
			});
		}
		if (logoutBtn != null) {
			logoutBtn.setOnClickListener(v -> {
				new AlertDialog.Builder(getContext(), R.style.MyCustomAlertDialogTheme)
						.setTitle(getContext().getString(R.string.drawer_logout_title))
						.setMessage(getContext().getString(R.string.drawer_logout_message))
						.setPositiveButton(getContext().getString(R.string.drawer_logout_confirm), (dialog, which) -> {
							FirebaseAuth.getInstance().signOut();
							Intent intent = new Intent(getContext(), LoginActivity.class);
							intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
							getContext().startActivity(intent);
						})
						.setNegativeButton(getContext().getString(R.string.drawer_logout_cancel), null)
						.show();
			});
		}
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		this.attachListeners();
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		this.detachListeners();
	}

	public void createTabs() {
		Object selectedTab = this.findContext().getAttribute(ATTRIBUTE_SELECTED_TAB);
		TabLayout tabLayout = (TabLayout) findViewById(R.id.main_drawer_tabHost);
		this.createTabSelectionListener(tabLayout);
		this.createTab(tabLayout, R.id.main_drawer_file_tab, this.findActivity().getString(R.string.main_drawer_file), selectedTab);
		this.createTab(tabLayout, R.id.main_drawer_track_tab, this.findActivity().getString(R.string.main_drawer_tracks), selectedTab);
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

	public void addActionListeners() {
		this.findViewById(R.id.main_drawer_track_add_button).setOnClickListener(this.getActionHandler().createAddTrackAction());
	}

	public void fillFileListView() {
		this.fillListView(R.id.main_drawer_file_items, this.fileListAdapter);
	}

	public void fillTrackListView() {
		this.fillListView(R.id.main_drawer_track_items, this.trackListAdapter);
	}

	public void fillListView(int id, TGMainDrawerListAdapter adapter) {
		ListView listView = (ListView) findViewById(id);
		listView.setAdapter(adapter);
	}

	public void attachListeners() {
		this.fileListAdapter.attachListeners();
		this.trackListAdapter.attachListeners();
		this.toolsListAdapter.attachListeners();
	}

	public void detachListeners() {
		this.fileListAdapter.detachListeners();
		this.trackListAdapter.detachListeners();
		this.toolsListAdapter.detachListeners();
	}

	public TGMainDrawerActionHandler getActionHandler() {
		return actionHandler;
	}
}
