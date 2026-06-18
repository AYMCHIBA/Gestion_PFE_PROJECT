package gestion.pfe.ui;

import gestion.pfe.service.IHistoriqueService;
import javax.swing.*;
import java.awt.*;

public class HistoriquePanel extends JPanel {
    private JTabbedPane innerTabbedPane;
    private AffectationHistoryPanel affectationHistoryPanel;
    private PlanningHistoryPanel planningHistoryPanel;

    public HistoriquePanel(IHistoriqueService historiqueService) {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);

        innerTabbedPane = new JTabbedPane();
        innerTabbedPane.setFont(UITheme.FONT_BODY_BOLD);
        innerTabbedPane.setBackground(UITheme.BACKGROUND);
        innerTabbedPane.setForeground(UITheme.TEXT_PRIMARY);

        affectationHistoryPanel = new AffectationHistoryPanel(historiqueService);
        planningHistoryPanel = new PlanningHistoryPanel(historiqueService);

        innerTabbedPane.addTab("Historique des Affectations", affectationHistoryPanel);
        innerTabbedPane.addTab("Historique des Plannings", planningHistoryPanel);

        add(innerTabbedPane, BorderLayout.CENTER);
    }

    public void selectTab(int index) {
        if (index >= 0 && index < innerTabbedPane.getTabCount()) {
            innerTabbedPane.setSelectedIndex(index);
        }
    }

    public void rafraichirTout() {
        if (affectationHistoryPanel != null) {
            affectationHistoryPanel.chargerDonnees();
        }
        if (planningHistoryPanel != null) {
            planningHistoryPanel.chargerDonnees();
        }
    }
}
