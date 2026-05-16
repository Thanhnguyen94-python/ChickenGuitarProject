package app.chickenguitar.android.view.dialog.metronome;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.transport.TGTransportProperties;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.util.properties.TGProperties;
import app.chickenguitar.util.properties.TGPropertiesManager;
import app.chickenguitar.util.properties.TGPropertiesUtil;

public class TGMetronomeDialogController implements TGDialogController {

    private static final String[] NAMES = {"Side Stick", "Woodblock", "Cowbell", "Agogo", "Triangle"};
    private static final int[] KEYS = {37, 76, 56, 67, 81};

    private int selectedKey = 37;
    private int selectedVolume = 100;
    private MetronomeAdapter adapter;

    // Quản lý preview thread
    private Thread currentPreviewThread = null;
    private volatile boolean cancelPreview = false;

    @Override
    public void showDialog(final TGActivity activity, final TGDialogContext context) {
        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.dialog_metronome_select, null);

        RecyclerView recyclerView = view.findViewById(R.id.metronome_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(activity));

        final TGTransportProperties transportProperties = new TGTransportProperties(activity.findContext());
        final int currentKey = transportProperties.getMetronomeKey();
        final int currentVolume = transportProperties.getMetronomeVolume();
        this.selectedKey = currentKey;
        this.selectedVolume = currentVolume;

        // Khởi tạo slider
        SeekBar volumeSlider = view.findViewById(R.id.metronome_volume_slider);
        TextView volumePercent = view.findViewById(R.id.metronome_volume_percent);
        volumeSlider.setProgress(selectedVolume);
        volumePercent.setText(selectedVolume + "%");

        volumeSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    selectedVolume = progress;
                    volumePercent.setText(progress + "%");

                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

                cancelPreview = true;
                if (currentPreviewThread != null) {
                    currentPreviewThread.interrupt();
                    currentPreviewThread = null;
                }
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

                previewMetronome(activity, selectedKey, selectedVolume);
            }
        });

        Button btnSave = view.findViewById(R.id.btn_save_metronome);
//        Button btnCancel = view.findViewById(R.id.btn_cancel_metronome);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(dialog -> activity.resetDialogState());
        final AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            // Lưu key và volume
            transportProperties.setMetronomeKey(selectedKey);
            transportProperties.setMetronomeVolume(selectedVolume);
            try {
                TGPropertiesManager manager = TGPropertiesManager.getInstance(activity.findContext());
                TGProperties properties = manager.createProperties();
                manager.readProperties(properties, TGTransportProperties.RESOURCE, TGTransportProperties.MODULE);
                TGPropertiesUtil.setValue(properties, TGTransportProperties.PROPERTY_METRONOME_KEY, selectedKey);
                TGPropertiesUtil.setValue(properties, TGTransportProperties.PROPERTY_METRONOME_VOLUME, selectedVolume);
                manager.writeProperties(properties, TGTransportProperties.RESOURCE, TGTransportProperties.MODULE);
            } catch (Throwable e) {
                e.printStackTrace();
            }
            dialog.dismiss();
        });

//        if (btnCancel != null) {
//            btnCancel.setOnClickListener(v -> dialog.dismiss());
//        }

        adapter = new MetronomeAdapter(activity, currentKey, selectedKey, key -> {
            selectedKey = key;
            previewMetronome(activity, selectedKey, selectedVolume);
            adapter.setSelectedKey(key);
            adapter.notifyDataSetChanged();
        });
        recyclerView.setAdapter(adapter);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
        TGDialogUIUtils.applyStandardSize(activity, dialog);
    }

    private void previewMetronome(TGActivity activity, int key, int volumePercent) {
        // Hủy preview đang chạy
        cancelPreview = true;
        if (currentPreviewThread != null) {
            currentPreviewThread.interrupt();
            currentPreviewThread = null;
        }

        cancelPreview = false;
        currentPreviewThread = new Thread(() -> {
            try {
                final MidiPlayer player = MidiPlayer.getInstance(activity.findContext());
                int percChannel = player.getPercussionChannelId();
                if (percChannel >= 0 && player.getOutputTransmitter() != null) {
                    int[] velocities = {115, 80, 80, 80}; // mạnh, nhẹ, nhẹ, nhẹ
                    for (int i = 0; i < velocities.length && !cancelPreview; i++) {
                        int velocity = velocities[i] * volumePercent / 100;
                        velocity = Math.max(1, Math.min(127, velocity));
                        player.getOutputTransmitter().sendNoteOn(percChannel, key, velocity, -1, false);
                        Thread.sleep(120);
                        player.getOutputTransmitter().sendNoteOff(percChannel, key, velocity, -1, false);
                        if (i < velocities.length - 1 && !cancelPreview) {
                            Thread.sleep(400);
                        }
                    }
                }
            } catch (InterruptedException e) {
                // Bị hủy, thoát im lặng
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (Thread.currentThread() == currentPreviewThread) {
                    currentPreviewThread = null;
                }
            }
        });
        currentPreviewThread.start();
    }

    private interface OnItemSelectedListener {
        void onItemSelected(int key);
    }

    private static class MetronomeAdapter extends RecyclerView.Adapter<MetronomeAdapter.ViewHolder> {
        private final TGActivity activity;
        private int selectedKey;
        private final OnItemSelectedListener listener;

        MetronomeAdapter(TGActivity activity, int originalKey, int selectedKey, OnItemSelectedListener listener) {
            this.activity = activity;
            this.selectedKey = selectedKey;
            this.listener = listener;
        }

        public void setSelectedKey(int selectedKey) {
            this.selectedKey = selectedKey;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_track_manager, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            final String name = NAMES[position];
            final int key = KEYS[position];
            holder.checkedTextView.setText(name);
            holder.checkedTextView.setChecked(key == selectedKey);
            holder.muteBtn.setVisibility(View.GONE);
            holder.checkedTextView.setOnClickListener(v -> listener.onItemSelected(key));
        }

        @Override
        public int getItemCount() {
            return NAMES.length;
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            CheckedTextView checkedTextView;
            View muteBtn;
            ViewHolder(View itemView) {
                super(itemView);
                checkedTextView = itemView.findViewById(R.id.track_name_checked);
                muteBtn = itemView.findViewById(R.id.btn_mute_track);
            }
        }
    }
}