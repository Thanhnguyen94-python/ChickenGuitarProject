package app.chickenguitar.android.properties;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.AttributeSet;

import androidx.preference.CheckBoxPreference;
import androidx.preference.PreferenceDataStore;

/**
 * O danh dau cua trang Cai dat, doc va ghi gia tri duoi dang CHUOI "true"/"false".
 *
 * <h3>TAI SAO PHAI CO LOP NAY - app SAP neu dung CheckBoxPreference tran</h3>
 * Ca tang luu tru cua app la CHUOI, khong phai boolean:
 * <ul>
 *   <li>{@link TGSharedPreferencesWriter} ghi MOI khoa bang {@code editor.putString(...)}
 *       - khong co mot duong nao ghi boolean that.</li>
 *   <li>{@link app.chickenguitar.android.storage.TGStorageProperties#isUseSafProvider()}
 *       doc bang {@code TGPropertiesUtil.getBooleanValue}, ma ham do lam
 *       {@code Boolean.valueOf(properties.getValue(key))} - tuc la doc mot CHUOI
 *       roi moi dich.</li>
 * </ul>
 * Nhung {@code CheckBoxPreference} (qua {@code TwoStatePreference}) doc bang
 * {@code getPersistedBoolean()}, cuoi cung goi
 * {@code SharedPreferencesImpl.getBoolean()}. Gap mot chuoi "true" nam trong tep
 * thi ham do nem thang:
 * <pre>
 *   java.lang.ClassCastException: java.lang.String cannot be cast to java.lang.Boolean
 *     at android.app.SharedPreferencesImpl.getBoolean
 *     at androidx.preference.TwoStatePreference.onSetInitialValue
 *     at ...TGPreferencesFragment.onCreatePreferences
 * </pre>
 * App sap NGAY luc bom preference, truoc khi ve duoc mot pixel nao.
 *
 * <h3>TAI SAO KHONG "SUA" BANG CACH DOI DU LIEU SANG BOOLEAN THAT</h3>
 * Vi {@link TGSharedPreferencesWriter} ghi lai bang putString moi lan app luu
 * cai dat. Doi du lieu thanh boolean chi lam het sap DEN LAN LUU KE TIEP, roi
 * chuoi quay lai va app sap lai. Ben lech chuan la CheckBoxPreference cua
 * androidx, nen phai sua o phia preference va GIU dang luu la chuoi.
 *
 * <h3>CACH DOC</h3>
 * Khong goi {@code getBoolean} NAO HET: lay object tho ra tu
 * {@code getAll()} roi tu dich. Nho vay khong con duong nao nem
 * ClassCastException, du tep cu con sot lai boolean that tu mot ban nao truoc.
 */
public class TGStringBooleanCheckBoxPreference extends CheckBoxPreference {

	public TGStringBooleanCheckBoxPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
		super(context, attrs, defStyleAttr, defStyleRes);
	}

	public TGStringBooleanCheckBoxPreference(Context context, AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
	}

	public TGStringBooleanCheckBoxPreference(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public TGStringBooleanCheckBoxPreference(Context context) {
		super(context);
	}

	@Override
	protected boolean getPersistedBoolean(boolean defaultReturnValue) {
		if( !this.shouldPersist() ) {
			return defaultReturnValue;
		}

		// Du an khong dung PreferenceDataStore, nhung neu mai nay co ai dat mot
		// cai thi SharedPreferences se la null - tra ve mac dinh con hon doan.
		PreferenceDataStore preferenceDataStore = this.getPreferenceDataStore();
		if( preferenceDataStore != null ) {
			return preferenceDataStore.getBoolean(this.getKey(), defaultReturnValue);
		}

		SharedPreferences sharedPreferences = this.getSharedPreferences();
		if( sharedPreferences == null ) {
			return defaultReturnValue;
		}

		// getAll() tra ve Object, nen khong co cho nao de nem
		// ClassCastException - khac han getBoolean().
		Object storedValue = sharedPreferences.getAll().get(this.getKey());
		if( storedValue == null ) {
			return defaultReturnValue;
		}
		if( storedValue instanceof Boolean ) {
			// Tep cu cua mot ban nao truoc co the con sot boolean that.
			return ((Boolean) storedValue).booleanValue();
		}
		return Boolean.parseBoolean(storedValue.toString().trim());
	}

	@Override
	protected boolean persistBoolean(boolean value) {
		if( !this.shouldPersist() ) {
			return false;
		}
		if( value == this.getPersistedBoolean(!value) ) {
			// Khong doi gi thi khong ghi - y nhu Preference goc.
			return true;
		}

		PreferenceDataStore preferenceDataStore = this.getPreferenceDataStore();
		if( preferenceDataStore != null ) {
			preferenceDataStore.putBoolean(this.getKey(), value);
			return true;
		}

		SharedPreferences sharedPreferences = this.getSharedPreferences();
		if( sharedPreferences == null ) {
			return false;
		}

		// putString, KHONG putBoolean: giu dung dang ma ca tang luu tru cua app
		// dang doc. apply() van ban
		// OnSharedPreferenceChangeListener, nen TGPreferencesFragment van chay
		// TGStorageLoadSettingsAction nhu truoc.
		SharedPreferences.Editor editor = sharedPreferences.edit();
		editor.putString(this.getKey(), Boolean.toString(value));
		editor.apply();

		return true;
	}
}
