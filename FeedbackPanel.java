import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class FeedbackPanel extends JPanel {
    private static final Color COLOR_BACKGROUND = new Color(0, 0, 0);
    private static final Color COLOR_CARD = new Color(25, 25, 25);
    private static final Color COLOR_BORDER = new Color(60, 60, 60);
    private static final Color COLOR_MUTED = new Color(160, 160, 160);
    private static final Color COLOR_BLUE = new Color(42, 131, 255);
    private static final Color COLOR_DELETE = new Color(200, 60, 60);

    private final JPanel entriesContainer;
    private final JTextArea feedbackArea;
    private final JTextField tpField;

    public FeedbackPanel(String userId) {
        setOpaque(true);
        setBackground(COLOR_BACKGROUND);
        setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(24, 24, 40, 24));

        JLabel title = new JLabel("Feedback");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, title.getPreferredSize().height));
        content.add(title);

        JLabel subtitle = new JLabel("Share your thoughts and review existing feedback.");
        subtitle.setForeground(COLOR_MUTED);
        subtitle.setBorder(new EmptyBorder(6, 0, 18, 0));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        subtitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, subtitle.getPreferredSize().height));
        content.add(subtitle);

        feedbackArea = new JTextArea(5, 40);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setBackground(COLOR_CARD);
        feedbackArea.setForeground(Color.WHITE);
        feedbackArea.setCaretColor(Color.WHITE);
        feedbackArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        feedbackArea.setFont(feedbackArea.getFont().deriveFont(14f));

        JButton submitButton = new JButton("Submit Feedback");
        submitButton.setBackground(COLOR_BLUE);
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        submitButton.setBorder(new EmptyBorder(10, 18, 10, 18));
        submitButton.addActionListener(e -> submitFeedback());

        tpField = new JTextField("", 16);
        tpField.setCaretColor(Color.WHITE);
        tpField.setForeground(Color.WHITE);
        tpField.setBackground(COLOR_CARD);
        tpField.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(6, 8, 6, 8)));
        tpField.setPreferredSize(new Dimension(180, 32));

        JPanel formPanel = new JPanel(new BorderLayout(16, 16));
        formPanel.setOpaque(true);
        formPanel.setBackground(COLOR_CARD);
        formPanel.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(20, 20, 20, 20)));

        JPanel metaPanel = new JPanel(new GridBagLayout());
        metaPanel.setOpaque(false);
        GridBagConstraints metaConstraints = new GridBagConstraints();
        metaConstraints.gridx = 0;
        metaConstraints.gridy = 0;
        metaConstraints.anchor = GridBagConstraints.WEST;
        metaConstraints.insets = new Insets(0, 0, 6, 12);
        JLabel tpLabel = new JLabel("TP Number");
        tpLabel.setForeground(Color.WHITE);
        tpLabel.setFont(tpLabel.getFont().deriveFont(Font.BOLD, 13f));
        metaPanel.add(tpLabel, metaConstraints);

        metaConstraints.gridx = 1;
        metaConstraints.weightx = 1;
        metaConstraints.fill = GridBagConstraints.HORIZONTAL;
        tpField.setFont(tpField.getFont().deriveFont(14f));
        metaPanel.add(tpField, metaConstraints);

        formPanel.add(metaPanel, BorderLayout.NORTH);
        formPanel.add(feedbackArea, BorderLayout.CENTER);

        JPanel formFooter = new JPanel(new GridBagLayout());
        formFooter.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.EAST;
        formFooter.add(submitButton, gbc);
        formPanel.add(formFooter, BorderLayout.SOUTH);

        content.add(formPanel);
        content.add(Box.createVerticalStrut(24));

        JLabel entriesTitle = new JLabel("Community feedback");
        entriesTitle.setForeground(Color.WHITE);
        entriesTitle.setFont(entriesTitle.getFont().deriveFont(Font.BOLD, 20f));
        entriesTitle.setBorder(new EmptyBorder(4, 0, 12, 0));
        content.add(entriesTitle);

        entriesContainer = new JPanel();
        entriesContainer.setOpaque(false);
        entriesContainer.setLayout(new BoxLayout(entriesContainer, BoxLayout.Y_AXIS));
        content.add(entriesContainer);

        add(content, BorderLayout.NORTH);
        reloadFeedbackEntries();
    }

    private void submitFeedback() {
        String text = feedbackArea.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(this),
                    "Please enter your feedback before submitting.",
                    "Feedback required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String tpNumber = tpField.getText() == null ? "" : tpField.getText().trim();
        if (tpNumber.isEmpty()) {
            JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(this),
                    "Please provide your TP number before submitting feedback.",
                    "TP number required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean recorded = FeedbackLogger.recordFeedback(this, tpNumber, text);
        if (!recorded) {
            return;
        }
        feedbackArea.setText("");
        reloadFeedbackEntries();
    }

    private void reloadFeedbackEntries() {
        List<FeedbackLogger.FeedbackRecord> records = FeedbackLogger.loadFeedback(this);
        if (records == null) {
            return;
        }
        entriesContainer.removeAll();
        if (records.isEmpty()) {
            JLabel emptyState = new JLabel("No feedback submitted yet.");
            emptyState.setForeground(COLOR_MUTED);
            emptyState.setBorder(new EmptyBorder(12, 0, 12, 0));
            entriesContainer.add(emptyState);
        } else {
            boolean first = true;
            for (FeedbackLogger.FeedbackRecord record : records) {
                if (!first) {
                    entriesContainer.add(Box.createVerticalStrut(14));
                }
                entriesContainer.add(createEntryCard(record));
                first = false;
            }
        }
        entriesContainer.revalidate();
        entriesContainer.repaint();
    }

    private JComponent createEntryCard(FeedbackLogger.FeedbackRecord record) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(COLOR_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(14, 16, 14, 16)));

        JLabel author = new JLabel(buildAuthorLine(record));
        author.setForeground(Color.WHITE);
        author.setFont(author.getFont().deriveFont(Font.BOLD, 14f));

        JButton deleteButton = createDeleteButton(record);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(author, BorderLayout.WEST);
        header.add(deleteButton, BorderLayout.EAST);

        JTextArea message = new JTextArea(record.getMessage());
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setEditable(false);
        message.setOpaque(false);
        message.setForeground(Color.WHITE);
        message.setFont(message.getFont().deriveFont(13f));
        message.setBorder(BorderFactory.createEmptyBorder());

        card.add(header, BorderLayout.NORTH);
        card.add(message, BorderLayout.CENTER);
        return card;
    }

    private JButton createDeleteButton(FeedbackLogger.FeedbackRecord record) {
        JButton deleteButton = new JButton("Delete");
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setBackground(COLOR_DELETE);
        deleteButton.setFocusPainted(false);
        deleteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteButton.setBorder(new EmptyBorder(6, 12, 6, 12));
        deleteButton.addActionListener(e -> handleDelete(record));
        deleteButton.setPreferredSize(new Dimension(90, 30));
        return deleteButton;
    }

    private void handleDelete(FeedbackLogger.FeedbackRecord record) {
        int choice = JOptionPane.showConfirmDialog(
                SwingUtilities.getWindowAncestor(this),
                "Remove this feedback?",
                "Delete feedback",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        boolean removed = FeedbackLogger.deleteFeedback(this, record);
        if (!removed) {
            return;
        }
        reloadFeedbackEntries();
    }

    private String buildAuthorLine(FeedbackLogger.FeedbackRecord record) {
        String id = record.getUserId();
        if (id == null || id.isEmpty()) {
            return "Anonymous";
        }
        return id;
    }
}
