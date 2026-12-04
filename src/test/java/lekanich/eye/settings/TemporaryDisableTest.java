package lekanich.eye.settings;

import lekanich.eye.settings.PluginSettings.TemporaryDisableEyeHelpSetting;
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

		final long until = TemporaryDisableEyeHelpSetting.midnightAfter(now);

		assertEquals(60, until - now.toEpochSecond(ZoneOffset.UTC));
		assertTrue(TemporaryDisableEyeHelpSetting.isDisabledAt(until, now));
	}

	@Test
	public void breaksAreBackAfterMidnight() {
		final long until = TemporaryDisableEyeHelpSetting.midnightAfter(LocalDateTime.of(2026, 3, 10, 23, 59));

		assertFalse(TemporaryDisableEyeHelpSetting.isDisabledAt(until, LocalDateTime.of(2026, 3, 11, 0, 1)));
	}

	@Test
	public void expiresOnlyAfterMidnight() {
		final long until = TemporaryDisableEyeHelpSetting.midnightAfter(LocalDateTime.of(2026, 3, 10, 17, 0));

		assertFalse(TemporaryDisableEyeHelpSetting.isExpiredAt(until, LocalDateTime.of(2026, 3, 10, 23, 59)));
		assertTrue(TemporaryDisableEyeHelpSetting.isExpiredAt(until, LocalDateTime.of(2026, 3, 11, 9, 0)));
	}

	@Test
	public void notSetIsNotExpired() {
		assertFalse(TemporaryDisableEyeHelpSetting.isExpiredAt(0, LocalDateTime.of(2026, 3, 11, 9, 0)));
	}
}
