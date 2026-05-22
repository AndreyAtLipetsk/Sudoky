package sudoku;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.WindowConstants;

import sudoku.auth.AuthService;
import sudoku.auth.UserRepository;
import sudoku.log.ActivityLogger;
import sudoku.ui.AuthDialog;
import sudoku.ui.SudokuMainFrame;

public final class SudokuLauncher {

	private SudokuLauncher() {
	}

	public static void main(String[] args) throws Exception {
		configureLookAndFeel();
		ActivityLogger.init();
		AuthService auth = new AuthService(new UserRepository());
		javax.swing.SwingUtilities.invokeLater(() -> resumeLogin(auth));
	}

	private static void configureLookAndFeel() throws Exception {
		UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
	}

	private static void resumeLogin(AuthService auth) {
		AuthDialog dlg = new AuthDialog((JFrame) null, auth);
		dlg.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		dlg.setVisible(true);
		if (!dlg.succeeded()) {
			System.exit(0);
			return;
		}
		openMain(auth);
	}

	private static void openMain(AuthService auth) {
		SudokuMainFrame frame = new SudokuMainFrame(auth, ActivityLogger.get());
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				SwingUtilities.invokeLater(() -> resumeLogin(auth));
			}
		});
		frame.setVisible(true);
	}
}
