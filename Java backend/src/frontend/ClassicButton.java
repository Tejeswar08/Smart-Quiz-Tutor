package frontend;

import backend.*;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;

/** A flat, rounded, self-painted button that looks the same on every system. */
public class ClassicButton extends JButton {
    private Color base;
    private boolean hover = false;

    public ClassicButton(String text, Color base) {
        super(text);
        this.base = base;
        setFont(Theme.BOLD);
        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(11, 24, 11, 24));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    @Override
    public void updateUI() {
        setUI(new BasicButtonUI());      // ignore the system look so colours always show
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fill = base;
        if (!isEnabled()) {
            fill = Theme.LINE;
        } else if (getModel().isPressed()) {
            fill = base.darker().darker();
        } else if (hover) {
            fill = base.darker();
        }
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.dispose();
        super.paintComponent(g);         // draws the text on top
    }
}
