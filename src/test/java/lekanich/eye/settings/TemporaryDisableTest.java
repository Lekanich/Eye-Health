package lekanich.eye.settings;

import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;


public class TemporaryDisableTest {
	@Test
	public void midnightIsOneMinuteAwayAtTwentyThreeFiftyNine() {
		final LocalDateTime now = LocalDateTime.of(2026, 3, 10, 23, 59);

		final long until = PluginSettings.TemporaryDisableEyeHelpSetting.midnightAfter(now);

		assertEquals(60, until - now.toEpochSecond(ZoneOffset.UTC));
		assertTrue(PluginSettings.TemporaryDisableEyeHelpSetting.isDisabledAt(until, now));
	}

	@Test
	public void breaksAreBackAfterMidnight() {
		final long until = PluginSettings.TemporaryDisableEyeHelpSetting.midnightAfter(LocalDateTime.of(2026, 3, 10, 23, 59));

		assertFalse(PluginSettings.TemporaryDisableEyeHelpSetting.isDisabledAt(until, LocalDateTime.of(2026, 3, 11, 0, 1)));
	}
}
