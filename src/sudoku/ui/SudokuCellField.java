package sudoku.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

import sudoku.game.SudokuSession;

/** Клетка сетки: ввод с кареткой и до двух маленьких заметок в пустой ячейке. */
public final class SudokuCellField extends JTextField {

	private static final Font VALUE_FONT = new Font("Segoe UI Symbol", Font.BOLD, 18);
	private static final Font NOTE_FONT = new Font("Segoe UI Symbol", Font.PLAIN, 11);

	private SudokuSession session;
	private final int row;
	private final int col;

	public SudokuCellField(SudokuSession session, int row, int col) {
		super(1);
		this.session = session;
		this.row = row;
		this.col = col;
		setHorizontalAlignment(CENTER);
		setFont(VALUE_FONT);
		setCaretColor(Color.DARK_GRAY);
		setBorder(cellBorder(row, col));
		setPreferredSize(new Dimension(52, 52));
		putClientProperty("row", Integer.valueOf(row));
		putClientProperty("col", Integer.valueOf(col));
	}

	private static Border cellBorder(int row, int col) {
		int thickOut = 4;
		int thin = 1;
		int top = row == 0 ? thickOut : row % 3 == 0 ? thickOut : thin;
		int left = col == 0 ? thickOut : col % 3 == 0 ? thickOut : thin;
		int bottom = row == 8 ? thickOut : (row + 1) % 3 == 0 ? thickOut : thin;
		int right = col == 8 ? thickOut : (col + 1) % 3 == 0 ? thickOut : thin;
		Color edge = Color.DARK_GRAY;
		Border inside = LineBorder.createBlackLineBorder();
		Border matte = new MatteBorder(top, left, bottom, right, edge);
		return new CompoundBorder(matte, inside);
	}

	public void setSession(SudokuSession session) {
		this.session = session;
	}

	public void refreshFromSession() {
		boolean fixed = session.isFixed(row, col);
		setEditable(!fixed);
		setBackground(fixed ? new Color(232, 240, 253) : Color.WHITE);
		int v = session.cell(row, col);
		setText(v == 0 ? "" : Integer.toString(v));
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (session.cell(row, col) != 0) {
			return;
		}
		int[] notes = session.noteDigits(row, col);
		if (notes.length == 0) {
			return;
		}
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g2.setFont(NOTE_FONT);
			g2.setColor(new Color(80, 80, 120));
			int w = getWidth();
			int h = getHeight();
			FontMetrics fm = g2.getFontMetrics();
			int y = (h + fm.getAscent() - fm.getDescent()) / 2;
			if (notes.length == 1) {
				String s = Integer.toString(notes[0]);
				g2.drawString(s, (w - fm.stringWidth(s)) / 2, y);
			} else {
				String left = Integer.toString(notes[0]);
				String right = Integer.toString(notes[1]);
				g2.drawString(left, w / 4 - fm.stringWidth(left) / 2, y);
				g2.drawString(right, 3 * w / 4 - fm.stringWidth(right) / 2, y);
			}
		} finally {
			g2.dispose();
		}
	}

	public int row() {
		return row;
	}

	public int col() {
		return col;
	}
}
