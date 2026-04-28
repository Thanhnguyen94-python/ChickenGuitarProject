package app.chickenguitar.android.view.channel;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.application.TGApplicationUtil;
import app.chickenguitar.android.view.util.TGProcess;
import app.chickenguitar.android.view.util.TGSyncProcessLocked;
import app.chickenguitar.document.TGDocumentManager;
import app.chickenguitar.editor.TGEditorManager;
import app.chickenguitar.song.models.TGChannel;
import app.chickenguitar.util.TGContext;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ListView;
import android.widget.RelativeLayout;

public class TGChannelListView extends RelativeLayout {

	private TGChannelActionHandler actionHandler;
	private TGProcess updateItemsProcess;

	public TGChannelListView(Context context, AttributeSet attrs) {
		super(context, attrs);

		this.actionHandler = new TGChannelActionHandler(this);
		this.createSyncProcesses();
	}

	public void onFinishInflate() {
		this.fillListView();
		this.addListeners();
		this.updateItems();
	}

	public void fillListView() {
		ListView listView = (ListView) findViewById(R.id.channel_list_items);
		listView.setAdapter(new TGChannelListAdapter(this));
	}

	public void addListeners() {
		TGEditorManager.getInstance(this.findContext()).addUpdateListener(new TGChannelEventListener(this));
	}

	public void updateItems() {
		List<TGChannel> channels = new ArrayList<TGChannel>();
		TGDocumentManager documentManager = TGDocumentManager.getInstance(this.findContext());
		if( documentManager.getSong() != null ) {
			Iterator<TGChannel> it = documentManager.getSong().getChannels();
			while( it.hasNext() ) {
				channels.add(it.next());
			}
		}
		this.refreshListView(channels);
	}

	public void refreshListView(List<TGChannel> channels) {
		ListView listView = (ListView) findViewById(R.id.channel_list_items);

		TGChannelListAdapter tgChannelListAdapter = ((TGChannelListAdapter) listView.getAdapter());
		tgChannelListAdapter.setChannels(channels);
		tgChannelListAdapter.notifyDataSetChanged();
	}

	public void fireUpdateProcess() {
		this.updateItemsProcess.process();
	}

	public TGContext findContext() {
		return TGApplicationUtil.findContext(this);
	}

	public TGActivity findActivity() {
		return (TGActivity) getContext();
	}

	public TGChannelActionHandler getActionHandler() {
		return actionHandler;
	}

	public void createSyncProcesses() {
		this.updateItemsProcess = new TGSyncProcessLocked(this.findContext(), new Runnable() {
			public void run() {
				updateItems();
			}
		});
	}
}
