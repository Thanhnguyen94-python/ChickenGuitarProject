package app.chickenguitar.android.view.dialog.transport;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import app.chickenguitar.android.R;
import app.chickenguitar.android.action.impl.caret.TGMoveToAction;
import app.chickenguitar.android.activity.TGActivity;
import app.chickenguitar.android.view.dialog.TGDialogContext;
import app.chickenguitar.android.view.dialog.TGDialogController;
import app.chickenguitar.document.TGDocumentContextAttributes;
import app.chickenguitar.editor.action.TGActionProcessor;
import app.chickenguitar.player.base.MidiPlayer;
import app.chickenguitar.player.base.MidiPlayerMode;
import app.chickenguitar.song.models.TGBeat;
import app.chickenguitar.song.models.TGMeasureHeader;
import app.chickenguitar.song.models.TGTrack;

import java.util.ArrayList;
import java.util.List;

public class TGTransportModeDialogController implements TGDialogController {

	private static final int MIN_SELECTION = 1;
	private static final int MAX_SELECTION = 500;

	private AlertDialog dialog;

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_transport_mode, null);

		// Ánh xạ view
		final RadioButton simpleRadio = view.findViewById(R.id.transport_mode_dlg_simple);
		final RadioButton trainerRadio = view.findViewById(R.id.transport_mode_dlg_trainer);

		final TextView simpleLabel = view.findViewById(R.id.transport_mode_dlg_simple_label);
		final TextView simplePercentLabel = view.findViewById(R.id.transport_mode_dlg_simple_tempo_percent_label);
		final Spinner simplePercentSpinner = view.findViewById(R.id.transport_mode_dlg_simple_tempo_percent_value);
		final CheckBox simpleLoopCheck = view.findViewById(R.id.transport_mode_dlg_simple_loop);

		final TextView trainerLabel = view.findViewById(R.id.transport_mode_dlg_trainer_label);
		final TextView customFromLabel = view.findViewById(R.id.transport_mode_dlg_trainer_tempo_percent_from_label);
		final Spinner customFromSpinner = view.findViewById(R.id.transport_mode_dlg_trainer_tempo_percent_from_value);
		final TextView customToLabel = view.findViewById(R.id.transport_mode_dlg_trainer_tempo_percent_to_label);
		final Spinner customToSpinner = view.findViewById(R.id.transport_mode_dlg_trainer_tempo_percent_to_value);
		final TextView customIncrementLabel = view.findViewById(R.id.transport_mode_dlg_trainer_tempo_increment_label);
		final Spinner customIncrementSpinner = view.findViewById(R.id.transport_mode_dlg_trainer_tempo_increment_value);

		final TextView loopLabel = view.findViewById(R.id.transport_mode_dlg_loop_range_label);
		final TextView loopFromLabel = view.findViewById(R.id.transport_mode_dlg_loop_range_from_label);
		final Spinner loopFromSpinner = view.findViewById(R.id.transport_mode_dlg_loop_range_from_value);
		final TextView loopToLabel = view.findViewById(R.id.transport_mode_dlg_loop_range_to_label);
		final Spinner loopToSpinner = view.findViewById(R.id.transport_mode_dlg_loop_range_to_value);

		// Adapter percent
		ArrayAdapter<Integer> percentAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, createPercentValues());
		percentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		simplePercentSpinner.setAdapter(percentAdapter);
		customFromSpinner.setAdapter(percentAdapter);
		customToSpinner.setAdapter(percentAdapter);
		customIncrementSpinner.setAdapter(percentAdapter);

		// Adapter loop range
		final ArrayAdapter<String> loopFromAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, createLoopFromValues(activity));
		loopFromAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		loopFromSpinner.setAdapter(loopFromAdapter);
		final ArrayAdapter<String> loopToAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, createLoopToValues(activity, 1));
		loopToAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		loopToSpinner.setAdapter(loopToAdapter);

		// Lấy mode hiện tại
		MidiPlayerMode mode = MidiPlayer.getInstance(activity.findContext()).getMode();
		simpleRadio.setChecked(mode.getType() == MidiPlayerMode.TYPE_SIMPLE);
		trainerRadio.setChecked(mode.getType() == MidiPlayerMode.TYPE_CUSTOM);
		simplePercentSpinner.setSelection(percentAdapter.getPosition(mode.getSimplePercent()));
		simpleLoopCheck.setChecked(mode.isLoop());
		customFromSpinner.setSelection(percentAdapter.getPosition(mode.getCustomPercentFrom()));
		customToSpinner.setSelection(percentAdapter.getPosition(mode.getCustomPercentTo()));
		customIncrementSpinner.setSelection(percentAdapter.getPosition(mode.getCustomPercentIncrement()));

		int loopS = mode.getLoopSHeader();
		int loopE = mode.getLoopEHeader();
		loopFromSpinner.setSelection(loopS > 0 ? loopS : 0);
		updateLoopToAdapter(activity, loopFromSpinner, loopToAdapter, loopToSpinner, loopE);

		// Enable/disable theo mode
		enableTrainerMode(trainerRadio.isChecked(), view);
		enableLoop(simpleLoopCheck.isChecked() || trainerRadio.isChecked(), view);

		// Listeners (giữ nguyên logic)
		trainerRadio.setOnCheckedChangeListener((button, isChecked) -> {
			enableTrainerMode(isChecked, view);
			enableLoop(isChecked || simpleLoopCheck.isChecked(), view);
		});
		simpleLoopCheck.setOnCheckedChangeListener((button, isChecked) -> {
			enableLoop(isChecked || trainerRadio.isChecked(), view);
		});

		AdapterView.OnItemSelectedListener trainerValidator = new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
				validateTrainer(activity, customFromSpinner, customToSpinner, customIncrementSpinner);
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {}
		};
		customFromSpinner.setOnItemSelectedListener(trainerValidator);
		customToSpinner.setOnItemSelectedListener(trainerValidator);
		customIncrementSpinner.setOnItemSelectedListener(trainerValidator);

		loopFromSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
				updateLoopToAdapter(activity, loopFromSpinner, loopToAdapter, loopToSpinner, -1);
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {}
		});

		// Tạo dialog với theme custom
		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setView(view);
		builder.setOnDismissListener(d -> activity.resetDialogState());
		dialog = builder.create();

		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		// Xử lý nút OK/Cancel từ layout
		Button cancelButton = view.findViewById(R.id.btn_cancel);
		Button okButton = view.findViewById(R.id.btn_ok);

		cancelButton.setOnClickListener(v -> {
			activity.resetDialogState();
			dialog.dismiss();
		});

		okButton.setOnClickListener(v -> {
			if (!isTrainerValid(customFromSpinner, customToSpinner, customIncrementSpinner)) {
				Toast.makeText(activity, R.string.transport_mode_dlg_invalid_range, Toast.LENGTH_SHORT).show();
				return;
			}
			int type = trainerRadio.isChecked() ? MidiPlayerMode.TYPE_CUSTOM : MidiPlayerMode.TYPE_SIMPLE;
			boolean loop = (type == MidiPlayerMode.TYPE_CUSTOM || (type == MidiPlayerMode.TYPE_SIMPLE && simpleLoopCheck.isChecked()));
			int simplePercent = (int) simplePercentSpinner.getSelectedItem();
			int loopSHeader = (loopFromSpinner.getSelectedItemPosition() == 0) ? -1 : getMeasureNumber(loopFromSpinner);
			int loopEHeader = (loopToSpinner.getSelectedItemPosition() == 0) ? -1 : getMeasureNumber(loopToSpinner);

			if (loop && loopSHeader > 0) {
				TGTrack track = MidiPlayer.getInstance(activity.findContext()).getSong().getTrack(0);
				if (track != null && track.countMeasures() >= loopSHeader) {
					TGBeat beat = track.getMeasure(loopSHeader - 1).getBeat(0);
					TGActionProcessor moveProcessor = new TGActionProcessor(activity.findContext(), TGMoveToAction.NAME);
					moveProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
					moveProcessor.process();
				}
			}

			mode.setType(type);
			mode.setLoop(loop);
			mode.setSimplePercent(simplePercent);
			mode.setCustomPercentFrom((int) customFromSpinner.getSelectedItem());
			mode.setCustomPercentTo((int) customToSpinner.getSelectedItem());
			mode.setCustomPercentIncrement((int) customIncrementSpinner.getSelectedItem());
			mode.setLoopSHeader(loopSHeader);
			mode.setLoopEHeader(loopEHeader);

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

	private Integer[] createPercentValues() {
		int length = MAX_SELECTION - MIN_SELECTION + 1;
		Integer[] items = new Integer[length];
		for (int i = 0; i < length; i++) {
			items[i] = MIN_SELECTION + i;
		}
		return items;
	}

	private List<String> createLoopFromValues(TGActivity activity) {
		List<String> items = new ArrayList<>();
		items.add(activity.getString(R.string.transport_mode_dlg_loop_range_from_default));
		int measureCount = MidiPlayer.getInstance(activity.findContext()).getSong().countMeasureHeaders();
		for (int i = 1; i <= measureCount; i++) {
			items.add(getMeasureItemText(activity, i));
		}
		return items;
	}

	private List<String> createLoopToValues(TGActivity activity, int firstMeasure) {
		List<String> items = new ArrayList<>();
		items.add(activity.getString(R.string.transport_mode_dlg_loop_range_to_default));
		int measureCount = MidiPlayer.getInstance(activity.findContext()).getSong().countMeasureHeaders();
		for (int i = firstMeasure; i <= measureCount; i++) {
			items.add(getMeasureItemText(activity, i));
		}
		return items;
	}

	private String getMeasureItemText(TGActivity activity, int number) {
		TGMeasureHeader header = MidiPlayer.getInstance(activity.findContext()).getSong().getMeasureHeader(number - 1);
		String text = "#" + number;
		if (header.hasMarker()) {
			text += " (" + header.getMarker().getTitle() + ")";
		}
		return text;
	}

	private int getMeasureNumber(Spinner spinner) {
		String selected = (String) spinner.getSelectedItem();
		String numPart = selected.replaceAll("#(\\d+).*", "$1");
		try {
			return Integer.parseInt(numPart);
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private void updateLoopToAdapter(TGActivity activity, Spinner loopFromSpinner, ArrayAdapter<String> loopToAdapter, Spinner loopToSpinner, int currentLoopE) {
		int fromMeasure = getMeasureNumber(loopFromSpinner);
		if (fromMeasure < 1) fromMeasure = 1;
		loopToAdapter.clear();
		loopToAdapter.addAll(createLoopToValues(activity, fromMeasure));
		if (currentLoopE >= fromMeasure) {
			for (int i = 0; i < loopToAdapter.getCount(); i++) {
				String item = loopToAdapter.getItem(i);
				if (item.contains("#" + currentLoopE)) {
					loopToSpinner.setSelection(i);
					return;
				}
			}
		}
		loopToSpinner.setSelection(0);
	}

	private void enableTrainerMode(boolean isTrainer, View view) {
		int[] simpleIds = {R.id.transport_mode_dlg_simple_label, R.id.transport_mode_dlg_simple_tempo_percent_label,
				R.id.transport_mode_dlg_simple_tempo_percent_value, R.id.transport_mode_dlg_simple_loop};
		for (int id : simpleIds) {
			view.findViewById(id).setEnabled(!isTrainer);
		}
		int[] trainerIds = {R.id.transport_mode_dlg_trainer_label, R.id.transport_mode_dlg_trainer_tempo_percent_from_label,
				R.id.transport_mode_dlg_trainer_tempo_percent_from_value, R.id.transport_mode_dlg_trainer_tempo_percent_to_label,
				R.id.transport_mode_dlg_trainer_tempo_percent_to_value, R.id.transport_mode_dlg_trainer_tempo_increment_label,
				R.id.transport_mode_dlg_trainer_tempo_increment_value};
		for (int id : trainerIds) {
			view.findViewById(id).setEnabled(isTrainer);
		}
	}

	private void enableLoop(boolean enable, View view) {
		int[] loopIds = {R.id.transport_mode_dlg_loop_range_label, R.id.transport_mode_dlg_loop_range_from_label,
				R.id.transport_mode_dlg_loop_range_from_value, R.id.transport_mode_dlg_loop_range_to_label,
				R.id.transport_mode_dlg_loop_range_to_value};
		for (int id : loopIds) {
			view.findViewById(id).setEnabled(enable);
		}
	}

	private void validateTrainer(TGActivity activity, Spinner fromSpinner, Spinner toSpinner, Spinner incSpinner) {
		int from = (int) fromSpinner.getSelectedItem();
		int to = (int) toSpinner.getSelectedItem();
		int inc = (int) incSpinner.getSelectedItem();
		if (from >= to) {
			fromSpinner.setBackgroundColor(Color.parseColor("#E66E6E"));
			toSpinner.setBackgroundColor(Color.TRANSPARENT);
		} else {
			fromSpinner.setBackgroundColor(Color.TRANSPARENT);
			toSpinner.setBackgroundColor(Color.TRANSPARENT);
			if (inc > (to - from)) {
				incSpinner.setBackgroundColor(Color.parseColor("#E66E6E"));
			} else {
				incSpinner.setBackgroundColor(Color.TRANSPARENT);
			}
		}
	}

	private boolean isTrainerValid(Spinner fromSpinner, Spinner toSpinner, Spinner incSpinner) {
		int from = (int) fromSpinner.getSelectedItem();
		int to = (int) toSpinner.getSelectedItem();
		int inc = (int) incSpinner.getSelectedItem();
		return (from < to && inc <= (to - from));
	}
}