package gestion.pfe.ui;

import gestion.pfe.modele.*;
import gestion.pfe.service.*;
import gestion.pfe.observer.IObserver;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel implements IObserver {
    private IAffectationService affectationService;
    private IPlanningService planningService;
    private List<Etudiant> etudiants;
    private List<Professeur> professeurs;

    private JPanel chartsPanel;

    public DashboardPanel(IAffectationService affectationService, IPlanningService planningService,
            List<Etudiant> etudiants, List<Professeur> professeurs) {
        this.affectationService = affectationService;
        this.planningService = planningService;
        this.etudiants = etudiants;
        this.professeurs = professeurs;

        this.affectationService.addObserver(this);
        this.planningService.addObserver(this);

        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);

        JLabel title = new JLabel("TABLEAU DE BORD STATISTIQUE", SwingConstants.CENTER);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(title, BorderLayout.NORTH);

        chartsPanel = new JPanel();
        chartsPanel.setLayout(new BoxLayout(chartsPanel, BoxLayout.Y_AXIS));
        chartsPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        chartsPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(chartsPanel);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        rafraichirDashboard();
    }

    @Override
    public void update(String message) {
        rafraichirDashboard();
    }

    private void rafraichirDashboard() {
        chartsPanel.removeAll();

        JPanel kpiContainer = new JPanel(new GridLayout(1, 4, 20, 20));
        kpiContainer.setOpaque(false);
        kpiContainer.setMaximumSize(new Dimension(1200, 100));
        kpiContainer.setPreferredSize(new Dimension(800, 100));

        int planifiees = planningService.getSoutenancesPlanifiees().size();
        double workloadMoyen = professeurs.isEmpty() ? 0.0
                : (double) etudiants.stream().filter(e -> e.getEncadrant() != null).count() / professeurs.size();

        kpiContainer.add(new KPICard("Total Étudiants", String.valueOf(etudiants.size()), UITheme.PRIMARY));
        kpiContainer.add(new KPICard("Total Professeurs", String.valueOf(professeurs.size()), UITheme.SUCCESS));
        kpiContainer.add(new KPICard("Soutenances Planifiées", String.valueOf(planifiees), UITheme.SECONDARY));
        kpiContainer.add(new KPICard("Moyenne Supervision", String.format("%.2f", workloadMoyen), UITheme.WARNING));

        chartsPanel.add(kpiContainer);
        chartsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        Map<String, Integer> etudiantsParEncadrant = new HashMap<>();
        for (Etudiant e : etudiants) {
            if (e.getEncadrant() != null) {
                etudiantsParEncadrant.merge(e.getEncadrant().getNomComplet(), 1, Integer::sum);
            }
        }

        Map<String, Integer> soutenancesParProf = new HashMap<>();
        for (Soutenance s : planningService.getSoutenancesPlanifiees()) {
            soutenancesParProf.merge(s.getEncadrant().getNomComplet(), 1, Integer::sum);
            for (Professeur j : s.getJury()) {
                soutenancesParProf.merge(j.getNomComplet(), 1, Integer::sum);
            }
        }

        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        splitPanel.setOpaque(false);
        splitPanel.add(new HorizontalBarChartPanel("Étudiants par Encadrant (Supervision)", etudiantsParEncadrant, UITheme.PRIMARY));
        splitPanel.add(new HorizontalBarChartPanel("Participations Soutenances par Prof (Encadrant + Jury)", soutenancesParProf, UITheme.SECONDARY));

        int rowCount = Math.max(etudiantsParEncadrant.size(), soutenancesParProf.size());
        splitPanel.setPreferredSize(new Dimension(800, Math.max(350, rowCount * 38 + 80)));
        splitPanel.setMaximumSize(new Dimension(1200, Math.max(350, rowCount * 38 + 80)));

        chartsPanel.add(splitPanel);
        chartsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        Map<String, Integer> defensesParFiliere = new HashMap<>();
        for (Soutenance s : planningService.getSoutenancesPlanifiees()) {
            String filiere = s.getEtudiant().getFiliere() != null ? s.getEtudiant().getFiliere() : "Inconnue";
            defensesParFiliere.merge(filiere, 1, Integer::sum);
        }

        Map<LocalDate, Map<String, Integer>> soutenancesParJour = new TreeMap<>();
        for (Soutenance s : planningService.getSoutenancesPlanifiees()) {
            String filiere = s.getEtudiant().getFiliere() != null ? s.getEtudiant().getFiliere() : "Inconnue";
            LocalDate date = s.getCreneau().getDate();
            soutenancesParJour.computeIfAbsent(date, k -> new HashMap<>()).merge(filiere, 1, Integer::sum);
        }

        JPanel bottomSplit = new JPanel(new GridLayout(1, 2, 20, 20));
        bottomSplit.setOpaque(false);

        if (!defensesParFiliere.isEmpty()) {
            bottomSplit.add(new DoughnutChartPanel("Répartition Globale par Filière", defensesParFiliere));
        } else {
            JPanel emptyCard = new UITheme.ModernCard();
            emptyCard.setLayout(new GridBagLayout());
            JLabel lblEmpty = new JLabel("Aucune donnée globale filière");
            lblEmpty.setFont(UITheme.FONT_BODY_BOLD);
            lblEmpty.setForeground(UITheme.TEXT_SECONDARY);
            emptyCard.add(lblEmpty);
            bottomSplit.add(emptyCard);
        }

        if (!soutenancesParJour.isEmpty()) {
            JPanel dayCard = new UITheme.ModernCard();
            dayCard.setLayout(new BorderLayout(10, 10));
            dayCard.setBackground(Color.WHITE);
            dayCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 1, 1, 1, UITheme.BORDER),
                    BorderFactory.createEmptyBorder(15, 20, 15, 20)
            ));

            JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
            headerPanel.setOpaque(false);

            JLabel lblTitle = new JLabel("Soutenances par Jour");
            lblTitle.setFont(UITheme.FONT_SUBTITLE);
            lblTitle.setForeground(UITheme.TEXT_PRIMARY);
            headerPanel.add(lblTitle, BorderLayout.WEST);

            JComboBox<LocalDate> dateCombo = new JComboBox<>();
            dateCombo.setFont(UITheme.FONT_BODY);
            dateCombo.setBackground(Color.WHITE);
            for (LocalDate date : soutenancesParJour.keySet()) {
                dateCombo.addItem(date);
            }
            headerPanel.add(dateCombo, BorderLayout.EAST);
            dayCard.add(headerPanel, BorderLayout.NORTH);

            JPanel chartContainer = new JPanel(new BorderLayout());
            chartContainer.setOpaque(false);
            dayCard.add(chartContainer, BorderLayout.CENTER);

            dateCombo.addActionListener(e -> {
                LocalDate selectedDate = (LocalDate) dateCombo.getSelectedItem();
                chartContainer.removeAll();
                if (selectedDate != null) {
                    Map<String, Integer> dayData = soutenancesParJour.get(selectedDate);
                    chartContainer.add(new InnerDoughnutPanel(dayData), BorderLayout.CENTER);
                }
                chartContainer.revalidate();
                chartContainer.repaint();
            });

            if (dateCombo.getItemCount() > 0) {
                dateCombo.setSelectedIndex(0);
            }

            bottomSplit.add(dayCard);
        } else {
            JPanel emptyCard = new UITheme.ModernCard();
            emptyCard.setLayout(new GridBagLayout());
            JLabel lblEmpty = new JLabel("Aucune soutenance planifiée");
            lblEmpty.setFont(UITheme.FONT_BODY_BOLD);
            lblEmpty.setForeground(UITheme.TEXT_SECONDARY);
            emptyCard.add(lblEmpty);
            bottomSplit.add(emptyCard);
        }

        bottomSplit.setPreferredSize(new Dimension(800, 380));
        bottomSplit.setMaximumSize(new Dimension(1200, 380));
        chartsPanel.add(bottomSplit);

        chartsPanel.revalidate();
        chartsPanel.repaint();
    }

    class KPICard extends UITheme.ModernCard {
        public KPICard(String title, String value, Color indicatorColor) {
            super();
            setLayout(new BorderLayout(10, 5));
            setBackground(Color.WHITE);

            JPanel leftIndicator = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setColor(indicatorColor);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                    g2d.dispose();
                }
            };
            leftIndicator.setPreferredSize(new Dimension(6, 50));
            leftIndicator.setOpaque(false);
            add(leftIndicator, BorderLayout.WEST);

            JPanel textContainer = new JPanel(new GridLayout(2, 1, 2, 2));
            textContainer.setOpaque(false);

            JLabel lblVal = new JLabel(value);
            lblVal.setFont(new Font("Segoe UI", Font.BOLD, 24));
            lblVal.setForeground(UITheme.TEXT_PRIMARY);

            JLabel lblTitle = new JLabel(title.toUpperCase());
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lblTitle.setForeground(UITheme.TEXT_SECONDARY);

            textContainer.add(lblVal);
            textContainer.add(lblTitle);

            add(textContainer, BorderLayout.CENTER);
        }
    }

    class HorizontalBarChartPanel extends UITheme.ModernCard {
        private String title;
        private Map<String, Integer> data;
        private Color barColor;

        public HorizontalBarChartPanel(String title, Map<String, Integer> data, Color barColor) {
            super();
            this.title = title;
            this.data = data;
            this.barColor = barColor;
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth() - 40;

            g2d.setColor(UITheme.TEXT_PRIMARY);
            g2d.setFont(UITheme.FONT_SUBTITLE);
            g2d.drawString(title, 20, 30);

            if (data == null || data.isEmpty()) {
                g2d.setFont(UITheme.FONT_BODY);
                g2d.setColor(UITheme.TEXT_SECONDARY);
                g2d.drawString("Aucune donnée disponible", 20, 70);
                g2d.dispose();
                return;
            }

            int maxVal = Collections.max(data.values());
            if (maxVal == 0) maxVal = 1;

            int barHeight = 24;
            int y = 55;

            List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(data.entrySet());
            sortedEntries.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

            for (Map.Entry<String, Integer> entry : sortedEntries) {
                String key = entry.getKey();
                int val = entry.getValue();

                int barWidth = (int) (((double) val / maxVal) * (width - 150));
                if (barWidth < 6) barWidth = 6;

                g2d.setColor(UITheme.BACKGROUND);
                g2d.fillRoundRect(20, y, width - 150, barHeight, 6, 6);

                g2d.setColor(barColor);
                g2d.fillRoundRect(20, y, barWidth, barHeight, 6, 6);

                g2d.setColor(UITheme.TEXT_PRIMARY);
                g2d.setFont(UITheme.FONT_BODY_BOLD);
                String valStr = String.valueOf(val);
                g2d.drawString(valStr, width - 120, y + 17);

                g2d.setFont(UITheme.FONT_BODY);
                g2d.setColor(UITheme.TEXT_SECONDARY);
                g2d.drawString(key, width - 100, y + 17);

                y += barHeight + 10;
            }
            g2d.dispose();
        }
    }

    class DoughnutChartPanel extends UITheme.ModernCard {
        private String title;
        private Map<String, Integer> data;

        public DoughnutChartPanel(String title, Map<String, Integer> data) {
            super();
            this.title = title;
            this.data = data;
            int numItems = data != null ? data.size() : 0;
            setPreferredSize(new Dimension(300, 260 + numItems * 20));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.setColor(UITheme.TEXT_PRIMARY);
            g2d.setFont(UITheme.FONT_SUBTITLE);
            g2d.drawString(title, 20, 30);

            if (data == null || data.isEmpty()) {
                g2d.dispose();
                return;
            }

            int total = data.values().stream().mapToInt(Integer::intValue).sum();
            int currentAngle = 0;

            int size = 130;
            int x = (getWidth() - size) / 2;
            int y = 50;

            Color[] colors = {
                    UITheme.PRIMARY, UITheme.SUCCESS,
                    UITheme.SECONDARY, UITheme.WARNING,
                    UITheme.DANGER, new Color(139, 92, 246),
                    new Color(236, 72, 153), new Color(14, 165, 233)
            };

            int colorIdx = 0;
            int legendY = y + size + 25;

            List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(data.entrySet());
            sortedEntries.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

            for (Map.Entry<String, Integer> entry : sortedEntries) {
                int value = entry.getValue();
                int angle = (int) Math.round((value * 360.0) / total);

                g2d.setColor(colors[colorIdx % colors.length]);
                g2d.fillArc(x, y, size, size, currentAngle, angle);

                g2d.fillRoundRect(20, legendY, 12, 12, 4, 4);
                g2d.setColor(UITheme.TEXT_PRIMARY);
                g2d.setFont(UITheme.FONT_BODY_BOLD);
                g2d.drawString(entry.getKey() + " (" + value + ")", 40, legendY + 11);

                legendY += 20;
                currentAngle += angle;
                colorIdx++;
            }

            int holeSize = size / 2;
            int hx = x + (size - holeSize) / 2;
            int hy = y + (size - holeSize) / 2;
            g2d.setColor(Color.WHITE);
            g2d.fillOval(hx, hy, holeSize, holeSize);

            g2d.setColor(UITheme.TEXT_PRIMARY);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
            FontMetrics fm = g2d.getFontMetrics();
            String totalStr = String.valueOf(total);
            g2d.drawString(totalStr, hx + holeSize / 2 - fm.stringWidth(totalStr) / 2,
                    hy + holeSize / 2 + fm.getAscent() / 2 - 3);
            g2d.dispose();
        }
    }

    class InnerDoughnutPanel extends JPanel {
        private Map<String, Integer> data;

        public InnerDoughnutPanel(Map<String, Integer> data) {
            this.data = data;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (data == null || data.isEmpty()) {
                g2d.dispose();
                return;
            }

            int total = data.values().stream().mapToInt(Integer::intValue).sum();
            int currentAngle = 0;

            int size = 130;
            int x = (getWidth() - size) / 2;
            int y = 15;

            Color[] colors = {
                    UITheme.PRIMARY, UITheme.SUCCESS,
                    UITheme.SECONDARY, UITheme.WARNING,
                    UITheme.DANGER, new Color(139, 92, 246),
                    new Color(236, 72, 153), new Color(14, 165, 233)
            };

            int colorIdx = 0;
            int legendY = y + size + 25;

            List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(data.entrySet());
            sortedEntries.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

            for (Map.Entry<String, Integer> entry : sortedEntries) {
                int value = entry.getValue();
                int angle = (int) Math.round((value * 360.0) / total);

                g2d.setColor(colors[colorIdx % colors.length]);
                g2d.fillArc(x, y, size, size, currentAngle, angle);

                g2d.fillRoundRect(20, legendY, 12, 12, 4, 4);
                g2d.setColor(UITheme.TEXT_PRIMARY);
                g2d.setFont(UITheme.FONT_BODY_BOLD);
                g2d.drawString(entry.getKey() + " (" + value + ")", 40, legendY + 11);

                legendY += 20;
                currentAngle += angle;
                colorIdx++;
            }

            int holeSize = size / 2;
            int hx = x + (size - holeSize) / 2;
            int hy = y + (size - holeSize) / 2;
            g2d.setColor(Color.WHITE);
            g2d.fillOval(hx, hy, holeSize, holeSize);

            g2d.setColor(UITheme.TEXT_PRIMARY);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
            FontMetrics fm = g2d.getFontMetrics();
            String totalStr = String.valueOf(total);
            g2d.drawString(totalStr, hx + holeSize / 2 - fm.stringWidth(totalStr) / 2,
                    hy + holeSize / 2 + fm.getAscent() / 2 - 3);
            g2d.dispose();
        }
    }
}
