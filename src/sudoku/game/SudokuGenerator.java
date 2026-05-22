package sudoku.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class SudokuGenerator {

	private SudokuGenerator() {
	}

	public static GeneratedPuzzle generate(Random rand, Difficulty diff) {
		int minFilled = Math.max(22, diff.minFilledCells());
		for (int attempt = 0; attempt < 60; attempt++) {
			long end = System.currentTimeMillis() + 9_000;
			int[][] solved = SudokuSolver.generateSolved(rand);
			int[][] puzzle = SudokuRules.copy(solved);

			List<int[]> coords = new ArrayList<>(81);
			for (int r = 0; r < 9; r++) {
				for (int c = 0; c < 9; c++) {
					coords.add(new int[]{r, c});
				}
			}
			Collections.shuffle(coords, rand);

			for (int[] rc : coords) {
				if (filledCount(puzzle) <= minFilled) {
					break;
				}
				int r = rc[0];
				int c = rc[1];
				int backup = puzzle[r][c];
				if (backup == 0) {
					continue;
				}
				puzzle[r][c] = 0;
				if (SudokuSolver.countSolutionsUpTo(puzzle, 2) != 1) {
					puzzle[r][c] = backup;
				}
				if (System.currentTimeMillis() > end) {
					break;
				}
			}

			if (filledCount(puzzle) >= minFilled) {
				boolean[][] fixed = new boolean[9][9];
				for (int r = 0; r < 9; r++) {
					for (int c = 0; c < 9; c++) {
						fixed[r][c] = puzzle[r][c] != 0;
					}
				}
				return new GeneratedPuzzle(puzzle, solved, fixed);
			}
		}

		return SudokuTemplates.easyClassicFromBook();
	}

	private static int filledCount(int[][] g) {
		int n = 0;
		for (int r = 0; r < 9; r++) {
			for (int c = 0; c < 9; c++) {
				if (g[r][c] != 0) {
					n++;
				}
			}
		}
		return n;
	}

	public record GeneratedPuzzle(int[][] puzzleInitial, int[][] solution, boolean[][] fixedClues) {
	}
}
