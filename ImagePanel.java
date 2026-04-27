import javax.swing.*;
import java.awt.*;

public class ImagePanel extends JPanel {
    private Image image;

    public ImagePanel(Image image) {
        this.image = image;
        setLayout(new FlowLayout()); // so we can add other components
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Scale image to fit panel
        g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
    }
}
