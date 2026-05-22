package sudoku.support;

import java.nio.file.Files;
import java.nio.file.Path;

/** Пути данных приложения относительно рабочей директории процесса. */
public final class AppPaths {

	private AppPaths() {
	}

	public static Path root() throws java.io.IOException {
		Path dir = Path.of("SudokyData").toAbsolutePath();
		Files.createDirectories(dir);
		return dir;
	}

	public static Path usersFile() throws java.io.IOException {
		return root().resolve("users.dat");
	}

	public static Path activityLog() throws java.io.IOException {
		return root().resolve("activity.log");
	}

	public static Path reportsDir() throws java.io.IOException {
		Path d = root().resolve("reports");
		Files.createDirectories(d);
		return d;
	}
}
