package sudoku.ui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

import sudoku.auth.AuthService;
import sudoku.auth.AuthService.LoginResult;
import sudoku.auth.AuthService.RegistrationResult;
import sudoku.support.AppErrors;

public final class AuthDialog extends JDialog {

	private boolean ok;
	private final AuthService auth;

	public AuthDialog(JFrame owner, AuthService auth) {
		super(owner, "Вход и регистрация", ModalityType.APPLICATION_MODAL);
		this.auth = auth;

		JTabbedPane tabs = new JTabbedPane();
		tabs.addTab("Вход", buildLoginPanel());
		tabs.addTab("Регистрация", buildRegisterPanel());

		setLayout(new BorderLayout());
		add(tabs, BorderLayout.CENTER);
		pack();
		setResizable(false);
		setLocationRelativeTo(owner);
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
	}

	public boolean succeeded() {
		return ok;
	}

	private JPanel buildLoginPanel() {
		JTextField loginField = new JTextField(22);
		JPasswordField passField = new JPasswordField(22);
		JButton go = new JButton("Войти");
		go.addActionListener(e -> handleLogin(loginField.getText(), passField.getPassword()));
		JPanel panel = new JPanel(new GridBagLayout());
		Insets inset = new Insets(6, 6, 6, 6);

		panel.add(new JLabel("Логин:"), label(0, inset));
		panel.add(loginField, field(0, inset));

		panel.add(new JLabel("Пароль:"), label(1, inset));
		panel.add(passField, field(1, inset));

		panel.add(go, buttonConstraint(2, inset));

		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		getRootPane().setDefaultButton(go);
		return panel;
	}

	private JPanel buildRegisterPanel() {
		JTextField loginField = new JTextField(22);
		JPasswordField passField = new JPasswordField(22);
		JPasswordField confirm = new JPasswordField(22);
		JPanel panel = new JPanel(new GridBagLayout());
		Insets inset = new Insets(6, 6, 6, 6);

		panel.add(new JLabel("Логин:"), label(0, inset));
		panel.add(loginField, field(0, inset));

		panel.add(new JLabel("Пароль:"), label(1, inset));
		panel.add(passField, field(1, inset));

		panel.add(new JLabel("Повтор:"), label(2, inset));
		panel.add(confirm, field(2, inset));

		JButton reg = new JButton("Зарегистрировать");
		reg.addActionListener(e ->
				handleRegister(loginField.getText(), passField.getPassword(), confirm.getPassword()));
		panel.add(reg, buttonConstraint(3, inset));

		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		return panel;
	}

	private GridBagConstraints label(int row, Insets inset) {
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.LINE_END;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		gbc.insets = inset;
		return gbc;
	}

	private GridBagConstraints field(int row, Insets inset) {
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 1;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.LINE_START;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1;
		gbc.insets = inset;
		return gbc;
	}

	private GridBagConstraints buttonConstraint(int row, Insets inset) {
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.CENTER;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 1;
		gbc.insets = inset;
		return gbc;
	}

	private void handleLogin(String login, char[] pass) {
		LoginResult r = auth.login(login, pass);
		if (pass != null) {
			java.util.Arrays.fill(pass, '\0');
		}
		if (r.success()) {
			ok = true;
			dispose();
			return;
		}
		AppErrors.showUserProblem(this, "Вход не выполнен", r.message(),
				r.recommendation());
	}

	private void handleRegister(String login, char[] pass, char[] confirm) {
		if (pass != null && confirm != null && !java.util.Arrays.equals(pass, confirm)) {
			AppErrors.showUserProblem(this, "Регистрация", "Пароли не совпадают.",
					"Повторите ввод одинакового пароля в оба поля.");
			java.util.Arrays.fill(pass, '\0');
			java.util.Arrays.fill(confirm, '\0');
			return;
		}
		RegistrationResult rr = auth.register(login, pass);
		if (pass != null) {
			java.util.Arrays.fill(pass, '\0');
		}
		if (confirm != null) {
			java.util.Arrays.fill(confirm, '\0');
		}
		if (!rr.success()) {
			AppErrors.showUserProblem(this, "Регистрация", rr.message(),
					"Используйте уникальный логин и пароль минимальной длины.");
			return;
		}
		AppErrors.showUserHint(this, "Регистрация", "Пользователь зарегистрирован.",
				"Теперь перейдите на вкладку «Вход» и авторизуйтесь.");
	}
}
