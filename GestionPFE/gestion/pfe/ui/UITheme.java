package gestion.pfe.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class UITheme {
    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    public static final Color SECONDARY = new Color(30, 64, 175);
    public static final Color SECONDARY_HOVER = new Color(30, 58, 138);
    public static final Color SUCCESS = new Color(16, 185, 129);
    public static final Color SUCCESS_HOVER = new Color(5, 150, 105);
    public static final Color WARNING = new Color(245, 158, 11);
    public static final Color WARNING_HOVER = new Color(217, 119, 6);
    public static final Color DANGER = new Color(239, 68, 68);
    public static final Color DANGER_HOVER = new Color(220, 38, 38);
    public static final Color BACKGROUND = new Color(248, 250, 252);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color BORDER_FOCUS = new Color(147, 197, 253);
    public static final Color TABLE_ALT_ROW = new Color(248, 250, 252);
    public static final Color TABLE_SELECTED = new Color(219, 234, 254);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    public static void styleComponent(JComponent c) {
        c.setFont(FONT_BODY);
        c.setForeground(TEXT_PRIMARY);
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.setSelectionBackground(TABLE_SELECTED);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setShowGrid(true);
        table.setShowVerticalLines(false);
        table.setBackground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                }
                if (c instanceof JLabel) {
                    JLabel lbl = (JLabel) c;
                    lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
        table.setDefaultRenderer(Double.class, renderer);
    }

    public static class ModernButton extends JButton {
        private Color baseBg;
        private Color hoverBg;
        private Color pressBg;
        private boolean isHover = false;
        private boolean isPressed = false;
        private int radius = 8;
        private String type;

        public ModernButton(String text, String type) {
            super(text);
            this.type = type;
            setFont(FONT_BODY_BOLD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            if ("secondary".equalsIgnoreCase(type)) {
                baseBg = Color.WHITE;
                hoverBg = new Color(241, 245, 249);
                pressBg = new Color(226, 232, 240);
                setForeground(TEXT_PRIMARY);
            } else if ("success".equalsIgnoreCase(type)) {
                baseBg = SUCCESS;
                hoverBg = SUCCESS_HOVER;
                pressBg = new Color(4, 120, 87);
                setForeground(Color.WHITE);
            } else if ("warning".equalsIgnoreCase(type)) {
                baseBg = WARNING;
                hoverBg = WARNING_HOVER;
                pressBg = new Color(180, 83, 9);
                setForeground(Color.WHITE);
            } else if ("danger".equalsIgnoreCase(type)) {
                baseBg = DANGER;
                hoverBg = DANGER_HOVER;
                pressBg = new Color(185, 28, 28);
                setForeground(Color.WHITE);
            } else {
                baseBg = PRIMARY;
                hoverBg = PRIMARY_HOVER;
                pressBg = new Color(30, 58, 138);
                setForeground(Color.WHITE);
            }

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHover = false;
                    isPressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    isPressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    isPressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color currentBg = baseBg;
            if (isPressed) {
                currentBg = pressBg;
            } else if (isHover) {
                currentBg = hoverBg;
            }

            g2d.setColor(currentBg);
            g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius, radius));

            if ("secondary".equalsIgnoreCase(type)) {
                g2d.setColor(BORDER);
                g2d.setStroke(new BasicStroke(1.2f));
                g2d.draw(new RoundRectangle2D.Double(0.6, 0.6, getWidth() - 1.2, getHeight() - 1.2, radius, radius));
            }

            super.paintComponent(g2d);
            g2d.dispose();
        }
    }

    public static class ModernTextField extends JTextField {
        private int radius = 8;
        private Color borderColor = BORDER;

        public ModernTextField(int columns) {
            super(columns);
            init();
        }

        public ModernTextField(String text) {
            super(text);
            init();
        }

        public ModernTextField() {
            super();
            init();
        }

        private void init() {
            setOpaque(false);
            setFont(FONT_BODY);
            setForeground(TEXT_PRIMARY);
            setCaretColor(PRIMARY);
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

            addFocusListener(new FocusListener() {
                @Override
                public void focusGained(FocusEvent e) {
                    borderColor = PRIMARY;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    borderColor = BORDER;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.WHITE);
            g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius, radius));
            super.paintComponent(g2d);
            g2d.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(borderColor);
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.draw(new RoundRectangle2D.Double(0.75, 0.75, getWidth() - 1.5, getHeight() - 1.5, radius, radius));
            g2d.dispose();
        }
    }

    public static class ModernCard extends JPanel {
        private int radius = 12;

        public ModernCard() {
            super();
            setOpaque(false);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.setColor(getBackground());
            g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius, radius));

            g2d.setColor(BORDER);
            g2d.setStroke(new BasicStroke(1f));
            g2d.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, radius, radius));

            g2d.dispose();
            super.paintComponent(g);
        }
    }
}
