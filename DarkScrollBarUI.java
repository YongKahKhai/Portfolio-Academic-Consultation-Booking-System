import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

public class DarkScrollBarUI extends BasicScrollBarUI {
    private static final int SCROLLBAR_THICKNESS = 5;

    private static final Color TRACK_COLOR = new Color(20, 20, 20);
    private static final Color THUMB_COLOR = new Color(210, 210, 210);

    @Override
    protected void installDefaults() {
        super.installDefaults();
        this.scrollBarWidth = SCROLLBAR_THICKNESS;

        if (scrollbar != null) {
            scrollbar.setOpaque(true);
            scrollbar.setBackground(TRACK_COLOR);
        }

        trackColor = TRACK_COLOR;
        trackHighlightColor = TRACK_COLOR;
        thumbColor = THUMB_COLOR;
        thumbDarkShadowColor = THUMB_COLOR;
        thumbLightShadowColor = THUMB_COLOR;
    }

    @Override protected void paintDecreaseHighlight(Graphics g) {}
    @Override protected void paintIncreaseHighlight(Graphics g) {}

    @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
    @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }
    private JButton zeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusable(false);
        return b;
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return isVertical()
                ? new Dimension(SCROLLBAR_THICKNESS, 0)
                : new Dimension(0, SCROLLBAR_THICKNESS);
    }

    public static int getScrollbarThickness() {
        return SCROLLBAR_THICKNESS;
    }

    @Override
    protected Dimension getMaximumThumbSize() {
        return isVertical()
                ? new Dimension(SCROLLBAR_THICKNESS, Integer.MAX_VALUE)
                : new Dimension(Integer.MAX_VALUE, SCROLLBAR_THICKNESS);
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        int minLen = 32;
        return isVertical()
                ? new Dimension(SCROLLBAR_THICKNESS, minLen)
                : new Dimension(minLen, SCROLLBAR_THICKNESS);
    }

    private boolean isVertical() {
        return scrollbar != null && scrollbar.getOrientation() == Adjustable.VERTICAL;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            g2.setColor(TRACK_COLOR);
            g2.fillRect(r.x, r.y, r.width, r.height);

            int arc = Math.min(12, Math.min(r.width, r.height));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, arc, arc);
        } finally {
            g2.dispose();
        }
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle tb) {
        if (!scrollbar.isEnabled() || tb.width <= 0 || tb.height <= 0) return;

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setComposite(AlphaComposite.Src);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            g2.translate(tb.x, tb.y);

            int w = tb.width, h = tb.height;
            int arc = Math.min(12, Math.min(w, h));

            g2.setColor(TRACK_COLOR);
            g2.fillRoundRect(-1, -1, w + 2, h + 2, arc, arc);

            g2.setColor(THUMB_COLOR);
            g2.fillRoundRect(0, 0, w, h, arc, arc);
        } finally {
            g2.dispose();
        }
    }
}
