package app.chickenguitar.android.view.dialog.info;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;

public class TGAboutDialogController implements TGDialogController {

	@Override
	public void showDialog(@NonNull final TGActivity activity, @NonNull final TGDialogContext context) {
		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_about_dialog, null);

		// Hiển thị phiên bản
		initVersion(activity, view);
		// Xử lý gửi feedback
		initFeedback(activity, view);
		// T101-B: ba lien ket bam duoc
		initLinks(activity, view);
		// T132: hang mo nguyen van giay phep LGPL-2.1
		bindLicenseRow(activity, view);

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setCancelable(true);
		builder.setOnDismissListener(dialog -> activity.resetDialogState());

		AlertDialog dialog = builder.create();

		// Bo góc, nền trong suốt để lộ drawable bo góc từ style
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

			// Set kích thước 80% chiều rộng màn hình
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
			android.view.Display display = dialog.getWindow().getWindowManager().getDefaultDisplay();
			android.graphics.Point size = new android.graphics.Point();
			display.getSize(size);
			params.width = (int) (size.x * 0.8f);
			params.height = WindowManager.LayoutParams.WRAP_CONTENT;
			// T60: KHONG phu toi nen - xem chu thich o duoi.
			dialog.getWindow().setAttributes(params);
		}

		dialog.show();
		if (dialog.getWindow() != null) {
			WindowManager.LayoutParams params = dialog.getWindow().getAttributes();

			// 1. Lấy kích thước màn hình thực tế (pixel)
			android.view.Display display = dialog.getWindow().getWindowManager().getDefaultDisplay();
			android.graphics.Point size = new android.graphics.Point();
			display.getSize(size);
			int screenWidth = size.x;

			// 2. Thiết lập ngưỡng X = 320dp và quy đổi sang pixel
			float density = dialog.getContext().getResources().getDisplayMetrics().density;
			float thresholdX = 420 * density;

			// 3. Logic điều chỉnh Width dựa trên ngưỡng X
			if (screenWidth < thresholdX) {
				// Nếu màn hình bé hơn 320dp: Mở rộng tối đa (95%)
				params.width = (int) (screenWidth * 0.95f);
			} else {
				// Nếu màn hình lớn hơn 320dp: Chiếm 60% màn hình
				params.width = (int) (screenWidth * 0.60f);
			}

			// Giữ chiều cao tự co dãn theo nội dung
			params.height = WindowManager.LayoutParams.WRAP_CONTENT;

			// T60: KHONG phu toi nen. Hop nay khong chan thao tac gi, va phu
			// toi thi che mat ban nhac phia sau. Theme da tat
			// backgroundDimEnabled nen dat dimAmount o day la ma chet.
			dialog.getWindow().setAttributes(params);
		}
	}

	private void initVersion(Context context, View view) {
		TextView versionText = view.findViewById(R.id.app_version_text);
		if (versionText != null) {
			try {
				PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
				String version = pInfo.versionName;
				versionText.setText(context.getString(R.string.about_version, version));
			} catch (PackageManager.NameNotFoundException e) {
				e.printStackTrace();
			}
		}
	}

	/**
	 * T101-B. Ba hang lien ket (YouTube, thu muc ban nhac mau tren Google Drive,
	 * chinh sach quyen rieng tu) mo bang trinh duyet ngoai.
	 *
	 * <p>Truoc day chung chi la CHU: nguoi dung phai tu go lai ca dia chi.
	 *
	 * <p>Hang TikTok CO Y khong co o day: chuoi {@code about_tiktok} con la
	 * "Kenh tiktok." chu khong phai mot dia chi, va khong ai duoc che ra mot
	 * dia chi khong co that.
	 *
	 * <p>KHONG dung {@code android:autoLink="web"}: autoLink ve chu bang
	 * {@code android:textColorLink} cua theme va BO QUA {@code textColor} dat
	 * trong layout, nen mau lien ket se thoat khoi bang mau go/ho phach cua du
	 * an (T45a). O day mau lay tu thuoc tinh theme {@code ?attr/colorSecondary}
	 * trong layout - #944B00 o che do sang, #FFCC80 o che do toi - nen tu doi
	 * theo {@code values-night/}. Da do do tuong phan tren chinh tam kinh cua
	 * hop thoai (#F5ECDB sang / #392D23 toi): 5,48:1 va 9,02:1, ca hai qua
	 * nguong 4,5:1 cua chu thuong.
	 *
	 * <p>Them gach chan o day chu khong o tep chuoi: cac tieu de trong chinh
	 * hop thoai nay cung mang sac ho phach, nen rieng mau khong du de noi
	 * "cai nay bam duoc".
	 */
	private void initLinks(final Context context, final View view) {
		bindLink(context, view, R.id.about_youtube_row, R.id.about_youtube_text);
		bindLink(context, view, R.id.about_sample_songs_row, R.id.about_sample_songs_text);
		bindLink(context, view, R.id.about_privacy_row, R.id.about_privacy_text);
	}

	/**
	 * Dia chi lay tu CHINH chu dang hien, khong viet lai o day: hai cho giu hai
	 * ban cua cung mot dia chi la duong de chung lech nhau.
	 */
	private void bindLink(final Context context, final View view, int rowId, int textId) {
		final TextView textView = view.findViewById(textId);
		final View row = view.findViewById(rowId);
		if (textView == null || row == null) {
			return;
		}

		final String url = textView.getText().toString().trim();
		if (!url.startsWith("http://") && !url.startsWith("https://")) {
			// Chua co dia chi that: de nguyen la chu, khong bam duoc.
			row.setClickable(false);
			return;
		}

		SpannableString underlined = new SpannableString(url);
		underlined.setSpan(new UnderlineSpan(), 0, underlined.length(), 0);
		textView.setText(underlined);

		row.setOnClickListener(v -> openInBrowser(context, url));
	}

	/**
	 * T132. Hang "Giay phep LGPL-2.1 (toan van)" trong hop Gioi thieu.
	 *
	 * <p>Dia chi ma nguon (T131, da xong) MOI CHI la mot nua nghia vu. Giay
	 * phep con doi ban phat hanh phai KEM THEO chinh van ban giay phep, cho
	 * nguoi cai app doc duoc ngay trong app - ke ca khi khong co mang. Nen van
	 * ban nam o {@code res/raw/copying_lesser.txt}, dong goi san trong APK.
	 *
	 * <p>Gach chan dat o day chu khong o tep chuoi, dung ly do nhu
	 * {@link #bindLink}: cac tieu de trong chinh hop thoai nay cung mang sac ho
	 * phach, nen rieng mau khong du de noi "cai nay bam duoc".
	 */
	private void bindLicenseRow(final TGActivity activity, final View view) {
		final View row = view.findViewById(R.id.about_license_row);
		final TextView textView = view.findViewById(R.id.about_license_text);
		if (row == null || textView == null) {
			return;
		}

		SpannableString underlined = new SpannableString(textView.getText().toString());
		underlined.setSpan(new UnderlineSpan(), 0, underlined.length(), 0);
		textView.setText(underlined);

		row.setOnClickListener(v -> showLicenseDialog(activity));
	}

	/**
	 * Hop thoai cuon duoc hien nguyen van giay phep.
	 *
	 * <p>Khuon chep tu {@code TGShortcutsHelpDialogController} (cung thu muc):
	 * cung {@code R.style.MyCustomAlertDialogTheme}, cung nen trong suot de lo
	 * drawable bo goc, cung {@code TGDialogUIUtils.applyStandardSize}. KHONG de
	 * ra cach thu hai.
	 *
	 * <p>Van ban giay phep la TIENG ANH, KHONG DICH, va KHONG nam trong cac tep
	 * strings.xml: ban tieng Anh moi la ban co hieu luc phap ly, va dich no di
	 * la lam hong chinh thu dang phai kem theo. Chi NHAN cua hang bam la song
	 * ngu.
	 *
	 * <p>Doc bang {@code R.raw.copying_lesser} - tham chieu TRUC TIEP, co y
	 * khong dung {@code getResources().getIdentifier()}. Ban release bat
	 * {@code shrinkResources true}; tep trong {@code res/raw/} chi duoc giu khi
	 * co ma tham chieu {@code R.raw.<ten>}. Neu nap bang ten chuoi thi R8 coi
	 * no la rac va XOA khoi ban release ma luc dung KHONG bao gi - nguoi dung
	 * ban release se bam vao hang nay va thay hop rong.
	 *
	 * <p>CO Y khong dat {@code setOnDismissListener -> resetDialogState()} nhu
	 * khuon goc: hop nay la hop CON mo chong len hop Gioi thieu, hop Gioi thieu
	 * van dang mo phia sau. Reset trang thai o day se bao voi TGActivity la
	 * "het hop thoai" trong khi con mot hop dang hien.
	 */
	private void showLicenseDialog(final TGActivity activity) {
		final String licenseText = readLicenseText(activity);
		if (licenseText == null) {
			Toast.makeText(activity, activity.getString(R.string.about_license_read_failed), Toast.LENGTH_SHORT).show();
			return;
		}

		View view = LayoutInflater.from(activity).inflate(R.layout.view_license_dialog, null);

		TextView body = view.findViewById(R.id.license_text);
		if (body != null) {
			body.setText(licenseText);
		}

		androidx.appcompat.app.AlertDialog.Builder builder =
				new androidx.appcompat.app.AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setCancelable(true);
		final androidx.appcompat.app.AlertDialog dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		Button closeButton = view.findViewById(R.id.btn_close);
		if (closeButton != null) {
			closeButton.setOnClickListener(v -> dialog.dismiss());
		}

		dialog.show();
		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}

	/**
	 * Tra ve nguyen van giay phep, hoac {@code null} neu khong doc duoc.
	 *
	 * <p>26 KB nam san trong APK nen doc thang tren luong giao dien: khong co
	 * dia, khong co mang, do tre khong dang ke. Chi doc KHI BAM, khong doc luc
	 * dung hop Gioi thieu.
	 *
	 * <p>Doc theo UTF-8 ro rang, khong theo bang ma mac dinh cua may.
	 */
	private String readLicenseText(Context context) {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(
				context.getResources().openRawResource(R.raw.copying_lesser), StandardCharsets.UTF_8))) {
			StringBuilder builder = new StringBuilder(32 * 1024);
			String line;
			while ((line = reader.readLine()) != null) {
				builder.append(line).append('\n');
			}
			return builder.toString();
		} catch (IOException | android.content.res.Resources.NotFoundException e) {
			e.printStackTrace();
			return null;
		}
	}

	private void openInBrowser(Context context, String url) {
		try {
			Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
			// Hop thoai Gioi thieu song trong TGActivity; co NEW_TASK de trinh
			// duyet mo thanh viec rieng, quay lai la ve dung cho dang doc.
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			context.startActivity(intent);
		} catch (ActivityNotFoundException e) {
			Toast.makeText(context, context.getString(R.string.about_link_open_failed), Toast.LENGTH_SHORT).show();
		}
	}

	private void initFeedback(final Context context, final View view) {
		final EditText feedbackEditText = view.findViewById(R.id.feedbackEditText);
		Button sendFeedbackButton = view.findViewById(R.id.sendFeedbackButton);

		if (sendFeedbackButton != null && feedbackEditText != null) {
			sendFeedbackButton.setOnClickListener(v -> {
				String message = feedbackEditText.getText().toString().trim();
				if (!message.isEmpty()) {
					sendFeedbackToFirestore(context, message, feedbackEditText, sendFeedbackButton);
				} else {
					Toast.makeText(context, context.getString(R.string.feedback_empty_message), Toast.LENGTH_SHORT).show();
				}
			});
		}
	}

	private void sendFeedbackToFirestore(Context context, String message, EditText feedbackEditText, Button sendButton) {
		FirebaseFirestore db = FirebaseFirestore.getInstance();
		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

		sendButton.setEnabled(false);

		Map<String, Object> feedback = new HashMap<>();
		feedback.put("uid", user != null ? user.getUid() : "anonymous");
		feedback.put("email", user != null ? user.getEmail() : "no-email");
		feedback.put("content", message);
		feedback.put("timestamp", FieldValue.serverTimestamp());
		feedback.put("app_name", "ChickenGuitar");

		db.collection("feedbacks")
				.add(feedback)
				.addOnSuccessListener(documentReference -> {
					Toast.makeText(context, context.getString(R.string.feedback_thank_you), Toast.LENGTH_LONG).show();
					feedbackEditText.setText("");
					sendButton.setEnabled(true);
				})
				.addOnFailureListener(e -> {
					Toast.makeText(context, context.getString(R.string.feedback_error_prefix, e.getMessage()), Toast.LENGTH_SHORT).show();
					sendButton.setEnabled(true);
				});
	}
}