package sudoku.support;

import java.awt.Component;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import sudoku.log.ActivityLogger;

/**
 * Рекомендации пользователю и обработка сбоев выполнения с предупреждениями.
 */
public final class AppErrors {

	private AppErrors() {
	}

	public static void showUserHint(Component parent, String title, String message, String recommendation) {
		String text = recommendation == null ? message : message + "\n\nРекомендация:\n" + recommendation;
		SwingUtilities.invokeLater(() ->
				JOptionPane.showMessageDialog(parent, text, title, JOptionPane.INFORMATION_MESSAGE));
	}

	public static void showUserProblem(Component parent, String title, String message, String recommendation) {
		String text = recommendation == null ? message : message + "\n\nРекомендация:\n" + recommendation;
		SwingUtilities.invokeLater(() ->
				JOptionPane.showMessageDialog(parent, text, title, JOptionPane.WARNING_MESSAGE));
	}

	public static void handleExecutionProblem(Component owner, Throwable t) {
		String msg = t.getMessage() == null ? String.valueOf(t) : t.getMessage();
		try {
			ActivityLogger.get().log(ActivityLogger.USER_SYSTEM, ActivityLogger.CAT_ERROR, msg);
		} catch (Exception ignored) {
			//
		}
		String recommendation = "Приложение продолжит работу, если возможно. "
				+ "Сохраните текущее состояние (если доступно). "
				+ "При повторении ошибки приложите файл журнала из папки SudokyData.";
		SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(owner,
				"При выполнении возникла ошибка:\n" + msg + "\n\nРекомендация:\n" + recommendation,
				"Предупреждение выполнения", JOptionPane.WARNING_MESSAGE));
		t.printStackTrace(System.err);
	}

	public static void installGlobalHandlers(Component fallbackOwner) {
		Thread.setDefaultUncaughtExceptionHandler((thread, throwable) ->
				handleExecutionProblem(fallbackOwner, throwable));
	}
}
