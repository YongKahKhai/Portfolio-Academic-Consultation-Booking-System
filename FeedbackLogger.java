import java.awt.Component;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class FeedbackLogger {
    private static final Path FEEDBACK_FILE = Paths.get("Dataset/feedback.csv");
    private static final Lock FILE_LOCK = new ReentrantLock();

    private FeedbackLogger() {
    }

    public static boolean recordFeedback(Component parent, String userId, String feedback) {
        String message = sanitize(feedback);
        if (message.isEmpty()) {
            return false;
        }
        String normalizedUserId = normalizeUserId(userId);
        if (normalizedUserId.isEmpty()) {
            normalizedUserId = "UNKNOWN";
        }
        try {
            Path directory = FEEDBACK_FILE.getParent();
            if (directory != null) {
                Files.createDirectories(directory);
            }
        } catch (IOException ex) {
            showErrorDialog(parent, "Unable to prepare feedback storage.", ex);
            return false;
        }

        String line = normalizedUserId + "\t" + message;

        FILE_LOCK.lock();
        try (BufferedWriter writer = Files.newBufferedWriter(
                FEEDBACK_FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
            return true;
        } catch (IOException ex) {
            showErrorDialog(parent, "Unable to record feedback.", ex);
            return false;
        } finally {
            FILE_LOCK.unlock();
        }
    }

    public static boolean deleteFeedback(Component parent, FeedbackRecord target) {
        if (target == null) {
            return false;
        }
        if (!Files.exists(FEEDBACK_FILE)) {
            return false;
        }

        FILE_LOCK.lock();
        try {
            List<String> lines;
            try {
                lines = Files.readAllLines(FEEDBACK_FILE, StandardCharsets.UTF_8);
            } catch (IOException ex) {
                showErrorDialog(parent, "Unable to read feedback for deletion.", ex);
                return false;
            }

            boolean removed = false;
            int index = target.getLineIndex();
            if (index >= 0 && index < lines.size()) {
                lines.remove(index);
                removed = true;
            } else {
                String match = target.getOriginalLine();
                for (int i = 0; i < lines.size(); i++) {
                    if (lines.get(i).equals(match)) {
                        lines.remove(i);
                        removed = true;
                        break;
                    }
                }
            }

            if (!removed) {
                return false;
            }

            try {
                if (lines.isEmpty()) {
                    Files.deleteIfExists(FEEDBACK_FILE);
                } else {
                    Files.write(
                            FEEDBACK_FILE,
                            lines,
                            StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING,
                            StandardOpenOption.WRITE);
                }
                return true;
            } catch (IOException ex) {
                showErrorDialog(parent, "Unable to persist feedback deletion.", ex);
                return false;
            }
        } finally {
            FILE_LOCK.unlock();
        }
    }

    public static List<FeedbackRecord> loadFeedback(Component parent) {
        if (!Files.exists(FEEDBACK_FILE)) {
            return Collections.emptyList();
        }

        FILE_LOCK.lock();
        try {
            List<String> lines = new ArrayList<>();
            try (BufferedReader reader = Files.newBufferedReader(FEEDBACK_FILE, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            } catch (IOException ex) {
                showErrorDialog(parent, "Unable to read feedback.", ex);
                return null;
            }

            List<FeedbackRecord> records = new ArrayList<>();
            for (int i = lines.size() - 1; i >= 0; i--) {
                FeedbackRecord record = parseLine(lines.get(i), i);
                if (record != null) {
                    records.add(record);
                }
            }
            return records;
        } finally {
            FILE_LOCK.unlock();
        }
    }

    private static FeedbackRecord parseLine(String line, int index) {
        if (line == null) {
            return null;
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        String[] parts = trimmed.split("\t", -1);
        String userId = "";
        String message = "";

        if (parts.length >= 4) {
            userId = parts[0];
            message = parts[3];
        } else if (parts.length >= 2) {
            userId = parts[0];
            message = parts[1];
        } else {
            message = trimmed;
        }

        String displayUserId = normalizeUserId(userId);
        String displayMessage = message == null ? "" : message.trim();

        if (displayMessage.isEmpty()) {
            return null;
        }

        return new FeedbackRecord(displayUserId, displayMessage, index, line);
    }

    private static String normalizeUserId(String userId) {
        if (userId == null) {
            return "";
        }
        return userId.replace("\t", " ").replace("\r", " ").replace("\n", " ").trim().toUpperCase();
    }

    private static String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\r", " ").replace("\n", " ").replace("\t", " ").trim();
    }

    public static final class FeedbackRecord {
        private final String userId;
        private final String message;
        private final int lineIndex;
        private final String originalLine;

        FeedbackRecord(String userId, String message, int lineIndex, String originalLine) {
            this.userId = userId == null ? "" : userId;
            this.message = message == null ? "" : message;
            this.lineIndex = lineIndex;
            this.originalLine = originalLine == null ? "" : originalLine;
        }

        public String getUserId() {
            return userId;
        }

        public String getMessage() {
            return message;
        }

        int getLineIndex() {
            return lineIndex;
        }

        String getOriginalLine() {
            return originalLine;
        }
    }

    private static void showErrorDialog(Component parentComponent, String message, Exception ex) {
        final String baseMessage = (message == null || message.trim().isEmpty())
                ? "An unexpected error occurred while processing feedback."
                : message.trim();
        final String detail = (ex != null && ex.getMessage() != null && !ex.getMessage().trim().isEmpty())
                ? "\n\nDetails: " + ex.getMessage().trim()
                : "";
        final Component owner = parentComponent;
        final Runnable task = () -> JOptionPane.showMessageDialog(
                owner,
                detail.isEmpty() ? baseMessage : baseMessage + detail,
                "Feedback Error",
                JOptionPane.ERROR_MESSAGE);
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }
}
