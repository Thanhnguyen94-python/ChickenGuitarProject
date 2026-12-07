package app.chickenguitar.android.view.dialog.language;

import java.util.Locale;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;

/**
 * T101 - hop chon ngon ngu cua app (Tieng Viet / English).
 *
 * <p>Doi ngon ngu di qua {@code AppCompatDelegate.setApplicationLocales} - co
 * che per-app locales co san cua AndroidX. KHONG tu che
 * {@code Configuration}/{@code createConfigurationContext}/
 * {@code attachBaseContext}: duong do la duong cu, de vo va kho go.
 *
 * <p>Cung KHONG co {@code SharedPreferences} nao o day. Service
 * {@code AppLocalesMetadataHolderService} khai trong manifest mang
 * {@code autoStoreLocales=true}, nen chinh AppCompat tu nho lua chon giua cac
 * lan mo app, ke ca tren may duoi Android 13. Them mot cho nho thu hai chi de
 * hai cho ay da nhau.
 *
 * <p>Hai muc mang ten viet bang CHINH ngon ngu do ({@code language_name_vi},
 * {@code language_name_en}, co y giong nhau o ca hai tep strings): nguoi dang
 * lac trong mot giao dien minh khong doc duoc van nhan ra dong can chon.
 *
 * <p>BAY da do va BAO cho chu du an (T101): {@code setApplicationLocales} lam
 * Activity bi TAO LAI. Duong khoi phuc bai dang soan trong
 * {@code TGActivity.onCreate} bi chan boi dieu kien
 * {@code savedInstanceState == null}, ma lan tao lai nay co
 * {@code savedInstanceState} khac null - nen man hinh tro ve mot ban nhac
 * TRONG. File khoi phuc tren dia van con (onPause/onDestroy da
 * {@code flushNow()}), nhung chi duoc doc o lan mo app nguoi lanh ke tiep.
 * Chua sua gi o day: cho chu du an quyet.
 */
public class TGLanguageDialogController implements TGDialogController {

	private static final String TAG_VI = "vi";
	private static final String TAG_EN = "en";

	/** Thu tu hien thi. Tieng Viet truoc - day la app Viet. */
	private static final String[] LANGUAGE_TAGS = new String[]{ TAG_VI, TAG_EN };

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext dialogContext) {
		String[] labels = new String[]{
			activity.getString(R.string.language_name_vi),
			activity.getString(R.string.language_name_en),
		};

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.language_dialog_title);
		builder.setSingleChoiceItems(labels, findCheckedIndex(), (dialog, which) -> {
			dialog.dismiss();
			activity.resetDialogState();
			applyLanguage(LANGUAGE_TAGS[which]);
		});
		builder.setOnDismissListener(dialog -> activity.resetDialogState());

		AlertDialog dialog = builder.create();
		dialog.show();

		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}

	/**
	 * Muc nao dang duoc danh dau.
	 *
	 * <p>Danh sach cua AppCompat RONG nghia la "chua ai chon gi, dang theo may" -
	 * luc do lay ngon ngu he thong. Bat ky thu gi khong phai {@code vi} deu roi
	 * vao English, vi app chi co hai ban dich (xem {@code res/xml/locales_config.xml}).
	 */
	private int findCheckedIndex() {
		LocaleListCompat applied = AppCompatDelegate.getApplicationLocales();
		Locale locale = (applied.isEmpty() ? Locale.getDefault() : applied.get(0));
		String language = (locale != null ? locale.getLanguage() : null);

		return (TAG_VI.equals(language) ? 0 : 1);
	}

	private void applyLanguage(String languageTag) {
		AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag));
	}
}
