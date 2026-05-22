package sudoku.auth;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.HexFormat;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class PasswordHasher {

	private static final int ITERATIONS = 65_536;
	private static final int KEY_BYTES = 32;
	private static final SecureRandom RND = new SecureRandom();

	static byte[] salt() {
		byte[] salt = new byte[16];
		RND.nextBytes(salt);
		return salt;
	}

	static String deriveHex(char[] password, byte[] salt) throws GeneralSecurityException {
		KeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BYTES * 8);
		SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
		byte[] encoded = skf.generateSecret(spec).getEncoded();
		return HexFormat.of().formatHex(encoded);
	}

	static boolean equalsHexDerived(char[] password, byte[] salt, String hexHash) throws GeneralSecurityException {
		String cand = deriveHex(password, salt);
		return cand.equalsIgnoreCase(hexHash);
	}

	static int iterations() {
		return ITERATIONS;
	}

	private PasswordHasher() {
	}
}
