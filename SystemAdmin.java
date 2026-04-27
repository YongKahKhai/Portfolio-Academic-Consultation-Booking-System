import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class SystemAdmin extends JPanel{
    private CardLayout viewLayout = new CardLayout();
    private JTextField tfStudentUserID = new JTextField(15);
    private JTextField tfStudentPassword = new JTextField(15);
    private JTextField tfStudentName = new JTextField(15);
    private JTextField tfSupervisorUserID = new JTextField(15);
    private JTextField tfSupervisorPassword = new JTextField(15);
    private JTextField tfSupervisorName = new JTextField(15);
    private JTextField tfSystemAdminUserID = new JTextField(15);
    private JTextField tfSystemAdminPassword = new JTextField(15);
    private JTextField tfSystemAdminName = new JTextField(15);
    private JTextField tfFacultyAdminUserID = new JTextField(15);
    private JTextField tfFacultyAdminPassword = new JTextField(15);
    private JTextField tfFacultyAdminName = new JTextField(15);

    public SystemAdmin(){
        initComponents();
    }

    private void initComponents(){
        setLayout(viewLayout);
        setBackground(new Color(0, 0, 0));
        setOpaque(true);
        setPreferredSize(new Dimension(1000, 700));
        

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(new Color(0, 0, 0));
        content.setBorder(new EmptyBorder(20, 25, 20, 25));
        content.add(top(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(0, 0, 0));

        center.add(MiddlePanel(), BorderLayout.CENTER);

        content.add(center, BorderLayout.CENTER);
        content.add(Box.createVerticalStrut(12), BorderLayout.SOUTH);

        this.add(content, "MAIN");
    }
    // this is the top bar where logout button inside
    private JPanel top() {
    
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bar.setBackground(new Color(0, 0, 0));
        bar.setBorder(new EmptyBorder(0, 0, 12, 0));

        JButton logoutButton = new JButton("Log Out");
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(40, 130, 250));
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setOpaque(true);
        logoutButton.setBorder(new EmptyBorder(12, 18, 10, 12));
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> LogoutBtnFunc());
        bar.add(logoutButton);
        bar.setVisible(true);
        return bar;

    }
    // when in different tab have different textfield to not mixed them tgt
    private JPanel InputDetails(String role) {
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        inputPanel.setOpaque(false);
        inputPanel.setBackground(new Color(50, 50, 50));

        JTextField tfUserID, tfPassword, tfName;
        if (role.equals("Student")){
                tfUserID = tfStudentUserID;
                tfPassword = tfStudentPassword;
                tfName = tfStudentName;
        }else if (role.equals("Supervisor")){
                tfUserID = tfSupervisorUserID;
                tfPassword = tfSupervisorPassword;
                tfName = tfSupervisorName;
        }else if (role.equals("System Admin")){
                tfUserID = tfSystemAdminUserID;
                tfPassword = tfSystemAdminPassword;
                tfName = tfSystemAdminName;
        }else if (role.equals("Faculty Admin")){
                tfUserID = tfFacultyAdminUserID;
                tfPassword = tfFacultyAdminPassword;
                tfName = tfFacultyAdminName;
        }else{
                tfUserID = new JTextField(15);
                tfPassword = new JTextField(15);
                tfName = new JTextField(15);
        }

        // label of User ID, Paassword, Name
        JLabel lblUserID = new JLabel("User ID:");
        lblUserID.setForeground(Color.WHITE);
        inputPanel.add(lblUserID);

        tfUserID.setPreferredSize(new Dimension(100, 30));
        tfUserID.setBackground(new Color(25, 25, 25));
        tfUserID.setForeground(Color.WHITE);
        tfUserID.setCaretColor(Color.BLUE);
        tfUserID.setBorder(BorderFactory.createLineBorder(Color.BLUE, 1));
        inputPanel.add(tfUserID);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setForeground(Color.WHITE);
        inputPanel.add(lblPassword);

        tfPassword.setPreferredSize(new Dimension(100, 30));
        tfPassword.setBackground(new Color(25, 25, 25));
        tfPassword.setForeground(Color.WHITE);
        tfPassword.setCaretColor(Color.BLUE);
        tfPassword.setBorder(BorderFactory.createLineBorder(Color.BLUE, 1));
        inputPanel.add(tfPassword);

        JLabel lblName = new JLabel("Name:");
        lblName.setForeground(Color.WHITE);
        inputPanel.add(lblName);

        tfName.setPreferredSize(new Dimension(100, 30));
        tfName.setBackground(new Color(25, 25, 25));
        tfName.setForeground(Color.WHITE);
        tfName.setCaretColor(Color.BLUE);
        tfName.setBorder(BorderFactory.createLineBorder(Color.BLUE, 1));
        inputPanel.add(tfName);


        // button for all label which is userid, password, name
        JButton createbtn = new JButton("Create");
        createbtn.setBackground(new Color(40, 167, 69));
        createbtn.setForeground(Color.WHITE);
        createbtn.setFocusPainted(false);
        createbtn.setBorderPainted(false);
        createbtn.setPreferredSize(new Dimension(81, 39));
        createbtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createbtn.addActionListener(e -> CreatebtnFunc(role, tfUserID,tfPassword, tfName));
        inputPanel.add(createbtn);

        JButton editbtn = new JButton("Edit");
        editbtn.setBackground(new Color(255, 193, 7));
        editbtn.setForeground(Color.BLACK);
        editbtn.setFocusPainted(false);
        editbtn.setBorderPainted(false);
        editbtn.setPreferredSize(new Dimension(81, 39));
        editbtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editbtn.addActionListener(e -> EditBtnFunc(tfUserID,tfPassword, tfName));
        inputPanel.add(editbtn);

        JButton deletebtn = new JButton("Delete");
        deletebtn.setBackground(new Color(220, 53, 69));
        deletebtn.setForeground(Color.BLUE);
        deletebtn.setFocusPainted(false);
        deletebtn.setBorderPainted(false);
        deletebtn.setPreferredSize(new Dimension(81, 38));
        deletebtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deletebtn.addActionListener(e -> DelBtnFunc(tfUserID.getText()));
        inputPanel.add(deletebtn);

        return inputPanel;
    }
    // conbine userpanel() and more tgt to make it easy to see
    private JPanel MiddlePanel(){

        JPanel UserSection = new JPanel();
        UserSection.setLayout(new BoxLayout(UserSection,BoxLayout.Y_AXIS));
        UserSection.setOpaque(false);
        UserSection.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(42, 130, 253), 20),
            BorderFactory.createEmptyBorder(10, 15, 15, 15)
        ));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel UserTitle = new JLabel("User");
        UserTitle.setForeground(new Color(42, 130, 253));
        UserTitle.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        titlePanel.add(UserTitle, BorderLayout.WEST);

        UserSection.add(titlePanel);

        JPanel btnPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        // button for each user to direct them to their tables
        JButton student = new JButton("Student");
        JButton supervisor = new JButton("Supervisor");
        JButton sysAdmin = new JButton("System Admin");
        JButton facAdmin = new JButton("Faculty Admin");

        for (JButton btn : new JButton[]{student, supervisor, sysAdmin, facAdmin}) {
            btn.setOpaque(false);
            btn.setBackground(new Color(0, 0, 0, 0));
            btn.setForeground(new Color(163, 163, 163));
            btn.setBorder(BorderFactory.createLineBorder(new Color(60,60, 60), 1, true));
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        btnPanel.add(student);
        btnPanel.add(supervisor);
        btnPanel.add(sysAdmin);
        btnPanel.add(facAdmin);
        UserSection.add(btnPanel);

        JPanel StudentUser = new JPanel();
        StudentUser.setLayout(new BoxLayout(StudentUser, BoxLayout.Y_AXIS));
        StudentUser.setOpaque(false);
        StudentUser.setBorder(BorderFactory.createEmptyBorder(12,18, 10,22));
        StudentUser.add(UserPanel("Student"));

        JPanel SupervisorUser = new JPanel();
        SupervisorUser.setLayout(new BoxLayout(SupervisorUser, BoxLayout.Y_AXIS));
        SupervisorUser.setOpaque(false);
        SupervisorUser.setBorder(BorderFactory.createEmptyBorder(12, 18, 10,22));
        SupervisorUser.add(UserPanel("Supervisor"));

        JPanel SystemAdminUser = new JPanel();
        SystemAdminUser.setLayout(new BoxLayout(SystemAdminUser, BoxLayout.Y_AXIS));
        SystemAdminUser.setOpaque(false);
        SystemAdminUser.setBorder(BorderFactory.createEmptyBorder(12, 18, 10,22));
        SystemAdminUser.add(UserPanel("System Admin"));

        JPanel FacultyAdminUser = new JPanel();
        FacultyAdminUser.setLayout(new BoxLayout(FacultyAdminUser, BoxLayout.Y_AXIS));
        FacultyAdminUser.setOpaque(false);
        FacultyAdminUser.setBorder(BorderFactory.createEmptyBorder(10, 20, 10,22));
        FacultyAdminUser.add(UserPanel("Faculty Admin"));


        JPanel UserCards = new JPanel(new CardLayout());
        UserCards.setOpaque(false);
        UserCards.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(42, 130, 253, 100), 15),
            BorderFactory.createEmptyBorder(10, 15, 15, 15)
        ));
        UserCards.add(StudentUser, "Student");
        UserCards.add(SupervisorUser, "Supervisor");
        UserCards.add(SystemAdminUser, "System Admin");
        UserCards.add(FacultyAdminUser, "Faculty Admin");

        UserSection.add(UserCards);

        // to go through all user button
        student.addActionListener(e -> {
            CardLayout cl = (CardLayout) UserCards.getLayout();
            cl.show(UserCards, "Student");
        });

        supervisor.addActionListener(e -> {
            CardLayout cl = (CardLayout) UserCards.getLayout();
            cl.show(UserCards, "Supervisor");
        });

        sysAdmin.addActionListener(e -> {
            CardLayout cl = (CardLayout) UserCards.getLayout();
            cl.show(UserCards, "System Admin");
        });

        facAdmin.addActionListener(e -> {
            CardLayout cl = (CardLayout) UserCards.getLayout();
            cl.show(UserCards, "Faculty Admin");
        });

        return UserSection;


    }

    private JPanel UserPanel(String role) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel UserLabel = new JLabel(role);
        UserLabel.setForeground(new Color(40, 130, 250));
        UserLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(UserLabel, BorderLayout.NORTH);

        String[] columns = {"User ID", "Password", "Name"};
        java.util.List<String[]> dataList = new java.util.ArrayList<>();

        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader("Dataset/user.csv"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String id = parts[0].trim().toLowerCase();
                    if (role.equals("Student")){
                            if (id.startsWith("tp"))
                                dataList.add(parts);
                    }else if (role.equals("Supervisor")){
                            if (id.startsWith("s") && !id.startsWith("sa"))
                                dataList.add(parts);
                    }else if (role.equals("System Admin")){
                            if (id.startsWith("sa"))
                                dataList.add(parts);
                    }else if (role.equals("Faculty Admin")){
                            if (id.startsWith("fa"))
                                dataList.add(parts);
                    }
                    
                }
            }
        } catch (Exception e) {
            System.err.println("Error when reading  data: " + e.getMessage());
        }

        String[][] data = dataList.toArray(String[][]::new);

        JTable table = new JTable(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setGridColor(new Color(70, 70, 70));
        table.setForeground(Color.WHITE);
        table.setBackground(new Color(25, 25, 25));
        table.setSelectionBackground(new Color(42, 130, 253));
        table.setSelectionForeground(Color.GREEN);
        table.getTableHeader().setBackground(new Color(42, 130, 253));
        table.getTableHeader().setForeground(Color.GREEN);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    JTextField tfUserID, tfPassword, tfName;
                    if (role.equals("Student")){
                            tfUserID = tfStudentUserID;
                            tfPassword = tfStudentPassword;
                            tfName = tfStudentName;
                    }else if (role.equals("Supervisor")){
                            tfUserID = tfSupervisorUserID;
                            tfPassword = tfSupervisorPassword;
                            tfName = tfSupervisorName;
                    }else if (role.equals("System Admin")){
                            tfUserID = tfSystemAdminUserID;
                            tfPassword = tfSystemAdminPassword;
                            tfName = tfSystemAdminName;
                    }else if (role.equals("Faculty Admin")){
                            tfUserID = tfFacultyAdminUserID;
                            tfPassword = tfFacultyAdminPassword;
                            tfName = tfFacultyAdminName;
                    }else{return;}
                    tfUserID.setText((String) table.getValueAt(selectedRow, 0));
                    tfPassword.setText((String) table.getValueAt(selectedRow, 1));
                    tfName.setText((String) table.getValueAt(selectedRow, 2));
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(800, 400));

        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(new DarkScrollBarUI());

        scrollPane.getVerticalScrollBar().setUnitIncrement(5);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(5);

        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(42, 130, 253, 100), 1, true));
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(InputDetails(role), BorderLayout.SOUTH);

        return panel;
    }

    private void CreatebtnFunc(String role, JTextField tfUserID, JTextField tfPassword, JTextField tfName) {
        // blank space at front and back will be delete
        String userID = tfUserID.getText().trim();
        String password = tfPassword.getText().trim();
        String name = tfName.getText().trim();
        
        // see if fields r empty
        if (userID.isEmpty() || password.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please input all text fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        boolean bool = false;
        if (role.equals("Student")){
            bool = userID.toLowerCase().startsWith("tp");
        }else if (role.equals("Supervisor")){
            bool = userID.toLowerCase().startsWith("s") && !userID.toLowerCase().startsWith("sa");
        }else if (role.equals("System Admin")){
            bool = userID.toLowerCase().startsWith("sa");
        }else if (role.equals("Faculty Admin")){
            bool = userID.toLowerCase().startsWith("fa");
        }

        if(!bool)  {
            String expectedPrefix = switch (role) {
                case "Student" -> "TP";
                case "Supervisor" -> "S";
                case "System Admin" -> "SA";
                case "Faculty Admin" -> "FA";
                default -> "";
            };
            JOptionPane.showMessageDialog(this, "The starting characters are wrong for "+ role + ". Please start with " + expectedPrefix, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // input the datas into the user.csv
        try(java.io.FileWriter fw = new java.io.FileWriter("Dataset/user.csv", true)) {
            fw.write(userID +"," +password +"," +name +"\n");
            JOptionPane.showMessageDialog(this, "Created successfully!","Success",JOptionPane.INFORMATION_MESSAGE);
            tfUserID.setText("");
            tfPassword.setText("");
            tfName.setText("");
            reshowUserPanel();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error in creating user: " +e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void EditBtnFunc(JTextField tfUserID, JTextField tfPassword, JTextField tfName) {
        // delete the blank space at fron and back
        String userID = tfUserID.getText().trim();
        String password = tfPassword.getText().trim();
        String name = tfName.getText().trim();
        
        // field empty or not
        if(userID.isEmpty()) {
            JOptionPane.showMessageDialog(this,"Please click on a user to edit.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        //update
        reshowUserCSV(userID, password, name);
    }
    
    private void DelBtnFunc(String userID) {
        // if no user id then will output this
        if (userID.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,"Please click on a user to delete.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        // if got user id, output this
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete: "+userID+"?","Confirm Delete",JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            deleteUserAtCSVfile(userID);
        }
    }
    
    private void reshowUserCSV(String userID, String newPassword, String newName) {

        java.util.List<String> lines = new java.util.ArrayList<>();
        
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader("Dataset/user.csv"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3 && parts[0].trim().equals(userID)) {
                    lines.add(userID + "," + newPassword + "," + newName);
                } else {
                    lines.add(line);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error in reading the file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (java.io.FileWriter fw = new java.io.FileWriter("Dataset/user.csv")) {
            for (String line : lines) {
                fw.write(line + "\n");
            }
            JOptionPane.showMessageDialog(this, "Updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            reshowUserPanel();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error in updating the user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteUserAtCSVfile(String userID) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader("Dataset/user.csv"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3 && !parts[0].trim().equals(userID)) {
                    lines.add(line);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error in reading the file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (java.io.FileWriter fw = new java.io.FileWriter("Dataset/user.csv")) {
            for (String line : lines) {
                fw.write(line + "\n");
            }
            JOptionPane.showMessageDialog(this, "Deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            emptyTF_ForDeletedUser(userID);
            reshowUserPanel();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error in deleting the user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // delete the values inside the three text fields after pressing delete button
    private void emptyTF_ForDeletedUser(String userID) {
        String lowerUserID = userID.toLowerCase();
        if (lowerUserID.startsWith("tp")) {
            tfStudentUserID.setText("");
            tfStudentPassword.setText("");
            tfStudentName.setText("");
        } else if (lowerUserID.startsWith("s") && !lowerUserID.startsWith("sa")) {
            tfSupervisorUserID.setText("");
            tfSupervisorPassword.setText("");
            tfSupervisorName.setText("");
        } else if (lowerUserID.startsWith("sa")) {
            tfSystemAdminUserID.setText("");
            tfSystemAdminPassword.setText("");
            tfSystemAdminName.setText("");
        } else if (lowerUserID.startsWith("fa")) {
            tfFacultyAdminUserID.setText("");
            tfFacultyAdminPassword.setText("");
            tfFacultyAdminName.setText("");
        }
    }
    
    private void reshowUserPanel() {
        SwingUtilities.invokeLater(() -> {
            this.removeAll();
            initComponents();
            this.revalidate();
            this.repaint();
        });
    }

    private void LogoutBtnFunc() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
        SwingUtilities.invokeLater(() -> Main.main(new String[0]));
    }
}