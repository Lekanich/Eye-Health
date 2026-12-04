package lekanich;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;


/**
 * @author Lekanich
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DeveloperUtil {
	private static final boolean DEBUG_MODE = Boolean.getBoolean("eye.debug.run");

	public static boolean isDebugMode() {
		return DEBUG_MODE;
	}
}
