package lekanich.eye.settings;

import lekanich.DeveloperUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Values that the plugin really uses at run time.
 * In the debug mode, short times replace the saved times. The saved state stays unchanged.
 *
 * @author Lekanich
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EffectiveSettings {
	public static long workBeforeBreak(final PluginSettings.PluginAppState state) {
		return DeveloperUtil.isDebugMode() ? 15 : state.getDurationWorkBeforeBreak();
	}

	public static long idleTime(final PluginSettings.PluginAppState state) {
		return DeveloperUtil.isDebugMode() ? 13 : state.getIdleTime();
	}

	public static long durationBreak(final PluginSettings.PluginAppState state) {
		return DeveloperUtil.isDebugMode() ? 10 : state.getDurationBreak();
	}

	public static long durationPostpone(final PluginSettings.PluginAppState state) {
		return DeveloperUtil.isDebugMode() ? 10 : state.getDurationPostpone();
	}
}
