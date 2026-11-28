package app.chickenguitar.android.view.dialog.device;

import androidx.appcompat.app.AlertDialog;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import app.chickenguitar.android.R;
import app.chickenguitar.android.view.util.TGGlassWindow;
import app.chickenguitar.android.view.util.TGDialogUIUtils;

public class DeviceManagementDialog extends DialogFragment {
    private AlertDialog dialog;

    private List<Map<String, Object>> devices;
    private DeviceAdapter adapter;

    private Activity activity;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        activity = (Activity) context;
    }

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
        this.dialog = builder.create();

        // Nền trong suốt để hiện bo góc
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.show();
        TGDialogUIUtils.applyStandardSize(activity, dialog);
        // CHAN THAO TAC: go may khoi tai khoan - dung toi tai khoan, kho dao nguoc. T60: mac dinh cua app la
        // KHONG lam mo nen; day la mot trong nam hop thoai xin lai.
        TGGlassWindow.applyBlocking(activity, dialog);

        return dialog;
    }

    private void loadDevices() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Log.w("DeviceMgmt", "loadDevices: current user is null");
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Object raw = doc.get("devices");
                        List<Map<String, Object>> fetchedDevices = normalizeDevices(raw);
                        devices.clear();
                        if (fetchedDevices != null) {
                            devices.addAll(fetchedDevices);
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Log.d("DeviceMgmt", "loadDevices: user document does not exist for uid=" + uid);
                    }
                })
                .addOnFailureListener(e -> Log.w("DeviceMgmt", "loadDevices: failed to fetch user doc", e));
    }

    private void confirmRemoveDevice(String deviceId, String deviceName) {
        String message = getContext().getString(R.string.devices_manager_msg_confirm_remove, deviceName);
        new AlertDialog.Builder(getContext(), R.style.MyCustomAlertDialogTheme)
                .setTitle(R.string.devices_manager_title_remove)
                .setMessage(message)
                .setPositiveButton(R.string.devices_dlg_btn_remove, (d, which) -> removeDevice(deviceId))
                .setNegativeButton(R.string.devices_dlg_btn_Cancel, null)
                .show();
    }

    private void removeDevice(String deviceId) {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Log.w("DeviceMgmt", "removeDevice: current user is null");
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    List<Map<String, Object>> currentDevices = normalizeDevices(doc.get("devices"));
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
                                // mục đích: đánh dấu thiết bị đã bị xóa/vo hieu hoa trong device_trials
                                // để tránh app tự động đăng ký lại thiết bị khi khởi động lại
                                java.util.Map<String, Object> disabled = new java.util.HashMap<>();
                                disabled.put("status", "disabled");
                                disabled.put("disabledBy", uid);
                                disabled.put("disabledAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
                                // PHAI merge. Ghi de ca ban ghi se xoa mat truong
                                // "trialGrantedAt" - dau vet thiet bi nay DA dung
                                // ban dung thu 7 ngay (PremiumFeatureManager doc
                                // dung truong do de tu choi cap lan hai). Mat dau
                                // vet thi "go thiet bi ra" tro thanh cach cap lai
                                // ban dung thu.
                                FirebaseFirestore.getInstance().collection("device_trials").document(deviceId)
                                        .set(disabled, com.google.firebase.firestore.SetOptions.merge())
                                        .addOnSuccessListener(a -> {
                                            // ignore
                                        })
                                        .addOnFailureListener(e -> {
                                            android.util.Log.w("DeviceMgmt", "removeDevice: failed to write disabled flag", e);
                                        });
                                loadDevices();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), getContext().getString(R.string.devices_dlg_error) + ": " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                Log.w("DeviceMgmt", "removeDevice: update failed", e);
                            });
                })
                .addOnFailureListener(e -> Log.w("DeviceMgmt", "removeDevice: failed to fetch user doc", e));
    }

    /**
     * Normalize different possible shapes of the "devices" field into a List<Map<String,Object>>
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> normalizeDevices(Object raw) {
        if (raw == null) {
            Log.d("DeviceMgmt", "normalizeDevices: raw is null");
            return new ArrayList<>();
        }
        try {
            Log.d("DeviceMgmt", "normalizeDevices: raw class=" + raw.getClass().getName() + " toString=" + String.valueOf(raw));
            if (raw instanceof List) {
                return (List<Map<String, Object>>) raw;
            } else if (raw instanceof Map) {
                // If devices stored as a map of id -> object
                Map<String, Object> map = (Map<String, Object>) raw;
                List<Map<String, Object>> list = new ArrayList<>();
                for (Object v : map.values()) {
                    if (v instanceof Map) {
                        list.add((Map<String, Object>) v);
                    } else {
                        Log.d("DeviceMgmt", "normalizeDevices: skipping non-map value=" + String.valueOf(v));
                    }
                }
                return list;
            } else {
                Log.w("DeviceMgmt", "normalizeDevices: unexpected devices type: " + raw.getClass());
                return new ArrayList<>();
            }
        } catch (Exception e) {
            Log.w("DeviceMgmt", "normalizeDevices: failed to normalize", e);
            return new ArrayList<>();
        }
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