package hu.training.calculator.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * A panel with a rounded, bordered background: the surface of the history, memory and menu
 * flyouts.
 */
class RoundedPanel extends JPanel {

    /**
     * Creates a panel.
     *
     * @param layout the layout manager
     */
    RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float arc = Theme.CORNER_ARC;
            float border = Theme.BORDER_WIDTH;
            g2.setColor(Theme.BORDER);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
            g2.setColor(Theme.FLYOUT_BACKGROUND);
            g2.fill(new RoundRectangle2D.Float(border, border, getWidth() - 2 * border, getHeight() - 2 * border,
                    arc - 2 * border, arc - 2 * border));
        } finally {
            g2.dispose();
        }
    }
}
