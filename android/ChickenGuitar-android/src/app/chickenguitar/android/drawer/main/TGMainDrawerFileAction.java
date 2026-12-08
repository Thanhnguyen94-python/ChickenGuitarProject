package app.chickenguitar.android.drawer.main;

import app.chickenguitar.android.action.TGActionProcessorListener;

public class TGMainDrawerFileAction {

	private int label;
	/**
	 * T120b: hai truong them cho tab "Tap tin" - mot icon va MOT DONG giai
	 * thich. Ca hai la tuy chon (0 = khong co), nen
	 * {@link TGMainDrawerToolsListAdapter} van dung ham tao cu khong phai sua.
	 */
	private int icon;
	private int description;
	private TGActionProcessorListener processor;

	public TGMainDrawerFileAction(int label, TGActionProcessorListener processor) {
		this(label, 0, 0, processor);
	}

	public TGMainDrawerFileAction(int label, int icon, int description, TGActionProcessorListener processor) {
		this.label = label;
		this.icon = icon;
		this.description = description;
		this.processor = processor;
	}

	public int getLabel() {
		return label;
	}

	public int getIcon() {
		return icon;
	}

	public int getDescription() {
		return description;
	}

	public TGActionProcessorListener getProcessor() {
		return processor;
	}
}
