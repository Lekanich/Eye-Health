package lekanich.eye.listener;

import java.util.function.ToLongFunction;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.util.messages.Topic;
import lekanich.eye.settings.EffectiveSettings;
import lekanich.eye.settings.PluginSettings;
import org.jetbrains.annotations.NotNull;


/**
 * The only place that works with the "break" topic.
 * Publishers call the static methods. The subscriber is registered with {@link #subscribe(Listener)}.
 *
 * @author Lekanich
 */
public final class EyeHelpEvents {
	private static final Logger log = Logger.getInstance(EyeHelpEvents.class);
	private static final Topic<Listener> TOPIC = Topic.create("Your eyes need to rest", Listener.class);

	private EyeHelpEvents() {
	}

	public interface Listener {
		void scheduleEyeHelp(long delayInSeconds);
	}

	public static void subscribe(@NotNull final Listener listener) {
		ApplicationManager.getApplication().getMessageBus().connect(PluginSettings.getInstance()).subscribe(TOPIC, listener);
	}

	/**
	 * Schedule the next break after the work time.
	 */
	public static void publishNextRestEvent() {
		publishNextRestEventWithDelay(0);
	}

	/**
	 * Schedule the next break after the work time and the extra delay.
	 */
	public static void publishNextRestEventWithDelay(final long delayInSeconds) {
		publish(state -> EffectiveSettings.workBeforeBreak(state) + delayInSeconds);
	}

	/**
	 * Schedule the next break after the exact time, without the work time.
	 */
	public static void publishRestEventIn(final long delayInSeconds) {
		publish(state -> delayInSeconds);
	}

	private static void publish(final ToLongFunction<PluginSettings.PluginAppState> delayInSeconds) {
		final PluginSettings instance = PluginSettings.getInstance();
		if (instance == null) {
			log.warn("Cannot get state component, Thread: " + Thread.currentThread());
			return;
		}

		final PluginSettings.PluginAppState state = instance.getState();
		// nothing to schedule when the plugin is disabled
		if (!state.isEnable()) {
			return;
		}

		ApplicationManager.getApplication().getMessageBus()
				.syncPublisher(TOPIC)
				.scheduleEyeHelp(delayInSeconds.applyAsLong(state));
	}
}
