import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Booking {
    private JFrame bookingFrame;
    private JLabel currentMonthLabel;
    private JPanel monthDaysPanel;
    private YearMonth currentYearMonth;
    List<String> AppointmentAvailability;
    List<String> AppointmentBooked;

    private JPanel detailsPanel;
    private JLabel detailsLabel;
    private JPanel timeDetails;
    private JPanel TimeAndPlace;
    private JLabel Time;

    private String supervisorID;
    private String studentID;
    Map<String, List<String>> dateToTimes;
    private static final DateTimeFormatter STANDARD_DATE_FORMAT = DateTimeFormatter.ofPattern("d/M/yyyy");

    public Booking(String supervisorID, String studentID) {
        this.studentID = studentID;
        this.supervisorID = supervisorID;

        // Frame setup
        bookingFrame = new JFrame("Appointment Booking");
        bookingFrame.setSize(500, 600);
        bookingFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        bookingFrame.getContentPane().setBackground(Color.BLACK);
        bookingFrame.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        AppointmentAvailability = new ArrayList<>();
        AppointmentBooked = new ArrayList<>();
        dateToTimes = new HashMap<>();

        // Calendar background
        RoundedPanel borderBackground = new RoundedPanel(40, new Color(163, 163, 163));
        borderBackground.setLayout(new BorderLayout());
        borderBackground.setPreferredSize(new Dimension(450, 400));
        borderBackground.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        //make the border look nicer
        RoundedPanel calendarBackground = new RoundedPanel(40, new Color(0, 0, 0));
        calendarBackground.setLayout(new BorderLayout());
        calendarBackground.setPreferredSize(new Dimension(450, 400));
        calendarBackground.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        borderBackground.add(calendarBackground);

        // Month navigation panel
        JPanel monthPanel = new JPanel();
        monthPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        monthPanel.setOpaque(false);
        monthPanel.setBackground(new Color(0, 0, 0, 0));

        JButton previousMonth = new JButton("<");
        previousMonth.setOpaque(false);
        previousMonth.setForeground(Color.WHITE);
        previousMonth.setBackground(new Color(0, 0, 0, 0));
        previousMonth.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JButton nextMonth = new JButton(">");
        nextMonth.setOpaque(false);
        nextMonth.setForeground(Color.WHITE);
        nextMonth.setBackground(new Color(0, 0, 0, 0));
        nextMonth.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        currentMonthLabel = new JLabel();
        currentMonthLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        currentMonthLabel.setOpaque(false);
        currentMonthLabel.setForeground(Color.WHITE);
        currentMonthLabel.setBackground(new Color(0, 0, 0, 0));

        monthPanel.add(previousMonth);
        monthPanel.add(currentMonthLabel);
        monthPanel.add(nextMonth);

        // Days panel
        monthDaysPanel = new JPanel();
        monthDaysPanel.setLayout(new GridLayout(0, 7, 5, 5)); // 7 columns (days of week)
        monthDaysPanel.setOpaque(false);

        // Add panels to background
        calendarBackground.add(monthPanel, BorderLayout.NORTH);
        calendarBackground.add(monthDaysPanel, BorderLayout.CENTER);

        bookingFrame.add(borderBackground);
        bookingFrame.setVisible(true);

        try (BufferedReader AppointmentReader = new BufferedReader(new FileReader("Dataset/availableslot.csv"))) {
            String line;
            while ((line = AppointmentReader.readLine()) != null) {
                String[] row = line.split(",");
                if (row.length < 3) {
                    continue;
                }

                String supervisor = row[0].trim();
                if (!supervisor.equals(supervisorID)) {
                    continue;
                }

                String normalizedDate = normalizeDate(row[2]);
                if (normalizedDate.isEmpty()) {
                    continue;
                }

                String status = row.length >= 5 ? row[4].trim() : "";
                String time = row.length >= 4 ? row[3].trim() : "";

                if (!status.equalsIgnoreCase("Approved")) {
                    AppointmentAvailability.add(normalizedDate);
                    if (!time.isEmpty()) {
                        dateToTimes.computeIfAbsent(normalizedDate, k -> new ArrayList<>()).add(time);
                    }
                } else {
                    AppointmentBooked.add(normalizedDate);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Initialize current month
        currentYearMonth = YearMonth.now();
        updateCalendar();

        // Button actions
        previousMonth.addActionListener(e -> {
            currentYearMonth = currentYearMonth.minusMonths(1);
            updateCalendar();
        });

        nextMonth.addActionListener(e -> {
            currentYearMonth = currentYearMonth.plusMonths(1);
            updateCalendar();
        });

        // Details panel (initially hidden)
        detailsPanel = new JPanel();
        detailsPanel.setBackground(new Color(30, 30, 30));
        detailsPanel.setPreferredSize(new Dimension(450, 200));
        detailsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        detailsLabel = new JLabel();
        detailsLabel.setForeground(Color.WHITE);
        detailsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        timeDetails = new JPanel();
        timeDetails.setLayout(new BorderLayout());
        timeDetails.setPreferredSize(new Dimension(450, 80));
        timeDetails.setOpaque(false);

        TimeAndPlace = new JPanel();
        TimeAndPlace.setLayout(new BoxLayout(TimeAndPlace, BoxLayout.Y_AXIS));
        TimeAndPlace.setOpaque(false);

        Time = new JLabel();
        Time.setForeground(Color.WHITE);

        TimeAndPlace.add(Time);
        timeDetails.add(TimeAndPlace, BorderLayout.WEST);

        //adding the button to book


        detailsPanel.add(detailsLabel);
        detailsPanel.add(timeDetails);
        detailsPanel.setVisible(false); // hide initially

        bookingFrame.add(detailsPanel);
    }

    private String normalizeDate(String rawDate) {
        if (rawDate == null) {
            return "";
        }

        String trimmed = rawDate.trim();
        if (trimmed.isEmpty()) {
            return "";
        }

        LocalDate parsed = tryParseDate(trimmed, STANDARD_DATE_FORMAT);
        if (parsed == null) {
            String[] alternativePatterns = {"d/M/yy", "dd/MM/yyyy", "M/d/yyyy", "M/d/yy", "yyyy-MM-dd", "yyyy/M/d"};
            for (String pattern : alternativePatterns) {
                parsed = tryParseDate(trimmed, DateTimeFormatter.ofPattern(pattern));
                if (parsed != null) {
                    break;
                }
            }
        }

        if (parsed == null && trimmed.matches("\\d{1,2}/\\d{1,2}")) {
            parsed = tryParseDate(trimmed + "/" + Year.now().getValue(), STANDARD_DATE_FORMAT);
        }

        if (parsed == null) {
            parsed = tryParseDate(trimmed, DateTimeFormatter.ISO_LOCAL_DATE);
        }

        return parsed != null ? parsed.format(STANDARD_DATE_FORMAT) : "";
    }

    private LocalDate tryParseDate(String value, DateTimeFormatter formatter) {
        try {
            return LocalDate.parse(value, formatter);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void updateCalendar() {
        currentMonthLabel.setText(currentYearMonth.getMonth().name() + " " + currentYearMonth.getYear());
        monthDaysPanel.removeAll();

        String[] daysOfWeek = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : daysOfWeek) {
            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setFont(new Font("SansSerif", Font.BOLD, 12));
            label.setOpaque(false);
            label.setForeground(new Color(163, 163, 163));
            monthDaysPanel.add(label);
        }

        LocalDate firstDay = currentYearMonth.atDay(1);
        int firstDayOfWeek = firstDay.getDayOfWeek().getValue() % 7;

        for (int i = 0; i < firstDayOfWeek; i++) {
            monthDaysPanel.add(new JLabel(""));
        }

        int daysInMonth = currentYearMonth.lengthOfMonth();

        for (int day = 1; day <= daysInMonth; day++) {
            boolean isAvailable = false;
            boolean isBooked = false;

            for (String dateStr : AppointmentAvailability) {
                LocalDate date = LocalDate.parse(dateStr, STANDARD_DATE_FORMAT);
                if (date.getDayOfMonth() == day &&
                        date.getMonth() == currentYearMonth.getMonth() &&
                        date.getYear() == currentYearMonth.getYear()) {
                    isAvailable = true;
                    break;
                }
            }
            for (String dateStr : AppointmentBooked) {
                LocalDate date = LocalDate.parse(dateStr, STANDARD_DATE_FORMAT);
                if (date.getDayOfMonth() == day &&
                        date.getMonth() == currentYearMonth.getMonth() &&
                        date.getYear() == currentYearMonth.getYear()) {
                    isBooked = true;
                    break;
                }
            }

            //rounded Background
            RoundedPanel dayBackground;

            JButton dayButton = new JButton(String.valueOf(day));
            dayButton.setForeground(Color.WHITE);
            dayButton.setOpaque(false);
            dayButton.setBackground(new Color(0, 0, 0, 0));
            dayButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

            if (isAvailable) {
                //adding a circle behind the buttons
                dayBackground = new RoundedPanel(50, new Color(42, 131, 255));
                dayBackground.add(dayButton);
                int currentday = day;
                dayButton.addActionListener(e -> {
                    // build a consistent date string (same format as in the CSV)
                    String dateKey = currentday + "/" + currentYearMonth.getMonthValue() + "/" + currentYearMonth.getYear();

                    // update label at the top
                    detailsLabel.setText("Available slots for " + dateKey);

                    // clear old contents
                    TimeAndPlace.removeAll();

                    // check if we have time slots for this date
                    List<String> times = dateToTimes.get(dateKey);

                    if (times != null && !times.isEmpty()) {
                        for (String timeSlot : times) {
                            // Panel to hold time label + button
                            JPanel slotPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                            slotPanel.setOpaque(false);

                            // Time label
                            JLabel timeLabel = new JLabel(timeSlot);
                            timeLabel.setForeground(Color.WHITE);
                            timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
                            slotPanel.add(timeLabel);

                            // Book button for this slot
                            JButton bookButton = new JButton("Book");
                            bookButton.setForeground(Color.WHITE);
                            bookButton.setBackground(new Color(42, 131, 255));
                            bookButton.setFocusPainted(false);
                            bookButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                            // Handle click
                            bookButton.addActionListener(ev -> {
                                String topic = JOptionPane.showInputDialog(
                                        bookingFrame,
                                        "Enter the topic of discussion:",
                                        "Book " + timeSlot + " on " + dateKey,
                                        JOptionPane.PLAIN_MESSAGE
                                );

                                if (topic != null && !topic.trim().isEmpty()) {
                                    String discussionTopic = topic.trim();
                                    String description = "Discussion with supervisor " + supervisorID;

                                    try {
                                        // Convert startTime and compute endTime (+30 mins)
                                        String[] Timeparts = timeSlot.split("-");
                                        if (Timeparts.length < 2) {
                                            JOptionPane.showMessageDialog(
                                                    bookingFrame,
                                                    "Unable to understand the selected time slot.",
                                                    "Invalid Time Slot",
                                                    JOptionPane.WARNING_MESSAGE
                                            );
                                            return;
                                        }

                                        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm");
                                        String startPart = Timeparts[0].trim();
                                        String endPart = Timeparts[1].trim();
                                        LocalTime start = LocalTime.parse(startPart, timeFormat);
                                        LocalTime end = LocalTime.parse(endPart, timeFormat);

                                        // Create the CSV line
                                        String csvLine = String.join(",",
                                                dateKey,
                                                supervisorID,
                                                "building of technology level " + supervisorID.substring(supervisorID.length() - 1),
                                                start.toString(),
                                                end.toString(),
                                                discussionTopic,
                                                description,
                                                studentID,
                                                "Pending"
                                        );

                                        // Append to meetingSchedule.csv
                                        try (FileWriter writer = new FileWriter("Dataset/meetingSchedule.csv", true)) {
                                            writer.write("\n" + csvLine);
                                        }
                                        updateAvailabilityStatus("Dataset/availableslot.csv", supervisorID, dateKey, timeSlot);

                                        JOptionPane.showMessageDialog(
                                                bookingFrame,
                                                "Your appointment has been booked!\n" +
                                                        "Date: " + dateKey + "\n" +
                                                        "Time: " + timeSlot + "\n" +
                                                        "Topic: " + discussionTopic,
                                                "Booking Confirmed",
                                                JOptionPane.INFORMATION_MESSAGE
                                        );

                                        // Optional: disable the book button
                                        bookButton.setEnabled(false);
                                        bookButton.setText("Booked");

                                        // Remove the slot from in-memory availability so the UI stays in sync
                                        List<String> remainingSlots = dateToTimes.get(dateKey);
                                        if (remainingSlots != null) {
                                            remainingSlots.remove(timeSlot);
                                            if (remainingSlots.isEmpty()) {
                                                dateToTimes.remove(dateKey);
                                                AppointmentAvailability.removeIf(d -> d.equalsIgnoreCase(dateKey));
                                            }
                                        }
                                        updateCalendar();

                                    } catch (Exception ex) {
                                        ex.printStackTrace();
                                        JOptionPane.showMessageDialog(
                                                bookingFrame,
                                                "Error while saving the booking: " + ex.getMessage(),
                                                "Error",
                                                JOptionPane.ERROR_MESSAGE
                                        );
                                    }
                                } else {
                                    JOptionPane.showMessageDialog(
                                            bookingFrame,
                                            "Please enter a valid topic before confirming.",
                                            "Input Required",
                                            JOptionPane.WARNING_MESSAGE
                                    );
                                }
                            });

                            slotPanel.add(bookButton);
                            TimeAndPlace.add(slotPanel);
                        }
                    } else {
                        JLabel noSlot = new JLabel("No available time slots.");
                        noSlot.setForeground(Color.GRAY);
                        TimeAndPlace.add(noSlot);
                    }

                    TimeAndPlace.revalidate();
                    TimeAndPlace.repaint();


                    detailsPanel.setVisible(true);
                    bookingFrame.revalidate();
                    bookingFrame.repaint();
                });

            } else if (isBooked) {
                //adding a circle behind the buttons
                dayBackground = new RoundedPanel(50, new Color(214, 72, 87));
                dayBackground.add(dayButton);
                dayButton.addActionListener(e -> {
                    JOptionPane.showMessageDialog(bookingFrame,
                            "booked");
                });
            } else {
                //adding a circle behind the buttons
                dayBackground = new RoundedPanel(50, new Color(163, 163, 163));
                dayBackground.add(dayButton);
                dayButton.addActionListener(e -> {
                    JOptionPane.showMessageDialog(bookingFrame,
                            "there is no available time slot");
                });
            }


            monthDaysPanel.add(dayBackground);
        }

        monthDaysPanel.revalidate();
        monthDaysPanel.repaint();
    }

    private void updateAvailabilityStatus(String filePath, String supervisorID, String dateKey, String timeSlot) {
        List<String> updatedLines = new ArrayList<>();
        boolean slotRemoved = false;

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            String normalizedDateKey = normalizeDate(dateKey);
            String fallbackDateKey = dateKey.trim();

            for (String line : lines) {
                String[] parts = line.split(",");
                boolean matches = false;

                if (parts.length >= 4) {
                    String id = parts[0].trim();
                    String rowDate = normalizeDate(parts[2]);
                    if (rowDate.isEmpty()) {
                        rowDate = parts[2].trim();
                    }
                    String time = parts[3].trim();

                    if (id.equalsIgnoreCase(supervisorID)
                            && time.equalsIgnoreCase(timeSlot)) {
                        if (!normalizedDateKey.isEmpty() && !rowDate.isEmpty()) {
                            matches = rowDate.equalsIgnoreCase(normalizedDateKey);
                        } else {
                            matches = rowDate.equalsIgnoreCase(fallbackDateKey);
                        }
                    }
                }

                if (matches) {
                    slotRemoved = true;
                    continue; // drop the line so the slot disappears from availableslot.csv
                }

                updatedLines.add(line);
            }

            Files.write(Paths.get(filePath), updatedLines);
            if (slotRemoved) {
                System.out.println("Removed booked slot for " + supervisorID + " on " + dateKey + " (" + timeSlot + ")");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
