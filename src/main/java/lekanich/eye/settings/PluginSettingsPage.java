package lekanich.eye.settings;

import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.options.SearchableConfigurable;
import com.intellij.ui.JBColor;
import icons.EyeHelpIcons;
import icons.EyeHelpIcons.EyeType;
import lekanich.eye.EyeBundle;
import lekanich.eye.listener.EyeHelpStatusEvents;
import lekanich.eye.logic.ExerciseTuple;
import lekanich.eye.listener.EyeHelpEvents;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import java.util.stream.Stream;


/**
 * @author Lekanich
 */
public class PluginSettingsPage implements SearchableConfigurable {
	private static final String PAGE_NAME = "Eye Help";
	private final PluginSettings settings;
	private JTextField durationBetweenRestTextField;
	private JCheckBox enablePluginCheckBox;
	private JPanel mainPanel;
	private JCheckBox allowPostponeTheEyeCheckBox;
	private JLabel statusLabelPostpone;
	private JLabel statusPlugin;
	private JTextField durationPostponeTextField;
	private JTextField durationOfRestTextField;
	private JTextField idleTextField;
	private JComboBox<EyeType> iconComboBox;
	private JCheckBox showMinimizedCheckBox;
	private JLabel statusLabelMinimized;
	private JCheckBox enableLunchTime;
	private JComboBox<LocalTime> timeComboBox;
	private JLabel statusLunchtime;

	public PluginSettingsPage() {
		this.settings = PluginSettings.getInstance();
	}

	@Override
	public @NotNull String getId() {
		return getDisplayName();
	}

	@Override
	public @Nls(capitalization = Nls.Capitalization.Title)
	final String getDisplayName() {
		return PAGE_NAME;
	}

	@Override
	public @Nullable JComponent createComponent() {
		// status bar icons
		iconComboBox.removeAllItems();
		Stream.of(EyeHelpIcons.EyeType.values())
			.forEach(iconComboBox::addItem);
		iconComboBox.setRenderer(new IconTextDecorator(iconComboBox.getRenderer()));
		// every 30 minutes, from 08:00 to 20:00
		final int hourOffset = 60 * 8;
		timeComboBox.removeAllItems();
		IntStream.range(0, 12 * 2 + 1)
			.map(i -> i * 30 + hourOffset)
			.forEach(i -> timeComboBox.addItem(LocalTime.of(i / 60, i % 60)));
		// addItem selects the first item, but the user has chosen nothing yet
		timeComboBox.setSelectedItem(null);

		// add the listeners once, reset() runs many times
		enablePluginCheckBox.addActionListener(e -> updatePluginStatusLabel());
		showMinimizedCheckBox.addActionListener(e -> updateMinimizedLabel());
		allowPostponeTheEyeCheckBox.addActionListener(e -> updatePostponeLabel());
		enableLunchTime.addActionListener(e -> updateLunchStatusLabel());

		reset();

		return mainPanel;
	}

	private void updateStatusLabel(final JLabel label, final boolean enable) {
		if (enable) {
			label.setText(EyeBundle.message("eye.settings.status.enabled"));
			label.setForeground(JBColor.GREEN);
		} else {
			label.setText(EyeBundle.message("eye.settings.status.disabled"));
			label.setForeground(JBColor.RED);
		}
	}

	@Override
	public boolean isModified() {
		final PluginSettings.PluginAppState state = settings.getState();

		return enablePluginCheckBox.isSelected() != state.isEnable()
			|| allowPostponeTheEyeCheckBox.isSelected() != state.isPostpone()
			|| !durationOfRestTextField.getText().equals(String.valueOf(state.getDurationBreak()))
			|| !durationBetweenRestTextField.getText().equals(String.valueOf(TimeUnit.SECONDS.toMinutes(state.getDurationWorkBeforeBreak())))
			|| !durationPostponeTextField.getText().equals(String.valueOf(state.getDurationPostpone()))
			|| !idleTextField.getText().equals(String.valueOf(TimeUnit.SECONDS.toMinutes(state.getIdleTime())))
			|| iconComboBox.getSelectedItem() != state.getEyeType()
			|| showMinimizedCheckBox.isSelected() != state.isShowWhenMinimized()
			|| enableLunchTime.isSelected() != state.isEnableLunchTime()
			|| ExerciseTuple.toMinute((LocalTime) timeComboBox.getSelectedItem()) != state.getLunchTimeInMinutes();
	}

	@Override
	public void apply() throws ConfigurationException {
		final PluginSettings.PluginAppState state = settings.getState();

		// check all values before the first change of the state
		final long durationBreak = parsePositive(durationOfRestTextField);
		final long workMinutes = parsePositive(durationBetweenRestTextField);
		final long idleMinutes = parsePositive(idleTextField);
		final long durationPostpone = parsePositive(durationPostponeTextField);
		if (idleMinutes >= workMinutes) {
			throw new ConfigurationException(EyeBundle.message("eye.settings.config.error.idle"), EyeBundle.message("eye.settings.config.error.duration"));
		}

		final boolean turnedOn = !state.isEnable() && enablePluginCheckBox.isSelected();
		final boolean workTimeChanged = state.getDurationWorkBeforeBreak() != TimeUnit.MINUTES.toSeconds(workMinutes);

		final boolean widgetChanged = state.getEyeType() != iconComboBox.getSelectedItem()
			|| state.isEnable() != enablePluginCheckBox.isSelected();

		state.setEyeType((EyeType) iconComboBox.getSelectedItem());

		// statuses
		state.setEnable(enablePluginCheckBox.isSelected());
		state.setShowWhenMinimized(showMinimizedCheckBox.isSelected());
		state.setPostpone(allowPostponeTheEyeCheckBox.isSelected());
		state.setEnableLunchTime(enableLunchTime.isSelected());

		state.setDurationBreak(durationBreak);
		state.setDurationWorkBeforeBreak(TimeUnit.MINUTES.toSeconds(workMinutes));
		state.setDurationPostpone(durationPostpone);
		state.setIdleTime(TimeUnit.MINUTES.toSeconds(idleMinutes));

		Object lunchTime = timeComboBox.getSelectedItem();
		if (lunchTime instanceof LocalTime) {
			state.setLunchTimeInMinutes(ExerciseTuple.toMinute((LocalTime) lunchTime));
		}

		if (widgetChanged) {
			// state is saved already, so the widget shows the new icon
			EyeHelpStatusEvents.publishIconChange();
		}

		if (turnedOn || workTimeChanged) {
			// state is saved already, so the timer starts with the new durations
			EyeHelpEvents.publishNextRestEvent();
		}

		changeStatus();
	}

	private static long parsePositive(final JTextField field) throws ConfigurationException {
		final long value = parseNotNegative(field);
		if (value < 1) {
			throw new ConfigurationException(EyeBundle.message("eye.settings.config.error.positive"), EyeBundle.message("eye.settings.config.error.duration"));
		}
		return value;
	}

	private static long parseNotNegative(final JTextField field) throws ConfigurationException {
		try {
			final long value = Long.parseLong(field.getText().trim());
			if (value < 0) {
				throw new NumberFormatException(field.getText());
			}
			return value;
		} catch (NumberFormatException e) {
			throw new ConfigurationException(EyeBundle.message("eye.settings.config.error.number"), EyeBundle.message("eye.settings.config.error.duration"));
		}
	}

	@Override
	public void reset() {
		// init from config
		final PluginSettings.PluginAppState state = settings.getState();

		iconComboBox.setSelectedItem(state.getEyeType());
		//
		enablePluginCheckBox.setSelected(state.isEnable());
		//
		showMinimizedCheckBox.setSelected(state.isShowWhenMinimized());
		//
		allowPostponeTheEyeCheckBox.setSelected(state.isPostpone());
		//
		durationOfRestTextField.setText(String.valueOf(state.getDurationBreak()));
		durationBetweenRestTextField.setText(String.valueOf(TimeUnit.SECONDS.toMinutes(state.getDurationWorkBeforeBreak())));
		durationPostponeTextField.setText(String.valueOf(state.getDurationPostpone()));
		idleTextField.setText(String.valueOf(TimeUnit.SECONDS.toMinutes(state.getIdleTime())));
		// Lunchtime settings
		enableLunchTime.setSelected(state.isEnableLunchTime());
		timeComboBox.setSelectedItem(state.getLunchTime());

		changeStatus();
	}

	private void changeStatus() {
		updatePluginStatusLabel();
		updatePostponeLabel();
		updateMinimizedLabel();
		updateLunchStatusLabel();
	}

	private void updateMinimizedLabel() {
		updateStatusLabel(statusLabelMinimized, showMinimizedCheckBox.isSelected());
	}

	private void updatePostponeLabel() {
		updateStatusLabel(statusLabelPostpone, allowPostponeTheEyeCheckBox.isSelected());
	}

	private void updatePluginStatusLabel() {
		updateStatusLabel(statusPlugin, enablePluginCheckBox.isSelected());
	}

	private void updateLunchStatusLabel() {
		updateStatusLabel(statusLunchtime, enableLunchTime.isSelected());
		timeComboBox.setEnabled(enableLunchTime.isSelected());
	}

	private record IconTextDecorator(ListCellRenderer<? super EyeType> delegate) implements ListCellRenderer<EyeType> {
		@Override
		public Component getListCellRendererComponent(
			final JList<? extends EyeType> list,
			final EyeType value,
			final int index,
			final boolean isSelected,
			final boolean cellHasFocus) {

			final Component component = delegate.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
			if (component instanceof final JLabel label) {
				label.setIcon(value.getIcon());
				label.setText(value.getName());
			}
			return component;
		}
	}
}
