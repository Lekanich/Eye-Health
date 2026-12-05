package lekanich.eye.listener;

import com.intellij.openapi.util.Disposer;
import com.intellij.util.concurrency.EdtExecutorService;
import lekanich.eye.exercise.ExerciseKeeper;
import lekanich.eye.settings.EffectiveSettings;
import lekanich.eye.settings.PluginSettings;
import lekanich.eye.settings.PluginSettings.TemporaryDisableEyeHelpSetting;
import lekanich.eye.ui.EyeHelpDialog;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.Collections;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;


/**
 * @author Lekanich
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EyeHelpSingleton implements EyeHelpEvents.Listener {
	private static final long EVENT_MASK = AWTEvent.MOUSE_EVENT_MASK
			| AWTEvent.MOUSE_MOTION_EVENT_MASK
			| AWTEvent.MOUSE_WHEEL_EVENT_MASK
			| AWTEvent.KEY_EVENT_MASK
			| AWTEvent.FOCUS_EVENT_MASK;
	@Getter
	private static final EyeHelpSingleton instance = new EyeHelpSingleton();
	private static final IdleListener IDLE_LISTENER = new IdleListener();

	static {
		// register once: a repeated registration makes the listener run many times for each event
		Toolkit.getDefaultToolkit().addAWTEventListener(IDLE_LISTENER, EVENT_MASK);
	}

	private static final AtomicBoolean STATUS_SUBSCRIBED = new AtomicBoolean(false);
	private static final AtomicBoolean DISPOSAL_REGISTERED = new AtomicBoolean(false);

	private final AtomicReference<ScheduledFuture<?>> future = new AtomicReference<>(null);
	private final AtomicReference<ExerciseKeeper> exercises = new AtomicReference<>(new ExerciseKeeper(Collections.emptyList()));

	/**
	 * On unload of the plugin: remove the listener and the scheduled break of the old version.
	 * It is not in the static initializer, because a class initializer must not request a service.
	 * Safe to call many times.
	 */
	public static void registerDisposal() {
		if (DISPOSAL_REGISTERED.compareAndSet(false, true)) {
			Disposer.register(PluginSettings.getInstance(), () -> {
				Toolkit.getDefaultToolkit().removeAWTEventListener(IDLE_LISTENER);
				instance.cancelScheduled();
			});
		}
	}

	/**
	 * Handle the status changes once for the whole application, not once for each project frame widget.
	 * Safe to call many times.
	 */
	public static void subscribeToStatus() {
		if (STATUS_SUBSCRIBED.compareAndSet(false, true)) {
			EyeHelpStatusEvents.subscribe(PluginSettings.getInstance(), EyeHelpSingleton::onStatus);
		}
	}

	private static void onStatus(final EyeHelpStatusEvents.Status status) {
		if (status == EyeHelpStatusEvents.Status.ACTIVE) {
			TemporaryDisableEyeHelpSetting.reactivate();
		} else if (status == EyeHelpStatusEvents.Status.TEMPORARY_DISABLED) {
			TemporaryDisableEyeHelpSetting.deactivateEyeHelp();
		}
	}

	public static boolean isIdle() {
		return IDLE_LISTENER.isIdle();
	}

	@NotNull
	public ExerciseKeeper getExercises() {
		return exercises.get();
	}

	public void setExercises(@NotNull final ExerciseKeeper exercises) {
		this.exercises.set(exercises);
	}

	private synchronized void cancelScheduled() {
		final ScheduledFuture<?> scheduled = future.getAndSet(null);
		if (scheduled != null) {
			scheduled.cancel(false);
		}
	}

	@Override
	public synchronized void scheduleEyeHelp(final long delayInSeconds) {
		cancelScheduled();

		future.set(EdtExecutorService.getScheduledExecutorInstance()
				.schedule(EyeHelpSingleton::showBreak, delayInSeconds, TimeUnit.SECONDS));
	}

	private static void showBreak() {
		if (PluginSettings.getInstance().isDisposed()) {
			return;
		}

		final long idleInMS = TimeUnit.SECONDS.toMillis(EffectiveSettings.idleTime(PluginSettings.getInstance().getState()));
		// idle is counted from IDE events only, so it is not valid when breaks must show for a minimized IDE
		if (!PluginSettings.isActiveWhenMinimized() && IDLE_LISTENER.checkIdle(idleInMS)) {
			// the next break starts when the user is back
			return;
		}

		EyeHelpDialog.showForProject();
	}
}
