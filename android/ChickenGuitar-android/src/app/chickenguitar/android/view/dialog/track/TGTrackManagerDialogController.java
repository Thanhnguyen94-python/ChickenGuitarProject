package app.chickenguitar.android.view.dialog.track;

import androidx.appcompat.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.manager.ads.AdManager;
import app.chickenguitar.android.manager.ads.PremiumStatusRepository;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.editor.action.track.TGAddNewTrackAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrackChannelDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrackStringCountDialogAction;
import app.chickenguitar.android.action.impl.dialog.TGOpenTrackTuningDialogAction;
import app.chickenguitar.editor.action.track.TGChangeTrackMuteAction;
import app.chickenguitar.editor.action.track.TGChangeTrackSoloAction;
import app.chickenguitar.editor.action.track.TGCloneTrackAction;
import app.chickenguitar.android.action.impl.track.TGGoToTrackAction;
import app.chickenguitar.editor.action.track.TGRemoveTrackAction;
import app.chickenguitar.song.managers.TGSongManager;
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

        // Xử lý banner quảng cáo
        FrameLayout bannerContainer = view.findViewById(R.id.adContainerDialog);
        PremiumStatusRepository premiumRepo = PremiumStatusRepository.getInstance(activity);

        if (!premiumRepo.isPremium().getValue()) {
            AdManager adManager = AdManager.getInstance(activity);
            AdView adView = adManager.createAndLoadBannerAdView(bannerContainer);
//			AdView adView = adManager.createBannerAdView(bannerContainer);
//			bannerContainer.addView(adView);
//			adView.loadAd(new AdRequest.Builder().build());
            bannerContainer.setVisibility(View.VISIBLE);
        } else {
            bannerContainer.setVisibility(View.GONE);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
        builder.setView(view);
        builder.setOnDismissListener(dialog -> activity.resetDialogState());
        final AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
        // điều chỉnh kích thước dialog
        TGDialogUIUtils.applyStandardSize(activity, dialog);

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
            final ImageButton soloBtn = holder.soloBtn;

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

            // Nut Solo: KHONG phai nut bam suong, no hien trang thai track.isSolo().
            updateSoloButton(soloBtn, track.isSolo());
            soloBtn.setOnClickListener(v -> {
                TGActionProcessor processor = new TGActionProcessor(tgContext, TGChangeTrackSoloAction.NAME);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
                processor.processOnCurrentThread();
                soloBtn.postDelayed(() -> updateSoloButton(soloBtn, track.isSolo()), 50);
            });

            final GestureDetector detector = new GestureDetector(activity, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    return true;
                }

                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    // Cham vao hang = chon be NAY roi mo trang cai dat cua no.
                    // Phai chon truoc: ba hop thoai Nhac cu / Len day / So dong
                    // doc be tu dialog context, ma dialog context mac dinh lay
                    // be cua con tro.
                    TGActionProcessor processor = new TGActionProcessor(tgContext, TGGoToTrackAction.NAME);
                    processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
                    processor.processOnCurrentThread();
                    notifyDataSetChanged();
                    showTrackSettingsDialog(track);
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

        /**
         * Cung khuon voi nut loa: doi HINH giua hai trang thai. Doi ca MAU nua
         * (cam colorPrimary khi dang solo) vi hai hinh "S trong vong tron" chi
         * khac nhau o do day net - mau moi la thu doc duoc khi nhin nhanh.
         */
        private void updateSoloButton(ImageButton btn, boolean isSolo) {
            btn.setImageResource(isSolo ? R.drawable.cg_solo_on : R.drawable.cg_solo_off);
            if (isSolo) {
                // dark_orange chu khong phai colorPrimary (#FF8F00): cam sang tren nen
                // sang cua hop thoai lam bieu tuong kho doc.
                btn.setColorFilter(ContextCompat.getColor(activity, R.color.dark_orange));
            } else {
                // Tra ve mau cua theme (app:tint trong layout) de nut Solo tat
                // trong CUNG MOT mau voi nut loa ben canh.
                btn.clearColorFilter();
            }
        }

        /**
         * Trang cai dat cua MOT be: Nhac cu - Len day (hoac So dong neu la be
         * go) - Ten - Nhan doi be.
         *
         * Vi sao gom vao day chu khong dung lai tab trinh don cu: nguoi dung da
         * mo Quan ly be ra de tim be, nen moi thu thuoc ve be nam ngay do la
         * ngan nhat; va them mot muc vao giao dien chinh thi roi.
         */
        private void showTrackSettingsDialog(final TGTrack track) {
            View view = LayoutInflater.from(activity).inflate(R.layout.dialog_track_settings, null);
            ((TextView) view.findViewById(R.id.track_settings_track_name)).setText(track.getName());

            TGDocumentManager documentManager = TGDocumentManager.getInstance(tgContext);
            TGSongManager songManager = documentManager.getSongManager();
            TGSong song = documentManager.getSong();
            // Be go khong co chuyen "len day" - no co so DONG tren khuong.
            // TGTrackMenu cu phan nhanh dung bang cau hoi nay, lam theo.
            final boolean percussion = (songManager != null && song != null
                    && songManager.isPercussionChannel(song, track.getChannelId()));

            if (percussion) {
                ((ImageView) view.findViewById(R.id.track_settings_icon_strings))
                        .setImageResource(R.drawable.cg_stack);
                ((TextView) view.findViewById(R.id.track_settings_label_strings))
                        .setText(R.string.action_track_change_string_count);
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
            builder.setView(view);
            builder.setOnDismissListener(d -> activity.resetDialogState());
            final AlertDialog dialog = builder.create();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            view.findViewById(R.id.track_settings_tile_channel).setOnClickListener(v -> {
                dialog.dismiss();
                openTrackPage(TGOpenTrackChannelDialogAction.NAME, track);
            });
            view.findViewById(R.id.track_settings_tile_strings).setOnClickListener(v -> {
                dialog.dismiss();
                openTrackPage(percussion
                        ? TGOpenTrackStringCountDialogAction.NAME
                        : TGOpenTrackTuningDialogAction.NAME, track);
            });
            view.findViewById(R.id.track_settings_tile_name).setOnClickListener(v -> {
                dialog.dismiss();
                // Dung lai dung hop thoai cua cu chi nhan dup - mot duong doi ten,
                // khong hai.
                showRenameDialog(track);
            });
            view.findViewById(R.id.track_settings_tile_clone).setOnClickListener(v -> {
                dialog.dismiss();
                TGActionProcessor processor = new TGActionProcessor(tgContext, TGCloneTrackAction.NAME);
                processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
                processor.processOnCurrentThread();
                new Handler(Looper.getMainLooper()).postDelayed(this::refreshData, 150);
            });

            dialog.show();
            TGDialogUIUtils.applyStandardSize(activity, dialog);
        }

        /**
         * Mo mot trong ba hop thoai thuoc ve be. Tu T43 chung la AlertDialog
         * cung khuon voi app (xem TGTrackSheet), KHONG con la trang toan man
         * hinh nua, nen GIU hop thoai Quan ly be mo o duoi: dong xong hop thoai
         * con la ve lai danh sach be, khong bi nem ra ban nhac.
         */
        private void openTrackPage(String actionName, TGTrack track) {
            TGActionProcessor processor = new TGActionProcessor(tgContext, actionName);
            processor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, track);
            processor.processOnCurrentThread();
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
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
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
            // điều chỉnh kích thước dialog
            TGDialogUIUtils.applyStandardSize(activity, dialog);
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
            ImageButton soloBtn;

            ViewHolder(View itemView) {
                super(itemView);
                checkedTextView = itemView.findViewById(R.id.track_name_checked);
                muteBtn = itemView.findViewById(R.id.btn_mute_track);
                soloBtn = itemView.findViewById(R.id.btn_solo_track);
            }
        }
    }

    private static class SwipeToDeleteCallback extends ItemTouchHelper.SimpleCallback {
        private final TrackAdapter adapter;
        private final Drawable icon;
        private final GradientDrawable background;

        SwipeToDeleteCallback(TGActivity activity, TrackAdapter adapter) {
            super(0, ItemTouchHelper.RIGHT);
            this.adapter = adapter;
            icon = AppCompatResources.getDrawable(activity, R.drawable.cg_trash);
            background = new GradientDrawable();
            background.setShape(GradientDrawable.RECTANGLE);
            background.setColor(ContextCompat.getColor(activity, R.color.error));
            float radius = 16 * activity.getResources().getDisplayMetrics().density;
            background.setCornerRadius(radius);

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
                        itemView.getLeft() + (int) dX + 20, itemView.getBottom());
                background.draw(c);
                int iconLeft = itemView.getLeft() + iconMargin;
                int iconTop = itemView.getTop() + (itemView.getHeight() - icon.getIntrinsicHeight()) / 2;
                icon.setBounds(iconLeft, iconTop, iconLeft + icon.getIntrinsicWidth(), iconTop + icon.getIntrinsicHeight());
                icon.draw(c);
            }
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    }
}