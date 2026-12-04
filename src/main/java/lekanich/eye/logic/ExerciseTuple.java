package lekanich.eye.logic;

import lekanich.eye.EyeBundle;
import lekanich.eye.exercise.ExerciseKeeper;
import lekanich.eye.exercise.EyeExercise;
import lekanich.eye.settings.EffectiveSettings;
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
		final boolean isLunchExercise = state.isEnableLunchTime()
				&& isLunch(state.getLunchTime(), LocalTime.now(), LocalDate.now(), state.getLastLunchDate());
		final String message = isLunchExercise
			? exercises.getLunchExercise().getExerciseText()
			: findExerciseMessage(exercises);

		final long durationBreak = EffectiveSettings.durationBreak(state) *(isLunchExercise ? 2 : 1);
		return new ExerciseTuple(message, durationBreak, isLunchExercise);
	}

	/**
	 * The lunch exercise is for one hour after the lunch time, once for a day.
	 *
	 * @param lastLunchDate ISO date when the lunch exercise was shown last time
	 */
	public static boolean isLunch(final LocalTime lunchTime, final LocalTime now, final LocalDate today, final String lastLunchDate) {
		if (lunchTime == null) {
			return false;
		}

		final int delta = toMinute(now) - toMinute(lunchTime);
		return delta > 0 && delta < 60 && !format(today).equals(lastLunchDate);
	}

	/**
	 * Call it when the lunch exercise was really shown to the user.
	 */
	public static void markLunchShown(final PluginSettings.PluginAppState state) {
		state.setLastLunchDate(format(LocalDate.now()));
	}

	private static String format(final LocalDate date) {
		return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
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
		return time == null ? -1 : time.getHour() * 60 + time.getMinute();
	}
}
