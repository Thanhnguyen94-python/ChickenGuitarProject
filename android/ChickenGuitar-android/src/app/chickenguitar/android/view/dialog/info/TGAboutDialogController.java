//package app.chickenguitar.android.view.dialog.info;
//
//import app.chickenguitar.android.view.dialog.fragment.TGModalFragmentController;
//
//public class TGAboutDialogController extends TGModalFragmentController<TGAboutDialog> {
//
//	@Override
//	public TGAboutDialog createNewInstance() {
//		return new TGAboutDialog();
//	}
//}
package app.chickenguitar.android.view.dialog.info;

import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;

public class TGAboutDialogController implements TGDialogController {

	@Override
	public void showDialog(@NonNull final TGActivity activity, @NonNull final TGDialogContext context) {
		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_about_dialog, null);

		// Hiển thị phiên bản
		initVersion(activity, view);
		// Xử lý gửi feedback
		initFeedback(activity, view);

		AlertDialog.Builder builder = new AlertDialog.Builder(activity);
		builder.setView(view);
		builder.setCancelable(true); // Cho phép đóng bằng nút Back hoặc chạm ra ngoài

		AlertDialog dialog = builder.create();
		dialog.show();
	}

	private void initVersion(Context context, View view) {
		TextView versionText = view.findViewById(R.id.app_version_text);
		if (versionText != null) {
			try {
				PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
				String version = pInfo.versionName;
				versionText.setText("Version " + version);
			} catch (PackageManager.NameNotFoundException e) {
				e.printStackTrace();
			}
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
					Toast.makeText(context, "Vui lòng nhập nội dung góp ý", Toast.LENGTH_SHORT).show();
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
					Toast.makeText(context, "Cảm ơn bạn đã góp ý!", Toast.LENGTH_LONG).show();
					feedbackEditText.setText("");
					sendButton.setEnabled(true);
				})
				.addOnFailureListener(e -> {
					Toast.makeText(context, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
					sendButton.setEnabled(true);
				});
	}
}