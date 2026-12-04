package lekanich.eye.exercise;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;


public class EyeExerciseTest {
	@Test
	public void emptyTextGivesNoExercises() {
		assertTrue(EyeExercise.parseList("").isEmpty());
		assertTrue(EyeExercise.parseList(" \n ").isEmpty());
	}

	@Test
	public void blankEntriesAreIgnored() {
		assertEquals(2, EyeExercise.parseList("a.html\nb.html\n").size());
		assertEquals(2, EyeExercise.parseList("\na.html \r\n\n b.html").size());
	}
}
