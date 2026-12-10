package frontend;

import backend.*;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTable;

/** Screen 4: the logged-in student's own quiz history. */
public class HistoryFrame extends JFrame {

    public HistoryFrame(QuizManager qm, User user) {
        setTitle("My History");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        add(Theme.header("My Quiz History", user.getName() + "  |  ID " + user.getId()),
            BorderLayout.NORTH);

        Result[] history = qm.getHistory(user.getId());
        String[][] rows = new String[history.length][];
        for (int i = 0; i < history.length; i++) {
            Result r = history[i];
            rows[i] = new String[] { r.getDate(), r.getTopic(),
                                     r.getScore() + " / " + r.getTotal() };
        }
        ArrayTableModel model = new ArrayTableModel(new String[] { "Date", "Subject", "Score" });
        model.setData(rows);
        JTable table = new JTable(model);
        Theme.styleTable(table);

        JPanel page = Theme.page(new BorderLayout(0, 12));
        page.add(Theme.muted("Quizzes taken: " + history.length), BorderLayout.NORTH);
        page.add(Theme.scroll(table), BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);

        setSize(580, 520);
        setLocationRelativeTo(null);
    }
}
