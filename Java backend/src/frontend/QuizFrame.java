package frontend;

import backend.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;

/** Screen 3: one question at a time, tutor feedback after each answer, final score. */
public class QuizFrame extends JFrame {
    private QuizManager qm;
    private User user;
    private String topic;
    private Question[] quiz;
    private int current = 0;
    private int score = 0;
    private int selected = -1;          // 0-3 for A-D, -1 = nothing chosen
    private boolean answered = false;

    private JLabel progressLabel = new JLabel();
    private JLabel scoreLabel = new JLabel();
    private JProgressBar bar = new JProgressBar();
    private JTextArea questionArea = new JTextArea(3, 30);
    private JPanel[] cards = new JPanel[4];
    private JLabel[] optionLabels = new JLabel[4];
    private JTextArea feedbackArea = Theme.textArea(4);
    private JButton actionButton = Theme.button("Submit Answer", Theme.NAVY);

    public QuizFrame(QuizManager qm, User user, String topic, Question[] quiz) {
        this.qm = qm;
        this.user = user;
        this.topic = topic;
        this.quiz = quiz;
        setTitle("Quiz - " + topic);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        add(Theme.header(topic, "Choose the best answer for each question"), BorderLayout.NORTH);

        JPanel body = Theme.page(new BorderLayout(0, 16));

        // ---- top: progress + question ----
        progressLabel.setFont(Theme.BOLD);
        progressLabel.setForeground(Theme.NAVY);
        scoreLabel.setFont(Theme.BOLD);
        scoreLabel.setForeground(Theme.GOLD);
        JPanel labels = new JPanel(new BorderLayout());
        labels.setOpaque(false);
        labels.add(progressLabel, BorderLayout.WEST);
        labels.add(scoreLabel, BorderLayout.EAST);

        bar.setUI(new BasicProgressBarUI());
        bar.setMinimum(0);
        bar.setMaximum(quiz.length);
        bar.setBorderPainted(false);
        bar.setForeground(Theme.GOLD);
        bar.setBackground(Theme.LINE_SOFT);
        bar.setPreferredSize(new Dimension(100, 8));

        JPanel progress = new JPanel(new BorderLayout(0, 6));
        progress.setOpaque(false);
        progress.add(labels, BorderLayout.NORTH);
        progress.add(bar, BorderLayout.CENTER);

        questionArea.setEditable(false);
        questionArea.setOpaque(false);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setFont(Theme.QUESTION);
        questionArea.setForeground(Theme.TEXT);
        questionArea.setBorder(null);
        JPanel questionCard = Theme.card(new BorderLayout());
        questionCard.add(questionArea, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(progress, BorderLayout.NORTH);
        top.add(questionCard, BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);

        // ---- middle: four clickable option cards ----
        JPanel opts = new JPanel(new GridLayout(4, 1, 0, 10));
        opts.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            final int index = i;
            JLabel label = new JLabel();
            label.setFont(Theme.OPTION);
            label.setForeground(Theme.TEXT);
            JPanel card = new JPanel(new BorderLayout());
            card.add(label, BorderLayout.CENTER);
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (!answered) {
                        selected = index;
                        paintOptions();
                    }
                }
            });
            optionLabels[i] = label;
            cards[i] = card;
            opts.add(card);
        }
        body.add(opts, BorderLayout.CENTER);

        // ---- bottom: tutor feedback + button ----
        feedbackArea.setEditable(false);
        JPanel feedbackCard = new JPanel(new BorderLayout());
        feedbackCard.setBackground(Theme.CARD);
        feedbackCard.setBorder(Theme.titled("Tutor feedback"));
        feedbackCard.add(Theme.scroll(feedbackArea), BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.setOpaque(false);
        actionButton.addActionListener(e -> onAction());
        buttonRow.add(actionButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(feedbackCard, BorderLayout.CENTER);
        bottom.add(buttonRow, BorderLayout.SOUTH);
        body.add(bottom, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
        showQuestion();
        setSize(780, 760);
        setLocationRelativeTo(null);
    }

    private void updateLabels() {
        progressLabel.setText("Question " + (current + 1) + " of " + quiz.length);
        scoreLabel.setText("Score: " + score);
    }

    private void showQuestion() {
        Question q = quiz[current];
        selected = -1;
        answered = false;
        questionArea.setText(q.getText());
        for (int i = 0; i < 4; i++) {
            optionLabels[i].setText(Tutor.letter(i) + ".   " + q.getOption(i));
        }
        feedbackArea.setText("Choose an answer, then click Submit Answer to hear from the tutor.");
        feedbackArea.setBackground(Theme.CARD);
        actionButton.setText("Submit Answer");
        bar.setValue(current);
        updateLabels();
        paintOptions();
    }

    /** Colours the four cards: selected = gold, after answering correct = green, wrong = red. */
    private void paintOptions() {
        Question q = quiz[current];
        for (int i = 0; i < 4; i++) {
            Color bg = Theme.CARD;
            Color border = Theme.LINE_SOFT;
            if (answered) {
                if (i == q.getCorrectIndex()) {
                    bg = Theme.GOOD_BG;
                    border = Theme.GREEN;
                } else if (i == selected) {
                    bg = Theme.BAD_BG;
                    border = Theme.BURGUNDY;
                }
            } else if (i == selected) {
                bg = Theme.SELECT_BG;
                border = Theme.GOLD;
            }
            cards[i].setBackground(bg);
            cards[i].setBorder(Theme.optionBorder(border));
        }
    }

    private void onAction() {
        if (!answered) {
            Question q = quiz[current];
            try {
                boolean correct = qm.checkAnswer(q, selected);     // throws if nothing selected
                feedbackArea.setText(qm.getFeedback(q, selected)); // AI feature (Tutor)
                feedbackArea.setBackground(correct ? Theme.GOOD_BG : Theme.BAD_BG);
                if (correct) {
                    score++;
                }
                answered = true;
                paintOptions();
                updateLabels();
                bar.setValue(current + 1);
                actionButton.setText(current == quiz.length - 1 ? "Finish" : "Next Question");
            } catch (InvalidAnswerException ex) {
                Theme.showError(this, ex.getMessage());
            }
        } else if (current == quiz.length - 1) {
            finishQuiz();
        } else {
            current++;
            showQuestion();
        }
    }

    private void finishQuiz() {
        try {
            qm.saveResult(user, topic, score, quiz.length);
            JOptionPane.showMessageDialog(this,
                    "Quiz finished!\nSubject: " + topic + "\nScore: " + score + " / " + quiz.length
                    + "\n\nYour result has been saved.",
                    "Result", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidInputException | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
        dispose();
    }
}
