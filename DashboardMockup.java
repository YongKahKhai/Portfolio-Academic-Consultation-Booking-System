import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;

public class DashboardMockup extends JPanel {
    private static final Color COLOR_BLUE = new Color(42, 131, 255);
    private static final Color COLOR_BACKGROUND = new Color(0, 0, 0);
    private static final Color COLOR_PANEL = new Color(25, 25, 25);
    private static final Color COLOR_TEXT = new Color(163, 163, 163);
    private static final Color COLOR_TOPIC = new Color(220, 68, 68);
    private static final String USER_DATA_FILE = "Dataset/user.csv";
    private static final String MEETING_SCHEDULE_FILE = "Dataset/meetingSchedule.csv";
    private final String userId;
    private final String userName;
    private JPanel ScheduleListContainer;
    private final CardLayout viewLayout = new CardLayout();
    private final Map<Boolean, JPanel> PendingTab = new HashMap<>();
    private final Map<String, JPanel> QuickAccessButton = new HashMap<>();
    private boolean showPending = false;

    public DashboardMockup() {
        this("TP000000", "Sample User");
    }

    public DashboardMockup(String userId, String userName) {
        this.userId = normaliseUserId(userId);
        String initialName = resolveUserName(userName, this.userId);
        this.userName = lookupNameFromUserFile(this.userId, initialName);
        initializeUi();
    }

    private static String normaliseUserId(String candidate) {
        if (candidate == null) {
            return "UNKNOWN";
        }
        String trimmed = candidate.trim();
        if (trimmed.isEmpty()) {
            return "UNKNOWN";
        }
        return trimmed.toUpperCase();
    }

    private static String resolveUserName(String name, String fallback) {
        if (name == null) {
            return fallback;
        }
        String trimmed = name.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    private static String lookupNameFromUserFile(String userId, String fallback) {
        try (BufferedReader reader = new BufferedReader(new FileReader(USER_DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    continue;
                }
                if (!parts[0].trim().equalsIgnoreCase(userId)) {
                    continue;
                }
                String candidate = parts[2].trim();
                if (!candidate.isEmpty()) {
                    return candidate;
                }
            }
        } catch (IOException ex) {
            showErrorDialog(null, "Failed to read user information.", ex);
        }
        return fallback;
    }

    private void initializeUi() {
        setLayout(viewLayout);
        setBackground(COLOR_BACKGROUND);
        setOpaque(true);
        setPreferredSize(new Dimension(1100, 650));

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(COLOR_BACKGROUND);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));
        registerCard("dashboard", content);

        content.add(LogOutButt(), BorderLayout.NORTH);
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(COLOR_BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 12);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        center.add(createProfileColumn(), gbc);

        gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        center.add(createQuickAccessPanel(), gbc);

        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        center.add(createSchedulePanel(), gbc);

        content.add(center, BorderLayout.CENTER);
        content.add(Box.createVerticalStrut(12), BorderLayout.SOUTH);
        showCard("dashboard");
    }

    private void registerCard(String key, JPanel panel) {
        JPanel previous = QuickAccessButton.put(key, panel);
        if (previous != null) {
            remove(previous);
        }
        add(panel, key);
    }

    private void showCard(String key) {
        viewLayout.show(this, key);
        revalidate();
        repaint();
    }

    private JPanel LogOutButt() {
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
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> handleLogout());
        bar.add(logoutButton);

        return bar;
    }

    private void handleLogout() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
        SwingUtilities.invokeLater(() -> Main.main(new String[0]));
    }

    private JPanel createProfileColumn() {
        JPanel column = new JPanel();
        column.setBackground(COLOR_BACKGROUND);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        RoundedPanel profileCard = new RoundedPanel(COLOR_PANEL, 28);
        profileCard.setLayout(new BoxLayout(profileCard, BoxLayout.Y_AXIS));
        profileCard.setBorder(new EmptyBorder(24, 24, 24, 24));
        Dimension profileSize = new Dimension(320, 220);
        profileCard.setMinimumSize(profileSize);
        profileCard.setPreferredSize(profileSize);
        profileCard.setMaximumSize(profileSize);

        JPanel portraitHolder = new CircularPanel(COLOR_BACKGROUND);
        portraitHolder.setPreferredSize(new Dimension(100, 100));
        portraitHolder.setMaximumSize(new Dimension(100, 100));
        portraitHolder.setAlignmentX(Component.CENTER_ALIGNMENT);
        profileCard.add(portraitHolder);
        profileCard.add(Box.createVerticalStrut(18));

        JPanel textBlock = new JPanel();
        textBlock.setBackground(COLOR_PANEL);
        textBlock.setLayout(new BoxLayout(textBlock, BoxLayout.Y_AXIS));
        textBlock.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel name = new JLabel(userName);
        name.setForeground(COLOR_BLUE);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 18f));
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel separator = new JLabel("|");
        separator.setForeground(COLOR_BLUE);
        separator.setFont(separator.getFont().deriveFont(Font.BOLD, 16f));
        JLabel id = new JLabel(userId);
        id.setForeground(COLOR_TEXT);
        id.setFont(id.getFont().deriveFont(Font.PLAIN, 13f));

        JPanel nameRow = new JPanel();
        nameRow.setLayout(new BoxLayout(nameRow, BoxLayout.X_AXIS));
        nameRow.setOpaque(false);
        nameRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        name.setAlignmentY(Component.BOTTOM_ALIGNMENT);
        separator.setAlignmentY(Component.BOTTOM_ALIGNMENT);
        id.setAlignmentY(Component.BOTTOM_ALIGNMENT);
        nameRow.add(name);
        nameRow.add(Box.createHorizontalStrut(8));
        nameRow.add(separator);
        nameRow.add(Box.createHorizontalStrut(8));
        nameRow.add(id);

        textBlock.add(nameRow);
        textBlock.add(Box.createVerticalStrut(16));
        profileCard.add(textBlock);

        profileCard.add(Box.createVerticalGlue());
        column.add(profileCard);
        column.add(Box.createVerticalStrut(12));

        return column;
    }

    private JPanel createQuickAccessPanel() {
        RoundedPanel quickAccess = new RoundedPanel(COLOR_PANEL, 32);
        quickAccess.setLayout(new BoxLayout(quickAccess, BoxLayout.Y_AXIS));
        quickAccess.setBorder(new EmptyBorder(24, 24, 24, 24));
        Dimension quickSize = new Dimension(600, 220);
        quickAccess.setMinimumSize(new Dimension(320, 220));
        quickAccess.setPreferredSize(quickSize);
        quickAccess.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        JLabel quickTitle = new JLabel("Quick Access");
        quickTitle.setForeground(COLOR_BLUE);
        quickTitle.setFont(quickTitle.getFont().deriveFont(Font.BOLD, 20f));
        quickTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        quickAccess.add(quickTitle);
        quickAccess.add(Box.createVerticalStrut(16));

        JPanel quickGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        quickGrid.setOpaque(false);
        quickGrid.add(createQuickCard("Timeslot", this::showSchedulerPanel));
        quickGrid.add(createQuickCard("Feedback", this::showFeedbackPanel));
        quickGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        quickAccess.add(quickGrid);
        quickAccess.add(Box.createVerticalGlue());
        return quickAccess;
    }

    private JPanel createSchedulePanel() {
        RoundedPanel schedule = new RoundedPanel(COLOR_PANEL, 32);
        schedule.setLayout(new BorderLayout());
        schedule.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel scheduleHeader = new JPanel();
        scheduleHeader.setOpaque(false);
        scheduleHeader.setLayout(new BoxLayout(scheduleHeader, BoxLayout.Y_AXIS));
        Dimension headerSize = new Dimension(0, 64);
        scheduleHeader.setMinimumSize(headerSize);
        scheduleHeader.setPreferredSize(headerSize);
        scheduleHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        JLabel scheduleTitle = new JLabel("My Schedule");
        scheduleTitle.setForeground(COLOR_BLUE);
        scheduleTitle.setFont(scheduleTitle.getFont().deriveFont(Font.BOLD, 20f));
        scheduleTitle.setAlignmentY(Component.CENTER_ALIGNMENT);

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        tabs.setBackground(COLOR_PANEL);
        tabs.add(createScheduleTab(false));
        tabs.add(createScheduleTab(true));
        tabs.setAlignmentY(Component.CENTER_ALIGNMENT);
        tabs.setOpaque(false);

        JPanel headerRow = new JPanel();
        headerRow.setOpaque(false);
        headerRow.setLayout(new BoxLayout(headerRow, BoxLayout.X_AXIS));
        headerRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        scheduleTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        tabs.setAlignmentX(Component.RIGHT_ALIGNMENT);
        headerRow.add(scheduleTitle);
        headerRow.add(Box.createHorizontalGlue());
        headerRow.add(tabs);

        scheduleHeader.add(Box.createVerticalGlue());
        scheduleHeader.add(headerRow);
        scheduleHeader.add(Box.createVerticalGlue());

        schedule.add(scheduleHeader, BorderLayout.NORTH);
        schedule.add(createScheduleBody(), BorderLayout.CENTER);
        return schedule;
    }

    private JPanel createQuickCard(String text, Runnable onClick) {
        RoundedPanel card = new RoundedPanel(COLOR_BLUE, 28);
        card.setPreferredSize(new Dimension(220, 110));
        card.setLayout(new BorderLayout());
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));
        label.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.add(label, BorderLayout.CENTER);
        IllustrationPanel illustration = new IllustrationPanel();
        card.add(illustration, BorderLayout.EAST);

        if (onClick != null) {
            MouseAdapter trigger = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.run();
                }
            };
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(trigger);
            label.addMouseListener(trigger);
            illustration.addMouseListener(trigger);
        }
        return card;
    }

    private void showFeedbackPanel() {
        SwingUtilities.invokeLater(() -> {
            FeedbackPanel feedbackPanel = new FeedbackPanel(userId);

            JScrollPane scroll = new JScrollPane(feedbackPanel, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getViewport().setBackground(COLOR_BACKGROUND);
            scroll.setBackground(COLOR_BACKGROUND);

            JScrollBar verticalScrollBar = scroll.getVerticalScrollBar();
            verticalScrollBar.setUI(new DarkScrollBarUI());
            verticalScrollBar.setPreferredSize(new Dimension(DarkScrollBarUI.getScrollbarThickness(), Integer.MAX_VALUE));
            verticalScrollBar.setUnitIncrement(32);

            JButton backButton = new JButton("Back to Dashboard");
            backButton.setForeground(Color.WHITE);
            backButton.setBackground(COLOR_BLUE);
            backButton.setFocusPainted(false);
            backButton.setBorderPainted(false);
            backButton.setOpaque(true);
            backButton.setBorder(new EmptyBorder(8, 18, 8, 18));
            backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            backButton.addActionListener(e -> showCard("dashboard"));

            JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topBar.setBackground(COLOR_BACKGROUND);
            topBar.setBorder(new EmptyBorder(16, 24, 16, 24));
            topBar.add(backButton);

            JPanel container = new JPanel(new BorderLayout());
            container.setBackground(COLOR_BACKGROUND);
            container.add(topBar, BorderLayout.NORTH);
            container.add(scroll, BorderLayout.CENTER);

            registerCard("feedback", container);
            showCard("feedback");
        });
    }

    private void showSchedulerPanel() {
        SwingUtilities.invokeLater(() -> {
            SchedulePanel schedulePanel = new SchedulePanel();
            schedulePanel.setBlockCreatedListener((block, range) -> AvailabilityLogger.recordSlot(schedulePanel, userId, userName, block, range));
            schedulePanel.setBlockDeletedListener((block, range) -> AvailabilityLogger.removeSlot(schedulePanel, userId, userName, block, range));
            schedulePanel.loadPersistedBlocks(userId, userName);
            JScrollPane scroll = new JScrollPane(schedulePanel, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getViewport().setBackground(COLOR_BACKGROUND);
            scroll.setBackground(COLOR_BACKGROUND);

            JScrollBar verticalScrollBar = scroll.getVerticalScrollBar();
            verticalScrollBar.setUI(new DarkScrollBarUI());
            verticalScrollBar.setPreferredSize(new Dimension(DarkScrollBarUI.getScrollbarThickness(), Integer.MAX_VALUE));
            verticalScrollBar.setUnitIncrement(32);

            JButton backButton = new JButton("Back to Dashboard");
            backButton.setForeground(Color.WHITE);
            backButton.setBackground(COLOR_BLUE);
            backButton.setFocusPainted(false);
            backButton.setBorderPainted(false);
            backButton.setOpaque(true);
            backButton.setBorder(new EmptyBorder(8, 18, 8, 18));
            backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            backButton.addActionListener(e -> showCard("dashboard"));

            JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topBar.setBackground(COLOR_BACKGROUND);
            topBar.setBorder(new EmptyBorder(16, 24, 16, 24));
            topBar.add(backButton);

            JPanel container = new JPanel(new BorderLayout());
            container.setBackground(COLOR_BACKGROUND);
            container.add(topBar, BorderLayout.NORTH);
            container.add(scroll, BorderLayout.CENTER);

            registerCard("scheduler", container);
            showCard("scheduler");
        });
    }

    private JPanel createScheduleTab(boolean pendingTab) {
        JPanel tab = new JPanel(new BorderLayout());
        tab.setBackground(COLOR_PANEL);
        JLabel label = new JLabel(pendingTab ? "PENDING" : "TODAY");
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(new EmptyBorder(0, 12, 6, 12));
        JPanel line = new JPanel();
        line.setPreferredSize(new Dimension(0, 2));

        tab.putClientProperty("label", label);
        tab.putClientProperty("underline", line);
        tab.add(label, BorderLayout.CENTER);
        tab.add(line, BorderLayout.SOUTH);
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        MouseAdapter switchTabListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                setShowPending(pendingTab);
            }
        };
        tab.addMouseListener(switchTabListener);
        label.addMouseListener(switchTabListener);
        line.addMouseListener(switchTabListener);

        PendingTab.put(pendingTab, tab);
        updateTabSelectionVisuals(pendingTab);
        return tab;
    }

    private void setShowPending(boolean pending) {
        showPending = pending;
        updateTabSelectionVisuals(false);
        updateTabSelectionVisuals(true);
        refreshScheduleContent();
    }

    private void updateTabSelectionVisuals(boolean pendingTab) {
        JPanel tab = PendingTab.get(pendingTab);
        if (tab == null) {
            return;
        }
        JLabel label = (JLabel) tab.getClientProperty("label");
        JPanel line = (JPanel) tab.getClientProperty("underline");
        boolean selected = showPending == pendingTab;
        if (label != null) {
            label.setForeground(selected ? COLOR_BLUE : COLOR_TEXT);
        }
        if (line != null) {
            line.setBackground(selected ? COLOR_BLUE : COLOR_PANEL);
        }
    }

    private JPanel createScheduleBody() {
        RoundedPanel body = new RoundedPanel(COLOR_BACKGROUND, 24);
        body.setBorder(new EmptyBorder(40, 40, 40, 40));
        body.setLayout(new BorderLayout());

        ScheduleListContainer = new JPanel(new BorderLayout());
        ScheduleListContainer.setOpaque(false);
        JScrollPane scrollPane = new JScrollPane(
                ScheduleListContainer,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setUI(new DarkScrollBarUI());
        verticalScrollBar.setPreferredSize(new Dimension(DarkScrollBarUI.getScrollbarThickness(), Integer.MAX_VALUE));
        verticalScrollBar.setUnitIncrement(16);
        body.add(scrollPane, BorderLayout.CENTER);

        refreshScheduleContent();
        return body;
    }

    private void refreshScheduleContent() {
        if (ScheduleListContainer == null) {
            return;
        }

        ScheduleListContainer.removeAll();

        List<MeetingScheduleEntry> allEntries = loadMeetingSchedule(userId);
        List<MeetingScheduleEntry> todayEntries = new ArrayList<>();
        List<MeetingScheduleEntry> pendingEntries = new ArrayList<>();
        for (MeetingScheduleEntry entry : allEntries) {
            if (entry.isRejected()) {
                continue;
            }
            if (entry.isPending()) {
                pendingEntries.add(entry);
            } else {
                todayEntries.add(entry);
            }
        }

        List<MeetingScheduleEntry> toRender = showPending ? pendingEntries : todayEntries;
        if (toRender.isEmpty()) {
            String message = showPending ? "No meetings awaiting approval." : "No scheduled meetings.";
            JLabel placeholder = new JLabel(message);
            placeholder.setForeground(COLOR_TEXT);
            placeholder.setHorizontalAlignment(SwingConstants.CENTER);
            placeholder.setFont(placeholder.getFont().deriveFont(Font.PLAIN, 16f));
            ScheduleListContainer.add(placeholder, BorderLayout.CENTER);
        } else {
            JPanel list = new JPanel();
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.setOpaque(false);
            boolean allowApproval = showPending;
            for (int i = 0; i < toRender.size(); i++) {
                MeetingScheduleEntry entry = toRender.get(i);
                JPanel entryRow = createScheduleEntryRow(entry, allowApproval);
                list.add(entryRow);
                if (i < toRender.size() - 1) {
                    list.add(Box.createVerticalStrut(24));
                }
            }
            ScheduleListContainer.add(list, BorderLayout.NORTH);
        }

        updateTabSelectionVisuals(false);
        updateTabSelectionVisuals(true);

        ScheduleListContainer.revalidate();
        ScheduleListContainer.repaint();
    }

    private JPanel createScheduleEntryRow(MeetingScheduleEntry entry, boolean allowApproval) {
        RoundedPanel row = new RoundedPanel(COLOR_PANEL, 20);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(18, 18, 18, 18));
        JPanel entryDetails = createScheduleEntryPanel(entry);
        entryDetails.setOpaque(false);
        row.add(entryDetails, BorderLayout.CENTER);
        if (allowApproval) {
            JPanel actions = new JPanel();
            actions.setOpaque(false);
            actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));

            JButton approveButton = new JButton("Approve");
            approveButton.setForeground(Color.WHITE);
            approveButton.setBackground(COLOR_BLUE);
            approveButton.setFocusPainted(false);
            approveButton.setBorderPainted(false);
            approveButton.setOpaque(true);
            approveButton.setBorder(new EmptyBorder(8, 18, 8, 18));
            approveButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            approveButton.addActionListener(e -> approveMeeting(entry));

            JButton rejectButton = new JButton("Reject");
            rejectButton.setForeground(Color.WHITE);
            rejectButton.setBackground(new Color(200, 55, 55));
            rejectButton.setFocusPainted(false);
            rejectButton.setBorderPainted(false);
            rejectButton.setOpaque(true);
            rejectButton.setBorder(new EmptyBorder(8, 18, 8, 18));
            rejectButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            rejectButton.addActionListener(e -> rejectMeeting(entry));

            actions.add(approveButton);
            actions.add(Box.createHorizontalStrut(12));
            actions.add(rejectButton);

            row.add(actions, BorderLayout.EAST);
        }
        return row;
    }

    private void approveMeeting(MeetingScheduleEntry entry) {
        updateMeetingStatus(entry, "Approved", false);
    }

    private void rejectMeeting(MeetingScheduleEntry entry) {
        updateMeetingStatus(entry, "Rejected", true);
    }

    private void updateMeetingStatus(MeetingScheduleEntry entry, String status, boolean pendingAfterUpdate) {
        Path path = Paths.get(MEETING_SCHEDULE_FILE);
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            showErrorDialog(this, "Failed to read meeting schedule.", e);
            return;
        }

        boolean updated = false;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] parts = line.split(",", -1);
            if (entry.matches(parts)) {
                if (parts.length == 0) {
                    continue;
                }
                parts[parts.length - 1] = status;
                lines.set(i, String.join(",", parts));
                updated = true;
                break;
            }
        }

        if (!updated) {
            return;
        }

        try {
            Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, 
                    StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        } catch (IOException e) {
            showErrorDialog(this, "Failed to update meeting schedule.", e);
            return;
        }

        setShowPending(pendingAfterUpdate);
    }

    private JPanel createScheduleEntryPanel(MeetingScheduleEntry entry) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel topicLabel = new JLabel(entry.topic.isEmpty() ? "Topic" : entry.topic);
        topicLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topicLabel.setForeground(COLOR_TOPIC);
        topicLabel.setFont(topicLabel.getFont().deriveFont(Font.BOLD, 16f));

        String timeRange = entry.getTimeRange();
        JLabel timeLabel = new JLabel(timeRange.isEmpty() ? "Time" : timeRange);
        timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        timeLabel.setForeground(COLOR_TEXT);
        timeLabel.setFont(timeLabel.getFont().deriveFont(Font.PLAIN, 14f));

        JLabel locationLabel = new JLabel(entry.location.isEmpty() ? "Location" : entry.location);
        locationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        locationLabel.setForeground(COLOR_BLUE);
        locationLabel.setFont(locationLabel.getFont().deriveFont(Font.PLAIN, 14f));

        String requesterDisplay = entry.requesterId.isEmpty() ? userId : entry.requesterId.toUpperCase();
        JLabel requesterLabel = new JLabel(requesterDisplay);
        requesterLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        requesterLabel.setForeground(COLOR_TEXT);
        requesterLabel.setFont(requesterLabel.getFont().deriveFont(Font.PLAIN, 14f));

        panel.add(topicLabel);
        panel.add(Box.createVerticalStrut(2));
        panel.add(timeLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(locationLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(requesterLabel);

        return panel;
    }

    private List<MeetingScheduleEntry> loadMeetingSchedule(String supervisorId) {
        List<MeetingScheduleEntry> entries = new ArrayList<>();
        String targetId = normaliseUserId(supervisorId);
        if ("UNKNOWN".equals(targetId)) {
            return entries;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(MEETING_SCHEDULE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 2) {
                    continue;
                }

                String entrySupervisorId = normaliseUserId(safeField(parts, 1));
                if (!entrySupervisorId.equals(targetId)) {
                    continue;
                }

                String date = safeField(parts, 0);
                String location = safeField(parts, 2);
                String startTime = safeField(parts, 3);
                String endTime = safeField(parts, 4);
                String topic = capitaliseWords(safeField(parts, 5));
                String description = safeField(parts, 6);
                String requesterId = safeField(parts, 7);
                String status = safeField(parts, parts.length - 1);
                entries.add(new MeetingScheduleEntry(date, topic, location, startTime, endTime,
                        description, entrySupervisorId, requesterId, status));
            }
        } catch (IOException ex) {
            showErrorDialog(this, "Failed to load meeting schedule entries.", ex);
        }

        return entries;
    }

    private static String safeField(String[] parts, int index) {
        if (index < 0 || index >= parts.length) {
            return "";
        }
        String value = parts[index];
        return value == null ? "" : value.trim();
    }

    private static String capitaliseWords(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        String lower = trimmed.toLowerCase();
        String cap = lower.substring(0, 1).toUpperCase() + lower.substring(1);
        return cap.toString();
    }

    private static void showErrorDialog(Component parent, String message, Exception ex) {
        final String baseMessage = (message == null || message.trim().isEmpty())
                ? "An unexpected error occurred."
                : message.trim();
        final String detail = (ex != null && ex.getMessage() != null && !ex.getMessage().trim().isEmpty())
                ? "\n\nDetails: " + ex.getMessage().trim()
                : "";
        final Component owner = parent;
        final Runnable task = () -> JOptionPane.showMessageDialog(
                owner,
                detail.isEmpty() ? baseMessage : baseMessage + detail,
                "Dashboard Error",
                JOptionPane.ERROR_MESSAGE);
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    private static class MeetingScheduleEntry {
        final String date;
        final String topic;
        final String location;
        final String startTime;
        final String endTime;
        final String description;
        final String supervisorId;
        final String requesterId;
        final String status;

        MeetingScheduleEntry(String date, String topic, String location, String startTime,String endTime,
                String description, String supervisorId, String requesterId, String status) {
            this.date = date == null ? "" : date;
            this.topic = topic == null ? "" : topic;
            this.location = location == null ? "" : location;
            this.startTime = startTime == null ? "" : startTime;
            this.endTime = endTime == null ? "" : endTime;
            this.description = description == null ? "" : description;
            this.supervisorId = supervisorId == null ? "" : supervisorId;
            this.requesterId = requesterId == null ? "" : requesterId;
            this.status = status == null ? "" : status;
        }

        boolean isPending() {
            return status.equalsIgnoreCase("Pending");
        }

        boolean isRejected() {
            return status.equalsIgnoreCase("Rejected");
        }

        String getTimeRange() {
            if (startTime.isEmpty() && endTime.isEmpty()) {
                return "";
            }
            if (startTime.isEmpty()) {
                return endTime;
            }
            if (endTime.isEmpty()) {
                return startTime;
            }
            if (date.isEmpty()) 
            {
                return "";
            }
            return startTime + " - " + endTime + " (" + date + ")";
        }

        boolean matches(String[] parts) {
            return date.equalsIgnoreCase(safeField(parts, 0))
                    && supervisorId.equalsIgnoreCase(normaliseUserId(safeField(parts, 1)))
                    && location.equalsIgnoreCase(safeField(parts, 2))
                    && startTime.equalsIgnoreCase(safeField(parts, 3))
                    && endTime.equalsIgnoreCase(safeField(parts, 4))
                    && topic.equalsIgnoreCase(safeField(parts, 5))
                    && description.equalsIgnoreCase(safeField(parts, 6))
                    && requesterId.equalsIgnoreCase(safeField(parts, 7));
        }
    }

    private static void installLookAndFeelDefaults() {
        UIManager.put("Button.focus", Color.BLACK);
        UIManager.put("Component.focusWidth", 0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            installLookAndFeelDefaults();
            JFrame frame = new JFrame("Supervisor");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            DashboardMockup dashboard = new DashboardMockup();
            frame.setContentPane(dashboard);
            frame.pack();
            frame.setMinimumSize(new Dimension(1100, 650));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static class RoundedPanel extends JPanel {
        private final Color fill;
        private final int radius;

        RoundedPanel(Color fill, int radius) {
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);
            setLayout(new FlowLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class CircularPanel extends JPanel {
        private final Color borderColor;

        CircularPanel(Color borderColor) {
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int diameter = Math.min(getWidth(), getHeight());
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;
            g2.setColor(borderColor);
            g2.fillOval(x, y, diameter, diameter);
            g2.setColor(COLOR_BLUE);
            g2.drawOval(x + 3, y + 3, diameter - 6, diameter -6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class IllustrationPanel extends JPanel {
        IllustrationPanel() {
            setPreferredSize(new Dimension(80, 110));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 60));
            g2.fillRoundRect(10, 20, getWidth() - 20, getHeight() - 40, 20, 20);
            g2.setColor(Color.WHITE);
            g2.fillOval(getWidth() / 2 - 12, 22, 24, 24);
            g2.fillRect(getWidth() / 2 - 6, 46, 12, 28);
            g2.setColor(COLOR_BACKGROUND);
            g2.fillRoundRect(getWidth() / 2 - 18, 80, 36, 8, 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
