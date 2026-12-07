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
import app.chickenguitar.android.mode.TGModeManager;
import app.chickenguitar.android.view.dialog.info.TGAboutDialogController;
import app.chickenguitar.android.view.dialog.language.TGLanguageDialogController;
import app.chickenguitar.android.view.dialog.info.TGShortcutsHelpDialogController;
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

		this.applyMode(menu);
	}

	/**
	 * T57 - ba muc SUA NHAC cua thanh chinh chi song o che do Soan.
	 *
	 * <p>Hoan tac / Lam lai / Ban phim so deu dan toi mot lenh mang co "sua tai
	 * lieu", nen o Xem va Phat chung bi {@code TGModeEditGateInterceptor} tu
	 * choi - bam vao chi lam chip che do nhap nhay. Mot nut khong bao gio an
	 * duoc thi khong nen chiem cho.
	 *
	 * <p>Cau tra loi "che do nay co sua duoc khong" lay tu
	 * {@code TGAppMode.isEditable()} - cho duy nhat tra loi cau do trong app.
	 * O day KHONG viet danh sach che do.
	 *
	 * <p>Ham chay lai moi lan {@code invalidateOptionsMenu()} duoc goi;
	 * {@code TGActivity.applyModeChrome} goi no o moi lan doi che do.
	 */
	private void applyMode(Menu menu) {
		boolean editable = TGModeManager.getInstance(this.context).getMode().isEditable();
		this.setVisibleIfPresent(menu, R.id.action_undo, editable);
		this.setVisibleIfPresent(menu, R.id.action_redo, editable);
		this.setVisibleIfPresent(menu, R.id.action_tab_keyboard_toggle, editable);
	}

	private void setVisibleIfPresent(Menu menu, int itemId, boolean visible) {
		MenuItem item = menu.findItem(itemId);
		if( item != null ) {
			item.setVisible(visible);
		}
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
			//
			// T106 - MIEN BA MUC TRAN KHOI VIEC XOA MAU NHUOM.
			// Ba muc tran (ba cham) nam tren nen popup doi theo che do sang/toi,
			// nen icon cua chung PHAI doi mau theo; con cac muc hien thang tren
			// thanh cong cu nam tren nen go mau toi o CA HAI che do va dung dung
			// mau goc - vi the khoi nay van phai chay cho chung.
			//
			// Mau nhuom cua ba muc duoc mien do `app:iconTint="?attr/colorOnSurface"`
			// trong res/menu/menu_main.xml quy dinh (dat o T105). Hai cho nay di
			// voi nhau: goi setTintList(null) o day se xoa sach mau ma thuoc tinh
			// kia vua dat, va do chinh la ly do T105 mot minh khong an.
			for (int i = 0; i < menu.size(); i++) {
				MenuItem item = menu.getItem(i);
				if (isTintedOverflowItem(item.getItemId())) {
					continue;
				}
				if (item.getIcon() != null) {
					item.getIcon().mutate();
					item.getIcon().setTintList(null);
				}
			}
		}
	}

	/**
	 * T106 - muc nay co giu mau nhuom cua `app:iconTint` hay khong.
	 *
	 * <p>Chi ba muc TRAN duoc mien; moi muc khac van bi xoa mau nhuom trong
	 * {@link #forceShowIcons(Menu)}. Danh sach id o day phai trung voi nhung
	 * muc co `app:iconTint` trong res/menu/menu_main.xml.
	 */
	private boolean isTintedOverflowItem(int itemId) {
		return (itemId == R.id.action_overflow_shortcuts
			|| itemId == R.id.action_overflow_language
			|| itemId == R.id.action_overflow_about);
	}

	public void initializeItems(Menu menu) {
		menu.findItem(R.id.action_undo).setOnMenuItemClickListener(createActionProcessor(TGUndoAction.NAME));
		menu.findItem(R.id.action_redo).setOnMenuItemClickListener(createActionProcessor(TGRedoAction.NAME));
		menu.findItem(R.id.action_tab_keyboard_toggle).setOnMenuItemClickListener(createActionProcessor(TGToggleTabKeyboardAction.NAME));
		menu.findItem(R.id.action_transport_play).setOnMenuItemClickListener(createActionProcessor(TGTransportPlayAction.NAME));

		// T57 - muc tran. Mo thang hop thoai qua Activity: chung khong sua ban
		// nhac nen khong can di vong qua he lenh, va di thang thi khong phai
		// dang ky them mot lenh nao (BAY 1).
		//
		// T57b - "May go nhip" DA BO khoi day: nut nhip tren thanh cong cu
		// chung mo thang bang do chi bang MOT cham, nen them mot muc o trinh
		// don tran la hai duong vao cho cung mot thu.
		menu.findItem(R.id.action_overflow_shortcuts).setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
			public boolean onMenuItemClick(MenuItem item) {
				getActivity().openDialog(new TGShortcutsHelpDialogController());
				return true;
			}
		});
		// T101 - "Ngon ngu". Cung khuon hai muc tran ben tren: mo thang hop
		// thoai qua Activity, khong di vong qua he lenh.
		menu.findItem(R.id.action_overflow_language).setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
			public boolean onMenuItemClick(MenuItem item) {
				getActivity().openDialog(new TGLanguageDialogController());
				return true;
			}
		});
		menu.findItem(R.id.action_overflow_about).setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
			public boolean onMenuItemClick(MenuItem item) {
				getActivity().openDialog(new TGAboutDialogController());
				return true;
			}
		});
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
