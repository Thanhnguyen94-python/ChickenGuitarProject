package app.chickenguitar.android.properties;

import android.app.Activity;
import android.content.SharedPreferences;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ten file {@code SharedPreferences} cua trang Cai dat.
 *
 * <h3>BAY 44 - truoc T59b ten file CO CHUA versionCode</h3>
 * Ten cu la {@code chickenguitar-<versionCode>.<module>-<resource>}. Hau qua:
 * moi lan cap nhat app tren Play, ban moi doc mot file KHAC va thay rong, nen
 * MOI tuy chon trong trang Cai dat quay ve mac dinh. Day la no that voi nguoi
 * dung, khong phai chuyen rieng cua phong thi nghiem.
 *
 * Nay ten khong con versionCode. Nhung bo versionCode khong thoi thi nhung
 * nguoi DANG dung app van mat tuy chon dung mot lan nua (lan len ban co ban va
 * nay), nen phai CHUYEN du lieu tu file cu sang - xem
 * {@link #migrateFromVersionedNames}.
 */
public class TGSharedPreferencesUtil {

	private static final String PREFIX = "chickenguitar";

	/**
	 * Ten nao da duoc xet trong tien trinh nay. Viec chuyen du lieu chi can lam
	 * MOT lan, con {@link #getSharedPreferencesName} thi duoc goi moi lan mo
	 * trang Cai dat va moi lan doc mot thuoc tinh.
	 */
	private static final Set<String> MIGRATION_DONE = new HashSet<String>();

	public static String getSharedPreferencesName(Activity activity, String module, String resource) {
		String name = PREFIX + "." + module + "-" + resource;

		// Lam o DAY chu khong o cho mo file: day la cho duy nhat ca hai duong doc
		// (TGSharedPreferencesHandler va TGPreferencesFragment) deu di qua, va
		// TGPreferencesFragment chi xin TEN roi tu mo lay nen khong the chen vao
		// sau duoc.
		TGSharedPreferencesUtil.migrateFromVersionedNames(activity, module, resource, name);

		return name;
	}

	/**
	 * Chuyen du lieu tu cac file mang versionCode sang file khong mang
	 * versionCode, roi xoa het file cu de khong de lai file mo coi.
	 *
	 * Lay file cua versionCode LON NHAT - do la lan chay gan day nhat. Neu file
	 * moi da co du lieu roi thi KHONG ghi de: nguoi dung da chon lai tren ban
	 * moi, lua chon do moi hon.
	 */
	private static void migrateFromVersionedNames(Activity activity, String module, String resource, String targetName) {
		synchronized (MIGRATION_DONE) {
			if( !MIGRATION_DONE.add(targetName) ) {
				return;
			}
		}
		try {
			File folder = new File(activity.getApplicationInfo().dataDir, "shared_prefs");
			if( !folder.isDirectory() ) {
				return;
			}
			// Khong dung mot ky tu thoat nao trong bieu thuc: tat ca di qua
			// Pattern.quote, chi con mot nhom so la cua rieng bieu thuc.
			Pattern pattern = Pattern.compile("^" + Pattern.quote(PREFIX + "-")
					+ "([0-9]+)"
					+ Pattern.quote("." + module + "-" + resource + ".xml") + "$");
			List<long[]> found = new ArrayList<long[]>();
			List<String> names = new ArrayList<String>();
			String[] children = folder.list();
			if( children == null ) {
				return;
			}
			for( String child : children ) {
				Matcher matcher = pattern.matcher(child);
				if( matcher.matches() ) {
					found.add(new long[]{ Long.parseLong(matcher.group(1)), names.size() });
					names.add(child.substring(0, child.length() - ".xml".length()));
				}
			}
			if( found.isEmpty() ) {
				return;
			}
			Collections.sort(found, (a, b) -> Long.compare(b[0], a[0]));

			SharedPreferences target = activity.getSharedPreferences(targetName, 0);
			if( target.getAll().isEmpty() ) {
				String newestName = names.get((int) found.get(0)[1]);
				TGSharedPreferencesUtil.copyAll(activity.getSharedPreferences(newestName, 0), target);
			}
			for( String oldName : names ) {
				activity.deleteSharedPreferences(oldName);
			}
		} catch (Throwable throwable) {
			// Mat tuy chon la phien; chet app vi co gang cuu tuy chon thi te hon.
			throwable.printStackTrace();
		}
	}

	private static void copyAll(SharedPreferences source, SharedPreferences target) {
		SharedPreferences.Editor editor = target.edit();
		for( Map.Entry<String, ?> entry : source.getAll().entrySet() ) {
			Object value = entry.getValue();
			if( value instanceof Boolean ) {
				editor.putBoolean(entry.getKey(), (Boolean) value);
			} else if( value instanceof Integer ) {
				editor.putInt(entry.getKey(), (Integer) value);
			} else if( value instanceof Long ) {
				editor.putLong(entry.getKey(), (Long) value);
			} else if( value instanceof Float ) {
				editor.putFloat(entry.getKey(), (Float) value);
			} else if( value instanceof String ) {
				editor.putString(entry.getKey(), (String) value);
			} else if( value instanceof Set ) {
				@SuppressWarnings("unchecked")
				Set<String> set = (Set<String>) value;
				editor.putStringSet(entry.getKey(), new HashSet<String>(set));
			}
		}
		editor.commit();
	}
}
