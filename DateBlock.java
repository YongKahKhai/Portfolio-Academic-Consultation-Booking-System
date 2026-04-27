import java.time.LocalDate;

class DateBlock {
    private static final LocalDate BASE_DATE = LocalDate.now();
    private static final String[] DATE_IN_SHORT_FORM = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    public static String getDateString(int offset) {
        LocalDate currentDate = getDate(offset);
        int day = currentDate.getDayOfMonth();
        int month = currentDate.getMonthValue();
        String formatDate = day + "/" + month;

        int dayIndex = currentDate.getDayOfWeek().getValue() - 1;
        String outp = " (" + DATE_IN_SHORT_FORM[dayIndex] + ")";

        return formatDate + outp;
    }

    public static LocalDate getDate(int offset) {
        return BASE_DATE.plusDays(offset);
    }

    public static class TimeBlock {
        public int dayCol;
        public int startRow;
        public int endRow;

        public TimeBlock(int dayCol, int startRow, int endRow) {
            this.dayCol = dayCol;
            this.startRow = startRow;
            this.endRow = Math.max(startRow + 1, endRow);
        }

        public int durationRows() {
            return endRow - startRow;
        }
    }
}
