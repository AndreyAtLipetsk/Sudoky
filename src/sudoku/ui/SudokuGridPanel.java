package sudoku.ui;



import java.awt.Color;

import java.awt.Dimension;

import java.awt.GridLayout;



import javax.swing.SwingUtilities;



import sudoku.game.SudokuSession;



public final class SudokuGridPanel extends javax.swing.JPanel {



	private final SudokuCellField[][] cells = new SudokuCellField[9][9];

	private SudokuSession session;



	public SudokuGridPanel(SudokuSession session) {

		super(new GridLayout(9, 9, 0, 0));

		setBackground(Color.BLACK);

		this.session = session;

		for (int r = 0; r < 9; r++) {

			for (int c = 0; c < 9; c++) {

				SudokuCellField cell = new SudokuCellField(session, r, c);

				cells[r][c] = cell;

				add(cell);

			}

		}

		applyBoard();

		setPreferredSize(new Dimension(486, 486));

	}



	public SudokuCellField[][] getCells() {

		return cells;

	}



	public void setSession(SudokuSession session) {

		this.session = session;

		for (int r = 0; r < 9; r++) {

			for (int c = 0; c < 9; c++) {

				cells[r][c].setSession(session);

			}

		}

		applyBoard();

	}



	public void applyBoard() {

		SwingUtilities.invokeLater(() -> {

			for (int r = 0; r < 9; r++) {

				for (int c = 0; c < 9; c++) {

					cells[r][c].refreshFromSession();

				}

			}

		});

	}



	public SudokuSession getSession() {

		return session;

	}

}

