package lekanich.eye.listener;

import com.intellij.util.messages.Topic;


/**
 * @author Lekanich
 */
public interface EyeHelpStatusListener {
	Topic<EyeHelpStatusListener> EYE_HELP_STATUS_TOPIC = Topic.create("Topic to observe changes of the status", EyeHelpStatusListener.class);

	void statusChanged(final Status status);

	enum Status {
		ACTIVE, TEMPORARY_DISABLED, DISABLED, ICON_CHANGE,
		/** the user is idle (in memory only, it does not change the disable for today flag) */
		IDLE,
		/** the user is back after the idle state */
		USER_BACK
	}
}
