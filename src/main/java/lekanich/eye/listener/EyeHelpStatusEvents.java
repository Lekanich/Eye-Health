package lekanich.eye.listener;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.util.messages.Topic;
import org.jetbrains.annotations.NotNull;


/**
 * The only place that works with the "status" topic.
 * Publishers call the static methods. Subscribers register with {@link #subscribe(Disposable, Listener)}.
 *
 * @author Lekanich
 */
public final class EyeHelpStatusEvents {
	private static final Topic<Listener> TOPIC = Topic.create("Topic to observe changes of the status", Listener.class);

	private EyeHelpStatusEvents() {
	}

	public interface Listener {
		void statusChanged(@NotNull Status status);
	}

	public enum Status {
		/** the user turned the plugin back on, or a break is shown */
		ACTIVE,
		/** the user turned the plugin off for the day */
		TEMPORARY_DISABLED,
		ICON_CHANGE,
		/** the user is idle (in memory only, it does not change the disable for today flag) */
		IDLE,
		/** the user is back after the idle state */
		USER_BACK
	}

	/**
	 * @param parent the subscription ends when the parent is disposed
	 */
	public static void subscribe(@NotNull final Disposable parent, @NotNull final Listener listener) {
		ApplicationManager.getApplication().getMessageBus().connect(parent).subscribe(TOPIC, listener);
	}

	public static void publishActive() {
		publish(Status.ACTIVE);
	}

	public static void publishTemporaryDisabled() {
		publish(Status.TEMPORARY_DISABLED);
	}

	public static void publishIconChange() {
		publish(Status.ICON_CHANGE);
	}

	public static void publishIdle() {
		publish(Status.IDLE);
	}

	public static void publishUserBack() {
		publish(Status.USER_BACK);
	}

	private static void publish(final Status status) {
		ApplicationManager.getApplication().getMessageBus()
				.syncPublisher(TOPIC)
				.statusChanged(status);
	}
}
