package app.chickenguitar.android.drawer.main;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import app.chickenguitar.android.R;
import app.chickenguitar.android.menu.controller.impl.contextual.TGBeatMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGCompositionMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGDurationMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGEditMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGEffectMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGMeasureMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGTrackMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGTransportMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGVelocityMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGViewMenu;

import java.util.ArrayList;
import java.util.List;

public class TGMainDrawerToolsListAdapter extends TGMainDrawerListAdapter {

	private List<TGMainDrawerFileAction> actions;

	public TGMainDrawerToolsListAdapter(TGMainDrawer mainDrawer) {
		super(mainDrawer);

		this.createActions();
	}

	public void createActions() {
		this.actions = new ArrayList<TGMainDrawerFileAction>();
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_edit, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGEditMenu(getMainDrawer().findActivity()))));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_view, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGViewMenu(getMainDrawer().findActivity()))));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_composition, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGCompositionMenu(getMainDrawer().findActivity()))));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_track, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGTrackMenu(getMainDrawer().findActivity()))));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_measure, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGMeasureMenu(getMainDrawer().findActivity()))));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_beat, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGBeatMenu(getMainDrawer().findActivity()))));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_duration, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGDurationMenu(getMainDrawer().findActivity()))));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_dynamic, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGVelocityMenu(getMainDrawer().findActivity()))));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_effects, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGEffectMenu(getMainDrawer().findActivity()))));
		this.actions.add(new TGMainDrawerFileAction(R.string.action_menu_transport, getMainDrawer().getActionHandler().createContextMenuActionProcessor(new TGTransportMenu(getMainDrawer().findActivity()))));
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

		View view = (convertView != null ? convertView : getLayoutInflater().inflate(R.layout.view_main_drawer_text_item, parent, false));
		view.setOnClickListener(action.getProcessor());

		TextView textView = (TextView) view.findViewById(R.id.main_drawer_text_item);
		textView.setText(action.getLabel());
		
		// Set an icon based on the tool
		int iconResId = getIconForTool(action.getLabel());
		if (iconResId != 0) {
		    textView.setCompoundDrawablesWithIntrinsicBounds(iconResId, 0, 0, 0);
		    textView.setCompoundDrawablePadding(20);
		}

		return view;
	}
	
	private int getIconForTool(int labelResId) {
	    if (labelResId == R.string.action_menu_edit) return R.drawable.ic_edit_white_24dp;
	    if (labelResId == R.string.action_menu_effects) return R.drawable.ic_effect_vibrato_white_24dp;
	    if (labelResId == R.string.action_menu_transport) return R.drawable.ic_play_circle_outline_white_32dp;
	    if (labelResId == R.string.action_menu_view) return R.drawable.ic_home_white_24dp;
	    return 0;
	}
}
