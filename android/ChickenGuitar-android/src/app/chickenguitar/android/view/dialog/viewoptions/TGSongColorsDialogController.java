package app.chickenguitar.android.view.dialog.viewoptions;

import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import app.chickenguitar.android.R;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.application.TGApplication;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.android.view.tablature.TGSongViewController;
import app.chickenguitar.android.view.util.TGDialogUIUtils;
import app.chickenguitar.util.TGContext;

/**
 * T46 - hop thoai "Mau ban nhac".
 *
 * <h3>Duong vao</h3>
 * Mot hang trong hop <b>Tuy chon hien thi</b>. Hoc dung cach T43 da dat "Cai dat
 * be" vao trong hop Quan ly be: <b>khong</b> dung lai tab trinh don cu cua Ngan
 * keo (BAY 31 - 10 trinh don do la ma chet, va chu du an da noi ro la nhin roi).
 *
 * <h3>Khong co lenh moi nao duoc dang ky - va day la co y</h3>
 * BAY 1 doi lenh phai dang ky o CA HAI cho ({@code TGActionInstaller} +
 * {@code TGActionConfigMap}). O day <b>khong co lenh nao</b>: mau to nhac khong
 * dong vao mo hinh ban nhac nen khong can hoan tac, khong can bi chan theo che
 * do, khong lam ban nhac "co viec chua luu". Dung y nhu thanh truot phoi canh va
 * o chon bo giao dien vong chon trong cung hop thoai nay - hai cho do cung co y
 * khong di qua {@code TGActionProcessor}. Them mot lenh o day chi de "cho dung
 * khuon" la tu dat mot bay: lenh do se mang co {@code isDocumentModifier} roi
 * bo khoi phuc (BAY 42) se tuong nguoi dung vua sua nhac.
 *
 * <h3>Thay ngay ket qua</h3>
 * Bam mon mau -> ghi vao prefs -> {@code reloadColors()}. Ham do lam dung ba
 * buoc cua BAY 40/5 (doc lai mau -> {@code loadStyles} vi {@code TGResources}
 * giu ban sao -> {@code resetLayout} vi {@code redraw()} ve lai tu anh dem CU).
 * Khong goi tay ba buoc do o day: no da la mot duong duy nhat, dung lai.
 */
public class TGSongColorsDialogController implements TGDialogController {

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext dialogContext) {
		final TGContext tgContext = activity.findContext();
		// CUNG mot bo Resources ma TGSongViewStyles.loadColors dung. Neu o day
		// lay Resources cua Activity ma tang ve lay cua Application thi co luc
		// hai ben tra loi khac nhau cau hoi "dang sang hay toi", va khi do hop
		// thoai se ghi vao bo mau cua che do kia - dung loai loi cam.
		final Resources resources = TGApplication.getAppContext().getResources();

		View view = LayoutInflater.from(activity).inflate(R.layout.dialog_song_colors, null);
		final LinearLayout container = view.findViewById(R.id.song_colors_container);
		TextView hint = view.findViewById(R.id.song_colors_hint);
		final Button reset = view.findViewById(R.id.song_colors_reset);

		boolean night = TGSongColorPrefs.isNightMode(resources);
		hint.setText(night ? R.string.song_colors_hint_dark : R.string.song_colors_hint_light);

		for (TGSongColorPrefs.Item item : TGSongColorPrefs.ITEMS) {
			container.addView(this.buildRow(activity, resources, tgContext, item, reset));
		}

		this.syncResetButton(activity, resources, reset);

		reset.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				TGSongColorPrefs.clearAll(activity, resources);
				TGSongViewController.getInstance(tgContext).reloadColors();
				// Dung lai chinh duong dung hang o tren: mot nguon duy nhat cho
				// "o nao dang duoc chon", khong co phep dat lai bang tay nao de
				// lech khoi prefs.
				container.removeAllViews();
				for (TGSongColorPrefs.Item item : TGSongColorPrefs.ITEMS) {
					container.addView(buildRow(activity, resources, tgContext, item, reset));
				}
				syncResetButton(activity, resources, reset);
			}
		});

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		final AlertDialog dialog = builder.create();

		// Nen trong suot de lo bo goc do layout ve - khuon chung cua moi hop
		// thoai trong app (BAY 38).
		if( dialog.getWindow() != null ) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		Button done = view.findViewById(R.id.song_colors_done);
		done.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				dialog.dismiss();
			}
		});

		dialog.setOnDismissListener(d -> activity.resetDialogState());

		dialog.show();
		TGDialogUIUtils.applyStandardSize(activity, dialog);
	}

	/**
	 * Mot hang = nhan + hang mon mau. Dung tu {@code ITEMS}, khong viet trong
	 * XML: viet tay la tao danh sach thu hai.
	 */
	private View buildRow(final TGActivity activity, final Resources resources, final TGContext tgContext,
			final TGSongColorPrefs.Item item, final Button reset) {
		LinearLayout row = new LinearLayout(activity);
		row.setOrientation(LinearLayout.VERTICAL);
		row.setLayoutParams(new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		TextView label = new TextView(activity);
		label.setText(item.labelRes);
		label.setTextSize(14f);
		label.setTextColor(activity.getResources().getColor(R.color.text_color_white, null));
		row.addView(label);

		int[] swatchRes = TGSongColorPrefs.getSwatchColorRes(item);
		int[] swatchColors = new int[swatchRes.length];
		for (int i = 0; i < swatchRes.length; i++) {
			swatchColors[i] = resources.getColor(swatchRes[i], null);
		}
		int defaultColor = TGSongColorPrefs.getDefaultColor(resources, item);
		int selected = 0;
		if( !TGSongColorPrefs.isDefault(activity, resources, item) ) {
			int current = TGSongColorPrefs.getOverride(activity, resources, item);
			for (int i = 0; i < swatchColors.length; i++) {
				if( (swatchColors[i] | 0xFF000000) == current ) {
					selected = (i + 1);
					break;
				}
			}
		}

		final TGSongColorSwatchView swatches = new TGSongColorSwatchView(activity);
		swatches.setLayoutParams(new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
		swatches.setColors(defaultColor, swatchColors, selected,
				activity.getString(R.string.song_colors_default_cell));
		swatches.setOnColorPickedListener(new TGSongColorSwatchView.OnColorPickedListener() {
			@Override
			public void onColorPicked(int index, int argb) {
				if( index == 0 ) {
					TGSongColorPrefs.clear(activity, resources, item);
				} else {
					TGSongColorPrefs.setColor(activity, resources, item, argb);
				}
				// Thay ngay tren ban nhac, hop thoai van con mo.
				TGSongViewController.getInstance(tgContext).reloadColors();
				syncResetButton(activity, resources, reset);
			}
		});
		row.addView(swatches);

		View spacer = new View(activity);
		spacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
				Math.round(8f * activity.getResources().getDisplayMetrics().density)));
		row.addView(spacer);

		return row;
	}

	/** Nut "Tra ve mac dinh" chi sang khi that su co gi de tra ve. */
	private void syncResetButton(TGActivity activity, Resources resources, Button reset) {
		boolean any = TGSongColorPrefs.hasAnyOverride(activity, resources);
		reset.setEnabled(any);
		reset.setAlpha(any ? 1f : 0.4f);
	}
}
