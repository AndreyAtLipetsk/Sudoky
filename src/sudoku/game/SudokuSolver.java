package sudoku.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Решатель с перебором; для генерации задач — ограниченный подсёт числа решений. */
public final class SudokuSolver {

	private SudokuSolver() {
	}

	public static boolean solve(int[][] grid) {
		return solve(grid, 0, 0);
	}

	private static boolean solve(int[][] grid, int r, int c) {
		if (r == 9) {
			return true;
		}
		int nr = (c == 8) ? r + 1 : r;
		int nc = (c == 8) ? 0 : c + 1;
		if (grid[r][c] != 0) {
			return solve(grid, nr, nc);
		}
		for (int d = 1; d <= 9; d++) {
			if (SudokuRules.isFilledValid(grid, r, c, d)) {
				grid[r][c] = d;
				if (solve(grid, nr, nc)) {
					return true;
				}
				grid[r][c] = 0;
			}
		}
		return false;
	}

	/** Полностью решённое поле: заполняются три диагональных блока, затем решатель дополняет сетку. */
	public static int[][] generateSolved(Random rand) {
		int[][] g = new int[9][9];
		fillThreeDiagonalBlocks(g, rand);
		int[][] solved = SudokuRules.copy(g);
		if (!solve(solved)) {
			return generateSolved(rand);
		}
		return solved;
	}

	private static void fillThreeDiagonalBlocks(int[][] g, Random rand) {
		for (int b = 0; b < 3; b++) {
			List<Integer> dig = digitsShuffled(rand);
			int idx = 0;
			for (int r = b * 3; r < b * 3 + 3; r++) {
				for (int c = b * 3; c < b * 3 + 3; c++) {
					g[r][c] = dig.get(idx++);
				}
			}
		}
	}

	private static List<Integer> digitsShuffled(Random rand) {
		List<Integer> d = new ArrayList<>();
		for (int i = 1; i <= 9; i++) {
			d.add(i);
		}
		Collections.shuffle(d, rand);
		return d;
	}

	/**
	 * Количество решений с ограничением (останов после max).
	 *
	 * @return число решений вплоть до max включительно
	 */
	public static int countSolutionsUpTo(int[][] grid0, int max) {
		int[][] g = SudokuRules.copy(grid0);
		return countIntern(g, 0, 0, 0, max);
	}

	private static int countIntern(int[][] grid, int r, int c, int acc, int max) {
		if (acc >= max) {
			return acc;
		}
		if (r == 9) {
			return acc + 1;
		}
		int nr = (c == 8) ? r + 1 : r;
		int nc = (c == 8) ? 0 : c + 1;
		if (grid[r][c] != 0) {
			return countIntern(grid, nr, nc, acc, max);
		}
		for (int d = 1; d <= 9; d++) {
			if (SudokuRules.isFilledValid(grid, r, c, d)) {
				grid[r][c] = d;
				acc = countIntern(grid, nr, nc, acc, max);
				grid[r][c] = 0;
				if (acc >= max) {
					return acc;
				}
			}
		}
		return acc;
	}

}
