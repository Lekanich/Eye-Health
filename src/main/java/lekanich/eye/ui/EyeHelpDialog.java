package lekanich.eye.ui;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.wm.WindowManager;
import com.intellij.openapi.wm.ex.WindowManagerEx;
import com.intellij.util.ui.JBUI;
import lekanich.eye.EyeBundle;
import lekanich.eye.listener.EyeHelpEvents;
import lekanich.eye.listener.EyeHelpSingleton;
import lekanich.eye.logic.ExerciseTuple;
import lekanich.eye.settings.EffectiveSettings;
import lekanich.eye.settings.PluginSettings;
import lekanich.eye.settings.PluginSettings.TemporaryDisableEyeHelpSetting;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;
import java.util.stream.Stream;


/**
 * @author Lekanich
 */
public class EyeHelpDialog extends DialogWrapper {
    private static final Logger log = Logger.getInstance(EyeHelpDialog.class);
    private static EyeHelpDialog ourInstance;
    private final EyeHelpPanel centralPanel;

    public EyeHelpDialog(@NotNull final Window parent) {
        super(parent, true);
        setModal(false);
        setTitle(EyeBundle.message("eye.dialog.title"));
        this.centralPanel = new EyeHelpPanel(this, EyeHelpSingleton.getInstance().getExercises());
        // closing the dialog disposes the panel and stops its countdown
        Disposer.register(getDisposable(), centralPanel);
        final boolean postpone = PluginSettings.getInstance().getState().isPostpone();
        setCancelButtonText(EyeBundle.message(postpone ? "eye.dialog.postpone.button.txt" : "eye.dialog.close.button.txt"));
        init();
    }

    @Override
    protected Action @NotNull [] createActions() {
        return new Action[]{getCancelAction()};
    }

    @Nullable
    @Override
    protected JComponent createSouthPanel() {
        // the only button sits in the center at the bottom
        final JButton button = createJButtonForAction(getCancelAction());
        final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        // no gap above (the timer has its own), a gap below
        panel.setBorder(JBUI.Borders.emptyBottom(12));
        panel.add(button);
        return panel;
    }

    /**
     * The button, ESC and the close of the window postpone the break.
     */
    @Override
    public void doCancelAction() {
        final PluginSettings.PluginAppState state = PluginSettings.getInstance().getState();
        if (state.isPostpone()) {
            // the next break comes after the postpone time, not after the full work time
            EyeHelpEvents.publishRestEventIn(EffectiveSettings.durationPostpone(state));
        } else {
            EyeHelpEvents.publishNextRestEvent();
        }

        close(CANCEL_EXIT_CODE);
    }

    /**
     * The countdown is over: the break is done, so the next one comes after the full work time.
     */
    public void finishBreak() {
        EyeHelpEvents.publishNextRestEvent();

        close(CANCEL_EXIT_CODE);
    }

    @NotNull
    @Override
    protected DialogStyle getStyle() {
        return DialogStyle.COMPACT;
    }

    @Nullable
    @Override
    protected JComponent createCenterPanel() {
        return this.centralPanel;
    }

    @Override
    public void show() {
        if (centralPanel.isLunch()) {
            // the lunch exercise is used up only when the user can see it
            ExerciseTuple.markLunchShown(PluginSettings.getInstance().getState());
        }
        super.show();
    }

    @NonNls
    private static Optional<Project> getActiveProject() {
        @NotNull final Project[] projects = ProjectManager.getInstance().getOpenProjects();
        return Stream.of(projects)
                .filter(project -> Optional.ofNullable(
                        WindowManager.getInstance().getFrame(project))
                        .map(JFrame::isActive)
                        .orElse(false)
                )
                .findAny();
    }

    public static void showForProject() {
        final Window w = getActiveProject()
                .map(project -> WindowManagerEx.getInstanceEx().suggestParentWindow(project))
                .orElseGet(() -> Optional.ofNullable(WindowManagerEx.getInstanceEx().getMostRecentFocusedWindow())
                        .orElseGet(() -> WindowManagerEx.getInstanceEx().findVisibleFrame())
                );
        if (ourInstance != null && ourInstance.isVisible()) {
            ourInstance.dispose();
        }

        // only show() books the next break, so book it here when nothing is shown
        if (PluginSettings.isDisabled()) {
            if (TemporaryDisableEyeHelpSetting.isTemporaryDisabled()) {
                // off for today: book once, after the midnight
                TemporaryDisableEyeHelpSetting.bookAfterMidnight();
            }
            // when the plugin is off in the settings, turning it on books the break
            return;
        }

        if (w == null) {
            EyeHelpEvents.publishNextRestEvent();
            return;
        }

        if (!(w.isActive() || PluginSettings.isActiveWhenMinimized())) {
            // nothing is shown, so book the next break here
            log.info("Window '" + w.getName() + "' is not active, skip the break");
            EyeHelpEvents.publishNextRestEvent();
            return;
        }

        ourInstance = new EyeHelpDialog(w);
        ourInstance.show();
    }
}
