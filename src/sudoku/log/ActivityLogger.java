package sudoku.log;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import sudoku.support.AppPaths;

/**
 * Журнал действий пользователей и изменений состояния (поле судоку в компактном виде).
 */
public final class ActivityLogger {

	public static final String USER_SYSTEM = "SYSTEM";
	public static final String CAT_ERROR = "ERROR";
	public static final String CAT_LOGIN = "LOGIN";
	public static final String CAT_LOGOUT = "LOGOUT";
	public static final String CAT_REGISTER = "REGISTER";
	public static final String CAT_NEW_GAME = "NEW_GAME";
	public static final String CAT_CELL_EDIT = "CELL_EDIT";
	public static final String CAT_STATE = "STATE";
	public static final String CAT_HINT = "HINT";
	public static final String CAT_CHECK = "CHECK";
	public static final String CAT_REPORT = "REPORT";
	public static final String CAT_LOG_VIEW = "LOG_VIEW";

	private static final DateTimeFormatter TS =
			DateTimeFormatter.ISO_LOCAL_DATE_TIME.withZone(ZoneId.systemDefault());

	private static ActivityLogger instance;

	private final Path logPath;

	private ActivityLogger(Path logPath) {
		this.logPath = logPath;
	}

	public static synchronized ActivityLogger init() throws IOException {
		Path p = AppPaths.activityLog();
		instance = new ActivityLogger(p);
		return instance;
	}

	public static ActivityLogger get() {
		if (instance == null) {
			try {
				init();
			} catch (IOException e) {
				instance = null;
				throw new IllegalStateException("Журнал не инициализирован", e);
			}
		}
		return instance;
	}

	public synchronized void log(String user, String category, String detail) {
		Objects.requireNonNull(user);
		Objects.requireNonNull(category);
		String safeDetail = sanitize(detail == null ? "" : detail);
		String line = TS.format(Instant.now()) + "\t" + sanitize(user) + "\t"
				+ sanitize(category) + "\t" + safeDetail + System.lineSeparator();
		try {
			try (BufferedWriter w = Files.newBufferedWriter(logPath,
					StandardCharsets.UTF_8,
					StandardOpenOption.CREATE,
					StandardOpenOption.APPEND)) {
				w.write(line);
			}
		} catch (IOException e) {
			System.err.println("Не удалось записать журнал: " + e);
		}
	}

	/** Короткая запись состояния поля: 81 символ 1–9 или 0 для пустой клетки. */
	public synchronized void logStateCompact(String user, int[][] grid) {
		StringBuilder sb = new StringBuilder(81);
		for (int r = 0; r < 9; r++) {
			for (int c = 0; c < 9; c++) {
				sb.append(grid[r][c] <= 0 || grid[r][c] > 9 ? '0' : (char) ('0' + grid[r][c]));
			}
		}
		log(user, CAT_STATE, sb.toString());
	}

	private static String sanitize(String s) {
		return s.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ');
	}
}
