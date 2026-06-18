package gestion.pfe.ui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

public class MultiDatePickerDialog extends JDialog {
    private Set<LocalDate> selectedDates = new TreeSet<>();
    private YearMonth currentMonth;

    private JLabel lblMonthYear;
    private JPanel gridPanel;
    private JLabel lblSelectionSummary;
    private boolean validated = false;

    public MultiDatePickerDialog(Frame owner, String initialDatesStr) {
        super(owner, "Sélection des jours de soutenance", true);
        setSize(450, 480);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        if (initialDatesStr != null && !initialDatesStr.trim().isEmpty()) {
            String[] parts = initialDatesStr.split(",");
            for (String part : parts) {
                try {
                    selectedDates.add(LocalDate.parse(part.trim()));
                } catch (Exception ignored) {}
            }
        }

        if (!selectedDates.isEmpty()) {
            currentMonth = YearMonth.from(selectedDates.iterator().next());
        } else {
            currentMonth = YearMonth.now();
        }

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.setBackground(new Color(240, 244, 248));

        JButton btnPrev = new JButton("<");
        btnPrev.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrev.setFocusPainted(false);
        btnPrev.addActionListener(e -> changeMonth(-1));

        JButton btnNext = new JButton(">");
        btnNext.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnNext.setFocusPainted(false);
        btnNext.addActionListener(e -> changeMonth(1));

        lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblMonthYear.setForeground(new Color(26, 54, 93));

        topPanel.add(btnPrev, BorderLayout.WEST);
        topPanel.add(lblMonthYear, BorderLayout.CENTER);
        topPanel.add(btnNext, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        JPanel weekPanel = new JPanel(new GridLayout(1, 7, 5, 5));
        String[] daysOfWeek = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        for (String day : daysOfWeek) {
            JLabel lbl = new JLabel(day, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(new Color(100, 110, 120));
            weekPanel.add(lbl);
        }
        centerPanel.add(weekPanel, BorderLayout.NORTH);

        gridPanel = new JPanel(new GridLayout(6, 7, 5, 5));
        centerPanel.add(gridPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        lblSelectionSummary = new JLabel("0 jour(s) sélectionné(s)", SwingConstants.LEFT);
        lblSelectionSummary.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        bottomPanel.add(lblSelectionSummary, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        JButton btnClear = new JButton("Tout effacer");
        btnClear.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnClear.setBackground(new Color(220, 53, 69));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFocusPainted(false);
        btnClear.addActionListener(e -> {
            selectedDates.clear();
            updateCalendar();
        });

        JButton btnCancel = new JButton("Annuler");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());

        JButton btnValidate = new JButton("Valider");
        btnValidate.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnValidate.setBackground(new Color(40, 167, 69));
        btnValidate.setForeground(Color.WHITE);
        btnValidate.setFocusPainted(false);
        btnValidate.addActionListener(e -> {
            validated = true;
            dispose();
        });

        btnPanel.add(btnClear);
        btnPanel.add(btnCancel);
        btnPanel.add(btnValidate);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        updateCalendar();
    }

    private void changeMonth(int offset) {
        currentMonth = currentMonth.plusMonths(offset);
        updateCalendar();
    }

    private void updateCalendar() {

        String monthName = currentMonth.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRENCH);
        monthName = monthName.substring(0, 1).toUpperCase() + monthName.substring(1);
        lblMonthYear.setText(monthName + " " + currentMonth.getYear());

        gridPanel.removeAll();

        LocalDate firstOfMonth = currentMonth.atDay(1);
        int dayOfWeekVal = firstOfMonth.getDayOfWeek().getValue();
        int daysInMonth = currentMonth.lengthOfMonth();

        for (int i = 1; i < dayOfWeekVal; i++) {
            gridPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            JButton btn = new JButton(String.valueOf(day));
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btn.setFocusPainted(false);
            btn.setMargin(new Insets(2, 2, 2, 2));

            if (selectedDates.contains(date)) {
                btn.setBackground(new Color(26, 54, 93));
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(Color.WHITE);
                btn.setForeground(Color.BLACK);
            }

            btn.addActionListener(e -> {
                if (selectedDates.contains(date)) {
                    selectedDates.remove(date);
                    btn.setBackground(Color.WHITE);
                    btn.setForeground(Color.BLACK);
                } else {
                    selectedDates.add(date);
                    btn.setBackground(new Color(26, 54, 93));
                    btn.setForeground(Color.WHITE);
                }
                updateSummary();
            });

            gridPanel.add(btn);
        }

        int totalCells = (dayOfWeekVal - 1) + daysInMonth;
        for (int i = totalCells; i < 42; i++) {
            gridPanel.add(new JLabel(""));
        }

        updateSummary();

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void updateSummary() {
        int count = selectedDates.size();
        lblSelectionSummary.setText(count + " jour(s) sélectionné(s)");
    }

    public boolean isValidated() {
        return validated;
    }

    public String getSelectedDatesStr() {
        List<String> list = new ArrayList<>();
        for (LocalDate date : selectedDates) {
            list.add(date.toString());
        }
        return String.join(",", list);
    }
}
