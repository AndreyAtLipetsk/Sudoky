package sudoku.report;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import sudoku.support.AppPaths;

/**
 * Генерация текстового отчёта по журналу активности пользователей.
 */
public final class ReportGenerator {

	private ReportGenerator() {
	}

	public static Path generateDefaultTextReport(String preparedByLogin) throws IOException {
		Path log = AppPaths.activityLog();
		Path out = AppPaths.reportsDir().resolve(reportFileName(LocalDateTime.now()));
		writeTextReport(log, out, preparedByLogin);
		return out;
	}

	private static String reportFileName(LocalDateTime t) {
		return "report_activity_" + DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.ROOT).format(t) + ".txt";
	}

	public static void writeTextReport(Path logPath, Path output, String preparedByLogin) throws IOException {
		Map<String, Integer> counters = new LinkedHashMap<>();
		List<String> recent = new ArrayList<>();
		long linesSeen = 0;
		if (Files.isRegularFile(logPath)) {
			List<String> allLines = Files.readAllLines(logPath, StandardCharsets.UTF_8);
			for (String line : allLines) {
				linesSeen++;
				if (line.startsWith("#")) {
					continue;
				}
				recent.add(line);
				if (recent.size() > 350) {
					recent.remove(0);
				}
				String[] p = line.split("\t");
				String category = "UNKNOWN";
				if (p.length >= 3) {
					category = p[2].trim();
				}
				int n = counters.getOrDefault(category, Integer.valueOf(0)).intValue() + 1;
				counters.put(category, Integer.valueOf(n));
			}
		}

		try (BufferedWriter w = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
			w.write("Отчёт по журналу действий Sudoky");
			w.newLine();
			w.write("Сформирован: " + LocalDateTime.now());
			w.newLine();
			if (preparedByLogin != null) {
				w.write("Подготовил: " + preparedByLogin);
				w.newLine();
			}
			w.write("Источник: " + logPath.toAbsolutePath());
			w.newLine();
			w.write("Строк в журнале (включая возможные ошибки парсинга): " + linesSeen);
			w.newLine();
			w.newLine();
			w.write("Сводка по категориям событий:");
			w.newLine();
			for (Map.Entry<String, Integer> e : counters.entrySet()) {
				w.write(" - ");
				w.write(e.getKey());
				w.write(": ");
				w.write(Integer.toString(e.getValue().intValue()));
				w.newLine();
			}
			w.newLine();
			w.write("Последние записи (до 350 строк, от старых к новым среди сохранённого буфера):");
			w.newLine();
			for (String ln : recent) {
				w.write(ln);
				w.newLine();
			}
		}
	}
}
