package app.chickenguitar.android.menu.controller.impl.fragment;

import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.TGActionProcessorListener;
import app.chickenguitar.android.action.impl.gui.TGOpenDialogAction;
import app.chickenguitar.android.action.impl.gui.TGOpenFragmentAction;
import app.chickenguitar.android.action.impl.gui.TGOpenMenuAction;
import app.chickenguitar.android.action.impl.transport.TGTransportPlayAction;
import app.chickenguitar.android.action.impl.view.TGToggleTabKeyboardAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.activity.TGActivityController;
import app.chickenguitar.android.fragment.TGFragmentController;
import app.chickenguitar.android.menu.controller.TGMenuController;
import app.chickenguitar.android.menu.controller.impl.contextual.TGBeatMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGCompositionMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGDurationMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGEditMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGEffectMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGMeasureMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGTrackMenu;
import app.chickenguitar.android.menu.controller.impl.contextual.TGVelocityMenu;
import app.chickenguitar.android.menu.util.TGToggleStyledIconHandler;
import app.chickenguitar.android.menu.util.TGToggleStyledIconHelper;
import app.chickenguitar.editor.action.edit.TGRedoAction;
import app.chickenguitar.editor.action.edit.TGUndoAction;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.util.TGContext;
import app.chickenguitar.util.singleton.TGSingletonFactory;
import app.chickenguitar.util.singleton.TGSingletonUtil;

public class TGMainMenu implements TGMenuController {

	private TGContext context;
	private TGToggleStyledIconHelper styledIconHelper;

	private TGMainMenu(TGContext context) {
		this.context = context;
		this.styledIconHelper = new TGToggleStyledIconHelper(context);
		this.fillStyledIconHandlers();
	}

	public void inflate(Menu menu, MenuInflater inflater) {
		inflater.inflate(R.menu.menu_main, menu);
		this.initializeItems(menu);
		this.styledIconHelper.initialize(this.getActivity(), menu);

		// Ép hiển thị Icon và xóa bỏ Tinting ngay sau khi inflate
		this.forceShowIcons(menu);
	}

	private void forceShowIcons(Menu menu) {
		if (menu != null) {
			// 1. Ép hiển thị icon trong Overflow Menu (Reflection)
			if (menu.getClass().getSimpleName().equals("MenuBuilder")) {
				try {
					java.lang.reflect.Method m = menu.getClass().getDeclaredMethod("setOptionalIconsVisible", boolean.class);
					m.setAccessible(true);
					m.invoke(menu, true);
				} catch (Exception e) { /* Ignore */ }
			}

			// 2. Vô hiệu hóa Tinting để giữ màu gốc của Icon
			for (int i = 0; i < menu.size(); i++) {
				MenuItem item = menu.getItem(i);
				if (item.getIcon() != null) {
					item.getIcon().mutate();
					item.getIcon().setTintList(null);
				}
			}
		}
	}

	public void initializeItems(Menu menu) {
		menu.findItem(R.id.action_undo).setOnMenuItemClickListener(createActionProcessor(TGUndoAction.NAME));
		menu.findItem(R.id.action_redo).setOnMenuItemClickListener(createActionProcessor(TGRedoAction.NAME));
		menu.findItem(R.id.action_tab_keyboard_toggle).setOnMenuItemClickListener(createActionProcessor(TGToggleTabKeyboardAction.NAME));
		menu.findItem(R.id.action_transport_play).setOnMenuItemClickListener(createActionProcessor(TGTransportPlayAction.NAME));
		menu.findItem(R.id.action_menu_edit).setOnMenuItemClickListener(createContextMenuActionProcessor(new TGEditMenu(getActivity())));
		menu.findItem(R.id.action_menu_composition).setOnMenuItemClickListener(createContextMenuActionProcessor(new TGCompositionMenu(getActivity())));
		menu.findItem(R.id.action_menu_track).setOnMenuItemClickListener(createContextMenuActionProcessor(new TGTrackMenu(getActivity())));
		menu.findItem(R.id.action_menu_measure).setOnMenuItemClickListener(createContextMenuActionProcessor(new TGMeasureMenu(getActivity())));
		menu.findItem(R.id.action_menu_beat).setOnMenuItemClickListener(createContextMenuActionProcessor(new TGBeatMenu(getActivity())));
		menu.findItem(R.id.action_menu_duration).setOnMenuItemClickListener(createContextMenuActionProcessor(new TGDurationMenu(getActivity())));
		menu.findItem(R.id.action_menu_dynamic).setOnMenuItemClickListener(createContextMenuActionProcessor(new TGVelocityMenu(getActivity())));
		menu.findItem(R.id.action_menu_effects).setOnMenuItemClickListener(createContextMenuActionProcessor(new TGEffectMenu(getActivity())));
//		menu.findItem(R.id.action_menu_settings).setOnMenuItemClickListener(createFragmentActionProcessor(new TGPreferencesFragmentController()));
//		menu.findItem(R.id.action_menu_shortcuts_help).setOnMenuItemClickListener(createDialogActionProcessor(new TGShortcutsHelpDialogController()));
	}

	public void fillStyledIconHandlers() {
		this.styledIconHelper.addHandler(this.createStyledIconTransportHandler());
	}

	public TGToggleStyledIconHandler createStyledIconTransportHandler() {
		return new TGToggleStyledIconHandler() {

			public Integer getMenuItemId() {
				return R.id.action_transport_play;
			}

			public Integer resolveStyle() {
				boolean running = MidiPlayer.getInstance(getContext()).isRunning();
				return (running ? R.style.TGImageButton_Pause : R.style.TGImageButton_Play);
			}
		};
	}

	public TGActionProcessorListener createActionProcessor(String actionId) {
		return new TGActionProcessorListener(getContext(), actionId);
	}

	public TGActionProcessorListener createDialogActionProcessor(TGFragmentController<?> controller) {
		TGActionProcessorListener tgActionProcessor = new TGActionProcessorListener(getContext(), TGOpenDialogAction.NAME);
		tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_CONTROLLER, controller);
		tgActionProcessor.setAttribute(TGOpenDialogAction.ATTRIBUTE_DIALOG_ACTIVITY, getActivity());
		return tgActionProcessor;
	}

	public TGActionProcessorListener createFragmentActionProcessor(TGFragmentController<?> controller) {
		TGActionProcessorListener tgActionProcessor = new TGActionProcessorListener(getContext(), TGOpenFragmentAction.NAME);
		tgActionProcessor.setAttribute(TGOpenFragmentAction.ATTRIBUTE_CONTROLLER, controller);
		tgActionProcessor.setAttribute(TGOpenFragmentAction.ATTRIBUTE_ACTIVITY, getActivity());
		return tgActionProcessor;
	}

	public TGActionProcessorListener createContextMenuActionProcessor(TGMenuController controller) {
		TGActionProcessorListener tgActionProcessor = new TGActionProcessorListener(getContext(), TGOpenMenuAction.NAME);
		tgActionProcessor.setAttribute(TGOpenMenuAction.ATTRIBUTE_MENU_CONTROLLER, controller);
		tgActionProcessor.setAttribute(TGOpenMenuAction.ATTRIBUTE_MENU_ACTIVITY, getActivity());
		return tgActionProcessor;
	}

	public TGContext getContext() {
		return context;
	}

	public TGActivity getActivity() {
		return TGActivityController.getInstance(this.context).getActivity();
	}

	public static TGMainMenu getInstance(TGContext context) {
		return TGSingletonUtil.getInstance(context, TGMainMenu.class.getName(), new TGSingletonFactory<TGMainMenu>() {
			public TGMainMenu createInstance(TGContext context) {
				return new TGMainMenu(context);
			}
		});
	}
}
