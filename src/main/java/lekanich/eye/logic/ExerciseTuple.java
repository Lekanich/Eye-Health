package lekanich.eye.logic;

import lekanich.eye.EyeBundle;
import lekanich.eye.exercise.ExerciseKeeper;
import lekanich.eye.exercise.EyeExercise;
import lekanich.eye.settings.PluginSettings;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * @author Lekanich
 */
public record ExerciseTuple(String exercise, long durationBreak, boolean lunch) {
	public static ExerciseTuple findExercise(final ExerciseKeeper exercises) {
		final PluginSettings.PluginAppState state = PluginSettings.getInstance().getState();
		final int delta = toMinute(LocalTime.now()) - toMinute(state.getLunchTime());

		final boolean isLunchTime = delta > 0 && delta < 60;
		boolean isLunchExercise = state.isEnableLunchTime() && showLunch(isLunchTime, state);
		final String message = isLunchExercise
			? exercises.getLunchExercise().getExerciseText()
			: findExerciseMessage(exercises);

		final long durationBreak = state.getDurationBreak() * (isLunchExercise ? 2 : 1);
		return new ExerciseTuple(message, durationBreak, isLunchExercise);
	}

	private static boolean showLunch(final boolean isLunchTime, final PluginSettings.PluginAppState state) {
		return isLunchTime && !today().equals(state.getLastLunchDate());
	}

	/**
	 * Call it when the lunch exercise was really shown to the user.
	 */
	public static void markLunchShown(final PluginSettings.PluginAppState state) {
		state.setLastLunchDate(today());
	}

	private static String today() {
		return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
	}

	@NotNull
	private static String findExerciseMessage(final ExerciseKeeper exercises) {
		if (exercises.isEmpty()) {
			return EyeBundle.message("eye.dialog.exercises.dummy");
		}

		final EyeExercise random = exercises.getRandom();
		return random.getExerciseText();
	}

	public static int toMinute(final LocalTime time) {
		return time == null ? Integer.MIN_VALUE : time.getHour() * 60 + time.getMinute();
	}
}
