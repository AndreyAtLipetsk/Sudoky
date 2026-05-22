package sudoku.game;

/** Текущая партия: стартовая расстановка, подсказки и состояние ввода. */
public final class SudokuSession {

	private final Difficulty difficulty;
	private final boolean[][] fixed;
	private final int[][] solution;
	private int[][] grid;
	/** Битовая маска заметок 1–9 (не более двух цифр в клетке). */
	private final int[][] notes = new int[9][9];

	public SudokuSession(Difficulty difficulty, SudokuGenerator.GeneratedPuzzle gen) {
		this.difficulty = difficulty;
		this.fixed = SudokuRules.copyFixed(gen.fixedClues());
		this.solution = SudokuRules.copy(gen.solution());
		this.grid = SudokuRules.copy(gen.puzzleInitial());
	}

	public Difficulty difficulty() {
		return difficulty;
	}

	public boolean isFixed(int r, int c) {
		return fixed[r][c];
	}

	public int cell(int r, int c) {
		return grid[r][c];
	}

	public boolean trySetDigit(int r, int c, int digit) {
		if (digit < 0 || digit > 9) {
			return false;
		}
		if (fixed[r][c]) {
			return false;
		}
		if (digit != 0 && !SudokuRules.isFilledValid(grid, r, c, digit)) {
			return false;
		}
		grid[r][c] = digit;
		if (digit != 0) {
			notes[r][c] = 0;
		}
		return true;
	}

	/** До двух кандидатов в пустой клетке; повторное нажатие снимает цифру. */
	public boolean toggleNote(int r, int c, int digit) {
		if (digit < 1 || digit > 9 || fixed[r][c] || grid[r][c] != 0) {
			return false;
		}
		int bit = 1 << digit;
		int mask = notes[r][c];
		if ((mask & bit) != 0) {
			notes[r][c] = mask & ~bit;
			return true;
		}
		if (Integer.bitCount(mask) >= 2) {
			return false;
		}
		notes[r][c] = mask | bit;
		return true;
	}

	public void clearNotes(int r, int c) {
		if (!fixed[r][c]) {
			notes[r][c] = 0;
		}
	}

	public int[] noteDigits(int r, int c) {
		int mask = notes[r][c];
		if (mask == 0) {
			return new int[0];
		}
		int[] buf = new int[2];
		int n = 0;
		for (int d = 1; d <= 9 && n < 2; d++) {
			if ((mask & (1 << d)) != 0) {
				buf[n++] = d;
			}
		}
		if (n == buf.length) {
			return buf;
		}
		int[] out = new int[n];
		System.arraycopy(buf, 0, out, 0, n);
		return out;
	}

	public int[][] snapshotGrid() {
		return SudokuRules.copy(grid);
	}

	public void applySolutionToGrid() {
		grid = SudokuRules.copy(solution);
	}

	/** Одна случайная пустая клетка или конфликтная — заменить на решение */
	public HintResult hintOne(java.util.Random rand) {
		java.util.List<int[]> empty = new java.util.ArrayList<>();
		java.util.List<int[]> conflict = new java.util.ArrayList<>();
		for (int r = 0; r < 9; r++) {
			for (int c = 0; c < 9; c++) {
				if (fixed[r][c]) {
					continue;
				}
				int v = grid[r][c];
				if (v == 0) {
					empty.add(new int[]{r, c});
				} else if (v != solution[r][c]) {
					conflict.add(new int[]{r, c});
				}
			}
		}
		if (!conflict.isEmpty()) {
			int[] rc = conflict.get(rand.nextInt(conflict.size()));
			placeHint(rc[0], rc[1]);
			return HintResult.updated(rc[0], rc[1], grid[rc[0]][rc[1]]);
		}
		if (empty.isEmpty()) {
			return HintResult.none();
		}
		int[] rc = empty.get(rand.nextInt(empty.size()));
		placeHint(rc[0], rc[1]);
		return HintResult.updated(rc[0], rc[1], grid[rc[0]][rc[1]]);
	}

	public boolean matchesSolution() {
		for (int r = 0; r < 9; r++) {
			for (int c = 0; c < 9; c++) {
				if (grid[r][c] != solution[r][c]) {
					return false;
				}
			}
		}
		return true;
	}

	/** Совпадает ли предложение игрока с эталоном текущего раунда. */
	public boolean matchesAgainst(int[][] proposal) {
		for (int r = 0; r < 9; r++) {
			for (int c = 0; c < 9; c++) {
				int v = proposal[r][c];
				if (v != solution[r][c]) {
					return false;
				}
			}
		}
		return true;
	}

	private void placeHint(int r, int c) {
		grid[r][c] = solution[r][c];
		notes[r][c] = 0;
	}

	public record HintResult(boolean didUpdate, int row, int col, int digit) {
		public static HintResult none() {
			return new HintResult(false, -1, -1, 0);
		}

		public static HintResult updated(int r, int c, int d) {
			return new HintResult(true, r, c, d);
		}
	}

}
