package hu.training.calculator.ui;

import hu.training.calculator.controller.DisplayModel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * The display: the expression line above the large, right-aligned main value. The main font
 * shrinks so that long numbers and error messages fit the width, and a long expression loses
 * its start rather than its end.
 */
final class DisplayPanel extends JPanel {

    private final JLabel expressionLabel = new JLabel();
    private final JLabel valueLabel = new JLabel();
    private final Font valueFont = Theme.semibold(Theme.DISPLAY_FONT_SIZE);
    private String expression = "";

    /**
     * Creates the display, showing {@code 0}.
     */
    DisplayPanel() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(Theme.DISPLAY_TOP_PADDING, Theme.DISPLAY_SIDE_PADDING,
                Theme.DISPLAY_BOTTOM_PADDING, Theme.DISPLAY_SIDE_PADDING));
        setPreferredSize(new Dimension(0, Theme.DISPLAY_HEIGHT));

        expressionLabel.setName("display.expression");
        expressionLabel.setFont(Theme.regular(Theme.EXPRESSION_FONT_SIZE));
        expressionLabel.setForeground(Theme.TEXT_SECONDARY);
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        expressionLabel.setPreferredSize(new Dimension(0,
                getFontMetrics(expressionLabel.getFont()).getHeight()));

        valueLabel.setName("display.value");
        valueLabel.setFont(valueFont);
        valueLabel.setForeground(Theme.TEXT);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        valueLabel.setVerticalAlignment(SwingConstants.BOTTOM);
        valueLabel.setPreferredSize(new Dimension(0, getFontMetrics(valueFont).getHeight()));
        valueLabel.setText("0");

        add(expressionLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.SOUTH);
    }

    /**
     * Shows a view model.
     *
     * @param model the view model
     */
    void update(DisplayModel model) {
        expression = model.expression();
        expressionLabel.setText(expression);
        valueLabel.setText(model.display());
        fitText();
    }

    /**
     * Lays out the labels and fits their text to the new width.
     */
    @Override
    public void doLayout() {
        super.doLayout();
        fitText();
    }

    private void fitText() {
        int width = getWidth() - getInsets().left - getInsets().right;
        if (width <= 0) {
            return;
        }
        Font fitted = TextFit.shrink(valueLabel.getText(), valueFont, Theme.DISPLAY_MIN_FONT_SIZE, width,
                this::getFontMetrics);
        if (fitted.getSize2D() != valueLabel.getFont().getSize2D()) {
            valueLabel.setFont(fitted);
        }
        expressionLabel.setText(TextFit.keepEnd(expression, width, getFontMetrics(expressionLabel.getFont())));
    }
}
