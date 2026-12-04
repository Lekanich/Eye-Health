package lekanich.eye.settings;

import org.junit.Test;

import static org.junit.Assert.assertEquals;


public class EffectiveSettingsTest {
	@Test
	public void stateGettersReturnStoredValues() {
		final PluginSettings.PluginAppState state = new PluginSettings.PluginAppState();
		state.setDurationWorkBeforeBreak(1800);
		state.setIdleTime(600);
		state.setDurationBreak(30);
		state.setDurationPostpone(120);

		assertEquals(1800, state.getDurationWorkBeforeBreak());
		assertEquals(600, state.getIdleTime());
		assertEquals(30, state.getDurationBreak());
		assertEquals(120, state.getDurationPostpone());
	}

	@Test
	public void effectiveValuesEqualStoredValuesOutsideDebugMode() {
		final PluginSettings.PluginAppState state = new PluginSettings.PluginAppState();
		state.setDurationWorkBeforeBreak(1800);
		state.setIdleTime(600);
		state.setDurationBreak(30);
		state.setDurationPostpone(120);

		assertEquals(1800, EffectiveSettings.workBeforeBreak(state));
		assertEquals(600, EffectiveSettings.idleTime(state));
		assertEquals(30, EffectiveSettings.durationBreak(state));
		assertEquals(120, EffectiveSettings.durationPostpone(state));
	}
}
