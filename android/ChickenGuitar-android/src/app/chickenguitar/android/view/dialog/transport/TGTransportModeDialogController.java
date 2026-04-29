package app.chickenguitar.android.view.dialog.transport;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;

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

	@Override
	public void showDialog(final TGActivity activity, final TGDialogContext context) {
		LayoutInflater inflater = LayoutInflater.from(activity);
		View view = inflater.inflate(R.layout.view_transport_mode, null);

		// Các thành phần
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

		// Adapter cho các spinner percent
		ArrayAdapter<Integer> percentAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, createPercentValues());
		percentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		simplePercentSpinner.setAdapter(percentAdapter);
		customFromSpinner.setAdapter(percentAdapter);
		customToSpinner.setAdapter(percentAdapter);
		customIncrementSpinner.setAdapter(percentAdapter);

		// Adapter cho loop range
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
		// Cập nhật loopTo dựa trên loopFrom
		updateLoopToAdapter(activity, loopFromSpinner, loopToAdapter, loopToSpinner, loopE);

		// Xử lý enable/disable các phần
		enableTrainerMode(trainerRadio.isChecked(), view);
		enableLoop(simpleLoopCheck.isChecked() || trainerRadio.isChecked(), view);

		// Listener cho radio
		trainerRadio.setOnCheckedChangeListener((button, isChecked) -> {
			enableTrainerMode(isChecked, view);
			enableLoop(isChecked || simpleLoopCheck.isChecked(), view);
		});
		simpleLoopCheck.setOnCheckedChangeListener((button, isChecked) -> {
			enableLoop(isChecked || trainerRadio.isChecked(), view);
		});

		// Listener cho customFrom, customTo, customIncrement để validate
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

		// Listener cho loopFrom
		loopFromSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
				int fromMeasure = getMeasureNumber(loopFromSpinner);
				updateLoopToAdapter(activity, loopFromSpinner, loopToAdapter, loopToSpinner, -1);
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {}
		});

		AlertDialog.Builder builder = new AlertDialog.Builder(activity, R.style.MyCustomAlertDialogTheme);
		builder.setTitle(R.string.transport_mode_dlg_title);
		builder.setView(view);
		builder.setPositiveButton(R.string.global_button_ok, (dialog, which) -> {
			// Validation trước khi lưu
			if (!isTrainerValid(customFromSpinner, customToSpinner, customIncrementSpinner)) {
				// Có thể show toast
				return;
			}
			int type = trainerRadio.isChecked() ? MidiPlayerMode.TYPE_CUSTOM : MidiPlayerMode.TYPE_SIMPLE;
			boolean loop = (type == MidiPlayerMode.TYPE_CUSTOM || (type == MidiPlayerMode.TYPE_SIMPLE && simpleLoopCheck.isChecked()));
			int simplePercent = (int) simplePercentSpinner.getSelectedItem();
			int loopSHeader = (loopFromSpinner.getSelectedItemPosition() == 0) ? -1 : getMeasureNumber(loopFromSpinner);
			int loopEHeader = (loopToSpinner.getSelectedItemPosition() == 0) ? -1 : getMeasureNumber(loopToSpinner);

			// Di chuyển caret nếu loop được bật
			if (loop && loopSHeader > 0) {
				TGTrack track = MidiPlayer.getInstance(activity.findContext()).getSong().getTrack(0);
				if (track != null && track.countMeasures() >= loopSHeader) {
					TGBeat beat = track.getMeasure(loopSHeader - 1).getBeat(0);
					TGActionProcessor moveProcessor = new TGActionProcessor(activity.findContext(), TGMoveToAction.NAME);
					moveProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_BEAT, beat);
					moveProcessor.process();
				}
			}

			// Cập nhật mode
			mode.setType(type);
			mode.setLoop(loop);
			mode.setSimplePercent(simplePercent);
			mode.setCustomPercentFrom((int) customFromSpinner.getSelectedItem());
			mode.setCustomPercentTo((int) customToSpinner.getSelectedItem());
			mode.setCustomPercentIncrement((int) customIncrementSpinner.getSelectedItem());
			mode.setLoopSHeader(loopSHeader);
			mode.setLoopEHeader(loopEHeader);

			activity.resetDialogState();
		});
		builder.setNegativeButton(R.string.global_button_cancel, (dialog, which) -> activity.resetDialogState());
		builder.setOnDismissListener(dialog -> activity.resetDialogState());

		AlertDialog dialog = builder.create();
		// Thiết lập nền cửa sổ thành trong suốt để thấy được góc bo của drawable
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		}

		dialog.show();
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
		// Lấy số từ chuỗi dạng "#123 (marker)"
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
		// Khôi phục selection cũ nếu có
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
		int[] ids = {R.id.transport_mode_dlg_simple_label, R.id.transport_mode_dlg_simple_tempo_percent_label,
				R.id.transport_mode_dlg_simple_tempo_percent_value, R.id.transport_mode_dlg_simple_loop};
		for (int id : ids) {
			view.findViewById(id).setEnabled(!isTrainer);
		}
		ids = new int[]{R.id.transport_mode_dlg_trainer_label, R.id.transport_mode_dlg_trainer_tempo_percent_from_label,
				R.id.transport_mode_dlg_trainer_tempo_percent_from_value, R.id.transport_mode_dlg_trainer_tempo_percent_to_label,
				R.id.transport_mode_dlg_trainer_tempo_percent_to_value, R.id.transport_mode_dlg_trainer_tempo_increment_label,
				R.id.transport_mode_dlg_trainer_tempo_increment_value};
		for (int id : ids) {
			view.findViewById(id).setEnabled(isTrainer);
		}
	}

	private void enableLoop(boolean enable, View view) {
		int[] ids = {R.id.transport_mode_dlg_loop_range_label, R.id.transport_mode_dlg_loop_range_from_label,
				R.id.transport_mode_dlg_loop_range_from_value, R.id.transport_mode_dlg_loop_range_to_label,
				R.id.transport_mode_dlg_loop_range_to_value};
		for (int id : ids) {
			view.findViewById(id).setEnabled(enable);
		}
	}

	private void validateTrainer(TGActivity activity, Spinner fromSpinner, Spinner toSpinner, Spinner incSpinner) {
		int from = (int) fromSpinner.getSelectedItem();
		int to = (int) toSpinner.getSelectedItem();
		int inc = (int) incSpinner.getSelectedItem();
		boolean ok = true;
		if (from >= to) {
			ok = false;
			fromSpinner.setBackgroundColor(Color.parseColor("#E66E6E"));
			toSpinner.setBackgroundColor(Color.TRANSPARENT);
		} else {
			fromSpinner.setBackgroundColor(Color.TRANSPARENT);
			toSpinner.setBackgroundColor(Color.TRANSPARENT);
			if (inc > (to - from)) {
				ok = false;
				incSpinner.setBackgroundColor(Color.parseColor("#E66E6E"));
			} else {
				incSpinner.setBackgroundColor(Color.TRANSPARENT);
			}
		}
		// Có thể cập nhật trạng thái nút OK ở đây, nhưng AlertDialog không dễ thay đổi.
		// Nếu không ok, ta sẽ kiểm tra lại trong onClick.
	}

	private boolean isTrainerValid(Spinner fromSpinner, Spinner toSpinner, Spinner incSpinner) {
		int from = (int) fromSpinner.getSelectedItem();
		int to = (int) toSpinner.getSelectedItem();
		int inc = (int) incSpinner.getSelectedItem();
		return (from < to && inc <= (to - from));
	}
}