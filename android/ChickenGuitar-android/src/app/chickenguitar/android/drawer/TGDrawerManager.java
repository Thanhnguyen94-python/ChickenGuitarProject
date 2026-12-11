package app.chickenguitar.android.drawer;

import android.content.res.Configuration;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import app.chickenguitar.action.TGActionManager;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.fragment.TGFragmentController;
import app.chickenguitar.android.drawer.main.TGMainDrawer;
import app.chickenguitar.android.navigation.TGNavigationFragment;
import app.chickenguitar.android.view.layout.TGSingleFragmentLayout;
import app.chickenguitar.util.TGContext;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.drawerlayout.widget.DrawerLayout;

/**
 * Ngan keo ben trai. CHI mo duoc bang icon goc tren trai - KHONG mo bang vuot mep.
 *
 * <h3>Vi sao tat vuot mep (T24b)</h3>
 * Dai ~35px sat mep trai man hinh la cho {@code DrawerLayout} rinh cu vuot de mo
 * ngan keo. Vong chon not (T23) dat duoc o mep TRAI - va khi o do, cham vao mau
 * handle cua vong lai MO NGAN KEO thay vi mo vong. Vung loai tru cu chi he thong
 * khong chan duoc chuyen nay, vi ke an mat cu cham la chinh app chu khong phai he
 * dieu hanh. Nguoi thuan tay trai mat han duong vao vong chon not. Ngan keo da co
 * nut nhin thay duoc o goc tren trai, nen dai mep do danh cho viec soan nhac thi
 * loi hon nhieu.
 *
 * <h3>Cach tat: dao khoa theo trang thai, khong di chan cu cham</h3>
 * Dang DONG -> {@code LOCK_MODE_LOCKED_CLOSED}: khong cu vuot nao mo duoc no.
 * Dang MO   -> {@code LOCK_MODE_UNLOCKED}: vuot de dong va cham ra ngoai de dong
 * van chay y nhu truoc. Dong khong phai la thu an mat dai mep, nen giu nguyen.
 *
 * <p>BAY: {@code ActionBarDrawerToggle.toggle()} TU CHOI mo khi khoa dang la
 * LOCKED_CLOSED. Nen cu cham icon khong duoc uy quyen cho no nua, phai tu mo
 * (mo khoa roi {@code openDrawer}) - xem {@link #onOptionsItemSelected}.
 */
public class TGDrawerManager {

	private TGActivity activity;
	private TGDrawerViewBuilder drawerBuilder;
	private ViewGroup drawerView;
	private DrawerLayout drawerLayout;
	private ActionBarDrawerToggle drawerToggle;
	private boolean open;

	public TGDrawerManager(TGActivity activity) {
		this.activity = activity;
	}

	public void initialize() {
		this.drawerView = (ViewGroup) this.activity.findViewById(R.id.left_drawer);

		this.drawerLayout = (DrawerLayout) this.activity.findViewById(R.id.root_layout);
		this.drawerToggle = new ActionBarDrawerToggle(this.activity, this.drawerLayout, R.string.app_name, R.string.app_name) {
			public void onDrawerClosed(View view) {
				// Dong roi thi khoa lai ngay: tu day den lan cham icon sau, dai
				// mep trai thuoc ve ban nhac/vong chon not.
				TGDrawerManager.this.lockEdgeSwipe();
				TGDrawerManager.this.onVisibilityChanged();
			}

			public void onDrawerOpened(View drawerView) {
				// Dang mo thi tra lai moi cu chi: vuot sang trai de dong, cham ra
				// ngoai de dong. Luc nay khong con dai mep nao de ma an mat.
				TGDrawerManager.this.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
				// T122: moi lan MO ngan keo thi nap lai phan Tai khoan. Day la cua
				// bao phu MOI duong lam doi trang thai dang nhap khi Activity con
				// song (dang nhap tu trong app khong dung lai Activity vi
				// TGActivity la singleTask).
				TGDrawerManager.this.refreshAccountSection();
				TGDrawerManager.this.onVisibilityChanged();
			}
		};
		this.drawerLayout.addDrawerListener(this.drawerToggle);
		this.lockEdgeSwipe();

		this.appendListeners();
	}

	public void appendListeners() {
		TGDrawerEventListener drawerListener = new TGDrawerEventListener(this);
		TGDrawerActionInterceptor drawerInterceptor = new TGDrawerActionInterceptor(this);

		TGActionManager tgActionManager = TGActionManager.getInstance(this.findContext());
		tgActionManager.addPostExecutionListener(drawerListener);
		tgActionManager.addInterceptor(drawerInterceptor);

		this.activity.getNavigationManager().addNavigationListener(drawerListener);
	}

	public void syncState() {
		this.drawerToggle.syncState();
	}

	public void closeDrawer() {
		this.drawerLayout.closeDrawer(this.drawerView);
	}

	public void onConfigurationChanged(Configuration configuration) {
		this.drawerToggle.onConfigurationChanged(configuration);
	}

	/**
	 * Cham icon goc tren trai. Day la duong DUY NHAT con lai de mo ngan keo.
	 *
	 * <p>Khong goi {@code drawerToggle.onOptionsItemSelected} nua: ham do kiem tra
	 * khoa truoc khi mo va se tu choi vi ngan keo dang bi khoa dong (xem phan dau
	 * lop nay). Phai tu mo khoa roi mo.
	 */
	public boolean onOptionsItemSelected(MenuItem item) {
		if( item.getItemId() == android.R.id.home ) {
			if (this.drawerToggle.isDrawerIndicatorEnabled()) {
				if( this.drawerLayout.isDrawerVisible(this.drawerView) ) {
					this.closeDrawer();
				} else {
					this.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
					this.drawerLayout.openDrawer(this.drawerView);
				}
				return true;
			}
			return this.activity.getNavigationManager().callOpenPreviousFragment();
		}
		return false;
	}

	/**
	 * Khoa ngan keo o trang thai dong. Cham icon van mo duoc - duong do khong di
	 * qua {@code DrawerLayout} ma qua {@link #onOptionsItemSelected}.
	 */
	private void lockEdgeSwipe() {
		if( this.drawerLayout != null ) {
			this.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
		}
	}

	public void onOpenFragment(TGFragmentController<?> controller) {
		if( this.drawerView.getChildCount() > 0 ) {
			this.drawerView.removeAllViews();
		}
		if( this.drawerBuilder != null ) {
			this.drawerBuilder.onOpenFragment(controller, this.drawerView);
		}

		boolean available = (this.drawerView.getChildCount() > 0);
		this.drawerToggle.setDrawerIndicatorEnabled(available);
		// Du co ngan keo hay khong, khoa van la LOCKED_CLOSED: khac nhau o cho co
		// hien icon hay khong, vi icon moi la duong mo.
		this.lockEdgeSwipe();
	}

	/**
	 * T59 - thoi lai ngan keo de no lay bo mau cua che do moi.
	 *
	 * `view_main_drawer.xml` dung `?attr/colorOnSurface` va mot loat style cua
	 * theme, ma mau trong XML chi duoc tra MOT lan luc thoi layout. Activity
	 * khong bi dung lai khi doi che do sang/toi (`configChanges` co `uiMode`),
	 * nen ngan keo da thoi tu luc mo app se giu nguyen mau cu - mo ra la thay
	 * mot tam go sang nam trong mot app dang o che do toi.
	 *
	 * Thoi lai duoc vi `TGMainDrawer` la mot View tu dung lai noi dung cua minh
	 * trong `onFinishInflate`, va day dung la duong {@link #onOpenFragment} da
	 * chay moi lan doi trang - khong co trang thai nao song ngoai no.
	 */
	public void reloadThemeColors() {
		if( this.drawerView == null ) {
			return;
		}
		TGNavigationFragment current = this.activity.getNavigationManager().getCurrentFragment();
		if( current != null ) {
			this.onOpenFragment(current.getController());
		}
	}

	/**
	 * T122: nap lai phan Tai khoan cua ngan keo chinh, neu dang co ngan keo chinh.
	 *
	 * {@code R.id.left_drawer} la mot {@code FrameLayout} TAM CHUA, khong phai
	 * {@link TGMainDrawer}: noi dung ngan keo ({@code view_main_drawer}, goc la
	 * {@code TGMainDrawer}) duoc thoi vao lam CON cua tam do trong
	 * {@link TGSingleFragmentLayout#onOpenFragment}. Nen phai duyet con, khong
	 * duoc ep kieu chinh cai tam.
	 *
	 * Khong lam gi khi dang o trang khong co ngan keo chinh (Cai dat, Nhac cu...).
	 */
	public void refreshAccountSection() {
		if( this.drawerView == null ) {
			return;
		}
		for( int i = 0 ; i < this.drawerView.getChildCount() ; i ++ ) {
			View child = this.drawerView.getChildAt(i);
			if( child instanceof TGMainDrawer ) {
				((TGMainDrawer) child).refreshAccountSection();
			}
		}
	}

	public void onVisibilityChanged() {
		this.open = this.drawerLayout.isDrawerOpen(this.drawerView);

		if( this.open ) {
			this.activity.updateCache(true);
		}
	}

	public void setDrawerBuilder(TGDrawerViewBuilder drawerBuilder) {
		this.drawerBuilder = drawerBuilder;
	}

	public TGContext findContext() {
		return this.activity.findContext();
	}

	public boolean isOpen() {
		return open;
	}
}
