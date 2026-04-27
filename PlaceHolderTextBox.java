import javax.swing.*;
import java.awt.*;

public class PlaceHolderTextBox extends JTextField {
    private String placeholder;

    public PlaceHolderTextBox(String placeholder){
        this.placeholder = placeholder;

        // transparent background
        setBackground(new Color(0,0,0,1));

        // add custom rounded border
        setBorder(new RoundBorder(new Color(0,0,0,0),15));
        setForeground(Color.WHITE);
        setFont(new Font("SansSerif", Font.PLAIN, 30));
    }
    @Override
    protected void paintComponent(Graphics g) {
        if (getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setFont(getFont().deriveFont(Font.ITALIC));

            Insets insets = getInsets();
            FontMetrics fm = g2.getFontMetrics();

            int x = insets.left; // respect padding on the left
            int y = getHeight() / 2 + fm.getAscent() / 2 - 2; // baseline aligned

            g2.drawString(placeholder, x, y);
            g2.dispose();
        } else {
            super.paintComponent(g);
        }
    }



}
