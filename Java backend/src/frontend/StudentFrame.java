package frontend;

import backend.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** Screen 2: student menu (choose subject, start quiz, view history, logout). */
public class StudentFrame extends JFrame {
    private QuizManager qm;
    private User user;
    private JComboBox<String> topicBox;

    public StudentFrame(QuizManager qm, User user) {
        this.qm = qm;
        this.user = user;
        setTitle("Smart Quiz - Student Menu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(Theme.header("Welcome, " + user.getName(),
                         user.getRole() + "  |  ID " + user.getId()), BorderLayout.NORTH);

        topicBox = new JComboBox<>(qm.getTopics());          // plain String[] from backend
        topicBox.setEditable(true);
        topicBox.setFont(Theme.BODY);
        topicBox.setBackground(Color.WHITE);
        topicBox.setPreferredSize(new Dimension(320, 38));

        JPanel page = Theme.page(new GridBagLayout());
        JPanel card = Theme.card(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridy = 0; c.insets = new Insets(0, 0, 2, 0);
        card.add(Theme.heading("Choose a subject"), c);
        c.gridy = 1; c.insets = new Insets(0, 0, 14, 0);
        card.add(Theme.muted("Pick one from the list, or type a subject name."), c);
        c.gridy = 2; c.insets = new Insets(0, 0, 18, 0);
        card.add(topicBox, c);

        JButton start = Theme.button("Start Quiz", Theme.NAVY);
        start.addActionListener(e -> startQuiz());
        c.gridy = 3; c.insets = new Insets(0, 0, 10, 0);
        card.add(start, c);

        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        JButton history = Theme.button("My History", Theme.GREEN);
        JButton logout = Theme.button("Logout", Theme.SLATE);
        history.addActionListener(e -> new HistoryFrame(qm, user).setVisible(true));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame(qm).setVisible(true);
        });
        row.add(history);
        row.add(logout);
        c.gridy = 4; c.insets = new Insets(0, 0, 0, 0);
        card.add(row, c);

        page.add(card);
        add(page, BorderLayout.CENTER);

        setSize(520, 560);
        setLocationRelativeTo(null);
    }

    private void startQuiz() {
        Object selected = topicBox.getSelectedItem();
        String topic = (selected == null) ? "" : selected.toString().trim();
        try {
            Question[] quiz = qm.getQuestionsByTopic(topic);
            new QuizFrame(qm, user, topic, quiz).setVisible(true);
        } catch (EmptyQuizException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
