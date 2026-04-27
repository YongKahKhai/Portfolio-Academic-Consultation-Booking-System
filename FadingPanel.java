import javax.swing.*;
import java.awt.*;

public class FadingPanel extends JPanel {
    private int alpha = 0;
    private final Color baseColor;

    public FadingPanel(Color baseColor){
        this.baseColor = baseColor;
        setOpaque(false);
    }

    public void setAlpha(int alpha){
        this.alpha = Math.min (255,Math.max(0,alpha));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), alpha));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        g2d.dispose();
    }

}
