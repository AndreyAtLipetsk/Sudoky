package sudoku.game;

public final class SudokuRules {

	private SudokuRules() {
	}

	public static boolean isFilledValid(int[][] g, int row, int col, int digit) {
		for (int c = 0; c < 9; c++) {
			if (c != col && g[row][c] == digit) {
				return false;
			}
		}
		for (int r = 0; r < 9; r++) {
			if (r != row && g[r][col] == digit) {
				return false;
			}
		}
		int br = row / 3 * 3;
		int bc = col / 3 * 3;
		for (int r = br; r < br + 3; r++) {
			for (int c = bc; c < bc + 3; c++) {
				if ((r != row || c != col) && g[r][c] == digit) {
					return false;
				}
			}
		}
		return true;
	}

	public static int[][] copy(int[][] g) {
		int[][] x = new int[9][9];
		for (int r = 0; r < 9; r++) {
			System.arraycopy(g[r], 0, x[r], 0, 9);
		}
		return x;
	}

	public static boolean[][] copyFixed(boolean[][] f) {
		boolean[][] x = new boolean[9][9];
		for (int r = 0; r < 9; r++) {
			System.arraycopy(f[r], 0, x[r], 0, 9);
		}
		return x;
	}
}
