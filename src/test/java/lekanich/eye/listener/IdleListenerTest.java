package lekanich.eye.listener;

import java.awt.Panel;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import lekanich.eye.settings.PluginSettings;


public class IdleListenerTest extends BasePlatformTestCase {
	public void testUserBackAfterIdleBooksNextBreak() {
		PluginSettings.getInstance().getState().setEnable(true);
		final List<Long> booked = new ArrayList<>();
		final List<EyeHelpStatusEvents.Status> statuses = new ArrayList<>();
		EyeHelpEvents.subscribe(booked::add);
		EyeHelpStatusEvents.subscribe(getTestRootDisposable(), statuses::add);

		final IdleListener listener = new IdleListener();
		// a negative idle time means the last event is always older than the idle time
		assertTrue(listener.checkIdle(-1));
		assertTrue(listener.isIdle());
		assertTrue(booked.isEmpty());

		listener.eventDispatched(new MouseEvent(new Panel(), MouseEvent.MOUSE_MOVED, 0, 0, 0, 0, 0, false));

		assertFalse(listener.isIdle());
		assertEquals(1, booked.size());
		assertEquals(List.of(EyeHelpStatusEvents.Status.IDLE, EyeHelpStatusEvents.Status.USER_BACK), statuses);
	}
}
