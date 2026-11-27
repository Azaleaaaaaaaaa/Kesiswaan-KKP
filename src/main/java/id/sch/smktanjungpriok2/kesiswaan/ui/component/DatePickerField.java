package id.sch.smktanjungpriok2.kesiswaan.ui.component;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Komponen pemilih tanggal visual modern bergaya FlatLaf.
 * Menampilkan tanggal berformat bahasa Indonesia dan pop-up kalender bulanan interaktif.
 */
public class DatePickerField extends JPanel {

    private static final Locale LOCALE_ID = new Locale("id", "ID");
    private static final DateTimeFormatter FORMATTER_LONG = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", LOCALE_ID);
    private static final DateTimeFormatter FORMATTER_MONTH_YEAR = DateTimeFormatter.ofPattern("MMMM yyyy", LOCALE_ID);

    private LocalDate selectedDate;
    private LocalDate maxDate;
    private Consumer<LocalDate> onDateChanged;

    private final JLabel lblText;
    private final JLabel lblIcon;
    private JPopupMenu popupMenu;

    public DatePickerField() {
        this(LocalDate.now());
    }

    public DatePickerField(LocalDate initialDate) {
        this.selectedDate = initialDate != null ? initialDate : LocalDate.now();
        this.maxDate = LocalDate.now(); // default tidak boleh masa depan

        setLayout(new BorderLayout(8, 0));
        setOpaque(true);
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(210, 36));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true),
                new EmptyBorder(0, 12, 0, 10)));
        putClientProperty(FlatClientProperties.STYLE, "arc: 10");

        lblText = new JLabel(formatDate(selectedDate));
        lblText.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        lblText.setForeground(UiTheme.ON_SURFACE);
        add(lblText, BorderLayout.CENTER);

        lblIcon = new JLabel(UiTheme.icon("calendar_today", 16, UiTheme.PRIMARY));
        add(lblIcon, BorderLayout.EAST);

        MouseAdapter clickListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled()) {
                    showCalendarPopup();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(UiTheme.SURFACE_CONTAINER_LOW);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(Color.WHITE);
                }
            }
        };

        addMouseListener(clickListener);
        lblText.addMouseListener(clickListener);
        lblIcon.addMouseListener(clickListener);
    }

    public LocalDate getDate() {
        return selectedDate;
    }

    public String getDateString() {
        return selectedDate != null ? selectedDate.toString() : "";
    }

    public void setDate(LocalDate date) {
        if (date == null) return;
        this.selectedDate = date;
        lblText.setText(formatDate(date));
    }

    public void setMaxDate(LocalDate maxDate) {
        this.maxDate = maxDate;
    }

    public void setOnDateChanged(Consumer<LocalDate> onDateChanged) {
        this.onDateChanged = onDateChanged;
    }

    private String formatDate(LocalDate date) {
        if (date == null) return "-";
        return date.format(FORMATTER_LONG);
    }

    private void showCalendarPopup() {
        popupMenu = new JPopupMenu();
        popupMenu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        popupMenu.setBackground(Color.WHITE);
        popupMenu.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        CalendarPopupPanel panel = new CalendarPopupPanel(selectedDate, maxDate, date -> {
            setDate(date);
            popupMenu.setVisible(false);
            if (onDateChanged != null) {
                onDateChanged.accept(date);
            }
        });

        popupMenu.add(panel);
        popupMenu.show(this, 0, getHeight() + 4);
    }

    /**
     * Panel isi pop-up kalender bulanan interaktif.
     */
    private static class CalendarPopupPanel extends JPanel {
        private YearMonth currentMonth;
        private final LocalDate maxDate;
        private final LocalDate initiallySelectedDate;
        private final Consumer<LocalDate> selectionCallback;

        private final JLabel lblMonthYear;
        private final JPanel daysGrid;
        private final JButton btnNext;

        public CalendarPopupPanel(LocalDate selectedDate, LocalDate maxDate, Consumer<LocalDate> callback) {
            this.initiallySelectedDate = selectedDate;
            this.currentMonth = YearMonth.from(selectedDate);
            this.maxDate = maxDate;
            this.selectionCallback = callback;

            setLayout(new BorderLayout(0, 10));
            setOpaque(false);
            setPreferredSize(new Dimension(280, 290));

            // 1. Header: Navigasi Bulan & Tahun
            JPanel header = new JPanel(new BorderLayout(8, 0));
            header.setOpaque(false);

            JButton btnPrev = new JButton("<");
            styleNavButton(btnPrev);
            btnPrev.addActionListener(e -> {
                currentMonth = currentMonth.minusMonths(1);
                updateCalendar();
            });

            lblMonthYear = new JLabel("", SwingConstants.CENTER);
            lblMonthYear.setFont(UiTheme.font(Font.BOLD, 13f));
            lblMonthYear.setForeground(UiTheme.PRIMARY);

            btnNext = new JButton(">");
            styleNavButton(btnNext);
            btnNext.addActionListener(e -> {
                YearMonth next = currentMonth.plusMonths(1);
                if (maxDate == null || !next.atDay(1).isAfter(maxDate)) {
                    currentMonth = next;
                    updateCalendar();
                }
            });

            header.add(btnPrev, BorderLayout.WEST);
            header.add(lblMonthYear, BorderLayout.CENTER);
            header.add(btnNext, BorderLayout.EAST);
            add(header, BorderLayout.NORTH);

            // 2. Center: Header Nama Hari + Grid 7x6 Tanggal
            JPanel centerPanel = new JPanel(new BorderLayout(0, 4));
            centerPanel.setOpaque(false);

            // Header Hari: Sen, Sel, Rab, Kam, Jum, Sab, Min
            JPanel weekDaysPanel = new JPanel(new GridLayout(1, 7, 2, 0));
            weekDaysPanel.setOpaque(false);
            String[] dayNames = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
            for (String dayName : dayNames) {
                JLabel l = new JLabel(dayName, SwingConstants.CENTER);
                l.setFont(UiTheme.font(Font.BOLD, 10.5f));
                l.setForeground(dayName.equals("Min") ? UiTheme.DANGER : UiTheme.OUTLINE);
                weekDaysPanel.add(l);
            }
            centerPanel.add(weekDaysPanel, BorderLayout.NORTH);

            daysGrid = new JPanel(new GridLayout(6, 7, 3, 3));
            daysGrid.setOpaque(false);
            centerPanel.add(daysGrid, BorderLayout.CENTER);

            add(centerPanel, BorderLayout.CENTER);

            // 3. Footer: Tombol Pintasan "Hari Ini"
            JPanel footer = new JPanel(new BorderLayout());
            footer.setOpaque(false);
            footer.setBorder(new EmptyBorder(6, 0, 0, 0));

            JButton btnToday = new JButton("Hari Ini");
            btnToday.setFont(UiTheme.font(Font.BOLD, 11.5f));
            btnToday.setForeground(UiTheme.PRIMARY);
            btnToday.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
            btnToday.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnToday.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0");
            btnToday.setPreferredSize(new Dimension(10, 28));
            btnToday.addActionListener(e -> {
                LocalDate today = LocalDate.now();
                if (selectionCallback != null) {
                    selectionCallback.accept(today);
                }
            });
            footer.add(btnToday, BorderLayout.CENTER);

            add(footer, BorderLayout.SOUTH);

            updateCalendar();
        }

        private void styleNavButton(JButton b) {
            b.setFont(UiTheme.font(Font.BOLD, 12f));
            b.setPreferredSize(new Dimension(30, 28));
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.setForeground(UiTheme.ON_SURFACE);
            b.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
            b.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0");
        }

        private void updateCalendar() {
            lblMonthYear.setText(currentMonth.format(FORMATTER_MONTH_YEAR));

            // Update status tombol next
            if (maxDate != null) {
                YearMonth maxMonth = YearMonth.from(maxDate);
                btnNext.setEnabled(!currentMonth.isAfter(maxMonth) && !currentMonth.equals(maxMonth));
            }

            daysGrid.removeAll();

            LocalDate firstDayOfMonth = currentMonth.atDay(1);
            int lengthOfMonth = currentMonth.lengthOfMonth();

            // Day of week: Monday=1 ... Sunday=7
            int firstDayOfWeekValue = firstDayOfMonth.getDayOfWeek().getValue(); // 1..7 (Senin=1)
            int leadBlanks = firstDayOfWeekValue - 1;

            LocalDate today = LocalDate.now();

            // Slot sebelum tanggal 1 (bulan sebelumnya)
            LocalDate prevMonthEnd = firstDayOfMonth.minusDays(1);
            int prevMonthDays = prevMonthEnd.getDayOfMonth();
            for (int i = 0; i < leadBlanks; i++) {
                int dayNum = prevMonthDays - leadBlanks + 1 + i;
                JLabel blank = new JLabel(String.valueOf(dayNum), SwingConstants.CENTER);
                blank.setFont(UiTheme.font(Font.PLAIN, 11f));
                blank.setForeground(UiTheme.hex("#CBD5E1")); // Muted
                daysGrid.add(blank);
            }

            // Tanggal 1 s/d selesai pada bulan ini
            for (int day = 1; day <= lengthOfMonth; day++) {
                LocalDate date = currentMonth.atDay(day);
                boolean isSelected = date.equals(initiallySelectedDate);
                boolean isToday = date.equals(today);
                boolean isFuture = maxDate != null && date.isAfter(maxDate);

                JButton dayBtn = new JButton(String.valueOf(day)) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        if (isSelected) {
                            g2.setColor(UiTheme.PRIMARY);
                            g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                        } else if (isToday) {
                            g2.setColor(UiTheme.SURFACE_CONTAINER_HIGH);
                            g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                            g2.setColor(UiTheme.PRIMARY);
                            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
                        }
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };

                dayBtn.setFont(UiTheme.font(isSelected || isToday ? Font.BOLD : Font.PLAIN, 11.5f));
                dayBtn.setContentAreaFilled(false);
                dayBtn.setBorderPainted(false);
                dayBtn.setFocusPainted(false);
                dayBtn.setMargin(new Insets(0, 0, 0, 0));

                if (isSelected) {
                    dayBtn.setForeground(Color.WHITE);
                } else if (isFuture) {
                    dayBtn.setForeground(UiTheme.hex("#CBD5E1"));
                    dayBtn.setEnabled(false);
                } else if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    dayBtn.setForeground(UiTheme.DANGER);
                } else {
                    dayBtn.setForeground(UiTheme.ON_SURFACE);
                }

                if (!isFuture) {
                    dayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    dayBtn.addActionListener(e -> {
                        if (selectionCallback != null) {
                            selectionCallback.accept(date);
                        }
                    });
                }

                daysGrid.add(dayBtn);
            }

            // Slot sesudah tanggal selesai (bulan berikutnya hingga total 42 slot = 6 baris)
            int totalSlots = leadBlanks + lengthOfMonth;
            int trailingBlanks = 42 - totalSlots;
            for (int i = 1; i <= trailingBlanks; i++) {
                JLabel blank = new JLabel(String.valueOf(i), SwingConstants.CENTER);
                blank.setFont(UiTheme.font(Font.PLAIN, 11f));
                blank.setForeground(UiTheme.hex("#CBD5E1")); // Muted
                daysGrid.add(blank);
            }

            daysGrid.revalidate();
            daysGrid.repaint();
        }
    }
}
