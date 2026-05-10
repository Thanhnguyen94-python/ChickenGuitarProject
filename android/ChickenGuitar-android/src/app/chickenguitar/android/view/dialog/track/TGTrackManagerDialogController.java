package app.chickenguitar.android.view.dialog.track;

import android.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.track.TGAddNewTrackAction;
import app.chickenguitar.editor.action.track.TGChangeTrackMuteAction;
import app.chickenguitar.android.action.impl.track.TGGoToTrackAction;
import app.chickenguitar.editor.action.track.TGRemoveTrackAction;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;
import app.chickenguitar.util.TGContext;

public class TGTrackManagerDialogController implements TGDialogController {

    @Override
    public void showDialog(final TGActivity activity, final TGDialogContext context) {
        final TGSong song = TGDocumentManager.getInstance(activity.findContext()).getSong();
        if (song == null) return;

        final List<TGTrack> tracks = new ArrayList<>();
        Iterator<TGTrack> it = song.getTracks();
        while (it.hasNext()) {
            tracks.add(it.next());
        }
        if (tracks.isEmpty()) return;

        LayoutInflater inflater = LayoutInflater.from(activity);
        View view = inflater.inflate(R.layout.dialog_track_manager, null);

        RecyclerView recyclerView = view.findViewById(R.id.track_recycler_view);
        ImageButton addTrackBtn = view.findViewById(R.id.btn_add_track);
        final TrackAdapter adapter = new TrackAdapter(activity, tracks);
        recyclerView.setLayoutManager(new LinearLayoutManager(activity));
        recyclerView.setAdapter(adapter);

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new SwipeToDeleteCallback(activity, adapter));
        itemTouchHelper.attachToRecyclerView(recyclerView);

        addTrackBtn.setOnClickListener(v -> {
            TGActionProcessor processor = new TGActionProcessor(activity.findContext(), TGAddNewTrackAction.NAME);
            processor.processOnCurrentThread();
            new Handler(Looper.getMainLooper()).postDelayed(adapter::refreshData, 100);
        });

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(dialog -> activity.resetDialogState());
        final AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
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

            // Thiết lập độ mờ cho nền phía sau
            params.dimAmount = 0.55f;

            dialog.getWindow().setAttributes(params);
        }

    }

    private static class TrackAdapter extends RecyclerView.Adapter<TrackAdapter.ViewHolder> {
        private final TGActivity activity;
        private final List<TGTrack> tracks;
        private final TGContext tgContext;

        TrackAdapter(TGActivity activity, List<TGTrack> tracks) {
            this.activity = activity;
            this.tracks = tracks;
            this.tgContext = activity.findContext();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_track_manager, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            final TGTrack track = tracks.get(position);
            if (track == null) return;

            final CheckedTextView checkedTextView = holder.checkedTextView;
            final ImageButton muteBtn = holder.muteBtn;

            TGTrack currentTrack = TGSongViewController.getInstance(tgContext).getCaret().getTrack();
            boolean isSelected = (currentTrack != null && currentTrack.equals(track));
            checkedTextView.setChecked(isSelected);
            checkedTextView.setText(track.getName());

            updateMuteButton(muteBtn, track.isMute());
            muteBtn.setOnClickListener(v -> {
                TGActionProcessor processor = new TGActionProcessor(tgContext, TGChangeTrackMuteAction.NAME);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
                processor.processOnCurrentThread();
                muteBtn.postDelayed(() -> updateMuteButton(muteBtn, track.isMute()), 50);
            });

            final GestureDetector detector = new GestureDetector(activity, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    return true;
                }

                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    TGActionProcessor processor = new TGActionProcessor(tgContext, TGGoToTrackAction.NAME);
                    processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
                    processor.processOnCurrentThread();
                    notifyDataSetChanged();
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    showRenameDialog(track);
                    return true;
                }
            });
            checkedTextView.setOnTouchListener((v, event) -> detector.onTouchEvent(event));
        }

        @Override
        public int getItemCount() {
            return tracks.size();
        }

        private void updateMuteButton(ImageButton btn, boolean isMuted) {
            btn.setImageResource(isMuted ? R.drawable.cg_speaker_slash : R.drawable.cg_speaker_high);
        }

        private void showRenameDialog(final TGTrack track) {
            LayoutInflater inflater = LayoutInflater.from(activity);
            View view = inflater.inflate(R.layout.view_track_name_dialog, null);

            final EditText input = view.findViewById(R.id.track_name_dlg_name_value);
            input.setText(track.getName());

            AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
            builder.setView(view);
            builder.setOnDismissListener(dialog -> activity.resetDialogState());
            final AlertDialog dialog = builder.create();
            Button okButton = view.findViewById(R.id.btn_ok);
            okButton.setOnClickListener(v -> {
                String newName = input.getText().toString().trim();
                if (!newName.isEmpty() && !newName.equals(track.getName())) {
                    track.setName(newName);
                    TGEditorManager.getInstance(tgContext).updateSong();
                    notifyDataSetChanged(); // Cập nhật tên trong danh sách ngay lập tức
                }
                activity.resetDialogState();
                dialog.dismiss();
            });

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
                    params.width = (int) (screenWidth * 0.85f);
                } else {
                    // Nếu màn hình lớn hơn 320dp: Chiếm 60% màn hình
                    params.width = (int) (screenWidth * 0.55f);
                }

                // Giữ chiều cao tự co dãn theo nội dung
                params.height = WindowManager.LayoutParams.WRAP_CONTENT;

                // Thiết lập độ mờ cho nền phía sau
                params.dimAmount = 0.75f;

                dialog.getWindow().setAttributes(params);
            }
        }

        public void refreshData() {
            tracks.clear();
            TGSong song = TGDocumentManager.getInstance(tgContext).getSong();
            if (song != null) {
                Iterator<TGTrack> it = song.getTracks();
                while (it.hasNext()) {
                    tracks.add(it.next());
                }
            }
            notifyDataSetChanged();
        }

        void removeTrack(int position) {
            final int currentSize = tracks.size();
            final TGTrack trackToRemove = tracks.get(position);

            TGActionProcessor removeProcessor = new TGActionProcessor(tgContext, TGRemoveTrackAction.NAME);
            removeProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, trackToRemove);
            removeProcessor.processOnCurrentThread();

            tracks.remove(position);
            notifyItemRemoved(position);

            if (currentSize == 1) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    TGActionProcessor addProcessor = new TGActionProcessor(tgContext, TGAddNewTrackAction.NAME);
                    addProcessor.processOnCurrentThread();
                    new Handler(Looper.getMainLooper()).postDelayed(this::refreshData, 100);
                }, 100);
            }
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            CheckedTextView checkedTextView;
            ImageButton muteBtn;

            ViewHolder(View itemView) {
                super(itemView);
                checkedTextView = itemView.findViewById(R.id.track_name_checked);
                muteBtn = itemView.findViewById(R.id.btn_mute_track);
            }
        }
    }

    private static class SwipeToDeleteCallback extends ItemTouchHelper.SimpleCallback {
        private final TrackAdapter adapter;
        private final Drawable icon;
        private final ColorDrawable background;

        SwipeToDeleteCallback(TGActivity activity, TrackAdapter adapter) {
            super(0, ItemTouchHelper.RIGHT);
            this.adapter = adapter;
            icon = AppCompatResources.getDrawable(activity, R.drawable.cg_trash);
            background = new ColorDrawable(ContextCompat.getColor(activity, android.R.color.holo_red_dark));
        }

        @Override
        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder,
                              @NonNull RecyclerView.ViewHolder target) {
            return false;
        }

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
            int position = viewHolder.getAdapterPosition();
            adapter.removeTrack(position);
        }

        @Override
        public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                @NonNull RecyclerView.ViewHolder viewHolder,
                                float dX, float dY, int actionState, boolean isCurrentlyActive) {
            View itemView = viewHolder.itemView;
            int iconMargin = (itemView.getHeight() - icon.getIntrinsicHeight()) / 2;

            if (dX > 0) {
                background.setBounds(itemView.getLeft(), itemView.getTop(),
                        itemView.getLeft() + (int) dX, itemView.getBottom());
                background.draw(c);
                icon.setBounds(itemView.getLeft() + iconMargin, itemView.getTop() + iconMargin,
                        itemView.getLeft() + iconMargin + icon.getIntrinsicWidth(),
                        itemView.getBottom() - iconMargin);
                icon.draw(c);
            }
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    }
}