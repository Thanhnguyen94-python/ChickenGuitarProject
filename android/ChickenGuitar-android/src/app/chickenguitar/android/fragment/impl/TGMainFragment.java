package app.chickenguitar.android.fragment.impl;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;

import app.chickenguitar.android.R;
import app.chickenguitar.android.fragment.TGCachedFragment;
import app.chickenguitar.android.menu.controller.impl.fragment.TGMainMenu;

public class TGMainFragment extends TGCachedFragment {

	public TGMainFragment() {
		super(R.layout.view_main);
	}

	@Override
	public void onPostCreate(Bundle savedInstanceState) {
		this.attachInstance();
		this.createActionBar(true, false, R.string.app_name);

		// Dat lai TEN BAI ngay sau khi dat tieu de.
		//
		// createActionBar o tren vua ghi "ChickenGuitar" (R.string.app_name) len
		// thanh tieu de. Luc moi mo app dieu do khong ai thay, vi onResume cua
		// TGActivity goi updateSongTitle() ngay sau do. Nhung khi QUAY VE day tu
		// mot trang khac (Cai dat, Nhac cu, trinh chon tep) thi Activity khong he
		// roi trang thai resumed, nen onResume KHONG chay lai - thanh tieu de
		// treo o chu "ChickenGuitar" thay vi ten ban nhac dang mo, cho den khi co
		// mot lan ve lai ban nhac bat ky (updateCache) tinh co sua no.
		//
		// updateSongTitle() tu doc ten tu TGDocumentManager, va tu lo truong hop
		// chua co bai, nen goi o day la an toan ca luc khoi dong.
		this.findActivity().updateSongTitle();
	}

	@Override
	public void onPostCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
		TGMainMenu.getInstance(this.findContext()).inflate(menu, menuInflater);
	}

	public View findChildViewById(int id) {
		if( this.getView() != null ) {
			return this.getView().findViewById(id);
		}
		return null;
	}

	public View getTopView() {
		return this.findChildViewById(R.id.main_top);
	}

	public View getBottomView() {
		return this.findChildViewById(R.id.main_bottom);
	}

	public View getLeftView() {
		return this.findChildViewById(R.id.main_left);
	}

	public View getRightView() {
		return this.findChildViewById(R.id.main_right);
	}

	public View getBodyView() {
		return this.findChildViewById(R.id.main_body);
	}

	public void attachInstance() {
		TGMainFragmentController.getInstance(this.findContext()).attachInstance(this);
	}
}
