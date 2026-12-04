package lekanich.eye.action;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import org.jetbrains.annotations.NotNull;
import lekanich.eye.listener.EyeHelpStatusEvents;
import lekanich.eye.settings.PluginSettings;


/**
 * @author Lekanich
 */
public class EyeHelpAction extends AnAction {

	@Override
	public void actionPerformed(@NotNull final AnActionEvent e) {
		// automatic enable functionality
		PluginSettings.getInstance()
				.getState()
				.setEnable(true);

		// notify about temporary disabling
		EyeHelpStatusEvents.publishActive();
	}

	@Override
	public @NotNull ActionUpdateThread getActionUpdateThread() {
		return ActionUpdateThread.BGT;
	}

	@Override
	public void update(@NotNull final AnActionEvent e) {
		super.update(e);

		e.getPresentation().setEnabled(PluginSettings.isDisabled());
	}
}
