package sudoku.auth;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sudoku.support.AppPaths;

public final class UserRepository {

	public synchronized List<User> loadAll() throws IOException {
		Path f = AppPaths.usersFile();
		if (!Files.isRegularFile(f)) {
			return new ArrayList<>();
		}
		List<String> lines = Files.readAllLines(f, StandardCharsets.UTF_8);
		ArrayList<User> out = new ArrayList<>();
		for (String ln : lines) {
			String t = ln.trim();
			if (t.isEmpty() || t.startsWith("#")) {
				continue;
			}
			try {
				out.add(User.fromStoredLine(t));
			} catch (Exception e) {
				//
			}
		}
		return out;
	}

	public synchronized void saveAll(Iterable<User> users) throws IOException {
		Path f = AppPaths.usersFile();
		StringBuilder sb = new StringBuilder();
		sb.append("# Sudoky users: iterations:salt(hex):pbkdf2_hex:login").append(System.lineSeparator());
		for (User u : users) {
			sb.append(u.toStoredLine()).append(System.lineSeparator());
		}
		Files.writeString(f, sb.toString(), StandardCharsets.UTF_8,
				StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
	}

	public synchronized Optional<User> findByLogin(String login) throws IOException {
		String need = normalizeLogin(login);
		for (User u : loadAll()) {
			if (u.login().equalsIgnoreCase(need)) {
				return Optional.of(u);
			}
		}
		return Optional.empty();
	}

	private static String normalizeLogin(String s) {
		return s.trim();
	}

	public synchronized void upsert(User u) throws IOException {
		List<User> all = loadAll();
		all.removeIf(x -> x.login().equalsIgnoreCase(u.login()));
		all.add(u);
		saveAll(all);
	}
}
