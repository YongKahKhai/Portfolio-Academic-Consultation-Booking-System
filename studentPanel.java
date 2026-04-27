import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

public class studentPanel extends JPanel implements ActionListener {
    JButton LogOutButton;
    JPanel logInPanel;
    JPanel PassPanel;
    JPanel TpPanel;
    JPanel SubmitPanel;
    JLabel Title;
    JFrame MainPanel;
    JScrollPane bottom;
    ImagePanel background;
    JPanel dashboardBackground;
    public studentPanel(JPanel logInPanel,JPanel PassPanel,JPanel TpPanel,JPanel SubmitPanel,JLabel Title,JFrame MainPanel,ImagePanel background,JScrollPane bottom,JPanel dashboardBackground){
        this.logInPanel = logInPanel;
        this.PassPanel = PassPanel;
        this.TpPanel = TpPanel;
        this.SubmitPanel = SubmitPanel;
        this.Title = Title;
        this.MainPanel = MainPanel;
        this.background = background;
        this.bottom = bottom;
        this.dashboardBackground = dashboardBackground;

        //this is the header script
        setBackground(new Color(25,25,25));
        setPreferredSize(new Dimension(0,100));

        setLayout(new BorderLayout());

        ImageIcon LogOutImage = new ImageIcon("Image/logout.png");
        Image tempScalledImage = LogOutImage.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
        ImageIcon ScalledImage = new ImageIcon(tempScalledImage);

        LogOutButton = new JButton(ScalledImage);
        LogOutButton.setOpaque(false);
        LogOutButton.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        LogOutButton.setBackground(new Color(0,0,0,0));
        LogOutButton.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        LogOutButton.addActionListener(this);
        this.add(LogOutButton, BorderLayout.EAST);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == LogOutButton) {
            System.out.println("logout");

            // ✅ Fade out dashboard background
            if (dashboardBackground instanceof FadingPanel) {
                ((FadingPanel) dashboardBackground).setAlpha(0);
            }

            // ✅ Remove dashboard components
            dashboardBackground.remove(bottom);
            dashboardBackground.remove(this);

            // ✅ Create a new login panel
            logIn newLoginPanel = new logIn(MainPanel, dashboardBackground, background);

            // ✅ Clear the background and add the login panel
            background.removeAll();
            background.setLayout(new BorderLayout());
            background.add(newLoginPanel, BorderLayout.EAST);

            // ✅ Update UI properly
            background.revalidate();
            background.repaint();

            MainPanel.add(background);
        }
    }
}
