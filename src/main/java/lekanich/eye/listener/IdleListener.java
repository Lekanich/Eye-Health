package lekanich.eye.listener;

import lekanich.eye.settings.PluginSettings;
import lekanich.eye.settings.PluginSettings.TemporaryDisableEyeHelpSetting;

import java.awt.*;
import java.awt.event.AWTEventListener;


/**
 * Tracks user activity. The idle state lives in memory only.
 * The persisted "disable for today" flag belongs to the manual button.
 *
 * @author Lekanich
 */
public class IdleListener implements AWTEventListener {
	private volatile long lastEventTime = System.currentTimeMillis();
	private volatile boolean idle = false;

	@Override
	public void eventDispatched(final AWTEvent event) {
		// we will track all UI events and will save the date
		lastEventTime = System.currentTimeMillis();
		// the timer booked for midnight stops while the computer sleeps, so the first activity after midnight starts the breaks
		if (TemporaryDisableEyeHelpSetting.isExpired()) {
			idle = false;
			EyeHelpStatusEvents.publishActive();
			return;
		}
		if (idle) {
			idle = false;
			EyeHelpStatusEvents.publishUserBack();

			// the user is back: the break was skipped, so start the countdown again
			EyeHelpEvents.publishNextRestEvent();
		}
	}

	/**
	 * @param idleTimeMs time after which plugin decide that it was idle time (in ms)
	 * @return true if the user is idle, so the break must be skipped
	 */
	public boolean checkIdle(final long idleTimeMs) {
		if (idle || PluginSettings.isDisabled()) {
			return idle;
		}

		final long duration = System.currentTimeMillis() - lastEventTime;
		idle = duration > idleTimeMs;
		if (idle) {
			EyeHelpStatusEvents.publishIdle();
		}
		return idle;
	}

	public boolean isIdle() {
		return idle;
	}
}
