package sudoku.auth;

import java.util.HexFormat;

public final class User {

	private final String login;
	private final int iterations;
	private final byte[] salt;
	private final String hashHex;

	public User(String login, int iterations, byte[] salt, String hashHex) {
		this.login = login.trim();
		this.iterations = iterations;
		this.salt = salt.clone();
		this.hashHex = hashHex;
	}

	public String login() {
		return login;
	}

	byte[] salt() {
		return salt.clone();
	}

	String hexHash() {
		return hashHex;
	}

	String toStoredLine() {
		return iterations + ":" + HexFormat.of().formatHex(salt) + ":" + hashHex + ":" + login;
	}

	static User fromStoredLine(String line) {
		String[] p = line.split(":", 4);
		if (p.length != 4) {
			throw new IllegalArgumentException();
		}
		int itr = Integer.parseInt(p[0]);
		byte[] salt = HexFormat.of().parseHex(p[1]);
		String hx = p[2];
		String login = p[3];
		return new User(login, itr, salt, hx);
	}
}
