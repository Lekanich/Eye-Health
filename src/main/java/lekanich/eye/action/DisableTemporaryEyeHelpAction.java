package lekanich.eye.action;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import lekanich.eye.listener.EyeHelpStatusEvents;
import lekanich.eye.settings.PluginSettings.TemporaryDisableEyeHelpSetting;
import org.jetbrains.annotations.NotNull;


/**
 * @author Lekanich
 */
public class DisableTemporaryEyeHelpAction extends AnAction {

	@Override
	public void actionPerformed(@NotNull final AnActionEvent e) {
		// notify about temporary disabling
		EyeHelpStatusEvents.publishTemporaryDisabled();
	}

	@Override
	public @NotNull ActionUpdateThread getActionUpdateThread() {
		return ActionUpdateThread.BGT;
	}

	@Override
	public void update(@NotNull final AnActionEvent e) {
		super.update(e);
		e.getPresentation().setEnabled(!TemporaryDisableEyeHelpSetting.isTemporaryDisabled());
	}
}
