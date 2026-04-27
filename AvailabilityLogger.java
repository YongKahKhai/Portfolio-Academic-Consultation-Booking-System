import java.awt.Component;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class AvailabilityLogger {
    private static final Path AVAILABLE_SLOTS_FILE = Paths.get("Dataset/availableslot.csv");
    private static final int FUTURE_DATE_LOOKAHEAD_DAYS = 21;
    private static final int PAST_DATE_LOOKBACK_DAYS = 60;
    private static final Lock FILE_LOCK = new ReentrantLock();

    private AvailabilityLogger() {
    }

    public static void recordSlot(Component parent, String id, String supervisorName, DateBlock.TimeBlock block, String label) {
        FILE_LOCK.lock();
        try (BufferedWriter writer = Files.newBufferedWriter(
                AVAILABLE_SLOTS_FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            String line = formatCsvLine(id, supervisorName, block, label);
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            showErrorDialog(parent, "Failed to record available slot.", e);
        } finally {
            FILE_LOCK.unlock();
        }
    }

    public static void removeSlot(Component parent, String id, String supervisorName, DateBlock.TimeBlock block, String label) {
        if (!Files.exists(AVAILABLE_SLOTS_FILE)) {
            return;
        }

        FILE_LOCK.lock();
        try {
            List<String> lines;
            try {
                lines = Files.readAllLines(AVAILABLE_SLOTS_FILE, StandardCharsets.UTF_8);
            } catch (IOException e) {
                showErrorDialog(parent, "Failed to read existing availability records.", e);
                return;
            }

            LocalDate targetDate = DateBlock.getDate(block.dayCol);
            int targetStart = SchedulePanel.getStartMinutes() + block.startRow * SchedulePanel.getSlotMinutes();
            int targetEnd = SchedulePanel.getStartMinutes() + block.endRow * SchedulePanel.getSlotMinutes();

            List<String> keepLines = new ArrayList<>(lines.size());
            boolean removed = false;
            for (String line : lines) {
                List<String> fields = parseCsvLine(line);
                SlotRecord record = recordFromFields(fields);
                if (record == null) {
                    keepLines.add(line);
                    continue;
                }
                if (matchesRecord(record, id, supervisorName, targetDate, targetStart, targetEnd)) {
                    removed = true;
                    continue;
                }
                keepLines.add(formatCsvLine(record));
            }

            if (!removed) {
                return;
            }

            try {
                Files.write(
                        AVAILABLE_SLOTS_FILE,
                        keepLines,
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING,
                        StandardOpenOption.WRITE);
            } catch (IOException e) {
                showErrorDialog(parent, "Failed to update availability records after removal.", e);
            }
        } finally {
            FILE_LOCK.unlock();
        }
    }

    public static List<SlotRecord> loadSlots(Component parent, String id, String supervisorName) {
        if (!Files.exists(AVAILABLE_SLOTS_FILE)) {
            return new ArrayList<>();
        }
        FILE_LOCK.lock();
        try {
            List<String> lines;
            try {
                lines = Files.readAllLines(AVAILABLE_SLOTS_FILE, StandardCharsets.UTF_8);
            } catch (IOException e) {
                showErrorDialog(parent, "Failed to read availability records.", e);
                return null;
            }

            List<SlotRecord> matches = new ArrayList<>();
            List<String> keepLines = new ArrayList<>(lines.size());
            LocalDateTime now = LocalDateTime.now();
            boolean modified = false;

            for (String line : lines) {
                List<String> fields = parseCsvLine(line);
                if (fields.isEmpty()) {
                    modified = true;
                    continue;
                }
                SlotRecord record = recordFromFields(fields);
                if (record == null) {
                    keepLines.add(line);
                    continue;
                }

                boolean expired = record.endDateTime().isBefore(now);
                if (expired) {
                    modified = true;
                    continue;
                }

                String normalized = formatCsvLine(record);
                if (!normalized.equals(line)) {
                    modified = true;
                }
                keepLines.add(normalized);

                if (equalsIgnoreCase(record.id(), id) && equalsIgnoreCase(record.supervisorName(), supervisorName)) {
                    matches.add(record);
                }
            }

            if (modified) {
                try {
                    Files.write(
                            AVAILABLE_SLOTS_FILE,
                            keepLines,
                            StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING,
                            StandardOpenOption.WRITE);
                } catch (IOException e) {
                    showErrorDialog(parent, "Failed to rewrite availability records.", e);
                }
            }

            return matches;
        } finally {
            FILE_LOCK.unlock();
        }
    }

    private static boolean equalsIgnoreCase(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return a.trim().equalsIgnoreCase(b.trim());
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private static SlotRecord recordFromFields(List<String> fields) {
        SlotRecord displayRecord = parseDisplayRecord(fields);
        if (displayRecord != null) {
            return displayRecord;
        }

        if (fields.size() >= 7) {
            String id = fields.get(0);
            String supervisorName = fields.get(1);
            LocalDate date;
            try {
                date = LocalDate.parse(fields.get(2));
            } catch (DateTimeParseException ex) {
                return null;
            }
            int startMinutes = parseInt(fields.get(3));
            int endMinutes = parseInt(fields.get(4));
            if (startMinutes < 0 || endMinutes <= startMinutes) {
                return null;
            }
            String label = combineDisplayFields(fields.get(5), fields.get(6));
            return new SlotRecord(id, supervisorName, date, startMinutes, endMinutes, label);
        }
        if (fields.size() >= 6) {
            String id = fields.get(0);
            String supervisorName = fields.get(1);
            LocalDate date;
            try {
                date = LocalDate.parse(fields.get(2));
            } catch (DateTimeParseException ex) {
                return null;
            }
            int startMinutes = parseInt(fields.get(3));
            int endMinutes = parseInt(fields.get(4));
            if (startMinutes < 0 || endMinutes <= startMinutes) {
                return null;
            }
            String label = fields.get(5);
            return new SlotRecord(id, supervisorName, date, startMinutes, endMinutes, label);
        }
        if (fields.size() >= 3) {
            SlotRecord legacy = parseLegacyRecord(fields.get(0), fields.get(1), fields.get(2));
            if (legacy != null) {
                return legacy;
            }
            return null;
        }
        return null;
    }

    private static SlotRecord parseDisplayRecord(List<String> fields) {
        if (fields.size() != 4) {
            return null;
        }
        LocalDate date = parseDisplayOnlyDate(fields.get(2));
        int[] range = parseDisplayTimeRange(fields.get(3));
        if (date == null || range == null) {
            return null;
        }
        return new SlotRecord(fields.get(0), fields.get(1), date, range[0], range[1], null);
    }

    private static LocalDate parseDisplayOnlyDate(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        String[] parts = trimmed.split("/");
        if (parts.length >= 3) {
            try {
                int dayPart = Integer.parseInt(parts[0].trim());
                int monthPart = Integer.parseInt(parts[1].trim());
                int yearPart = Integer.parseInt(parts[2].trim());
                return LocalDate.of(yearPart, monthPart, dayPart);
            } catch (NumberFormatException | DateTimeException ex) {
            }
        }

        if (parts.length < 2) {
            try {
                return LocalDate.parse(trimmed);
            } catch (DateTimeParseException ex) {
                return null;
            }
        }

        int day = parseInt(parts[0]);
        int month = parseInt(parts[1]);
        if (day <= 0 || month <= 0) {
            return null;
        }

        LocalDate today = LocalDate.now();
        for (int i = 0; i <= FUTURE_DATE_LOOKAHEAD_DAYS; i++) {
            LocalDate candidate = today.plusDays(i);
            if (candidate.getDayOfMonth() == day && candidate.getMonthValue() == month) {
                return candidate;
            }
        }
        for (int i = 1; i <= PAST_DATE_LOOKBACK_DAYS; i++) {
            LocalDate candidate = today.minusDays(i);
            if (candidate.getDayOfMonth() == day && candidate.getMonthValue() == month) {
                return candidate;
            }
        }

        try {
            return LocalDate.of(today.getYear(), month, day);
        } catch (DateTimeException ex) {
            return null;
        }
    }

    private static int[] parseDisplayTimeRange(String value) {
        if (value == null) {
            return null;
        }
        String[] parts = value.split("-");
        if (parts.length != 2) {
            return null;
        }
        int start = parseTimeToMinutes(parts[0]);
        int end = parseTimeToMinutes(parts[1]);
        if (start < 0 || end <= start) {
            return null;
        }
        return new int[]{start, end};
    }

    private static String combineDisplayFields(String dateLabel, String timeLabel) {
        String datePart = dateLabel == null ? "" : dateLabel.trim();
        String timePart = timeLabel == null ? "" : timeLabel.trim();
        if (datePart.isEmpty()) {
            return timePart;
        }
        if (timePart.isEmpty()) {
            return datePart;
        }
        return datePart + " " + timePart;
    }

    private static boolean matchesRecord(
            SlotRecord record,
            String id,
            String supervisorName,
            LocalDate date,
            int startMinutes,
            int endMinutes) {
        return equalsIgnoreCase(record.id(), id)
                && equalsIgnoreCase(record.supervisorName(), supervisorName)
                && record.date().equals(date)
                && record.startMinutes() == startMinutes
                && record.endMinutes() == endMinutes;
    }

    private static SlotRecord parseLegacyRecord(String id, String supervisorName, String label) {
        if (label == null || label.isEmpty()) {
            return null;
        }
        for (int offset = 0; offset < 7; offset++) {
            String dayString = DateBlock.getDateString(offset);
            if (!label.startsWith(dayString)) {
                continue;
            }
            String remainder = label.substring(dayString.length()).trim();
            String[] parts = remainder.split("-");
            if (parts.length != 2) {
                return null;
            }
            int startMinutes = parseTimeToMinutes(parts[0]);
            int endMinutes = parseTimeToMinutes(parts[1]);
            if (startMinutes < 0 || endMinutes <= startMinutes) {
                return null;
            }
            LocalDate date = DateBlock.getDate(offset);
            return new SlotRecord(id, supervisorName, date, startMinutes, endMinutes, label);
        }
        return null;
    }

    private static int parseTimeToMinutes(String value) {
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return -1;
        }
        String[] parts = trimmed.split(":");
        if (parts.length != 2) {
            return -1;
        }
        try {
            int hour = Integer.parseInt(parts[0].trim());
            int minute = Integer.parseInt(parts[1].trim());
            return hour * 60 + minute;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static String formatCsvLine(String id, String supervisorName, DateBlock.TimeBlock block, String label) {
        LocalDate date = DateBlock.getDate(block.dayCol);
        int startMinutes = SchedulePanel.getStartMinutes() + block.startRow * SchedulePanel.getSlotMinutes();
        int endMinutes = SchedulePanel.getStartMinutes() + block.endRow * SchedulePanel.getSlotMinutes();
        return formatCsvLine(id, supervisorName, date, startMinutes, endMinutes, label);
    }

    private static String formatCsvLine(SlotRecord record) {
        return formatCsvLine(record.id(), record.supervisorName(), record.date(), record.startMinutes(), record.endMinutes(), record.label());
    }

    private static String formatCsvLine(String id, String supervisorName, LocalDate date, int startMinutes, int endMinutes, String label) {
        String safeId = sanitizeCsvValue(id);
        String safeName = sanitizeCsvValue(supervisorName);
        String safeDisplayDate = sanitizeCsvValue(buildDisplayDate(date));
        String safeDisplayTime = sanitizeCsvValue(buildTimeRange(startMinutes, endMinutes));
        return String.join(",", safeId, safeName, safeDisplayDate, safeDisplayTime);
    }

    private static String sanitizeCsvValue(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.contains(",") || trimmed.contains("\"")) {
            trimmed = "\"" + trimmed.replace("\"", "\"\"") + "\"";
        }
        return trimmed;
    }

    private static String buildLabel(LocalDate date, int startMinutes, int endMinutes) {
        return buildDisplayDate(date) + " " + buildTimeRange(startMinutes, endMinutes);
    }

    private static String buildDisplayDate(LocalDate date) {
        return date.getDayOfMonth() + "/" + date.getMonthValue();
    }

    private static String buildTimeRange(int startMinutes, int endMinutes) {
        return formatMinutes(startMinutes) + " - " + formatMinutes(endMinutes);
    }

    private static String formatMinutes(int minutes) {
        int hrs = minutes / 60;
        int mins = minutes % 60;
        return String.format("%02d:%02d", hrs, mins);
    }

    public static final class SlotRecord {
        private final String id;
        private final String supervisorName;
        private final LocalDate date;
        private final int startMinutes;
        private final int endMinutes;
        private final String label;

        SlotRecord(String id, String supervisorName, LocalDate date, int startMinutes, int endMinutes, String label) {
            this.id = id == null ? "" : id.trim();
            this.supervisorName = supervisorName == null ? "" : supervisorName.trim();
            this.date = date;
            this.startMinutes = startMinutes;
            this.endMinutes = endMinutes;
            this.label = (label == null || label.trim().isEmpty())
                    ? buildLabel(date, startMinutes, endMinutes)
                    : label.trim();
        }

        public String id() {
            return id;
        }

        public String supervisorName() {
            return supervisorName;
        }

        public LocalDate date() {
            return date;
        }

        public int startMinutes() {
            return startMinutes;
        }

        public int endMinutes() {
            return endMinutes;
        }

        public String label() {
            return label;
        }

        public LocalDateTime startDateTime() {
            return date.atTime(startMinutes / 60, startMinutes % 60);
        }

        public LocalDateTime endDateTime() {
            return date.atTime(endMinutes / 60, endMinutes % 60);
        }
    }

    private static void showErrorDialog(Component parent, String message, Exception ex) {
        final String baseMessage = (message == null || message.trim().isEmpty())
                ? "An unexpected error occurred while processing availability."
                : message.trim();
        final String detail = (ex != null && ex.getMessage() != null && !ex.getMessage().trim().isEmpty())
                ? "\n\nDetails: " + ex.getMessage().trim()
                : "";
        final Component dialogParent = parent;
        final Runnable task = () -> JOptionPane.showMessageDialog(
                dialogParent,
                detail.isEmpty() ? baseMessage : baseMessage + detail,
                "Availability Error",
                JOptionPane.ERROR_MESSAGE);
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }
}
