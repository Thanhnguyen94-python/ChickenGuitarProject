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
 * <p>BAY DA SUA (T101 viec A): {@code setApplicationLocales} lam Activity bi
 * TAO LAI, va {@code TGContext} (keo theo {@code TGDocumentManager}) la cua
 * tung the hien Activity - nen ban nhac trong bo nho mat. Truoc khi sua, duong
 * khoi phuc trong {@code TGActivity.onCreate} con bi chan boi
 * {@code savedInstanceState == null} (lan tao lai nay CO savedInstanceState),
 * nen nguoi dung nhan mot to nhac TRANG; neu ho go lai thi cu go do ghi de
 * {@code session.cg} va bai cu mat han. Da do tren may that.
 *
 * <p>Nay {@link TGActivity#prepareLanguageChange()} duoc goi NGAY TRUOC khi doi
 * ngon ngu: no ep ghi ban nhac xuong file khoi phuc va dat mot co trong
 * {@code SharedPreferences}. {@code onCreate} doc-va-xoa co do roi cho
 * {@code restorePendingSession()} chay dung mot lan. Thu tu bat buoc la
 * chuan bi TRUOC, doi ngon ngu SAU.
 *
 * <p>T103. Chon mot ngon ngu KHONG con doi ngay. Hai thay doi:
 *
 * <ul>
 * <li>Bam dung ngon ngu DANG dung thi chi dong hop thoai. Truoc day no van
 * khoi dong lai app - nguoi dung tra gia mot lan tao lai Activity de doi sang
 * dung cai ho dang co.
 * <li>Chon ngon ngu khac thi hoi mot cau truoc. Ban nhac va che do duoc giu
 * (T101/T102) nhung lich su hoan tac thi khong - no chi nam trong bo nho va
 * tien trinh bi giet han khi doi ngon ngu. Lam bo luu lich su hoan tac qua
 * nang, nen chu du an chon duong noi truoc de nguoi dung tu quyet. Hop xac
 * nhan noi DUNG cai se mat, khong noi vong vo "co the mat du lieu".
 * </ul>
 *
 * <p>Nut dong y ghi ro hanh dong ("Doi ngon ngu") chu khong phai "OK": mot
 * nguoi dang lac trong giao dien minh khong doc duoc can thay viec minh sap
 * lam, khong phai hai chu trung tinh.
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

		final int checkedIndex = findCheckedIndex();

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.language_dialog_title);
		builder.setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
			dialog.dismiss();
			activity.resetDialogState();

			// T103. Bam lai dung ngon ngu dang dung la khong co gi phai lam.
			// KHONG goi `prepareLanguageChange()` va KHONG goi `applyLanguage()`:
			// ca hai deu co gia - mot lan ep ghi file khoi phuc, va mot lan tao
			// lai Activity lam mat lich su hoan tac - de doi lay dung cai da co.
			if (which == checkedIndex) {
				return;
			}

			showChangeConfirmation(activity, LANGUAGE_TAGS[which]);
		});
		builder.setOnDismissListener(dialog -> activity.resetDialogState());

		AlertDialog dialog = builder.create();
		dialog.show();

		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}

	/**
	 * T103. Hoi truoc khi doi, roi moi doi.
	 *
	 * <p>Dung {@code R.style.MyCustomAlertDialogTheme} va
	 * {@code TGDialogUIUtils.applyStandardSize} y nhu hop chon ngon ngu o tren,
	 * de hai hop nhin cung mot he thay vi mot hop kinh mo va mot hop la.
	 *
	 * <p>BAY 66: khong tu dat mau chu nao o day. Hop thoai cua app nam tren nen
	 * kinh mo, tren do {@code ?attr/colorPrimary} chi dat 4.27:1 - duoi nguong.
	 * Mau mac dinh cua theme da dung, nen cho no yen.
	 *
	 * <p>Nut cua {@code AlertDialog} mac dinh da cao hon 48dp; khong thu nho no.
	 */
	private void showChangeConfirmation(final TGActivity activity, final String languageTag) {
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.language_change_confirm_title);
		builder.setMessage(R.string.language_change_confirm_message);
		builder.setNegativeButton(R.string.global_button_cancel, (dialog, which) -> dialog.dismiss());
		builder.setPositiveButton(R.string.language_change_confirm_apply, (dialog, which) -> {
			dialog.dismiss();
			activity.resetDialogState();

			// Thu tu quan trong: chuan bi TRUOC, doi ngon ngu SAU. Sau dong duoi
			// Activity nay coi nhu da chet.
			activity.prepareLanguageChange();
			applyLanguage(languageTag);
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
