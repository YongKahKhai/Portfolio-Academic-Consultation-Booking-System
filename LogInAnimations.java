import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class LogInAnimations extends JPanel implements ActionListener {
    private final JPanel logInPanel;
    private final JFrame MainPanel;
    JPanel dashboardBackground;
    private int LogInWidth;
    private int velocity = 10;
    private final Timer timer;
    private int visibility = 0;
    private ImagePanel background;
    private final String userName;
    private final String TpNumber;
    JPanel PassPanel;
    JPanel TpPanel;
    JPanel SubmitPanel;
    JLabel Title;

    public LogInAnimations(JPanel logInPanel, JFrame MainPanel, JPanel dashboardBackground,ImagePanel background, String TpNumber, String userName,JPanel PassPanel,JPanel TpPanel,JPanel SubmitPanel,JLabel Title){
        this.TpNumber = TpNumber;
        this.userName = userName;
        this.MainPanel = MainPanel;
        this.logInPanel = logInPanel;
        this.background = background;
        this.dashboardBackground = dashboardBackground;
        this.PassPanel = PassPanel;
        this.TpPanel = TpPanel;
        this.SubmitPanel = SubmitPanel;
        this.Title = Title;
        timer = new Timer(10, this);

        // initialize after layout is visible
        SwingUtilities.invokeLater(() -> {
            LogInWidth = logInPanel.getWidth();
            timer.start();
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int MainWidth = MainPanel.getWidth();
        if (LogInWidth < MainWidth) {
            //fast to slow movement for panel
            if (LogInWidth >= MainWidth * 3 / 4) {
                velocity = 20;
                timer.setDelay(50);
            } else {
                velocity = 30;
                timer.setDelay(10);
            }
            //make the dashboard background visible
            if(visibility != 255){
                ((FadingPanel) dashboardBackground).setAlpha(visibility);
                visibility += 15;
            }

            // always increment and update panel
            LogInWidth += velocity;
            logInPanel.setPreferredSize(new Dimension(LogInWidth, logInPanel.getHeight()));
            logInPanel.revalidate();
            logInPanel.repaint();
        } else {
            timer.stop(); // stop animation when done

            if (shouldOpenDashboardMockup() == 2) {
                // staff IDs switch to dedicated dashboard frame
                UIManager.put("Button.focus", Color.BLACK);
                UIManager.put("Component.focusWidth", 0);
                JFrame frame = new JFrame("Supervisor");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                DashboardMockup dashboard = new DashboardMockup(TpNumber, userName);
                frame.setContentPane(dashboard);
                frame.pack();
                frame.setMinimumSize(new Dimension(1100, 650));
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                MainPanel.dispose();
                return;
            }else if (shouldOpenDashboardMockup() == 1){
            

                MainPanel.remove(background);

                //studentpanel
                dashBoardBottom bottom = new dashBoardBottom(TpNumber);
                studentPanel StudentPanel = new studentPanel(logInPanel,PassPanel,TpPanel,SubmitPanel,Title,MainPanel,background,bottom,dashboardBackground);


                //bad class naming sorry :(, studentPanel is more like the header
                dashboardBackground.add(StudentPanel,BorderLayout.NORTH);
                //this is the to put a scallable panel underneath
                dashboardBackground.add(bottom, BorderLayout.CENTER);

                dashboardBackground.revalidate();
                dashboardBackground.repaint();
            }else if (shouldOpenDashboardMockup() == 3){
                UIManager.put("Button.focus", Color.BLACK);
                UIManager.put("Component.focusWidth", 0);
                JFrame frame = new JFrame("System Admin");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                SystemAdmin sa = new SystemAdmin();
                frame.setContentPane(sa);
                frame.pack();
                frame.setMinimumSize(new Dimension(1100, 650));
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                MainPanel.dispose();
                return;
            }else if (shouldOpenDashboardMockup() == 4){
                UIManager.put("Button.focus", Color.BLACK);
                UIManager.put("Component.focusWidth", 0);
                JFrame frame = new JFrame("Faculty Admin");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                FacultyAdmin fa = new FacultyAdmin();
                frame.setContentPane(fa);
                frame.pack();
                frame.setMinimumSize(new Dimension(1100, 650));
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                MainPanel.dispose();
                return;

            }

        }
    }

    private int shouldOpenDashboardMockup() {
        String normalized = TpNumber.trim();
        if (normalized.toUpperCase().startsWith("TP")){
            return 1;
        }
        else if (normalized.toUpperCase().startsWith("SA")){
            return 3;
        }
        else if (normalized.toUpperCase().startsWith("S")){
            return 2;
        }
        else if (normalized.toUpperCase().startsWith("FA")){
            return 4;
        }
        
        return 0;
    }
}
