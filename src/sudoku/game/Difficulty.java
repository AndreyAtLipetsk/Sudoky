package sudoku.game;

public enum Difficulty {
	EASY("Лёгкая", 44),
	MEDIUM("Средняя", 34),
	HARD("Сложная", 26);

	private final String label;
	private final int minFilledCells;

	Difficulty(String label, int minFilledCells) {
		this.label = label;
		this.minFilledCells = minFilledCells;
	}

	public String label() {
		return label;
	}

	public int minFilledCells() {
		return minFilledCells;
	}
}
