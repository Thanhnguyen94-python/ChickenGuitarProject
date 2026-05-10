package app.chickenguitar.android.drawer.main;

import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckedTextView;
import android.widget.ImageButton;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGProcess;
import app.chickenguitar.android.view.util.TGSyncProcessLocked;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.editor.action.track.TGChangeTrackMuteAction;
import app.chickenguitar.event.TGEventListener;
import app.chickenguitar.song.models.TGSong;
import app.chickenguitar.song.models.TGTrack;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TGMainDrawerTrackListAdapter extends TGMainDrawerListAdapter {

	private TGTrack selection;
	private TGEventListener eventListener;
	private List<TGMainDrawerTrackListItem> items;
	private TGProcess updateSelectionProcess;
	private TGProcess updateTracksProcess;

	public TGMainDrawerTrackListAdapter(TGMainDrawer mainDrawer) {
		super(mainDrawer);

		this.items = new ArrayList<TGMainDrawerTrackListItem>();
		this.eventListener = new TGMainDrawerTrackListListener(this);
		this.createSyncProcesses();
		this.processUpdateSelection();
	}

	@Override
	public int getCount() {
		return this.items.size();
	}

	@Override
	public Object getItem(int position) {
		if( position >= 0 && position < this.items.size() ) {
			return this.items.get(position);
		}
		return null;
	}
	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		TGMainDrawerTrackListItem item = (TGMainDrawerTrackListItem) getItem(position);
		if (item == null) return convertView;

		View view = convertView;
		if (view == null) {
			view = getLayoutInflater().inflate(R.layout.view_main_drawer_check_item, parent, false);
		}

		// Cần giữ lại onClick cho toàn item (chuyển đến track)
		view.setOnClickListener(getMainDrawer().getActionHandler().createGoToTrackAction(item.getTrack()));

		// Nếu cần long click vẫn giữ (ví dụ đổi tên) thì thêm lại
		view.setOnLongClickListener(getMainDrawer().getActionHandler().createOpenTrackNameDialogAction(item.getTrack()));

		CheckedTextView checkedTextView = view.findViewById(R.id.main_drawer_check_item);
		checkedTextView.setText(item.getLabel());
		checkedTextView.setChecked(Boolean.TRUE.equals(item.getSelected()));

		ImageButton muteBtn = view.findViewById(R.id.btn_mute_track);
		// Cập nhật icon dựa trên trạng thái mute hiện tại
		boolean isMuted = item.getTrack().isMute();
		muteBtn.setImageResource(isMuted ? R.drawable.cg_speaker_slash : R.drawable.cg_speaker_high);
		// Xử lý click mute
		muteBtn.setOnClickListener(v -> {
			// Dùng TGChangeTrackMuteAction để toggle mute
			TGActionProcessorListener action = getMainDrawer().getActionHandler()
					.createAction(TGChangeTrackMuteAction.NAME);
			action.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_TRACK, item.getTrack());
			action.process();
			// Sau khi action chạy, adapter sẽ nhận sự kiện cập nhật (qua event listener)
			// và tự động refresh lại view (cập nhật icon)
		});

		return view;
	}


	private boolean isUpdateRequired() {
		TGSong song = TGDocumentManager.getInstance(getMainDrawer().findContext()).getSong();
		if( song != null ) {
			int count = song.countTracks();
			if( count != this.getCount()) {
				return true;
			}
			for(int i = 0 ; i < count ; i++) {
				TGTrack track = song.getTrack(i);
				TGMainDrawerTrackListItem item = (TGMainDrawerTrackListItem) this.getItem(i);
				if( track == null || item == null ) {
					return true;
				}

				// Order changed
				if(!track.equals(item.getTrack())) {
					return true;
				}

				// Name changed
				if(!track.getName().equals(item.getLabel())) {
					return true;
				}

				// Selection changed
				if(!Boolean.valueOf(this.isSelected(track)).equals(item.getSelected())) {
					return true;
				}
			}
		}
		return false;
	}

	private boolean isSelected(TGTrack track) {
		return (this.selection != null && track != null && this.selection.equals(track) );
	}

	private void updateTrackItems() {
		this.items.clear();

		TGSong song = TGDocumentManager.getInstance(getMainDrawer().findContext()).getSong();
		if( song != null ) {
			Iterator<TGTrack> tracks = song.getTracks();
			while(tracks.hasNext()) {
				TGTrack track = tracks.next();

				TGMainDrawerTrackListItem item = new TGMainDrawerTrackListItem();
				item.setTrack(track);
				item.setLabel(track.getName());
				item.setSelected(isSelected(track));
				this.items.add(item);
			}
		}
	}

	private void updateSelection() {
		this.selection = TGSongViewController.getInstance(getMainDrawer().findContext()).getCaret().getTrack();
		if( this.isUpdateRequired() ) {
			this.updateTracks();
		}
	}

	private void updateTracks() {
		this.updateTrackItems();
		this.notifyDataSetChanged();
	}

	private void createSyncProcesses() {
		this.updateSelectionProcess = new TGSyncProcessLocked(this.getMainDrawer().findContext(), new Runnable() {
			public void run() {
				TGMainDrawerTrackListAdapter.this.updateSelection();
			}
		});

		this.updateTracksProcess = new TGSyncProcessLocked(this.getMainDrawer().findContext(), new Runnable() {
			public void run() {
				TGMainDrawerTrackListAdapter.this.updateTracks();
			}
		});
	}

	public void processUpdateSelection() {
		this.updateSelectionProcess.process();
	}

	public void processUpdateTracks() {
		this.updateTracksProcess.process();
	}

	public void attachListeners() {
		TGEditorManager.getInstance(getMainDrawer().findContext()).addUpdateListener(this.eventListener);
	}

	public void detachListeners() {
		TGEditorManager.getInstance(getMainDrawer().findContext()).removeUpdateListener(this.eventListener);
	}
}
