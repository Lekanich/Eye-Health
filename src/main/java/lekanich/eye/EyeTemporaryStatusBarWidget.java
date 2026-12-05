package lekanich.eye;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.ui.UIBundle;
import com.intellij.util.Consumer;
import com.intellij.util.concurrency.EdtExecutorService;
import icons.EyeHelpIcons;
import lekanich.eye.listener.EyeHelpSingleton;
import lekanich.eye.listener.EyeHelpStatusEvents;
import lekanich.eye.listener.EyeHelpStatusEvents.Status;
import lekanich.eye.settings.PluginSettings;
import lekanich.eye.settings.PluginSettings.TemporaryDisableEyeHelpSetting;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.util.Optional;


/**
 * @author Lekanich
 */
public class EyeTemporaryStatusBarWidget
	implements StatusBarWidget, StatusBarWidget.Multiframe, StatusBarWidget.IconPresentation, EyeHelpStatusEvents.Listener {
	public static final String WIDGET_ID = "EyeHelpTemporaryDisable";
	private StatusBar statusBar;

	@Override
	public @NotNull String ID() {
		return WIDGET_ID;
	}

	@Override
	public @Nullable WidgetPresentation getPresentation() {
		return this;
	}

	@Override
	public void install(@NotNull final StatusBar statusBar) {
		this.statusBar = statusBar;
		statusBar.updateWidget(ID());

		// a click can come before the start-up activity ends, so subscribe the state handler here too
		EyeHelpSingleton.subscribeToStatus();
		EyeHelpStatusEvents.subscribe(this, this);
	}

	@Override
	public void statusChanged(@NotNull final Status status) {
		// the state changes are handled once in EyeHelpSingleton, the widget only refreshes
		EdtExecutorService.getInstance()
			.execute(() -> Optional.ofNullable(statusBar).ifPresent(bar -> bar.updateWidget(ID())));
	}

	@Override
	public void dispose() {
		statusBar = null;
	}

	@NotNull
	@Override
	public StatusBarWidget copy() {
		return new EyeTemporaryStatusBarWidget();
	}

	@Nullable
	private Project getProject() {
		return statusBar != null ? statusBar.getProject() : null;
	}

	@Override
	public @Nullable Consumer<MouseEvent> getClickConsumer() {
		if (!isEnabledInSettings()) {
			// the button is inactive while the plugin is off in Settings
			return null;
		}

		return mouseEvent -> {
			try {
				// notify about temporary disabling
				if (TemporaryDisableEyeHelpSetting.isTemporaryDisabled()) {
					EyeHelpStatusEvents.publishActive();
				} else {
					EyeHelpStatusEvents.publishTemporaryDisabled();
				}
			} catch (Exception e) {
				Messages.showMessageDialog(getProject(), e.getMessage(), UIBundle.message("error.dialog.title"), Messages.getErrorIcon());
			}
		};
	}

	@Override
	public @Nullable @Nls(capitalization = Nls.Capitalization.Sentence) String getTooltipText() {
		if (!isEnabledInSettings()) {
			return EyeBundle.message("eye.widget.disabled.in.settings");
		}

		return TemporaryDisableEyeHelpSetting.isTemporaryDisabled()
			? EyeBundle.message("eye.widget.temporary.enable")
			: EyeBundle.message("eye.widget.temporary.disable");
	}

	@Override
	public @NotNull Icon getIcon() {
		if (!isEnabledInSettings()) {
			return EyeHelpIcons.EYE_DISABLED;
		}

		if (TemporaryDisableEyeHelpSetting.isTemporaryDisabled() || EyeHelpSingleton.isIdle()) {
			return EyeHelpIcons.EYE_OFF;
		}

		return PluginSettings.getInstance().getState().getEyeType().getIcon();
	}

	private static boolean isEnabledInSettings() {
		return PluginSettings.getInstance().getState().isEnable();
	}
}
