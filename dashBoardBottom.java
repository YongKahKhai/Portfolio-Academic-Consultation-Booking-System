import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class dashBoardBottom extends JScrollPane implements ActionListener {
    String TpNumber;

    JButton today;
    JButton upcoming;
    JButton pending;
    JPanel scheduleCards;

    JPanel todaySchedule;
    JPanel TSchedule;
    JPanel USchedule;

    //access schedule file
    private String meetingSchedule = "Dataset/meetingSchedule.csv";
    private BufferedReader Reader = null;
    JPanel dashBoardStructure;

    public dashBoardBottom(String TpNumber){
        this.TpNumber = TpNumber;
        setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        setOpaque(false);
        getViewport().setOpaque(false);
        dashBoardStructure = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                int width = 0;
                int height = 0;

                // Sum up the preferred sizes of all child components
                for (Component c : getComponents()) {
                    Dimension d = c.getPreferredSize();
                    width = Math.max(width, d.width);
                    height += d.height + 20; // add some spacing
                }

                return new Dimension(width, height);
            }
        };
        dashBoardStructure.setOpaque(false);
        dashBoardStructure.setLayout(new BoxLayout(dashBoardStructure,BoxLayout.Y_AXIS));
        dashBoardStructure.revalidate();
        dashBoardStructure.repaint();

        this.setViewportView(dashBoardStructure);
        this.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        JScrollBar vbar = getVerticalScrollBar();
        vbar.setPreferredSize(new Dimension(20, Integer.MAX_VALUE));

        RoundedPanel todayScheduleBackground = new RoundedPanel(50,new Color(25,25,25)) {
            @Override
            public Dimension getPreferredSize() {
                // ask super for its natural size first
                Dimension d = super.getPreferredSize();
                d.width = 500;              // fixed width
                // d.height stays whatever the content wants
                return d;
            }
        };
        todayScheduleBackground.setMaximumSize(
                new Dimension(500, todayScheduleBackground.getPreferredSize().height)
        );

        dashBoardStructure.add(todayScheduleBackground);

        todaySchedule = new JPanel(){
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width = 500;   // fixed width
                return d;        // calculated height
            }
        };
        todaySchedule.setLayout(new BoxLayout(todaySchedule, BoxLayout.PAGE_AXIS));
        todaySchedule.setOpaque(false);
        todayScheduleBackground.add(todaySchedule);

        int lockedHeight = 30; // your desired height

        //adding title
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, lockedHeight));

        JLabel scheduleTitle = new JLabel("Schedule");
        scheduleTitle.setHorizontalAlignment(SwingConstants.LEFT);
        scheduleTitle.setForeground(new Color(42, 130, 253));
        scheduleTitle.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));


        titlePanel.add(scheduleTitle, BorderLayout.WEST);
        todaySchedule.add(titlePanel);


        //adding buttons for today and upcoming
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setPreferredSize(new Dimension(
                todaySchedule.getPreferredSize().width, lockedHeight));
        buttonPanel.setMinimumSize(new Dimension(0, lockedHeight));
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, lockedHeight));
        buttonPanel.setLayout(new GridLayout(1, 2));
        todaySchedule.add(buttonPanel,1);

        today = new JButton("Today");
        today.setOpaque(false);
        today.setBackground(new Color(0,0,0,0));
        today.setForeground(new Color(163, 163, 163));
        today.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        today.addActionListener(this);
        buttonPanel.add(today);


        upcoming = new JButton("Upcoming");
        upcoming.setOpaque(false);
        upcoming.setBackground(new Color(0,0,0,0));
        upcoming.setForeground(new Color(163, 163, 163));
        upcoming.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        upcoming.addActionListener(this);
        buttonPanel.add(upcoming);

        pending = new JButton("Pending/Cancel");
        pending.setOpaque(false);
        pending.setBackground(new Color(0,0,0,0));
        pending.setForeground(new Color(163, 163, 163));
        pending.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        pending.addActionListener(this);
        buttonPanel.add(pending);

        //dividing today's schedule and upcoming schedule
        String line = "";

        DateTimeFormatter format = DateTimeFormatter.ofPattern("d/M/yyyy");
        List<String[]> upcomingList = new ArrayList<>(); 
        List<String[]> todayList = new ArrayList<>();
        List<String[]> pendingList = new ArrayList<>();
        try{
            Reader = new BufferedReader(new FileReader(meetingSchedule));

            while((line = Reader.readLine())!= null){
                line = line.trim(); // remove spaces
                if (line.isEmpty()) {
                    continue; // skip blank lines
                }
                String [] row = line.split(",");
                //checking user
                if(row[7].equals(TpNumber.trim())){
                    //chhecking time
                    if(LocalDate.parse(row[0], format).equals(LocalDate.now()) && row[8].equals("Approved")){
                        //place everything inside of today array
                        todayList.add(row);
                    }
                    else if (LocalDate.parse(row[0], format).isAfter(LocalDate.now()) && row[8].equals("Approved")){
                        //place everything that comes after into upcoming
                        upcomingList.add(row);
                    }
                    else if ((LocalDate.parse(row[0], format).isAfter(LocalDate.now()) || LocalDate.parse(row[0], format).equals(LocalDate.now())) && !row[8].equals("Approved")){
                        pendingList.add(row);
                    }
                }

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




        //today panel
        TSchedule = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                // Compute preferred height dynamically
                int height = 0;
                for (Component c : getComponents()) {
                    Dimension d = c.getPreferredSize();
                    height += d.height + 20; // add spacing
                }
                return new Dimension(500, height);
            }
        };
        TSchedule.setLayout(new BoxLayout(TSchedule, BoxLayout.Y_AXIS));
        TSchedule.setOpaque(false);

        // Loop through each array in todayList
        for (String[] arr : todayList) {
            RoundedPanel todayPanelBackground = new RoundedPanel(50,new Color(25,25,25));
            todayPanelBackground.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
            TSchedule.add(todayPanelBackground);
            JPanel todayPanel = new JPanel();
            todayPanel.setOpaque(false);
            todayPanel.setLayout(new GridLayout(4,1));
            todayPanel.setBorder(new EmptyBorder(0,0,0,270));
            todayPanelBackground.add(todayPanel);


            JLabel topicLabel = new JLabel(arr[5]);
            topicLabel.setHorizontalAlignment(SwingConstants.LEFT);
            topicLabel.setForeground(new Color(214, 72, 87));
            todayPanel.add(topicLabel);

            JLabel timeLabel = new JLabel(arr[3] + " - " +arr[4]);
            timeLabel.setHorizontalAlignment(SwingConstants.LEFT);
            timeLabel.setForeground(new Color(119, 119, 119));
            todayPanel.add(timeLabel);

            JLabel locationLabel = new JLabel(arr[2]);
            locationLabel.setHorizontalAlignment(SwingConstants.LEFT);
            locationLabel.setForeground(new Color(42, 131, 255));
            todayPanel.add(locationLabel);

            JLabel teacherLabel = new JLabel(arr[1]);
            teacherLabel.setHorizontalAlignment(SwingConstants.LEFT);
            teacherLabel.setForeground(new Color(42, 131, 255));
            todayPanel.add(teacherLabel);
        }

        //make today panel default when opened
        todaySchedule.add(TSchedule,2);

        //Upcoming panel
        USchedule = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                // Compute preferred height dynamically
                int height = 0;
                for (Component c : getComponents()) {
                    Dimension d = c.getPreferredSize();
                    height += d.height + 20; // add spacing
                }
                return new Dimension(500, height);
            }
        };
        USchedule.setLayout(new BoxLayout(USchedule, BoxLayout.Y_AXIS));
        USchedule.setOpaque(false);

        // Loop through each array in todayList
        for (String[] Uarr : upcomingList) {
            RoundedPanel upcomingPanelBackground = new RoundedPanel(50,new Color(25,25,25));
            USchedule.add(upcomingPanelBackground);
            JPanel upcomingPanel = new JPanel();
            upcomingPanel.setOpaque(false);
            upcomingPanel.setLayout(new GridLayout(4, 1));
            upcomingPanel.setBorder(new EmptyBorder(0,0,0,270));
            upcomingPanelBackground.add(upcomingPanel);

            JLabel topicLabel = new JLabel(Uarr[5]);
            topicLabel.setHorizontalAlignment(SwingConstants.LEFT);
            topicLabel.setForeground(new Color(214, 72, 87));
            upcomingPanel.add(topicLabel);

            JLabel timeLabel = new JLabel(Uarr[3] + " - " + Uarr[4]);
            timeLabel.setHorizontalAlignment(SwingConstants.LEFT);
            timeLabel.setForeground(new Color(119, 119, 119));
            upcomingPanel.add(timeLabel);

            JLabel locationLabel = new JLabel(Uarr[2]);
            locationLabel.setHorizontalAlignment(SwingConstants.LEFT);
            locationLabel.setForeground(new Color(42, 131, 255));
            upcomingPanel.add(locationLabel);

            JLabel teacherLabel = new JLabel(Uarr[1]);
            teacherLabel.setHorizontalAlignment(SwingConstants.LEFT);
            teacherLabel.setForeground(new Color(42, 131, 255));
            upcomingPanel.add(teacherLabel);
        }

        // pending/decline Schedule Panel
        JPanel PSchedule = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                int height = 0;
                for (Component c : getComponents()) {
                    height += c.getPreferredSize().height + 20;
                }
                return new Dimension(500, height);
            }
        };
        PSchedule.setLayout(new BoxLayout(PSchedule, BoxLayout.Y_AXIS));
        PSchedule.setOpaque(false);

        for (String[] pendingArr : pendingList) {
            RoundedPanel pendingPanelBackground = new RoundedPanel(50,new Color(25,25,25));
            pendingPanelBackground.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
            PSchedule.add(pendingPanelBackground);
            pendingPanelBackground.setLayout(new BorderLayout());
            JPanel PendingPanel = new JPanel();
            PendingPanel.setOpaque(false);
            PendingPanel.setLayout(new GridLayout(3,1));
            PendingPanel.setBorder(new EmptyBorder(0,30,0,0));
            pendingPanelBackground.add(PendingPanel, BorderLayout.WEST);

            JLabel pendingTopicLabel = new JLabel(pendingArr[5]);
            pendingTopicLabel.setHorizontalAlignment(SwingConstants.LEFT);
            pendingTopicLabel.setForeground(new Color(214, 72, 87));
            PendingPanel.add(pendingTopicLabel);

            JLabel pendingtimeLabel = new JLabel(pendingArr[3] + " - " +pendingArr[4]);
            pendingtimeLabel.setHorizontalAlignment(SwingConstants.LEFT);
            pendingtimeLabel.setForeground(new Color(119, 119, 119));
            PendingPanel.add(pendingtimeLabel);

            JLabel pendingStatus = new JLabel(pendingArr[8]);
            pendingStatus.setHorizontalAlignment(SwingConstants.LEFT);
            pendingStatus.setBorder(new EmptyBorder(0,0,0,20));
            if(pendingArr[8].equals("cancel")){
                pendingStatus.setForeground(new Color(214, 72, 87));
            }else{
                pendingStatus.setForeground(new Color(255, 165, 0));
            }

            pendingPanelBackground.add(pendingStatus, BorderLayout.EAST);

            JLabel pendingteacherLabel = new JLabel(pendingArr[1]);
            pendingteacherLabel.setHorizontalAlignment(SwingConstants.LEFT);
            pendingteacherLabel.setForeground(new Color(42, 131, 255));
            PendingPanel.add(pendingteacherLabel);
        }

        //card layout
        scheduleCards = new JPanel(new CardLayout()) {
            @Override
            public Dimension getPreferredSize() {
                // use the preferred size of the currently visible schedule
                for (Component comp : getComponents()) {
                    if (comp.isVisible()) {
                        return comp.getPreferredSize();
                    }
                }
                return super.getPreferredSize();
            }
        };
        scheduleCards.add(TSchedule, "Today");
        scheduleCards.add(USchedule, "Upcoming");
        scheduleCards.add(PSchedule, "Pending/Cancel");
        scheduleCards.setOpaque(false);
        todaySchedule.add(scheduleCards,2);

        //adding a making appointment section
        AppointmentSection Appointment = new AppointmentSection(TpNumber);

        Appointment.setPreferredSize(new Dimension(500, Appointment.getPreferredSize().height));
        Appointment.setMaximumSize(new Dimension(500, Short.MAX_VALUE));

        dashBoardStructure.add(Box.createVerticalStrut(20)); //change the distance between schedule and appointment
        dashBoardStructure.add(Appointment);


    }

    @Override
    public void actionPerformed(ActionEvent e) {
        CardLayout cl = (CardLayout)(scheduleCards.getLayout());

        if (e.getSource() == today) {
            cl.show(scheduleCards, "Today");
        } else if (e.getSource() == upcoming) {
            cl.show(scheduleCards, "Upcoming");
        } else if (e.getSource() == pending) {
            cl.show(scheduleCards, "Pending/Cancel");
        }

        SwingUtilities.invokeLater(() -> {
            scheduleCards.revalidate();
            scheduleCards.repaint();
            getViewport().revalidate();
            getViewport().repaint();
            dashBoardStructure.revalidate();
            dashBoardStructure.repaint();
        });
        }

    }


