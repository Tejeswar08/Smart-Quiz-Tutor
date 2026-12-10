package frontend;

import backend.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Screen 5: admin question manager and all-results view. */
public class AdminFrame extends JFrame {
    private QuizManager qm;
    private User admin;

    private Question[] shown = new Question[0];
    private ArrayTableModel questionModel =
            new ArrayTableModel(new String[] { "ID", "Subject", "Question", "Answer" });
    private JTable questionTable = new JTable(questionModel);

    private JTextField idField = new JTextField(10);
    private JTextField topicField = new JTextField(14);
    private JTextArea textArea = Theme.textArea(2);
    private JTextField[] optionFields = new JTextField[4];
    private JComboBox<String> correctBox = new JComboBox<>(new String[] { "A", "B", "C", "D" });
    private JTextArea explanationArea = Theme.textArea(2);

    private ArrayTableModel resultModel =
            new ArrayTableModel(new String[] { "Student ID", "Subject", "Score", "Date" });

    public AdminFrame(QuizManager qm, User admin) {
        this.qm = qm;
        this.admin = admin;
        setTitle("Smart Quiz - Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(Theme.header("Admin Panel", "Welcome, " + admin.getName() + "  |  "
                + admin.getRole()), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.BOLD);
        tabs.addTab("Manage Questions", buildQuestionsTab());
        tabs.addTab("All Results", buildResultsTab());

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Theme.IVORY);
        center.setBorder(new EmptyBorder(14, 18, 0, 18));
        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 12));
        bottom.setBackground(Theme.IVORY);
        JButton logout = Theme.button("Logout", Theme.SLATE);
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame(qm).setVisible(true);
        });
        bottom.add(logout);
        add(bottom, BorderLayout.SOUTH);

        refreshQuestions();
        refreshResults();
        setSize(1020, 820);
        setLocationRelativeTo(null);
    }

    // ---------------- Questions tab ----------------

    private JPanel buildQuestionsTab() {
        JPanel panel = Theme.page(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(14, 18, 14, 18));

        Theme.styleTable(questionTable);
        questionTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        questionTable.getColumnModel().getColumn(0).setMaxWidth(110);
        questionTable.getColumnModel().getColumn(1).setPreferredWidth(210);
        questionTable.getColumnModel().getColumn(1).setMaxWidth(300);
        questionTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        questionTable.getColumnModel().getColumn(3).setMaxWidth(110);
        questionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm(questionTable.getSelectedRow());
            }
        });
        JScrollPane tableScroll = Theme.scroll(questionTable);
        tableScroll.setPreferredSize(new Dimension(100, 140));

        panel.add(tableScroll, BorderLayout.NORTH);
        panel.add(buildForm(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.CARD);
        form.setBorder(Theme.titled("Question details"));

        Theme.styleField(idField);
        Theme.styleField(topicField);
        for (int i = 0; i < 4; i++) {
            optionFields[i] = new JTextField(20);
            Theme.styleField(optionFields[i]);
        }
        correctBox.setFont(Theme.BODY);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridy = 0;
        c.gridx = 0; c.weightx = 0; form.add(Theme.label("Question ID"), c);
        c.gridx = 1; c.weightx = 1; form.add(idField, c);
        c.gridx = 2; c.weightx = 0; form.add(Theme.label("Subject"), c);
        c.gridx = 3; c.weightx = 1; form.add(topicField, c);

        c.gridy = 1;
        c.gridx = 0; c.weightx = 0; form.add(Theme.label("Question"), c);
        JScrollPane textScroll = Theme.scroll(textArea);
        textScroll.setPreferredSize(new Dimension(300, 52));
        c.gridx = 1; c.weightx = 1; c.gridwidth = 3; form.add(textScroll, c);
        c.gridwidth = 1;

        c.gridy = 2;
        c.gridx = 0; c.weightx = 0; form.add(Theme.label("Option A"), c);
        c.gridx = 1; c.weightx = 1; form.add(optionFields[0], c);
        c.gridx = 2; c.weightx = 0; form.add(Theme.label("Option B"), c);
        c.gridx = 3; c.weightx = 1; form.add(optionFields[1], c);

        c.gridy = 3;
        c.gridx = 0; c.weightx = 0; form.add(Theme.label("Option C"), c);
        c.gridx = 1; c.weightx = 1; form.add(optionFields[2], c);
        c.gridx = 2; c.weightx = 0; form.add(Theme.label("Option D"), c);
        c.gridx = 3; c.weightx = 1; form.add(optionFields[3], c);

        c.gridy = 4;
        c.gridx = 0; c.weightx = 0; form.add(Theme.label("Correct answer"), c);
        c.gridx = 1; c.weightx = 1; form.add(correctBox, c);

        c.gridy = 5;
        c.gridx = 0; c.weightx = 0; form.add(Theme.label("Explanation"), c);
        JScrollPane explanationScroll = Theme.scroll(explanationArea);
        explanationScroll.setPreferredSize(new Dimension(300, 52));
        c.gridx = 1; c.weightx = 1; c.gridwidth = 3; form.add(explanationScroll, c);
        c.gridwidth = 1;

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        JButton add = Theme.button("Add", Theme.GREEN);
        JButton update = Theme.button("Update", Theme.NAVY);
        JButton delete = Theme.button("Delete", Theme.BURGUNDY);
        JButton clear = Theme.button("Clear", Theme.SLATE);
        add.addActionListener(e -> addQuestion());
        update.addActionListener(e -> updateQuestion());
        delete.addActionListener(e -> deleteQuestion());
        clear.addActionListener(e -> clearForm());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);
        c.gridy = 6; c.gridx = 1; c.gridwidth = 3; c.insets = new Insets(12, 5, 2, 5);
        form.add(buttons, c);

        return form;
    }

    private String[] readOptions() {
        return new String[] { optionFields[0].getText(), optionFields[1].getText(),
                              optionFields[2].getText(), optionFields[3].getText() };
    }

    private void addQuestion() {
        try {
            qm.addQuestion(admin, idField.getText(), topicField.getText(), textArea.getText(),
                    readOptions(), correctBox.getSelectedIndex(), explanationArea.getText());
            refreshQuestions();
            clearForm();
            Theme.showInfo(this, "Question added.");
        } catch (AccessDeniedException | InvalidInputException | DuplicateIdException
                 | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateQuestion() {
        try {
            qm.editQuestion(admin, idField.getText(), topicField.getText(), textArea.getText(),
                    readOptions(), correctBox.getSelectedIndex(), explanationArea.getText());
            refreshQuestions();
            Theme.showInfo(this, "Question updated.");
        } catch (AccessDeniedException | InvalidInputException | QuestionNotFoundException
                 | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void deleteQuestion() {
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete question " + idField.getText().trim() + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            qm.deleteQuestion(admin, idField.getText());
            refreshQuestions();
            clearForm();
            Theme.showInfo(this, "Question deleted.");
        } catch (AccessDeniedException | QuestionNotFoundException | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void clearForm() {
        idField.setText("");
        topicField.setText("");
        textArea.setText("");
        for (int i = 0; i < 4; i++) {
            optionFields[i].setText("");
        }
        correctBox.setSelectedIndex(0);
        explanationArea.setText("");
        questionTable.clearSelection();
    }

    private void fillForm(int row) {
        if (row < 0 || row >= shown.length) {
            return;
        }
        Question q = shown[row];
        idField.setText(q.getId());
        topicField.setText(q.getTopic());
        textArea.setText(q.getText());
        for (int i = 0; i < 4; i++) {
            optionFields[i].setText(q.getOption(i));
        }
        correctBox.setSelectedIndex(q.getCorrectIndex());
        explanationArea.setText(q.getExplanation());
    }

    private void refreshQuestions() {
        shown = qm.getAllQuestions();
        String[][] rows = new String[shown.length][];
        for (int i = 0; i < shown.length; i++) {
            Question q = shown[i];
            rows[i] = new String[] { q.getId(), q.getTopic(), q.getText(),
                                     Tutor.letter(q.getCorrectIndex()) };
        }
        questionModel.setData(rows);
    }

    // ---------------- Results tab ----------------

    private JPanel buildResultsTab() {
        JPanel panel = Theme.page(new BorderLayout(0, 12));
        JTable table = new JTable(resultModel);
        Theme.styleTable(table);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bar.setOpaque(false);
        JButton refresh = Theme.button("Refresh", Theme.NAVY);
        refresh.addActionListener(e -> refreshResults());
        bar.add(refresh);

        panel.add(bar, BorderLayout.NORTH);
        panel.add(Theme.scroll(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshResults() {
        try {
            Result[] all = qm.getAllResults(admin);
            String[][] rows = new String[all.length][];
            for (int i = 0; i < all.length; i++) {
                Result r = all[i];
                rows[i] = new String[] { r.getStudentId(), r.getTopic(),
                                         r.getScore() + " / " + r.getTotal(), r.getDate() };
            }
            resultModel.setData(rows);
        } catch (AccessDeniedException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
