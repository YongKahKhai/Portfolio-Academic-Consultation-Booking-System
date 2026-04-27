import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class textboxForRoundPanel extends JTextField {

    public textboxForRoundPanel(JPanel panel) {
        // style
        setMargin(new Insets(0, 10, 5, 10));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        setCaretColor(Color.WHITE);
        setForeground(Color.WHITE);
        setHighlighter(null);

        // initial sizing
        int width = panel.getWidth() - 40;
        int height = panel.getHeight() - 10;
        setPreferredSize(new Dimension(width, height));

        // auto-resize with panel
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int width = panel.getWidth() - 40;
                int height = panel.getHeight() - 10;
                setPreferredSize(new Dimension(width, height)); // resize the textbox
                revalidate();
            }
        });
    }
}
