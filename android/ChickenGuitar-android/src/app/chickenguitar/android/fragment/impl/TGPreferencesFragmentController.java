package app.chickenguitar.android.fragment.impl;

import app.chickenguitar.android.fragment.TGFragmentController;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGPreferencesFragmentController implements TGFragmentController<TGPreferencesFragment> {

	@Override
	public TGPreferencesFragment getFragment() {
		return new TGPreferencesFragment();
	}

	/**
	 * T121: PHAI di qua getInstance, dung bao gio `new` o cho goi.
	 *
	 * TGNavigationManager nho duong di bang mot danh sach TGNavigationFragment, va
	 * TGNavigationFragment.equals() so sanh bang hashCode cua CONTROLLER. Moi lan
	 * `new` ra mot controller moi la mot muc moi trong danh sach do: mo Cai dat ba
	 * lan thi phai bam Back ba lan moi ve duoc ban nhac. Mot the duy nhat cho ca
	 * phien thi mo bao nhieu lan cung chi mot muc.
	 */
	public static TGPreferencesFragmentController getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGPreferencesFragmentController.class.getName(), new TGSingletonFactory<TGPreferencesFragmentController>() {
			public TGPreferencesFragmentController createInstance(TGContext context) {
				return new TGPreferencesFragmentController();
			}
		});
	}
}
