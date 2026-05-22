package sudoku.game;

/** Запасной пример («типичный» судоку из популярных учебников / Википедии). */
final class SudokuTemplates {

	static SudokuGenerator.GeneratedPuzzle easyClassicFromBook() {
		int[][] sol = digits81(
				"534678912672195348198342567859761423426853791713924856961537284287419635345286179");
		int[][] puzzle = digits81(
				"530070000600195000098000060800060003400803001700020006060000280000419005000080079");
		boolean[][] fix = new boolean[9][9];
		for (int r = 0; r < 9; r++) {
			for (int c = 0; c < 9; c++) {
				fix[r][c] = puzzle[r][c] != 0;
			}
		}
		return new SudokuGenerator.GeneratedPuzzle(puzzle, sol, fix);
	}

	private static int[][] digits81(String s) {
		if (s.length() != 81) {
			throw new IllegalArgumentException(String.valueOf(s.length()));
		}
		int[][] g = new int[9][9];
		int i = 0;
		for (int r = 0; r < 9; r++) {
			for (int c = 0; c < 9; c++) {
				g[r][c] = s.charAt(i++) - '0';
			}
		}
		return g;
	}

	private SudokuTemplates() {
	}
}
