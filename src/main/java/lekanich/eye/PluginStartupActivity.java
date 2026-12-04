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
import lekanich.eye.listener.EyeHelpListener;
import lekanich.eye.listener.EyeHelpSingleton;
import lekanich.eye.ui.EyeHelpDialog;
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
		ApplicationManager.getApplication().getMessageBus().connect()
				.subscribe(EyeHelpListener.EYE_HELP_TOPIC, EyeHelpSingleton.getInstance());

		// load list of exercises
		EyeHelpSingleton.getInstance().setExercises(new ExerciseKeeper(EyeExercise.findExercises()));

		EyeHelpDialog.publishNextRestEvent();
		return null;
	}
}
