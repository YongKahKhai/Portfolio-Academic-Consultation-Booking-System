import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.util.function.BiConsumer;

public class SchedulePanel extends JPanel implements Scrollable {
    private static final int START_MINUTES = 0;
    private static final int END_MINUTES = 24 * 60;
    static final int SLOT_MINUTES = 15;
    private static final int LABEL_STEP = 30;

    private static final int ROW_HEIGHT = 24;
    private static final int HEADER_HEIGHT = 36;
    private static final int TIME_COL_W = 70;
    private static final int BASE_DAY_COL_W = 140;
    private static final int CARD_CORNER_RADIUS = 28;
    private static final int BLOCK_PADDING = 4;
    private static final int CLOSE_BOX_SIZE = 14;

    private static final Color COLOR_BACKGROUND = new Color(0, 0, 0);
    private static final Color COLOR_TIME_COLUMN = new Color(18, 18, 18);
    private static final Color COLOR_TEXT = new Color(163, 163, 163);
    private static final Color COLOR_TEXT_MUTED = new Color(120, 120, 120);
    private static final Color COLOR_GRID_PRIMARY = new Color(60, 60, 60);
    private static final Color COLOR_GRID_SECONDARY = new Color(40, 40, 40);
    private static final Color COLOR_GRID_BACKGROUND = new Color(15, 15, 15);
    private static final Color COLOR_BLOCK_FILL = new Color(42, 131, 255, 150);
    private static final Color COLOR_BLOCK_FILL_ACTIVE = new Color(42, 131, 255, 210);
    private static final Color COLOR_DISABLED_ZONE = new Color(70, 70, 70, 160);
    private static final Color COLOR_BLOCK_CLOSE_BG = new Color(0, 0, 0, 150);

    private static final java.util.List<String> DAYS = Arrays.asList(
            DateBlock.getDateString(0),
            DateBlock.getDateString(1),
            DateBlock.getDateString(2),
            DateBlock.getDateString(3),
            DateBlock.getDateString(4),
            DateBlock.getDateString(5),
            DateBlock.getDateString(6)
    );

    private final java.util.List<DateBlock.TimeBlock> blocks = new ArrayList<>();
    private BiConsumer<DateBlock.TimeBlock, String> blockCreatedListener;
    private BiConsumer<DateBlock.TimeBlock, String> blockDeletedListener;
    private boolean blockCreatedThisDrag = false;

    private DateBlock.TimeBlock activeBlock = null;
    private boolean resizing = false;
    private int dragOffsetRows = 0;
    private javax.swing.Timer refreshTimer;

    static int getStartMinutes() {
        return START_MINUTES;
    }

    static int getSlotMinutes() {
        return SLOT_MINUTES;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Scheduler");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            String supervisorId = args.length > 0 ? args[0].trim() : "";
            String supervisorName = args.length > 1 ? args[1].trim() : "";

            final String recordedId = supervisorId;
            final String recordedName = supervisorName;

            SchedulePanel panel = new SchedulePanel();
            panel.setBlockCreatedListener((block, range) -> AvailabilityLogger.recordSlot(panel, recordedId, recordedName, block, range));
            panel.setBlockDeletedListener((block, range) -> AvailabilityLogger.removeSlot(panel, recordedId, recordedName, block, range));
            panel.loadPersistedBlocks(recordedId, recordedName);

            JScrollPane scroll = new JScrollPane(
                    panel,
                    JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
            );
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getViewport().setBackground(Color.BLACK);
            scroll.setBackground(Color.BLACK);

            JScrollBar verticalScrollBar = scroll.getVerticalScrollBar();
            verticalScrollBar.setUI(new DarkScrollBarUI());
            verticalScrollBar.setPreferredSize(new Dimension(14, Integer.MAX_VALUE));
            verticalScrollBar.setUnitIncrement(32);
            verticalScrollBar.setBlockIncrement(250);

            frame.setContentPane(scroll);
            frame.getContentPane().setBackground(Color.BLACK);
            frame.setMinimumSize(new Dimension(1100, 650));
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    public SchedulePanel() {
        refreshTimer = new javax.swing.Timer(15 * 60 * 1000, e -> repaint());
        refreshTimer.start();
        setBackground(COLOR_BACKGROUND);
        setForeground(COLOR_TEXT);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                Point p = toContentSpace(e.getPoint());
                int col = xToDayCol(p.x);
                int row = yToRow(p.y);
                DateBlock.TimeBlock hit = blockAt(p);

                if (hit != null) {
                    blockCreatedThisDrag = false;
                    if (isPointInCloseArea(hit, p)) {
                        blocks.remove(hit);
                        notifyBlockDeleted(hit);
                        activeBlock = null;
                        resizing = false;
                        dragOffsetRows = 0;
                        repaint();
                        blockCreatedThisDrag = false;
                        return;
                    }

                    activeBlock = hit;
                    Rectangle bounds = getBlockBoundsContent(hit);
                    int bottomY = bounds.y + bounds.height;
                    resizing = Math.abs(p.y - bottomY) <= 6;
                    if (!resizing && row >= 0) {
                        dragOffsetRows = row - hit.startRow;
                    }
                    return;
                }

                if (row < 0 || col < 0 || isSlotDisabled(col, row)) {
                    blockCreatedThisDrag = false;
                    return;
                }

                activeBlock = new DateBlock.TimeBlock(col, row, row + 1);
                blocks.add(activeBlock);
                resizing = true;
                blockCreatedThisDrag = true;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (activeBlock == null) return;

                Point p = toContentSpace(e.getPoint());
                int row = yToRow(p.y);
                if (row < 0) return;

                if (resizing) {
                    int previousEnd = activeBlock.endRow;
                    activeBlock.endRow = Math.max(activeBlock.startRow + 1, row + 1);
                    activeBlock.endRow = Math.min(activeBlock.endRow, rowsPerDay());
                    if (isRangeDisabled(activeBlock.dayCol, activeBlock.startRow, activeBlock.endRow)) {
                        activeBlock.endRow = previousEnd;
                    }
                } else {
                    int prevStart = activeBlock.startRow;
                    int prevEnd = activeBlock.endRow;
                    int prevDay = activeBlock.dayCol;

                    int span = activeBlock.durationRows();
                    activeBlock.startRow = row - dragOffsetRows;
                    activeBlock.startRow = Math.max(0, Math.min(activeBlock.startRow, rowsPerDay() - span));
                    activeBlock.endRow = activeBlock.startRow + span;

                    int col = xToDayCol(p.x);
                    if (col >= 0) activeBlock.dayCol = col;

                    if (isRangeDisabled(activeBlock.dayCol, activeBlock.startRow, activeBlock.endRow)) {
                        activeBlock.startRow = prevStart;
                        activeBlock.endRow = prevEnd;
                        activeBlock.dayCol = prevDay;
                    }
                }
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                resizing = false;
                dragOffsetRows = 0;
                if (blockCreatedThisDrag && activeBlock != null) {
                    notifyBlockCreated(activeBlock);
                }
                blockCreatedThisDrag = false;
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);

        addMouseWheelListener(e -> {
            int rotation = e.getWheelRotation();
            Container parent = getParent();
            if (parent instanceof JViewport viewport) {
                JScrollPane scrollPane = (JScrollPane) viewport.getParent();
                JScrollBar bar = scrollPane.getVerticalScrollBar();
                bar.setValue(bar.getValue() + rotation * ROW_HEIGHT);
            }
        });

        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "deleteBlock");
        getActionMap().put("deleteBlock", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (activeBlock != null) {
                    blocks.remove(activeBlock);
                    notifyBlockDeleted(activeBlock);
                    activeBlock = null;
                    resizing = false;
                    dragOffsetRows = 0;
                    repaint();
                }
            }
        });
    }

    public void setBlockCreatedListener(BiConsumer<DateBlock.TimeBlock, String> listener) {
        this.blockCreatedListener = listener;
    }

    public void setBlockDeletedListener(BiConsumer<DateBlock.TimeBlock, String> listener) {
        this.blockDeletedListener = listener;
    }

    public void loadPersistedBlocks(String supervisorId, String supervisorName) {
        java.util.List<AvailabilityLogger.SlotRecord> records = AvailabilityLogger.loadSlots(this, supervisorId, supervisorName);
        if (records == null) {
            return;
        }
        blocks.clear();
        activeBlock = null;
        resizing = false;
        dragOffsetRows = 0;
        for (AvailabilityLogger.SlotRecord record : records) {
            long offset = ChronoUnit.DAYS.between(DateBlock.getDate(0), record.date());
            if (offset < 0 || offset >= DAYS.size()) {
                continue;
            }
            int dayCol = (int) offset;
            int startRow = Math.max(0, (record.startMinutes() - START_MINUTES) / SLOT_MINUTES);
            int endRow = Math.max(startRow + 1, (record.endMinutes() - START_MINUTES) / SLOT_MINUTES);
            int maxRows = rowsPerDay();
            startRow = Math.min(startRow, maxRows - 1);
            endRow = Math.min(Math.max(endRow, startRow + 1), maxRows);
            DateBlock.TimeBlock block = new DateBlock.TimeBlock(dayCol, startRow, endRow);
            blocks.add(block);
        }
        revalidate();
        repaint();
    }

    private void notifyBlockCreated(DateBlock.TimeBlock block) {
        if (blockCreatedListener == null) {
            return;
        }
        DateBlock.TimeBlock snapshot = new DateBlock.TimeBlock(block.dayCol, block.startRow, block.endRow);
        blockCreatedListener.accept(snapshot, buildRangeLabel(snapshot));
    }

    private void notifyBlockDeleted(DateBlock.TimeBlock block) {
        if (blockDeletedListener == null) {
            return;
        }
        DateBlock.TimeBlock snapshot = new DateBlock.TimeBlock(block.dayCol, block.startRow, block.endRow);
        blockDeletedListener.accept(snapshot, buildRangeLabel(snapshot));
    }

    private String buildRangeLabel(DateBlock.TimeBlock block) {
        String dayLabel = (block.dayCol >= 0 && block.dayCol < DAYS.size()) ? DAYS.get(block.dayCol) : "";
        String timeRange = formatBlockTime(block);
        return dayLabel.isEmpty() ? timeRange : dayLabel + " " + timeRange;
    }

    private Point toContentSpace(Point p) {
        Insets insets = getInsets();
        return new Point(p.x - insets.left, p.y - insets.top - HEADER_HEIGHT);
    }

    private Rectangle toContentSpace(Rectangle rect) {
        Insets insets = getInsets();
        return new Rectangle(rect.x - insets.left, rect.y - insets.top - HEADER_HEIGHT, rect.width, rect.height);
    }

    private int rowsPerDay() {
        return (END_MINUTES - START_MINUTES) / SLOT_MINUTES;
    }

    private int rowToY(int row) {
        return HEADER_HEIGHT + row * ROW_HEIGHT;
    }

    private int yToRow(int y) {
        int adjusted = y - HEADER_HEIGHT;
        if (adjusted < 0) return -1;
        return adjusted / ROW_HEIGHT;
    }

    private int xToDayCol(int x) {
        int left = TIME_COL_W;
        int width = getDayColumnWidth();
        if (x < left) return -1;

        int col = (x - left) / width;
        return col >= DAYS.size() ? -1 : col;
    }

    private int getDayColumnWidth() {
        int available = getWidth() - TIME_COL_W - getInsets().left - getInsets().right;
        return Math.max(BASE_DAY_COL_W, available / DAYS.size());
    }

    private boolean isSlotDisabled(int col, int row) {
        if (col < 0 || col >= DAYS.size() || row < 0 || row >= rowsPerDay()) {
            return true;
        }

        LocalDate date = LocalDate.now().plusDays(col);
        if (isWeekend(date)) {
            return true;
        }

        LocalDate today = LocalDate.now();
        if (date.isEqual(today)) {
            int slotStartMinutes = START_MINUTES + row * SLOT_MINUTES;
            int nowMinutes = LocalTime.now().getHour() * 60 + LocalTime.now().getMinute();
            return slotStartMinutes < nowMinutes;
        }

        return false;
    }

    private boolean isRangeDisabled(int col, int startRow, int endRow) {
        if (col < 0 || col >= DAYS.size()) return true;
        for (int row = startRow; row < endRow; row++) {
            if (isSlotDisabled(col, row)) {
                return true;
            }
        }
        return false;
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    private DateBlock.TimeBlock blockAt(Point p) {
        for (int i = blocks.size() - 1; i >= 0; i--) {
            DateBlock.TimeBlock block = blocks.get(i);
            if (getBlockBoundsContent(block).contains(p)) {
                return block;
            }
        }
        return null;
    }

    private boolean isPointInCloseArea(DateBlock.TimeBlock block, Point p) {
        if (block == null) return false;
        Rectangle close = getCloseBoundsContent(block);
        return close.width > 0 && close.height > 0 && close.contains(p);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(COLOR_BACKGROUND);
        g2.fillRect(0, 0, getWidth(), getHeight());

        paintGrid(g2);
        paintTimeColumn(g2);
        paintHeader(g2);
        paintBlocks(g2);

        g2.dispose();
    }

    private void paintHeader(Graphics2D g2) {
        Insets insets = getInsets();
        int x = TIME_COL_W + insets.left;
        int width = getDayColumnWidth();

        g2.setColor(COLOR_TEXT_MUTED);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14f));

        for (int i = 0; i < DAYS.size(); i++) {
            String day = DAYS.get(i);
            Rectangle bounds = new Rectangle(x + i * width, insets.top, width, HEADER_HEIGHT);
            drawCenteredString(g2, day, bounds);
        }
    }

    private void paintTimeColumn(Graphics2D g2) {
        Insets insets = getInsets();
        int height = HEADER_HEIGHT + rowsPerDay() * ROW_HEIGHT;

        g2.setColor(COLOR_TIME_COLUMN);
        g2.fillRoundRect(insets.left, insets.top, TIME_COL_W, height, CARD_CORNER_RADIUS, CARD_CORNER_RADIUS);

        g2.setColor(COLOR_TEXT);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 12f));
        FontMetrics metrics = g2.getFontMetrics();

        for (int minutes = START_MINUTES; minutes <= END_MINUTES; minutes += LABEL_STEP) {
            int row = (minutes - START_MINUTES) / SLOT_MINUTES;
            int top = rowToY(row) + insets.top;
            String label = formatTime(minutes);
            int baseline = top + (ROW_HEIGHT - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(label, insets.left + 12, baseline);
        }
    }

    private void paintGrid(Graphics2D g2) {
        Insets insets = getInsets();
        int x = TIME_COL_W + insets.left;
        int y = HEADER_HEIGHT + insets.top;
        int width = getDayColumnWidth();
        int height = rowsPerDay() * ROW_HEIGHT;

        g2.setColor(COLOR_GRID_BACKGROUND);
        g2.fillRoundRect(x, insets.top, width * DAYS.size(), height + HEADER_HEIGHT, CARD_CORNER_RADIUS, CARD_CORNER_RADIUS);

        paintDisabledZones(g2, x, y, width, height);

        g2.setColor(COLOR_GRID_PRIMARY);
        for (int row = 0; row <= rowsPerDay(); row += LABEL_STEP / SLOT_MINUTES) {
            int yRow = y + row * ROW_HEIGHT;
            g2.drawLine(x, yRow, x + width * DAYS.size(), yRow);
        }

        g2.setColor(COLOR_GRID_SECONDARY);
        for (int row = 0; row <= rowsPerDay(); row++) {
            int yRow = y + row * ROW_HEIGHT;
            g2.drawLine(x, yRow, x + width * DAYS.size(), yRow);
        }

        g2.setColor(COLOR_GRID_PRIMARY);
        for (int col = 0; col <= DAYS.size(); col++) {
            int xCol = x + col * width;
            g2.drawLine(xCol, y, xCol, y + height);
        }
    }

    private void paintDisabledZones(Graphics2D g2, int baseX, int baseY, int dayWidth, int totalHeight) {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        int nowMinutes = now.getHour() * 60 + now.getMinute();

        for (int col = 0; col < DAYS.size(); col++) {
            int columnX = baseX + col * dayWidth;
            LocalDate date = today.plusDays(col);

            if (isWeekend(date)) {
                g2.setColor(COLOR_DISABLED_ZONE);
                g2.fillRect(columnX, baseY, dayWidth, totalHeight);
                continue;
            }

            if (date.isEqual(today)) {
                int elapsedMinutes = nowMinutes - START_MINUTES;
                if (elapsedMinutes > 0) {
                    double rowsCovered = elapsedMinutes / (double) SLOT_MINUTES;
                    int disabledHeight = (int) Math.min(totalHeight, Math.ceil(rowsCovered * ROW_HEIGHT));
                    disabledHeight = Math.max(0, disabledHeight);
                    if (disabledHeight > 0) {
                        g2.setColor(COLOR_DISABLED_ZONE);
                        g2.fillRect(columnX, baseY, dayWidth, disabledHeight);
                    }
                }
            }
        }
    }

    private void paintBlocks(Graphics2D g2) {
        for (DateBlock.TimeBlock block : blocks) {
            Rectangle bounds = getBlockBounds(block);
            if (bounds.height <= 0) continue;

            g2.setColor(block == activeBlock ? COLOR_BLOCK_FILL_ACTIVE : COLOR_BLOCK_FILL);
            RoundRectangle2D r = new RoundRectangle2D.Float(bounds.x, bounds.y, bounds.width, bounds.height, CARD_CORNER_RADIUS, CARD_CORNER_RADIUS);
            g2.fill(r);

            int textBaseX = bounds.x + BLOCK_PADDING + 8;
            g2.setColor(Color.WHITE);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14f));
            g2.drawString("Class", textBaseX, bounds.y + 24);
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 12f));
            g2.drawString("Lecturer", textBaseX, bounds.y + 42);
            g2.drawString(formatBlockTime(block), textBaseX, bounds.y + 60);

            drawBlockCloseControl(g2, block, bounds);
        }
    }

    private void drawBlockCloseControl(Graphics2D g2, DateBlock.TimeBlock block, Rectangle bounds) {
        Rectangle close = computeCloseBounds(bounds);
        if (close.width <= 0 || close.height <= 0) {
            return;
        }

        g2.setColor(COLOR_BLOCK_CLOSE_BG);
        g2.fillRoundRect(close.x, close.y, close.width, close.height, close.width, close.height);

        int size = close.width;
        int inset = Math.max(3, size / 3);
        java.awt.Stroke oldStroke = g2.getStroke();
        float strokeWidth = Math.max(1.2f, size / 6f);
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Color.WHITE);
        g2.drawLine(close.x + inset, close.y + inset, close.x + size - inset, close.y + size - inset);
        g2.drawLine(close.x + inset, close.y + size - inset, close.x + size - inset, close.y + inset);
        g2.setStroke(oldStroke);
    }

    private Rectangle getBlockBounds(DateBlock.TimeBlock block) {
        Insets insets = getInsets();
        int width = getDayColumnWidth();
        int x = TIME_COL_W + insets.left + block.dayCol * width + BLOCK_PADDING;
        int y = HEADER_HEIGHT + insets.top + block.startRow * ROW_HEIGHT + BLOCK_PADDING;
        int w = Math.max(0, width - BLOCK_PADDING * 2);
        int h = Math.max(0, block.durationRows() * ROW_HEIGHT - BLOCK_PADDING * 2);
        return new Rectangle(x, y, w, h);
    }

    private Rectangle getBlockBoundsContent(DateBlock.TimeBlock block) {
        return toContentSpace(getBlockBounds(block));
    }

    private Rectangle getCloseBounds(DateBlock.TimeBlock block) {
        return computeCloseBounds(getBlockBounds(block));
    }

    private Rectangle getCloseBoundsContent(DateBlock.TimeBlock block) {
        return toContentSpace(getCloseBounds(block));
    }

    private Rectangle computeCloseBounds(Rectangle bounds) {
        int usableWidth = bounds.width - BLOCK_PADDING * 2;
        int usableHeight = bounds.height - BLOCK_PADDING * 2;
        if (usableWidth <= 0 || usableHeight <= 0) {
            return new Rectangle(bounds.x, bounds.y, 0, 0);
        }
        int size = Math.min(CLOSE_BOX_SIZE, Math.min(usableWidth, usableHeight));
        int closeX = bounds.x + bounds.width - size - BLOCK_PADDING;
        int closeY = bounds.y + BLOCK_PADDING;
        return new Rectangle(closeX, closeY, size, size);
    }

    private void drawCenteredString(Graphics2D g2, String text, Rectangle bounds) {
        Font font = g2.getFont();
        FontMetrics metrics = g2.getFontMetrics(font);
        int x = bounds.x + (bounds.width - metrics.stringWidth(text)) / 2;
        int y = bounds.y + ((bounds.height - metrics.getHeight()) / 2) + metrics.getAscent();
        g2.drawString(text, x, y);
    }

    private String formatTime(int minutes) {
        int hrs = minutes / 60;
        int mins = minutes % 60;
        return String.format("%02d:%02d", hrs, mins);
    }

    private String formatBlockTime(DateBlock.TimeBlock block) {
        int startMinutes = START_MINUTES + block.startRow * SLOT_MINUTES;
        int endMinutes = START_MINUTES + block.endRow * SLOT_MINUTES;
        return formatTime(startMinutes) + " - " + formatTime(endMinutes);
    }

    @Override
    public Dimension getPreferredSize() {
        Insets insets = getInsets();
        int height = HEADER_HEIGHT + rowsPerDay() * ROW_HEIGHT + insets.top + insets.bottom;
        int width = TIME_COL_W + getDayColumnWidth() * DAYS.size() + insets.left + insets.right;
        return new Dimension(width, height);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? ROW_HEIGHT : getDayColumnWidth();
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        int dayColW = getDayColumnWidth();
        return orientation == SwingConstants.VERTICAL
                ? Math.max(ROW_HEIGHT, visibleRect.height - ROW_HEIGHT)
                : Math.max(dayColW, visibleRect.width - dayColW);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }

    private static String promptForValue(Component parent, String message) {
        String value = JOptionPane.showInputDialog(parent, message);
        return value == null ? "" : value.trim();
    }
}
