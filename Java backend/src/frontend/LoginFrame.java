package frontend;

import backend.*;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Screen 1: login (and student registration). Calls QuizManager for all processing. */
public class LoginFrame extends JFrame {
    private QuizManager qm;
    private JTextField idField = new JTextField(18);
    private JPasswordField passField = new JPasswordField(18);

    public LoginFrame(QuizManager qm) {
        this.qm = qm;
        setTitle("Smart Quiz & Study Tutor - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(Theme.header("Smart Quiz & Study Tutor", "Student Learning & Education"),
            BorderLayout.NORTH);

        Theme.styleField(idField);
        Theme.styleField(passField);

        JPanel page = Theme.page(new GridBagLayout());
        JPanel card = Theme.card(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridy = 0; c.insets = new Insets(0, 0, 2, 0);
        card.add(Theme.heading("Sign in"), c);
        c.gridy = 1; c.insets = new Insets(0, 0, 18, 0);
        card.add(Theme.muted("Enter your ID and password to continue."), c);
        c.gridy = 2; c.insets = new Insets(0, 0, 4, 0);
        card.add(Theme.label("User ID"), c);
        c.gridy = 3; c.insets = new Insets(0, 0, 12, 0);
        card.add(idField, c);
        c.gridy = 4; c.insets = new Insets(0, 0, 4, 0);
        card.add(Theme.label("Password"), c);
        c.gridy = 5; c.insets = new Insets(0, 0, 18, 0);
        card.add(passField, c);

        JButton login = Theme.button("Login", Theme.NAVY);
        JButton register = Theme.button("Register as Student", Theme.SLATE);
        login.addActionListener(e -> doLogin());
        register.addActionListener(e -> doRegister());
        passField.addActionListener(e -> doLogin());
        c.gridy = 6; c.insets = new Insets(0, 0, 8, 0);
        card.add(login, c);
        c.gridy = 7; c.insets = new Insets(0, 0, 0, 0);
        card.add(register, c);

        page.add(card);
        add(page, BorderLayout.CENTER);

        setSize(520, 590);
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        try {
            User user = qm.login(idField.getText(), new String(passField.getPassword()));
            if (user.hasAdminRights()) {                       // polymorphic call
                new AdminFrame(qm, user).setVisible(true);
            } else {
                new StudentFrame(qm, user).setVisible(true);
            }
            dispose();
        } catch (InvalidLoginException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void doRegister() {
        JTextField id = new JTextField(14);
        JTextField name = new JTextField(14);
        JPasswordField pass = new JPasswordField(14);
        Theme.styleField(id);
        Theme.styleField(name);
        Theme.styleField(pass);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; p.add(Theme.label("User ID"), c);
        c.gridx = 1; p.add(id, c);
        c.gridx = 0; c.gridy = 1; p.add(Theme.label("Full name"), c);
        c.gridx = 1; p.add(name, c);
        c.gridx = 0; c.gridy = 2; p.add(Theme.label("Password"), c);
        c.gridx = 1; p.add(pass, c);

        int choice = JOptionPane.showConfirmDialog(this, p, "Register Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            qm.registerStudent(id.getText(), name.getText(), new String(pass.getPassword()));
            Theme.showInfo(this, "Registered. You can now log in.");
        } catch (InvalidInputException | DuplicateIdException | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
