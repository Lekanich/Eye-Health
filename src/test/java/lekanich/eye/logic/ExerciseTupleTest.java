package lekanich.eye.logic;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;


public class ExerciseTupleTest {
	private static final LocalTime LUNCH = LocalTime.of(12, 0);
	private static final LocalDate TODAY = LocalDate.of(2026, 1, 15);

	@Test
	public void lunchWindowIsOneHourAfterLunchTime() {
		assertFalse(ExerciseTuple.isLunch(LUNCH, LocalTime.of(11, 59), TODAY, null));
		assertFalse(ExerciseTuple.isLunch(LUNCH, LocalTime.of(12, 0), TODAY, null));
		assertTrue(ExerciseTuple.isLunch(LUNCH, LocalTime.of(12, 1), TODAY, null));
		assertTrue(ExerciseTuple.isLunch(LUNCH, LocalTime.of(12, 59), TODAY, null));
		assertFalse(ExerciseTuple.isLunch(LUNCH, LocalTime.of(13, 1), TODAY, null));
	}

	@Test
	public void lunchIsShownOnceForADay() {
		assertFalse(ExerciseTuple.isLunch(LUNCH, LocalTime.of(12, 30), TODAY, "2026-01-15"));
		assertTrue(ExerciseTuple.isLunch(LUNCH, LocalTime.of(12, 30), TODAY, "2026-01-14"));
	}

	@Test
	public void noLunchWithoutLunchTime() {
		assertFalse(ExerciseTuple.isLunch(null, LocalTime.of(12, 30), TODAY, null));
		assertFalse(ExerciseTuple.isLunch(null, LocalTime.MIN, TODAY, null));
	}

	@Test
	public void toMinuteCountsFromMidnight() {
		assertEquals(0, ExerciseTuple.toMinute(LocalTime.MIDNIGHT));
		assertEquals(12 * 60 + 30, ExerciseTuple.toMinute(LocalTime.of(12, 30)));
	}
}
