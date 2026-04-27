import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import java.util.*;
import java.util.List;
import java.io.*;
import javax.swing.table.DefaultTableModel;

public class FacultyAdmin extends JPanel {
    private static final Color COLOR_BLUE = new Color(42, 131, 255);
    private static final Color COLOR_BACKGROUND = new Color(0, 0, 0);
    private static final Color COLOR_PANEL = new Color(25, 25, 25);

    private final CardLayout viewLayout = new CardLayout();
    private JTextField tfSearchFilter = new JTextField(20);
    private static DefaultTableModel studentModel, supervisorModel, assignmentModel;
    private static JTable studentTable, supervisorTable, assignmentTable;


    public FacultyAdmin() {
        initializeUI();
    }


    private void initializeUI() {
        setLayout(viewLayout);
        setBackground(COLOR_BACKGROUND);
        setOpaque(true);
        setPreferredSize(new Dimension(1100, 650));

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(COLOR_BACKGROUND);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));
        content.add(createTopBar(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(COLOR_BACKGROUND);
        tabbedPane.setForeground(Color.WHITE);
        
        tabbedPane.addTab("Assign Supervisors", createAssignmentPanel());
        tabbedPane.addTab("View Assignments", createViewAssignmentsPanel());
        tabbedPane.addTab("Generate Reports", createReportsPanel());
        tabbedPane.addTab("Add New Class", createNewClassPanel());

        content.add(tabbedPane, BorderLayout.CENTER);
        this.add(content, "MAIN");
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bar.setBackground(COLOR_BACKGROUND);
        bar.setBorder(new EmptyBorder(0, 0, 12, 0));

        JButton logoutButton = new JButton("Log Out");
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(COLOR_BLUE);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setOpaque(true);
        logoutButton.setBorder(new EmptyBorder(8, 18, 8, 18));
        logoutButton.addActionListener(e -> handleLogout());
        bar.add(logoutButton);
        return bar;
    }

    private JPanel createAssignmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(COLOR_PANEL);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(COLOR_BLUE, 15),
            new EmptyBorder(20, 20, 20, 20)
        ));
        

        List<String[]> userList = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("Dataset/user.csv"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                String[] noPassword = new String[2];
                int pwCounter = 0;
                for (int i = 0; i < parts.length; i++){
                    if (i != 1){
                        noPassword[pwCounter] = parts[i];
                        pwCounter++;
                    }
                }
                userList.add(noPassword);
            }
        } catch (Exception e) {
            System.err.println("Error loading assignment data: " + e.getMessage());
        }


        LinkedList<String[]> studentList = new LinkedList<>();
        for (String[] i : userList){
            for (String j : i){
                if (j.startsWith("tp")){
                    String[] studentData = new String[2];
                    studentData[0] = i[0];
                    studentData[1] = i[1];
                    studentList.add(studentData);
                }     
            }
        }

        
        LinkedList<String[]> supervisorList = new LinkedList<>();
        for (String[] i : userList){
            for (String j : i){
                if (j.startsWith("S") && Character.isDigit(j.charAt(1))){
                    String[] supervisorData = new String[2];
                    supervisorData[0] = i[0];
                    supervisorData[1] = i[1];
                    supervisorList.add(supervisorData);
                }     
            }
        }

        String[][] student = studentList.toArray(String[][]::new);
        String[] studentColumns = {"Student ID", "Name"};
        studentModel = new DefaultTableModel(student, studentColumns);
        studentTable = new JTable(studentModel);
        studentTable.setRowHeight(20);
        studentTable.getTableHeader().setBackground(COLOR_BLUE);
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.setShowGrid(true);
        studentTable.setGridColor(new Color(70, 70, 70));
        studentTable.setForeground(Color.WHITE);
        studentTable.setBackground(COLOR_PANEL);
        studentTable.setSelectionBackground(COLOR_BLUE);
        studentTable.setSelectionForeground(Color.WHITE);
        JScrollPane StudentscrollPane = new JScrollPane(studentTable); 
        StudentscrollPane.setPreferredSize(new Dimension(450, 20));
        StudentscrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BLUE, 1));
        StudentscrollPane.getViewport().setBackground(COLOR_PANEL);
        panel.add(StudentscrollPane, BorderLayout.WEST);

        String[][] supervisor = supervisorList.toArray(String[][]::new);
        String[] supervisorColumns = {"Supervisor ID", "Name"};
        supervisorModel = new DefaultTableModel(supervisor, supervisorColumns);
        supervisorTable = new JTable(supervisorModel);
        supervisorTable.setRowHeight(20);
        supervisorTable.getTableHeader().setBackground(COLOR_BLUE);
        supervisorTable.getTableHeader().setForeground(Color.WHITE);
        supervisorTable.setShowGrid(true);
        supervisorTable.setGridColor(new Color(70, 70, 70));
        supervisorTable.setForeground(Color.WHITE);
        supervisorTable.setBackground(COLOR_PANEL);
        supervisorTable.setSelectionBackground(COLOR_BLUE);
        supervisorTable.setSelectionForeground(Color.WHITE);
        JScrollPane SupervisorScrollPane = new JScrollPane(supervisorTable); 
        SupervisorScrollPane.setPreferredSize(new Dimension(450, 20));
        SupervisorScrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BLUE, 1));
        SupervisorScrollPane.getViewport().setBackground(COLOR_PANEL);
        panel.add(SupervisorScrollPane, BorderLayout.EAST);
        
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);

        JButton assignButton = new JButton("Assign");
        assignButton.setBackground(new Color(40, 167, 69));
        assignButton.setForeground(Color.WHITE);
        assignButton.setFocusPainted(false);
        assignButton.setBorderPainted(false);
        assignButton.addActionListener(e -> handleAssign(panel));

        
        buttonPanel.add(assignButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
 
        return panel;
    }

    

    private JPanel createViewAssignmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(COLOR_BACKGROUND);

        JLabel lblFilter = new JLabel("Filter by:");
        lblFilter.setForeground(Color.WHITE);
        searchPanel.add(lblFilter);

        tfSearchFilter.setBackground(COLOR_PANEL);
        tfSearchFilter.setForeground(Color.WHITE);
        tfSearchFilter.setCaretColor(Color.WHITE);
        tfSearchFilter.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        searchPanel.add(tfSearchFilter);

        JButton filterButton = new JButton("Filter");
        filterButton.setBackground(COLOR_BLUE);
        filterButton.setForeground(Color.WHITE);
        filterButton.setFocusPainted(false);
        filterButton.setBorderPainted(false);
        filterButton.addActionListener(e -> filterResults(tfSearchFilter.getText()));
        searchPanel.add(filterButton);
        filterButton.addActionListener(e -> filterResults(tfSearchFilter.getText()));

        JButton resetButton = new JButton("Reset");
        resetButton.setBackground(COLOR_BLUE);
        resetButton.setForeground(Color.WHITE);
        resetButton.setFocusPainted(false);
        resetButton.setBorderPainted(false);
        resetButton.addActionListener(e -> refreshAssignmentTable());
        searchPanel.add(resetButton);

        panel.add(searchPanel, BorderLayout.NORTH);

        assignmentTable = createAssignmentTable();
        JScrollPane scrollPane = new JScrollPane(assignmentTable);
        scrollPane.setPreferredSize(new Dimension(400, 20));
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BLUE, 1));
        scrollPane.getViewport().setBackground(COLOR_PANEL);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton reassignButton = new JButton("Reassign");
        reassignButton.setBackground(new Color(255, 193, 7));
        reassignButton.setForeground(Color.BLACK);
        reassignButton.setFocusPainted(false);
        reassignButton.setBorderPainted(false);
        reassignButton.addActionListener(e -> handleReassign());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(COLOR_BACKGROUND);
        bottomPanel.add(reassignButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void filterResults(String filterText) {
        String[] assignmentData = new String[assignmentTable.getColumnCount()];
        for (int i = 0; i < assignmentTable.getRowCount(); i++) {
            for (int j = 0; j < assignmentTable.getColumnCount(); j++) {
                assignmentData[j] = assignmentTable.getValueAt(i, j).toString();
            }
            if (!Arrays.asList(assignmentData).contains(filterText)){
                assignmentModel.removeRow(i);
            }
        }
    }

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(COLOR_BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton studentsPerIntakeBtn = new JButton("Students per Intake");
        studentsPerIntakeBtn.setBackground(COLOR_BLUE);
        studentsPerIntakeBtn.setForeground(Color.WHITE);
        studentsPerIntakeBtn.setFocusPainted(false);
        studentsPerIntakeBtn.setBorderPainted(false);
        studentsPerIntakeBtn.setBounds(200,150,300,80);
        studentsPerIntakeBtn.addActionListener(e -> generateStudentsPerIntakeReport());

        JButton studentsPerSupervisorBtn = new JButton("Students per Supervisor");
        studentsPerSupervisorBtn.setBackground(COLOR_BLUE);
        studentsPerSupervisorBtn.setForeground(Color.WHITE);
        studentsPerSupervisorBtn.setFocusPainted(false);
        studentsPerSupervisorBtn.setBorderPainted(false);
        studentsPerSupervisorBtn.setBounds(550,150,300,80);
        studentsPerSupervisorBtn.addActionListener(e -> generateStudentsPerSupervisorReport());

        panel.add(studentsPerIntakeBtn);
        panel.add(studentsPerSupervisorBtn);
        return panel;
    }

    private JPanel createNewClassPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(COLOR_BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel classIDLabel = new JLabel("Class ID:");
        classIDLabel.setForeground(Color.WHITE);
        classIDLabel.setBounds(300, 100, 100, 30);
        panel.add(classIDLabel);

        JTextField classIDField = new JTextField();
        classIDField.setBounds(400, 100, 200, 30);
        panel.add(classIDField);

        JLabel classNameLabel = new JLabel("Class Name:");
        classNameLabel.setForeground(Color.WHITE);
        classNameLabel.setBounds(300, 150, 100, 30);
        panel.add(classNameLabel);

        JTextField classNameField = new JTextField();
        classNameField.setBounds(400, 150, 200, 30);
        panel.add(classNameField);

        JButton addClassButton = new JButton("Add Class");
        addClassButton.setBackground(COLOR_BLUE);
        addClassButton.setForeground(Color.WHITE);
        addClassButton.setFocusPainted(false);
        addClassButton.setBorderPainted(false);
        addClassButton.setBounds(400, 200, 200, 40);
        addClassButton.addActionListener(e -> addNewClass(classIDField.getText(), classNameField.getText()));

        panel.add(addClassButton);
        return panel;
    }

    private void addNewClass(String classID, String className) {
        if (classID.isEmpty() || className.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String classPath = "Dataset/classname.csv";
        try (FileWriter fw = new FileWriter(classPath, true)) {
            fw.write(classID + "," + className + "\n");
            JOptionPane.showMessageDialog(this, "Class added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing to class file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JTable createAssignmentTable() {
        String[] columns = {"Student ID", "Student Name", "Supervisor ID", "Supervisor Name", "Intake", "Class ID"};
        List<String[]> dataList = loadAssignmentData();
        String[][] data = dataList.toArray(String[][]::new);

        assignmentModel = new DefaultTableModel(data, columns);
        assignmentTable = new JTable(assignmentModel);

        assignmentTable.setRowHeight(28);
        assignmentTable.setShowGrid(true);
        assignmentTable.setGridColor(new Color(70, 70, 70));
        assignmentTable.setForeground(Color.WHITE);
        assignmentTable.setBackground(COLOR_PANEL);
        assignmentTable.setSelectionBackground(COLOR_BLUE);
        assignmentTable.setSelectionForeground(Color.WHITE);
        assignmentTable.getTableHeader().setBackground(COLOR_BLUE);
        assignmentTable.getTableHeader().setForeground(Color.WHITE);
        assignmentTable.getTableHeader().setReorderingAllowed(false);

        return assignmentTable;
    }

    private List<String[]> loadAssignmentData() {
        List<String[]> assignmentList = new ArrayList<>();
        Map<String, String> users = loadUsers();
        Map<String, String> intakeData = loadIntakeData();

        try (BufferedReader br = new BufferedReader(new FileReader("Dataset/assignment.csv"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String studentId = parts[0].trim();
                    String supervisorId = parts[1].trim();
                    String classId = parts[2].trim();

                    String studentName = users.getOrDefault(studentId, "Unknown");
                    String supervisorName = users.getOrDefault(supervisorId, "Unknown");
                    String intakeProgram = intakeData.getOrDefault(classId, "Unknown,Unknown");
                    String[] intakeProgramParts = intakeProgram.split(",");
                    String intake = intakeProgramParts[0];

                    String[] assignmentData = {
                        studentId,
                        studentName,
                        supervisorId,
                        supervisorName,
                        intake,
                        classId
                    };
                    assignmentList.add(assignmentData);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading assignment data: " + e.getMessage());
        }
        return assignmentList;
    }

    private Map<String, String> loadUsers() {
        Map<String, String> users = new HashMap<>();
        String userPath = System.getProperty("user.dir") + "/Dataset/user.csv";
        try (BufferedReader br = new BufferedReader(new FileReader(userPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    String userId = parts[0].trim();
                    String userName = parts[2].trim();
                    users.put(userId, userName);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        return users;
    }

    private Map<String, String> loadIntakeData() {
        Map<String, String> intakeData = new HashMap<>();
        String intakePath = System.getProperty("user.dir") + "/Dataset/intake.csv";
        try (BufferedReader br = new BufferedReader(new FileReader(intakePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String classId = parts[0].trim();
                    String intake = parts[1].trim();
                    String program = parts[2].trim();
                    intakeData.put(classId, intake + "," + program);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading intake data: " + e.getMessage());
        }
        return intakeData;
    }

    private void handleAssign(JPanel panel) {
        List<String[]> assignmentList = new ArrayList<>();
        String[] assignmentData = new String[3];

        if (studentTable.getSelectedRow() == -1 || supervisorTable.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Please select both a student and a supervisor.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (studentTable.getSelectedRow() != -1)
            assignmentData[0] = studentTable.getValueAt(studentTable.getSelectedRow(), 0).toString();
        if (supervisorTable.getSelectedRow() != -1)
            assignmentData[1] = supervisorTable.getValueAt(supervisorTable.getSelectedRow(), 0).toString();
        
        
        JFrame classFrame = new JFrame("Choose Class");
        classFrame.getContentPane().setBackground(COLOR_BACKGROUND);
        classFrame.setLayout(null);
        classFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        classFrame.setSize(350, 200);
        classFrame.setLocationRelativeTo(this);

        

        JLabel label = new JLabel("Choose Class: ");
        label.setForeground(Color.WHITE);
        label.setBounds(10, 10, 120 ,30);

        String[] options = loadClassIDs();
        JComboBox<String> classCB = new JComboBox<>(options);
        classCB.setBounds(150, 10, 100, 30);
        classCB.setBackground(COLOR_PANEL);
        classCB.setForeground(Color.WHITE);

        JButton assignButton = new JButton("Assign");
        assignButton.setBackground(new Color(40, 167, 69)); 
        assignButton.setForeground(Color.WHITE);
        assignButton.setBounds(80, 50, 100, 30);

        assignButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedClass = (String) classCB.getSelectedItem();
                assignmentData[2] = selectedClass;

                try {
                    String classPath = "Dataset/assignment.csv";
                    try (FileWriter fw = new FileWriter(classPath, true)) {
                        fw.write(assignmentData[0] + "," + assignmentData[1] + "," + assignmentData[2] + "\n");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(classFrame, "Error writing to assignment file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    classFrame.dispose();
                    refreshAssignmentTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(classFrame, "Error creating assignment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } 
            }
        });
    
        classFrame.add(label);
        classFrame.add(classCB);
        classFrame.add(assignButton);
        classFrame.setVisible(true);
    }

    private String[] loadClassIDs() {
        Set<String> classIds = new HashSet<>();
        String classPath = System.getProperty("user.dir") + "/Dataset/classname.csv";
        try (BufferedReader br = new BufferedReader(new FileReader(classPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 1) {
                    String classId = parts[0].trim();
                    classIds.add(classId);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading class IDs: " + e.getMessage());
        }
        return classIds.toArray(new String[0]);
    }

    private void handleReassign() {
        if (assignmentTable.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "No assignment selected.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String selectedClassId = assignmentTable.getValueAt(assignmentTable.getSelectedRow(), 5).toString();

        
        JFrame supervisorFrame = new JFrame("Reassign Supervisor");
        supervisorFrame.getContentPane().setBackground(COLOR_BACKGROUND);
        supervisorFrame.setLayout(null);
        supervisorFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        supervisorFrame.setSize(350, 200);
        supervisorFrame.setLocationRelativeTo(this);

        JLabel label = new JLabel("New Supervisor ID: ");
        label.setForeground(Color.WHITE);
        label.setBounds(10, 10, 120 ,30);

        JComboBox<String> supervisorCB = new JComboBox<>();
        supervisorCB.setBounds(150, 10, 150, 30);
        supervisorCB.setBackground(COLOR_PANEL);
        supervisorCB.setForeground(Color.WHITE);

        loadSupervisors(supervisorCB);
        supervisorFrame.add(supervisorCB);

        JButton reassignBtn = new JButton("Reassign");
        reassignBtn.setBackground(new Color(40, 167, 69));
        reassignBtn.setForeground(Color.WHITE);
        reassignBtn.setBounds(100, 50, 100, 30);

        reassignBtn.addActionListener(e -> {
            String newSupervisorId = (String) supervisorCB.getSelectedItem();
            try {
                updateClassSupervisor(selectedClassId, newSupervisorId);
                supervisorFrame.dispose();
                refreshAssignmentTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(supervisorFrame, "Error reassigning supervisor: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        supervisorFrame.add(label);
        supervisorFrame.add(reassignBtn);
        supervisorFrame.setVisible(true);
    }

    private void loadSupervisors(JComboBox<String> supervisorCB) {
        String userPath = System.getProperty("user.dir") + "/Dataset/user.csv";
        try (BufferedReader br = new BufferedReader(new FileReader(userPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 1) {
                    String userId = parts[0].trim();
                    if (userId.startsWith("S") && Character.isDigit(userId.charAt(1))) {
                        supervisorCB.addItem(userId);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading supervisors: " + e.getMessage());
        }
    }
    

    private void updateClassSupervisor(String classId, String newSupervisorId) throws IOException {
        String assignmentPath = System.getProperty("user.dir") + "/Dataset/assignment.csv";
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(assignmentPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[2].trim().equals(classId)) {
                    parts[1] = newSupervisorId;
                    line = String.join(",", parts);
                }
                lines.add(line);
            }
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(assignmentPath))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        }

    }

    private boolean userExists(String userId) {
        String userPath = System.getProperty("user.dir") + "/Dataset/user.csv";
        try (BufferedReader br = new BufferedReader(new FileReader(userPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 1 && parts[0].trim().equals(userId)) {
                    return true;
                }
            }
        } catch (Exception e) {
            System.err.println("Error checking user existence: " + e.getMessage());
        }
        return false;
    }

    private void refreshAssignmentTable() {
        SwingUtilities.invokeLater(() -> {
            this.removeAll();
            initializeUI();
            this.revalidate();
            this.repaint();
        });
    }

    private void generateStudentsPerIntakeReport() {
        Map<String, Integer> intakeCount = new HashMap<>();
        String intakePath = System.getProperty("user.dir") + "/Dataset/intake.csv";
        
        try (BufferedReader br = new BufferedReader(new FileReader(intakePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    String program = parts[1].trim();
                    intakeCount.put(program, intakeCount.getOrDefault(program, 0) + 1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error generating intake report: " + e.getMessage());
        }

        StringBuilder report = new StringBuilder("===================================\n" +
                                                 "    STUDENTS PER INTAKE REPORT\n" +
                                                 "===================================\n\n");
        for (Map.Entry<String, Integer> i : intakeCount.entrySet()) {
            report.append(String.format("%-20s: %d students\n", i.getKey(), i.getValue()));
        }

        showReport(report.toString());
    }

    private void generateStudentsPerSupervisorReport() {
        Map<String, Integer> supervisorCount = new HashMap<>();
        Map<String, String> users = loadUsers();
        
        String classPath = System.getProperty("user.dir") + "/Dataset/assignment.csv";        
        try (BufferedReader br = new BufferedReader(new FileReader(classPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String supervisorId = parts[1].trim();
                    supervisorCount.put(supervisorId, supervisorCount.getOrDefault(supervisorId, 0) + 1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error generating supervisor report: " + e.getMessage());
        }

        StringBuilder report = new StringBuilder("===================================================\n" +
                                                 "           STUDENTS PER SUPERVISOR REPORT\n" +
                                                 "===================================================\n\n");     
        for (Map.Entry<String, Integer> i : supervisorCount.entrySet()) {
            String supervisorName = users.getOrDefault(i.getKey(), "Unknown");
            report.append(String.format("%-15s %-20s: %d students\n", i.getKey(), supervisorName, i.getValue()));
        }
        showReport(report.toString());
    }

    private void showReport(String reportText) {
        JFrame reportFrame = new JFrame("Report");
        reportFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        reportFrame.setSize(500, 400);
        reportFrame.setLocationRelativeTo(this);

        JTextArea textArea = new JTextArea(reportText);
        textArea.setBackground(COLOR_PANEL);
        textArea.setForeground(Color.WHITE);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        textArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(textArea);
        reportFrame.add(scrollPane);
        reportFrame.setVisible(true);
    }

    private void handleLogout() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
        SwingUtilities.invokeLater(() -> Main.main(new String[0]));
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Faculty Admin");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new FacultyAdmin());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}