package app.chickenguitar.android.drawer.main;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import app.chickenguitar.android.R;

import java.util.ArrayList;
import java.util.List;

public class TGMainDrawerFileListAdapter extends TGMainDrawerListAdapter {

	private List<TGMainDrawerFileAction> actions;

	public TGMainDrawerFileListAdapter(TGMainDrawer mainDrawer) {
		super(mainDrawer);

		this.createActions();
	}

	/**
	 * T120b: moi muc gio co mot icon va MOT DONG giai thich. Dong giai thich
	 * viet cho nguoi khong ranh may tinh - no noi viec gi XAY RA, khong nhac
	 * lai ten muc.
	 */
	public void createActions() {
		this.actions = new ArrayList<TGMainDrawerFileAction>();
		this.actions.add(new TGMainDrawerFileAction(R.string.action_file_new, R.drawable.cg_plus, R.string.action_file_new_desc, getMainDrawer().getActionHandler().createNewFileAction()));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_file_open, R.drawable.cg_folder_open, R.string.action_file_open_desc, getMainDrawer().getActionHandler().createOpenFileAction()));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_file_save, R.drawable.cg_save, R.string.action_file_save_desc, getMainDrawer().getActionHandler().createSaveFileAction()));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_file_save_as, R.drawable.cg_copy, R.string.action_file_save_as_desc, getMainDrawer().getActionHandler().createSaveFileAsAction()));
	}

	@Override
	public int getCount() {
		return this.actions.size();
	}

	@Override
	public Object getItem(int position) {
		return this.actions.get(position);
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		TGMainDrawerFileAction action = this.actions.get(position);

		View view = (convertView != null ? convertView : getLayoutInflater().inflate(R.layout.view_main_drawer_file_item, parent, false));
		view.setOnClickListener(action.getProcessor());

		TextView titleView = (TextView) view.findViewById(R.id.main_drawer_file_item_title);
		titleView.setText(action.getLabel());

		TextView descriptionView = (TextView) view.findViewById(R.id.main_drawer_file_item_desc);
		descriptionView.setText(action.getDescription());

		ImageView iconView = (ImageView) view.findViewById(R.id.main_drawer_file_item_icon);
		iconView.setImageResource(action.getIcon());

		return view;
	}
}
