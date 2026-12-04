package lekanich.eye.exercise;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.util.io.FileUtil;
import com.intellij.util.ResourceUtil;
import com.intellij.util.io.URLUtil;
import com.intellij.util.xmlb.annotations.Attribute;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.ToString;


/**
 * @author Lekanich
 */
@ToString
@RequiredArgsConstructor
public class EyeExercise {
	private static final Logger log = Logger.getInstance(EyeExercise.class);

	private static final String MAIN_FOLDER = "/exercises";

	@Attribute("file")
	private final String fileName;

	private volatile String cache = null;

	public static List<EyeExercise> findExercises() {
		String text = "";
		try {
			final URL resource = ResourceUtil.getResource(EyeExercise.class.getClassLoader(), MAIN_FOLDER, "list.txt");
			if (resource == null) {
				log.warn("The list of exercises is not found");
			} else {
				text = ResourceUtil.loadText(URLUtil.openStream(resource));
			}
		} catch (IOException e) {
			log.warn("Cannot read the list of exercises", e);
		}
		return parseList(text);
	}

	/**
	 * @param text file names separated by whitespace
	 * @return exercises without blank entries
	 */
	public static List<EyeExercise> parseList(final String text) {
		return Stream.of(text.split("\\s+"))
				.filter(name -> !name.isBlank())
				.map(EyeExercise::new)
				.collect(Collectors.toList());
	}

	public String getExerciseText() {
		if (cache != null) {
			return cache;
		}

		synchronized (this) {
			if (cache != null) {
				return cache;
			}

			final String loaded = ReadAction.compute(this::loadExerciseText);
			final String dummyMessage = "Please report this to plugin provider";
			if (loaded == null) {
				log.warn("Exercise text for '" + fileName + "' is not found. " + dummyMessage);
				return dummyMessage;
			}

			cache = loaded;
			return loaded;
		}
	}

	private String loadExerciseText() {
		try {
			final File file = new File(fileName);
			if (file.isAbsolute() && file.exists()) {
				return FileUtil.loadFile(file);
			} else {
				final InputStream stream = ResourceUtil.getResourceAsStream(getClass().getClassLoader(), MAIN_FOLDER, fileName);
				if (stream == null) {
					return null;
				}
				return ResourceUtil.loadText(stream);
			}
		} catch (IOException e) {
			log.error("Error loading exercise text from " + fileName, e);
			return null;
		}
	}
}
