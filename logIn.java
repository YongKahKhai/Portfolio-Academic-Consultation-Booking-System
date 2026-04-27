import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.*;

public class logIn extends JPanel implements ActionListener {
    //main frame
    JFrame MainFrame;
    ImagePanel logInPanel;
    JPanel dashboardBackground;
    ImagePanel background;

    //inputs
    textboxForRoundPanel textbox;
    JPasswordField passwordBox;
    textboxForRoundPanel IntakeCode;
    JButton submitButton;

    //information collected
    String TpNumber;
    String pass;
    String Intake;
    String userName;

    //student file for checking
    String studentFile = "Dataset/user.csv";
    BufferedReader Reader = null;
    
    //attempt tracking
    int attemptCount = 0;
    final int MAX_ATTEMPTS = 3;

    //panels
    JPanel TpPanel;
    JPanel PassPanel;
    JPanel IntakePanel;
    JPanel SubmitPanel;
    JLabel Title;


    public logIn(JFrame MainFrame, JPanel dashboardBackground, ImagePanel background){
        this.MainFrame = MainFrame;
        this.background = background;
        this.dashboardBackground = dashboardBackground;
        this.setOpaque(false);
        this.setLayout(new BorderLayout());
        this.logInPanel = new ImagePanel(new ImageIcon("Image/blurEffect.png").getImage());
        logInPanel.setPreferredSize(new Dimension(600,100));
        logInPanel.setBackground(new Color(112,128,144,70));
        this.add(logInPanel,BorderLayout.EAST);

        //adding the tpnumber,password,intake code onto logInPanel
        logInPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);

        //panels for textboxes
        this.TpPanel = new RoundedPanel(20,new Color(83,104,114));
        TpPanel.setLayout(new GridLayout(2,1));
        this.PassPanel = new RoundedPanel(20,new Color(83,104,114));
        PassPanel.setLayout(new GridLayout(2,1));
        this.IntakePanel = new RoundedPanel(20,new Color(83,104,114));
        IntakePanel.setLayout(new GridLayout(2,1));
        this.SubmitPanel = new RoundedPanel(50,new Color(255, 99, 71));

        textbox = new textboxForRoundPanel(TpPanel);
        passwordBox = new JPasswordField();
        IntakeCode = new textboxForRoundPanel(IntakePanel);
        submitButton = new JButton("Login");
        submitButton.addActionListener(this);
        submitButton.setForeground(Color.WHITE);
        submitButton.setOpaque(false);
        submitButton.setBackground(new Color(0,0,0,0));
        submitButton.setFont(new Font("Arial Rounded MT Bold",Font.PLAIN,15));
        submitButton.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));

        //label
        this.Title = new JLabel();
        Title.setText("Log In");
        Title.setForeground(Color.WHITE);
        Title.setFont(new Font("Arial Rounded MT Bold",Font.BOLD,45));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3; // now spans col 1,2,3
        logInPanel.add(Title, gbc);

        //TPNumber
        JLabel TpLabel = new JLabel("TP Number / User ID");
        TpLabel.setForeground(Color.WHITE);
        TpLabel.setFont(new Font("Arial Rounded MT Bold",Font.PLAIN,12));
        TpLabel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0));

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 3; // now spans col 1,2,3
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0; // allow it to stretch horizontally
        TpPanel.setPreferredSize(new Dimension(200, 50));
        textbox.setFont(new Font("Arial Rounded MT Bold",Font.PLAIN,20));
        textbox.setBorder(BorderFactory.createEmptyBorder(-10, 30, 0, 0));
        logInPanel.add(TpPanel, gbc);
        TpPanel.add(TpLabel);
        TpPanel.add(textbox);

        //password
        JLabel PassLabel = new JLabel("Password");
        PassLabel.setForeground(Color.WHITE);
        PassLabel.setFont(new Font("Arial Rounded MT Bold",Font.PLAIN,12));
        PassLabel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0));

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0; // allow it to stretch horizontally
        PassPanel.setPreferredSize(new Dimension(200, 50));
        PassPanel.add(PassLabel);
        logInPanel.add(PassPanel, gbc);
        // style
        passwordBox.setMargin(new Insets(5, 10, 5, 10));
        passwordBox.setOpaque(false);
        passwordBox.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        passwordBox.setCaretColor(Color.WHITE);
        passwordBox.setForeground(Color.WHITE);
        passwordBox.setHighlighter(null);

        // initial sizing
        int width = PassPanel.getWidth() - 40;
        int height = PassPanel.getHeight() - 10;
        passwordBox.setPreferredSize(new Dimension(width, height));

        // auto-resize with panel
        PassPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int width = PassPanel.getWidth() - 40;
                int height = PassPanel.getHeight() - 10;
                passwordBox.setPreferredSize(new Dimension(width, height)); // resize the textbox
                PassPanel.revalidate();
            }
        });
        passwordBox.setFont(new Font("Arial Rounded MT Bold",Font.PLAIN,20));
        passwordBox.setBorder(BorderFactory.createEmptyBorder(-10, 30, 0, 0));
        PassPanel.add(passwordBox);

        //submit button
        gbc.gridx=1;
        gbc.gridy=4;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        SubmitPanel.setPreferredSize(new Dimension(200, 40));
        submitButton.setPreferredSize(new Dimension(180, 30));
        logInPanel.add(SubmitPanel, gbc);
        SubmitPanel.add(submitButton);

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource()==submitButton){
            TpNumber = textbox.getText();
            pass = new String(passwordBox.getPassword());
            Intake = IntakeCode.getText();
            try {
                CheckInfo();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }
    //checking log in success or fail
    public void CheckInfo() throws IOException {
        String targetId = TpNumber == null ? "" : TpNumber.trim();
        String targetPass = pass == null ? "" : pass.trim();
        
        if (targetId.isEmpty() || targetPass.isEmpty()) {
            JOptionPane.showMessageDialog(MainFrame, 
                "Please enter both TP Number and Password", 
                "Missing Information", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try{
            Reader = new BufferedReader(new FileReader(studentFile));
            targetId = targetId.toLowerCase();
            String line;

            while((line = Reader.readLine())!= null){
                String [] row = line.split(",");
                if (row.length < 2) {
                    continue;
                }

                String candidateId = row[0].trim().toLowerCase();
                String candidatePass = row[1].trim();

                if (!candidateId.equalsIgnoreCase(targetId)) {
                    continue;
                }

                if (!candidatePass.equals(targetPass)) {
                    break;
                }

                String resolvedName = row.length > 2 ? row[2].trim() : candidateId.toUpperCase();
                if (resolvedName.isEmpty()) {
                    resolvedName = candidateId.toUpperCase();
                }

                System.out.println("success");
                TpNumber = targetId;
                pass = targetPass;
                userName = resolvedName;

                logInPanel.remove(PassPanel);
                logInPanel.remove(TpPanel);
                logInPanel.remove(SubmitPanel);
                logInPanel.remove(Title);
                new LogInAnimations(logInPanel,MainFrame,dashboardBackground,background,targetId,userName,PassPanel,TpPanel,SubmitPanel,Title);
                return;
            }
            attemptCount++;
            JOptionPane.showMessageDialog(MainFrame, 
                "Login failed. Attempt " + attemptCount + " of " + MAX_ATTEMPTS, 
                "Login Failed", 
                JOptionPane.ERROR_MESSAGE);
            
            if (attemptCount >= MAX_ATTEMPTS) {
                JOptionPane.showMessageDialog(MainFrame, 
                    "Maximum login attempts reached. Please try again later.", 
                    "Access Denied", 
                    JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
        }
        catch (Exception e){
            e.printStackTrace();
        }
        finally {
            if (Reader != null) {
                try {
                    Reader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
