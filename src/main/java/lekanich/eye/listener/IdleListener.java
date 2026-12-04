package lekanich.eye.listener;

import com.intellij.openapi.application.ApplicationManager;
import lekanich.eye.settings.PluginSettings;
import lekanich.eye.ui.EyeHelpDialog;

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
		if (idle) {
			idle = false;
			publish(EyeHelpStatusListener.Status.USER_BACK);

			// the user is back: the break was skipped, so start the countdown again
			EyeHelpDialog.publishNextRestEvent();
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
			publish(EyeHelpStatusListener.Status.IDLE);
		}
		return idle;
	}

	public boolean isIdle() {
		return idle;
	}

	private static void publish(final EyeHelpStatusListener.Status status) {
		// the widget refreshes its icon
		ApplicationManager.getApplication().getMessageBus()
				.syncPublisher(EyeHelpStatusListener.EYE_HELP_STATUS_TOPIC)
				.statusChanged(status);
	}
}
