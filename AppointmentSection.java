import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppointmentSection extends JPanel {
    String TpNumber;
    public AppointmentSection(String TpNumber) {
        this.TpNumber = TpNumber;
        setLayout(new BorderLayout());
        setOpaque(false);


        RoundedPanel appointmentRoundPanel = new RoundedPanel(50, new Color(25,25,25));
        appointmentRoundPanel.setOpaque(false);
        add(appointmentRoundPanel, BorderLayout.CENTER);

        JPanel appointmentPanel = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width = 500; // fixed width
                return d;
            }
        };
        appointmentPanel.setLayout(new BoxLayout(appointmentPanel, BoxLayout.PAGE_AXIS));
        appointmentPanel.setOpaque(false);
        appointmentRoundPanel.add(appointmentPanel);

        // making the title
        int lockedHeight = 30;

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, lockedHeight));

        JLabel scheduleTitle = new JLabel("Appointment");
        scheduleTitle.setHorizontalAlignment(SwingConstants.LEFT);
        scheduleTitle.setForeground(new Color(42, 130, 253));
        scheduleTitle.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        titlePanel.add(scheduleTitle, BorderLayout.WEST);
        appointmentPanel.add(titlePanel);

        //adding supervisor panel
        JPanel supervisorPanel = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                int height = 0;
                for (Component c : getComponents()) {
                    Dimension d = c.getPreferredSize();
                    height += d.height + 20; // add spacing
                }
                return new Dimension(500, height);
            }
        };
        supervisorPanel.setLayout(new BoxLayout(supervisorPanel, BoxLayout.Y_AXIS));
        supervisorPanel.setOpaque(false);
        appointmentPanel.add(supervisorPanel);

        //connect all the files together to display supervisor name and class
        List<String> classes = new ArrayList<>();
        List<String> supervisorIDs = new ArrayList<>();
        Map<String, String> classNamesById = new HashMap<>();
        Map<String, String> supervisorNamesById = new HashMap<>();
        

        // STEP 1: Get all class IDs for this student
        try (BufferedReader Readassignment = new BufferedReader(new FileReader("Dataset/assignment.csv"))) {
            String assignmentLines;
            while ((assignmentLines = Readassignment.readLine()) != null) {
                String[] assignmentRow = assignmentLines.split(",");
                if (assignmentRow[0].trim().equalsIgnoreCase(TpNumber.trim())) {
                    classes.add(assignmentRow[2].trim()); // add classID (e.g., C001)
                    supervisorIDs.add(assignmentRow[1].trim()); // add supervisor ID (e.g., S001)
                }
            }
        } catch (Exception e) {
            System.out.println("class has a problem: " + e.getMessage());
        }


        // STEP 2: Get supervisor IDs for those classes
        try (BufferedReader ReadClass = new BufferedReader(new FileReader("Dataset/classname.csv"))) {
            String ClassLines;
            while ((ClassLines = ReadClass.readLine()) != null) {
                String[] ClassRow = ClassLines.split(",");
                if (ClassRow.length >= 2) {
                    classNamesById.put(ClassRow[0].trim(), ClassRow[1].trim()); // map class ID to class name
                }
            }
        } catch (Exception e) {
            System.out.println("class has a problem: " + e.getMessage());
        }


        // STEP 3: Get supervisor names using those IDs
        try (BufferedReader ReadSupervisor = new BufferedReader(new FileReader("Dataset/user.csv"))) {
            String SupervisorLines;
            while ((SupervisorLines = ReadSupervisor.readLine()) != null) {
                String[] SupervisorRow = SupervisorLines.split(",");
                if (SupervisorRow.length >= 3) {
                    supervisorNamesById.put(SupervisorRow[0].trim(), SupervisorRow[2].trim()); // map supervisor ID to name
                }
            }
        } catch (Exception e) {
            System.out.println("supervisor has a problem: " + e.getMessage());
        }


        // STEP 4: Display result
        for (int i = 0; i < classes.size(); i++) {
            RoundedPanel SchedulePanelBackground = new RoundedPanel(50,new Color(25,25,25));
            SchedulePanelBackground.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
            supervisorPanel.add(SchedulePanelBackground);

            JPanel schedulePanel = new JPanel();
            schedulePanel.setOpaque(false);
            schedulePanel.setLayout(new GridLayout(1,2,120,20));
            schedulePanel.setBorder(new EmptyBorder(20,0,0,0));
            SchedulePanelBackground.add(schedulePanel);

            JPanel WordPanel = new JPanel();
            WordPanel.setLayout(new GridLayout(2,1));
            String supervisorId = supervisorIDs.get(i);
            String classId = classes.get(i);
            String supervisorName = supervisorNamesById.getOrDefault(supervisorId, "Unavailable supervisor");
            String className = classNamesById.getOrDefault(classId, "Unavailable class");

            JLabel supervisorNameLabel = new JLabel(supervisorName);
            supervisorNameLabel.setForeground(new Color(255,255,255));
            WordPanel.setOpaque(false);
            WordPanel.add(supervisorNameLabel);

            JLabel ClassLabel =new JLabel(className);
            ClassLabel.setForeground(new Color(119, 119, 119));
            ClassLabel.setOpaque(false);
            WordPanel.add(ClassLabel);
            schedulePanel.add(WordPanel);

            //adding a button
            RoundedPanel ScheduleButtonPanel = new RoundedPanel(50,new Color(42, 130, 253));
            JButton ScheduleButton = new JButton("Schedule appointment");
            ScheduleButton.setOpaque(false);
            ScheduleButton.setForeground(Color.WHITE);
            ScheduleButton.setBackground(new Color(0,0,0,0));
            ScheduleButton.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));

            ScheduleButtonPanel.add(ScheduleButton);
            schedulePanel.add(ScheduleButtonPanel);
            int index = i; // make a final copy for use in lambda
            ScheduleButton.addActionListener(e -> {
                Booking bookingWindow = new Booking(supervisorIDs.get(index),TpNumber);
            });
        }


    }
}
