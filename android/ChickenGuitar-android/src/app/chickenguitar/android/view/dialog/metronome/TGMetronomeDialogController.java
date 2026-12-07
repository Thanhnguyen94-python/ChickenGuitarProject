package app.chickenguitar.android.view.dialog.metronome;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckedTextView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.AutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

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

    private Handler loopHandler;
    private Runnable previewRunnable;
    private boolean isPlaying = false;
    private int currentBpm = 120;
    private TGActivity currentActivity;

    private LinearLayout beatContainer;
    private View[] beatColumns;
    private int currentBeatIndex = 0;
    private int currentBeatsPerBar = 4;

    private MaterialButton playPauseButton;
    private AutoCompleteTextView timeSignatureSpinner;

    @Override
    public void showDialog(final TGActivity activity, final TGDialogContext context) {
        this.currentActivity = activity;
        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.dialog_metronome_select, null);

        RecyclerView recyclerView = view.findViewById(R.id.metronome_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(activity));

        final TGTransportProperties transportProperties = new TGTransportProperties(activity.findContext());
        final int currentKey = transportProperties.getMetronomeKey();
        final int currentVolume = transportProperties.getMetronomeVolume();
        this.selectedKey = currentKey;
        this.selectedVolume = currentVolume;

        timeSignatureSpinner = view.findViewById(R.id.time_signature_spinner);
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(activity,
                R.array.time_signatures, android.R.layout.simple_spinner_item);
        timeSignatureSpinner.setAdapter(spinnerAdapter);

        String[] timeSignatures = activity.getResources().getStringArray(R.array.time_signatures);
        if (timeSignatures.length > 2) {
            timeSignatureSpinner.setText(timeSignatures[2], false);
            currentBeatsPerBar = getBeatsFromTimeSignature(timeSignatures[2]);
        }

        timeSignatureSpinner.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getItemAtPosition(position).toString();
                currentBeatsPerBar = getBeatsFromTimeSignature(selected);

                // Cải tiến: Luôn cập nhật lại số cột ngay khi bấm chọn nhịp mới (Hỗ trợ 6/8 tuyệt hảo)
                recreateBeatColumns(currentBeatsPerBar);

                if (isPlaying) {
                    stopPreview();
                    startPreview();
                }
            }
        });

        // Volume
        SeekBar volumeSlider = view.findViewById(R.id.metronome_volume_slider);
        final TextView volumePercent = view.findViewById(R.id.metronome_volume_percent);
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
                if (isPlaying) stopPreview();
            }
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // BPM Controls
        SeekBar bpmSeekBar = view.findViewById(R.id.metronome_bpm_slider);
        final TextView bpmValueText = view.findViewById(R.id.metronome_bpm_value);

        View btnMinus = view.findViewById(R.id.btn_bpm_minus);
        View btnPlus = view.findViewById(R.id.btn_bpm_plus);
        playPauseButton = view.findViewById(R.id.btn_play_pause);

        int bpmMin = 40;
        int bpmMax = 240;
        bpmSeekBar.setMax(bpmMax - bpmMin);
        bpmSeekBar.setProgress(currentBpm - bpmMin);
        bpmValueText.setText(String.valueOf(currentBpm));

        SeekBar.OnSeekBarChangeListener bpmListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    currentBpm = bpmMin + progress;
                    bpmValueText.setText(String.valueOf(currentBpm));
                    if (isPlaying) {
                        stopPreview();
                        startPreview();
                    }
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };
        bpmSeekBar.setOnSeekBarChangeListener(bpmListener);

        btnMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int newBpm = currentBpm - 1;
                if (newBpm >= bpmMin) {
                    currentBpm = newBpm;
                    bpmSeekBar.setProgress(currentBpm - bpmMin);
                    bpmValueText.setText(String.valueOf(currentBpm));
                    if (isPlaying) {
                        stopPreview();
                        startPreview();
                    }
                }
            }
        });

        btnPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int newBpm = currentBpm + 1;
                if (newBpm <= bpmMax) {
                    currentBpm = newBpm;
                    bpmSeekBar.setProgress(currentBpm - bpmMin);
                    bpmValueText.setText(String.valueOf(currentBpm));
                    if (isPlaying) {
                        stopPreview();
                        startPreview();
                    }
                }
            }
        });

        playPauseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPlaying) {
                    stopPreview();
                } else {
                    startPreview();
                }
            }
        });

        beatContainer = view.findViewById(R.id.beat_indicator_container);
        recreateBeatColumns(currentBeatsPerBar);

        // Save
        View btnSave = view.findViewById(R.id.btn_save_metronome);
        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(dialog -> {
            stopPreview();
            activity.resetDialogState();
        });
        final AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
            }
        });

        adapter = new MetronomeAdapter(activity, currentKey, selectedKey, new OnItemSelectedListener() {
            @Override
            public void onItemSelected(int key) {
                selectedKey = key;
                if (!isPlaying) {
                    playSingleBeat(key, selectedVolume);
                }
                adapter.setSelectedKey(key);
                adapter.notifyDataSetChanged();
            }
        });
        recyclerView.setAdapter(adapter);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
        TGDialogUIUtils.applyStandardSize(activity, dialog);
    }

    private int getBeatsFromTimeSignature(String ts) {
        switch (ts) {
            case "2/4": return 2;
            case "3/4": return 3;
            case "4/4": return 4;
            case "6/8": return 6;
            default: return 4;
        }
    }

    // Cải tiến: Thiết lập bo góc 4dp cho từng thanh nhịp thông qua GradientDrawable
    private void recreateBeatColumns(int beats) {
        if (beatContainer == null) return;
        beatContainer.removeAllViews();
        beatColumns = new View[beats];
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        params.setMargins(6, 0, 6, 0);

        int cornerRadius = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 4, currentActivity.getResources().getDisplayMetrics());

        for (int i = 0; i < beats; i++) {
            View column = new View(currentActivity);
            column.setLayoutParams(params);

            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.RECTANGLE);
            shape.setCornerRadius(cornerRadius);
            shape.setColor(Color.parseColor("#444444"));

            column.setBackground(shape);
            beatContainer.addView(column);
            beatColumns[i] = column;
        }
    }

    // Cải tiến: Đồng bộ giữ nguyên bo góc khi thanh nhịp nhấp nháy chuyển màu sáng
    private void updateBeatIndicator(int beatIndex) {
        if (beatColumns == null) return;
        int cornerRadius = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 4, currentActivity.getResources().getDisplayMetrics());

        for (int i = 0; i < beatColumns.length; i++) {
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.RECTANGLE);
            shape.setCornerRadius(cornerRadius);

            if (i == beatIndex) {
                int color = (i == 0) ? Color.parseColor("#FF8800") : Color.parseColor("#FFB347");
                shape.setColor(color);
            } else {
                shape.setColor(Color.parseColor("#444444"));
            }
            beatColumns[i].setBackground(shape);
        }
    }

    private void startPreview() {
        if (isPlaying) return;
        isPlaying = true;
        playPauseButton.setIconResource(R.drawable.cg_pause);
        currentBeatIndex = 0;
        recreateBeatColumns(currentBeatsPerBar);
        // KHÔNG gọi updateBeatIndicator ở đây nữa
        loopHandler = new Handler(Looper.getMainLooper());
        scheduleBeat();
    }

    private void stopPreview() {
        if (loopHandler != null) {
            loopHandler.removeCallbacks(previewRunnable);
            loopHandler = null;
        }
        isPlaying = false;
        playPauseButton.setIconResource(R.drawable.cg_play);
        if (beatColumns != null) {
            int cornerRadius = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 4, currentActivity.getResources().getDisplayMetrics());
            for (View v : beatColumns) {
                GradientDrawable shape = new GradientDrawable();
                shape.setShape(GradientDrawable.RECTANGLE);
                shape.setCornerRadius(cornerRadius);
                shape.setColor(Color.parseColor("#444444"));
                v.setBackground(shape);
            }
        }
    }

    private void scheduleBeat() {
        final int intervalMs = 60000 / currentBpm;
        previewRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isPlaying) return;
                // 1. Cập nhật thanh nhịp cho cột HIỆN TẠI (trước khi phát)
                updateBeatIndicator(currentBeatIndex);
                // 2. Chọn key: phách mạnh (cột 0) dùng selectedKey, còn lại dùng selectedKey - 1
                int keyToPlay = (currentBeatIndex == 0) ? selectedKey : Math.max(0, selectedKey - 1);//TODO cập nhập tiếng phách mạnh khác với các phác còn lại
                playSingleBeat(keyToPlay, selectedVolume);
                // 3. Tăng chỉ số cho lần phát tiếp theo
                currentBeatIndex = (currentBeatIndex + 1) % currentBeatsPerBar;
                loopHandler.postDelayed(this, intervalMs);
            }
        };
        loopHandler.postDelayed(previewRunnable, 0);
    }

    private void playSingleBeat(int key, int volumePercent) {
        if (currentActivity == null) return;
        try {
            final MidiPlayer player = MidiPlayer.getInstance(currentActivity.findContext());
            int percChannel = player.getPercussionChannelId();
            // TAM THOI (T100) - go sau khi do xong
            String cgRouted;
            String cgRouterIds;
            try {
                cgRouted = String.valueOf(player.getChannelRouter().getMidiChannel(percChannel) != null);
                cgRouterIds = String.valueOf(player.getChannelRouter().getMidiChannelIds());
            } catch (Throwable t) {
                cgRouted = "routedUnknown";
                cgRouterIds = "routerIdsUnknown";
            }
            int cgSongChannels = -1;
            try { cgSongChannels = player.getSong().countChannels(); } catch (Throwable ignored) {}
            android.util.Log.i("CGMETRO", "percChannel=" + percChannel + " | transmitter=" + (player.getOutputTransmitter() != null) + " | routed=" + cgRouted + " | routerIds=" + cgRouterIds + " | songChannels=" + cgSongChannels); // TAM THOI (T100)
            if (percChannel >= 0 && player.getOutputTransmitter() != null) {
                int calculatedVelocity = 100 * volumePercent / 100;
                calculatedVelocity = Math.max(1, Math.min(127, calculatedVelocity));
                final int velocityFinal = calculatedVelocity;
                player.getOutputTransmitter().sendNoteOn(percChannel, key, velocityFinal, -1, false);
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            player.getOutputTransmitter().sendNoteOff(percChannel, key, velocityFinal, -1, false);
                        } catch (Exception ignored) {}
                    }
                }, 80);
            } else {
                android.util.Log.i("CGMETRO", "CGMETRO bo qua: dieu kien if khong thoa"); // TAM THOI (T100) - go sau khi do xong
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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
            holder.checkedTextView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemSelected(key);
                }
            });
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