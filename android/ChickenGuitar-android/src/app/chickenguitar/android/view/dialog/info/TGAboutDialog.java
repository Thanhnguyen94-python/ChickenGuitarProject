package app.chickenguitar.android.view.dialog.info;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import app.chickenguitar.android.R;
import app.chickenguitar.android.view.dialog.fragment.TGModalFragment;

public class TGAboutDialog extends TGModalFragment {

	public TGAboutDialog() {
		super(R.layout.view_about_dialog);
	}

	@Override
	public void onPostCreate(Bundle savedInstanceState) {
		this.createActionBar(false, false, R.string.action_menu_about);
	}

	@Override
	public void onPostInflateView() {
		this.initVersion();
		this.initFeedback();
	}

	private void initVersion() {
		View view = getView();
		if (view != null) {
			TextView versionText = view.findViewById(R.id.app_version_text);
			if (versionText != null) {
				try {
					Context context = getContext();
					if (context != null) {
						PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
						String version = pInfo.versionName;
						versionText.setText(context.getString(R.string.about_version, version));
					}
				} catch (PackageManager.NameNotFoundException e) {
					e.printStackTrace();
				}
			}
		}
	}

	private void initFeedback() {
		View view = getView();
		if (view != null) {
			final EditText feedbackEditText = view.findViewById(R.id.feedbackEditText);
			Button sendFeedbackButton = view.findViewById(R.id.sendFeedbackButton);

			if (sendFeedbackButton != null && feedbackEditText != null) {
				sendFeedbackButton.setOnClickListener(new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						String message = feedbackEditText.getText().toString().trim();
						if (!message.isEmpty()) {
							sendFeedbackToFirestore(message);
						} else {
							Toast.makeText(getContext(), getString(R.string.feedback_empty_message), Toast.LENGTH_SHORT).show();
						}
					}
				});
			}
		}
	}

	private void sendFeedbackToFirestore(String message) {
		FirebaseFirestore db = FirebaseFirestore.getInstance();
		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		
		final View view = getView();
		final EditText feedbackEditText = (view != null) ? (EditText) view.findViewById(R.id.feedbackEditText) : null;
		final Button sendFeedbackButton = (view != null) ? (Button) view.findViewById(R.id.sendFeedbackButton) : null;

		if(sendFeedbackButton != null) sendFeedbackButton.setEnabled(false);

		Map<String, Object> feedback = new HashMap<>();
		feedback.put("uid", user != null ? user.getUid() : "anonymous");
		feedback.put("email", user != null ? user.getEmail() : "no-email");
		feedback.put("content", message);
		feedback.put("timestamp", FieldValue.serverTimestamp());
		feedback.put("app_name", "ChickenGuitar");

		db.collection("feedbacks")
				.add(feedback)
				.addOnSuccessListener(documentReference -> {
					if (getContext() != null) {
						Toast.makeText(getContext(), getString(R.string.feedback_thank_you), Toast.LENGTH_LONG).show();
						if(feedbackEditText != null) feedbackEditText.setText("");
					}
					if(sendFeedbackButton != null) sendFeedbackButton.setEnabled(true);
				})
				.addOnFailureListener(e -> {
					if (getContext() != null) {
						Toast.makeText(getContext(), getString(R.string.feedback_error_prefix, e.getMessage()), Toast.LENGTH_SHORT).show();
					}
					if(sendFeedbackButton != null) sendFeedbackButton.setEnabled(true);
				});
	}
}
