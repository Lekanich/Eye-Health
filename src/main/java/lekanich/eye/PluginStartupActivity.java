package lekanich.eye;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.extensions.ExtensionNotApplicableException;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import lekanich.eye.exercise.ExerciseKeeper;
import lekanich.eye.exercise.EyeExercise;
import lekanich.eye.listener.EyeHelpEvents;
import lekanich.eye.listener.EyeHelpSingleton;
import lekanich.eye.listener.EyeHelpStatusEvents;
import lekanich.eye.settings.PluginSettings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


/**
 * @author Lekanich
 */
public class PluginStartupActivity implements ProjectActivity {
	private static final AtomicBoolean STARTED = new AtomicBoolean(false);

	public PluginStartupActivity() {
		if (ApplicationManager.getApplication().isUnitTestMode()) {
			throw ExtensionNotApplicableException.create();
		}
	}

	@Nullable
	@Override
	public Object execute(@NotNull final Project project, @NotNull final Continuation<? super Unit> continuation) {
		// the plugin is application-wide: run the start-up once, not for each opened project
		if (!STARTED.compareAndSet(false, true)) {
			return null;
		}

		// register topic and subscribe listener to do payload
		EyeHelpEvents.subscribe(EyeHelpSingleton.getInstance());

		// handle the status changes once, not once for each project frame widget
		EyeHelpStatusEvents.subscribe(PluginSettings.getInstance(), status -> {
			if (status == EyeHelpStatusEvents.Status.ACTIVE) {
				PluginSettings.TemporaryDisableEyeHelpSetting.reactivate();
			} else if (status == EyeHelpStatusEvents.Status.TEMPORARY_DISABLED) {
				PluginSettings.TemporaryDisableEyeHelpSetting.deactivateEyeHelp();
			}
		});

		// load list of exercises
		EyeHelpSingleton.getInstance().setExercises(new ExerciseKeeper(EyeExercise.findExercises()));

		EyeHelpEvents.publishNextRestEvent();
		return null;
	}
}
