package app.chickenguitar.android.activity;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.chickenguitar.android.R;

public class DeviceManagementDialog extends DialogFragment {

    private List<Map<String, Object>> devices;
    private DeviceAdapter adapter;

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        // Inflate layout mới
        LayoutInflater inflater = LayoutInflater.from(requireActivity());
        View view = inflater.inflate(R.layout.dialog_device_list, null);

        ListView listView = view.findViewById(R.id.device_list);
        devices = new ArrayList<>();
        adapter = new DeviceAdapter(requireContext(), devices);
        listView.setAdapter(adapter);
        loadDevices();

        listView.setOnItemClickListener((parent, view1, position, id) -> {
            Map<String, Object> device = devices.get(position);
            String deviceId = (String) device.get("deviceId");
            String deviceName = (String) device.get("name");
            confirmRemoveDevice(deviceId, deviceName);
        });

        // Tạo dialog với theme custom
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity(), R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(dialog -> {});
        AlertDialog dialog = builder.create();

        // Nền trong suốt để hiện bo góc
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // Nút Close
//        Button closeButton = view.findViewById(R.id.btn_close);
//        closeButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        // Dim nền
        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.dimAmount = 0.55f;
            dialog.getWindow().setAttributes(params);
        }

        return dialog;
    }

    private void loadDevices() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        List<Map<String, Object>> fetchedDevices = (List<Map<String, Object>>) doc.get("devices");
                        devices.clear();
                        if (fetchedDevices != null) {
                            devices.addAll(fetchedDevices);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void confirmRemoveDevice(String deviceId, String deviceName) {
        String message = getContext().getString(R.string.devices_manager_msg_confirm_remove, deviceName);
        new AlertDialog.Builder(new android.view.ContextThemeWrapper(getContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert))
                .setTitle(R.string.devices_manager_title_remove)
                .setMessage(message)
                .setPositiveButton(R.string.devices_dlg_btn_remove, (d, which) -> removeDevice(deviceId))
                .setNegativeButton(R.string.devices_dlg_btn_Cancel, null)
                .show();
    }

    private void removeDevice(String deviceId) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    List<Map<String, Object>> currentDevices = (List<Map<String, Object>>) doc.get("devices");
                    if (currentDevices == null) return;

                    List<Map<String, Object>> newDevices = new ArrayList<>();
                    for (Map<String, Object> device : currentDevices) {
                        if (!deviceId.equals(device.get("deviceId"))) {
                            newDevices.add(device);
                        }
                    }
                    FirebaseFirestore.getInstance().collection("users").document(uid)
                            .update("devices", newDevices)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), R.string.devices_dlg_removed, Toast.LENGTH_SHORT).show();
                                loadDevices();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), R.string.devices_dlg_error + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                });
    }

    private class DeviceAdapter extends ArrayAdapter<Map<String, Object>> {
        public DeviceAdapter(Context context, List<Map<String, Object>> devices) {
            super(context, 0, devices);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
            }
            TextView text = convertView.findViewById(android.R.id.text1);
            Map<String, Object> device = getItem(position);
            if (device != null) {
                String name = (String) device.get("name");
                text.setText(name != null ? name : getContext().getString(R.string.devices_manager_unknown_device));
                // Dùng màu phù hợp với theme (nếu cần set màu cụ thể)
//                text.setTextColor(0xFF000000);
                text.setPadding(0, 0, 0, 0);
            }
            return convertView;
        }
    }
}