package hu.training.calculator.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;

/**
 * Paints a {@link KeyButton}: a rounded, antialiased background with a hairline border whose
 * bottom edge is a little darker, then the icon and the text in the foreground colour. The
 * text is never embossed or shifted, whatever the look and feel would do.
 */
final class KeyButtonUI extends BasicButtonUI {

    @Override
    public void paint(Graphics g, JComponent c) {
        KeyButton key = (KeyButton) c;
        ButtonStyle style = key.style();
        float width = key.getWidth();
        float height = key.getHeight();
        float arc = Theme.CORNER_ARC;
        float border = Theme.BORDER_WIDTH;
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(style.bottomBorder());
            g2.fill(new RoundRectangle2D.Float(0, 0, width, height, arc, arc));
            g2.setColor(style.border());
            g2.fill(new RoundRectangle2D.Float(0, 0, width, height - border, arc, arc));
            g2.setColor(style.background().get(key.state()));
            g2.fill(new RoundRectangle2D.Float(border, border, width - 2 * border, height - 2 * border,
                    arc - 2 * border, arc - 2 * border));
        } finally {
            g2.dispose();
        }
        super.paint(g, c);
    }

    @Override
    protected void paintText(Graphics g, AbstractButton b, Rectangle textRect, String text) {
        g.setColor(b.getForeground());
        BasicGraphicsUtils.drawStringUnderlineCharAt(b, (Graphics2D) g, text, -1,
                textRect.x, textRect.y + b.getFontMetrics(b.getFont()).getAscent());
    }

    @Override
    protected int getTextShiftOffset() {
        return 0;
    }
}
