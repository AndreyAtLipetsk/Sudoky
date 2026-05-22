package sudoku.auth;

import java.security.GeneralSecurityException;
import java.util.Optional;

import sudoku.log.ActivityLogger;

public final class AuthService {

	private final UserRepository repo;

	private volatile String currentLogin;

	public AuthService(UserRepository repo) {
		this.repo = repo;
	}

	public Optional<String> getCurrentLogin() {
		return Optional.ofNullable(currentLogin);
	}

	public void logout(ActivityLogger logger) {
		String u = currentLogin;
		currentLogin = null;
		if (u != null) {
			logger.log(u, ActivityLogger.CAT_LOGOUT, "выход из учётной записи");
		}
	}

	public RegistrationResult register(String login, char[] password) {
		try {
			String ln = sanitizeLogin(login);
			if (ln.length() < 3) {
				return RegistrationResult.fail("Логин слишком короткий (минимум 3 символа).");
			}
			if (password == null || password.length < 4) {
				return RegistrationResult.fail("Пароль слишком короткий (минимум 4 символа).");
			}
			if (repo.findByLogin(ln).isPresent()) {
				return RegistrationResult.fail("Пользователь с таким логином уже существует.");
			}
			byte[] salt = PasswordHasher.salt();
			String hash = PasswordHasher.deriveHex(password, salt);
			User user = new User(ln, PasswordHasher.iterations(), salt, hash);
			repo.upsert(user);
			ActivityLogger.get().log(ln, ActivityLogger.CAT_REGISTER, "новая регистрация");
			return RegistrationResult.ok();
		} catch (Exception e) {
			return RegistrationResult.fail("Не удалось зарегистрироваться: " + e.getMessage());
		}
	}

	public LoginResult login(String login, char[] password) {
		try {
			String ln = sanitizeLogin(login);
			Optional<User> uo = repo.findByLogin(ln);
			if (uo.isEmpty()) {
				return LoginResult.fail("Пользователь не найден.", "Проверьте логин или зарегистрируйтесь заново.");
			}
			User u = uo.get();
			if (!PasswordHasher.equalsHexDerived(password == null ? new char[0] : password, u.salt(), u.hexHash())) {
				return LoginResult.fail("Неверный пароль.", "Если пароль забыт — создайте нового пользователя с другим именем или обратитесь к преподавателю.");
			}
			currentLogin = u.login();
			ActivityLogger.get().log(currentLogin, ActivityLogger.CAT_LOGIN, "успешный вход");
			return LoginResult.ok();
		} catch (GeneralSecurityException e) {
			return LoginResult.fail("Ошибка проверки пароля.", "Попробуйте перезапустить приложение.");
		} catch (Exception e) {
			return LoginResult.fail(e.getMessage(), "Проверьте файл пользователей в папке SudokyData.");
		}
	}

	private static String sanitizeLogin(String login) {
		if (login == null) {
			return "";
		}
		return login.trim();
	}

	public record RegistrationResult(boolean success, String message) {
		public static RegistrationResult ok() {
			return new RegistrationResult(true, "");
		}

		public static RegistrationResult fail(String message) {
			return new RegistrationResult(false, message);
		}
	}

	public record LoginResult(boolean success, String message, String recommendation) {
		public static LoginResult ok() {
			return new LoginResult(true, "", "");
		}

		public static LoginResult fail(String message, String recommendation) {
			return new LoginResult(false, message, recommendation);
		}
	}
}
