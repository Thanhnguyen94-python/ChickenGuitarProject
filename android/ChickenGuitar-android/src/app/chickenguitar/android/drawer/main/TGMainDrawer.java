package app.chickenguitar.android.drawer.main;

import android.app.AlertDialog;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ListView;
import android.widget.RelativeLayout;

import com.google.android.material.tabs.TabLayout;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.util.TGContext;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import android.content.Intent;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Date;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import app.chickenguitar.android.activity.LoginActivity;
import app.chickenguitar.android.activity.DeviceManagementDialog;
import app.chickenguitar.android.activity.PremiumFeatureManager;

public class TGMainDrawer extends RelativeLayout {

	private static final String ATTRIBUTE_SELECTED_TAB = (TGMainDrawer.class.getName() + "-selectedTab");

	private TGMainDrawerActionHandler actionHandler;
	private TGMainDrawerListAdapter fileListAdapter;
	private TGMainDrawerListAdapter trackListAdapter;
	private TGMainDrawerListAdapter toolsListAdapter;
	private PremiumFeatureManager premiumManager;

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

	public void onFinishInflate() {
		super.onFinishInflate();
		this.premiumManager = new PremiumFeatureManager(findActivity());
		updateUserInfo();
		setupAccountButtons();
		this.createTabs();
		this.fillFileListView();
		this.fillTrackListView();
		this.addActionListeners();
	}

	private void updateUserInfo() {
		TextView emailText = findViewById(R.id.user_email_text);
		TextView accountTypeText = findViewById(R.id.account_type_text);
		TextView deviceCountText = findViewById(R.id.device_count_text);

		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user != null) {
			if (emailText != null) emailText.setText("Email: " + user.getEmail());

			// Lấy dữ liệu từ Firestore
			FirebaseFirestore.getInstance().collection("users").document(user.getUid())
					.get()
					.addOnSuccessListener(document -> {
						if (document.exists()) {
							displayAccountInfo(document, accountTypeText, deviceCountText);
						}
					});
		} else {
			if (emailText != null) emailText.setText(R.string.main_drawer_guest);
		}
	}

	private void displayAccountInfo(DocumentSnapshot document, TextView typeTxt, TextView deviceTxt) {
		if (typeTxt == null || deviceTxt == null) return;

		ImageView chickenMascot = findViewById(R.id.chicken_mascot_image);

		// 1. Loại tài khoản và thời gian dùng thử
		Boolean isPremium = document.getBoolean("isPremium");
		if (isPremium != null && isPremium) {
			typeTxt.setText(R.string.main_drawer_user_type);
			typeTxt.setTextColor(0xFFFF9800); // Màu Cam (Orange)
			// Tạo hiệu ứng chữ nổi bằng shadow
			typeTxt.setShadowLayer(3, 2, 2, 0x80000000);

			// Hiển thị linh vật chú gà cho khách hàng tri ân
			if (chickenMascot != null) {
				chickenMascot.setVisibility(View.VISIBLE);
			}
		} else {
			// Reset hiệu ứng cho tài khoản thường
			typeTxt.setShadowLayer(0, 0, 0, 0);
			if (chickenMascot != null) {
				chickenMascot.setVisibility(View.GONE);
			}

			Date startDate = document.getDate("startDate");
			if (startDate != null) {
				Calendar cal = Calendar.getInstance();
				cal.setTime(startDate);
				cal.add(Calendar.DAY_OF_YEAR, 30);
				long diff = cal.getTimeInMillis() - System.currentTimeMillis();
				long days = diff / (24 * 60 * 60 * 1000);

				if (days > 0) {
					String message = this.findActivity().getString(R.string.trial_status_active, days);
					typeTxt.setText(message);
					typeTxt.setTextColor(0xFF2196F3); // Blue
				} else {
					typeTxt.setText(R.string.main_drawer_user_type_trial);
					typeTxt.setTextColor(0xFFF44336); // Màu đỏ
				}
			} else {
				typeTxt.setText(R.string.main_drawer_user_type_free);
			}
		}

		// 2. Số lượng thiết bị
		List<Map<String, Object>> devices = (List<Map<String, Object>>) document.get("devices");
		int count = (devices != null) ? devices.size() : 0;
		deviceTxt.setText("Divices: " + count + " / 2");
	}

	private void setupAccountButtons() {
		Button logoutBtn = findViewById(R.id.btn_logout);
		Button manageDevicesBtn = findViewById(R.id.btn_manage_devices);

		if (logoutBtn != null) {
			logoutBtn.setOnClickListener(v -> {
				FirebaseAuth.getInstance().signOut();
				Intent intent = new Intent(getContext(), LoginActivity.class);
				intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
				getContext().startActivity(intent);
			});
		}

		if (manageDevicesBtn != null) {
			manageDevicesBtn.setOnClickListener(v -> {
				DeviceManagementDialog dialog = new DeviceManagementDialog();
				dialog.show(findActivity().getSupportFragmentManager(), "DeviceManagement");
			});
		}
	}

	protected void onAttachedToWindow() {
		super.onAttachedToWindow();

		this.attachListeners();
	}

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

		if( selectedTab != null && selectedTab.equals(layoutId)) {
			tab.select();
		}
	}

	public void createTabSelectionListener(TabLayout tabLayout) {
		tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
			public void onTabSelected(TabLayout.Tab tab) {
				onTabSelectionUpdate(tab, true);
			}

			public void onTabUnselected(TabLayout.Tab tab){
				onTabSelectionUpdate(tab, false);
			}

			public void onTabReselected(TabLayout.Tab tab){
			}
		});
	}

	public void onTabSelectionUpdate(TabLayout.Tab tab, Boolean selected) {
		Object tag = tab.getTag();
		if( tag != null ) {
			findViewById((Integer) tag).setVisibility(selected ? View.VISIBLE : View.GONE);
		}
		if( selected ) {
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
