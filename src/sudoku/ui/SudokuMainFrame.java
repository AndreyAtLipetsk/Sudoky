package sudoku.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

import sudoku.auth.AuthService;
import sudoku.game.Difficulty;
import sudoku.game.SudokuGenerator;
import sudoku.game.SudokuSession;
import sudoku.log.ActivityLogger;
import sudoku.report.ReportGenerator;
import sudoku.support.AppErrors;

public final class SudokuMainFrame extends JFrame {

	private final AuthService auth;
	private final ActivityLogger logger;

	private final JComboBox<Difficulty> difficulty = new JComboBox<>(Difficulty.values());
	private final JLabel status = new JLabel(" ");
	private SudokuGridPanel grid;

	private SudokuSession session;

	private java.util.Random rand = new SecureRandom();

	/**
	 * Последняя выбранная клетка сетки для ввода с боковой панели.
	 * Не сбрасывается при потере фокуса (иначе клик по кнопке обнулял бы ссылку раньше ActionListener).
	 */
	private volatile SudokuCellField lastCellForKeypad;

	private boolean notesMode;

	private volatile int editsSinceStateLog;

	public SudokuMainFrame(AuthService auth, ActivityLogger logger) {
		super("Sudoky — судоку");
		this.auth = auth;
		this.logger = logger;
		difficulty.setSelectedIndex(0);

		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		installSession(Difficulty.EASY);

		buildMenu();
		layoutUi();

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				auth.logout(logger);
			}
		});

		AppErrors.installGlobalHandlers(this);

		pack();
		setMinimumSize(new Dimension(860, 640));
		setLocationRelativeTo(null);
	}

	private void installSession(Difficulty d) {
		session = new SudokuSession(d, SudokuGenerator.generate(rand, d));
		editsSinceStateLog = 0;

		Optional<String> lu = auth.getCurrentLogin();
		if (lu.isPresent()) {
			logger.log(lu.get(), ActivityLogger.CAT_NEW_GAME,
					String.format(Locale.ROOT, "сложность=%s", d.label()));
			logger.logStateCompact(lu.get(), session.snapshotGrid());
		}
	}

	private void buildMenu() {
		JMenuBar bar = new JMenuBar();

		JMenu journal = new JMenu("Журнал");
		JMenuItem openLog = new JMenuItem("Просмотр журнала");
		openLog.addActionListener(e -> showLogViewer());
		journal.add(openLog);

		JMenu reporting = new JMenu("Отчёты");
		JMenuItem buildReport = new JMenuItem("Сформировать отчёт");
		buildReport.addActionListener(e -> buildReportPressed());
		reporting.add(buildReport);

		JMenu exit = new JMenu("Выход");
		JMenuItem quit = new JMenuItem("Выйти из учётной записи");
		quit.addActionListener(e -> {
			auth.logout(logger);
			dispose();
		});
		exit.add(quit);

		bar.add(journal);
		bar.add(reporting);
		bar.add(exit);
		setJMenuBar(bar);
	}

	private void layoutUi() {
		grid = new SudokuGridPanel(session);
		hookEditors();

		JPanel northTools = new JPanel(new FlowLayout(FlowLayout.LEFT));
		northTools.add(new JLabel("Сложность:"));
		northTools.add(difficulty);
		JButton newGame = new JButton("Новая игра");
		newGame.addActionListener(e -> newGameRequested());
		northTools.add(newGame);
		JButton hint = new JButton("Подсказка");
		hint.addActionListener(e -> hintPressed());
		northTools.add(hint);
		JButton verify = new JButton("Проверить");
		verify.addActionListener(e -> verifyPressed());
		northTools.add(verify);
		JButton notesBtn = new JButton("Заметки");
		notesBtn.addActionListener(e -> toggleNotesMode(notesBtn));
		northTools.add(notesBtn);

		JPanel east = buildKeySide();

		status.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createEmptyBorder(8, 0, 8, 0),
				UIManager.getBorder("TextField.border")));

		JPanel wrap = new JPanel(new BorderLayout(12, 8));
		wrap.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
		JPanel northBlock = new JPanel(new BorderLayout(6, 6));
		northBlock.add(status, BorderLayout.NORTH);
		northBlock.add(northTools, BorderLayout.SOUTH);

		JPanel gridWrap = new JPanel(new BorderLayout());
		gridWrap.add(grid, BorderLayout.CENTER);

		wrap.add(northBlock, BorderLayout.NORTH);
		wrap.add(gridWrap, BorderLayout.CENTER);
		wrap.add(east, BorderLayout.EAST);

		setLayout(new BorderLayout());
		add(wrap);
		updateStatusIdle();
	}

	private JPanel buildKeySide() {
		JPanel pane = new JPanel(new BorderLayout(8, 8));
		JLabel tip = new JLabel("<html>Ввод: цифры 1–9 и Backspace,"
				+ "<br>либо блок кнопок справа."
				+ "<br>«Заметки» — до 2 маленьких цифр в клетке.</html>");
		tip.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
		JPanel keypad = buildKeyPad();
		pane.add(tip, BorderLayout.NORTH);
		pane.add(keypad, BorderLayout.CENTER);
		return pane;
	}

	private JPanel buildKeyPad() {
		JPanel keypad = new JPanel(new GridLayout(4, 3, 8, 8));
		for (int i = 1; i <= 9; i++) {
			keypad.add(digitButton(String.valueOf(i), i));
		}
		JButton clr = digitButton("Стереть", 0);
		java.awt.Font f = clr.getFont();
		clr.setFont(f.deriveFont(14f));
		keypad.add(clr);
		JPanel spacer = new JPanel();
		keypad.add(spacer);
		spacer.add(new JLabel(" "));
		return keypad;
	}

	private JButton digitButton(String label, int digit) {
		JButton btn = new JButton(label);
		btn.setPreferredSize(new Dimension(92, 40));
		btn.setFocusable(false);
		btn.addActionListener(e -> applyFocusedDigit(digit));
		return btn;
	}

	private void applyFocusedDigit(int digit) {
		SudokuCellField cell = lastCellForKeypad;
		if (cell == null) {
			AppErrors.showUserProblem(this, "Выбор клетки", "Активная клетка не выбрана.",
					"Щёлкните любую изменяемую ячейку сетки, затем снова нажмите цифру.");
			return;
		}
		int row = cell.row();
		int col = cell.col();
		if (session.isFixed(row, col)) {
			AppErrors.showUserProblem(this, "Запрет редактирования", "Подсказанная изначально клетка не меняется.",
					"Выберите пустое или недозаполненное поле вне синей подложки подсказок.");
			return;
		}

		if (notesMode) {
			applyNoteDigit(cell, row, col, digit);
			return;
		}

		boolean okDigit = digit == 0 || session.trySetDigit(row, col, digit);
		if (!okDigit) {
			AppErrors.showUserProblem(this, "Правило судоку", "Такое число в этой клетке нарушает строку, столбец или блок 3×3.",
					"Попробуйте другую цифру или используйте «Подсказка» после проверки логики.");
			return;
		}
		Optional<String> u = auth.getCurrentLogin();
		if (digit == 0) {
			cell.setText("");
		} else {
			cell.setText(Integer.toString(digit));
		}
		registerEdit(row, col, digit, u);
	}

	private void applyNoteDigit(SudokuCellField cell, int row, int col, int digit) {
		if (digit == 0) {
			session.clearNotes(row, col);
			cell.refreshFromSession();
			return;
		}
		if (session.cell(row, col) != 0) {
			AppErrors.showUserHint(this, "Заметки", "Сначала очистите основную цифру в клетке.",
					"Заметки доступны только в пустых ячейках.");
			return;
		}
		if (!session.toggleNote(row, col, digit)) {
			AppErrors.showUserHint(this, "Заметки", "В клетке уже две заметки. Снимите одну, нажав ту же цифру.",
					"Повторное нажатие цифры убирает её из заметок.");
			return;
		}
		cell.refreshFromSession();
	}

	private void hookEditors() {
		for (int r = 0; r < 9; r++) {
			for (int c = 0; c < 9; c++) {
				SudokuCellField cell = grid.getCells()[r][c];
				final int rf = r;
				final int cf = c;
				cell.addFocusListener(new java.awt.event.FocusAdapter() {
					@Override
					public void focusGained(java.awt.event.FocusEvent e) {
						lastCellForKeypad = cell;
						updateCellStatus(rf, cf);
					}
				});
				cell.addMouseListener(new MouseAdapter() {
					@Override
					public void mousePressed(MouseEvent e) {
						lastCellForKeypad = cell;
						cell.requestFocusInWindow();
						updateCellStatus(rf, cf);
					}
				});
				cell.addKeyListener(buildKeyBinder(rf, cf, cell));
			}
		}
	}

	private void updateCellStatus(int rf, int cf) {
		if (notesMode) {
			status.setText("Заметки: строка %d, столбец %d (до 2 цифр)".formatted(rf + 1, cf + 1));
		} else {
			status.setText("Редактирование: строка %d, столбец %d".formatted(rf + 1, cf + 1));
		}
	}

	private void toggleNotesMode(JButton notesBtn) {
		notesMode = !notesMode;
		notesBtn.setText(notesMode ? "Заметки ✓" : "Заметки");
		if (lastCellForKeypad != null) {
			updateCellStatus(lastCellForKeypad.row(), lastCellForKeypad.col());
		} else {
			status.setText(notesMode
					? "Режим заметок: выберите пустую клетку и введите до 2 цифр."
					: "Режим основных цифр.");
		}
	}

	private KeyAdapter buildKeyBinder(int rf, int cf, SudokuCellField cell) {
		return new KeyAdapter() {
			@Override
			public void keyTyped(KeyEvent e) {
				if (!cell.isEditable()) {
					AppErrors.showUserProblem(SudokuMainFrame.this,
							"Клетка недоступна", "Подсказанные клетки не редактируются.",
							"Выберите пустую ячейку без синей подложки.");
					e.consume();
					return;
				}
				char ch = e.getKeyChar();
				if (Character.isWhitespace(ch)) {
					return;
				}

				int digit;
				if (ch == '\b' || ch == KeyEvent.VK_BACK_SPACE || ch == KeyEvent.VK_DELETE) {
					digit = 0;
				} else if (ch >= '1' && ch <= '9') {
					digit = ch - '0';
				} else {
					AppErrors.showUserHint(SudokuMainFrame.this,
							"Ввод символа", "Принимаются только арабские цифры 1–9.",
							"Используйте клавиши с цифрами или блок кнопок справа.");
					e.consume();
					return;
				}

				if (notesMode) {
					applyNoteDigit(cell, rf, cf, digit);
					e.consume();
					return;
				}

				Optional<String> u = auth.getCurrentLogin();
				boolean okDigit = digit == 0 || session.trySetDigit(rf, cf, digit);
				if (!okDigit && digit != 0) {
					AppErrors.showUserProblem(SudokuMainFrame.this,
							"Правило судоку", "Число " + digit + " конфликтует со строкой, столбцом или блоком 3×3.",
							"Сравните с соседними строками или воспользуйтесь функцией «Подсказка».");
					e.consume();
					return;
				}
				registerEdit(rf, cf, digit, u);
				javax.swing.SwingUtilities.invokeLater(() -> {
					if (digit == 0) {
						cell.setText("");
					} else {
						cell.setText(Character.toString((char) ('0' + digit)));
						cell.selectAll();
					}
				});
				e.consume();
			}
		};
	}

	private void registerEdit(int rf, int cf, int digit, Optional<String> u) {
		if (u.isEmpty()) {
			return;
		}
		String detail = rf + ":" + cf + ":" + digit;
		logger.log(u.get(), ActivityLogger.CAT_CELL_EDIT, detail);
		editsSinceStateLog++;
		if (editsSinceStateLog >= 12) {
			logger.logStateCompact(u.get(), session.snapshotGrid());
			editsSinceStateLog = 0;
		}
		confettiIfFinished(u.get());
	}

	private void confettiIfFinished(String user) {
		if (!session.matchesSolution()) {
			return;
		}
		logger.log(user, ActivityLogger.CAT_CHECK, "Поле решено успешно");
		logger.logStateCompact(user, session.snapshotGrid());
		AppErrors.showUserHint(SudokuMainFrame.this,
				"Готово", "Поздравляем, комбинация совпадает с эталоном этой задачи!",
				"Можете начать «Новую игру» с другим уровнем сложности.");
	}

	private void newGameRequested() {
		Optional<String> u = auth.getCurrentLogin();
		if (u.isEmpty()) {
			return;
		}
		Difficulty d = difficulty.getItemAt(difficulty.getSelectedIndex());
		setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
		SwingWorker<SudokuSession, Void> w = new SwingWorker<>() {
			@Override
			protected SudokuSession doInBackground() {
				return new SudokuSession(d, SudokuGenerator.generate(rand, d));
			}

			@Override
			protected void done() {
				setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.DEFAULT_CURSOR));
				try {
					session = get();
				} catch (Exception ex) {
					AppErrors.handleExecutionProblem(SudokuMainFrame.this, ex);
					return;
				}
				editsSinceStateLog = 0;
				grid.setSession(session);
				grid.applyBoard();

				Optional<String> u2 = auth.getCurrentLogin();
				if (u2.isPresent()) {
					logger.log(u2.get(), ActivityLogger.CAT_NEW_GAME,
							String.format(Locale.ROOT, "сложность=%s", d.label()));
					logger.logStateCompact(u2.get(), session.snapshotGrid());
				}
				updateStatusIdle();
				status.setText("Новая партия создана для уровня «" + d.label() + "».");
			}
		};
		w.execute();
	}

	private void hintPressed() {
		Optional<String> u = auth.getCurrentLogin();
		if (u.isEmpty()) {
			return;
		}
		logger.log(u.get(), ActivityLogger.CAT_HINT, "запрошена подсказка");
		var hr = session.hintOne(rand);
		if (!hr.didUpdate()) {
			AppErrors.showUserHint(SudokuMainFrame.this, "Подсказка недоступна",
					"Нет конфликтующих чисел или пустых клеток, доступных автоматической подстановке.",
					"Вы можете проверить заполнение вручную или завершить партию при полностью решённом поле.");
			return;
		}
		grid.applyBoard();
		logger.log(u.get(), ActivityLogger.CAT_HINT, "ячейка " + hr.row() + ":" + hr.col() + " = " + hr.digit());
		logger.logStateCompact(u.get(), session.snapshotGrid());
		confettiIfFinished(u.get());
	}

	private void verifyPressed() {
		Optional<String> u = auth.getCurrentLogin();
		if (u.isEmpty()) {
			return;
		}
		int[][] proposal = readGridDigitsFromUi();
		if (proposal == null) {
			return;
		}
		if (!isSudokuLocallyConsistent(proposal)) {
			AppErrors.showUserProblem(this, "Проверка", "На поле уже есть противоречия правилам судоку.",
					"Просмотрите строки, столбцы и блоки 3×3 — каждая цифра 1–9 должна встречаться там только один раз.");
			logger.log(u.get(), ActivityLogger.CAT_CHECK, "ошибочная позиция (локально)");
			return;
		}
		if (!session.matchesAgainst(proposal)) {
			AppErrors.showUserHint(this, "Частично верно",
					"Правила строк/столбцов пока выполняются, но комбинация не совпадает с задачей этого раунда.",
					"Проверьте догадочные числа в местах с несколькими вариантами.");
			logger.log(u.get(), ActivityLogger.CAT_CHECK, "нет полного решения");
			logger.logStateCompact(u.get(), proposal);
			return;
		}
		AppErrors.showUserHint(this, "Верно!", "Вы собрали единственно верную комбинацию для этой задачи!", null);
		logger.log(u.get(), ActivityLogger.CAT_CHECK, "полное решение подтверждено вручную");
		logger.logStateCompact(u.get(), proposal);
	}

	private int[][] readGridDigitsFromUi() {
		return session.snapshotGrid();
	}

	private static boolean isSudokuLocallyConsistent(int[][] g) {
		for (int r = 0; r < 9; r++) {
			for (int c = 0; c < 9; c++) {
				int v = g[r][c];
				if (v == 0) {
					continue;
				}
				if (!sudoku.game.SudokuRules.isFilledValid(g, r, c, v)) {
					return false;
				}
			}
		}
		return true;
	}

	private void updateStatusIdle() {
		auth.getCurrentLogin().ifPresent(l ->
				status.setText("Вы вошли как «%s». Выберите клетку и введите цифру.".formatted(l)));
	}

	private void showLogViewer() {
		try {
			Path p = sudoku.support.AppPaths.activityLog();
			String txt = Files.isReadable(p) ? Files.readString(p, StandardCharsets.UTF_8) :
					"Журнал пока отсутствует.";
			showTextDialog("Журнал действий", txt);
			Optional<String> u = auth.getCurrentLogin();
			u.ifPresent(s -> logger.log(s, ActivityLogger.CAT_LOG_VIEW, "открыто окно просмотра журнала"));
		} catch (IOException e) {
			AppErrors.handleExecutionProblem(SudokuMainFrame.this, e);
		}
	}

	private void showTextDialog(String title, String txt) {
		JEditorPane ep = new JEditorPane("text/plain", txt);
		ep.setCaretPosition(0);
		ep.setEditable(false);
		JScrollPane scroll = new JScrollPane(ep);
		scroll.setPreferredSize(new Dimension(720, 480));
		JOptionPane.showMessageDialog(SudokuMainFrame.this, scroll, title,
				JOptionPane.INFORMATION_MESSAGE);
	}

	private void buildReportPressed() {
		Optional<String> u = auth.getCurrentLogin();
		if (u.isEmpty()) {
			return;
		}
		logger.log(u.get(), ActivityLogger.CAT_REPORT, "генерация отчёта");
		SwingWorker<Path, Void> w = new SwingWorker<>() {
			@Override
			protected Path doInBackground() throws Exception {
				return ReportGenerator.generateDefaultTextReport(u.get());
			}

			@Override
			protected void done() {
				try {
					Path p = get();
					AppErrors.showUserHint(SudokuMainFrame.this, "Отчёт готов",
							"Файл сохранён:\n%s".formatted(p.toAbsolutePath()),
							"Откройте его текстовым редактором или перешлите для отчётности по курсовому проекту.");
				} catch (Exception ex) {
					AppErrors.handleExecutionProblem(SudokuMainFrame.this, ex);
				}
			}
		};
		w.execute();
	}

}
