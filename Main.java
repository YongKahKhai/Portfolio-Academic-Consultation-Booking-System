import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class Main {
    public static void main(String[] args) {
        JFrame logInFrame = new JFrame("Student Login Page");
        logInFrame.setSize(620, 700);
        logInFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //layered panel
        JLayeredPane LayerPanel = new JLayeredPane();
        LayerPanel.setLayout(null);
        logInFrame.setContentPane(LayerPanel);


        // background image
        ImageIcon backGroundImage = new ImageIcon("Image/earth.jpg");
        ImagePanel background = new ImagePanel(backGroundImage.getImage());
        background.setBounds(0,0,logInFrame.getWidth(),logInFrame.getHeight());
        background.setLayout(new BorderLayout());
        LayerPanel.add(background, Integer.valueOf(0));

        //dahboard background panel
        FadingPanel dashboardBackground = new FadingPanel(new Color(0,0,0));
        dashboardBackground.setBounds(0,0,logInFrame.getWidth(),logInFrame.getHeight());
        LayerPanel.add(dashboardBackground, Integer.valueOf(1));
        dashboardBackground.setLayout(new BorderLayout());

        // login panel
        logIn logInPanel = new logIn(logInFrame, dashboardBackground,background);
        background.add(logInPanel, BorderLayout.EAST);

        //listen to when the window size changed
        logInFrame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                background.setBounds(0,0,logInFrame.getWidth(),logInFrame.getHeight());
                dashboardBackground.setBounds(0,0,logInFrame.getWidth(),logInFrame.getHeight());
                LayerPanel.revalidate();
                LayerPanel.repaint();
            }
        });



        // show window after everything is set up
        logInFrame.setVisible(true);
    }
}
